//! The Rust port of `com/guocheng/mediapocket/onlinesubtitleunwrap/`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

use std::io::{Cursor, Read};

use zip::ZipArchive;

/// Java `2 * 1024 * 1024`. A subtitle entry may be this long; one more byte throws.
const MAX_ENTRY: usize = 2 * 1024 * 1024;

/// Port of `entryScore` (`com/guocheng/mediapocket/onlinesubtitleunwrap/OnlineSubtitleUnwrapRules.java:18`).
///
/// `name` is `Option` because the Java method accepts null and returns 0. The recorded case
/// passes JSON null.
pub fn entry_score(name: Option<String>) -> Result<i64, String> {
    Ok(score_name(name.as_deref()))
}

/// Port of `unwrap` (`com/guocheng/mediapocket/onlinesubtitleunwrap/OnlineSubtitleUnwrapRules.java:31`).
///
/// `raw` arrives as the JSON bridge's `Vec<i64>` for Java `byte[]`; each value is narrowed
/// to the low 8 bits (`as u8`). Returned subtitle bytes are signed (`i8` as `i64`) so the
/// bridge's `byte` conversion accepts them. A null array is not in the recording; the JNI
/// facade returns null before calling in.
pub fn unwrap(raw: Vec<i64>) -> Result<Vec<i64>, String> {
    if raw.len() < 4 {
        return Ok(raw);
    }
    let b0 = raw[0] as u8;
    let b1 = raw[1] as u8;
    if b0 != b'P' || b1 != b'K' {
        return Ok(raw);
    }
    let bytes = raw_bytes(&raw);
    pick_subtitle(&bytes).map(signed_bytes)
}

/// `.ass` / `.ssa` = 3, `.srt` = 2, `.vtt` = 1, anything else (and null) = 0.
/// Java lowercases with `Locale.ROOT` before the suffix check.
fn score_name(name: Option<&str>) -> i64 {
    let Some(name) = name else {
        return 0;
    };
    let n = name.to_lowercase();
    if n.ends_with(".ass") || n.ends_with(".ssa") {
        3
    } else if n.ends_with(".srt") {
        2
    } else if n.ends_with(".vtt") {
        1
    } else {
        0
    }
}

fn raw_bytes(values: &[i64]) -> Vec<u8> {
    values.iter().map(|v| *v as u8).collect()
}

fn signed_bytes(bytes: Vec<u8>) -> Vec<i64> {
    bytes.into_iter().map(|b| i64::from(b as i8)).collect()
}

fn io(message: &str) -> String {
    format!("IOException: {message}")
}

/// Walk ZIP entries the way `ZipInputStream` does: skip directories, ignore score 0, keep the
/// first entry when scores tie (`score > best`, not `>=`), and reject a subtitle over 2 MiB
/// even if an earlier entry already won.
fn pick_subtitle(bytes: &[u8]) -> Result<Vec<u8>, String> {
    let mut archive = match ZipArchive::new(Cursor::new(bytes)) {
        Ok(archive) => archive,
        // Short or malformed PK… bytes: `getNextEntry` returns null, then the same IOException.
        Err(_) => return Err(io("压缩包里没有可用字幕")),
    };
    let mut best_score = -1i64;
    let mut best: Option<Vec<u8>> = None;
    for index in 0..archive.len() {
        let mut file = archive
            .by_index(index)
            .map_err(|_| io("压缩包里没有可用字幕"))?;
        // `ZipInputStream` uses the entry name as stored (UTF-8 when the flag is set).
        let name = match file.name() {
            Ok(name) => name.into_owned(),
            Err(_) => String::from_utf8_lossy(file.name_raw()).into_owned(),
        };
        if name.ends_with('/') {
            continue;
        }
        let score = score_name(Some(&name));
        if score == 0 {
            continue;
        }
        let mut out = Vec::new();
        let mut buf = [0u8; 4096];
        let mut total = 0usize;
        loop {
            let n = file
                .read(&mut buf)
                .map_err(|_| io("压缩包里没有可用字幕"))?;
            if n == 0 {
                break;
            }
            total += n;
            if total > MAX_ENTRY {
                return Err(io("字幕文件过大"));
            }
            out.extend_from_slice(&buf[..n]);
        }
        if score > best_score {
            best_score = score;
            best = Some(out);
        }
    }
    best.ok_or_else(|| io("压缩包里没有可用字幕"))
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn null_name_scores_zero_and_suffixes_ignore_case() {
        assert_eq!(entry_score(None).unwrap(), 0);
        assert_eq!(entry_score(Some("Dir/A.ASS".into())).unwrap(), 3);
        assert_eq!(entry_score(Some("a.ssa".into())).unwrap(), 3);
        assert_eq!(entry_score(Some("a.SRT".into())).unwrap(), 2);
        assert_eq!(entry_score(Some("a.vtt".into())).unwrap(), 1);
        assert_eq!(entry_score(Some("a.srt.bak".into())).unwrap(), 0);
    }

    #[test]
    fn subtitle_cap_matches_java_strict_greater_than() {
        let cap = MAX_ENTRY;
        let ok = zip_bytes(&[("ok.srt", &vec![b'q'; cap])]);
        let got = unwrap(ok).unwrap();
        assert_eq!(got.len(), cap);
        let over = zip_bytes(&[("ok.srt", &vec![b'q'; cap + 1])]);
        let err = unwrap(over).unwrap_err();
        assert_eq!(err, io("字幕文件过大"));
    }

    fn zip_bytes(entries: &[(&str, &[u8])]) -> Vec<i64> {
        use std::io::Write;
        use zip::ZipWriter;
        use zip::write::SimpleFileOptions;

        let mut cursor = Cursor::new(Vec::new());
        {
            let mut writer = ZipWriter::new(&mut cursor);
            let opts = SimpleFileOptions::default();
            for (name, data) in entries {
                writer.start_file(*name, opts).unwrap();
                writer.write_all(data).unwrap();
            }
            writer.finish().unwrap();
        }
        signed_bytes(cursor.into_inner())
    }
}

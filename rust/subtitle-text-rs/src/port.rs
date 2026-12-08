//! The Rust port of `portables/subtitle-text/com/guocheng/mediapocket/subtitletext/`.

#![forbid(unsafe_code)]

use encoding_rs::GB18030;
use regex::Regex;
use std::sync::OnceLock;

fn tag_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"\{[^}]*\}").unwrap())
}

fn bytes_from_i64(b: &[i64]) -> Result<Vec<u8>, String> {
    let mut out = Vec::with_capacity(b.len());
    for &v in b {
        let u = if (0..=255).contains(&v) {
            v as u8
        } else if (-128..=127).contains(&v) {
            v as i8 as u8
        } else {
            return Err(format!("IllegalArgumentException: byte out of range {v}"));
        };
        out.push(u);
    }
    Ok(out)
}

fn utf16_string(bytes: &[u8], le: bool) -> String {
    let mut units = Vec::with_capacity(bytes.len() / 2);
    let mut i = 0;
    while i + 1 < bytes.len() {
        let u = if le {
            u16::from_le_bytes([bytes[i], bytes[i + 1]])
        } else {
            u16::from_be_bytes([bytes[i], bytes[i + 1]])
        };
        units.push(u);
        i += 2;
    }
    String::from_utf16_lossy(&units).replace('\u{feff}', "")
}

/// Port of `decode`.
pub fn decode(b: Vec<i64>) -> Result<String, String> {
    let bytes = bytes_from_i64(&b)?;
    if bytes.len() > 2 * 1024 * 1024 {
        return Err("Exception: 字幕文件过大".to_string());
    }
    if bytes.len() > 1 && bytes[0] == 0xff && bytes[1] == 0xfe {
        return Ok(utf16_string(&bytes, true));
    }
    if bytes.len() > 1 && bytes[0] == 0xfe && bytes[1] == 0xff {
        return Ok(utf16_string(&bytes, false));
    }
    // UTF-8 with REPORT semantics: any invalid sequence → GB18030 (like Java catch).
    match std::str::from_utf8(&bytes) {
        Ok(s) => Ok(s.replace('\u{feff}', "")),
        Err(_) => {
            let (cow, _, _) = GB18030.decode(&bytes);
            Ok(cow.into_owned().replace('\u{feff}', ""))
        }
    }
}

/// Port of `timeline`.
pub fn timeline(text: String) -> Result<String, String> {
    if !text.contains("[Events]") {
        return Ok(text);
    }
    let mut events = false;
    let mut format: Vec<String> = [
        "Layer", "Start", "End", "Style", "Name", "MarginL", "MarginR", "MarginV", "Effect", "Text",
    ]
    .into_iter()
    .map(str::to_string)
    .collect();
    let mut out = String::new();
    let mut index = 0i32;
    for raw in text.replace('\r', "").split('\n') {
        let line = raw.trim();
        if line.starts_with('[') {
            events = line.eq_ignore_ascii_case("[Events]");
            continue;
        }
        if !events {
            continue;
        }
        if let Some(rest) = line.strip_prefix("Format:") {
            format = rest
                .trim()
                .split(',')
                .map(|s| s.trim().to_string())
                .collect();
            continue;
        }
        if !line.starts_with("Dialogue:") {
            continue;
        }
        let body_line = line[9..].trim();
        // Java String.split(",", format.length) keeps Trailing empties within limit.
        let cols = split_limit(body_line, ',', format.len());
        if cols.len() != format.len() {
            continue;
        }
        let mut start = -1i32;
        let mut end = -1i32;
        let mut body = -1i32;
        for (i, f) in format.iter().enumerate() {
            if f.eq_ignore_ascii_case("Start") {
                start = i as i32;
            } else if f.eq_ignore_ascii_case("End") {
                end = i as i32;
            } else if f.eq_ignore_ascii_case("Text") {
                body = i as i32;
            }
        }
        if start < 0 || end < 0 || body != format.len() as i32 - 1 {
            continue;
        }
        let value = tag_re()
            .replace_all(&cols[body as usize], "")
            .replace("\\N", "\n")
            .replace("\\n", "\n")
            .replace("\\h", " ");
        let Ok(from) = time(cols[start as usize].clone()) else {
            continue;
        };
        let Ok(to) = time(cols[end as usize].clone()) else {
            continue;
        };
        if value.trim().is_empty() {
            continue;
        }
        index += 1;
        out.push_str(&format!("{index}\n{from} --> {to}\n{value}\n\n"));
    }
    Ok(out)
}

fn split_limit(s: &str, sep: char, limit: usize) -> Vec<String> {
    if limit == 0 {
        return Vec::new();
    }
    let mut out = Vec::new();
    let mut rest = s;
    for i in 0..limit {
        if i + 1 == limit {
            out.push(rest.to_string());
            break;
        }
        if let Some(pos) = rest.find(sep) {
            out.push(rest[..pos].to_string());
            rest = &rest[pos + sep.len_utf8()..];
        } else {
            out.push(rest.to_string());
            break;
        }
    }
    out
}

fn iae() -> String {
    // Java `throw new IllegalArgumentException()` → message null on the wire.
    "IllegalArgumentException: null".to_string()
}

fn nfe(s: &str) -> String {
    format!("NumberFormatException: For input string: \"{s}\"")
}

/// Port of `time`.
pub fn time(raw: String) -> Result<String, String> {
    let p: Vec<&str> = raw.trim().split(':').collect();
    if p.len() != 3 {
        return Err(iae());
    }
    let h: i32 = p[0].parse().map_err(|_| nfe(p[0]))?;
    let m: i32 = p[1].parse().map_err(|_| nfe(p[1]))?;
    let sec: f64 = p[2].parse().map_err(|_| nfe(p[2]))?;
    if h < 0 || m < 0 || m > 59 || sec < 0.0 || sec >= 60.0 {
        return Err(iae());
    }
    let ms = (sec * 1000.0).round() as i32;
    Ok(format!(
        "{:02}:{:02}:{:02},{:03}",
        h,
        m,
        ms / 1000,
        ms % 1000
    ))
}

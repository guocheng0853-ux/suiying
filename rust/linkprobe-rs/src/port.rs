//! The Rust port of `com/guocheng/mediapocket/linkprobe/`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

/// Port of `kind` (`com/guocheng/mediapocket/linkprobe/LinkProbeRules.java:16`).
///
/// `b` arrives as the JSON bridge's `Vec<i64>` for Java `byte[]`; each value is narrowed
/// to the low 8 bits (`as u8`), matching `(byte) v` then `b[i] & 0xff`.
pub fn kind(b: Vec<i64>, r#type: String, playlist: bool) -> Result<String, String> {
    let bytes: Vec<u8> = b.iter().map(|v| *v as u8).collect();
    let n = bytes.len();
    if n == 0 {
        return Ok("空响应".to_string());
    }
    if playlist {
        return Ok("m3u8".to_string());
    }
    if n >= 8 {
        let box_name = iso8859_1(&bytes[4..8]);
        // Java `String.matches` matches the whole string. The pattern is a fixed
        // alternation of 4-ASCII box types, so a full-string equality is the same check.
        if matches!(
            box_name.as_str(),
            "ftyp" | "moov" | "styp" | "moof" | "mdat" | "free" | "wide"
        ) {
            return Ok("MP4".to_string());
        }
    }
    if n >= 4 && bytes[0] == 0x1A && bytes[1] == 0x45 && bytes[2] == 0xDF && bytes[3] == 0xA3 {
        return Ok("MKV/WebM".to_string());
    }
    if n >= 3 && bytes[0] == b'F' && bytes[1] == b'L' && bytes[2] == b'V' {
        return Ok("FLV".to_string());
    }
    if bytes[0] == 0x47 && (n < 189 || bytes[188] == 0x47) {
        return Ok("MPEG-TS".to_string());
    }
    if n >= 3 && bytes[0] == b'I' && bytes[1] == b'D' && bytes[2] == b'3' {
        return Ok("MP3/ID3".to_string());
    }
    if n >= 4 && iso8859_1(&bytes[0..4]) == "RIFF" {
        return Ok("AVI/RIFF".to_string());
    }
    if n >= 8 && bytes[0] == 0x89 && bytes[1] == b'P' && bytes[2] == b'N' && bytes[3] == b'G' {
        let mut i = 8;
        while i + 188 < n {
            if bytes[i] == 0x47 && bytes[i + 188] == 0x47 {
                return Ok("PNG 伪装分片".to_string());
            }
            i += 1;
        }
        return Ok("图片".to_string());
    }
    let head_len = n.min(512);
    let decoded = java_utf8(&bytes[..head_len]);
    // `String.trim` drops chars <= U+0020, then `toLowerCase(Locale.ROOT)`.
    let head = java_trim(&decoded).to_lowercase();
    let t = r#type.to_lowercase();
    if head.starts_with("<!doctype html")
        || head.starts_with("<html")
        || head.contains("<head")
        || head.contains("<script")
        || t.contains("text/html")
    {
        return Ok("网页".to_string());
    }
    if head.starts_with('{') || head.starts_with('[') {
        return Ok("JSON".to_string());
    }
    if t.starts_with("video/") || t.starts_with("audio/") {
        return Ok(t);
    }
    Ok("未知".to_string())
}

/// Java `new String(bytes, ISO_8859_1)`: each byte is one Unicode code point 0..=255.
fn iso8859_1(bytes: &[u8]) -> String {
    bytes.iter().map(|&c| char::from(c)).collect()
}

/// Java `new String(bytes, UTF_8)`: invalid sequences become U+FFFD.
fn java_utf8(bytes: &[u8]) -> String {
    String::from_utf8_lossy(bytes).into_owned()
}

/// Java `String.trim`: leading and trailing code units `<= ' '`, not Unicode whitespace.
fn java_trim(s: &str) -> &str {
    let bytes = s.as_bytes();
    let mut start = 0;
    while start < bytes.len() && bytes[start] <= b' ' {
        start += 1;
    }
    let mut end = bytes.len();
    while end > start && bytes[end - 1] <= b' ' {
        end -= 1;
    }
    &s[start..end]
}

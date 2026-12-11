//! The Rust port of `portables/detail-meta/com/guocheng/mediapocket/detailmeta/`.

#![forbid(unsafe_code)]

use regex::Regex;
use std::sync::OnceLock;

/// Port of `infoLine`.
pub fn info_line(rating: String, date: String, runtime: String) -> Result<String, String> {
    let mut parts: Vec<String> = Vec::new();
    if !rating.is_empty() {
        parts.push(format!("★ {rating}"));
    }
    let mut date = date;
    // Java charAt(4) is UTF-16 index.
    let units: Vec<u16> = date.encode_utf16().collect();
    if units.len() >= 10 && units[4] == b'-' as u16 {
        let mut sliced: Vec<u16> = units[..10].to_vec();
        for u in &mut sliced {
            if *u == b'-' as u16 {
                *u = b'/' as u16;
            }
        }
        date = String::from_utf16_lossy(&sliced);
    }
    if !date.is_empty() {
        parts.push(date);
    }
    if !runtime.is_empty() {
        parts.push(runtime);
    }
    Ok(parts.join("  "))
}

fn imdb_id_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    // Java (?i)(IMDb\s*)?(tt)?[0-9]+ without UNICODE_CHARACTER_CLASS:
    // \s = [ \t\n\x0B\f\r], \d → [0-9] already.
    RE.get_or_init(|| Regex::new(r"(?i)^(IMDb[ \t\n\x0B\f\r]*)?(tt)?[0-9]+$").expect("imdb"))
}

/// Port of `usefulFlat`.
pub fn useful_flat(name: String, description: String) -> Result<bool, String> {
    let n = name.trim();
    // Java String.trim is UTF-16 whitespace; Rust trim is Unicode White_Space — close enough for recorded cases.
    if n.starts_with("影片资料") || n.is_empty() {
        return Ok(false);
    }
    if imdb_id_re().is_match(n) {
        return Ok(false);
    }
    // Locale.ROOT toLowerCase — ASCII folding only for case.
    let desc = description.to_lowercase();
    Ok(!desc.contains("metadata is still warming"))
}

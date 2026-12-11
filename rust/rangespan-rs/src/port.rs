//! The Rust port of `portables/range-span/com/guocheng/mediapocket/rangespan/`.

#![forbid(unsafe_code)]

use regex::Regex;
use std::sync::OnceLock;

fn content_range_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"bytes\s+([0-9]+)-([0-9]+)/([0-9]+|\*)").expect("content-range"))
}

/// Java `String.toLowerCase(Locale.ROOT)` for ASCII-ish span checks.
fn java_lower_root(s: &str) -> String {
    s.chars()
        .map(|c| {
            // Locale.ROOT lowercasing for the BMP letters we care about; ASCII fast path.
            if c.is_ascii() {
                c.to_ascii_lowercase()
            } else {
                // Match Java ROOT for common cases: use Unicode lowercase.
                c.to_lowercase().next().unwrap_or(c)
            }
        })
        .collect()
}

/// Port of `span`. Java null → `None`.
pub fn span(
    code: i64,
    length: i64,
    content_range: String,
    accept_ranges: String,
) -> Result<Option<Vec<i64>>, String> {
    if length <= 0 {
        return Ok(None);
    }
    if code == 206 {
        if content_range.is_empty() {
            return Ok(None);
        }
        let trimmed = content_range.trim();
        if let Some(caps) = content_range_re().captures(trimmed) {
            let a: i64 = caps
                .get(1)
                .unwrap()
                .as_str()
                .parse()
                .map_err(|e: std::num::ParseIntError| e.to_string())?;
            let b: i64 = caps
                .get(2)
                .unwrap()
                .as_str()
                .parse()
                .map_err(|e: std::num::ParseIntError| e.to_string())?;
            return Ok(if b.wrapping_sub(a).wrapping_add(1) == length {
                Some(vec![a, b])
            } else {
                None
            });
        }
        return Ok(None);
    }
    if code == 200 && !accept_ranges.is_empty() && java_lower_root(&accept_ranges).contains("bytes")
    {
        return Ok(Some(vec![0, length - 1]));
    }
    Ok(None)
}

//! The Rust port of `portables/ui-scale/com/guocheng/mediapocket/uiscale/`.

#![forbid(unsafe_code)]

use regex::Regex;
use std::sync::OnceLock;

const CAPTION: i64 = 12;
const SMALL: i64 = 14;
const BODY: i64 = 16;
const SECTION: i64 = 20;
const DISPLAY: i64 = 28;
const R_S: i64 = 8;
const R_M: i64 = 12;
const R_L: i64 = 20;

fn plain_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    // › U+203A, → U+2192
    RE.get_or_init(|| Regex::new("\\s*[\u{203A}\u{2192}]\\s*$").expect("plain"))
}

fn arrow_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(".*[\u{203A}\u{2192}]\\s*$").expect("hadArrow"))
}

/// Port of `sp`.
pub fn sp(legacy: i64) -> Result<i64, String> {
    if legacy <= 12 {
        return Ok(CAPTION);
    }
    if legacy <= 14 {
        return Ok(SMALL);
    }
    if legacy <= 17 {
        return Ok(BODY);
    }
    if legacy <= 22 {
        return Ok(SECTION);
    }
    Ok(DISPLAY)
}

/// Port of `radius`.
pub fn radius(legacy: i64) -> Result<i64, String> {
    if legacy <= 0 {
        return Ok(0);
    }
    if legacy >= 100 {
        return Ok(legacy);
    }
    if legacy <= 8 {
        return Ok(R_S);
    }
    if legacy <= 14 {
        return Ok(R_M);
    }
    Ok(R_L)
}

/// Port of `plain`.
pub fn plain(label: String) -> Result<String, String> {
    Ok(plain_re().replace_all(&label, "").into_owned())
}

/// Port of `hadArrow`.
pub fn had_arrow(label: String) -> Result<bool, String> {
    Ok(arrow_re().is_match(&label))
}

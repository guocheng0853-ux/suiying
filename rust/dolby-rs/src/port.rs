//! The Rust port of `portables/dolby/com/guocheng/mediapocket/dolby/`.

#![forbid(unsafe_code)]

use regex::Regex;
use std::sync::OnceLock;

fn profile_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    // Java `\d` ≡ ASCII [0-9]; Rust `\d` is Unicode.
    RE.get_or_init(|| Regex::new(r"(?i)(?:dovi\s*profile|profile)\s*([0-9])").unwrap())
}

fn dv_token_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"(?i)(^|[ ._\-\[(])dv([ ._\-\])]|$)").unwrap())
}

/// Port of `profileIn`.
pub fn profile_in(text: String) -> Result<i64, String> {
    // Java: if (text == null) return -1; — null arrives as empty via JNI sometimes,
    // but bridge passes String; empty still runs the regex.
    let Some(caps) = profile_re().captures(&text) else {
        return Ok(-1);
    };
    let digit = caps.get(1).map(|m| m.as_str()).unwrap_or("");
    digit
        .parse::<i64>()
        .map_err(|e| format!("NumberFormatException: {e}"))
}

/// Port of `mentionsDv`.
pub fn mentions_dv(text: String) -> Result<bool, String> {
    if text.is_empty() {
        return Ok(false);
    }
    let t = text.to_lowercase();
    if t.contains("dolby vision")
        || t.contains("dolby.vision")
        || t.contains("dolbyvision")
        || t.contains("dovi")
        || t.contains("杜比视界")
    {
        return Ok(true);
    }
    Ok(dv_token_re().is_match(&text))
}

/// Port of `risky`.
pub fn risky(kind: String) -> Result<bool, String> {
    Ok(kind == "p5" || kind == "dv")
}

/// Port of `tag`.
pub fn tag(kind: String) -> Result<String, String> {
    Ok(match kind.as_str() {
        "p5" => " · 杜比视界P5".to_string(),
        "dv" => " · 杜比视界".to_string(),
        "dv-compatible" => " · 杜比视界(兼容HDR10)".to_string(),
        "hdr" => " · HDR".to_string(),
        _ => String::new(),
    })
}

/// Port of `mode`.
pub fn mode(saved: String) -> Result<String, String> {
    Ok(match saved.as_str() {
        "external" | "system" | "vlc" | "transcode" => saved,
        _ => "ask".to_string(),
    })
}

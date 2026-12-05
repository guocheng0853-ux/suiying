//! The Rust port of `portables/decode-policy/com/guocheng/mediapocket/decodepolicy/`.

#![forbid(unsafe_code)]

/// Port of `software` (`portables/decode-policy/com/guocheng/mediapocket/decodepolicy/DecodePolicyRules.java:12`).
/// Java: `"software".equals(mode)` — null mode is false; `hints` is unused (kept for call-site signature).
pub fn software(mode: Option<String>, hints: Option<String>) -> Result<bool, String> {
    let _ = hints;
    Ok(mode.as_deref() == Some("software"))
}

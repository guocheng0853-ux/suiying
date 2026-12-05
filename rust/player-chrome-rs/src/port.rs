//! The Rust port of `portables/player-chrome/com/guocheng/mediapocket/playerchrome/`.

#![forbid(unsafe_code)]

fn is(value: Option<&str>, expected: &str) -> bool {
    // Java: expected.equals(value == null ? "" : value)
    value.unwrap_or("") == expected
}

/// Port of `legacySpeed` (`portables/player-chrome/.../PlayerChromeRules.java:12`).
pub fn legacy_speed(text: Option<String>, description: Option<String>) -> Result<bool, String> {
    Ok(is(text.as_deref(), "倍速")
        || is(text.as_deref(), "播放速度")
        || is(description.as_deref(), "倍速")
        || is(description.as_deref(), "播放速度"))
}

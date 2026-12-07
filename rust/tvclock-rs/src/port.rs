//! The Rust port of `portables/tv-clock/com/guocheng/mediapocket/tvclock/`.

#![forbid(unsafe_code)]

/// Port of `clock` (`portables/tv-clock/com/guocheng/mediapocket/tvclock/TvClockRules.java:9`).
///
/// Java `int` arithmetic: `ms` arrives as an `i32` value carried in `i64`, so `/` truncates
/// toward zero exactly as in Java.
pub fn clock(ms: i64) -> Result<String, String> {
    let s = (ms / 1000).max(0);
    let h = s / 3600;
    let m = s / 60 % 60;
    let sec = s % 60;
    Ok(if h > 0 {
        format!("{h}:{m:02}:{sec:02}")
    } else {
        format!("{m:02}:{sec:02}")
    })
}

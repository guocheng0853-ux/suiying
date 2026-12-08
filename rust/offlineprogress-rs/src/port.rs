//! The Rust port of `portables/offline-progress/com/guocheng/mediapocket/offlineprogress/`.

#![forbid(unsafe_code)]

const FLUSH_MS: i64 = 5000;

/// Port of `due`.
pub fn due(last_flush_ms: i64, now_ms: i64) -> Result<bool, String> {
    // Java long subtraction wraps; match that for Long.MAX_VALUE cases.
    Ok(last_flush_ms < 0 || now_ms.wrapping_sub(last_flush_ms) >= FLUSH_MS)
}

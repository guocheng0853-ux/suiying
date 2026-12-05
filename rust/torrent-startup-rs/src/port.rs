//! The Rust port of `portables/torrent-startup/com/guocheng/mediapocket/torrentstartup/`.

#![forbid(unsafe_code)]

use regex::Regex;
use std::sync::OnceLock;

const OBSERVE_MS: i64 = 15000;
const MIN_WAIT_MS: i64 = 30000;
const MAX_BUFFER: i64 = 8 * 1024 * 1024;

fn http_url() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"(?i)^https?://.+").expect("http url regex"))
}

/// Port of `requiredRate`.
pub fn required_rate(file_bytes: i64, minutes: i64) -> Result<i64, String> {
    let minutes = minutes as i32;
    Ok(if file_bytes > 0 && minutes > 0 {
        file_bytes / (minutes as i64 * 60)
    } else {
        0
    })
}

/// Port of `slow`. Java: `rate < required * 0.65` (long vs double).
pub fn slow(rate: i64, required: i64) -> Result<bool, String> {
    Ok(required >= 32 * 1024 && rate >= 0 && (rate as f64) < (required as f64) * 0.65)
}

/// Port of `switchSource`.
pub fn switch_source(
    elapsed: i64,
    timeout_seconds: i64,
    slow_for: i64,
    rate: i64,
    required: i64,
    verified: i64,
) -> Result<bool, String> {
    let timeout_seconds = timeout_seconds as i32;
    let wait = MIN_WAIT_MS.max(0i64.max(timeout_seconds as i64) * 1000);
    Ok(elapsed >= wait
        && slow_for >= OBSERVE_MS
        && slow(rate, required)?
        && verified >= 0
        && verified < MAX_BUFFER.min(required.saturating_mul(20)))
}

/// Port of `direct`.
pub fn direct(has_info_hash: bool, url: String) -> Result<bool, String> {
    Ok(!has_info_hash && http_url().is_match(&url))
}

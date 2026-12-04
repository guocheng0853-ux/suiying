//! The Rust port of `portables/auto-next/com/guocheng/mediapocket/autonext/`.

#![forbid(unsafe_code)]

const COUNTDOWN_MS: i64 = 5000;
const LEADS: [i64; 5] = [0, 10000, 20000, 30000, 60000];
const DEFAULT_LEAD: i64 = 20000;

/// Port of `lead`.
pub fn lead(saved: i64) -> Result<i64, String> {
    // Java int → i64 on the wire; compare as i32 domain.
    let saved = saved as i32;
    for v in LEADS {
        if v as i32 == saved {
            return Ok(v);
        }
    }
    Ok(DEFAULT_LEAD)
}

/// Port of `offer`.
pub fn offer(
    enabled: bool,
    series: bool,
    has_next: bool,
    cancelled: bool,
    ended: bool,
    pos_ms: i64,
    dur_ms: i64,
    lead_ms: i64,
) -> Result<bool, String> {
    let pos_ms = pos_ms as i32;
    let dur_ms = dur_ms as i32;
    let lead_ms = lead_ms as i32;
    if !enabled || !series || !has_next || cancelled {
        return Ok(false);
    }
    if ended {
        return Ok(true);
    }
    if lead_ms <= 0 || dur_ms <= 60000 || pos_ms <= 0 {
        return Ok(false);
    }
    Ok(dur_ms.wrapping_sub(pos_ms) <= lead_ms)
}

/// Port of `secondsLeft`.
pub fn seconds_left(elapsed_ms: i64) -> Result<i64, String> {
    let left = COUNTDOWN_MS - elapsed_ms.max(0);
    Ok(if left <= 0 {
        0
    } else {
        (left + 999) / 1000
    })
}

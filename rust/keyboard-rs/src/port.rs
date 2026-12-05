//! The Rust port of `portables/keyboard/com/guocheng/mediapocket/keyboard/`.

#![forbid(unsafe_code)]

const NONE: i32 = 0;
const VOLUME_UP: i32 = 1;
const VOLUME_DOWN: i32 = 2;
const BACK: i32 = 3;
const FORWARD: i32 = 4;

/// Port of `keyboard`.
pub fn keyboard(alphabetic: bool, touchscreen: bool) -> Result<bool, String> {
    Ok(alphabetic || touchscreen)
}

/// Port of `action`.
pub fn action(
    key_code: i64,
    keyboard: bool,
    panel_open: bool,
    locked: bool,
) -> Result<i64, String> {
    if !keyboard || panel_open || locked {
        return Ok(i64::from(NONE));
    }
    Ok(i64::from(match key_code as i32 {
        19 => VOLUME_UP,
        20 => VOLUME_DOWN,
        21 => BACK,
        22 => FORWARD,
        _ => NONE,
    }))
}

/// Port of `seekStepMs`.
pub fn seek_step_ms(base_ms: i64, repeat: i64) -> Result<i64, String> {
    let base_ms = base_ms as i32;
    let repeat = repeat as i32;
    let out = if repeat > 8 {
        base_ms.max(30_000)
    } else {
        1000.max(base_ms)
    };
    Ok(i64::from(out))
}

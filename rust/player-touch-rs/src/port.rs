//! The Rust port of `portables/player-touch/com/guocheng/mediapocket/playertouch/`.

#![forbid(unsafe_code)]

const NONE: i64 = 0;
const HORIZONTAL: i64 = 1;
const VERTICAL: i64 = 2;
const ACTION_UP: i64 = 1;
const ACTION_CANCEL: i64 = 3;
const ACTION_POINTER_DOWN: i64 = 5;
const ACTION_POINTER_UP: i64 = 6;

/// Port of `axis`. Java `float` → f32 domain (bridge may pass f64).
pub fn axis(dx: f64, dy: f64, slop: f64) -> Result<i64, String> {
    let dx = dx as f32;
    let dy = dy as f32;
    let slop = slop as f32;
    let ax = dx.abs();
    let ay = dy.abs();
    // Java Math.max propagates NaN; Rust f32::max does not.
    let gate = java_max(0f32, slop);
    if ay >= gate && ay >= ax {
        return Ok(VERTICAL);
    }
    if ax >= gate && ax > ay {
        return Ok(HORIZONTAL);
    }
    Ok(NONE)
}

fn java_max(a: f32, b: f32) -> f32 {
    if a.is_nan() || b.is_nan() {
        f32::NAN
    } else if a >= b {
        a
    } else {
        b
    }
}

/// Port of `reset`.
pub fn reset(action: i64) -> Result<bool, String> {
    let action = action as i32 as i64;
    Ok(action == ACTION_UP
        || action == ACTION_CANCEL
        || action == ACTION_POINTER_DOWN
        || action == ACTION_POINTER_UP)
}

/// Port of `exclusionFlat`.
pub fn exclusion_flat(
    width: i64,
    height: i64,
    edge_px: i64,
    max_band_px: i64,
) -> Result<Vec<i64>, String> {
    let width = width as i32;
    let height = height as i32;
    let edge_px = edge_px as i32;
    let max_band_px = max_band_px as i32;
    if width <= 1 || height <= 1 {
        return Ok(Vec::new());
    }
    let edge = 0.max(edge_px.min(width / 4));
    let band = if max_band_px <= 0 {
        height
    } else {
        max_band_px
    };
    let mid = width / 2;
    let left0 = edge;
    let left1 = (left0 + 1).max(mid);
    let right1 = width - edge;
    let mut right0 = (right1 - 1).min(mid.max(left1));
    if right0 >= right1 {
        right0 = 0.max(right1 - 1);
    }
    let mut out = Vec::new();
    let mut top = 0;
    while top < height {
        let bot = height.min(top + band);
        out.extend([
            left0 as i64,
            top as i64,
            left1 as i64,
            bot as i64,
            right0 as i64,
            top as i64,
            right1 as i64,
            bot as i64,
        ]);
        // Java `top += band`; band may be 0 → infinite loop; Java would hang, we break.
        if band <= 0 {
            break;
        }
        top += band;
    }
    Ok(out)
}

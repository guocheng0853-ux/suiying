//! The Rust port of `portables/player-gesture/com/guocheng/mediapocket/playergesture/`.

#![forbid(unsafe_code)]

const LEFT: i32 = 0;
const CENTER: i32 = 1;
const RIGHT: i32 = 2;
const NONE: i32 = 0;
const HORIZONTAL: i32 = 1;
const VERTICAL: i32 = 2;

fn as_i32(v: i64) -> i32 {
    v as i32
}

/// Java `Math.round(float)`.
fn java_round_f32(x: f32) -> i32 {
    if x.is_nan() {
        return 0;
    }
    if x.is_infinite() {
        return if x.is_sign_positive() {
            i32::MAX
        } else {
            i32::MIN
        };
    }
    // Clamp before cast: values outside int range match Math.round.
    if x >= i32::MAX as f32 {
        return i32::MAX;
    }
    if x <= i32::MIN as f32 {
        return i32::MIN;
    }
    (x + 0.5f32).floor() as i32
}

/// Java `Math.round(double)`.
fn java_round_f64(x: f64) -> i64 {
    if x.is_nan() {
        return 0;
    }
    (x + 0.5).floor() as i64
}

/// Java `Math.abs(int)` — `Integer.MIN_VALUE` stays negative.
fn java_abs_i32(v: i32) -> i32 {
    v.wrapping_abs()
}

/// Port of `third`.
pub fn third(x: f64, width: f64) -> Result<i64, String> {
    let x = x as f32;
    let width = width as f32;
    if width <= 0f32 {
        return Ok(CENTER as i64);
    }
    if x < width / 3f32 {
        return Ok(LEFT as i64);
    }
    if x > width * 2f32 / 3f32 {
        return Ok(RIGHT as i64);
    }
    Ok(CENTER as i64)
}

/// Port of `brightnessSide`.
pub fn brightness_side(x: f64, width: f64) -> Result<bool, String> {
    let x = x as f32;
    let width = width as f32;
    Ok(width <= 0f32 || x < width / 2f32)
}

/// Port of `axis`.
pub fn axis(dx: f64, dy: f64, slop: f64) -> Result<i64, String> {
    let ax = (dx as f32).abs();
    let ay = (dy as f32).abs();
    let slop = slop as f32;
    if ax >= slop && ax >= ay * 1.2f32 {
        return Ok(HORIZONTAL as i64);
    }
    if ay >= slop && ay >= ax * 1.2f32 {
        return Ok(VERTICAL as i64);
    }
    Ok(NONE as i64)
}

/// Port of `gesturesOpen`.
pub fn gestures_open(locked: bool) -> Result<bool, String> {
    Ok(!locked)
}

/// Port of `tapHint`.
pub fn tap_hint(delta_ms: i64) -> Result<String, String> {
    let d = as_i32(delta_ms);
    let sec = java_round_f64(java_abs_i32(d) as f64 / 1000.0) as i32;
    Ok(format!("{}{sec}s", if d < 0 { "-" } else { "+" }))
}

/// Port of `seekSpan`.
pub fn seek_span(duration_ms: i64) -> Result<i64, String> {
    let duration_ms = as_i32(duration_ms);
    if duration_ms <= 0 {
        return Ok(0);
    }
    let span = (duration_ms as i64) / 4;
    Ok(if span > i32::MAX as i64 {
        i32::MAX as i64
    } else {
        span
    })
}

/// Port of `clampSeek`.
pub fn clamp_seek(target: i64, duration_ms: i64) -> Result<i64, String> {
    let duration_ms = as_i32(duration_ms);
    if duration_ms <= 0 {
        return Ok(target.max(0) as i32 as i64);
    }
    let max = (duration_ms as i64 - 1000).max(0);
    Ok(target.max(0).min(max) as i32 as i64)
}

/// Port of `seekTarget`.
pub fn seek_target(start_ms: i64, duration_ms: i64, dx: f64, width: f64) -> Result<i64, String> {
    let start_ms = as_i32(start_ms);
    let duration_ms = as_i32(duration_ms);
    let width = width as f32;
    if width <= 0f32 || duration_ms <= 0 {
        return clamp_seek(start_ms as i64, duration_ms as i64);
    }
    let span = seek_span(duration_ms as i64)? as f32;
    // Java: long delta = Math.round(float); then clampSeek(startMs + delta, ...) is long add.
    let delta = java_round_f32((dx as f32) / width * span) as i64;
    let target = (start_ms as i64) + delta;
    clamp_seek(target, duration_ms as i64)
}

/// Port of `time`.
pub fn time(ms: i64) -> Result<String, String> {
    // Java long ms
    let s = ms.max(0) / 1000;
    let h = s / 3600;
    let m = s / 60 % 60;
    let sec = s % 60;
    if h > 0 {
        Ok(format!("{h}:{m:02}:{sec:02}"))
    } else {
        Ok(format!("{m}:{sec:02}"))
    }
}

/// Port of `seekLabel`.
pub fn seek_label(target_ms: i64, start_ms: i64, duration_ms: i64) -> Result<String, String> {
    // Java: int d = targetMs - startMs (32-bit wrap)
    let d = as_i32(target_ms).wrapping_sub(as_i32(start_ms));
    let abs_d = java_abs_i32(d);
    Ok(format!(
        "{}{}\n{} / {}",
        if d < 0 { "⏪ -" } else { "⏩ +" },
        time(abs_d as i64)?,
        time(as_i32(target_ms) as i64)?,
        time(as_i32(duration_ms) as i64)?
    ))
}

/// Port of `brightness`.
pub fn brightness(initial: f64, fraction: f64) -> Result<f64, String> {
    let initial = initial as f32;
    let fraction = fraction as f32;
    // Java: NaN comparisons are false; Math.max/min propagate NaN.
    if initial.is_nan() || fraction.is_nan() {
        return Ok(f64::NAN);
    }
    let b = (if initial < 0f32 { 0.5f32 } else { initial }) + fraction;
    if b.is_nan() {
        return Ok(f64::NAN);
    }
    Ok(b.max(0.01f32).min(1f32) as f64)
}

/// Port of `volume`.
pub fn volume(initial: i64, max: i64, fraction: f64) -> Result<i64, String> {
    let max = as_i32(max);
    if max <= 0 {
        return Ok(0);
    }
    let initial = as_i32(initial);
    let fraction = fraction as f32;
    let v = java_round_f32(initial as f32 + fraction * max as f32);
    Ok(v.max(0).min(max) as i64)
}

/// Port of `brightnessSwipe`.
pub fn brightness_swipe(initial: f64, dy: f64, min_side: f64) -> Result<f64, String> {
    let initial = initial as f32;
    let dy = dy as f32;
    let min_side = min_side as f32;
    let base = if initial < 0f32 { 0.5f32 } else { initial };
    let norm = if min_side > 0f32 { dy / min_side } else { 0f32 };
    let mut b = base + norm * (2f32 / 3f32);
    if b < 0f32 {
        b = 0f32;
    }
    if b > 1f32 {
        b = 1f32;
    }
    Ok(b as f64)
}

/// Port of `volumeSwipe`.
pub fn volume_swipe(
    start_percent: f64,
    dy: f64,
    min_side: f64,
    system_max: i64,
    allow_boost: bool,
) -> Result<Vec<f64>, String> {
    let system_max = as_i32(system_max);
    if system_max <= 0 {
        return Ok(vec![0.0, 0.0, 0.0]);
    }
    let start_percent = start_percent as f32;
    let dy = dy as f32;
    let min_side = min_side as f32;
    let span = if min_side > 0f32 { min_side } else { 1f32 };
    let mut next = start_percent + (dy / span) * 100f32;
    let cap = if allow_boost { 200f32 } else { 100f32 };
    if next < 0f32 {
        next = 0f32;
    }
    if next > cap {
        next = cap;
    }
    let mut steps = if system_max < 100 {
        system_max * 10
    } else {
        system_max
    };
    if steps < 1 {
        steps = 1;
    }
    let quantum = 100f32 / steps as f32;
    next = java_round_f32(next / quantum) as f32 * quantum;
    if next < 0f32 {
        next = 0f32;
    }
    if next > cap {
        next = cap;
    }
    let mut system = java_round_f32(next.min(100f32) / 100f32 * system_max as f32);
    if system < 0 {
        system = 0;
    }
    if system > system_max {
        system = system_max;
    }
    let mut boost = if next <= 100f32 {
        100
    } else {
        java_round_f32(next)
    };
    if boost > 200 {
        boost = 200;
    }
    if boost < 0 {
        boost = 0;
    }
    Ok(vec![system as f64, boost as f64, next as f64])
}

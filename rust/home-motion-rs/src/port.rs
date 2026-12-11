//! The Rust port of `portables/home-motion/com/guocheng/mediapocket/homemotion/`.

#![forbid(unsafe_code)]

const PARALLAX: f32 = 0.5;
const MENU_DIM: i32 = 0x80;

fn as_i32(v: i64) -> i32 {
    v as i32
}

/// Java `Math.round(float)`; NaN → 0.
fn jround(x: f32) -> i32 {
    if x.is_nan() {
        return 0;
    }
    (f64::from(x) + 0.5).floor() as i32
}

/// Java `Math.max(0, Math.min(1, v))` — NaN stays NaN.
#[allow(clippy::manual_clamp)]
fn clamp01(v: f32) -> f32 {
    if v.is_nan() {
        return f32::NAN;
    }
    v.max(0.0).min(1.0)
}

/// Port of `scrimAlpha`.
pub fn scrim_alpha(scroll_y: i64, hero_height: i64, bar_height: i64) -> Result<f64, String> {
    let scroll_y = as_i32(scroll_y);
    let hero_height = as_i32(hero_height);
    let bar_height = as_i32(bar_height);
    if hero_height <= 0 {
        return Ok(if scroll_y > 0 { 1.0 } else { 0.0 });
    }
    let end = 1i32.max(hero_height - bar_height);
    let start = 0i32.max(end - 1i32.max(bar_height) * 2);
    if scroll_y <= start {
        return Ok(0.0);
    }
    if scroll_y >= end {
        return Ok(1.0);
    }
    Ok(clamp01((scroll_y - start) as f32 / (end - start) as f32) as f64)
}

/// Port of `gradientAlpha`.
pub fn gradient_alpha(scrim: f64) -> Result<f64, String> {
    Ok((1.0 - clamp01(scrim as f32)) as f64)
}

/// Port of `imageCounterShift`.
pub fn image_counter_shift(page_offset: f64) -> Result<f64, String> {
    let page_offset = page_offset as f32;
    Ok((-page_offset * (1.0 - PARALLAX)) as f64)
}

/// Port of `outgoingText`.
pub fn outgoing_text(offset: f64) -> Result<f64, String> {
    Ok((offset as f32 * PARALLAX) as f64)
}

/// Port of `incomingText`.
pub fn incoming_text(offset: f64, width: i64) -> Result<f64, String> {
    let width = as_i32(width);
    if width <= 0 {
        return Ok(0.0);
    }
    let offset = offset as f32;
    let p = clamp01(offset.abs() / width as f32);
    let dir = if offset < 0.0 { 1.0 } else { -1.0 };
    Ok((dir * width as f32 * 0.25 * (1.0 - p)) as f64)
}

/// Port of `rubberBand`.
pub fn rubber_band(drag: f64, width: i64) -> Result<f64, String> {
    let width = as_i32(width);
    if width <= 0 {
        return Ok(0.0);
    }
    let drag = drag as f32;
    let limit = width as f32 * 0.18;
    let x = drag.abs();
    let r = limit * (1.0 - 1.0 / (x / limit * 0.55 + 1.0));
    Ok(if drag < 0.0 { -r } else { r } as f64)
}

/// Port of `overshootTension`.
pub fn overshoot_tension(velocity: f64, min_velocity: i64) -> Result<f64, String> {
    let velocity = velocity as f32;
    let min_velocity = as_i32(min_velocity) as f32;
    Ok(if velocity.abs() >= min_velocity {
        1.2
    } else {
        0.8
    })
}

/// Port of `overshoot`.
pub fn overshoot(
    value: f64,
    target: f64,
    direction: i64,
    has_previous: bool,
    has_next: bool,
) -> Result<f64, String> {
    let value = value as f32;
    let target = target as f32;
    let direction = as_i32(direction);
    if direction == 0 {
        return Ok(0.0);
    }
    if direction < 0 && value < target && !(target == 0.0 && has_next) {
        return Ok((value - target) as f64);
    }
    if direction > 0 && value > target && !(target == 0.0 && has_previous) {
        return Ok((value - target) as f64);
    }
    Ok(0.0)
}

/// Port of `absorb`.
pub fn absorb(over: f64, width: i64) -> Result<f64, String> {
    let width = as_i32(width);
    if width <= 0 {
        return Ok(0.0);
    }
    let over = over as f32;
    let max = width as f32 * 0.03;
    let v = over * 0.5;
    // Java Math.max(-max, Math.min(max, v)) — NaN stays NaN
    let out = if v.is_nan() || max.is_nan() {
        f32::NAN
    } else {
        (-max).max(max.min(v))
    };
    Ok(out as f64)
}

/// Port of `pageScale`.
pub fn page_scale(page_offset: f64, bounce: f64, width: i64) -> Result<f64, String> {
    let width = as_i32(width);
    if width <= 0 {
        return Ok(1.0);
    }
    let page_offset = page_offset as f32;
    let bounce = bounce as f32;
    let drag = 1.0 + 0.04 * clamp01(page_offset.abs() / (width as f32 * 0.15));
    let cover = 1.0 + 2.0 * bounce.abs() / width as f32 + 0.002;
    let other = if bounce == 0.0 { 1.0 } else { cover };
    // Java Math.max(drag, other) — if either NaN, result NaN
    let out = if drag.is_nan() || other.is_nan() {
        f32::NAN
    } else {
        drag.max(other)
    };
    Ok(out as f64)
}

/// Port of `dimAlpha`.
pub fn dim_alpha(progress: f64) -> Result<i64, String> {
    Ok(jround(MENU_DIM as f32 * clamp01(progress as f32)) as i64)
}

/// Port of `menuScale`.
pub fn menu_scale(progress: f64) -> Result<f64, String> {
    Ok((0.9 + 0.1 * clamp01(progress as f32)) as f64)
}

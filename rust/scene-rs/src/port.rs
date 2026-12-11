//! The Rust port of `portables/scene/com/guocheng/mediapocket/scene/`.

#![forbid(unsafe_code)]

fn as_i32(v: i64) -> i32 {
    v as i32
}

/// Java `Math.round(float)` → `(int) Math.floor(a + 0.5f)`; `Math.round(NaN) == 0`.
fn jround(x: f32) -> i32 {
    if x.is_nan() {
        return 0;
    }
    (f64::from(x) + 0.5).floor() as i32
}

/// Java `Math.max(0, Math.min(1, t))` — NaN stays NaN (comparisons with NaN are false).
/// Do not use `f32::clamp`: it returns NaN for NaN too, but clippy's `manual_clamp` wants
/// `.clamp` while we keep the explicit NaN branch for readability next to the Java rule.
#[allow(clippy::manual_clamp)]
fn clamp01(t: f32) -> f32 {
    if t.is_nan() {
        return f32::NAN;
    }
    t.max(0.0).min(1.0)
}

/// Port of `progress`.
pub fn progress(offset: f64, width: i64) -> Result<f64, String> {
    let width = as_i32(width);
    if width <= 0 {
        return Ok(0.0);
    }
    let offset = offset as f32;
    let w = width as f32;
    Ok(clamp01(offset.abs() / w) as f64)
}

/// Port of `fade`.
pub fn fade(progress: f64) -> Result<f64, String> {
    let t = clamp01(progress as f32);
    Ok((t * t * (3.0 - 2.0 * t)) as f64)
}

/// Port of `blend`.
pub fn blend(from: i64, to: i64, progress: f64) -> Result<i64, String> {
    let from = as_i32(from);
    let to = as_i32(to);
    let t = clamp01(progress as f32);
    let r = jround(((from >> 16) & 255) as f32 * (1.0 - t) + ((to >> 16) & 255) as f32 * t);
    let g = jround(((from >> 8) & 255) as f32 * (1.0 - t) + ((to >> 8) & 255) as f32 * t);
    let b = jround((from & 255) as f32 * (1.0 - t) + (to & 255) as f32 * t);
    Ok((0xff00_0000u32 as i32 | (r << 16) | (g << 8) | b) as i64)
}

/// Port of `tone`.
pub fn tone(average: i64, light: bool) -> Result<i64, String> {
    let average = as_i32(average);
    let r = (average >> 16) & 255;
    let g = (average >> 8) & 255;
    let b = average & 255;
    let scale: f32 = if light { 0.06 } else { 0.19 };
    let floor = if light { 225 } else { 25 };
    let out = 0xff00_0000u32 as i32
        | ((floor + jround(r as f32 * scale)) << 16)
        | ((floor + jround(g as f32 * scale)) << 8)
        | (floor + jround(b as f32 * scale));
    Ok(out as i64)
}

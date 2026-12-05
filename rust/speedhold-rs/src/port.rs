//! The Rust port of `portables/speed-hold/com/guocheng/mediapocket/speedhold/`.

#![forbid(unsafe_code)]

const SPAN: f32 = 8f32;

/// Java `Math.round(float)` = `(int) Math.floor(a + 0.5f)`.
fn java_round_f32(a: f32) -> i32 {
    (a + 0.5f32).floor() as i32
}

/// Java `String.format(Locale.ROOT, "%.1f", float)`.
fn java_format_1f(v: f32) -> String {
    if v.is_nan() {
        return "NaN".into();
    }
    if v.is_infinite() {
        return if v.is_sign_negative() {
            "-Infinity".into()
        } else {
            "Infinity".into()
        };
    }
    if v == 0.0 {
        return if v.is_sign_negative() {
            "-0.0".into()
        } else {
            "0.0".into()
        };
    }
    if v.abs() >= 1e16 {
        let s = f64::from(v).to_string();
        if !s.contains(['e', 'E', '.']) {
            return format!("{s}.0");
        }
    }
    format!("{:.1}", f64::from(v))
}

/// Port of `clampRate`.
pub fn clamp_rate(v: f64) -> Result<f64, String> {
    let mut v = v as f32;
    if v.is_nan() || v.is_infinite() {
        return Ok(1.0);
    }
    if v < 0.1f32 {
        v = 0.1f32;
    }
    if v > 8f32 {
        v = 8f32;
    }
    Ok((java_round_f32(v * 100f32) as f32 / 100f32) as f64)
}

/// Port of `tuned`.
pub fn tuned(dx: f64, width: f64, dead_px: f64, base: f64) -> Result<f64, String> {
    let dx = dx as f32;
    let width = width as f32;
    let dead_px = dead_px as f32;
    let hold = clamp_rate(base)? as f32;
    if !(width > 0f32) || dx.is_nan() {
        return Ok(hold as f64);
    }
    let dead = if dead_px > 0f32 { dead_px } else { 0f32 };
    if dx.abs() <= dead {
        return Ok(hold as f64);
    }
    let signed = if dx > 0f32 { dx - dead } else { dx + dead };
    clamp_rate((hold + (signed / width) * SPAN) as f64)
}

/// Port of `capsule`.
pub fn capsule(rate: f64) -> Result<String, String> {
    let n = clamp_rate(rate)? as f32;
    Ok(format!("加速 {}×", java_format_1f(n)))
}

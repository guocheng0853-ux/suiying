//! The Rust port of `portables/home-nav-blend/com/guocheng/mediapocket/homenavblend/`.

#![forbid(unsafe_code)]

/// Port of `blend` (`portables/home-nav-blend/com/guocheng/mediapocket/homenavblend/HomeNavBlendRules.java:7`).
///
/// Java: `float u = t < 0f ? 0f : t > 1f ? 1f : t;` (NaN passes through), then each channel is
/// `Math.round(a + (b - a) * u)` in float, and the four channels are OR-ed as ints. `t` arrives
/// as an f64 carrying an exact f32 value, so narrowing it back is lossless.
pub fn blend(from: i64, to: i64, t: f64) -> Result<i64, String> {
    let t = t as f32;
    let u = if t < 0.0 {
        0.0
    } else if t > 1.0 {
        1.0
    } else {
        t
    };
    let from = from as i32;
    let to = to as i32;
    let argb = |v: i32, shift: u32| -> i32 { ((v as u32 >> shift) & 255) as i32 };
    let channel = |shift: u32| -> i32 {
        let a = argb(from, shift);
        let b = argb(to, shift);
        java_round_f32(a as f32 + (b - a) as f32 * u)
    };
    let out: i32 = (channel(24) << 24) | (channel(16) << 16) | (channel(8) << 8) | channel(0);
    Ok(out as i64)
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

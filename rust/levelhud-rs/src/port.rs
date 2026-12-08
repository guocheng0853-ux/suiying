//! The Rust port of `portables/level-hud/com/guocheng/mediapocket/levelhud/`.

#![forbid(unsafe_code)]

/// Java `Math.round(float)` = `(int) Math.floor(a + 0.5f)` with Infinity/NaN/range clamps.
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
    if x >= i32::MAX as f32 {
        return i32::MAX;
    }
    if x <= i32::MIN as f32 {
        return i32::MIN;
    }
    (x + 0.5f32).floor() as i32
}

fn dens(density: f64) -> f32 {
    let d = density as f32;
    if d <= 0f32 { 1f32 } else { d }
}

fn java_max_i32(a: i32, b: i32) -> i32 {
    if a >= b { a } else { b }
}

/// Port of `top`. All Java ints are i32 with wrap-on-overflow.
pub fn top(density: f64, cut_top: i64, portrait: bool) -> Result<i64, String> {
    let d = dens(density);
    let base = if portrait { 28f32 } else { 16f32 };
    let cut = java_max_i32(0, cut_top as i32);
    Ok(i64::from(cut.wrapping_add(java_round_f32(base * d))))
}

/// Port of `side`.
pub fn side(density: f64, cut: i64) -> Result<i64, String> {
    let d = dens(density);
    let a = java_round_f32(16f32 * d);
    let c = java_max_i32(0, cut as i32);
    let b = c.wrapping_add(java_round_f32(8f32 * d));
    Ok(i64::from(java_max_i32(a, b)))
}

/// Port of `x`.
pub fn x(host_w: i64, pill_w: i64, density: f64, cut_l: i64, cut_r: i64) -> Result<i64, String> {
    let left = side(density, cut_l)? as i32;
    let right = side(density, cut_r)? as i32;
    let host = host_w as i32;
    let pill = pill_w as i32;
    let safe = java_max_i32(0, host.wrapping_sub(left).wrapping_sub(right));
    let centered = java_max_i32(0, safe.wrapping_sub(pill)) / 2;
    Ok(i64::from(left.wrapping_add(centered)))
}

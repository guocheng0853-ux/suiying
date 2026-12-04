//! The Rust port of `portables/carousel/com/guocheng/mediapocket/carousel/`.

#![forbid(unsafe_code)]

fn as_i32(v: i64) -> i32 {
    v as i32
}

/// Java `Math.round(float)` → `(int) Math.floor(a + 0.5f)`; NaN → 0.
fn jround(x: f32) -> i32 {
    if x.is_nan() {
        return 0;
    }
    (f64::from(x) + 0.5).floor() as i32
}

/// Port of `target`.
pub fn target(
    offset: f64,
    velocity: f64,
    width: i64,
    minimum_velocity: i64,
) -> Result<i64, String> {
    let width = as_i32(width);
    if width <= 0 {
        return Ok(0);
    }
    let offset = offset as f32;
    let velocity = velocity as f32;
    let minimum_velocity = as_i32(minimum_velocity) as f32;
    let flick = velocity.abs() >= minimum_velocity
        && offset.abs() >= 24f32.min(width as f32 * 0.06);
    if flick {
        return Ok(if velocity < 0.0 { 1 } else { -1 });
    }
    Ok(
        if offset.abs() >= width as f32 * 0.24 {
            if offset < 0.0 {
                1
            } else {
                -1
            }
        } else {
            0
        },
    )
}

/// Port of `index`.
pub fn index(current: i64, step: i64, count: i64) -> Result<i64, String> {
    let current = as_i32(current);
    let step = as_i32(step);
    let count = as_i32(count);
    if count <= 0 {
        return Ok(0);
    }
    let mut next = (current + step) % count;
    if next < 0 {
        next += count;
    }
    Ok(next as i64)
}

/// Port of `duration`.
pub fn duration(from: f64, to: f64, width: i64, velocity: f64) -> Result<i64, String> {
    let width = as_i32(width);
    if width <= 0 {
        return Ok(220);
    }
    let from = from as f32;
    let to = to as f32;
    let velocity = velocity as f32;
    let distance = (to - from).abs();
    if distance < 1.0 {
        return Ok(0);
    }
    if velocity.abs() > 1.0 {
        let ms = jround(distance / velocity.abs() * 1000.0 * 1.5);
        return Ok(150i32.max(340i32.min(ms)) as i64);
    }
    let ms = jround(180.0 + 160.0 * distance / width as f32);
    Ok(180i32.max(340i32.min(ms)) as i64)
}

/// Port of `horizontal`.
pub fn horizontal(x: f64, y: f64, slop: i64) -> Result<bool, String> {
    let x = x as f32;
    let y = y as f32;
    let slop = as_i32(slop) as f32;
    Ok(x.abs() > slop && x.abs() > y.abs() * 1.2)
}

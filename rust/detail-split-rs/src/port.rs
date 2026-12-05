//! The Rust port of `portables/detail-split/com/guocheng/mediapocket/detailsplit/`.

#![forbid(unsafe_code)]

fn as_i32(v: i64) -> i32 {
    v as i32
}

/// Java `Math.round(float)` for non-negative: floor(x + 0.5f).
fn java_round_nonneg(x: f32) -> i32 {
    (x + 0.5f32).floor() as i32
}

/// Port of `restore`.
pub fn restore(saved_left: i64, saved_right: i64) -> Result<Vec<i64>, String> {
    let left = as_i32(saved_left).max(0);
    let right = as_i32(saved_right).max(0);
    Ok(vec![i64::from(left), i64::from(right)])
}

/// Port of `leftColumn`.
pub fn left_column(screen: i64, inset_l: i64, inset_r: i64, gap: i64) -> Result<i64, String> {
    let inset_l = as_i32(inset_l).max(0);
    let inset_r = as_i32(inset_r).max(0);
    let gap = as_i32(gap).max(0);
    let screen = as_i32(screen);
    let inner = (screen - inset_l - inset_r - gap).max(0);
    let mut poster = java_round_nonneg(inner as f32 * 0.36f32);
    let text = inner - poster;
    let text_floor = java_round_nonneg(inner as f32 * 0.50f32);
    if text < text_floor {
        poster = (inner - text_floor).max(0);
    }
    Ok(i64::from(inset_l + poster + gap))
}

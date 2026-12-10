//! The Rust port of `portables/trickplay-pick/com/guocheng/mediapocket/trickplaypick/`.

#![forbid(unsafe_code)]

/// Port of `pickIndex`.
pub fn pick_index(
    widths: Vec<i64>,
    heights: Vec<i64>,
    tile_ws: Vec<i64>,
    tile_hs: Vec<i64>,
    counts: Vec<i64>,
    intervals: Vec<i64>,
    target_width: i64,
) -> Result<i64, String> {
    let n = widths.len();
    let target = target_width as i32;
    let mut best: i32 = -1;
    for i in 0..n {
        let w = widths[i] as i32;
        let h = if i < heights.len() {
            heights[i] as i32
        } else {
            0
        };
        let tw = if i < tile_ws.len() {
            (tile_ws[i] as i32).max(1)
        } else {
            1
        };
        let th = if i < tile_hs.len() {
            (tile_hs[i] as i32).max(1)
        } else {
            1
        };
        let c = if i < counts.len() {
            counts[i] as i32
        } else {
            0
        };
        let iv = if i < intervals.len() {
            intervals[i] as i32
        } else {
            0
        };
        if w <= 0 || h <= 0 || c <= 0 || iv <= 0 {
            continue;
        }
        if tw < 1 || th < 1 {
            continue;
        }
        if best < 0
            || (w - target).wrapping_abs() < (widths[best as usize] as i32 - target).wrapping_abs()
        {
            best = i as i32;
        }
    }
    Ok(best as i64)
}

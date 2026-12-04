//! The Rust port of `portables/playback-failure/com/guocheng/mediapocket/playbackfailure/`.

#![forbid(unsafe_code)]

const SIDE: i32 = 24;
const MAX_WIDTH: i32 = 520;

fn as_i32(v: i64) -> i32 {
    v as i32
}

/// Port of `width`.
pub fn width(viewport: i64, left: i64, right: i64) -> Result<i64, String> {
    let viewport = as_i32(viewport);
    let left = as_i32(left);
    let right = as_i32(right);
    let w = viewport - 0i32.max(left) - 0i32.max(right) - SIDE * 2;
    Ok(MAX_WIDTH.min(0i32.max(w)) as i64)
}

/// Port of `bottom`.
pub fn bottom(height: i64, top: i64, inset: i64, controls: i64, panel: i64) -> Result<i64, String> {
    let height = as_i32(height);
    let top = as_i32(top);
    let inset = as_i32(inset);
    let controls = as_i32(controls);
    let panel = as_i32(panel);
    let base = 0i32.max(inset) + 24;
    let room = 0i32.max(height - 0i32.max(top) - 24 - base - 0i32.max(panel));
    let bump = if controls > 0 { controls + 12 } else { 0 };
    Ok((base + room.min(bump)) as i64)
}

/// Port of `title`.
pub fn title() -> Result<String, String> {
    Ok("暂时无法播放".into())
}

/// Port of `hint`.
pub fn hint() -> Result<String, String> {
    Ok("可以重新连接当前片源，或选择其他片源继续观看。".into())
}

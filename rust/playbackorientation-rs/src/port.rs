//! The Rust port of `portables/playback-orientation/com/guocheng/mediapocket/playbackorientation/`.

#![forbid(unsafe_code)]

/// `NONE = Integer.MIN_VALUE`.
const NONE: i64 = i32::MIN as i64;
/// `SENSOR_PORTRAIT = 7`.
const SENSOR_PORTRAIT: i64 = 7;
/// `SENSOR_LANDSCAPE = 6`.
const SENSOR_LANDSCAPE: i64 = 6;

/// Port of `forVideo` (`portables/playback-orientation/com/guocheng/mediapocket/playbackorientation/PlaybackOrientationRules.java:14`).
///
/// Java: `h > w * 1.05f` with `w` widened to `float` first, then the product in `float`, then `h`
/// widened to `float` for the comparison. Rust does the same steps in `f32`.
pub fn for_video(w: i64, h: i64) -> Result<i64, String> {
    if w <= 0 || h <= 0 {
        return Ok(NONE);
    }
    let limit = (w as f32) * 1.05_f32;
    Ok(if (h as f32) > limit {
        SENSOR_PORTRAIT
    } else {
        SENSOR_LANDSCAPE
    })
}

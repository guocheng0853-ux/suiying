//! The Rust port of `portables/track-contains/com/guocheng/mediapocket/trackcontains/`.

#![forbid(unsafe_code)]

/// Port of `contains`.
pub fn contains(ids: Vec<i64>, target: i64) -> Result<bool, String> {
    let target = target as i32;
    if target == -1 {
        return Ok(true);
    }
    for id in ids {
        if id as i32 == target {
            return Ok(true);
        }
    }
    Ok(false)
}

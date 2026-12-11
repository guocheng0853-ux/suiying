//! The Rust port of `portables/poster-sample/com/guocheng/mediapocket/postersample/`.

#![forbid(unsafe_code)]

/// Port of `trimDue`.
pub fn trim_due(now_ms: i64, next_ms: i64) -> Result<bool, String> {
    Ok(now_ms >= next_ms)
}

/// Port of `sampleSize`.
pub fn sample_size(source_width: i64, target_width: i64) -> Result<i64, String> {
    // Java int arithmetic — wrap like i32.
    let source_width = source_width as i32;
    let target_width = target_width as i32;
    if source_width <= 0 || target_width <= 0 {
        return Ok(1);
    }
    let mut sample: i32 = 1;
    while sample < 1024 && source_width / (sample * 2) >= target_width {
        sample *= 2;
    }
    Ok(sample as i64)
}

/// Port of `cacheBytes`.
pub fn cache_bytes(max_memory: i64) -> Result<i64, String> {
    if max_memory <= 0 {
        return Ok(8 * 1024 * 1024);
    }
    let mut cap = max_memory / 8;
    if cap < 8 * 1024 * 1024 {
        cap = 8 * 1024 * 1024;
    }
    if cap > i32::MAX as i64 {
        cap = i32::MAX as i64;
    }
    Ok(cap)
}

/// Port of `backdropWidth`.
pub fn backdrop_width(screen_width: i64) -> Result<i64, String> {
    let screen_width = screen_width as i32;
    Ok(if screen_width <= 0 {
        1
    } else {
        screen_width as i64
    })
}

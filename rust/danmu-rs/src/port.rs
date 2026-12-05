//! The Rust port of `portables/danmu/com/guocheng/mediapocket/danmu/`.

#![forbid(unsafe_code)]

/// Port of `clamp`.
pub fn clamp(v: i64, min: i64, max: i64) -> Result<i64, String> {
    let v = v as i32;
    let min = min as i32;
    let max = max as i32;
    Ok((if v < min {
        min
    } else if v > max {
        max
    } else {
        v
    }) as i64)
}

/// Port of `alpha`.
pub fn alpha(opacity: i64) -> Result<i64, String> {
    Ok(clamp(opacity, 0, 100)? * 255 / 100)
}

/// Port of `blocked`.
pub fn blocked(text: String, words: String) -> Result<bool, String> {
    if text.is_empty() {
        return Ok(true);
    }
    if words.trim().is_empty() {
        return Ok(false);
    }
    let hay = text.to_lowercase();
    for part in words.split(|c| matches!(c, ',' | '，' | ';' | '；' | '\n' | '\r')) {
        let w = part.trim().to_lowercase();
        if !w.is_empty() && hay.contains(&w) {
            return Ok(true);
        }
    }
    Ok(false)
}

/// Port of `clearTime`. Java float textWidth → f32 domain.
pub fn clear_time(text_width: f64, view_width: i64, travel: i64) -> Result<i64, String> {
    let text_width = text_width as f32;
    let view_width = view_width as i32;
    let travel = travel;
    let span = view_width as f32 + text_width;
    if span <= 1f32 {
        return Ok(travel);
    }
    // Java: Math.round(float) → int, then Math.max(1L, …)
    let rounded = (travel as f32 * text_width / span).round() as i32;
    Ok(1i64.max(rounded as i64))
}

/// Port of `clampSpeed`.
pub fn clamp_speed(speed_sec: f64) -> Result<f64, String> {
    let s = speed_sec as f32;
    let out = if s < 4f32 {
        4f32
    } else if s > 20f32 {
        20f32
    } else {
        s
    };
    Ok(out as f64)
}

/// Port of `normalizeMatch`.
pub fn normalize_match(r#match: String) -> Result<String, String> {
    Ok(if r#match == "manual" {
        "manual".into()
    } else {
        "auto".into()
    })
}

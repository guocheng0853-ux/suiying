//! The Rust port of `portables/emby-label/com/guocheng/mediapocket/embylabel/`.

#![forbid(unsafe_code)]

/// Port of `rating`.
pub fn rating(has_value: bool, value: f64) -> Result<String, String> {
    if !has_value || value <= 0.0 {
        return Ok(String::new());
    }
    Ok(format!("{:.1}", value))
}

/// Port of `line`.
pub fn line(
    r#type: String,
    season: i64,
    episode: i64,
    title: String,
    series: String,
    playback_position_ticks: i64,
) -> Result<String, String> {
    if r#type == "Episode" {
        let ep = if season > 0 && episode > 0 {
            format!("S{season}E{episode}")
        } else {
            String::new()
        };
        if !ep.is_empty() && !title.is_empty() {
            return Ok(format!("{ep} · {title}"));
        }
        if !ep.is_empty() {
            return Ok(ep);
        }
        if !series.is_empty() {
            return Ok(series);
        }
    }
    if playback_position_ticks > 0 {
        return Ok("续播".into());
    }
    Ok(String::new())
}

/// Port of `libraryTypeOk`.
pub fn library_type_ok(r#type: String) -> Result<bool, String> {
    if r#type.is_empty() {
        return Ok(true);
    }
    Ok(matches!(
        r#type.as_str(),
        "movies" | "tvshows" | "homevideos" | "boxsets" | "folders" | "mixed"
    ))
}

/// Port of `conflict`.
pub fn conflict(message: String) -> Result<bool, String> {
    Ok(message.starts_with("HTTP 409"))
}

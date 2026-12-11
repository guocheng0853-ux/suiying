//! The Rust port of `portables/media-badge/com/guocheng/mediapocket/mediabadge/`.

#![forbid(unsafe_code)]

/// Port of `resolution`.
pub fn resolution(w: i64, h: i64) -> Result<String, String> {
    // Java `int`: h*16/9 wraps on overflow (e.g. MAX_VALUE).
    let w = w as i32;
    let h = h as i32;
    let scaled = h.wrapping_mul(16).wrapping_div(9);
    let s = w.max(scaled);
    if s <= 0 {
        return Ok(String::new());
    }
    Ok(if s >= 3500 {
        "4K"
    } else if s >= 2400 {
        "2K"
    } else if s >= 1800 {
        "1080p"
    } else if s >= 1200 {
        "720p"
    } else {
        "标清"
    }
    .to_string())
}

/// Port of `videoCodec`.
pub fn video_codec(c: String) -> Result<String, String> {
    let v = c.to_lowercase();
    Ok(match v.as_str() {
        "hevc" | "h265" => "HEVC".to_string(),
        "h264" | "avc" => "H.264".to_string(),
        "av1" => "AV1".to_string(),
        "vp9" => "VP9".to_string(),
        "mpeg2video" => "MPEG-2".to_string(),
        _ => String::new(),
    })
}

/// Port of `channels`.
pub fn channels(n: i64, layout: String) -> Result<String, String> {
    let l = layout.to_lowercase();
    Ok(if l.starts_with("7.1") || n >= 8 {
        "7.1".to_string()
    } else if l.starts_with("5.1") || n == 6 {
        "5.1".to_string()
    } else if n == 2 || l == "stereo" {
        "立体声".to_string()
    } else if n == 1 || l == "mono" {
        "单声道".to_string()
    } else {
        String::new()
    })
}

/// Port of `audioCodec`.
pub fn audio_codec(c: String, profile: String) -> Result<String, String> {
    let v = c.to_lowercase();
    let p = profile.to_lowercase();
    Ok(if v == "truehd" {
        "TrueHD".to_string()
    } else if v == "eac3" {
        "DD+".to_string()
    } else if v == "ac3" {
        "杜比数字".to_string()
    } else if v.starts_with("dts") {
        if p.contains("ma") || p.contains("hd") {
            "DTS-HD".to_string()
        } else {
            "DTS".to_string()
        }
    } else if v == "flac" {
        "FLAC".to_string()
    } else if v == "aac" {
        "AAC".to_string()
    } else if v == "opus" {
        "Opus".to_string()
    } else {
        String::new()
    })
}

/// Port of `episodeLine`.
pub fn episode_line(
    runtime_ticks: i64,
    position_ticks: i64,
    played: bool,
) -> Result<String, String> {
    let total = runtime_ticks / 600_000_000;
    if played {
        return Ok(if total > 0 {
            format!("{total} 分钟 · 已看完")
        } else {
            "已看完".to_string()
        });
    }
    if position_ticks > 0 && runtime_ticks > position_ticks {
        let left = ((runtime_ticks - position_ticks) / 600_000_000).max(1);
        return Ok(format!("剩 {left} 分钟"));
    }
    Ok(if total > 0 {
        format!("{total} 分钟")
    } else {
        String::new()
    })
}

/// Port of `progress` (Java float → f64 on the wire).
pub fn progress(runtime_ticks: i64, position_ticks: i64, played: bool) -> Result<f64, String> {
    if played || runtime_ticks <= 0 || position_ticks <= 0 {
        return Ok(0.0);
    }
    let p = position_ticks as f32 / runtime_ticks as f32;
    Ok(p.max(0.02).min(1.0) as f64)
}

//! The Rust port of `portables/playback-review/com/guocheng/mediapocket/playbackreview/`.

#![forbid(unsafe_code)]

use regex::Regex;
use std::sync::OnceLock;

fn quality_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"(?i)(2160p|1080p|720p|480p|4K)").expect("quality"))
}

fn buffer_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    // Java Pattern \d → ASCII [0-9]
    RE.get_or_init(|| Regex::new(r"(?i)(?:缓冲|buffer)[^0-9]{0,8}([0-9]{1,3})%").expect("buffer"))
}

/// Port of `series`.
pub fn series(explicit: String) -> Result<bool, String> {
    let e = explicit;
    Ok(e.eq_ignore_ascii_case("series")
        || e.eq_ignore_ascii_case("Episode")
        || e.eq_ignore_ascii_case("Season"))
}

/// Port of `listTitle`.
pub fn list_title(series: bool) -> Result<String, String> {
    Ok(if series {
        "选集".into()
    } else {
        "版本".into()
    })
}

/// Port of `count`.
pub fn count(series: bool, n: i64) -> Result<String, String> {
    let n = n as i32;
    Ok(format!(
        "共 {}{}",
        n,
        if series { " 集" } else { " 个版本" }
    ))
}

/// Port of `version`.
pub fn version(
    title: String,
    name: String,
    resolution: String,
    quality: String,
) -> Result<String, String> {
    let t = if title.is_empty() { name } else { title };
    let blob = format!("{t} {resolution} {quality}");
    let mut q = if let Some(c) = quality_re().captures(&blob) {
        c.get(1).unwrap().as_str().to_uppercase()
    } else {
        String::new()
    };
    let lower = blob.to_lowercase();
    let upper = blob.to_uppercase();
    if lower.contains("dolby vision") {
        q.push_str(" · Dolby Vision");
    } else if upper.contains("HDR") {
        q.push_str(" · HDR");
    }
    if q.is_empty() {
        Ok(if t.is_empty() { "版本".into() } else { t })
    } else {
        // Java replaceAll("^ · ", "")
        Ok(if let Some(rest) = q.strip_prefix(" · ") {
            rest.to_string()
        } else {
            q
        })
    }
}

/// Port of `failure`.
pub fn failure(
    rendered: bool,
    terminal: bool,
    raw: String,
    premature: bool,
) -> Result<bool, String> {
    if terminal && premature {
        return Ok(true);
    }
    let s = raw.to_lowercase();
    Ok(terminal
        && (!rendered
            || s.contains("失败")
            || s.contains("超时")
            || s.contains("无法")
            || s.contains("error")))
}

/// Port of `feedbackVisible`.
pub fn feedback_visible(
    covered: bool,
    failure: bool,
    rendered: bool,
    terminal: bool,
    raw: String,
) -> Result<bool, String> {
    Ok(!covered && (failure || (!rendered && !terminal && !raw.trim().is_empty())))
}

/// Port of `failureMessage`.
pub fn failure_message(raw: String) -> Result<String, String> {
    if raw.contains("解码") || raw.contains("格式") {
        Ok("这个视频暂时无法播放，可以换个片源试试".into())
    } else {
        Ok("没连上这个片源，可以换一个试试".into())
    }
}

/// Port of `loading`.
pub fn loading(raw: String) -> Result<String, String> {
    if let Some(c) = buffer_re().captures(&raw) {
        let n: i32 = c.get(1).unwrap().as_str().parse().unwrap_or(0);
        Ok(format!("正在连接 · 已缓冲 {}%", n.min(100)))
    } else {
        Ok("正在连接…".into())
    }
}

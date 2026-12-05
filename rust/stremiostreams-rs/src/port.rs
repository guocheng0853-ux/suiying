//! The Rust port of `portables/stremio-streams/com/guocheng/mediapocket/stremiostreams/`.

#![forbid(unsafe_code)]

use regex::Regex;
use std::sync::OnceLock;

fn playable_url() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"(?i)^(https?|rtmp|rtsp)://.+").expect("PLAYABLE"))
}

fn http_url() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"(?i)^https?://.+").expect("HTTP"))
}

fn live_url() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"(?i)^(rtmp|rtsp)://.+").expect("LIVE"))
}

/// Port of `playable`.
pub fn playable(external_url: String, has_info_hash: bool, url: String) -> Result<bool, String> {
    if !external_url.is_empty() {
        return Ok(true);
    }
    if has_info_hash {
        return Ok(true);
    }
    Ok(playable_url().is_match(&url))
}

/// Port of `kind`.
pub fn kind(
    external_url: String,
    has_info_hash: bool,
    url: String,
    yt_id: String,
    nzb_url: String,
    proxy_headers: bool,
) -> Result<String, String> {
    if !external_url.is_empty() {
        return Ok("外部网页 · 不在应用内播放".into());
    }
    if has_info_hash {
        return Ok("P2P · 种子".into());
    }
    if http_url().is_match(&url) {
        return Ok(if proxy_headers {
            "直链 · 需请求头".into()
        } else {
            "直链".into()
        });
    }
    if live_url().is_match(&url) {
        return Ok("直播流".into());
    }
    if !yt_id.is_empty() {
        return Ok("YouTube · 本应用不支持".into());
    }
    if !nzb_url.is_empty() {
        return Ok("Usenet · 本应用不支持".into());
    }
    Ok("没有视频地址".into())
}

//! The Rust port of `portables/sniff/com/guocheng/mediapocket/sniff/`.

#![forbid(unsafe_code)]

use fancy_regex::Regex;
use std::sync::OnceLock;

fn media_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| {
        // fancy-regex: lookaround like Java Pattern.
        Regex::new(
            r"(?i)^https?://((?!https?://).){8,}?\.(m3u8|mp4|mkv|flv|m4a|mp3|aac|webm)(\?.*)?$|^https?://((?!https?://).*?)(video/tos|obj/tos)/.*",
        )
        .expect("MEDIA")
    })
}

fn noise_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| {
        Regex::new(
            r"(?i)\.(js|css|png|jpe?g|gif|webp|ico|svg|woff2?|ttf)(\?|$)|[?&](url|v|vid)=https?%3A|[?&](url|v)=https?://|/(ad|ads|adv|advert|guanggao)/|googlesyndication|doubleclick|cnzz|umeng|hm\.baidu",
        )
        .expect("NOISE")
    })
}

/// Port of `isMedia`.
pub fn is_media(url: String) -> Result<bool, String> {
    // Java null → false; empty string still runs the matchers.
    Ok(url.len() < 4096
        && !noise_re().is_match(&url).unwrap_or(false)
        && media_re().is_match(&url).unwrap_or(false))
}

/// Port of `parserTarget`.
pub fn parser_target(parser: String, page: String) -> Result<String, String> {
    Ok(format!("{parser}{page}"))
}

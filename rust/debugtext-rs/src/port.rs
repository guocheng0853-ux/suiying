//! The Rust port of `portables/debug-text/com/guocheng/mediapocket/debugtext/`.

#![forbid(unsafe_code)]

use regex::Regex;
use std::sync::OnceLock;

const ELLIPSIS: &str = "\u{2026}";

fn url_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    // Java `(?i)\b` without UNICODE_CHARACTER_CLASS ≈ ASCII word chars only.
    RE.get_or_init(|| {
        Regex::new(r#"(?i)(^|[^A-Za-z0-9_])(https?|rtsp|rtmp|magnet):(//)?([^/\s?#\"']*)[^\s\"']*"#)
            .expect("url sanitize")
    })
}

fn token_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| {
        Regex::new(r"(?i)(token|key|auth|sign|pwd|password|cookie)=([^&\s]+)")
            .expect("token sanitize")
    })
}

/// Port of `sanitize`.
pub fn sanitize(s: String) -> Result<String, String> {
    let rep_url = format!("$1$2:$3$4/{ELLIPSIS}");
    let s = url_re().replace_all(&s, rep_url.as_str());
    let rep_tok = format!("$1={ELLIPSIS}");
    let s = token_re().replace_all(&s, rep_tok.as_str());
    Ok(s.into_owned())
}

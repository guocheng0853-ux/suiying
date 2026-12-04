//! The Rust port of `portables/media-match/com/guocheng/mediapocket/mediamatch/`.

#![forbid(unsafe_code)]

use once_cell::sync::Lazy;
use regex::Regex;

static RE_EXT: Lazy<Regex> = Lazy::new(|| Regex::new(r"(?i)\.(mkv|mp4|avi|ts)$").unwrap());
static RE_EP_TAIL: Lazy<Regex> =
    Lazy::new(|| Regex::new(r"(?i)[ ._-]*S\d{1,2}E\d{1,3}.*$").unwrap());
static RE_BRACKETS: Lazy<Regex> = Lazy::new(|| Regex::new(r"[\[【][^\]】]*[\]】]").unwrap());
static RE_QUALITY: Lazy<Regex> = Lazy::new(|| {
    Regex::new(r"(?i)\b(2160p|1080p|720p|web-dl|bluray|hevc|x264|x265)\b.*$").unwrap()
});
static RE_YEAR_PAREN: Lazy<Regex> = Lazy::new(|| Regex::new(r"[（(]\d{4}[)）]").unwrap());
static RE_DOT_UNDERSCORE: Lazy<Regex> = Lazy::new(|| Regex::new(r"[._]").unwrap());
// Java Pattern `\s` without UNICODE_CHARACTER_CLASS is ASCII-only whitespace.
static RE_SPACES: Lazy<Regex> = Lazy::new(|| Regex::new(r"[ \t\n\x0B\f\r]+").unwrap());
// Java `\p{Punct}` is Unicode punctuation; `\s` stays ASCII-only.
static RE_KEY_STRIP: Lazy<Regex> =
    Lazy::new(|| Regex::new(r"[\p{Punct} \t\n\x0B\f\r]").unwrap());
static RE_IMDB: Lazy<Regex> = Lazy::new(|| Regex::new(r"tt\d{5,12}").unwrap());
static RE_EPISODE: Lazy<Regex> = Lazy::new(|| Regex::new(r"(?i)S(\d{1,2})E(\d{1,3})").unwrap());

/// Port of `clean`.
pub fn clean(title: String) -> Result<String, String> {
    let mut s = title;
    s = RE_EXT.replace(&s, "").into_owned();
    s = RE_EP_TAIL.replace(&s, "").into_owned();
    s = RE_BRACKETS.replace_all(&s, "").into_owned();
    s = RE_QUALITY.replace(&s, "").into_owned();
    s = RE_YEAR_PAREN.replace_all(&s, "").into_owned();
    s = RE_DOT_UNDERSCORE.replace_all(&s, " ").into_owned();
    s = RE_SPACES.replace_all(&s, " ").into_owned();
    Ok(s.trim().to_string())
}

/// Port of `key`.
pub fn key(name: String) -> Result<String, String> {
    let cleaned = clean(name)?;
    let lower = cleaned.to_lowercase();
    Ok(RE_KEY_STRIP.replace_all(&lower, "").into_owned())
}

/// Port of `imdb`.
pub fn imdb(value: String) -> Result<String, String> {
    Ok(RE_IMDB
        .find(&value)
        .map(|m| m.as_str().to_string())
        .unwrap_or_default())
}

/// Port of `episode`.
pub fn episode(value: String) -> Result<Vec<i64>, String> {
    if let Some(caps) = RE_EPISODE.captures(&value) {
        let s: i64 = caps[1].parse().unwrap_or(1);
        let e: i64 = caps[2].parse().unwrap_or(1);
        return Ok(vec![s, e]);
    }
    Ok(vec![1, 1])
}

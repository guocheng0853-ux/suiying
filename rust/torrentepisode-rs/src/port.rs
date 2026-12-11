//! The Rust port of `portables/torrent-episode/com/guocheng/mediapocket/torrentepisode/`.

#![forbid(unsafe_code)]

use fancy_regex::Regex;

/// Port of `episode` (`portables/torrent-episode/com/guocheng/mediapocket/torrentepisode/TorrentEpisodeRules.java:9`).
///
/// Java's `(?i)` without UNICODE_CASE folds only ASCII, and `\d` is `[0-9]`, so the port writes
/// `[Ss]`, `[Ee]`, `[Xx]` and `[0-9]` explicitly instead of relying on Unicode folding. The
/// lookbehind and lookahead need `fancy-regex`.
pub fn episode(title: String, season: i64, episode: i64) -> Result<bool, String> {
    let main = Regex::new(
        r"(?<![A-Za-z0-9])(?:[Ss]([0-9]{1,2})[Ee]([0-9]{1,3})|([0-9]{1,2})[Xx]([0-9]{1,3}))(?![A-Za-z0-9])",
    )
    .map_err(|e| e.to_string())?;
    let rest_blocks =
        Regex::new(r"^(?:[ ._-]*(?:[Ee][0-9]|[Ss][0-9]|[0-9]{1,2}[Xx][0-9])|[-+][0-9])")
            .map_err(|e| e.to_string())?;

    let mut found = main.captures_iter(&title);
    let first = match found.next() {
        None => return Ok(false),
        Some(caps) => caps.map_err(|e| e.to_string())?,
    };
    let group = |i: usize| first.get(i).map_or("", |g| g.as_str());
    let (s_text, e_text) = if first.get(1).is_some() {
        (group(1), group(2))
    } else {
        (group(3), group(4))
    };
    let s: i64 = s_text.parse().map_err(|_| "parseInt".to_string())?;
    let e: i64 = e_text.parse().map_err(|_| "parseInt".to_string())?;

    let end = first.get(0).map_or(0, |m| m.end());
    let rest = &title[end..];
    if rest_blocks.is_match(rest).map_err(|e| e.to_string())? {
        return Ok(false);
    }
    Ok(s == season && e == episode && found.next().is_none())
}

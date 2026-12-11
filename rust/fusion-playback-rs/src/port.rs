//! The Rust port of `portables/fusion-playback/com/guocheng/mediapocket/fusionplayback/`.

#![forbid(unsafe_code)]

use regex::Regex;
use std::sync::LazyLock;

static EXT: LazyLock<Regex> = LazyLock::new(|| Regex::new(r"(?i)\.(mkv|mp4|avi|ts|m4v)$").unwrap());
static SE: LazyLock<Regex> = LazyLock::new(|| Regex::new(r"(?i)S([0-9]+)E([0-9]+)").unwrap());
static SEASON: LazyLock<Regex> = LazyLock::new(|| {
    Regex::new(
        r"(?i)(?:第\s*([零〇一二两三四五六七八九十百0-9]+)\s*季|(?:Season\s+|\bS)([0-9]+)\b)",
    )
    .unwrap()
});
static EP_CN: LazyLock<Regex> =
    LazyLock::new(|| Regex::new(r"第\s*([零〇一二两三四五六七八九十百0-9]+)\s*集").unwrap());
static EP_EN: LazyLock<Regex> = LazyLock::new(|| {
    Regex::new(r"(?i)^\s*(?:EP?|Episode\s*)?([0-9]{1,3})(?:\s*集|\.(?:mkv|mp4|ts)|\s*$)").unwrap()
});

/// Java Pattern `\s` without UNICODE_CHARACTER_CLASS.
static ASCII_WS: LazyLock<Regex> = LazyLock::new(|| Regex::new(r"[ \t\n\x0B\f\r]+").unwrap());

/// Port of `episodeKey`.
pub fn episode_key(name: String) -> Result<String, String> {
    let value = EXT.replace_all(&name, "").trim().to_string();
    if let Some(m) = SE.captures(&value) {
        let s: i32 = m.get(1).unwrap().as_str().parse().unwrap_or(0);
        let e: i32 = m.get(2).unwrap().as_str().parse().unwrap_or(0);
        return Ok(format!("s{s}e{e}"));
    }
    // Locale.ROOT lowercasing for ASCII; keep non-ASCII case as Rust to_lowercase.
    let lower = value.to_lowercase();
    Ok(ASCII_WS.replace_all(&lower, "").into_owned())
}

/// Port of `sameFilm`.
pub fn same_film(
    candidate_key: String,
    candidate_year: String,
    wanted_key: String,
    wanted_year: String,
) -> Result<bool, String> {
    Ok(candidate_key == wanted_key
        && (wanted_year.is_empty()
            || (!candidate_year.is_empty() && wanted_year == candidate_year)))
}

/// Port of `number`.
pub fn number(text: String) -> Result<i64, String> {
    if let Ok(n) = text.parse::<i32>() {
        return Ok(n as i64);
    }
    let digits = "零一二三四五六七八九";
    let text = text.replace('〇', "零").replace('两', "二");
    let mut total: i32 = 0;
    let mut current: i32 = 0;
    if !text.contains('十') && !text.contains('百') {
        for c in text.chars() {
            let n = match digits.find(c) {
                Some(i) => i as i32,
                None => return Ok(-1),
            };
            total = total.wrapping_mul(10).wrapping_add(n);
        }
        return Ok(total as i64);
    }
    for c in text.chars() {
        if let Some(i) = digits.find(c) {
            current = i as i32;
        } else if c == '十' || c == '百' {
            let unit = if c == '十' { 10 } else { 100 };
            let base = if current == 0 { 1 } else { current };
            total = total.wrapping_add(base.wrapping_mul(unit));
            current = 0;
        } else {
            return Ok(-1);
        }
    }
    Ok(total.wrapping_add(current) as i64)
}

fn episode_inner(text: &str, context: &str) -> [i32; 2] {
    if let Some(se) = SE.captures(text) {
        let s = number(se.get(1).unwrap().as_str().to_string()).unwrap_or(-1) as i32;
        let n = number(se.get(2).unwrap().as_str().to_string()).unwrap_or(-1) as i32;
        return [s, n];
    }
    let combined = format!("{text} {context}");
    let s = if let Some(season) = SEASON.captures(&combined) {
        let raw = season
            .get(1)
            .map(|m| m.as_str())
            .or_else(|| season.get(2).map(|m| m.as_str()))
            .unwrap_or("");
        number(raw.to_string()).unwrap_or(-1) as i32
    } else {
        -1
    };
    if let Some(ep) = EP_CN.captures(text) {
        let n = number(ep.get(1).unwrap().as_str().to_string()).unwrap_or(-1) as i32;
        return [s, n];
    }
    if let Some(ep) = EP_EN.captures(text) {
        let n = number(ep.get(1).unwrap().as_str().to_string()).unwrap_or(-1) as i32;
        return [s, n];
    }
    [s, -1]
}

/// Port of `episode`.
pub fn episode(text: String, context: String) -> Result<Vec<i64>, String> {
    let [s, n] = episode_inner(&text, &context);
    Ok(vec![s as i64, n as i64])
}

/// Port of `sameEpisode`.
pub fn same_episode(wanted: String, candidate: String, flag: String) -> Result<bool, String> {
    let a = episode_inner(&wanted, "");
    let b = episode_inner(&candidate, &flag);
    if a[1] > 0 && b[1] > 0 {
        return Ok(a[0] >= 0 && b[0] >= 0 && a[0] == b[0] && a[1] == b[1]);
    }
    Ok(episode_key(wanted)? == episode_key(candidate)?)
}

/// Port of `differentEpisode`.
pub fn different_episode(wanted: String, candidate: String, flag: String) -> Result<bool, String> {
    let a = episode_inner(&wanted, "");
    let b = episode_inner(&candidate, &flag);
    Ok(a[1] > 0 && b[1] > 0 && (a[1] != b[1] || (a[0] >= 0 && b[0] >= 0 && a[0] != b[0])))
}

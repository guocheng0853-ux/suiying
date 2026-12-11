//! The Rust port of `portables/episode-actions/com/guocheng/mediapocket/episodeactions/`.

#![forbid(unsafe_code)]

use regex::Regex;
use std::sync::OnceLock;

const SEGMENT: i64 = 30;

pub fn segments_flat(count: i64) -> Result<Vec<i64>, String> {
    // Java uses int arithmetic: (count + SEGMENT - 1) / SEGMENT * 2 can wrap negative.
    let count = count as i32;
    if count <= SEGMENT as i32 {
        return Ok(Vec::new());
    }
    let n = count.wrapping_add(SEGMENT as i32 - 1) / (SEGMENT as i32);
    let size = n.wrapping_mul(2);
    if size < 0 {
        return Err(format!("NegativeArraySizeException: {size}"));
    }
    let mut out = Vec::with_capacity(size as usize);
    let mut from = 0i32;
    while from < count {
        out.push(from as i64);
        out.push(count.min(from + SEGMENT as i32) as i64);
        from = from.wrapping_add(SEGMENT as i32);
    }
    Ok(out)
}

pub fn segment_label(from: i64, to: i64) -> Result<String, String> {
    // Java: (from + 1) + "-" + to with int overflow (MAX+1 -> MIN).
    let from = from as i32;
    let to = to as i32;
    Ok(format!("{}-{}", from.wrapping_add(1), to))
}

pub fn segment_at(count: i64, position: i64) -> Result<i64, String> {
    let count = count as i32;
    let position = position as i32;
    if count <= SEGMENT as i32 || position < 0 {
        return Ok(-1);
    }
    let index = position / (SEGMENT as i32);
    let last = (count - 1) / (SEGMENT as i32);
    Ok(i64::from(if index > last { last } else { index }))
}

pub fn in_season(has_season: bool, video_season: i64, season: i64) -> Result<bool, String> {
    let video_season = video_season as i32;
    let season = season as i32;
    if season < 0 {
        return Ok(true);
    }
    Ok(has_season && video_season == season)
}

pub fn key(r#type: String, parent: String) -> Result<String, String> {
    Ok(format!("{type}|{parent}"))
}

pub fn belongs(video_ids: Vec<String>, parent: String, episode: String) -> Result<bool, String> {
    if parent.is_empty() || episode.is_empty() || parent == episode {
        return Ok(false);
    }
    if video_ids.iter().any(|id| id == &episode) {
        return Ok(true);
    }
    // Java: episode.matches(Pattern.quote(parent) + ":[0-9]+:[0-9]+")
    let prefix = format!("{parent}:");
    let Some(rest) = episode.strip_prefix(&prefix) else {
        return Ok(false);
    };
    static TAIL: OnceLock<Regex> = OnceLock::new();
    let re = TAIL.get_or_init(|| Regex::new(r"\A[0-9]+:[0-9]+\z").unwrap());
    Ok(re.is_match(rest))
}

pub fn index_of(ids: Vec<String>, id: String) -> Result<i64, String> {
    for (i, x) in ids.iter().enumerate() {
        if x == &id {
            return Ok(i as i64);
        }
    }
    Ok(-1)
}

fn compact_ws(s: &str) -> String {
    static RE: OnceLock<Regex> = OnceLock::new();
    let re = RE.get_or_init(|| Regex::new(r"\s+").unwrap());
    re.replace_all(s, "").into_owned()
}

pub fn repeats_episode(
    title: String,
    prefix: String,
    episode: i64,
    has_season: bool,
    season: i64,
) -> Result<bool, String> {
    let episode = episode as i32;
    let season = season as i32;
    let compact = compact_ws(&title);
    if !prefix.is_empty() && compact == compact_ws(&prefix) {
        return Ok(true);
    }
    if episode > 0 && compact == format!("第{episode}集") {
        return Ok(true);
    }
    if has_season && episode > 0 {
        let season_label = format!("第{season}季");
        if compact == format!("{season_label}第{episode}集")
            || compact == format!("{season_label}·第{episode}集")
        {
            return Ok(true);
        }
    }
    Ok(false)
}

pub fn label_prefix(
    has_season: bool,
    has_episode_field: bool,
    season: i64,
    episode: i64,
    stremio_fallback: String,
) -> Result<String, String> {
    let season = season as i32;
    let episode = episode as i32;
    if has_season && has_episode_field {
        return Ok(format!("第 {season} 季 · 第 {episode} 集"));
    }
    if episode > 0 {
        return Ok(format!("第 {episode} 集"));
    }
    if stremio_fallback.is_empty() {
        Ok("剧集".into())
    } else {
        Ok(stremio_fallback)
    }
}

pub fn label(
    title: String,
    has_season: bool,
    has_episode_field: bool,
    season: i64,
    episode: i64,
    stremio_fallback: String,
) -> Result<String, String> {
    let mut prefix = label_prefix(
        has_season,
        has_episode_field,
        season,
        episode,
        stremio_fallback,
    )?;
    if prefix.is_empty() {
        prefix = "剧集".into();
    }
    if title.is_empty()
        || repeats_episode(title.clone(), prefix.clone(), episode, has_season, season)?
    {
        return Ok(prefix);
    }
    Ok(format!("{prefix} · {title}"))
}

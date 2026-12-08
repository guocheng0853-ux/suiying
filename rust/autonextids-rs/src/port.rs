//! The Rust port of `portables/auto-next-ids/com/guocheng/mediapocket/autonextids/`.

#![forbid(unsafe_code)]

use regex::Regex;
use std::sync::OnceLock;

fn id_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"^(.+):([0-9]+):([0-9]+)$").expect("id re"))
}

pub fn index_of(ids: Vec<String>, current: String) -> Result<i64, String> {
    for (i, id) in ids.iter().enumerate() {
        if id == &current {
            return Ok(i as i64);
        }
    }
    Ok(-1)
}

pub fn next_in_list(ids: Vec<String>, current: String) -> Result<String, String> {
    let i = index_of(ids.clone(), current)?;
    if i < 0 {
        return Ok(String::new());
    }
    let next = i + 1;
    if next as usize >= ids.len() {
        return Ok(String::new());
    }
    Ok(ids[next as usize].clone())
}

pub fn next_by_season_episode(
    ids: Vec<String>,
    seasons: Vec<i64>,
    episodes: Vec<i64>,
    current: String,
) -> Result<String, String> {
    if current.is_empty() {
        return Ok(String::new());
    }
    let n = ids.len().min(seasons.len()).min(episodes.len());
    let Some(caps) = id_re().captures(&current) else {
        return Ok(String::new());
    };
    let s: i64 = caps.get(2).unwrap().as_str().parse().unwrap_or(0);
    let e: i64 = caps.get(3).unwrap().as_str().parse().unwrap_or(0);
    for i in 0..n {
        if seasons[i] == s && episodes[i] == e + 1 {
            return Ok(ids[i].clone());
        }
    }
    Ok(String::new())
}

pub fn next(
    ids: Vec<String>,
    seasons: Vec<i64>,
    episodes: Vec<i64>,
    current: String,
) -> Result<String, String> {
    let a = next_in_list(ids.clone(), current.clone())?;
    if !a.is_empty() {
        return Ok(a);
    }
    next_by_season_episode(ids, seasons, episodes, current)
}

pub fn label(
    ids: Vec<String>,
    labels: Vec<String>,
    id: String,
    fallback: String,
) -> Result<String, String> {
    let n = ids.len().min(labels.len());
    for i in 0..n {
        if ids[i] == id {
            if labels[i].is_empty() {
                return Ok(fallback);
            }
            return Ok(labels[i].clone());
        }
    }
    Ok(fallback)
}

//! The Rust port of `portables/magnet-choose/com/guocheng/mediapocket/magnetchoose/`.

#![forbid(unsafe_code)]

use std::sync::OnceLock;

use regex::Regex;

static VIDEO: OnceLock<Regex> = OnceLock::new();
static SE: OnceLock<Regex> = OnceLock::new();
static SEASON: OnceLock<Regex> = OnceLock::new();
static EP_CN: OnceLock<Regex> = OnceLock::new();
static EP_EN: OnceLock<Regex> = OnceLock::new();

fn video() -> &'static Regex {
    VIDEO.get_or_init(|| {
        Regex::new(r"(?i)\.(mkv|mp4|avi|webm|ts|m2ts|mov|wmv|flv)$").expect("VIDEO")
    })
}

fn se() -> &'static Regex {
    SE.get_or_init(|| Regex::new(r"(?i)S([0-9]+)E([0-9]+)").expect("SE"))
}

fn season_re() -> &'static Regex {
    SEASON.get_or_init(|| {
        Regex::new(
            r"(?i)(?:第\s*([零〇一二两三四五六七八九十百0-9]+)\s*季|(?:Season\s+|\bS)([0-9]+)\b)",
        )
        .expect("SEASON")
    })
}

fn ep_cn() -> &'static Regex {
    EP_CN.get_or_init(|| {
        Regex::new(r"第\s*([零〇一二两三四五六七八九十百0-9]+)\s*集").expect("EP_CN")
    })
}

fn ep_en() -> &'static Regex {
    EP_EN.get_or_init(|| {
        Regex::new(r"(?i)^\s*(?:EP?|Episode\s*)?([0-9]{1,3})(?:\s*集|\.(?:mkv|mp4|ts)|\s*$)")
            .expect("EP_EN")
    })
}

fn number(text: &str) -> i32 {
    if let Ok(n) = text.parse::<i32>() {
        return n;
    }
    let digits = "零一二三四五六七八九";
    let text = text.replace('〇', "零").replace('两', "二");
    let mut total = 0i32;
    let mut current = 0i32;
    if !text.contains('十') && !text.contains('百') {
        for c in text.chars() {
            let Some(n) = digits.chars().position(|d| d == c) else {
                return -1;
            };
            total = total * 10 + n as i32;
        }
        return total;
    }
    for c in text.chars() {
        if let Some(n) = digits.chars().position(|d| d == c) {
            current = n as i32;
        } else if c == '十' || c == '百' {
            total += (if current == 0 { 1 } else { current }) * (if c == '十' { 10 } else { 100 });
            current = 0;
        } else {
            return -1;
        }
    }
    total + current
}

/// `{season, number}`; season -1 / number -1 when missing.
fn episode(text: &str, context: &str) -> (i32, i32) {
    if let Some(c) = se().captures(text) {
        return (
            number(c.get(1).unwrap().as_str()),
            number(c.get(2).unwrap().as_str()),
        );
    }
    let joined = format!("{text} {context}");
    let s = season_re()
        .captures(&joined)
        .map(|c| {
            let g1 = c.get(1).map(|m| m.as_str());
            let g2 = c.get(2).map(|m| m.as_str());
            number(g1.unwrap_or_else(|| g2.unwrap_or("")))
        })
        .unwrap_or(-1);
    if let Some(c) = ep_cn().captures(text) {
        return (s, number(c.get(1).unwrap().as_str()));
    }
    if let Some(c) = ep_en().captures(text) {
        return (s, number(c.get(1).unwrap().as_str()));
    }
    (s, -1)
}

fn pick(
    video: &[bool],
    got_number: &[i32],
    got_season: &[i32],
    sizes: &[i64],
    want_number: i32,
    want_season: i32,
) -> i64 {
    if want_number <= 0 {
        return -1;
    }
    let mut videos = 0i32;
    let mut best: i64 = -1;
    let mut best_size: i64 = -1;
    for i in 0..video.len() {
        if !video[i] {
            continue;
        }
        videos += 1;
        if got_number[i] != want_number {
            continue;
        }
        if want_season >= 0 && got_season[i] >= 0 && want_season != got_season[i] {
            continue;
        }
        let size = sizes[i];
        if size > best_size {
            best_size = size;
            best = i as i64;
        }
    }
    if videos <= 1 { -1 } else { best }
}

/// Port of `choose` (`MagnetChooseRules.java`).
pub fn choose(
    paths: Vec<String>,
    sizes: Vec<i64>,
    episode_text: String,
    context: String,
) -> Result<i64, String> {
    if paths.is_empty() {
        return Ok(-1);
    }
    let (want_season, want_number) = episode(&episode_text, &context);
    let n = paths.len();
    let mut video_flags = vec![false; n];
    let mut num = vec![0i32; n];
    let mut season = vec![0i32; n];
    let mut size = vec![0i64; n];
    for i in 0..n {
        let path = paths[i].as_str();
        if !video().is_match(path) {
            continue;
        }
        video_flags[i] = true;
        let slash = path.rfind('/').map(|j| j as isize).unwrap_or(-1);
        let bslash = path.rfind('\\').map(|j| j as isize).unwrap_or(-1);
        let cut = slash.max(bslash) + 1;
        let name = &path[cut as usize..];
        let folder = if path.len() > name.len() {
            &path[..path.len() - name.len()]
        } else {
            ""
        };
        let (got_season, got_number) = episode(name, folder);
        num[i] = got_number;
        season[i] = got_season;
        size[i] = if i < sizes.len() { sizes[i] } else { 0 };
    }
    Ok(pick(
        &video_flags,
        &num,
        &season,
        &size,
        want_number,
        want_season,
    ))
}

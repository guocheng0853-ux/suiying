//! The Rust port of `portables/fusion-rerooutes/com/guocheng/mediapocket/fusionrerooutes/`.

#![forbid(unsafe_code)]

use std::collections::HashSet;
use std::sync::OnceLock;

use regex::Regex;

const ALT_MAX: usize = 3;

static EXT: OnceLock<Regex> = OnceLock::new();
static SE: OnceLock<Regex> = OnceLock::new();
static SEASON: OnceLock<Regex> = OnceLock::new();
static EP_CN: OnceLock<Regex> = OnceLock::new();
static EP_EN: OnceLock<Regex> = OnceLock::new();
static ASCII_WS: OnceLock<Regex> = OnceLock::new();

fn ext() -> &'static Regex {
    EXT.get_or_init(|| Regex::new(r"(?i)\.(mkv|mp4|avi|ts|m4v)$").expect("EXT"))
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
fn ascii_ws() -> &'static Regex {
    ASCII_WS.get_or_init(|| Regex::new(r"[ \t\n\x0B\f\r]+").expect("ASCII_WS"))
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

fn episode_key(name: &str) -> String {
    let value = ext().replace_all(name, "").trim().to_string();
    if let Some(m) = se().captures(&value) {
        let s: i32 = m.get(1).unwrap().as_str().parse().unwrap_or(0);
        let e: i32 = m.get(2).unwrap().as_str().parse().unwrap_or(0);
        return format!("s{s}e{e}");
    }
    let lower = value.to_lowercase();
    ascii_ws().replace_all(&lower, "").into_owned()
}

fn usable(value: &str) -> bool {
    let t = value.trim();
    !t.is_empty() && !t.to_lowercase().starts_with("magnet:")
}

fn row3(row: &[String]) -> Option<[String; 3]> {
    if row.len() < 3 {
        return None;
    }
    Some([row[0].clone(), row[1].clone(), row[2].clone()])
}

/// Port of `sameDetailRoutes`.
pub fn same_detail_routes(
    choices: Vec<Vec<String>>,
    wanted: String,
    title: String,
    episodic: bool,
) -> Result<Vec<Vec<String>>, String> {
    if !episodic {
        let mut copy = Vec::new();
        for row in choices {
            if let Some(r) = row3(&row) {
                copy.push(r.to_vec());
            }
        }
        return Ok(copy);
    }
    let mut out = Vec::new();
    let expected = episode(&wanted, "");
    for row in choices {
        let Some(r) = row3(&row) else {
            continue;
        };
        let actual = episode(&r[1], &format!("{} {}", r[0], title));
        if expected.0 >= 0 && actual.0 >= 0 && expected.0 != actual.0 {
            continue;
        }
        if expected.1 > 0 && actual.1 > 0 {
            if expected.1 == actual.1 {
                out.push(r.to_vec());
            }
        } else if !wanted.is_empty() && episode_key(&wanted) == episode_key(&r[1]) {
            out.push(r.to_vec());
        }
    }
    Ok(out)
}

/// Port of `refreshSameRoute`.
pub fn refresh_same_route(
    flag: String,
    name: String,
    value: String,
    refreshed: Vec<Vec<String>>,
) -> Result<Vec<Vec<String>>, String> {
    let original = vec![vec![flag.clone(), name, value]];
    let mut match_row: Option<[String; 3]> = None;
    for candidate in refreshed {
        let Some(r) = row3(&candidate) else {
            continue;
        };
        if r[0] != flag || !usable(&r[2]) {
            continue;
        }
        if let Some(ref m) = match_row {
            if m[2] != r[2] {
                return Ok(original);
            }
        }
        match_row = Some(r);
    }
    Ok(match match_row {
        None => original,
        Some(m) => vec![m.to_vec()],
    })
}

/// Port of `alternatives`.
pub fn alternatives(
    refreshed: Vec<Vec<String>>,
    current_flag: String,
) -> Result<Vec<Vec<String>>, String> {
    let mut out = Vec::new();
    let mut seen = HashSet::new();
    for candidate in refreshed {
        let Some(r) = row3(&candidate) else {
            continue;
        };
        if r[0] == current_flag || !usable(&r[2]) {
            continue;
        }
        let key = format!("{}\n{}", r[0], r[2]);
        if !seen.insert(key) {
            continue;
        }
        out.push(r.to_vec());
        if out.len() == ALT_MAX {
            break;
        }
    }
    Ok(out)
}

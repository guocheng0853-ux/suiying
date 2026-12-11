//! The Rust port of `portables/fusion-routes/com/guocheng/mediapocket/fusionroutes/`.

#![forbid(unsafe_code)]

use std::collections::HashSet;
use std::sync::OnceLock;

use regex::Regex;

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

fn same_episode(wanted: &str, candidate: &str, flag: &str) -> bool {
    let (a_s, a_n) = episode(wanted, "");
    let (b_s, b_n) = episode(candidate, flag);
    if a_n > 0 && b_n > 0 {
        return a_s >= 0 && b_s >= 0 && a_s == b_s && a_n == b_n;
    }
    episode_key(wanted) == episode_key(candidate)
}

/// Port of `routeList`.
pub fn route_list(
    flag_text: String,
    group_text: String,
    wanted: String,
    episodic: bool,
    confirmed_only: bool,
    title: String,
) -> Result<Vec<Vec<String>>, String> {
    let mut out: Vec<Vec<String>> = Vec::new();
    let flags: Vec<&str> = flag_text.split("$$$").collect();
    let groups: Vec<&str> = group_text.split("$$$").collect();
    for (g, group) in groups.iter().enumerate() {
        for encoded in group.split('#') {
            let mut parts = encoded.splitn(2, '$');
            let Some(name) = parts.next() else {
                continue;
            };
            let Some(value) = parts.next() else {
                continue;
            };
            if value.is_empty() {
                continue;
            }
            let flag = if g < flags.len() {
                flags[g].to_string()
            } else {
                format!("线路 {}", g + 1)
            };
            if episodic
                && confirmed_only
                && !same_episode(&wanted, name, &format!("{flag} {title}"))
            {
                continue;
            }
            out.push(vec![flag, name.to_string(), value.to_string()]);
            if out.len() >= 1000 {
                return Ok(out);
            }
        }
    }
    Ok(out)
}

/// Port of `alternatives`.
pub fn alternatives(
    flags: String,
    groups: String,
    selected_name: String,
    selected_value: String,
) -> Result<Vec<Vec<String>>, String> {
    let mut out: Vec<Vec<String>> = Vec::new();
    let mut seen = HashSet::new();
    seen.insert(selected_value);
    let key = episode_key(&selected_name);
    let names: Vec<&str> = flags.split("$$$").collect();
    let lines: Vec<&str> = groups.split("$$$").collect();
    for (g, line) in lines.iter().enumerate() {
        if out.len() >= 3 {
            break;
        }
        for item in line.split('#') {
            let mut parts = item.splitn(2, '$');
            let Some(name) = parts.next() else {
                continue;
            };
            let Some(value) = parts.next() else {
                continue;
            };
            if value.is_empty() || key.is_empty() || key != episode_key(name) {
                continue;
            }
            if !seen.insert(value.to_string()) {
                continue;
            }
            let flag = if g < names.len() {
                names[g].to_string()
            } else {
                format!("线路 {}", g + 1)
            };
            out.push(vec![flag, name.to_string(), value.to_string()]);
            if out.len() >= 3 {
                break;
            }
        }
    }
    Ok(out)
}

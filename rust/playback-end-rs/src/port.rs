//! The Rust port of `portables/playback-end/com/guocheng/mediapocket/playback/`.

#![forbid(unsafe_code)]

use regex::Regex;
use std::sync::LazyLock;

const VLC_ENDED: i32 = 6;

fn as_i32(v: i64) -> i32 {
    v as i32
}

static SUP_WORD: LazyLock<Regex> = LazyLock::new(|| Regex::new(r".*\bsup\b.*").unwrap());

/// Java `replaceAll("/[0-9a-fA-F]{16,}(?=/|$)", "/{id}")` without lookaround.
fn replace_hex_ids(s: &str) -> String {
    let chars: Vec<char> = s.chars().collect();
    let mut out = String::with_capacity(s.len());
    let mut i = 0;
    while i < chars.len() {
        if chars[i] == '/' {
            let start = i + 1;
            let mut j = start;
            while j < chars.len() && chars[j].is_ascii_hexdigit() {
                j += 1;
            }
            if j - start >= 16 && (j == chars.len() || chars[j] == '/') {
                out.push_str("/{id}");
                i = j;
                continue;
            }
        }
        out.push(chars[i]);
        i += 1;
    }
    out
}

/// Java `replaceAll("/\\d+(?=/|$)", "/{n}")` without lookaround.
fn replace_num_ids(s: &str) -> String {
    let chars: Vec<char> = s.chars().collect();
    let mut out = String::with_capacity(s.len());
    let mut i = 0;
    while i < chars.len() {
        if chars[i] == '/' {
            let start = i + 1;
            let mut j = start;
            while j < chars.len() && chars[j].is_ascii_digit() {
                j += 1;
            }
            if j > start && (j == chars.len() || chars[j] == '/') {
                out.push_str("/{n}");
                i = j;
                continue;
            }
        }
        out.push(chars[i]);
        i += 1;
    }
    out
}

/// Port of `endReached`.
pub fn end_reached(player_state: i64) -> Result<bool, String> {
    Ok(as_i32(player_state) == VLC_ENDED)
}

/// Port of `premature`.
pub fn premature(last_pos_ms: i64, runtime_ms: i64, duration_ms: i64) -> Result<bool, String> {
    let full = if runtime_ms > 0 {
        runtime_ms
    } else if duration_ms > 15000 {
        duration_ms
    } else {
        0
    };
    let pos = last_pos_ms.max(0);
    if full <= 0 {
        return Ok(pos < 120_000);
    }
    Ok(pos < full - (300_000i64).max(full / 10))
}

/// Port of `prematureFlag`.
pub fn premature_flag(
    terminal: bool,
    player_state: i64,
    last_pos_ms: i64,
    runtime_ms: i64,
    duration_ms: i64,
) -> Result<bool, String> {
    Ok(terminal && end_reached(player_state)? && premature(last_pos_ms, runtime_ms, duration_ms)?)
}

/// Port of `naturalFinish`.
pub fn natural_finish(terminal: bool, premature: bool) -> Result<bool, String> {
    Ok(terminal && !premature)
}

/// Port of `mmss`.
pub fn mmss(ms: i64) -> Result<String, String> {
    let s = ms.max(0) / 1000;
    let h = s / 3600;
    let m = s / 60 % 60;
    let sec = s % 60;
    if h > 0 {
        Ok(format!("{h}:{m:02}:{sec:02}"))
    } else {
        Ok(format!("{m}:{sec:02}"))
    }
}

/// Port of `prematureText`.
pub fn premature_text(last_pos_ms: i64, runtime_ms: i64) -> Result<String, String> {
    let mut s = format!("读取失败：片源在 {} 提前结束", mmss(last_pos_ms)?);
    if runtime_ms > 0 {
        s.push_str(&format!("（全长 {}）", mmss(runtime_ms)?));
    }
    Ok(s)
}

/// Port of `ticksToMs`.
pub fn ticks_to_ms(ticks: i64) -> Result<i64, String> {
    Ok(if ticks > 0 { ticks / 10_000 } else { 0 })
}

/// Port of `playingWithoutVout`.
pub fn playing_without_vout(
    rendered: bool,
    output_ready: bool,
    playing: bool,
    video_width: i64,
    time_ms: i64,
) -> Result<bool, String> {
    Ok(!rendered && !output_ready && playing && as_i32(video_width) > 0 && time_ms > 0)
}

/// Port of `imageSubtitle`.
pub fn image_subtitle(codec: String, name: String) -> Result<bool, String> {
    let c = format!("{codec} {name}").to_lowercase();
    Ok(c.contains("pgs")
        || c.contains("hdmv")
        || c.contains("dvd_sub")
        || c.contains("dvdsub")
        || c.contains("dvb_sub")
        || c.contains("dvbsub")
        || c.contains("vobsub")
        || c.contains("xsub")
        || SUP_WORD.is_match(&c))
}

/// Port of `pathPattern`.
pub fn path_pattern(path: String) -> Result<String, String> {
    let q = path.find('?').unwrap_or(path.len());
    let p = replace_hex_ids(&path[..q]);
    Ok(replace_num_ids(&p))
}

/// Port of `resetLegacyDecode`.
pub fn reset_legacy_decode(mode: String, migrated: bool) -> Result<bool, String> {
    Ok(!migrated && mode == "software")
}

/// Port of `dropPremature`.
pub fn drop_premature(previous_attempt: String, attempt: String) -> Result<bool, String> {
    Ok(previous_attempt != attempt)
}

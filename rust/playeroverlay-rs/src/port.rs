//! The Rust port of `portables/player-overlay/com/guocheng/mediapocket/playeroverlay/`.

#![forbid(unsafe_code)]

use regex::Regex;
use std::sync::OnceLock;

const AUDIO: &str = "audio";
const SUBTITLE: &str = "subtitle";
const EPISODES: &str = "episodes";

fn present_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"^([0-9]{1,4})\s*:\s*(.+)$").expect("present_re"))
}

fn present_only_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"^[0-9]{1,4}$").expect("present_only_re"))
}

fn emby_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| {
        Regex::new(r"(?i)S[0-9]+E([0-9]+)[ \t\n\x0B\f\r]*(?:·[ \t\n\x0B\f\r]*)?(.*)")
            .expect("emby_re")
    })
}

fn tidy_colon_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"^([0-9]{1,4})\s*[:：]\s*(.+)$").expect("tidy_colon_re"))
}

fn tidy_se_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| {
        Regex::new(r"(?i)^S[0-9]+E([0-9]+)[ \t\n\x0B\f\r]*[·.\-]*[ \t\n\x0B\f\r]*(.*)$")
            .expect("tidy_se_re")
    })
}

fn tidy_ep_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| {
        Regex::new(r"^第[ \t\n\x0B\f\r]*([0-9]{1,4})[ \t\n\x0B\f\r]*集[ \t\n\x0B\f\r]*(.*)$")
            .expect("tidy_ep_re")
    })
}

fn tidy_num_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"^([0-9]{1,4})\s+(.+)$").expect("tidy_num_re"))
}

fn tidy_only_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"^([0-9]{1,4})$").expect("tidy_only_re"))
}

fn java_round_f32(a: f32) -> i32 {
    (a + 0.5f32).floor() as i32
}

/// Java `String.format(Locale.ROOT, "%.1f", float)`.
fn java_format_1f(v: f32) -> String {
    if v.is_nan() {
        return "NaN".into();
    }
    if v.is_infinite() {
        return if v.is_sign_negative() {
            "-Infinity".into()
        } else {
            "Infinity".into()
        };
    }
    if v == 0.0 {
        return if v.is_sign_negative() {
            "-0.0".into()
        } else {
            "0.0".into()
        };
    }
    // Rust `{:.1}` diverges from Java Formatter on some large magnitudes; Java
    // matches f64 Display's round-trip integer decimal + ".0".
    if v.abs() >= 1e16 {
        let s = f64::from(v).to_string();
        if !s.contains(['e', 'E', '.']) {
            return format!("{s}.0");
        }
    }
    format!("{v:.1}")
}

fn java_max_i(a: i32, b: i32) -> i32 {
    if a > b { a } else { b }
}

fn java_max_i64(a: i64, b: i64) -> i64 {
    if a > b { a } else { b }
}

/// Port of `bottomAction`.
pub fn bottom_action(index: i64) -> Result<String, String> {
    Ok(match index {
        0 => AUDIO.into(),
        1 => SUBTITLE.into(),
        2 => EPISODES.into(),
        _ => String::new(),
    })
}

/// Port of `decoderLabel`.
pub fn decoder_label(mode: String, software_known: bool, software: bool) -> Result<String, String> {
    if mode == "software" {
        return Ok("SW".into());
    }
    if mode == "hw" {
        return Ok("HW".into());
    }
    if mode == "hardware" {
        return Ok("HW+".into());
    }
    if software_known {
        return Ok(if software { "SW".into() } else { "HW+".into() });
    }
    Ok("AUTO".into())
}

/// Port of `toggleDecode`.
pub fn toggle_decode(mode: String, software_known: bool, software: bool) -> Result<String, String> {
    let mut cur = mode;
    if cur.is_empty() || cur == "auto" {
        if software_known && software {
            cur = "software".into();
        } else if software_known {
            cur = "hardware".into();
        } else {
            return Ok("hardware".into());
        }
    }
    Ok(match cur.as_str() {
        "hardware" => "hw".into(),
        "hw" => "software".into(),
        "software" => "hardware".into(),
        _ => "hardware".into(),
    })
}

/// Port of `decodeChoices`.
pub fn decode_choices() -> Result<Vec<String>, String> {
    Ok(vec!["hardware".into(), "hw".into(), "software".into()])
}

/// Port of `decoderDisplay`.
pub fn decoder_display(label: String) -> Result<String, String> {
    Ok(match label.as_str() {
        "HW+" => "硬解+".into(),
        "HW" => "硬解".into(),
        "SW" => "软解".into(),
        "AUTO" => "自动".into(),
        _ => label,
    })
}

/// Port of `gestureGuide`.
pub fn gesture_guide(
    seek: i64,
    hold: f64,
    double_tap_center_pauses: bool,
) -> Result<String, String> {
    let hold_s = java_format_1f(hold as f32);
    let mid = if double_tap_center_pauses {
        "播放 / 暂停"
    } else {
        "恢复画面大小"
    };
    Ok(format!(
        "双击左侧 / 右侧：后退 / 前进 {seek} 秒\n左右滑动：拖动进度\n左半边上下滑：亮度　右半边上下滑：音量\n长按画面：临时 {hold_s}× 加速，松手恢复\n双指捏合：缩放画面\n双击中间：{mid}\n长按任意图标：显示它的名称"
    ))
}

/// Port of `decodeChoiceLabel`.
pub fn decode_choice_label(mode: String) -> Result<String, String> {
    decoder_label(mode, false, false)
}

/// Port of `canToggleDecode`.
pub fn can_toggle_decode(has_video: bool, has_url: bool) -> Result<bool, String> {
    Ok(has_video && has_url)
}

/// Port of `chipReceivesTap`.
pub fn chip_receives_tap(
    button: bool,
    width: i64,
    height: i64,
    clickable: bool,
    focusable: bool,
) -> Result<bool, String> {
    Ok(button && width > 0 && height > 0 && clickable && focusable)
}

/// Port of `decodeHud`.
pub fn decode_hud(tier: String) -> Result<String, String> {
    Ok(if tier == "software" {
        "SW 软解".into()
    } else if tier == "hw" {
        "HW 硬解（兼容）".into()
    } else {
        "HW+ 硬解".into()
    })
}

/// Port of `hwEnabled`.
pub fn hw_enabled(tier: String) -> Result<bool, String> {
    Ok(tier != "software")
}

/// Port of `directRendering`.
pub fn direct_rendering(tier: String) -> Result<bool, String> {
    Ok(hw_enabled(tier.clone())? && tier != "hw")
}

/// Port of `header`.
pub fn header(header_pairs: Vec<String>, name: String) -> Result<String, String> {
    let mut i = 0;
    while i + 1 < header_pairs.len() {
        let k = &header_pairs[i];
        let v = &header_pairs[i + 1];
        if k.eq_ignore_ascii_case(&name) {
            return Ok(v.clone());
        }
        i += 2;
    }
    Ok(String::new())
}

/// Port of `decodeOptions`.
pub fn decode_options(
    tier: String,
    file: bool,
    header_pairs: Vec<String>,
) -> Result<Vec<String>, String> {
    let mut o = Vec::new();
    if tier == "hw" {
        o.push(":no-mediacodec-dr".into());
    }
    if tier == "software" {
        o.push(":codec=avcodec".into());
        o.push(":avcodec-hw=none".into());
    }
    o.push(if file {
        ":file-caching=1500".into()
    } else {
        ":network-caching=1500".into()
    });
    o.push(":audio-language=eng,en".into());
    if !file {
        let ua = header(header_pairs.clone(), "User-Agent".into())?;
        o.push(format!(
            ":http-user-agent={}",
            if ua.is_empty() {
                "MediaPocket/0.1.3"
            } else {
                ua.as_str()
            }
        ));
        let mut i = 0;
        while i + 1 < header_pairs.len() {
            let k = &header_pairs[i];
            if k.eq_ignore_ascii_case("User-Agent") {
                i += 2;
                continue;
            }
            let v = &header_pairs[i + 1];
            if k.eq_ignore_ascii_case("Referer") {
                o.push(format!(":http-referrer={v}"));
            } else {
                o.push(format!(":http-header={k}: {v}"));
            }
            i += 2;
        }
    }
    Ok(o)
}

/// Port of `clampRate`.
pub fn clamp_rate(v: f64) -> Result<f64, String> {
    let v = v as f32;
    let out = if v < 0.1f32 {
        0.1f32
    } else if v > 8f32 {
        8f32
    } else {
        v
    };
    Ok(out as f64)
}

/// Port of `stepSpeed`.
pub fn step_speed(current: f64, direction: i64) -> Result<f64, String> {
    let v = clamp_rate(current)? as f32;
    let dir: i32 = if direction < 0 { -1 } else { 1 };
    let milli = java_round_f32(v * 1000f32);
    let step = if dir > 0 {
        if milli < 1000 {
            100
        } else {
            250
        }
    } else if milli <= 1000 {
        100
    } else {
        250
    };
    let mut next = milli + dir * step;
    if dir > 0 && milli < 1000 && next > 1000 {
        next = 1000;
    }
    if dir < 0 && milli > 1000 && next < 1000 {
        next = 1000;
    }
    if next < 100 {
        next = 100;
    }
    if next > 8000 {
        next = 8000;
    }
    Ok((next as f32 / 1000f32) as f64)
}

/// Port of `speedPill`.
pub fn speed_pill(v: f64) -> Result<String, String> {
    let n = clamp_rate(v)? as f32;
    let mut s = format!("{n:.2}");
    if s.ends_with("00") {
        s.truncate(s.len() - 1);
    } else if s.ends_with('0') {
        s.truncate(s.len() - 1);
    }
    Ok(format!("{s}x"))
}

/// Port of `panelWidthPx`.
pub fn panel_width_px(screen_px: i64, density: f64) -> Result<i64, String> {
    let screen_px = screen_px as i32;
    if screen_px <= 0 {
        return Ok(0);
    }
    let d = density as f32;
    let d = if d <= 0f32 { 1f32 } else { d };
    let full = java_round_f32(480f32 * d);
    if full <= screen_px {
        return Ok(full as i64);
    }
    Ok(java_max_i(1, java_round_f32(screen_px as f32 * 0.45f32)) as i64)
}

/// Port of `mmss`.
pub fn mmss(ms: i64) -> Result<String, String> {
    let s = java_max_i64(0, ms) / 1000;
    let h = s / 3600;
    let m = (s / 60) % 60;
    let sec = s % 60;
    if h > 0 {
        Ok(format!("{h}:{m:02}:{sec:02}"))
    } else {
        Ok(format!("{m:02}:{sec:02}"))
    }
}

/// Port of `clock`.
pub fn clock(pos_ms: i64, dur_ms: i64) -> Result<String, String> {
    Ok(format!("{} / {}", mmss(pos_ms)?, mmss(dur_ms)?))
}

/// Port of `showStatus`.
pub fn show_status(rendered: bool, terminal: bool, text: String) -> Result<bool, String> {
    Ok(!text.trim().is_empty() && (terminal || !rendered))
}

/// Port of `presentEpisode`.
pub fn present_episode(raw: String) -> Result<String, String> {
    let t = raw.trim();
    if t.is_empty() {
        return Ok(String::new());
    }
    if let Some(c) = present_re().captures(t) {
        let n: i32 = c[1].parse().unwrap_or(0);
        return Ok(format!("第{n}集 · {}", c[2].trim()));
    }
    if present_only_re().is_match(t) {
        let n: i32 = t.parse().unwrap_or(0);
        return Ok(format!("第{n}集"));
    }
    Ok(t.to_string())
}

/// Port of `showNeighbor`.
pub fn show_neighbor(id: String) -> Result<bool, String> {
    Ok(!id.is_empty())
}

/// Port of `showEpisodes`.
pub fn show_episodes(videos: i64, series: bool, tvbox: bool) -> Result<bool, String> {
    Ok(videos > 0 || (tvbox && series))
}

/// Port of `embyLine`.
pub fn emby_line(line: String) -> Result<String, String> {
    let t = line.trim();
    let Some(c) = emby_re().captures(t) else {
        return Ok(String::new());
    };
    let title = c.get(2).map(|m| m.as_str().trim()).unwrap_or("");
    let ep: i32 = c[1].parse().unwrap_or(0);
    if title.is_empty() {
        Ok(ep.to_string())
    } else {
        Ok(format!("{ep}: {title}"))
    }
}

/// Port of `tidyEpisode`.
pub fn tidy_episode(raw: String) -> Result<String, String> {
    let t = raw.trim();
    if t.is_empty() {
        return Ok(String::new());
    }
    if let Some(c) = tidy_colon_re().captures(t) {
        let n: i32 = c[1].parse().unwrap_or(0);
        return Ok(format!("{n}: {}", c[2].trim()));
    }
    if let Some(c) = tidy_se_re().captures(t) {
        let title = c[2].trim();
        let ep: i32 = c[1].parse().unwrap_or(0);
        return Ok(if title.is_empty() {
            ep.to_string()
        } else {
            format!("{ep}: {title}")
        });
    }
    if let Some(c) = tidy_ep_re().captures(t) {
        let title = c[2].trim();
        let n: i32 = c[1].parse().unwrap_or(0);
        return Ok(if title.is_empty() {
            n.to_string()
        } else {
            format!("{n}: {title}")
        });
    }
    if let Some(c) = tidy_num_re().captures(t) {
        let n: i32 = c[1].parse().unwrap_or(0);
        return Ok(format!("{n}: {}", c[2].trim()));
    }
    if let Some(c) = tidy_only_re().captures(t) {
        let n: i32 = c[1].parse().unwrap_or(0);
        return Ok(n.to_string());
    }
    Ok(t.to_string())
}

/// Port of `fromId`.
pub fn from_id(id: String) -> Result<String, String> {
    let p: Vec<&str> = id.split(':').collect();
    if p.len() < 3 || p[0] == "emby" || p[0] == "tvbox" {
        return Ok(String::new());
    }
    match p[p.len() - 1].parse::<i32>() {
        Ok(ep) if ep > 0 => Ok(ep.to_string()),
        _ => Ok(String::new()),
    }
}

/// Port of `one`.
pub fn one(text: String, description: String, key: String) -> Result<bool, String> {
    Ok(key == text || key == description)
}

/// Port of `starts`.
pub fn starts(value: String, prefix: String) -> Result<bool, String> {
    Ok(value.starts_with(&prefix))
}

/// Port of `retiredBottom`.
pub fn retired_bottom(
    text: String,
    description: String,
    legacy_speed: bool,
) -> Result<bool, String> {
    if legacy_speed {
        return Ok(true);
    }
    Ok(one(text.clone(), description.clone(), "字幕".into())?
        || one(text.clone(), description.clone(), "画面比例".into())?
        || one(text.clone(), description.clone(), "比例".into())?
        || one(text.clone(), description.clone(), "播放器".into())?
        || one(text.clone(), description.clone(), "更多".into())?
        || one(text.clone(), description.clone(), "选集".into())?
        || starts(text, "影视仓源".into())?
        || starts(description, "影视仓源".into())?)
}


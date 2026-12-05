//! The Rust port of `portables/source-card/com/guocheng/mediapocket/sourcecard/`.

#![forbid(unsafe_code)]

use regex::Regex;
use std::sync::OnceLock;

const LOADING: &str = "正在查找片源…";
const NONE: &str = "暂无片源";
const NEED_EPISODE: &str = "先选择剧集";
const VLC_RISK: i64 = 500_000;
const MAX_PARALLEL: i64 = 8;

const LANG: &[(&str, &str)] = &[("zh", "国语"), ("yue", "粤语"), ("en", "English")];

fn punct_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"[._\-\[\]()]").expect("PUNCT"))
}

fn multi_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    // Java \b is ASCII word boundary.
    RE.get_or_init(|| Regex::new(r"(?-u:\bMULTI\b)").expect("MULTI"))
}

/// Port of `speaks`.
pub fn speaks(text: String, pref: String) -> Result<bool, String> {
    let n = format!(
        " {} ",
        punct_re().replace_all(&text.to_lowercase(), " ")
    );
    Ok(match pref.as_str() {
        "zh" => {
            n.contains("国语")
                || n.contains("普通话")
                || n.contains("中配")
                || n.contains("mandarin")
                || n.contains(" chs ")
                || n.contains("🇨🇳")
        }
        "yue" => n.contains("粤") || n.contains("cantonese") || n.contains("🇭🇰"),
        "en" => {
            n.contains("english")
                || n.contains(" eng ")
                || n.contains("🇬🇧")
                || n.contains("🇺🇸")
        }
        _ => false,
    })
}

/// Port of `vlcRisky`.
pub fn vlc_risky(dv_profile: i64, hdr: String) -> Result<bool, String> {
    if dv_profile == 5 {
        return Ok(true);
    }
    if dv_profile > 5 {
        return Ok(false);
    }
    Ok(hdr == "DV")
}

/// Port of `score`.
pub fn score(
    stream_score: i64,
    audio_pref: String,
    stream_text: String,
    vlc_risky_flag: bool,
) -> Result<i64, String> {
    // Java int arithmetic — wrap like i32.
    let mut v = stream_score as i32;
    if audio_pref != "auto" && speaks(stream_text, audio_pref)? {
        v = v.wrapping_add(80);
    }
    if vlc_risky_flag {
        v = v.wrapping_sub(VLC_RISK as i32);
    }
    Ok(v as i64)
}

/// Port of `poolSize`.
pub fn pool_size(addons: i64) -> Result<i64, String> {
    Ok(1.max(MAX_PARALLEL.min(addons)))
}

/// Port of `bestScores`.
pub fn best_scores(scores: Vec<i64>, playable: Vec<bool>) -> Result<i64, String> {
    let n = scores.len().min(playable.len());
    let mut at: i64 = -1;
    let mut top = i32::MIN as i64;
    for i in 0..n {
        if !playable[i] {
            continue;
        }
        let v = scores[i];
        if v > top {
            top = v;
            at = i as i64;
        }
    }
    Ok(at)
}

/// Port of `name`.
pub fn name(
    file: String,
    title: String,
    description: String,
    stream_name: String,
) -> Result<String, String> {
    if !file.is_empty() {
        return Ok(file);
    }
    let mut t = title;
    if t.is_empty() {
        t = description;
    }
    if t.is_empty() {
        t = if stream_name.is_empty() {
            "片源".into()
        } else {
            stream_name
        };
    }
    let first = t.split('\n').next().unwrap_or("").trim();
    Ok(first.to_string())
}

/// Port of `sourceLine`.
pub fn source_line(
    state: String,
    _minutes: i64,
    need_episode: bool,
    picked_null: bool,
    display_name: String,
    tags_joined: String,
) -> Result<String, String> {
    if need_episode {
        return Ok(NEED_EPISODE.into());
    }
    if picked_null {
        return Ok(if state == "loading" {
            LOADING.into()
        } else if state == "none" {
            NONE.into()
        } else {
            "选择播放源".into()
        });
    }
    if tags_joined.is_empty() {
        return Ok(display_name);
    }
    Ok(format!("{display_name}\n{tags_joined}"))
}

/// Port of `langName`.
pub fn lang_name(code: String) -> Result<String, String> {
    for (c, name) in LANG {
        if *c == code {
            return Ok((*name).into());
        }
    }
    Ok(String::new())
}

/// Port of `audioLine`.
pub fn audio_line(
    mp_audio_label: String,
    picked_null: bool,
    pref: String,
    pref_label: String,
    stream_text: String,
    codec: String,
) -> Result<String, String> {
    if !mp_audio_label.is_empty() {
        return Ok(mp_audio_label);
    }
    if picked_null {
        return Ok(pref_label);
    }
    let text = stream_text;
    let mut lang = String::new();
    if pref != "auto" && speaks(text.clone(), pref.clone())? {
        lang = lang_name(pref.clone())?;
    } else {
        for (code, name) in LANG {
            if speaks(text.clone(), (*code).into())? {
                lang = (*name).into();
                break;
            }
        }
    }
    let c = codec;
    if multi_re().is_match(&text.to_uppercase()) && lang.is_empty() {
        lang = "多音轨".into();
    }
    let out = format!("{lang} {c}").trim().to_string();
    if out.is_empty() {
        Ok(format!("{pref_label}（片源未标注）"))
    } else if pref == "auto" {
        Ok(format!("{out} (默认)"))
    } else {
        Ok(out)
    }
}

/// Port of `subtitleLine`.
pub fn subtitle_line(
    mp_subtitle_label: String,
    picked_null: bool,
    stream_text: String,
    subtitle_count: i64,
    pref_label: String,
) -> Result<String, String> {
    if !mp_subtitle_label.is_empty() {
        return Ok(mp_subtitle_label);
    }
    if !picked_null && subtitle_count > 0 {
        return Ok(format!("{pref_label} · 片源附带 {subtitle_count} 条字幕"));
    }
    let t = if picked_null {
        String::new()
    } else {
        stream_text.to_lowercase()
    };
    if t.contains("中字")
        || t.contains("中文字幕")
        || t.contains("简中")
        || t.contains("繁中")
    {
        return Ok(format!("{pref_label} · 片源含中文字幕"));
    }
    Ok(pref_label)
}

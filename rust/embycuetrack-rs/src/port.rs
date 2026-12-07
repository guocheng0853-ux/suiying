//! The Rust port of `portables/emby-cue-track/com/guocheng/mediapocket/embycuetrack/`.

#![forbid(unsafe_code)]

use regex::Regex;

fn utf16_len(s: &str) -> usize {
    s.encode_utf16().count()
}

fn lower_root(s: &str) -> String {
    s.to_lowercase()
}

/// Port of `containsLang` (`portables/emby-cue-track/com/guocheng/mediapocket/embycuetrack/EmbyCueTrackRules.java:13`).
pub fn contains_lang(name: String, lang: String) -> Result<bool, String> {
    if utf16_len(&lang) <= 2 {
        let pat = format!("(^|[^a-z]){lang}([^a-z]|$)");
        let re = Regex::new(&pat).map_err(|e| format!("PatternSyntaxException: {e}"))?;
        return Ok(re.is_match(&name));
    }
    Ok(name.contains(&lang))
}

/// Port of `matchTrack` (`portables/emby-cue-track/com/guocheng/mediapocket/embycuetrack/EmbyCueTrackRules.java:26`).
pub fn match_track(
    emby_index: i64,
    language: String,
    codec: String,
    ordinal: i64,
    vlc_ids: Vec<i64>,
    vlc_names: Vec<String>,
) -> Result<i64, String> {
    if vlc_ids.is_empty() {
        return Ok(-1);
    }
    for &id in &vlc_ids {
        if id >= 0 && id == emby_index {
            return Ok(id);
        }
    }
    let lang = lower_root(&language);
    let code = lower_root(&codec);
    let mut best: i64 = -1;
    let mut score: i32 = 0;
    for (i, &vid) in vlc_ids.iter().enumerate() {
        if vid < 0 {
            continue;
        }
        let n = vlc_names
            .get(i)
            .map(|s| lower_root(s))
            .unwrap_or_default();
        let mut s: i32 = 0;
        if !lang.is_empty() && contains_lang(n.clone(), lang.clone())? {
            s += 3;
        }
        if !code.is_empty() && n.contains(&code) {
            s += 2;
        }
        if i as i64 == ordinal {
            s += 1;
        }
        if s > score {
            score = s;
            best = vid;
        }
    }
    if score >= 3 {
        return Ok(best);
    }
    if ordinal >= 0 {
        let idx = ordinal as usize;
        if idx < vlc_ids.len() && vlc_ids[idx] >= 0 {
            return Ok(vlc_ids[idx]);
        }
    }
    Ok(-1)
}

//! Portable track flags and subtitle language classification.

#![forbid(unsafe_code)]

fn subtitle_off(n: &str) -> bool {
    n.contains("无字幕")
        || n.contains("禁用")
        || n.contains("关闭")
        || n.contains("disable")
        || n.contains("no subtitle")
        || n == "none"
        || n == "off"
}

pub fn is_off(n: String) -> Result<bool, String> {
    Ok(subtitle_off(&n))
}

/// Labels reach this function lowercased with Java's Locale.ROOT.
pub fn script(n: String) -> Result<String, String> {
    Ok(script_kind(&n).to_owned())
}

fn script_kind(n: &str) -> &'static str {
    if subtitle_off(n) {
        "off"
    } else if contains_any(
        n,
        &["简体", "简中", "simplified", "zh-hans", "zh-cn", "chs"],
    ) {
        "hans"
    } else if contains_any(
        n,
        &[
            "繁体",
            "繁體",
            "繁中",
            "traditional",
            "zh-hant",
            "zh-tw",
            "zh-hk",
            "cht",
            "big5",
        ],
    ) {
        "hant"
    } else if contains_any(n, &["中文", "中字", "chinese", "国语", "普通话"])
        || has_code(n, &["chi", "zho", "zh"])
    {
        "zh"
    } else if contains_any(n, &["英文", "英语", "english"]) || has_code(n, &["eng", "en"]) {
        "en"
    } else {
        "other"
    }
}

pub fn score(label: String, pref: String) -> Result<i64, String> {
    if has_commentary(&label) {
        return Ok(-1);
    }
    let base = match (script_kind(&label), pref.as_str()) {
        ("en", "eng") => 300,
        ("hans", "eng") => 120,
        ("zh", "eng") => 100,
        ("hant", "eng") => 80,
        ("hans", _) => 300,
        ("zh", _) => 220,
        ("hant", _) => 160,
        ("en", _) => 40,
        _ => return Ok(-1),
    };
    Ok(if is_sparse(&label) { base - 50 } else { base })
}

pub fn rank(language: String, preferred: String) -> Result<i64, String> {
    let kinds = match preferred.as_str() {
        "all" => return Ok(0),
        "eng" => ["en", "hans", "zh", "hant"],
        "hant" => ["hant", "zh", "hans", "en"],
        _ => ["hans", "zh", "hant", "en"],
    };
    if has_commentary(&language) {
        return Ok(8);
    }
    let kind = script_kind(&language);
    Ok((0..)
        .zip(kinds)
        .find_map(|(rank, candidate)| (candidate == kind).then_some(rank))
        .unwrap_or(9))
}

pub fn map_indexes(labels: Vec<String>, title_count: i64) -> Result<Vec<i64>, String> {
    let Ok(title_count) = usize::try_from(title_count) else {
        return Ok(Vec::new());
    };
    if title_count == 0 || title_count > labels.len() {
        return Ok(Vec::new());
    }
    let indexes: Vec<i64> = (0..)
        .zip(&labels)
        .filter_map(|(i, label)| {
            (script_kind(label) == "other" && !has_commentary(label)).then_some(i)
        })
        .collect();
    if indexes.len() == title_count {
        Ok(indexes)
    } else {
        Ok(Vec::new())
    }
}

fn contains_any(label: &str, markers: &[&str]) -> bool {
    markers.iter().any(|marker| label.contains(marker))
}

fn has_code(label: &str, codes: &[&str]) -> bool {
    // PlaybackPrefs uses [^a-z] for these literal codes, including non-ASCII letters as separators.
    label
        .split(|ch: char| !ch.is_ascii_lowercase())
        .any(|part| codes.contains(&part))
}

pub fn commentary(n: String) -> Result<bool, String> {
    Ok(has_commentary(&n))
}

fn has_commentary(n: &str) -> bool {
    let l = n.to_lowercase();
    l.contains("commentary") || l.contains("评论")
}

pub fn sparse(n: String) -> Result<bool, String> {
    Ok(is_sparse(&n))
}

fn is_sparse(n: &str) -> bool {
    contains_any(
        &n.to_lowercase(),
        &["forced", "signs", "songs", "lyrics", "歌词", "特效"],
    )
}

pub fn needed(pref: Option<String>, audio_lang: Option<String>) -> Result<bool, String> {
    let Some(pref) = pref else {
        return Ok(false);
    };
    let audio_lang = audio_lang.unwrap_or_default();
    if pref == "off" {
        return Ok(false);
    }
    if pref == "zho" && (audio_lang == "zh" || audio_lang == "yue") {
        return Ok(false);
    }
    if pref == "eng" && audio_lang == "en" {
        return Ok(false);
    }
    Ok(true)
}

/// Port of `mapped`.
pub fn mapped(
    labels: Option<Vec<String>>,
    title_langs: Option<Vec<String>>,
) -> Result<Option<Vec<String>>, String> {
    let Some(labels) = labels else {
        return Ok(None);
    };
    let mut out = labels;
    let Some(titles) = title_langs else {
        return Ok(Some(out));
    };
    if titles.is_empty() || titles.len() > out.len() {
        return Ok(Some(out));
    }
    let normalized: Vec<String> = out.iter().map(|s| s.to_lowercase()).collect();
    let indexes = map_indexes(normalized, titles.len() as i64)?;
    for (i, idx) in indexes.into_iter().enumerate() {
        if let Ok(pos) = usize::try_from(idx) {
            if let Some(slot) = out.get_mut(pos) {
                *slot = titles[i].clone();
            }
        }
    }
    Ok(Some(out))
}

/// Port of `pick` — DISABLE=-1, UNCHANGED=-2.
pub fn pick(
    labels: Option<Vec<String>>,
    embedded: Option<Vec<bool>>,
    pref: Option<String>,
    audio_lang: Option<String>,
    title_langs: Option<Vec<String>>,
) -> Result<i64, String> {
    if labels.is_none() || pref.as_deref() == Some("off") {
        return Ok(-1);
    }
    let chosen = mapped(labels, title_langs)?.unwrap_or_default();
    let audio = audio_lang.unwrap_or_else(|| "unknown".to_string());
    if !needed(pref.clone(), Some(audio))? {
        return Ok(-1);
    }
    let pref = pref.unwrap_or_default();
    let mut best: i64 = -1;
    let mut best_score = 0i64;
    for (i, label) in chosen.iter().enumerate() {
        let mut s = score(label.to_lowercase(), pref.clone())?;
        if s < 0 {
            continue;
        }
        if let Some(ref emb) = embedded {
            if i < emb.len() && emb[i] {
                s += 15;
            }
        }
        if s > best_score {
            best_score = s;
            best = i as i64;
        }
    }
    Ok(if best >= 0 { best } else { -2 })
}

#[cfg(test)]
mod tests {
    use super::{map_indexes, rank, score, script};

    #[test]
    fn script_preserves_priority_and_ascii_code_boundaries() {
        for (label, expected) in [
            ("", "other"),
            ("no subtitle 简体 eng", "off"),
            ("简体 / 繁體", "hans"),
            ("zh-hk [eng]", "hant"),
            ("eng + zh", "zh"),
            ("xzh / (zh)", "zh"),
            ("😀eng字幕", "en"),
            ("éenß", "en"),
            ("england / xzh / chicken", "other"),
        ] {
            assert_eq!(script(label.to_owned()).as_deref(), Ok(expected), "{label}");
        }
    }

    #[test]
    fn scoring_and_ranking_preserve_special_cases() {
        assert_eq!(score("forced eng".into(), "zho".into()), Ok(-10));
        assert_eq!(score("forced eng".into(), "eng".into()), Ok(250));
        assert_eq!(score("commentary 简体".into(), "zho".into()), Ok(-1));
        assert_eq!(rank("commentary".into(), "all".into()), Ok(0));
        assert_eq!(rank("commentary".into(), "eng".into()), Ok(8));
        assert_eq!(rank("繁體".into(), "hant".into()), Ok(0));
    }

    #[test]
    fn maps_only_matching_counts_of_unnamed_tracks() {
        let labels = ["track 1", "commentary", "", "eng", "off"].map(String::from);
        assert_eq!(map_indexes(labels.to_vec(), 2), Ok(vec![0, 2]));
        assert_eq!(map_indexes(labels.to_vec(), 1), Ok(Vec::new()));
    }
}

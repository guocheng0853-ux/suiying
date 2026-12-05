//! The Rust port of `portables/source-search/com/guocheng/mediapocket/sourcesearch/`.

#![forbid(unsafe_code)]

use regex::Regex;
use std::collections::HashSet;
use std::sync::OnceLock;

fn year_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"(?:19|20)[0-9]{2}").expect("year"))
}

fn season_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"第[0-9一二三四五六七八九十]+季").expect("season"))
}

fn junk_tail_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"[·丨|]+$").expect("junk"))
}

fn cut_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"[：:丨|·].*$").expect("cut"))
}

fn cjk_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r".*[\u{4e00}-\u{9fff}].*").expect("cjk"))
}

/// Port of `keywordsFromClean`.
pub fn keywords_from_clean(clean_in: String) -> Result<Vec<String>, String> {
    let mut out: Vec<String> = Vec::new();
    let mut seen = HashSet::new();
    let clean = junk_tail_re().replace_all(&clean_in, "").trim().to_string();
    // Java LinkedHashSet order
    if !clean.is_empty() && seen.insert(clean.clone()) {
        out.push(clean.clone());
    }
    let base = cut_re()
        .replace_all(&season_re().replace_all(&clean, ""), "")
        .trim()
        .to_string();
    if !base.is_empty() && seen.insert(base.clone()) {
        out.push(base.clone());
    }
    if cjk_re().is_match(&base) && base.contains(' ') {
        let first = base.split_whitespace().next().unwrap_or("");
        if first.chars().count() >= 2 && seen.insert(first.to_string()) {
            out.push(first.to_string());
        }
    }
    if out.len() > 3 {
        out.truncate(3);
    }
    Ok(out)
}

/// Port of `year`.
pub fn year(value: String) -> Result<String, String> {
    Ok(year_re()
        .find(&value)
        .map(|m| m.as_str().to_string())
        .unwrap_or_default())
}

/// Port of `sameFilm`.
pub fn same_film(
    name_key: String,
    wanted_key: String,
    release: String,
    wanted_year: String,
) -> Result<bool, String> {
    let a = year(release)?;
    let b = year(wanted_year)?;
    Ok(name_key == wanted_key && (a.is_empty() || b.is_empty() || a == b))
}

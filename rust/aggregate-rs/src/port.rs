//! The Rust port of `portables/aggregate/com/guocheng/mediapocket/aggregate/`.

#![forbid(unsafe_code)]

use fancy_regex::Regex as FRegex;
use regex::Regex;
use std::sync::OnceLock;

const EMBY: &str = "emby";
const TVBOX: &str = "tvbox";
const STREMIO: &str = "stremio";
const BLOCKED: [&str; 7] = [
    "music",
    "books",
    "photos",
    "musicvideos",
    "livetv",
    "playlists",
    "audiobooks",
];
const FRESH_MS: i64 = 6 * 60 * 60 * 1000;

fn ws_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"[ \t\n\x0B\x0C\r]").expect("WS"))
}

fn cat_fresh_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r".*(每日更新|今日更新|最近更新|最新).*").expect("CAT_FRESH"))
}

fn cat_anime_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| {
        Regex::new(r"(?i).*(动漫|动画|番剧|国漫|日漫|anime|animation).*").expect("CAT_ANIME")
    })
}

fn cat_doc_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"(?i).*(纪录|记录片|documentary).*").expect("CAT_DOC"))
}

fn cat_series_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| {
        Regex::new(r".*(电视剧|连续剧|剧集|国产剧|美剧|韩剧|日剧|港剧|台剧).*").expect("CAT_SERIES")
    })
}

fn cat_movie_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r".*(电影|影片).*").expect("CAT_MOVIE"))
}

fn anime_text_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| {
        Regex::new(r"(?i)动漫|动画|番剧|国漫|日漫|anime|animation").expect("ANIME_TEXT")
    })
}

fn doc_text_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"(?i)纪录|记录片|documentary").expect("DOC_TEXT"))
}

fn season_cn_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"第\s*[一二三四五六七八九十0-9]+\s*季").expect("SEASON_CN"))
}

fn season_en_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"(?i)\bseason\s*[0-9]+\b").expect("SEASON_EN"))
}

fn year_paren_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"[（(]\s*(19|20)[0-9][0-9]\s*[）)]").expect("YEAR_PAREN"))
}

fn punct_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| {
        Regex::new(r"[ \t\n\x0B\x0C\r\p{Punct}·：，。！？、“”‘’《》【】（）—…]").expect("PUNCT")
    })
}

fn year_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"(19|20)[0-9][0-9]").expect("YEAR"))
}

fn part_cn_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"第\s*([0-9一二三四五六七八九十]+)\s*部").expect("PART_CN"))
}

fn part_en_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| {
        Regex::new(r"(?i)\bpart\s*(ii|iii|iv|two|three|four|[2-9])\b").expect("PART_EN")
    })
}

fn roman_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"(?i)\b(ii|iii|iv)\b").expect("ROMAN"))
}

fn trail_digit_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"(?:^|[^0-9])([2-9])$").expect("TRAIL_DIGIT"))
}

fn episode_suffix_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| {
        Regex::new(r"\s*·\s*第\s*[0-9一二三四五六七八九十]+[集话回].*$").expect("EPISODE_SUFFIX")
    })
}

fn stamp_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| {
        Regex::new(
            r"((19|20)[0-9][0-9])-([0-9][0-9])-([0-9][0-9])(?:[T ]([0-9][0-9]):([0-9][0-9])(?::([0-9][0-9]))?)?",
        )
        .expect("STAMP")
    })
}

fn year_only_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"^(19|20)[0-9][0-9]$").expect("YEAR_ONLY"))
}

fn strip_sequel_trail_re() -> &'static FRegex {
    static RE: OnceLock<FRegex> = OnceLock::new();
    RE.get_or_init(|| FRegex::new(r"(?<![0-9])[2-9](?![0-9])\s*$").expect("strip_trail"))
}

fn ascii_lower(s: &str) -> String {
    s.chars()
        .map(|c| {
            if ('A'..='Z').contains(&c) {
                ((c as u32) - ('A' as u32) + ('a' as u32)) as u8 as char
            } else {
                c
            }
        })
        .collect()
}

fn nz(s: &str) -> &str {
    s
}

/// Port of `source`.
pub fn source(has_emby_server: bool, has_fusion_site: bool) -> Result<String, String> {
    Ok(if has_emby_server {
        EMBY.into()
    } else if has_fusion_site {
        TVBOX.into()
    } else {
        STREMIO.into()
    })
}

/// Port of `label`.
pub fn label(source: String) -> Result<String, String> {
    Ok(if source == EMBY {
        "EMBY".into()
    } else if source == TVBOX {
        "影视仓".into()
    } else {
        "Stremio".into()
    })
}

/// Port of `animeText`.
pub fn anime_text(s: String) -> Result<bool, String> {
    Ok(anime_text_re().is_match(&s))
}

/// Port of `docText`.
pub fn doc_text(s: String) -> Result<bool, String> {
    Ok(doc_text_re().is_match(&s))
}

/// Port of `blockedLibrary`.
pub fn blocked_library(r#type: String, _name: String) -> Result<bool, String> {
    let t = r#type.trim().to_lowercase();
    Ok(BLOCKED.iter().any(|b| *b == t))
}

/// Port of `rowForCategory`.
pub fn row_for_category(name: String) -> Result<String, String> {
    let n = ws_re().replace_all(&name, "");
    if cat_anime_re().is_match(&n) {
        return Ok("anime".into());
    }
    if cat_doc_re().is_match(&n) {
        return Ok("doc".into());
    }
    let series = cat_series_re().is_match(&n);
    let movie = cat_movie_re().is_match(&n);
    if series && !movie {
        return Ok("series".into());
    }
    if movie {
        return Ok("movie".into());
    }
    if series {
        return Ok("series".into());
    }
    if cat_fresh_re().is_match(&n) {
        return Ok("fresh".into());
    }
    Ok(String::new())
}

/// Port of `rowForEmby`.
pub fn row_for_emby(
    card_type: String,
    genres_blob: String,
    library_name: String,
    collection_type: String,
) -> Result<String, String> {
    if blocked_library(collection_type.clone(), library_name.clone())? {
        return Ok(String::new());
    }
    let blob = format!("{} {}", nz(&collection_type), nz(&library_name));
    if anime_text(blob.clone())? {
        return Ok("anime".into());
    }
    if doc_text(blob)? {
        return Ok("doc".into());
    }
    if anime_text(genres_blob.clone())? {
        return Ok("anime".into());
    }
    if doc_text(genres_blob)? {
        return Ok("doc".into());
    }
    Ok(if card_type == "series" {
        "series".into()
    } else {
        "movie".into()
    })
}

/// Port of `key`.
pub fn key(name: String) -> Result<String, String> {
    let mut s = name.to_lowercase();
    s = season_cn_re().replace_all(&s, "").to_string();
    s = season_en_re().replace_all(&s, "").to_string();
    s = year_paren_re().replace_all(&s, "").to_string();
    Ok(punct_re().replace_all(&s, "").to_string())
}

/// Port of `stripSequel`.
pub fn strip_sequel(name: String) -> Result<String, String> {
    let mut s = fold(name)?;
    s = part_cn_re().replace_all(&s, " ").to_string();
    for old in ["上部", "下部", "续集", "续篇", "续作", "前传", "后传"] {
        s = s.replace(old, " ");
    }
    s = part_en_re().replace_all(&s, " ").to_string();
    s = roman_re().replace_all(&s, " ").to_string();
    s = strip_sequel_trail_re().replace_all(&s, " ").to_string();
    Ok(s)
}

/// Port of `sequelTag`.
pub fn sequel_tag(name: String) -> Result<String, String> {
    let mut s = ascii_lower(&fold(name)?);
    s = season_cn_re().replace_all(&s, " ").to_string();
    s = season_en_re().replace_all(&s, " ").to_string();
    if let Some(caps) = part_cn_re().captures(&s) {
        if let Some(m) = caps.get(1) {
            return Ok(format!("n{}", cn_num(m.as_str().to_string())?));
        }
    }
    if s.contains("上部") {
        return Ok("up".into());
    }
    if s.contains("下部") {
        return Ok("down".into());
    }
    if s.contains("续集") || s.contains("续篇") || s.contains("续作") {
        return Ok("seq".into());
    }
    if s.contains("前传") {
        return Ok("pre".into());
    }
    if s.contains("后传") {
        return Ok("post".into());
    }
    if let Some(caps) = part_en_re().captures(&s) {
        if let Some(m) = caps.get(1) {
            return Ok(format!("n{}", en_num(m.as_str().to_string())?));
        }
    }
    if let Some(caps) = roman_re().captures(&s) {
        if let Some(m) = caps.get(1) {
            return Ok(format!("n{}", en_num(m.as_str().to_string())?));
        }
    }
    let compact = punct_re().replace_all(&s, "");
    if let Some(caps) = trail_digit_re().captures(&compact) {
        if let Some(m) = caps.get(1) {
            return Ok(format!("n{}", m.as_str()));
        }
    }
    Ok(String::new())
}

/// Port of `fold`.
pub fn fold(name: String) -> Result<String, String> {
    let mut b = String::with_capacity(name.len());
    for c in name.chars() {
        let mut ch = c;
        if ('\u{ff10}'..='\u{ff19}').contains(&c) {
            ch = char::from_u32('0' as u32 + (c as u32 - '\u{ff10}' as u32)).unwrap_or(c);
        }
        b.push(ch);
    }
    Ok(b.replace('Ⅱ', " II ")
        .replace('Ⅲ', " III ")
        .replace('Ⅳ', " IV "))
}

fn cn_digit(c: char) -> i64 {
    const D: &str = "零一二三四五六七八九";
    D.chars().position(|d| d == c).unwrap_or(0) as i64
}

/// Port of `cnNum`.
pub fn cn_num(s: String) -> Result<i64, String> {
    if s.is_empty() {
        return Ok(0);
    }
    if s.chars().all(|c| c.is_ascii_digit()) {
        return Ok(s.parse().unwrap_or(0));
    }
    if s == "十" {
        return Ok(10);
    }
    let chars: Vec<char> = s.chars().collect();
    if let Some(ten) = chars.iter().position(|&c| c == '十') {
        let hi = if ten == 0 {
            1
        } else {
            cn_digit(chars[ten - 1])
        };
        let lo = if ten == chars.len() - 1 {
            0
        } else {
            cn_digit(chars[ten + 1])
        };
        if hi < 0 || lo < 0 {
            return Ok(0);
        }
        return Ok(hi * 10 + lo);
    }
    if chars.len() == 1 {
        return Ok(cn_digit(chars[0]).max(0));
    }
    Ok(0)
}

/// Port of `enNum`.
pub fn en_num(s: String) -> Result<i64, String> {
    let t = ascii_lower(&s);
    if t.len() == 1 && t.chars().next().unwrap().is_ascii_digit() {
        return Ok(t.parse().unwrap_or(0));
    }
    Ok(if t == "ii" || t == "two" {
        2
    } else if t == "iii" || t == "three" {
        3
    } else if t == "iv" || t == "four" {
        4
    } else {
        0
    })
}

/// Port of `resumeTitle`.
pub fn resume_title(card_title: String) -> Result<String, String> {
    let cut = episode_suffix_re()
        .replace_all(&card_title, "")
        .trim()
        .to_string();
    Ok(if cut.is_empty() { card_title } else { cut })
}

/// Port of `yearOf`.
pub fn year_of(
    year: String,
    release_info: String,
    emby_year: String,
    name: String,
) -> Result<i64, String> {
    for f in [&year, &release_info, &emby_year, &name] {
        if f.is_empty() {
            continue;
        }
        if let Some(caps) = year_re().captures(f) {
            if let Some(m) = caps.get(0) {
                return Ok(m.as_str().parse().unwrap_or(0));
            }
        }
    }
    Ok(0)
}

/// Port of `sameIdent`.
pub fn same_ident(
    key_a: String,
    year_a: i64,
    sequel_a: String,
    key_b: String,
    year_b: i64,
    sequel_b: String,
) -> Result<bool, String> {
    if key_a.is_empty() || key_a != key_b || nz(&sequel_a) != nz(&sequel_b) {
        return Ok(false);
    }
    Ok(year_a == 0 || year_b == 0 || (year_a - year_b).abs() <= 1)
}

fn days_in_month_g(y: i32, mo: i32) -> i32 {
    match mo {
        1 | 3 | 5 | 7 | 8 | 10 | 12 => 31,
        4 | 6 | 9 | 11 => 30,
        2 => {
            let leap = y % 4 == 0 && (y % 100 != 0 || y % 400 == 0);
            if leap {
                29
            } else {
                28
            }
        }
        _ => 30,
    }
}

fn normalize_lenient_calendar(
    y: &mut i64,
    m: &mut i64,
    d: &mut i64,
    h: &mut i64,
    mi: &mut i64,
    s: &mut i64,
) {
    if *s >= 60 || *s < 0 {
        *mi += *s / 60;
        *s %= 60;
        if *s < 0 {
            *s += 60;
            *mi -= 1;
        }
    }
    if *mi >= 60 || *mi < 0 {
        *h += *mi / 60;
        *mi %= 60;
        if *mi < 0 {
            *mi += 60;
            *h -= 1;
        }
    }
    if *h >= 24 || *h < 0 {
        let days = *h / 24;
        *d += days;
        *h %= 24;
        if *h < 0 {
            *h += 24;
            *d -= 1;
        }
    }
    while *m < 1 {
        *m += 12;
        *y -= 1;
    }
    while *m > 12 {
        *m -= 12;
        *y += 1;
    }
    loop {
        let dim = days_in_month_g(*y as i32, *m as i32);
        if *d > dim as i64 {
            *d -= dim as i64;
            *m += 1;
            if *m > 12 {
                *m = 1;
                *y += 1;
            }
        } else {
            break;
        }
    }
    while *d < 1 {
        *m -= 1;
        if *m < 1 {
            *m = 12;
            *y -= 1;
        }
        *d += days_in_month_g(*y as i32, *m as i32) as i64;
    }
}

fn gregorian_to_millis(y: i32, mo: i32, d: i32, h: i32, mi: i32, s: i32) -> i64 {
    let a = (14 - mo) / 12;
    let y2 = y + 4800 - a;
    let m2 = mo + 12 * a - 3;
    let jdn = d as i64
        + (153 * m2 + 2) as i64 / 5
        + 365_i64 * y2 as i64
        + y2 as i64 / 4
        - y2 as i64 / 100
        + y2 as i64 / 400
        - 32045;
    let days = jdn - 2440588;
    days * 86_400_000 + h as i64 * 3_600_000 + mi as i64 * 60_000 + s as i64 * 1000
}

/// Port of `utc` (Java `Calendar` UTC, lenient).
pub fn utc(y: i64, mo: i64, d: i64, h: i64, mi: i64, se: i64) -> Result<i64, String> {
    let mut y = y;
    let mut m = mo;
    let mut day = d;
    let mut h = h;
    let mut mi = mi;
    let mut s = se;
    normalize_lenient_calendar(&mut y, &mut m, &mut day, &mut h, &mut mi, &mut s);
    Ok(gregorian_to_millis(
        y as i32,
        m as i32,
        day as i32,
        h as i32,
        mi as i32,
        s as i32,
    ))
}

/// Port of `epoch`.
pub fn epoch(s: String) -> Result<i64, String> {
    let t = s.trim();
    if t.is_empty() {
        return Ok(0);
    }
    if year_only_re().is_match(t) {
        let y: i64 = t.parse().unwrap_or(0);
        return utc(y, 1, 1, 0, 0, 0);
    }
    let Some(caps) = stamp_re().captures(t) else {
        return Ok(0);
    };
    let y: i64 = caps.get(1).unwrap().as_str().parse().unwrap_or(0);
    let mo: i64 = caps.get(3).unwrap().as_str().parse().unwrap_or(0);
    let d: i64 = caps.get(4).unwrap().as_str().parse().unwrap_or(0);
    let h = caps
        .get(5)
        .map(|m| m.as_str().parse().unwrap_or(0))
        .unwrap_or(0);
    let mi = caps
        .get(6)
        .map(|m| m.as_str().parse().unwrap_or(0))
        .unwrap_or(0);
    let se = caps
        .get(7)
        .map(|m| m.as_str().parse().unwrap_or(0))
        .unwrap_or(0);
    utc(y, mo, d, h, mi, se)
}

/// Port of `almostFinished`.
pub fn almost_finished(pos: i64, dur: i64) -> Result<bool, String> {
    Ok(pos > 0 && dur > 0 && pos * 10 >= dur * 9)
}

/// Port of `landscape`.
pub fn landscape(background: String, poster: String) -> Result<bool, String> {
    Ok(!background.is_empty() && (poster.is_empty() || background != poster))
}

/// Port of `heroKicker`.
pub fn hero_kicker(
    agg_hero: String,
    agg_source: String,
    has_emby: bool,
    has_fusion: bool,
) -> Result<String, String> {
    let resume = agg_hero == "resume";
    let src = if agg_source.is_empty() {
        source(has_emby, has_fusion)?
    } else {
        agg_source
    };
    Ok(format!(
        "{} · {}",
        if resume { "继续观看" } else { "推荐" },
        label(src)?
    ))
}

/// Port of `waitMs`.
pub fn wait_ms(deadline_ns: i64, now_ns: i64, cap_ms: i64) -> Result<i64, String> {
    if deadline_ns <= 0 {
        return Ok(cap_ms);
    }
    let left = (deadline_ns - now_ns) / 1_000_000;
    if left < 1 {
        return Ok(0);
    }
    Ok(if left > cap_ms { cap_ms } else { left })
}

/// Port of `stale`.
pub fn stale(saved_at: i64, now: i64) -> Result<bool, String> {
    Ok(saved_at <= 0 || now - saved_at >= FRESH_MS)
}

/// Port of `weakerLatest`.
pub fn weaker_latest(old_n: i64, new_n: i64) -> Result<bool, String> {
    if old_n <= 0 {
        return Ok(false);
    }
    // Java `int`: newN*2 wraps on overflow (e.g. MAX*2 -> -2).
    let new_i = new_n as i32;
    let old_i = old_n as i32;
    Ok(new_i == 0 || new_i.wrapping_mul(2) < old_i)
}

/// Port of `embyKeep`.
pub fn emby_keep(old_n: i64, new_n: i64, failed: bool) -> Result<Vec<bool>, String> {
    if failed {
        return Ok(vec![false, old_n > 0]);
    }
    let keep = weaker_latest(old_n, new_n)?;
    Ok(vec![!keep, keep])
}

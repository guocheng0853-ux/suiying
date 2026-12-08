//! The Rust port of `portables/poster-detail/com/guocheng/mediapocket/posterdetail/`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

use std::collections::HashSet;
use std::sync::LazyLock;

use regex::Regex;

const WIDE_DP: i32 = 720;
const PAGE_EPISODE: i64 = 0;
const PAGE_SERIES: i64 = 1;
const PAGE_ENRICH: i64 = 2;

static IMAGE_IN_RE: LazyLock<Regex> = LazyLock::new(|| {
    Regex::new(r#"(?i)https?://[^\s"']+\.(?:jpg|jpeg|png|webp|gif)(?:\?[^\s"']*)?"#).unwrap()
});

fn ji(v: i64) -> i32 {
    v as i32
}

fn java_round_f(a: f32) -> i32 {
    (a + 0.5f32).floor() as i32
}

fn java_max_i(a: i32, b: i32) -> i32 {
    if a > b { a } else { b }
}

fn java_min_i(a: i32, b: i32) -> i32 {
    if a < b { a } else { b }
}

/// Port of `wide` (`portables/poster-detail/com/guocheng/mediapocket/posterdetail/PosterDetailRules.java:16`).
pub fn wide(width_dp: i64) -> Result<bool, String> {
    Ok(ji(width_dp) >= WIDE_DP)
}

/// Port of `infoColumn` (`portables/poster-detail/com/guocheng/mediapocket/posterdetail/PosterDetailRules.java:20`).
pub fn info_column(width_px: i64, density: f64) -> Result<i64, String> {
    let width_px = ji(width_px);
    if width_px <= 0 {
        return Ok(0);
    }
    let d = if density <= 0.0 { 1f32 } else { density as f32 };
    let width_dp = java_round_f(width_px as f32 / d);
    if width_dp < WIDE_DP {
        return Ok(width_px as i64);
    }
    let cap = java_round_f(560f32 * d);
    let frac = java_round_f(width_px as f32 * 0.42f32);
    let floor = java_round_f(280f32 * d);
    Ok(java_max_i(floor, java_min_i(cap, frac)) as i64)
}

/// Port of `spacerFraction` (`portables/poster-detail/com/guocheng/mediapocket/posterdetail/PosterDetailRules.java:29`).
pub fn spacer_fraction(width_dp: i64, height_dp: i64) -> Result<f64, String> {
    let width_dp = ji(width_dp);
    let height_dp = ji(height_dp);
    Ok(if width_dp >= WIDE_DP {
        if height_dp >= 640 { 0.30 } else { 0.22 }
    } else {
        0.16
    })
}

/// Port of `spacer` (`portables/poster-detail/com/guocheng/mediapocket/posterdetail/PosterDetailRules.java:35`).
pub fn spacer(screen_px: i64, header_px: i64, width_px: i64, density: f64) -> Result<i64, String> {
    let d = if density <= 0.0 { 1f32 } else { density as f32 };
    let width_px = ji(width_px);
    let screen_px = ji(screen_px);
    let width_dp = if width_px <= 0 {
        0
    } else {
        java_round_f(width_px as f32 / d)
    };
    let height_dp = if screen_px <= 0 {
        0
    } else {
        java_round_f(screen_px as f32 / d)
    };
    let want = java_round_f(
        (screen_px.max(0) as f32) * spacer_fraction(width_dp as i64, height_dp as i64)? as f32,
    );
    let min = java_max_i(0, ji(header_px)) + java_round_f((screen_px.max(0) as f32) * 0.02f32);
    Ok(java_max_i(min, want) as i64)
}

/// Port of `fusionSpacer` (`portables/poster-detail/com/guocheng/mediapocket/posterdetail/PosterDetailRules.java:44`).
pub fn fusion_spacer(
    height_px: i64,
    header_px: i64,
    width_px: i64,
    density: f64,
) -> Result<i64, String> {
    let scale = if density > 0.0 { density as f32 } else { 1f32 };
    let width_px = ji(width_px);
    let height_px = ji(height_px);
    let wide_landscape =
        wide(java_round_f(width_px as f32 / scale) as i64)? && width_px > height_px;
    // Java: heightPx < 480*scale  (float compare, no Math.round)
    let fraction = if (height_px as f32) < 480f32 * scale {
        0.26f32
    } else if wide_landscape {
        0.38f32
    } else {
        0.32f32
    };
    let a = java_max_i(0, ji(header_px)) + java_round_f(16f32 * scale);
    let b = java_round_f(height_px as f32 * fraction);
    Ok(java_max_i(a, b) as i64)
}

/// Port of `episodes` (`portables/poster-detail/com/guocheng/mediapocket/posterdetail/PosterDetailRules.java:52`).
pub fn episodes(
    r#type: String,
    id: String,
    series_id: String,
    season_id: String,
) -> Result<Vec<String>, String> {
    let item = id;
    let series = series_id;
    let season = season_id;
    if r#type == "Series" {
        return Ok(vec!["1".into(), item, String::new(), String::new()]);
    }
    if r#type == "Season" {
        return Ok(vec![
            if series.is_empty() { "0" } else { "1" }.into(),
            series,
            item,
            String::new(),
        ]);
    }
    if r#type == "Episode" {
        return Ok(vec![
            if series.is_empty() { "0" } else { "1" }.into(),
            series,
            season,
            item,
        ]);
    }
    Ok(vec![
        "0".into(),
        String::new(),
        String::new(),
        String::new(),
    ])
}

/// Port of `detailPage` (`portables/poster-detail/com/guocheng/mediapocket/posterdetail/PosterDetailRules.java:64`).
pub fn detail_page(
    opened_episode: bool,
    series_item_ok: bool,
    seasons_ok: bool,
    episode_count: i64,
    focus_at: i64,
) -> Result<i64, String> {
    if !opened_episode {
        return Ok(PAGE_SERIES);
    }
    if !series_item_ok || !seasons_ok || episode_count <= 0 || focus_at < 0 {
        return Ok(PAGE_EPISODE);
    }
    Ok(PAGE_ENRICH)
}

/// Port of `join` (`portables/poster-detail/com/guocheng/mediapocket/posterdetail/PosterDetailRules.java:75`).
pub fn join(sep: String, parts: Vec<String>) -> Result<String, String> {
    let mut b = String::new();
    for p in parts {
        let t = p.trim();
        if t.is_empty() {
            continue;
        }
        if !b.is_empty() {
            b.push_str(&sep);
        }
        b.push_str(t);
    }
    Ok(b)
}

/// Port of `duration` (`portables/poster-detail/com/guocheng/mediapocket/posterdetail/PosterDetailRules.java:88`).
pub fn duration(ticks: i64) -> Result<String, String> {
    if ticks <= 0 {
        return Ok(String::new());
    }
    let sec = ticks / 10_000_000;
    if sec <= 0 {
        return Ok(String::new());
    }
    let h = sec / 3600;
    let m = (sec % 3600) / 60;
    let s = sec % 60;
    if h > 0 {
        let mut out = format!("{h}\u{5c0f}\u{65f6}");
        if m > 0 {
            out.push_str(&format!("{m}\u{5206}"));
        }
        if s > 0 {
            out.push_str(&format!("{s}\u{79d2}"));
        }
        return Ok(out);
    }
    if m > 0 && s > 0 {
        return Ok(format!("{m}\u{5206}{s}\u{79d2}"));
    }
    if m > 0 {
        return Ok(format!("{m}\u{5206}\u{949f}"));
    }
    Ok(format!("{s}\u{79d2}"))
}

/// Port of `day` (`portables/poster-detail/com/guocheng/mediapocket/posterdetail/PosterDetailRules.java:104`).
pub fn day(raw: String) -> Result<String, String> {
    let s = raw.trim();
    if s.len() >= 10 && s.as_bytes().get(4) == Some(&b'-') && s.as_bytes().get(7) == Some(&b'-') {
        return Ok(s[..10].replace('-', "/"));
    }
    Ok(String::new())
}

/// Port of `episodeMeta` (`portables/poster-detail/com/guocheng/mediapocket/posterdetail/PosterDetailRules.java:112`).
pub fn episode_meta(
    season: i64,
    episode: i64,
    name: String,
    date: String,
    duration: String,
) -> Result<String, String> {
    let season = ji(season);
    let episode = ji(episode);
    let code = if season > 0 && episode > 0 {
        format!("S{season}:E{episode}")
    } else if episode > 0 {
        format!("E{episode}")
    } else {
        String::new()
    };
    let title = episode_title(name, episode as i64)?;
    let ep = if title.is_empty() {
        if episode > 0 {
            format!("\u{7b2c} {episode} \u{96c6}")
        } else {
            String::new()
        }
    } else {
        title
    };
    join("\u{ff5c}".into(), vec![code, ep, date, duration])
}

/// Port of `episodeTitle` (`portables/poster-detail/com/guocheng/mediapocket/posterdetail/PosterDetailRules.java:123`).
pub fn episode_title(name: String, episode: i64) -> Result<String, String> {
    let t = name.trim();
    if t.is_empty() {
        return Ok(String::new());
    }
    let episode = ji(episode);
    if episode > 0 {
        let n = episode.to_string();
        // Java String.matches = full-string match (^…$).
        let patterns = [
            format!(r"^第\s*0*{}\s*集$", n),
            format!(r"^0*{}$", n),
            format!(r"(?i)^S[0-9]{{1,4}}\s*E0*{}$", n),
            format!(r"(?i)^(?:EP|E)\s*0*{}$", n),
        ];
        for pat in &patterns {
            let re = Regex::new(pat).map_err(|e| e.to_string())?;
            if re.is_match(t) {
                return Ok(String::new());
            }
        }
    }
    Ok(t.to_string())
}

/// Port of `fusionEpisodeNumber` (`portables/poster-detail/com/guocheng/mediapocket/posterdetail/PosterDetailRules.java:137`).
pub fn fusion_episode_number(name: String) -> Result<i64, String> {
    let s = name.trim();
    if s.is_empty() {
        return Ok(-1);
    }
    static S_E: LazyLock<Regex> =
        LazyLock::new(|| Regex::new(r"(?i)S[0-9]{1,4}\s*E([0-9]{1,5})").unwrap());
    if let Some(caps) = S_E.captures(s) {
        if let Some(m) = caps.get(1) {
            return positive(m.as_str().into());
        }
    }
    static DI_JI: LazyLock<Regex> =
        LazyLock::new(|| Regex::new(r"第\s*([0-9]{1,5})\s*集").unwrap());
    if let Some(caps) = DI_JI.captures(s) {
        if let Some(m) = caps.get(1) {
            return positive(m.as_str().into());
        }
    }
    static EP_E: LazyLock<Regex> =
        LazyLock::new(|| Regex::new(r"(?i)(?:EP|E)\s*([0-9]{1,5})").unwrap());
    if let Some(caps) = EP_E.captures(s) {
        if let Some(m) = caps.get(1) {
            return positive(m.as_str().into());
        }
    }
    static DIGITS_FULL: LazyLock<Regex> = LazyLock::new(|| Regex::new(r"^[0-9]{1,5}$").unwrap());
    if DIGITS_FULL.is_match(s) {
        return positive(s.to_string());
    }
    static PREFIX: LazyLock<Regex> =
        LazyLock::new(|| Regex::new(r"^([0-9]{1,5})\s*[.、:：\-].*").unwrap());
    if let Some(caps) = PREFIX.captures(s) {
        if let Some(m) = caps.get(1) {
            return positive(m.as_str().into());
        }
    }
    Ok(-1)
}

/// Port of `positive` (`portables/poster-detail/com/guocheng/mediapocket/posterdetail/PosterDetailRules.java:153`).
pub fn positive(n: String) -> Result<i64, String> {
    match n.parse::<i32>() {
        Ok(v) => Ok(if v > 0 { v as i64 } else { -1 }),
        Err(_) => Ok(-1),
    }
}

/// Port of `fusionJump` (`portables/poster-detail/com/guocheng/mediapocket/posterdetail/PosterDetailRules.java:162`).
pub fn fusion_jump(names: Vec<String>, episode: i64) -> Result<i64, String> {
    if episode <= 0 {
        return Ok(-1);
    }
    for (i, name) in names.iter().enumerate() {
        if fusion_episode_number(name.clone())? == episode {
            return Ok(i as i64);
        }
    }
    if episode <= names.len() as i64 {
        return Ok(episode - 1);
    }
    Ok(-1)
}

/// Port of `fusionStill` (`portables/poster-detail/com/guocheng/mediapocket/posterdetail/PosterDetailRules.java:169`).
pub fn fusion_still(name: String, play_url: String, vod_pic: String) -> Result<String, String> {
    let named = image_in(name)?;
    if !named.is_empty() {
        return Ok(named);
    }
    if is_image_url(play_url.clone())? {
        return Ok(play_url.trim().to_string());
    }
    Ok(vod_pic.trim().to_string())
}

/// Port of `isImageUrl` (`portables/poster-detail/com/guocheng/mediapocket/posterdetail/PosterDetailRules.java:176`).
pub fn is_image_url(raw: String) -> Result<bool, String> {
    let mut s = raw.trim().to_lowercase();
    if let Some(q) = s.find('?') {
        s.truncate(q);
    }
    if let Some(h) = s.find('#') {
        s.truncate(h);
    }
    Ok(s.ends_with(".jpg")
        || s.ends_with(".jpeg")
        || s.ends_with(".png")
        || s.ends_with(".webp")
        || s.ends_with(".gif"))
}

/// Port of `imageIn` (`portables/poster-detail/com/guocheng/mediapocket/posterdetail/PosterDetailRules.java:190`).
pub fn image_in(text: String) -> Result<String, String> {
    if text.is_empty() {
        return Ok(String::new());
    }
    Ok(IMAGE_IN_RE
        .find(&text)
        .map(|m| m.as_str().to_string())
        .unwrap_or_default())
}

/// Port of `tileLabel` (`portables/poster-detail/com/guocheng/mediapocket/posterdetail/PosterDetailRules.java:198`).
pub fn tile_label(index: i64, name: String) -> Result<String, String> {
    if index > 0 {
        return Ok(format!("{index}. \u{7b2c} {index} \u{96c6}"));
    }
    let trimmed = name.trim();
    if trimmed.is_empty() {
        Ok("剧集".into())
    } else {
        Ok(trimmed.to_string())
    }
}

/// Port of `watchedMs` (`portables/poster-detail/com/guocheng/mediapocket/posterdetail/PosterDetailRules.java:203`).
pub fn watched_ms(pos: i64, dur: i64) -> Result<bool, String> {
    Ok(dur > 0 && pos > 0 && pos * 100 >= dur * 90)
}

/// Port of `barMs` (`portables/poster-detail/com/guocheng/mediapocket/posterdetail/PosterDetailRules.java:207`).
pub fn bar_ms(pos: i64, dur: i64) -> Result<f64, String> {
    if watched_ms(pos, dur)? {
        return Ok(1.0);
    }
    let pos = ji(pos);
    let dur = ji(dur);
    if pos <= 10_000 {
        return Ok(0.0);
    }
    if dur <= 0 {
        return Ok(0.15);
    }
    let v = pos as f32 / dur as f32;
    Ok(f64::from((0.02f32).max((0.99f32).min(v))))
}

/// Port of `fileName` (`portables/poster-detail/com/guocheng/mediapocket/posterdetail/PosterDetailRules.java:214`).
pub fn file_name(name: String) -> Result<String, String> {
    let t = name.trim();
    let slash = t.rfind('/').map(|i| i as i32).unwrap_or(-1);
    let back = t.rfind('\\').map(|i| i as i32).unwrap_or(-1);
    let s = slash.max(back);
    let out = if s >= 0 { &t[(s as usize + 1)..] } else { t };
    Ok(out.trim().to_string())
}

/// Port of `bytes` (`portables/poster-detail/com/guocheng/mediapocket/posterdetail/PosterDetailRules.java:221`).
pub fn bytes(n: i64) -> Result<String, String> {
    if n <= 0 {
        return Ok(String::new());
    }
    if n >= 1_000_000_000 {
        return Ok(format!("{:.1}{}", n as f64 / 1_000_000_000.0, " GB"));
    }
    if n >= 1_000_000 {
        return Ok(format!("{:.1}{}", n as f64 / 1_000_000.0, " MB"));
    }
    if n >= 1_000 {
        return Ok(format!("{:.0}{}", n as f64 / 1_000.0, " KB"));
    }
    Ok(format!("{}{}", n, " B"))
}

/// Port of `bitrate` (`portables/poster-detail/com/guocheng/mediapocket/posterdetail/PosterDetailRules.java:229`).
pub fn bitrate(bps: i64) -> Result<String, String> {
    if bps <= 0 {
        return Ok(String::new());
    }
    if bps >= 1_000_000 {
        return Ok(format!("{:.1}{}", bps as f64 / 1_000_000.0, " Mbps"));
    }
    if bps >= 1_000 {
        return Ok(format!("{:.0}{}", bps as f64 / 1_000.0, " Kbps"));
    }
    Ok(format!("{}{}", bps, " bps"))
}

/// Port of `usableFusionTitle` (`portables/poster-detail/com/guocheng/mediapocket/posterdetail/PosterDetailRules.java:236`).
pub fn usable_fusion_title(title: String) -> Result<bool, String> {
    let value = title.trim();
    if value.is_empty() {
        return Ok(false);
    }
    let lower = value.to_lowercase();
    let blocked = ["影片", "电影", "剧集", "影片详情", "未知", "无", "null"];
    Ok(!blocked.iter().any(|b| b.to_lowercase() == lower))
}

/// Port of `fusionTitle` (`portables/poster-detail/com/guocheng/mediapocket/posterdetail/PosterDetailRules.java:243`).
pub fn fusion_title(detail: String, summary: String) -> Result<String, String> {
    if usable_fusion_title(detail.clone())? {
        return Ok(detail.trim().to_string());
    }
    if usable_fusion_title(summary.clone())? {
        return Ok(summary.trim().to_string());
    }
    Ok("影片详情".into())
}

fn credit_placeholders() -> HashSet<String> {
    [
        "暂无",
        "未知",
        "未知演员",
        "未知导演",
        "未填写",
        "无",
        "null",
        "n/a",
        "美国",
        "中国",
        "中国大陆",
        "中国香港",
        "中国台湾",
        "大陆",
        "香港",
        "台湾",
        "日本",
        "韩国",
        "英国",
        "法国",
        "德国",
        "印度",
        "泰国",
        "欧美",
        "内地",
    ]
    .into_iter()
    .map(|s| s.to_lowercase())
    .collect()
}

fn has_unicode_letter(s: &str) -> bool {
    // Java String.matches = whole string; `.` does not match `\n`.
    static LETTER: LazyLock<Regex> = LazyLock::new(|| Regex::new(r"\A.*[\p{L}].*\z").unwrap());
    LETTER.is_match(s)
}

/// Port of `fusionPeople` (`portables/poster-detail/com/guocheng/mediapocket/posterdetail/PosterDetailRules.java:277`).
pub fn fusion_people(raw: String, area: String) -> Result<String, String> {
    let regions: HashSet<String> = names(area)?.into_iter().collect();
    let placeholders = credit_placeholders();
    let mut people: Vec<String> = Vec::new();
    for name in names(raw)? {
        if regions.contains(&name) {
            continue;
        }
        if placeholders.contains(&name.to_lowercase()) {
            continue;
        }
        if !has_unicode_letter(&name) {
            continue;
        }
        people.push(name);
    }
    Ok(people.join("\u{3001}"))
}

/// Port of `names` (`portables/poster-detail/com/guocheng/mediapocket/posterdetail/PosterDetailRules.java:288`).
pub fn names(raw: String) -> Result<Vec<String>, String> {
    let mut out: Vec<String> = Vec::new();
    for bit in raw.split([',', '，', '、', '/', '|']) {
        let t = bit.trim();
        if t.is_empty() || out.iter().any(|x| x == t) {
            continue;
        }
        out.push(t.to_string());
        if out.len() == 20 {
            break;
        }
    }
    Ok(out)
}

/// Port of `fusionMeta` (`portables/poster-detail/com/guocheng/mediapocket/posterdetail/PosterDetailRules.java:300`).
pub fn fusion_meta(episode: String, year: String, remarks: String) -> Result<String, String> {
    join("\u{ff5c}".into(), vec![episode, year, remarks])
}

/// Port of `trimZeros` (`portables/poster-detail/com/guocheng/mediapocket/posterdetail/PosterDetailRules.java:304`).
pub fn trim_zeros(n: String) -> Result<String, String> {
    let dot = n.find('.').unwrap_or(usize::MAX);
    if dot == usize::MAX {
        return Ok(n);
    }
    let bytes = n.as_bytes();
    let mut end = n.len();
    while end > dot + 1 && bytes[end - 1] == b'0' {
        end -= 1;
    }
    if end > dot && bytes[end - 1] == b'.' {
        end -= 1;
    }
    Ok(n[..end].to_string())
}

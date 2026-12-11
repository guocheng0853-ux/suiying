//! Port of `EmbyCueRules`: EmbyCue pure helpers (flattened Span).

#![forbid(unsafe_code)]

const ASK: &str = "ask";
const AUTO: &str = "auto";
const OFF: &str = "off";
const BUTTON_MS: i64 = 4000;
const NEXT_COUNTDOWN_MS: i64 = 10_000;
const NEXT_FALLBACK_MS: i64 = 30_000;
const INTRO_COUNTDOWN_S: i32 = 5;
const EPISODE_FIELDS: &str = "Overview,RunTimeTicks,UserData,ImageTags,BackdropImageTags,SeriesPrimaryImageTag,ParentBackdropItemId,ParentBackdropImageTag,ParentBackdropImageTags,ParentThumbItemId,ParentThumbImageTag";
const PAGE: i32 = 100;

/// Port of `skipMode`.
pub fn skip_mode(raw: String) -> Result<String, String> {
    if raw == AUTO || raw == "自动" {
        return Ok(AUTO.to_string());
    }
    if raw == OFF || raw == "关闭" {
        return Ok(OFF.to_string());
    }
    Ok(ASK.to_string())
}

/// Port of `isMarker`.
pub fn is_marker(marker: String) -> Result<bool, String> {
    Ok(eq_ignore_ascii_case(&marker, "IntroStart")
        || eq_ignore_ascii_case(&marker, "IntroEnd")
        || eq_ignore_ascii_case(&marker, "CreditsStart"))
}

/// Port of `anySpan`.
pub fn any_span(intro_start: i64, credits_start: i64) -> Result<bool, String> {
    Ok(intro_start >= 0 || credits_start >= 0)
}

/// Port of `prefer`.
pub fn prefer(
    intro_start: i64,
    intro_end: i64,
    credits_start: i64,
    manual_start: i64,
    manual_end: i64,
) -> Result<Vec<i64>, String> {
    let credits = credits_start;
    if intro_start >= 0 && intro_end > intro_start {
        return Ok(vec![intro_start, intro_end, credits]);
    }
    if manual_start >= 0 && manual_end > manual_start {
        return Ok(vec![manual_start, manual_end, credits]);
    }
    Ok(vec![intro_start, intro_end, credits])
}

/// Port of `introLeft`.
pub fn intro_left(shown_at_ms: i64, now_ms: i64) -> Result<i64, String> {
    if shown_at_ms < 0 {
        return Ok(i64::from(INTRO_COUNTDOWN_S));
    }
    let gone = (now_ms - shown_at_ms).max(0) / 1000;
    let gone = gone as i32;
    let left = INTRO_COUNTDOWN_S - gone;
    Ok(i64::from(if left < 0 { 0 } else { left }))
}

/// Port of `introCountdown`.
pub fn intro_countdown(seconds: i64) -> Result<String, String> {
    let seconds = (seconds as i32).max(0);
    Ok(format!("{seconds} 秒后跳过片头，点击取消"))
}

/// Port of `stepSubtitleOffset`.
pub fn step_subtitle_offset(current_ms: i64, direction: i64) -> Result<i64, String> {
    let current_ms = current_ms as i32;
    let direction = direction as i32;
    let mut n = current_ms + if direction < 0 { -100 } else { 100 };
    if n < -5000 {
        n = -5000;
    }
    if n > 5000 {
        n = 5000;
    }
    Ok(i64::from(n))
}

/// Port of `skipToMs`.
pub fn skip_to_ms(
    intro_start: i64,
    intro_end: i64,
    credits_start: i64,
    pos_ms: i64,
    dur_ms: i64,
    mode: String,
) -> Result<i64, String> {
    if skip_mode(mode)? == OFF || pos_ms < 0 {
        return Ok(-1);
    }
    if intro_start >= 0 && intro_end > intro_start && pos_ms >= intro_start && pos_ms < intro_end {
        return Ok(intro_end);
    }
    if credits_start >= 0
        && dur_ms > credits_start + 1500
        && pos_ms >= credits_start
        && pos_ms < dur_ms - 1500
    {
        return Ok(dur_ms - 800);
    }
    Ok(-1)
}

/// Port of `skipText`.
pub fn skip_text(
    intro_start: i64,
    intro_end: i64,
    credits_start: i64,
    pos_ms: i64,
    dur_ms: i64,
) -> Result<String, String> {
    if pos_ms < 0 {
        return Ok(String::new());
    }
    if intro_start >= 0 && intro_end > intro_start && pos_ms >= intro_start && pos_ms < intro_end {
        return Ok("跳过片头".to_string());
    }
    if credits_start >= 0
        && dur_ms > credits_start + 1500
        && pos_ms >= credits_start
        && pos_ms < dur_ms - 1500
    {
        return Ok("跳过片尾".to_string());
    }
    Ok(String::new())
}

/// Port of `showChapterMarks`.
pub fn show_chapter_marks(
    controls_shown: bool,
    seek_shown: bool,
    duration: i64,
    has_markers: bool,
) -> Result<bool, String> {
    Ok(controls_shown && seek_shown && duration > 0 && has_markers)
}

/// Port of `showSkipButton`.
pub fn show_skip_button(
    mode: String,
    text_empty: bool,
    controls_on: bool,
    visible_ms: i64,
) -> Result<bool, String> {
    if skip_mode(mode)? != ASK || text_empty {
        return Ok(false);
    }
    if controls_on {
        return Ok(true);
    }
    Ok(visible_ms >= 0 && visible_ms < BUTTON_MS)
}

/// Port of `nextDue`.
pub fn next_due(
    enabled: bool,
    has_next: bool,
    cancelled: bool,
    pos_ms: i64,
    dur_ms: i64,
    credits_start_ms: i64,
) -> Result<bool, String> {
    if !enabled || !has_next || cancelled || pos_ms < 0 {
        return Ok(false);
    }
    if credits_start_ms >= 0 {
        return Ok(pos_ms >= credits_start_ms);
    }
    if dur_ms <= 60_000 {
        return Ok(false);
    }
    Ok(dur_ms - pos_ms <= NEXT_FALLBACK_MS)
}

/// Port of `countdownSeconds`.
pub fn countdown_seconds(elapsed_ms: i64) -> Result<i64, String> {
    let left = NEXT_COUNTDOWN_MS - elapsed_ms.max(0);
    if left <= 0 {
        return Ok(0);
    }
    Ok((left + 999) / 1000)
}

/// Port of `playLabel`.
pub fn play_label(resume_ms: i64) -> Result<String, String> {
    if resume_ms < 10_000 {
        return Ok("播放".to_string());
    }
    let s = resume_ms / 1000;
    let h = s / 3600;
    let m = (s % 3600) / 60;
    let sec = s % 60;
    if h > 0 {
        Ok(format!("继续 {h}:{m:02}:{sec:02}"))
    } else {
        Ok(format!("继续 {m}:{sec:02}"))
    }
}

/// Port of `fileName`.
pub fn file_name(path: String) -> Result<String, String> {
    if path.is_empty() {
        return Ok(String::new());
    }
    let slash = path
        .rfind('/')
        .into_iter()
        .chain(path.rfind('\\'))
        .max()
        .map(|i| i as isize)
        .unwrap_or(-1);
    let n = if slash >= 0 {
        path[slash as usize + 1..].to_string()
    } else {
        path
    };
    Ok(match n.find('?') {
        Some(q) => n[..q].to_string(),
        None => n,
    })
}

/// Port of `episodePageDone`.
pub fn episode_page_done(
    start: i64,
    page_count: i64,
    limit: i64,
    total: i64,
) -> Result<bool, String> {
    let start = start as i32;
    let page_count = page_count as i32;
    let limit = limit as i32;
    let total = total as i32;
    if page_count <= 0 || page_count < limit {
        return Ok(true);
    }
    Ok(total >= 0 && start + page_count >= total)
}

/// Port of `mark`.
pub fn mark(start_ms: i64, dur_ms: i64) -> Result<f64, String> {
    if dur_ms <= 0 || start_ms < 0 {
        return Ok(-1.0);
    }
    // Java: startMs / (float) durMs
    let f = (start_ms as f32) / (dur_ms as f32);
    let f = if f < 0.0 {
        0.0
    } else if f > 1.0 {
        1.0
    } else {
        f
    };
    Ok(f64::from(f))
}

/// Port of `episodesPath`.
pub fn episodes_path(
    user_id: String,
    series_id: String,
    season_id: String,
    start: i64,
    limit: i64,
) -> Result<String, String> {
    let start = (start as i32).max(0);
    let limit = (limit as i32).max(1);
    let mut q = format!(
        "/Shows/{}/Episodes?UserId={}&Fields={}&StartIndex={}&Limit={}",
        java_url_encode(&series_id),
        java_url_encode(&user_id),
        EPISODE_FIELDS,
        start,
        limit
    );
    if !season_id.is_empty() {
        q.push_str("&SeasonId=");
        q.push_str(&java_url_encode(&season_id));
    }
    Ok(q)
}

/// Port of `libraryPath`.
pub fn library_path(
    user_id: String,
    parent_id: String,
    types: String,
    start: i64,
    genre: String,
    favorite: bool,
) -> Result<String, String> {
    let start = (start as i32).max(0);
    let mut q = format!(
        "/Users/{}/Items?ParentId={}&Recursive=true&IncludeItemTypes={}&SortBy=SortName&SortOrder=Ascending&StartIndex={}&Limit={}&Fields=Overview,ProductionYear,CommunityRating,RunTimeTicks,Genres,UserData",
        java_url_encode(&user_id),
        java_url_encode(&parent_id),
        java_url_encode(&types),
        start,
        PAGE
    );
    if !genre.is_empty() {
        q.push_str("&Genres=");
        q.push_str(&java_url_encode(&genre));
    }
    if favorite {
        q.push_str("&Filters=IsFavorite");
    }
    Ok(q)
}

fn eq_ignore_ascii_case(a: &str, b: &str) -> bool {
    a.eq_ignore_ascii_case(b)
}

/// Port of `writeIntro`: keep insertion order, empty/null series id returns the input as-is
/// (`{}` when it was null/empty). Null start or end leaves that field untouched.
pub fn write_intro(
    json: Option<String>,
    series_id: String,
    start: Option<i64>,
    end: Option<i64>,
) -> Result<String, String> {
    if series_id.is_empty() {
        return Ok(json.map_or_else(|| "{}".to_string(), String::from));
    }
    let raw = json.unwrap_or_default();
    let mut all: serde_json::Map<String, serde_json::Value> = if raw.is_empty() {
        serde_json::Map::new()
    } else {
        serde_json::from_str(&raw).unwrap_or_default()
    };
    let mut row: serde_json::Map<String, serde_json::Value> = match all.remove(&series_id) {
        Some(serde_json::Value::Object(existing)) => existing,
        _ => serde_json::Map::new(),
    };
    if let Some(value) = start {
        row.insert("start".to_string(), serde_json::Value::from(value));
    }
    if let Some(value) = end {
        row.insert("end".to_string(), serde_json::Value::from(value));
    }
    all.insert(series_id, serde_json::Value::Object(row));
    Ok(serde_json::to_string(&serde_json::Value::Object(all)).unwrap_or_else(|_| "{}".to_string()))
}

/// Port of `clearIntro`: empty/null series id returns the input as-is; unparseable input returns `{}`.
pub fn clear_intro(json: Option<String>, series_id: String) -> Result<String, String> {
    if series_id.is_empty() {
        return Ok(json.map_or_else(|| "{}".to_string(), String::from));
    }
    let mut all: serde_json::Map<String, serde_json::Value> = match json.as_deref() {
        None | Some("") => serde_json::Map::new(),
        Some(text) => match serde_json::from_str(text) {
            Ok(serde_json::Value::Object(map)) => map,
            _ => return Ok("{}".to_string()),
        },
    };
    let _ = all.remove(&series_id);
    Ok(serde_json::to_string(&serde_json::Value::Object(all)).unwrap_or_else(|_| "{}".to_string()))
}

/// Port of `readIntro`: returns `[start, end]`; missing record or unparseable input yields `[-1, -1]`.
pub fn read_intro(json: Option<String>, series_id: String) -> Result<Vec<i64>, String> {
    let Some(text) = json.filter(|t| !t.is_empty()) else {
        return Ok(vec![-1, -1]);
    };
    if series_id.is_empty() {
        return Ok(vec![-1, -1]);
    }
    let Ok(serde_json::Value::Object(map)) = serde_json::from_str(&text) else {
        return Ok(vec![-1, -1]);
    };
    let Some(serde_json::Value::Object(row)) = map.get(&series_id) else {
        return Ok(vec![-1, -1]);
    };
    let start = match row.get("start") {
        Some(value) => value.as_i64().unwrap_or(-1),
        None => -1,
    };
    let end = match row.get("end") {
        Some(value) => value.as_i64().unwrap_or(-1),
        None => -1,
    };
    Ok(vec![start, end])
}

fn java_url_encode(s: &str) -> String {
    let mut out = String::with_capacity(s.len() * 3);
    for &b in s.as_bytes() {
        match b {
            b'A'..=b'Z' | b'a'..=b'z' | b'0'..=b'9' | b'-' | b'_' | b'.' | b'*' => {
                out.push(b as char);
            }
            b' ' => out.push('+'),
            _ => {
                use std::fmt::Write as _;
                let _ = write!(out, "%{b:02X}");
            }
        }
    }
    out
}

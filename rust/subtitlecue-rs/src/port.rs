//! The Rust port of `portables/subtitle-cue/com/guocheng/mediapocket/subtitlecue/`.

#![forbid(unsafe_code)]

/// Port of `scheduleShowAt`.
pub fn schedule_show_at(arrived_at_ms: i64, offset_ms: i64) -> Result<i64, String> {
    Ok(arrived_at_ms + if offset_ms > 0 { offset_ms } else { 0 })
}

/// Port of `scheduleText`.
pub fn schedule_text(text: String) -> Result<String, String> {
    Ok(text)
}

/// Port of `showing`.
pub fn showing(show_ats: Vec<i64>, texts: Vec<String>, now_ms: i64) -> Result<String, String> {
    let n = show_ats.len().min(texts.len());
    let mut text = String::new();
    let mut best = i64::MIN;
    let mut any = false;
    for i in 0..n {
        if show_ats[i] > now_ms {
            continue;
        }
        if !any || show_ats[i] >= best {
            any = true;
            best = show_ats[i];
            text = texts[i].clone();
        }
    }
    Ok(text)
}

/// Port of `trimShowAts`.
pub fn trim_show_ats(
    show_ats: Vec<i64>,
    texts: Vec<String>,
    now_ms: i64,
) -> Result<Vec<i64>, String> {
    if show_ats.is_empty() {
        return Ok(Vec::new());
    }
    let n = show_ats.len().min(texts.len());
    let mut latest_at = 0i64;
    let mut have_latest = false;
    let mut future: Vec<i64> = Vec::new();
    for i in 0..n {
        if show_ats[i] > now_ms {
            future.push(show_ats[i]);
        } else if !have_latest || show_ats[i] >= latest_at {
            have_latest = true;
            latest_at = show_ats[i];
        }
    }
    let mut out = Vec::with_capacity(future.len() + usize::from(have_latest));
    if have_latest {
        out.push(latest_at);
    }
    out.extend(future);
    Ok(out)
}

/// Port of `trimTexts`.
pub fn trim_texts(
    show_ats: Vec<i64>,
    texts: Vec<String>,
    now_ms: i64,
) -> Result<Vec<String>, String> {
    if show_ats.is_empty() {
        return Ok(Vec::new());
    }
    let n = show_ats.len().min(texts.len());
    let mut latest_text: Option<String> = None;
    let mut latest_at = 0i64;
    let mut have_latest = false;
    let mut future: Vec<String> = Vec::new();
    for i in 0..n {
        if show_ats[i] > now_ms {
            future.push(texts[i].clone());
        } else if !have_latest || show_ats[i] >= latest_at {
            have_latest = true;
            latest_at = show_ats[i];
            latest_text = Some(texts[i].clone());
        }
    }
    let mut out = Vec::with_capacity(future.len() + usize::from(have_latest));
    if let Some(t) = latest_text {
        out.push(t);
    }
    out.extend(future);
    Ok(out)
}

/// Port of `textAt`.
pub fn text_at(
    starts: Vec<i64>,
    ends: Vec<i64>,
    texts: Vec<String>,
    position_ms: i64,
    offset_ms: i64,
) -> Result<String, String> {
    if position_ms < 0 {
        return Ok(String::new());
    }
    let n = starts.len().min(ends.len()).min(texts.len());
    let mut out = String::new();
    for i in 0..n {
        if texts[i].is_empty() {
            continue;
        }
        let start = starts[i] + offset_ms;
        let end = ends[i] + offset_ms;
        if end < start {
            continue;
        }
        if position_ms >= start && position_ms < end {
            if !out.is_empty() {
                out.push('\n');
            }
            out.push_str(&texts[i]);
        }
    }
    Ok(out)
}

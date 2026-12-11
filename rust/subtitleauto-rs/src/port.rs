//! The Rust port of `portables/subtitle-auto/com/guocheng/mediapocket/subtitleauto/`.

#![forbid(unsafe_code)]

fn lower_root(s: &str) -> String {
    s.to_lowercase()
}

/// Port of `forced`.
pub fn forced(n: String) -> Result<bool, String> {
    let l = lower_root(&n);
    Ok(l.contains("forced") || l.contains("强制"))
}

/// Port of `sparse`.
pub fn sparse(n: String) -> Result<bool, String> {
    let l = lower_root(&n);
    Ok(l.contains("signs")
        || l.contains("songs")
        || l.contains("lyrics")
        || l.contains("歌词")
        || l.contains("特效"))
}

/// Port of `markedDefault`.
pub fn marked_default(n: String) -> Result<bool, String> {
    let l = lower_root(&n);
    Ok(l.contains("default") || l.contains("默认"))
}

/// Port of `secondaryUrl`.
pub fn secondary_url(url: String) -> Result<bool, String> {
    let u = url.trim();
    Ok(u.starts_with("https://") || u.starts_with("http://"))
}

/// Port of `secondaryLocal`.
pub fn secondary_local(url: String) -> Result<bool, String> {
    let u = url.trim();
    Ok(u.starts_with("content:") || u.starts_with("file:") || u.starts_with('/'))
}

/// Port of `media3Label`.
pub fn media3_label(label: String, language: String, codec: String) -> Result<String, String> {
    let name = label.trim();
    let lang = language.trim();
    let code = codec.trim();
    let head = if name.is_empty() {
        if lang.is_empty() {
            "未标语言".to_string()
        } else {
            lang.to_string()
        }
    } else if lang.is_empty() {
        name.to_string()
    } else {
        format!("{name} · {lang}")
    };
    Ok(if code.is_empty() {
        head
    } else {
        format!("{head} · {code}")
    })
}

/// Port of `alreadySpu`.
pub fn already_spu(current: i64, target: i64) -> Result<bool, String> {
    let current = current as i32;
    let target = target as i32;
    Ok((target == -1 || target >= 0) && current == target)
}

/// Port of `takeSearchedSubtitle`.
pub fn take_searched_subtitle(
    user_chose: bool,
    current_spu: i64,
    cues_visible: bool,
    held: bool,
    embedded_on: bool,
) -> Result<bool, String> {
    let current_spu = current_spu as i32;
    if user_chose {
        return Ok(true);
    }
    if held || cues_visible || embedded_on || current_spu >= 0 || current_spu == i32::MIN {
        return Ok(false);
    }
    Ok(true)
}

/// Port of `addonQueryId`.
pub fn addon_query_id(id: String, r#type: String) -> Result<String, String> {
    let trimmed = id.trim();
    // Java String.split(":") keeps middle empties, drops trailing empties.
    let mut p: Vec<&str> = trimmed.split(':').collect();
    while p.last().is_some_and(|s| s.is_empty()) {
        p.pop();
    }
    if p.is_empty() {
        return Ok(String::new());
    }
    let imdb = |s: &str| {
        let b = s.as_bytes();
        if b.len() < 7 || b.len() > 14 || &b[..2] != b"tt" {
            return false;
        }
        b[2..].iter().all(|c| c.is_ascii_digit())
    };
    let digits = |s: &str| !s.is_empty() && s.bytes().all(|c| c.is_ascii_digit());
    if !imdb(p[0]) {
        return Ok(String::new());
    }
    if r#type == "series" {
        if p.len() != 3 || !digits(p[1]) || !digits(p[2]) {
            return Ok(String::new());
        }
        return Ok(format!("{}:{}:{}", p[0], p[1], p[2]));
    }
    Ok(p[0].to_string())
}

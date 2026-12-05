//! The Rust port of `portables/follow/com/guocheng/mediapocket/follow/`.

#![forbid(unsafe_code)]

/// Port of `fusionCount`.
pub fn fusion_count(play_url: String) -> Result<i64, String> {
    if play_url.is_empty() {
        return Ok(0);
    }
    let first = play_url.split("$$$").next().unwrap_or("");
    let mut n: i64 = 0;
    for e in first.split('#') {
        let mut parts = e.splitn(2, '$');
        let _name = parts.next();
        let Some(url) = parts.next() else { continue };
        if url.is_empty() {
            continue;
        }
        n += 1;
    }
    Ok(n)
}

/// Port of `fusionLatest`.
pub fn fusion_latest(play_url: String) -> Result<String, String> {
    let first = play_url.split("$$$").next().unwrap_or("");
    let mut last = String::new();
    for e in first.split('#') {
        let mut parts = e.splitn(2, '$');
        let Some(name) = parts.next() else { continue };
        let Some(url) = parts.next() else { continue };
        if url.is_empty() {
            continue;
        }
        last = name.to_string();
    }
    Ok(last)
}

fn slot(u: &[String], i: usize) -> &str {
    u.get(i).map(String::as_str).unwrap_or("")
}

/// Port of `notice`. Empty → empty vec (not null — JNI/JSON String[] null is awkward).
pub fn notice(updates: Vec<Vec<String>>) -> Result<Vec<String>, String> {
    if updates.is_empty() {
        return Ok(Vec::new());
    }
    if updates.len() == 1 {
        let u = &updates[0];
        let name = slot(u, 0);
        let latest = slot(u, 1);
        let second = if latest.is_empty() {
            "有新的剧集".to_string()
        } else {
            format!("更新到 {latest}")
        };
        return Ok(vec![format!("{name} 有更新"), second]);
    }
    let mut b = String::new();
    for (i, u) in updates.iter().take(4).enumerate() {
        if i > 0 {
            b.push('、');
        }
        b.push_str(slot(u, 0));
    }
    if updates.len() > 4 {
        b.push_str(" 等");
    }
    Ok(vec![format!("{} 部收藏有更新", updates.len()), b])
}

/// Port of `due`.
pub fn due(last: i64, now: i64, hours: i64) -> Result<bool, String> {
    Ok(last <= 0 || now - last >= hours * 3_600_000 || now < last)
}

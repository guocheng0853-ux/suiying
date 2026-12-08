//! The Rust port of `portables/follow-json/com/guocheng/mediapocket/followjson/`.

#![forbid(unsafe_code)]

pub fn contains(ids: Vec<String>, id: String) -> Result<bool, String> {
    Ok(ids.iter().any(|x| x == &id))
}

pub fn trackable(
    has_emby_server: bool,
    emby_type: String,
    has_fusion_site: bool,
) -> Result<bool, String> {
    if has_emby_server {
        Ok(emby_type == "Series")
    } else {
        Ok(has_fusion_site)
    }
}

pub fn has_new(count: i64, seen: i64) -> Result<bool, String> {
    // Java compares as `int`.
    Ok((count as i32) > (seen as i32))
}

pub fn new_count(count: i64, seen: i64) -> Result<i64, String> {
    // Match Java `Math.max(0, count - seen)` with 32-bit wrapping.
    let diff = (count as i32).wrapping_sub(seen as i32);
    Ok(i64::from(diff.max(0)))
}

pub fn record_notify(before_count: i64, seen: i64, count: i64) -> Result<bool, String> {
    let before = before_count as i32;
    let seen = seen as i32;
    let count = count as i32;
    Ok(count > before && count > seen)
}

pub fn seen_update(
    missing: bool,
    cur_count: i64,
    cur_seen: i64,
    opened: i64,
) -> Result<Vec<i64>, String> {
    let opened = opened as i32;
    let cur_count = cur_count as i32;
    let _ = cur_seen;
    if missing {
        if opened <= 0 {
            return Ok(vec![0, 0]);
        }
        return Ok(vec![i64::from(opened), i64::from(opened)]);
    }
    let seen = opened.max(cur_count);
    let mut count = cur_count;
    if opened > count {
        count = opened;
    }
    Ok(vec![i64::from(seen), i64::from(count)])
}

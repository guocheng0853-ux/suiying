//! The Rust port of `portables/episode-source/com/guocheng/mediapocket/episodesource/`.

#![forbid(unsafe_code)]

/// Port of `key`.
pub fn key(
    info_hash: String,
    file_idx: i64,
    url: String,
    external_url: String,
) -> Result<String, String> {
    let file_idx = file_idx as i32;
    if !info_hash.is_empty() {
        return Ok(format!("bt:{}:{}", info_hash.to_lowercase(), file_idx));
    }
    if !url.is_empty() {
        return Ok(format!("url:{url}"));
    }
    Ok(format!("ext:{external_url}"))
}

/// Port of `windowX`.
pub fn window_x(screen_w: i64, panel_w: i64, edge: i64) -> Result<i64, String> {
    let screen_w = screen_w as i32;
    let panel_w = panel_w as i32;
    let edge = edge as i32;
    if screen_w <= 0 || panel_w <= 0 {
        return Ok(edge as i64);
    }
    let side = edge.wrapping_add(panel_w).wrapping_add(edge);
    Ok(
        if screen_w.wrapping_sub(side).wrapping_sub(panel_w) >= edge {
            side as i64
        } else {
            edge as i64
        },
    )
}

/// Port of `detail`.
pub fn detail(tags: Vec<String>, addon: String) -> Result<String, String> {
    let mut b = String::new();
    for t in tags {
        if t.is_empty() {
            continue;
        }
        if !b.is_empty() {
            b.push_str(" · ");
        }
        b.push_str(&t);
    }
    let n = addon.replace('\n', " ").trim().to_string();
    if !n.is_empty() {
        if !b.is_empty() {
            b.push_str(" · ");
        }
        b.push_str(&n);
    }
    Ok(b)
}

//! The Rust port of `portables/emby-static-url/com/guocheng/mediapocket/embystaticurl/`.

#![forbid(unsafe_code)]

/// Port of `pickDirectRaw`.
pub fn pick_direct_raw(direct_stream_url: String, path: String) -> Result<String, String> {
    if !direct_stream_url.is_empty() {
        return Ok(direct_stream_url);
    }
    if path.starts_with("http://") || path.starts_with("https://") {
        return Ok(path);
    }
    Ok(String::new())
}

/// Port of `staticUrl`.
pub fn static_url(url: String) -> Result<bool, String> {
    Ok(url.to_lowercase().contains("static=true"))
}

/// Port of `ensureStatic`.
pub fn ensure_static(url: String) -> Result<String, String> {
    if url.is_empty() {
        return Ok(url);
    }
    if static_url(url.clone())? {
        return Ok(url);
    }
    Ok(if url.contains('?') {
        format!("{url}&static=true")
    } else {
        format!("{url}?static=true")
    })
}

fn enc(s: &str) -> String {
    // Match Java URLEncoder.encode(s, "UTF-8") for typical session ids (alnum + -_).
    let mut out = String::new();
    for b in s.bytes() {
        match b {
            b'A'..=b'Z' | b'a'..=b'z' | b'0'..=b'9' | b'-' | b'_' | b'.' | b'*' => {
                out.push(b as char);
            }
            b' ' => out.push('+'),
            _ => out.push_str(&format!("%{b:02X}")),
        }
    }
    out
}

/// Port of `withPlaySession`.
pub fn with_play_session(url: String, play_session_id: String) -> Result<String, String> {
    if url.is_empty() {
        return Ok(url);
    }
    if play_session_id.is_empty() {
        return Ok(url);
    }
    if url.to_lowercase().contains("playsessionid=") {
        return Ok(url);
    }
    Ok(if url.contains('?') {
        format!("{url}&PlaySessionId={}", enc(&play_session_id))
    } else {
        format!("{url}?PlaySessionId={}", enc(&play_session_id))
    })
}

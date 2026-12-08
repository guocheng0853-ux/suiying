//! The Rust port of `portables/sniff-json/com/guocheng/mediapocket/sniffjson/`.

#![forbid(unsafe_code)]

/// Port of `httpUrl` — Java `(?i)^https?://.+`
pub fn http_url(url: String) -> Result<bool, String> {
    Ok(is_http_url(&url))
}

fn is_http_url(url: &str) -> bool {
    let rest = if let Some(r) = strip_prefix_ignore_ascii_case(url, "https://") {
        r
    } else if let Some(r) = strip_prefix_ignore_ascii_case(url, "http://") {
        r
    } else {
        return false;
    };
    !rest.is_empty()
}

fn strip_prefix_ignore_ascii_case<'a>(s: &'a str, prefix: &str) -> Option<&'a str> {
    let sb = s.as_bytes();
    let pb = prefix.as_bytes();
    if sb.len() < pb.len() {
        return None;
    }
    if !sb[..pb.len()].eq_ignore_ascii_case(pb) {
        return None;
    }
    Some(&s[pb.len()..])
}

/// Port of `pickUrl`.
pub fn pick_url(top: String, data: String) -> Result<String, String> {
    if !top.is_empty() { Ok(top) } else { Ok(data) }
}

/// Port of `parserIndices`.
pub fn parser_indices(urls: Vec<String>, max: i64) -> Result<Vec<i64>, String> {
    let max = max as i32;
    if max <= 0 {
        return Ok(Vec::new());
    }
    let n = urls.len().min(64);
    let mut out = Vec::new();
    for i in 0..n {
        if out.len() as i32 >= max {
            break;
        }
        if is_http_url(&urls[i]) {
            out.push(i as i64);
        }
    }
    Ok(out)
}

/// Port of `needUserAgent`.
pub fn need_user_agent(ua: String, header_has_ua: bool) -> Result<bool, String> {
    Ok(!ua.is_empty() && !header_has_ua)
}

/// Port of `needReferer`.
pub fn need_referer(referer: String, header_has_referer: bool) -> Result<bool, String> {
    Ok(!referer.is_empty() && !header_has_referer)
}

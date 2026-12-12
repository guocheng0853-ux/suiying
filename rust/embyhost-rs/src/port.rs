//! The Rust port of `portables/emby-host/com/guocheng/mediapocket/embyhost/`.

#![forbid(unsafe_code)]

/// Port of `host`: Java `new URI(base).getHost()`; null/empty host or any exception → `base`.
pub fn host(base: String) -> Result<String, String> {
    Ok(match java_uri_host(&base) {
        Some(h) if !h.is_empty() => h,
        _ => base,
    })
}

/// Best-effort match of `java.net.URI#getHost` for absolute http(s) URIs.
fn java_uri_host(raw: &str) -> Option<String> {
    // java.net.URI rejects many malformed strings with URISyntaxException → None → return base.
    let bytes = raw.as_bytes();
    let mut i = 0;
    // scheme
    while i < bytes.len() {
        let c = bytes[i];
        if c == b':' {
            break;
        }
        if !(c.is_ascii_alphanumeric() || matches!(c, b'+' | b'-' | b'.')) {
            return None;
        }
        i += 1;
    }
    if i == 0 || i + 2 >= bytes.len() || &bytes[i..i + 3] != b"://" {
        // No scheme:// → typically no host in java.net.URI
        return None;
    }
    i += 3;
    let auth_start = i;
    while i < bytes.len() && !matches!(bytes[i], b'/' | b'?' | b'#') {
        i += 1;
    }
    let authority = &raw[auth_start..i];
    if authority.is_empty() {
        return Some(String::new());
    }
    // strip userinfo
    let hostport = match authority.rfind('@') {
        Some(at) => &authority[at + 1..],
        None => authority,
    };
    if hostport.is_empty() {
        return Some(String::new());
    }
    // IPv6 in brackets — Java URI.getHost() keeps the brackets on this JDK.
    if hostport.as_bytes()[0] == b'[' {
        let end = hostport.find(']')?;
        return Some(hostport[..=end].to_string());
    }
    // host[:port]
    let host = match hostport.rfind(':') {
        Some(colon) => {
            // if more than one colon without brackets, ambiguous — Java URI may reject
            if hostport[..colon].contains(':') {
                return None;
            }
            &hostport[..colon]
        }
        None => hostport,
    };
    Some(host.to_string())
}

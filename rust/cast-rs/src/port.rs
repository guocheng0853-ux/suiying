//! The Rust port of `portables/cast/com/guocheng/mediapocket/cast/`.

#![forbid(unsafe_code)]

fn uri_illegal_chars(raw: &str) -> bool {
    raw.chars().any(|c| {
        c.is_whitespace() || matches!(c, '{' | '}' | '|' | '\\' | '^' | '`' | '<' | '>' | '"')
    })
}

fn scheme_ok(scheme: &str) -> bool {
    let mut chars = scheme.chars();
    match chars.next() {
        Some(c) if c.is_ascii_alphabetic() => {}
        _ => return false,
    }
    chars.all(|c| c.is_ascii_alphanumeric() || matches!(c, '+' | '-' | '.'))
}

/// Port of `problem`.
pub fn problem(raw: String, has_request_headers: bool) -> Result<String, String> {
    if raw.is_empty() {
        return Ok("请先选择片源".to_string());
    }
    if uri_illegal_chars(&raw) {
        return Ok("播放地址无效，请更换片源。".to_string());
    }
    let parsed = match javaish_uri(&raw) {
        Ok(p) => p,
        Err(_) => return Ok("播放地址无效，请更换片源。".to_string()),
    };
    let Some(scheme) = parsed.scheme.as_deref() else {
        return Ok(
            "此片源不是 HTTP(S) 直链。磁力/P2P 片源请在应用内播放，或更换直链。".to_string(),
        );
    };
    let Some(host) = parsed.host.as_deref() else {
        return Ok(
            "此片源不是 HTTP(S) 直链。磁力/P2P 片源请在应用内播放，或更换直链。".to_string(),
        );
    };
    if !(scheme.eq_ignore_ascii_case("http") || scheme.eq_ignore_ascii_case("https")) {
        return Ok(
            "此片源不是 HTTP(S) 直链。磁力/P2P 片源请在应用内播放，或更换直链。".to_string(),
        );
    }
    let h = host.to_lowercase().replace('[', "").replace(']', "");
    if h == "localhost"
        || h.ends_with(".localhost")
        || h.starts_with("127.")
        || h == "::1"
        || h == "0.0.0.0"
        || h == "::"
    {
        return Ok(
            "此地址仅在手机本机可用，电视无法直接访问。请换可被电视访问的直链。".to_string(),
        );
    }
    if parsed.has_user_info {
        return Ok("此地址包含账号凭据，请换无需额外登录的片源。".to_string());
    }
    if has_request_headers {
        return Ok(
            "此片源需要专用请求头或登录凭据，电视无法直接取流。请换无需额外请求头的直链。"
                .to_string(),
        );
    }
    Ok(String::new())
}

struct Javaish {
    scheme: Option<String>,
    host: Option<String>,
    has_user_info: bool,
    /// Path for hierarchical URIs, or the raw relative form.
    path: String,
}

fn javaish_uri(raw: &str) -> Result<Javaish, ()> {
    if let Some(idx) = raw.find("://") {
        let scheme = &raw[..idx];
        if !scheme_ok(scheme) {
            return Err(());
        }
        let rest = &raw[idx + 3..];
        let (authority, path) = match rest.find('/') {
            Some(p) => (&rest[..p], &rest[p..]),
            None => (rest, ""),
        };
        let (userinfo, hostport) = match authority.find('@') {
            Some(a) => (Some(&authority[..a]), &authority[a + 1..]),
            None => (None, authority),
        };
        let host = if hostport.starts_with('[') {
            match hostport.find(']') {
                Some(e) => Some(hostport[..=e].to_string()),
                None => return Err(()),
            }
        } else {
            let h = hostport.split(':').next().unwrap_or("");
            if h.is_empty() {
                None
            } else {
                Some(h.to_string())
            }
        };
        return Ok(Javaish {
            scheme: Some(scheme.to_string()),
            host,
            has_user_info: userinfo.is_some(),
            path: path.to_string(),
        });
    }
    if let Some(idx) = raw.find(':') {
        // Opaque or scheme-only: scheme must be valid and ssp non-empty.
        let scheme = &raw[..idx];
        let ssp = &raw[idx + 1..];
        if !scheme_ok(scheme) || ssp.is_empty() {
            return Err(());
        }
        // Opaque URI → no host (same as Java for cast checks).
        return Ok(Javaish {
            scheme: Some(scheme.to_string()),
            host: None,
            has_user_info: false,
            path: String::new(),
        });
    }
    // Relative path URI — host null; path is the string (Java getPath).
    Ok(Javaish {
        scheme: None,
        host: None,
        has_user_info: false,
        path: raw.to_string(),
    })
}

/// Port of `mime`.
pub fn mime(url: String) -> Result<String, String> {
    if uri_illegal_chars(&url) {
        return Ok("video/*".to_string());
    }
    let path = match javaish_uri(&url) {
        Ok(u) => {
            let p = if !u.path.is_empty() {
                u.path
            } else {
                // Opaque / empty path → no extension match.
                String::new()
            };
            p
        }
        Err(_) => return Ok("video/*".to_string()),
    };
    let path = path.split('?').next().unwrap_or(&path).to_lowercase();
    Ok(if path.ends_with(".m3u8") {
        "application/vnd.apple.mpegurl".to_string()
    } else if path.ends_with(".mp4") || path.ends_with(".m4v") {
        "video/mp4".to_string()
    } else if path.ends_with(".mkv") {
        "video/x-matroska".to_string()
    } else if path.ends_with(".ts") {
        "video/mp2t".to_string()
    } else if path.ends_with(".webm") {
        "video/webm".to_string()
    } else {
        "video/*".to_string()
    })
}

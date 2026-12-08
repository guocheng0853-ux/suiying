//! The Rust port of `portables/external-play/com/guocheng/mediapocket/externalplay/`.

#![forbid(unsafe_code)]

/// Port of `playable`.
pub fn playable(action: String, data: String, mime: String) -> Result<bool, String> {
    if action != "android.intent.action.VIEW" || data.is_empty() {
        return Ok(false);
    }
    if mime.to_lowercase().starts_with("video/") {
        return allowed_video(data);
    }
    video_path(data)
}

/// Port of `allowedVideo`.
pub fn allowed_video(data: String) -> Result<bool, String> {
    match javaish_uri(&data) {
        Ok(u) => {
            let scheme = u.scheme.as_deref().unwrap_or("").to_lowercase();
            Ok(scheme == "http"
                || scheme == "https"
                || scheme == "file"
                || scheme == "content"
                || scheme.is_empty())
        }
        Err(()) => scheme_video(data),
    }
}

/// Port of `videoPath`.
pub fn video_path(data: String) -> Result<bool, String> {
    match javaish_uri(&data) {
        Ok(u) => {
            let scheme = u.scheme.as_deref().unwrap_or("").to_lowercase();
            if !(scheme == "http" || scheme == "https" || scheme == "file") {
                return Ok(false);
            }
            video_name(u.path.to_lowercase())
        }
        Err(()) => Ok(scheme_video(data.clone())? && video_name(raw_name(data)?)?),
    }
}

/// Port of `schemeVideo`.
pub fn scheme_video(data: String) -> Result<bool, String> {
    let low = data.trim().to_lowercase();
    Ok(low.starts_with("http://")
        || low.starts_with("https://")
        || low.starts_with("file:/")
        || low.starts_with("content://"))
}

/// Port of `rawName`.
pub fn raw_name(data: String) -> Result<String, String> {
    let q = data.find('?').unwrap_or(data.len());
    let tail = &data[..q];
    let slash = tail
        .rfind('/')
        .into_iter()
        .chain(tail.rfind('\\'))
        .max()
        .unwrap_or(usize::MAX);
    let name = if slash == usize::MAX {
        tail
    } else {
        &tail[slash + 1..]
    };
    Ok(url_decode(name).unwrap_or_else(|_| name.to_string()))
}

/// Port of `videoName`.
pub fn video_name(name: String) -> Result<bool, String> {
    let low = name.to_lowercase();
    Ok(low.ends_with(".mp4")
        || low.ends_with(".mkv")
        || low.ends_with(".webm")
        || low.ends_with(".avi")
        || low.ends_with(".ts")
        || low.ends_with(".m4v")
        || low.ends_with(".mov")
        || low.ends_with(".flv")
        || low.ends_with(".m3u8"))
}

/// Port of `title`.
pub fn title(data: String, extra: String) -> Result<String, String> {
    if !extra.trim().is_empty() {
        return Ok(extra.trim().to_string());
    }
    match javaish_uri(&data) {
        Ok(u) => {
            if u.path.is_empty() {
                return Ok("外部视频".into());
            }
            let slash = u.path.rfind('/').unwrap_or(usize::MAX);
            let name = if slash == usize::MAX {
                u.path.as_str()
            } else {
                &u.path[slash + 1..]
            };
            let name = url_decode(name).unwrap_or_else(|_| name.to_string());
            Ok(if name.is_empty() {
                "外部视频".into()
            } else {
                name
            })
        }
        Err(()) => {
            let name = raw_name(data)?;
            Ok(if name.is_empty() {
                "外部视频".into()
            } else {
                name
            })
        }
    }
}

/// Port of `watchId`.
pub fn watch_id(data: String) -> Result<String, String> {
    let h = java_string_hash(&data);
    Ok(format!("external:{:x}", h as u32))
}

/// Port of `importUrl`. Java `null` → `None`.
pub fn import_url(raw: String) -> Result<Option<String>, String> {
    if raw.is_empty() {
        return Ok(None);
    }
    let trimmed = raw.trim();
    let Ok(u) = javaish_uri(trimmed) else {
        return Ok(None);
    };
    let scheme = u.scheme.as_deref().unwrap_or("");
    let host = u.host.as_deref().unwrap_or("");
    if !scheme.eq_ignore_ascii_case("suiying") || !host.eq_ignore_ascii_case("import") {
        return Ok(None);
    }
    let q = u.raw_query.clone().unwrap_or_default();
    let mut found = query_value(q.clone(), "url".into())?;
    if found.is_none() {
        found = query_value(q, "config".into())?;
    }
    if found.is_none() && u.path.len() > 1 {
        found = Some(url_decode(&u.path[1..]).unwrap_or_else(|_| u.path[1..].to_string()));
    }
    match found {
        Some(v) => http_config(v),
        None => Ok(None),
    }
}

/// Port of `queryValue`.
pub fn query_value(query: String, key: String) -> Result<Option<String>, String> {
    if query.is_empty() {
        return Ok(None);
    }
    for part in query.split('&') {
        let Some(eq) = part.find('=') else {
            continue;
        };
        if eq == 0 {
            continue;
        }
        if &part[..eq] != key {
            continue;
        }
        return Ok(Some(url_decode(&part[eq + 1..]).unwrap_or_default()));
    }
    Ok(None)
}

/// Port of `httpConfig`.
pub fn http_config(value: String) -> Result<Option<String>, String> {
    if value.is_empty() {
        return Ok(None);
    }
    let Ok(u) = javaish_uri(value.trim()) else {
        return Ok(None);
    };
    let scheme = u.scheme.as_deref().unwrap_or("");
    if !(scheme.eq_ignore_ascii_case("http") || scheme.eq_ignore_ascii_case("https"))
        || u.host.as_ref().map(|h| h.is_empty()).unwrap_or(true)
        || u.has_user_info
    {
        return Ok(None);
    }
    Ok(Some(value.trim().to_string()))
}

fn java_string_hash(s: &str) -> i32 {
    let mut h: i32 = 0;
    for c in s.encode_utf16() {
        h = h.wrapping_mul(31).wrapping_add(c as i32);
    }
    h
}

fn url_decode(s: &str) -> Result<String, ()> {
    let bytes = s.as_bytes();
    let mut out = Vec::with_capacity(bytes.len());
    let mut i = 0;
    while i < bytes.len() {
        match bytes[i] {
            b'+' => {
                out.push(b' ');
                i += 1;
            }
            b'%' if i + 2 < bytes.len() => {
                let h = hex(bytes[i + 1]).ok_or(())?;
                let l = hex(bytes[i + 2]).ok_or(())?;
                out.push((h << 4) | l);
                i += 3;
            }
            b'%' => return Err(()),
            c => {
                out.push(c);
                i += 1;
            }
        }
    }
    String::from_utf8(out).map_err(|_| ())
}

fn hex(b: u8) -> Option<u8> {
    match b {
        b'0'..=b'9' => Some(b - b'0'),
        b'a'..=b'f' => Some(b - b'a' + 10),
        b'A'..=b'F' => Some(b - b'A' + 10),
        _ => None,
    }
}

struct Javaish {
    scheme: Option<String>,
    host: Option<String>,
    has_user_info: bool,
    path: String,
    raw_query: Option<String>,
}

fn scheme_ok(scheme: &str) -> bool {
    let mut chars = scheme.chars();
    let Some(first) = chars.next() else {
        return false;
    };
    if !first.is_ascii_alphabetic() {
        return false;
    }
    chars.all(|c| c.is_ascii_alphanumeric() || matches!(c, '+' | '-' | '.'))
}

fn uri_illegal(raw: &str) -> bool {
    raw.chars().any(|c| {
        let u = c as u32;
        u < 0x20
            || u == 0x7f
            || matches!(
                c,
                ' ' | '"' | '<' | '>' | '\\' | '^' | '`' | '{' | '}' | '|'
            )
            || matches!(
                u,
                0xa0 | 0x1680 | 0x2000..=0x200b | 0x2028 | 0x2029 | 0x202f | 0x205f | 0x3000
            )
    })
}

fn javaish_uri(raw: &str) -> Result<Javaish, ()> {
    if uri_illegal(raw) {
        return Err(());
    }
    let (before_q, query) = match raw.find('?') {
        Some(i) => (&raw[..i], Some(raw[i + 1..].to_string())),
        None => (raw, None),
    };
    if let Some(idx) = before_q.find("://") {
        let scheme = &before_q[..idx];
        if !scheme_ok(scheme) {
            return Err(());
        }
        let rest = &before_q[idx + 3..];
        let (authority, path) = match rest.find('/') {
            Some(p) => (&rest[..p], rest[p..].to_string()),
            None => (rest, String::new()),
        };
        let (userinfo, hostport) = match authority.find('@') {
            Some(a) => (Some(&authority[..a]), &authority[a + 1..]),
            None => (None, authority),
        };
        let host = if hostport.is_empty() {
            None
        } else if hostport.starts_with('[') {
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
            path,
            raw_query: query,
        });
    }
    if let Some(idx) = before_q.find(':') {
        let scheme = &before_q[..idx];
        let ssp = &before_q[idx + 1..];
        // No '/' before ':' → Java attempts a scheme parse (not a relative path).
        if !scheme.contains('/') {
            if scheme.is_empty() || !scheme_ok(scheme) {
                return Err(());
            }
            if ssp.is_empty() {
                return Err(()); // Expected scheme-specific part
            }
            if ssp.starts_with('/') {
                // Hierarchical with empty authority: file:/tmp/x
                return Ok(Javaish {
                    scheme: Some(scheme.to_string()),
                    host: None,
                    has_user_info: false,
                    path: ssp.to_string(),
                    raw_query: query,
                });
            }
            // Opaque: path is null in Java.
            return Ok(Javaish {
                scheme: Some(scheme.to_string()),
                host: None,
                has_user_info: false,
                path: String::new(),
                raw_query: query,
            });
        }
        // '/' before ':' → relative path that may contain ':'
    }
    Ok(Javaish {
        scheme: None,
        host: None,
        has_user_info: false,
        path: before_q.to_string(),
        raw_query: query,
    })
}

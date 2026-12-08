//! Port of `EmbyStreamRules`: Emby stream/image URL builders.

#![forbid(unsafe_code)]

/// Port of `authenticateUrl`.
pub fn authenticate_url(base: String) -> Result<String, String> {
    join(server(base)?, "/Users/AuthenticateByName".to_string())
}

/// Port of `thumbnailImageUrl`.
pub fn thumbnail_image_url(
    base: String,
    item_id: String,
    token: String,
    position_ticks: i64,
    media_source_id: String,
    tag: String,
) -> Result<String, String> {
    let mut q = format!(
        "/Items/{}/Images/Thumbnail?quality=90&PositionTicks={}",
        java_url_encode(&item_id),
        position_ticks.max(0)
    );
    if !media_source_id.is_empty() {
        q.push_str("&MediaSourceId=");
        q.push_str(&java_url_encode(&media_source_id));
    }
    if !tag.is_empty() {
        q.push_str("&tag=");
        q.push_str(&java_url_encode(&tag));
    }
    Ok(with_key(&join(server(base)?, q)?, &token))
}

/// Port of `chapterImage`.
pub fn chapter_image(
    base: String,
    item_id: String,
    index: i64,
    token: String,
    tag: String,
) -> Result<String, String> {
    let index = (index as i32).max(0);
    let mut q = format!(
        "/Items/{}/Images/Chapter/{}?maxWidth=320&quality=80",
        java_url_encode(&item_id),
        index
    );
    if !tag.is_empty() {
        q.push_str("&tag=");
        q.push_str(&java_url_encode(&tag));
    }
    Ok(with_key(&join(server(base)?, q)?, &token))
}

/// Port of `directUrl`.
pub fn direct_url(
    base: String,
    item_id: String,
    media_source_id: String,
    play_session_id: String,
    token: String,
) -> Result<String, String> {
    let mut q = format!("/Videos/{}/stream?static=true", java_url_encode(&item_id));
    if !media_source_id.is_empty() {
        q.push_str("&MediaSourceId=");
        q.push_str(&java_url_encode(&media_source_id));
    }
    if !play_session_id.is_empty() {
        q.push_str("&PlaySessionId=");
        q.push_str(&java_url_encode(&play_session_id));
    }
    Ok(with_key(&join(server(base)?, q)?, &token))
}

fn server(raw: String) -> Result<String, String> {
    let trimmed = raw.trim();
    if trimmed.is_empty() {
        return Err(iae("请填写服务器地址"));
    }
    let mut s = trimmed.to_string();
    while s.ends_with('/') {
        s.pop();
    }
    let u = match parse_uri(&s) {
        Ok(u) => u,
        Err(_) => {
            return Err(iae(
                "服务器地址无效，请填写以 http:// 或 https:// 开头的地址（可带端口）",
            ));
        }
    };
    let scheme = match u.scheme.as_deref() {
        Some(scheme)
            if scheme.eq_ignore_ascii_case("http") || scheme.eq_ignore_ascii_case("https") =>
        {
            ascii_lower(scheme)
        }
        _ => return Err(iae("服务器地址需要以 http:// 或 https:// 开头")),
    };
    let host = match u.host.as_deref() {
        Some(h) if !h.is_empty() => h.to_string(),
        _ => return Err(iae("服务器地址缺少主机名")),
    };
    if u.userinfo.is_some() {
        return Err(iae("请不要把账号写在地址里，填写下方的用户名和密码"));
    }
    let mut path = u.path.unwrap_or_default();
    while path.ends_with('/') && path.len() > 1 {
        path.pop();
    }
    if path == "/" {
        path.clear();
    }
    rebuild_server(
        &scheme,
        &host,
        u.port,
        if path.is_empty() { None } else { Some(&path) },
    )
}

fn join(base: String, path: String) -> Result<String, String> {
    if path.is_empty() {
        return Ok(base);
    }
    if path.starts_with("http://") || path.starts_with("https://") {
        return Ok(path);
    }
    Ok(if path.starts_with('/') {
        format!("{base}{path}")
    } else {
        format!("{base}/{path}")
    })
}

fn iae(msg: &str) -> String {
    format!("IllegalArgumentException: {msg}")
}

fn with_key(url: &str, token: &str) -> String {
    if url.is_empty() || token.is_empty() {
        return url.to_string();
    }
    if ascii_lower(url).contains("api_key=") {
        return url.to_string();
    }
    let sep = if url.contains('?') { "&" } else { "?" };
    format!("{url}{sep}api_key={}", java_url_encode(token))
}

fn ascii_lower(s: &str) -> String {
    s.chars()
        .map(|c| {
            if c.is_ascii_uppercase() {
                char::from((c as u8) + 32)
            } else {
                c
            }
        })
        .collect()
}

fn java_url_encode(s: &str) -> String {
    let mut out = String::with_capacity(s.len() * 3);
    for &b in s.as_bytes() {
        match b {
            b'A'..=b'Z' | b'a'..=b'z' | b'0'..=b'9' | b'-' | b'_' | b'.' | b'*' => {
                out.push(b as char);
            }
            b' ' => out.push('+'),
            _ => {
                use std::fmt::Write as _;
                let _ = write!(out, "%{b:02X}");
            }
        }
    }
    out
}

#[derive(Clone, Debug)]
struct UriParts {
    scheme: Option<String>,
    userinfo: Option<String>,
    host: Option<String>,
    port: i32,
    path: Option<String>,
}

fn is_scheme_char(c: char) -> bool {
    c.is_ascii_alphanumeric() || c == '+' || c == '-' || c == '.'
}

fn is_java_uri_scheme(s: &str) -> bool {
    let mut chars = s.chars();
    match chars.next() {
        Some(c) if c.is_ascii_alphabetic() => chars.all(is_scheme_char),
        _ => false,
    }
}

fn parse_uri(s: &str) -> Result<UriParts, ()> {
    if s.chars().any(|c| c.is_whitespace() || c == '\\') {
        return Err(());
    }
    let (scheme, after_scheme) = if let Some(i) = s.find(':') {
        let cand = &s[..i];
        if is_java_uri_scheme(cand) {
            (Some(cand.to_string()), &s[i + 1..])
        } else {
            (None, s)
        }
    } else {
        (None, s)
    };

    if let Some(rest) = after_scheme.strip_prefix("//") {
        let (authority, path) = split_authority_path(rest);
        let (userinfo, host_port) = match authority.find('@') {
            Some(at) => (Some(authority[..at].to_string()), &authority[at + 1..]),
            None => (None, authority),
        };
        if host_port.is_empty() {
            return Ok(UriParts {
                scheme,
                userinfo,
                host: None,
                port: -1,
                path: Some(path.to_string()),
            });
        }
        let (host, port) = split_host_port(host_port)?;
        Ok(UriParts {
            scheme,
            userinfo,
            host: Some(host),
            port,
            path: Some(path.to_string()),
        })
    } else {
        Ok(UriParts {
            scheme,
            userinfo: None,
            host: None,
            port: -1,
            path: Some(after_scheme.to_string()),
        })
    }
}

fn split_authority_path(rest: &str) -> (&str, &str) {
    let end = rest.find(['/', '?', '#']).unwrap_or(rest.len());
    (&rest[..end], &rest[end..])
}

fn split_host_port(host_port: &str) -> Result<(String, i32), ()> {
    if let Some(stripped) = host_port.strip_prefix('[') {
        let close = stripped.find(']').ok_or(())?;
        let host = format!("[{}]", &stripped[..close]);
        let after = &stripped[close + 1..];
        if after.is_empty() {
            return Ok((host, -1));
        }
        if let Some(p) = after.strip_prefix(':') {
            let port: i32 = p.parse().map_err(|_| ())?;
            if !(0..=65535).contains(&port) {
                return Err(());
            }
            return Ok((host, if port == 0 { -1 } else { port }));
        }
        return Err(());
    }
    if let Some(i) = host_port.rfind(':') {
        let host = &host_port[..i];
        let port_s = &host_port[i + 1..];
        if !port_s.is_empty() && port_s.chars().all(|c| c.is_ascii_digit()) {
            if host.is_empty() {
                return Err(());
            }
            let port: i32 = port_s.parse().map_err(|_| ())?;
            if !(0..=65535).contains(&port) {
                return Err(());
            }
            return Ok((host.to_string(), if port == 0 { -1 } else { port }));
        }
    }
    if host_port.is_empty() {
        return Err(());
    }
    Ok((host_port.to_string(), -1))
}

fn rebuild_server(
    scheme: &str,
    host: &str,
    port: i32,
    path: Option<&str>,
) -> Result<String, String> {
    let mut out = String::new();
    out.push_str(scheme);
    out.push_str("://");
    out.push_str(host);
    if port >= 0 {
        out.push(':');
        out.push_str(&port.to_string());
    }
    if let Some(p) = path {
        if !p.is_empty() {
            if !p.starts_with('/') {
                out.push('/');
            }
            out.push_str(p);
        }
    }
    Ok(out)
}

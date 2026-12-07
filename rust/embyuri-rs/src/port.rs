//! Port of `EmbyUriRules`: EmbyApi URI helpers.

#![forbid(unsafe_code)]

const OFFICIAL_CLIENT: &str = "Emby";

/// Port of `withClient`.
pub fn with_client(base: String, url: String, client: String) -> Result<String, String> {
    if url.is_empty() {
        return Ok(url);
    }
    if clean(&client) != OFFICIAL_CLIENT {
        return Ok(url);
    }
    if !same_server(base, url.clone())? {
        return Ok(url);
    }
    if ascii_lower(&url).contains("x-emby-client=") {
        return Ok(url);
    }
    let sep = if url.contains('?') { "&" } else { "?" };
    Ok(format!(
        "{url}{sep}X-Emby-Client={}",
        java_url_encode(OFFICIAL_CLIENT)
    ))
}

/// Port of `server`.
pub fn server(raw: String) -> Result<String, String> {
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
    rebuild_server(&scheme, &host, u.port, if path.is_empty() { None } else { Some(&path) })
}

/// Port of `join`.
pub fn join(base: String, path: String) -> Result<String, String> {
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

/// Port of `sameServer`.
pub fn same_server(base: String, url: String) -> Result<bool, String> {
    let Ok(server_s) = server(base) else {
        return Ok(false);
    };
    let Ok(b) = parse_uri(&server_s) else {
        return Ok(false);
    };
    let Ok(u) = parse_uri(&url) else {
        return Ok(false);
    };
    let Some(uh) = u.host.as_deref() else {
        return Ok(true);
    };
    let Some(bh) = b.host.as_deref() else {
        return Ok(false);
    };
    Ok(uh.eq_ignore_ascii_case(bh) && effective_port(&u) == effective_port(&b))
}

/// Port of `keyed`.
pub fn keyed(base: String, url: String, token: String) -> Result<String, String> {
    if same_server(base, url.clone())? {
        Ok(with_key(&url, &token))
    } else {
        Ok(url)
    }
}

/// Port of `imageUrl`.
pub fn image_url(
    base: String,
    item_id: String,
    kind: String,
    token: String,
    max_width: i64,
    max_height: i64,
    tag: String,
) -> Result<String, String> {
    let k = if kind.is_empty() {
        "Primary".to_string()
    } else {
        kind
    };
    let max_width = max_width as i32;
    let max_height = max_height as i32;
    let mut q = format!(
        "/Items/{}/Images/{}?maxWidth={}&quality=90",
        java_url_encode(&item_id),
        java_url_encode(&k),
        round_up100(i32::max(100, max_width))
    );
    if max_height > 0 {
        q.push_str(&format!("&maxHeight={}", round_up100(max_height)));
    }
    if !tag.is_empty() {
        q.push_str(&format!("&tag={}", java_url_encode(&tag)));
    }
    let joined = join(server(base)?, q)?;
    Ok(with_key(&joined, &token))
}

fn iae(msg: &str) -> String {
    format!("IllegalArgumentException: {msg}")
}

fn clean(v: &str) -> String {
    v.replace('"', "")
        .replace('\r', "")
        .replace('\n', "")
        .replace(',', "")
        .trim()
        .to_string()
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

fn round_up100(px: i32) -> i32 {
    if px <= 0 {
        return 100;
    }
    let m = px % 100;
    if m == 0 {
        px
    } else {
        px + (100 - m)
    }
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
    /// -1 when omitted (Java `URI.getPort()`).
    port: i32,
    path: Option<String>,
}

fn effective_port(u: &UriParts) -> i32 {
    if u.port > 0 {
        return u.port;
    }
    match u.scheme.as_deref() {
        Some(s) if s.eq_ignore_ascii_case("https") => 443,
        _ => 80,
    }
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

/// Approximate `java.net.URI` for the Emby server helpers (absolute http(s) + relative).
fn parse_uri(s: &str) -> Result<UriParts, ()> {
    // Java URI rejects whitespace and a few others with URISyntaxException.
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
            // Java: "//" with empty host — host null / empty depending; treat as empty host.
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
        // Opaque or path-only: no host.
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
    // Authority ends at first /, ?, or #.
    let end = rest
        .find(['/', '?', '#'])
        .unwrap_or(rest.len());
    (&rest[..end], &rest[end..])
}

fn split_host_port(host_port: &str) -> Result<(String, i32), ()> {
    // IPv6 in brackets: [addr]:port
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
    // Last colon for port (not scheme).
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
    // Mirror `new URI(scheme, null, host, port, path, null, null).toASCIIString()`.
    // ASCII hosts: scheme://host[:port][/path]
    let mut out = String::new();
    out.push_str(scheme);
    out.push_str("://");
    // Java toASCIIString lowercases? Host from getHost is usually as-parsed; keep as-is.
    // For IPv6, host already has brackets from our parser when present.
    if host.starts_with('[') {
        out.push_str(host);
    } else {
        // IDN: ASCII only in our cases; pass through.
        out.push_str(host);
    }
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

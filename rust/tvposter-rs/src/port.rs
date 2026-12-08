//! The Rust port of `portables/tv-poster/com/guocheng/mediapocket/tvposter/`.

#![forbid(unsafe_code)]

use regex::Regex;
use std::collections::HashMap;
use std::sync::OnceLock;

fn marker() -> &'static Regex {
    static R: OnceLock<Regex> = OnceLock::new();
    R.get_or_init(|| Regex::new(r"@([A-Za-z][A-Za-z0-9-]*)=").expect("MARKER"))
}

fn metahub_path() -> &'static Regex {
    static R: OnceLock<Regex> = OnceLock::new();
    R.get_or_init(|| {
        Regex::new(r"\A/(poster|background|logo)/(small|medium|large)/tt[0-9]+/img\z")
            .expect("metahub_path")
    })
}

fn tag_re() -> &'static Regex {
    static R: OnceLock<Regex> = OnceLock::new();
    R.get_or_init(|| Regex::new(r"tag=[^&]*&?").expect("tag_re"))
}

fn ends_amp() -> &'static Regex {
    static R: OnceLock<Regex> = OnceLock::new();
    R.get_or_init(|| Regex::new(r"^&|&$").expect("ends_amp"))
}

/// Minimal Java `URI.create` fields we need.
struct JavaUri {
    scheme: Option<String>,
    host: Option<String>,
    port: i32,
    raw_path: Option<String>,
    raw_query: Option<String>,
    raw_user_info: Option<String>,
}

fn parse_java_uri(s: &str) -> Result<JavaUri, ()> {
    // Match java.net.URI.create for the URLs in our cases: scheme://[userinfo@]host[:port][/path][?query]
    // Reject if scheme is missing for absolute HTTP(S)-style inputs that URI.create would accept,
    // and propagate Err for illegal URIs the same way Java throws (caught by callers).
    let bytes = s.as_bytes();
    if bytes.is_empty() {
        return Err(());
    }
    // Opaque / relative: still parse what we can. URI.create throws on illegal chars like space.
    if s.chars().any(|c| c.is_control() || c == ' ') {
        return Err(());
    }

    let (scheme, rest) = if let Some(i) = s.find("://") {
        let scheme = &s[..i];
        if scheme.is_empty()
            || !scheme
                .chars()
                .all(|c| c.is_ascii_alphanumeric() || c == '+' || c == '-' || c == '.')
        {
            return Err(());
        }
        (Some(scheme.to_string()), &s[i + 3..])
    } else if let Some(i) = s.find(':') {
        // opaque or scheme-only — enough for our cases to fail host checks
        let scheme = &s[..i];
        if scheme.chars().all(|c| c.is_ascii_alphabetic()) {
            return Ok(JavaUri {
                scheme: Some(scheme.to_string()),
                host: None,
                port: -1,
                raw_path: None,
                raw_query: None,
                raw_user_info: None,
            });
        }
        (None, s)
    } else {
        (None, s)
    };

    let (auth_and_path, raw_query) = match rest.find('?') {
        Some(i) => (&rest[..i], Some(rest[i + 1..].to_string())),
        None => (rest, None),
    };

    let (authority, raw_path) = if let Some(i) = auth_and_path.find('/') {
        (&auth_and_path[..i], Some(auth_and_path[i..].to_string()))
    } else if auth_and_path.is_empty() {
        ("", None)
    } else {
        (auth_and_path, None)
    };

    let (raw_user_info, hostport) = if let Some(i) = authority.rfind('@') {
        (Some(authority[..i].to_string()), &authority[i + 1..])
    } else {
        (None, authority)
    };

    let (host, port) = if hostport.starts_with('[') {
        // IPv6 — unused in cases; treat whole as host without port split if no ]
        if let Some(end) = hostport.find(']') {
            let host = hostport[..=end].to_string();
            let port = if hostport[end + 1..].starts_with(':') {
                hostport[end + 2..].parse().unwrap_or(-1)
            } else {
                -1
            };
            (Some(host), port)
        } else {
            return Err(());
        }
    } else if let Some(i) = hostport.rfind(':') {
        // only split port if after last colon looks numeric and no other colon (IPv4/host)
        let maybe_port = &hostport[i + 1..];
        if !maybe_port.is_empty() && maybe_port.chars().all(|c| c.is_ascii_digit()) {
            (
                if i == 0 {
                    None
                } else {
                    Some(hostport[..i].to_string())
                },
                maybe_port.parse().unwrap_or(-1),
            )
        } else {
            (Some(hostport.to_string()), -1)
        }
    } else if hostport.is_empty() {
        (None, -1)
    } else {
        (Some(hostport.to_string()), -1)
    };

    Ok(JavaUri {
        scheme,
        host,
        port,
        raw_path,
        raw_query,
        raw_user_info,
    })
}

fn url_decode_utf8(s: &str) -> String {
    // Java URLDecoder.decode: '+' -> space; %xx hex; illegal hex left mostly as-is via catch.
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
                let h = hex(bytes[i + 1]);
                let l = hex(bytes[i + 2]);
                if let (Some(h), Some(l)) = (h, l) {
                    out.push((h << 4) | l);
                    i += 3;
                } else {
                    // Java throws IllegalArgumentException; portable catches and keeps original `h`.
                    // We return original string on any decode failure for the whole value.
                    return s.to_string();
                }
            }
            b'%' => return s.to_string(),
            c => {
                out.push(c);
                i += 1;
            }
        }
    }
    String::from_utf8(out).unwrap_or_else(|_| s.to_string())
}

fn hex(b: u8) -> Option<u8> {
    match b {
        b'0'..=b'9' => Some(b - b'0'),
        b'a'..=b'f' => Some(b - b'a' + 10),
        b'A'..=b'F' => Some(b - b'A' + 10),
        _ => None,
    }
}

/// Port of `highResolution`.
pub fn high_resolution(url: String) -> Result<String, String> {
    // Java: null -> ""; recorded bridge may pass "" for null.
    if url.is_empty() {
        // Distinguish: portable null becomes empty via bridge often; Java null returns "".
        // Non-null empty string also returns "" after failed URI path — actually Java returns url as-is
        // when not matching; empty string: URI.create("") does not throw, host null -> return url ("").
        return Ok(String::new());
    }
    if let Ok(u) = parse_java_uri(&url) {
        let host_ok = u
            .host
            .as_ref()
            .map(|h| h.to_ascii_lowercase().ends_with(".doubanio.com"))
            .unwrap_or(false);
        let path = u.raw_path.as_deref();
        if host_ok
            && u.raw_query.is_none()
            && path
                .map(|p| p.starts_with("/view/photo/s_ratio_poster/public/"))
                .unwrap_or(false)
        {
            return Ok(url.replace(
                "/view/photo/s_ratio_poster/public/",
                "/view/photo/l/public/",
            ));
        }
    }
    Ok(url)
}

/// Port of `candidateUrls`.
pub fn candidate_urls(url: String) -> Result<Vec<String>, String> {
    let url = url; // null -> "" at bridge
    let mut out: Vec<String> = Vec::new();
    let mut seen: HashMap<String, ()> = HashMap::new();
    let put = |key: String, out: &mut Vec<String>, seen: &mut HashMap<String, ()>| {
        if seen.insert(key.clone(), ()).is_none() {
            out.push(key);
        }
    };

    let high = high_resolution(url.clone())?;

    if let Ok(u) = parse_java_uri(&url) {
        let host = u.host.as_deref();
        let path = u.raw_path.as_deref();
        if u.raw_query.is_none()
            && u.raw_user_info.is_none()
            && u.port == -1
            && (host == Some("images.metahub.space") || host == Some("live.metahub.space"))
            && path.map(|p| metahub_path().is_match(p)).unwrap_or(false)
        {
            let path = path.unwrap();
            let host = host.unwrap();
            let medium = path.replace("/small/", "/medium/");
            let current = format!("https://{host}{medium}");
            put(current, &mut out, &mut seen);
            let alt_host = if host == "images.metahub.space" {
                "live.metahub.space"
            } else {
                "images.metahub.space"
            };
            put(format!("https://{alt_host}{medium}"), &mut out, &mut seen);
        }
    }

    if let Ok(u) = parse_java_uri(&url) {
        if let Some(query) = u.raw_query.as_ref() {
            if query.contains("tag=")
                && u.raw_path
                    .as_ref()
                    .map(|p| p.contains("/Images/"))
                    .unwrap_or(false)
            {
                let no_tag = ends_amp()
                    .replace_all(&tag_re().replace_all(query, ""), "")
                    .into_owned();
                let scheme = u.scheme.as_deref().unwrap_or("https");
                let host = u.host.as_deref().unwrap_or("");
                let port = if u.port == -1 {
                    String::new()
                } else {
                    format!(":{}", u.port)
                };
                let path = u.raw_path.as_deref().unwrap_or("");
                let stripped = if no_tag.is_empty() {
                    format!("{scheme}://{host}{port}{path}")
                } else {
                    format!("{scheme}://{host}{port}{path}?{no_tag}")
                };
                if stripped != url {
                    put(stripped, &mut out, &mut seen);
                }
            }
        }
    }

    if out.is_empty() {
        put(high, &mut out, &mut seen);
    }
    put(url, &mut out, &mut seen);
    Ok(out)
}

/// Port of `parseUrl`.
pub fn parse_url(raw: String) -> Result<String, String> {
    let value = raw.trim().to_string();
    if value.starts_with("data:image/") {
        return Ok(value);
    }
    let mut starts = Vec::new();
    for m in marker().find_iter(&value) {
        starts.push(m.start());
    }
    if starts.is_empty() {
        Ok(value)
    } else {
        Ok(value[..starts[0]].to_string())
    }
}

/// Port of `parseHeaders`.
pub fn parse_headers(raw: String) -> Result<Vec<String>, String> {
    let value = raw.trim().to_string();
    // LinkedHashMap order: User-Agent first, then inserts overwrite / add in encounter order.
    let mut keys: Vec<String> = Vec::new();
    let mut map: HashMap<String, String> = HashMap::new();
    let put = |k: &str, v: String, keys: &mut Vec<String>, map: &mut HashMap<String, String>| {
        if map.insert(k.to_string(), v).is_none() {
            keys.push(k.to_string());
        }
    };
    put("User-Agent", "Mozilla/5.0".into(), &mut keys, &mut map);

    if value.starts_with("data:image/") {
        return Ok(flat(&keys, &map));
    }

    let mut names: Vec<String> = Vec::new();
    let mut starts: Vec<usize> = Vec::new();
    let mut ends: Vec<usize> = Vec::new();
    for caps in marker().captures_iter(&value) {
        let m = caps.get(0).unwrap();
        names.push(caps.get(1).unwrap().as_str().to_string());
        starts.push(m.start());
        ends.push(m.end());
    }

    for i in 0..names.len() {
        let name = &names[i];
        let lower_ok = name.eq_ignore_ascii_case("Referer")
            || name.eq_ignore_ascii_case("User-Agent")
            || name.eq_ignore_ascii_case("Accept")
            || name.eq_ignore_ascii_case("Origin");
        if !lower_ok {
            continue;
        }
        let end = if i + 1 < names.len() {
            starts[i + 1]
        } else {
            value.len()
        };
        let mut h = value[ends[i]..end].to_string();
        h = url_decode_utf8(&h);
        if h.contains('\r') || h.contains('\n') || h.contains('\0') {
            return Err("IllegalArgumentException: 非法图片请求头".into());
        }
        // Java headers.put(name, h) — key is original casing from marker
        if map.contains_key(name) {
            map.insert(name.clone(), h);
        } else {
            // May replace User-Agent with different casing key? Java LinkedHashMap uses exact key.
            // First put was "User-Agent"; if name is "user-agent" it's a new key in Java!
            put(name, h, &mut keys, &mut map);
        }
    }
    Ok(flat(&keys, &map))
}

fn flat(keys: &[String], map: &HashMap<String, String>) -> Vec<String> {
    let mut out = Vec::with_capacity(keys.len() * 2);
    for k in keys {
        out.push(k.clone());
        out.push(map.get(k).cloned().unwrap_or_default());
    }
    out
}

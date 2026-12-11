//! The Rust port of `portables/header-route/com/guocheng/mediapocket/headerroute/`.

#![forbid(unsafe_code)]

use std::collections::HashMap;

const HOP_DROP: &[&str] = &[
    "host",
    "content-length",
    "connection",
    "range",
    "transfer-encoding",
    "accept-encoding",
    "keep-alive",
    "upgrade",
    "te",
];

fn bad_key(k: &str) -> bool {
    k.chars().any(|c| c == '\r' || c == '\n' || c == ':')
}

fn bad_val(v: &str) -> bool {
    // Java (?s).*[\r\n].*
    v.chars().any(|c| c == '\r' || c == '\n')
}

fn clean_tail_name(name: &str) -> String {
    name.chars()
        .filter(|c| {
            matches!(
                c,
                'A'..='Z' | 'a'..='z' | '0'..='9' | '.' | '_' | '-'
            )
        })
        .collect()
}

/// Port of `isLoopback`.
pub fn is_loopback(host: String) -> Result<bool, String> {
    // Java null → true; recorded cases never pass null (bridge uses String).
    let h = host.to_lowercase();
    Ok(h == "localhost" || h.starts_with("127.") || h == "[::1]" || h == "::1" || h == "0.0.0.0")
}

/// Port of `needsProxy`.
pub fn needs_proxy(keys: Vec<String>) -> Result<bool, String> {
    for k in keys {
        if k != "User-Agent" && k != "Referer" {
            return Ok(true);
        }
    }
    Ok(false)
}

/// Port of `canonical`.
pub fn canonical(keys: Vec<String>, values: Vec<String>) -> Result<Vec<String>, String> {
    let n = keys.len().min(values.len());
    let mut order: Vec<String> = Vec::new();
    let mut map: HashMap<String, String> = HashMap::new();
    for i in 0..n {
        let mut k = keys[i].trim().to_string();
        let v = values[i].trim().to_string();
        if k.is_empty() || v.is_empty() || bad_key(&k) || bad_val(&v) {
            continue;
        }
        let lower = k.to_lowercase();
        if lower == "user-agent" {
            k = "User-Agent".into();
        } else if lower == "referer" || lower == "referrer" {
            k = "Referer".into();
        } else if lower == "cookie" {
            k = "Cookie".into();
        } else if lower == "origin" {
            k = "Origin".into();
        }
        if HOP_DROP.contains(&lower.as_str()) {
            continue;
        }
        if !map.contains_key(&k) {
            order.push(k.clone());
        }
        map.insert(k, v);
    }
    let mut flat = Vec::with_capacity(order.len() * 2);
    for k in order {
        let v = map.remove(&k).unwrap_or_default();
        flat.push(k);
        flat.push(v);
    }
    Ok(flat)
}

/// Port of `vlcHeaders`.
pub fn vlc_headers(canonical_flat: Vec<String>) -> Result<Vec<String>, String> {
    let mut out = Vec::new();
    let mut i = 0;
    while i + 1 < canonical_flat.len() {
        let k = &canonical_flat[i];
        if k == "User-Agent" || k == "Referer" {
            out.push(k.clone());
            out.push(canonical_flat[i + 1].clone());
        }
        i += 2;
    }
    Ok(out)
}

fn byte_get(b: &[i64], i: usize) -> Result<u8, String> {
    if i < b.len() {
        Ok(b[i] as i32 as u8)
    } else {
        Err(format!(
            "ArrayIndexOutOfBoundsException: Index {i} out of bounds for length {}",
            b.len()
        ))
    }
}

/// Port of `isPlaylist`.
pub fn is_playlist(b: Vec<i64>, n: i64) -> Result<bool, String> {
    if n <= 0 {
        return Ok(false);
    }
    // Java uses `n` as an upper bound without clamping to b.length — OOB throws.
    let n = n as usize; // Java int; recorded cases are non-negative here
    let mut i = 0usize;
    // Java `&&` short-circuits — only touch b[1]/b[2] when prior bytes match BOM.
    if n >= 3 && byte_get(&b, 0)? == 0xEF {
        if byte_get(&b, 1)? == 0xBB && byte_get(&b, 2)? == 0xBF {
            i = 3;
        }
    }
    while i < n {
        let c = byte_get(&b, i)?;
        if c == b' ' || c == b'\r' || c == b'\n' || c == b'\t' {
            i += 1;
        } else {
            break;
        }
    }
    if n.saturating_sub(i) < 7 {
        return Ok(false);
    }
    // new String(b, i, 7, ISO_8859_1) — StringIndexOutOfBoundsException when short
    if i > b.len() || 7 > b.len() - i {
        return Err(format!(
            "StringIndexOutOfBoundsException: offset {i}, count 7, length {}",
            b.len()
        ));
    }
    let mut s = String::with_capacity(7);
    for j in 0..7 {
        s.push(char::from(b[i + j] as i32 as u8));
    }
    Ok(s == "#EXTM3U")
}

/// Port of `tail`.
pub fn tail(target: String) -> Result<String, String> {
    if let Some(p) = java_uri_path(&target) {
        let name = match p.rfind('/') {
            Some(i) => &p[i + 1..],
            None => p.as_str(),
        };
        let cleaned = clean_tail_name(name);
        if !cleaned.is_empty() {
            return Ok(if cleaned.len() > 60 {
                cleaned[cleaned.len() - 60..].to_string()
            } else {
                cleaned
            });
        }
    }
    Ok("media".into())
}

/// Approximate `new URI(s).getPath()` for the cases we record: returns None when the URI
/// constructor throws or the URI is opaque (path null).
fn java_uri_path(target: &str) -> Option<String> {
    // java.net.URI rejects many illegal characters; match the common failures → None.
    if target.is_empty() {
        // URI("") works? Actually new URI("") succeeds with path "".
        return Some(String::new());
    }
    // Spaces / controls / brackets etc. → URISyntaxException
    if target.chars().any(|c| {
        c.is_whitespace()
            || c == '<'
            || c == '>'
            || c == '"'
            || c == '{'
            || c == '}'
            || c == '|'
            || c == '\\'
            || c == '^'
            || c == '`'
            || (c as u32) < 0x20
    }) {
        return None;
    }
    // Scheme-like opaque: "ns:key.path", "a:b:c", ":" — getPath() is null.
    if let Some(scheme_end) = target.find(':') {
        let scheme = &target[..scheme_end];
        let rest = &target[scheme_end + 1..];
        let scheme_ok = !scheme.is_empty()
            && scheme.chars().enumerate().all(|(i, c)| {
                if i == 0 {
                    c.is_ascii_alphabetic()
                } else {
                    c.is_ascii_alphanumeric() || matches!(c, '+' | '-' | '.')
                }
            });
        if !scheme_ok {
            // ":hello", "日本語a:b:c", "é:" — Java throws URISyntaxException.
            return None;
        }
        // hierarchical if rest starts with //
        if rest.starts_with("//") {
            let after_auth = &rest[2..];
            let path_start = after_auth.find('/')?;
            let path_and = &after_auth[path_start..];
            let end = path_and.find(['?', '#']).unwrap_or(path_and.len());
            return Some(path_and[..end].to_string());
        }
        // Opaque scheme-specific part (no leading /) → getPath() null
        if !rest.starts_with('/') {
            return None;
        }
        let end = rest.find(['?', '#']).unwrap_or(rest.len());
        return Some(rest[..end].to_string());
    }
    // No scheme: path is the whole string up to ?/#
    let end = target.find(['?', '#']).unwrap_or(target.len());
    Some(target[..end].to_string())
}

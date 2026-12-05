//! The Rust port of `portables/external-player/com/guocheng/mediapocket/externalplayer/`.

#![forbid(unsafe_code)]

/// Port of `sensitive`.
pub fn sensitive(name: String) -> Result<bool, String> {
    if name.is_empty() {
        return Ok(true);
    }
    let l = name.trim().to_lowercase();
    Ok(matches!(
        l.as_str(),
        "cookie"
            | "authorization"
            | "proxy-authorization"
            | "set-cookie"
            | "cookie2"
            | "x-api-key"
            | "api-key"
            | "x-auth-token"
            | "authentication"
            | "access-token"
            | "x-access-token"
    ) || l.contains("authorization")
        || l.contains("cookie"))
}

/// Port of `sanitize`.
pub fn sanitize(keys: Vec<String>, values: Vec<String>) -> Result<Vec<String>, String> {
    let mut out = Vec::new();
    let n = keys.len().min(values.len());
    for i in 0..n {
        if sensitive(keys[i].clone())? {
            continue;
        }
        let v = &values[i];
        if v.is_empty() {
            continue;
        }
        out.push(keys[i].clone());
        out.push(v.clone());
    }
    Ok(out)
}

/// Port of `pairs`.
pub fn pairs(keys: Vec<String>, values: Vec<String>) -> Result<Vec<String>, String> {
    if keys.is_empty() {
        return Ok(Vec::new());
    }
    let n = keys.len().min(values.len());
    let mut pairs = Vec::with_capacity(n * 2);
    for i in 0..n {
        pairs.push(keys[i].clone());
        pairs.push(values[i].clone());
    }
    Ok(pairs)
}

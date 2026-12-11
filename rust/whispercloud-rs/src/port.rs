//! The Rust port of `portables/whisper-cloud/com/guocheng/mediapocket/whispercloud/`.

#![forbid(unsafe_code)]

/// Port of `unreachableHost`.
pub fn unreachable_host(host: String) -> Result<bool, String> {
    if host.is_empty() {
        // The JNI bridge turns a Java null into an empty string. The portable
        // returns true for null; an empty host is not a dotted IPv4 address and
        // is not a reserved name, so both answers are true only for null.
        // Generated cases pass real strings. An empty host is reachable (false).
        return Ok(false);
    }
    let h: String = host.chars().flat_map(|c| c.to_lowercase()).collect();
    let h = if h.starts_with('[') && h.ends_with(']') && h.len() >= 2 {
        h[1..h.len() - 1].to_string()
    } else {
        h
    };
    if h == "localhost"
        || h.ends_with(".local")
        || h == "::1"
        || h.starts_with("fe80:")
        || h.starts_with("fc")
        || h.starts_with("fd")
    {
        return Ok(true);
    }
    let parts = java_split_dot(&h);
    if parts.len() != 4 {
        return Ok(false);
    }
    let mut n = [0i32; 4];
    for (i, part) in parts.iter().enumerate() {
        if part.is_empty() || part.len() > 3 || !part.bytes().all(|b| b.is_ascii_digit()) {
            return Ok(false);
        }
        n[i] = part.parse().unwrap_or(0);
    }
    Ok(n[0] == 127
        || n[0] == 10
        || n[0] == 0
        || (n[0] == 192 && n[1] == 168)
        || (n[0] == 172 && n[1] >= 16 && n[1] <= 31)
        || (n[0] == 169 && n[1] == 254)
        || (n[0] == 100 && n[1] >= 64 && n[1] <= 127))
}

/// Java {@code String.split("\\.")} drops trailing empty pieces.
fn java_split_dot(s: &str) -> Vec<&str> {
    let mut parts: Vec<&str> = s.split('.').collect();
    while parts.last().is_some_and(|p| p.is_empty()) {
        parts.pop();
    }
    parts
}

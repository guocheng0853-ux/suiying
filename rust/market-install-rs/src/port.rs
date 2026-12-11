//! The Rust port of `portables/market-install/com/guocheng/mediapocket/marketinstall/`.

#![forbid(unsafe_code)]

use url::Url;

/// Port of `manifest`.
/// Java returns `null` when the URL is not a safe install handoff.
pub fn manifest(value: Option<String>) -> Result<Option<String>, String> {
    let Some(value) = value else {
        return Ok(None);
    };
    // Java: value.replaceFirst("(?i)^stremio://", "https://")
    let url = replace_stremio_scheme(&value);
    let Ok(u) = Url::parse(&url) else {
        return Ok(None);
    };
    let scheme = u.scheme();
    if !scheme.eq_ignore_ascii_case("https") && !scheme.eq_ignore_ascii_case("http") {
        return Ok(None);
    }
    if u.host_str().is_none() {
        return Ok(None);
    }
    // Java: getRawUserInfo() == null
    if !u.username().is_empty() || u.password().is_some() {
        return Ok(None);
    }
    // Java: getRawQuery() == null
    if u.query().is_some() {
        return Ok(None);
    }
    let path = u.path();
    if !path.ends_with("/manifest.json") {
        return Ok(None);
    }
    Ok(Some(url))
}

fn replace_stremio_scheme(value: &str) -> String {
    // Java: replaceFirst("(?i)^stremio://", "https://") — ASCII-only prefix, compare bytes.
    const PREFIX: &[u8] = b"stremio://";
    let bytes = value.as_bytes();
    if bytes.len() >= PREFIX.len()
        && bytes[..PREFIX.len()]
            .iter()
            .zip(PREFIX.iter())
            .all(|(a, b)| a.to_ascii_lowercase() == *b)
    {
        // PREFIX is ASCII, so PREFIX.len() is a char boundary when the match succeeds.
        return format!("https://{}", &value[PREFIX.len()..]);
    }
    value.to_string()
}

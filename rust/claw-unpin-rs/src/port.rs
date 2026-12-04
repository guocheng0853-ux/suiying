//! The Rust port of `portables/claw-unpin/com/guocheng/mediapocket/clawunpin/`.

#![forbid(unsafe_code)]

use url::Url;

/// Port of `isBundled`.
pub fn is_bundled(base: Option<String>, id: Option<String>) -> Result<bool, String> {
    if id.as_deref() != Some("com.torrentclaw.addon") {
        return Ok(false);
    }
    let Some(base) = base else {
        return Ok(false);
    };
    let Ok(u) = Url::parse(&base) else {
        return Ok(false);
    };
    // Java: u.getRawQuery() == null
    if u.query().is_some() {
        return Ok(false);
    }
    let Some(host) = u.host_str() else {
        return Ok(false);
    };
    if !host.eq_ignore_ascii_case("torrentclaw.com") {
        return Ok(false);
    }
    // Java: u.getPath().replaceAll("/+$", "")
    let path = strip_trailing_slashes(u.path());
    Ok(path == "/api/stremio" || path == "/api/stremio/manifest.json")
}

fn strip_trailing_slashes(path: &str) -> String {
    let bytes = path.as_bytes();
    let mut end = bytes.len();
    while end > 0 && bytes[end - 1] == b'/' {
        end -= 1;
    }
    path[..end].to_string()
}

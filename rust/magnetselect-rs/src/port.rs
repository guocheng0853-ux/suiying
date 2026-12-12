//! The Rust port of `portables/magnet-select/com/guocheng/mediapocket/magnetselect/`.

#![forbid(unsafe_code)]

/// Port of `magnetUri`.
pub fn magnet_uri(info_hash: String, encoded_trackers: Vec<String>) -> Result<String, String> {
    let mut uri = format!("magnet:?xt=urn:btih:{info_hash}");
    for t in encoded_trackers {
        if t.is_empty() {
            continue;
        }
        uri.push_str("&tr=");
        uri.push_str(&t);
    }
    Ok(uri)
}

/// Port of `encodeTracker`: `tracker:` prefix → URLEncoder UTF-8; else `""`.
pub fn encode_tracker(source: String) -> Result<String, String> {
    if !source.starts_with("tracker:") {
        return Ok(String::new());
    }
    Ok(java_url_encode(&source[8..]))
}

/// Port of `metaMiss`.
pub fn meta_miss() -> Result<String, String> {
    Ok("合集元数据未取到，按最大文件播放".into())
}

/// Port of `noMatch`.
pub fn no_match() -> Result<String, String> {
    Ok("合集里没找到对应集数的文件，按最大文件播放".into())
}

/// Port of `selected`.
pub fn selected(path: String) -> Result<String, String> {
    let name = match path.rfind('/') {
        Some(slash) => path[slash + 1..].to_string(),
        None => path,
    };
    Ok(format!("合集已选中：{name}"))
}

/// `URLEncoder.encode(s, "UTF-8")` form encoding.
fn java_url_encode(s: &str) -> String {
    let mut out = String::new();
    for b in s.as_bytes() {
        let c = *b;
        if c.is_ascii_alphanumeric() || matches!(c, b'-' | b'_' | b'.' | b'*') {
            out.push(c as char);
        } else if c == b' ' {
            out.push('+');
        } else {
            out.push('%');
            out.push(hex(c >> 4));
            out.push(hex(c & 0xf));
        }
    }
    out
}

fn hex(n: u8) -> char {
    b"0123456789ABCDEF"[n as usize] as char
}

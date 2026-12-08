//! The Rust port of `portables/secondary-headers/com/guocheng/mediapocket/secondaryheaders/`.

#![forbid(unsafe_code)]

/// Port of `canonical`.
pub fn canonical(key: String) -> Result<String, String> {
    let k = key.to_lowercase();
    Ok(match k.as_str() {
        "referer" => "Referer".into(),
        "user-agent" => "User-Agent".into(),
        _ => String::new(),
    })
}

/// Port of `keep`.
pub fn keep(key: String, value: String) -> Result<bool, String> {
    if value.is_empty() {
        return Ok(false);
    }
    Ok(!canonical(key)?.is_empty())
}

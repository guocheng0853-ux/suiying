//! The Rust port of `portables/sidecar-headers/com/guocheng/mediapocket/sidecarheaders/`.

#![forbid(unsafe_code)]

/// Port of `pairs`.
pub fn pairs(keys: Vec<String>, values: Vec<String>) -> Result<Vec<String>, String> {
    let mut out = Vec::new();
    for (i, key) in keys.iter().enumerate() {
        let value = values.get(i).map(String::as_str).unwrap_or("");
        if value.is_empty() {
            continue;
        }
        out.push(key.clone());
        out.push(value.to_string());
    }
    Ok(out)
}

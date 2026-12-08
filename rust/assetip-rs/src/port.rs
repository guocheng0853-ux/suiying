//! The Rust port of `portables/asset-ip/com/guocheng/mediapocket/assetip/`.

#![forbid(unsafe_code)]

/// Port of `stripAssets`.
pub fn strip_assets(file_name: String) -> Result<String, String> {
    Ok(file_name.replace("assets://", ""))
}

/// Port of `formatIpv4` (Java `int` → little-endian dotted quad; 0 → "").
pub fn format_ipv4(ip: i64) -> Result<String, String> {
    let ip = ip as i32; // Java int
    if ip == 0 {
        return Ok(String::new());
    }
    let u = ip as u32;
    Ok(format!(
        "{}.{}.{}.{}",
        u & 0xff,
        (u >> 8) & 0xff,
        (u >> 16) & 0xff,
        (u >> 24) & 0xff
    ))
}

/// Port of `ifaceMatch`.
pub fn iface_match(nif_name: String, keyword: String) -> Result<bool, String> {
    Ok(keyword.is_empty() || nif_name.starts_with(&keyword))
}

//! The Rust port of `portables/crypto/com/guocheng/mediapocket/crypto/`.

#![forbid(unsafe_code)]

/// Port of `md5`.
pub fn md5(value: String) -> Result<String, String> {
    if value.is_empty() {
        return Ok(String::new());
    }
    let digest = md5::compute(value.as_bytes());
    Ok(to_hex(&digest.0))
}

fn to_hex(bytes: &[u8]) -> String {
    const HEX: &[u8; 16] = b"0123456789abcdef";
    let mut out = String::with_capacity(bytes.len() * 2);
    for &b in bytes {
        out.push(HEX[(b >> 4) as usize] as char);
        out.push(HEX[(b & 0x0f) as usize] as char);
    }
    out
}

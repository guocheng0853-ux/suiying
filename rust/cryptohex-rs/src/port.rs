//! The Rust port of `portables/crypto-hex/com/guocheng/mediapocket/cryptohex/`.

#![forbid(unsafe_code)]

const HEX: &[u8; 16] = b"0123456789abcdef";

/// Port of `toHex` (`portables/crypto-hex/com/guocheng/mediapocket/cryptohex/CryptoHexRules.java:12`).
pub fn to_hex(bytes: Vec<i64>) -> Result<String, String> {
    let mut out = String::with_capacity(bytes.len() * 2);
    for b in bytes {
        let value = (b & 0xff) as usize;
        out.push(HEX[value >> 4] as char);
        out.push(HEX[value & 0x0f] as char);
    }
    Ok(out)
}

/// Port of `normalizeUrlSafeBase64` (`portables/crypto-hex/com/guocheng/mediapocket/cryptohex/CryptoHexRules.java:27`).
pub fn normalize_url_safe_base64(input: String) -> Result<String, String> {
    Ok(input.replace('_', "/").replace('-', "+"))
}

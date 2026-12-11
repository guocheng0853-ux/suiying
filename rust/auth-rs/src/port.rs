//! The Rust port of `portables/auth/com/guocheng/mediapocket/auth/`.

#![forbid(unsafe_code)]

use base64::Engine;

/// Port of `basic`.
pub fn basic(mut user_info: String) -> Result<String, String> {
    if !user_info.contains(':') {
        user_info.push(':');
    }
    let encoded = base64::engine::general_purpose::STANDARD.encode(user_info.as_bytes());
    Ok(format!("Basic {encoded}"))
}

/// Port of `selectQop`.
pub fn select_qop(qop: String) -> Result<String, String> {
    if qop.is_empty() {
        return Ok(String::new());
    }
    for option in qop.split(',') {
        if option.trim().eq_ignore_ascii_case("auth") {
            return Ok("auth".to_string());
        }
    }
    Ok(String::new())
}

/// Port of `digestResponse`.
pub fn digest_response(
    ha1: String,
    ha2: String,
    nonce: String,
    nc: String,
    cnonce: String,
    qop: String,
) -> Result<String, String> {
    if qop.is_empty() {
        Ok(md5_hex(&format!("{ha1}:{nonce}:{ha2}")))
    } else {
        Ok(md5_hex(&format!("{ha1}:{nonce}:{nc}:{cnonce}:{qop}:{ha2}")))
    }
}

/// Port of `buildHeader`.
///
/// `opaque` empty string still emits `opaque=""` (bridge maps Java null→empty; Java null would
/// omit the field — callers that need omit should pass a sentinel later if recorded).
pub fn build_header(
    username: String,
    realm: String,
    nonce: String,
    uri: String,
    nc: String,
    cnonce: String,
    qop: String,
    response: String,
    opaque: String,
) -> Result<String, String> {
    let mut fields: Vec<String> = Vec::new();
    fields.push(format!("username=\"{username}\""));
    fields.push(format!("realm=\"{realm}\""));
    fields.push(format!("nonce=\"{nonce}\""));
    fields.push(format!("uri=\"{uri}\""));
    let has_qop = !qop.is_empty();
    if has_qop {
        fields.push(format!("cnonce=\"{cnonce}\""));
        fields.push(format!("nc={nc}"));
        fields.push(format!("qop={qop}"));
    }
    fields.push(format!("response=\"{response}\""));
    // Java: if (opaque != null) — empty string is non-null and is emitted.
    fields.push(format!("opaque=\"{opaque}\""));
    Ok(format!("Digest {}", fields.join(", ")))
}

fn md5_hex(value: &str) -> String {
    let digest = md5::compute(value.as_bytes());
    const HEX: &[u8; 16] = b"0123456789abcdef";
    let mut out = String::with_capacity(32);
    for &b in digest.0.iter() {
        out.push(HEX[(b >> 4) as usize] as char);
        out.push(HEX[(b & 0x0f) as usize] as char);
    }
    out
}

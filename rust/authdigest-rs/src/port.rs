//! The Rust port of `portables/auth-digest/com/guocheng/mediapocket/authdigest/`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

use md5::{Digest, Md5};

/// Port of `digest` (`portables/auth-digest/com/guocheng/mediapocket/authdigest/AuthDigestRules.java:11`).
pub fn digest(
    username: String,
    password: String,
    method: String,
    uri: String,
    nonce: String,
    nc: String,
    cnonce: String,
    qop: String,
    realm: String,
    opaque: String,
    algorithm: String,
) -> Result<String, String> {
    let ha1 = md5_hex(&format!("{}:{}:{}", username, realm, password));
    let ha2 = md5_hex(&format!("{}:{}", method, uri));
    let response = md5_hex(&format!(
        "{}:{}:{}:{}:{}:{}",
        ha1, nonce, nc, cnonce, qop, ha2
    ));
    Ok(response)
}

fn md5_hex(s: &str) -> String {
    let mut hasher = Md5::new();
    hasher.update(s.as_bytes());
    let result = hasher.finalize();
    format!("{:x}", result)
}

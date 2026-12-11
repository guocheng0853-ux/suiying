//! The Rust port of `portables/sha256-hex/com/guocheng/mediapocket/sha256hex/`.

#![forbid(unsafe_code)]

use std::fmt::Write as _;

use sha2::{Digest, Sha256};

/// Port of `hex`: the SHA-256 of the UTF-8 text as 64 lowercase hex characters.
///
/// SHA-256 is always present on the JVM, so the Java `catch` branch
/// (`Integer.toHexString(s.hashCode())`) is unreachable for a non-null argument and has no port.
pub fn hex(s: String) -> Result<String, String> {
    let d = Sha256::digest(s.as_bytes());
    let mut out = String::with_capacity(64);
    for byte in d.iter() {
        let _ = write!(out, "{byte:02x}");
    }
    Ok(out)
}

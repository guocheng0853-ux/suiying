//! The Rust port of `portables/header-route-digest/com/guocheng/mediapocket/headerroutedigest/`.

#![forbid(unsafe_code)]

use std::fmt::Write as _;

use sha2::{Digest, Sha256};

/// Port of `digest`: the first 10 SHA-256 bytes of the UTF-8 text, lowercase hex (20 characters).
///
/// SHA-256 is always present on the JVM, so the Java `catch` branch
/// (`Integer.toHexString(s.hashCode())`) is unreachable for a non-null argument and has no port.
pub fn digest(s: String) -> Result<String, String> {
    let d = Sha256::digest(s.as_bytes());
    let mut b = String::with_capacity(20);
    for byte in &d[..10] {
        let _ = write!(b, "{byte:02x}");
    }
    Ok(b)
}

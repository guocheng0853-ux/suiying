//! The Rust port of `portables/dlna-xml-escape/com/guocheng/mediapocket/dlnaxmlescape/`.

#![forbid(unsafe_code)]

/// Port of `escape`.
pub fn escape(s: String) -> Result<String, String> {
    Ok(s.replace('&', "&amp;")
        .replace('<', "&lt;")
        .replace('>', "&gt;")
        .replace('"', "&quot;")
        .replace('\'', "&apos;"))
}

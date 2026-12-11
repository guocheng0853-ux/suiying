//! The Rust port of `portables/preview-fetch-key/com/guocheng/mediapocket/previewfetchkey/`.

#![forbid(unsafe_code)]

/// Port of `key` (`portables/preview-fetch-key/com/guocheng/mediapocket/previewfetchkey/PreviewFetchKeyRules.java:7`).
/// The Java caller maps null parts to "" before the call, so the port sees plain text.
pub fn key(sid: String, item: String, media: String) -> Result<String, String> {
    Ok(format!("{sid}|{item}|{media}"))
}

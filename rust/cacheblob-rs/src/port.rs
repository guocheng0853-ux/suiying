//! The Rust port of `portables/cache-blob/com/guocheng/mediapocket/cacheblob/`.

#![forbid(unsafe_code)]

/// Port of `isBlob`.
pub fn is_blob(key: String) -> Result<bool, String> {
    Ok(key.starts_with("cinema.catalog.")
        || key.starts_with("fusion.catalog")
        || key.starts_with("fusion.home:")
        || key.starts_with("cinema.meta.")
        || key.starts_with("cinema.hero"))
}

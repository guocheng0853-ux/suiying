//! The Rust port of `portables/stream-same/com/guocheng/mediapocket/streamsame/`.

#![forbid(unsafe_code)]

/// Port of `sameSource`.
pub fn same_source(
    url_a: String,
    hash_a: String,
    file_idx_a: i64,
    url_b: String,
    hash_b: String,
    file_idx_b: i64,
) -> Result<bool, String> {
    Ok(url_a == url_b && hash_a == hash_b && file_idx_a as i32 == file_idx_b as i32)
}

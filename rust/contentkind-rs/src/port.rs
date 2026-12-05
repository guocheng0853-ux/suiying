//! The Rust port of `portables/content-kind/com/guocheng/mediapocket/contentkind/`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

/// Port of `kind` (`portables/content-kind/com/guocheng/mediapocket/contentkind/ContentKindRules.java:14`).
pub fn kind(bytes: Vec<i64>) -> Result<String, String> {
    for v in bytes {
        let c = v as u8 as i32;
        if c == 32 || c == 9 || c == 10 || c == 13 {
            continue;
        }
        return Ok(if c == b'{' as i32 || c == b'[' as i32 {
            "json_like".to_string()
        } else if c == b'<' as i32 {
            "html_like".to_string()
        } else {
            "other".to_string()
        });
    }
    Ok("empty".to_string())
}

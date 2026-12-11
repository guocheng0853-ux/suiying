//! The Rust port of `portables/emby-safe/com/guocheng/mediapocket/embysafe/`.

#![forbid(unsafe_code)]

/// Port of `safe`: every code point outside `[A-Za-z0-9._-]` becomes one `_`.
///
/// Java's `replaceAll("[^A-Za-z0-9._-]", "_")` matches per code point (a surrogate pair is one
/// match), which is what `chars()` yields. The `null -> "x"` branch stays in the Java shell.
pub fn safe(s: String) -> Result<String, String> {
    Ok(s.chars()
        .map(|c| {
            if c.is_ascii_alphanumeric() || matches!(c, '.' | '_' | '-') {
                c
            } else {
                '_'
            }
        })
        .collect())
}

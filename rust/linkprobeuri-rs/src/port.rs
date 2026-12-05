//! The Rust port of `com/guocheng/mediapocket/linkprobeuri/`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

/// Port of `firstUri` (`com/guocheng/mediapocket/linkprobeuri/LinkProbeUriRules.java:10`).
///
/// `text` is `Option` because the Java method accepts null and returns `""`. Lines come from
/// `String.split("\\r?\\n")` (limit 0: trailing empty strings are discarded). `trim` drops
/// code units `<= ' '` only, then empty lines and lines starting with `#` are skipped.
pub fn first_uri(text: Option<String>) -> Result<String, String> {
    let Some(text) = text else {
        return Ok(String::new());
    };
    for line in java_split_crlf(&text) {
        let trimmed = java_trim(line);
        if !trimmed.is_empty() && !trimmed.starts_with('#') {
            return Ok(trimmed.to_string());
        }
    }
    Ok(String::new())
}

/// Java `String.split("\\r?\\n")`: optional CR, then LF. A lone CR is not a break.
/// When the pattern never matches, the result is the original string (including `""`).
/// Trailing empty strings are discarded, matching `split(regex, 0)`.
fn java_split_crlf(text: &str) -> Vec<&str> {
    let bytes = text.as_bytes();
    let mut parts = Vec::new();
    let mut start = 0;
    let mut index = 0;
    let mut matched = false;
    while index < bytes.len() {
        if bytes[index] == b'\n' {
            matched = true;
            let line_end = if index > start && bytes[index - 1] == b'\r' {
                index - 1
            } else {
                index
            };
            parts.push(&text[start..line_end]);
            index += 1;
            start = index;
        } else {
            index += 1;
        }
    }
    if !matched {
        return vec![text];
    }
    parts.push(&text[start..]);
    while parts.last().is_some_and(|part| part.is_empty()) {
        parts.pop();
    }
    parts
}

/// Java `String.trim`: leading and trailing code units `<= ' '`, not Unicode whitespace.
fn java_trim(text: &str) -> &str {
    let bytes = text.as_bytes();
    let mut start = 0;
    while start < bytes.len() && bytes[start] <= b' ' {
        start += 1;
    }
    let mut end = bytes.len();
    while end > start && bytes[end - 1] <= b' ' {
        end -= 1;
    }
    &text[start..end]
}

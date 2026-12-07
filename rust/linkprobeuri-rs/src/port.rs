//! Port of `LinkProbeUriRules.firstUri`: first non-empty, non-comment m3u line.
//! Null returns "". Split is Java `String.split("\\r?\\n")` (limit 0).
//! `trim` drops code units `<= U+0020`.

#![forbid(unsafe_code)]

/// Port of `firstUri` (`LinkProbeUriRules.java:10`).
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

fn java_trim(s: &str) -> &str {
    let bytes = s.as_bytes();
    let mut start = 0;
    let mut end = bytes.len();
    while start < end && bytes[start] <= b' ' {
        start += 1;
    }
    while end > start && bytes[end - 1] <= b' ' {
        end -= 1;
    }
    &s[start..end]
}

fn java_split_crlf(text: &str) -> Vec<&str> {
    let bytes = text.as_bytes();
    let mut parts = Vec::new();
    let mut start = 0;
    let mut index = 0;
    let mut matched = false;
    while index < bytes.len() {
        if bytes[index] == b'\n' {
            matched = true;
            let mut end = index;
            if end > start && bytes[end - 1] == b'\r' {
                end -= 1;
            }
            parts.push(&text[start..end]);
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

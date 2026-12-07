//! The Rust port of `portables/spider-empty-search/com/guocheng/mediapocket/spideremptysearch/`.

#![forbid(unsafe_code)]

/// Port of `emptySearch` (`portables/spider-empty-search/com/guocheng/mediapocket/spideremptysearch/SpiderEmptySearchRules.java:7`).
///
/// The Java original is `value.trim().isEmpty() || value.replaceAll("\\s+", "").equals("{}")
/// || value.matches("(?s).*\"list\"\\s*:\\s*\\[\\s*\\].*")`. Java's `\s` without
/// UNICODE_CHARACTER_CLASS is `[ \t\n\x0B\f\r]` only, and `trim()` strips every char <= U+0020.
/// The `matches` pattern is a full match of `.*X.*`, which is the same as "X occurs anywhere".
pub fn empty_search(value: String) -> Result<bool, String> {
    if value.trim_matches(|c: char| c <= ' ').is_empty() {
        return Ok(true);
    }
    let squeezed: String = value.chars().filter(|&c| !is_java_space(c)).collect();
    if squeezed == "{}" {
        return Ok(true);
    }
    Ok(has_empty_list(&value))
}

/// Java `\s` without UNICODE_CHARACTER_CLASS.
fn is_java_space(c: char) -> bool {
    matches!(c, ' ' | '\t' | '\n' | '\u{000B}' | '\u{000C}' | '\r')
}

/// Whether `"list"\s*:\s*\[\s*\]` occurs anywhere in `s`. ASCII-only matching on bytes is safe:
/// UTF-8 continuation bytes never equal an ASCII byte.
fn has_empty_list(s: &str) -> bool {
    let b = s.as_bytes();
    for (idx, _) in s.match_indices("\"list\"") {
        let mut j = skip_space(b, idx + "\"list\"".len());
        if b.get(j) != Some(&b':') {
            continue;
        }
        j = skip_space(b, j + 1);
        if b.get(j) != Some(&b'[') {
            continue;
        }
        j = skip_space(b, j + 1);
        if b.get(j) == Some(&b']') {
            return true;
        }
    }
    false
}

fn skip_space(b: &[u8], mut j: usize) -> usize {
    while j < b.len() && matches!(b[j], b' ' | b'\t' | b'\n' | 0x0B | 0x0C | b'\r') {
        j += 1;
    }
    j
}

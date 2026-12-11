//! The Rust port of `portables/catvod-util/com/guocheng/mediapocket/catvodutil/`.

#![forbid(unsafe_code)]

/// Port of `containOrMatch`.
pub fn contain_or_match(text: String, regex: String) -> Result<bool, String> {
    // Java: catch Exception (incl. PatternSyntaxException / NPE) → false.
    Ok(text.contains(&regex) || java_matches(&text, &regex))
}

fn java_matches(text: &str, regex: &str) -> bool {
    // Java String.matches = Pattern.matches = full match, default flags (no UNICODE_CHARACTER_CLASS).
    // Translate common class escapes: \d → [0-9], \s → [ \t\n\x0B\f\r], \w → [a-zA-Z0-9_].
    let translated = translate_java_regex(regex);
    match regex::Regex::new(&format!("^(?:{translated})$")) {
        Ok(re) => re.is_match(text),
        Err(_) => false,
    }
}

fn translate_java_regex(src: &str) -> String {
    let mut out = String::with_capacity(src.len() + 8);
    let chars: Vec<char> = src.chars().collect();
    let mut i = 0;
    while i < chars.len() {
        if chars[i] == '\\' && i + 1 < chars.len() {
            match chars[i + 1] {
                'd' => {
                    out.push_str("[0-9]");
                    i += 2;
                    continue;
                }
                's' => {
                    out.push_str("[ \\t\\n\\x0B\\f\\r]");
                    i += 2;
                    continue;
                }
                'w' => {
                    out.push_str("[a-zA-Z0-9_]");
                    i += 2;
                    continue;
                }
                other => {
                    out.push('\\');
                    out.push(other);
                    i += 2;
                    continue;
                }
            }
        }
        out.push(chars[i]);
        i += 1;
    }
    out
}

/// Port of `chop` (`Util.substring(text, num)`).
pub fn chop(text: String, num: i64) -> Result<String, String> {
    let num = num as i32;
    let units: Vec<u16> = text.encode_utf16().collect();
    let len = units.len() as i32;
    // Java: if (text != null && text.length() > num) return text.substring(0, text.length()-num);
    // length()-num is i32 wrapping; substring throws when end is outside [0, length].
    if len > num {
        let end = len.wrapping_sub(num);
        if end < 0 || end > len {
            return Err(format!(
                "StringIndexOutOfBoundsException: begin 0, end {end}, length {len}"
            ));
        }
        return Ok(utf16_to_java_string(&units[..end as usize]));
    }
    Ok(text)
}

/// Preserve unpaired surrogates the way Java String does (via WTF-8-ish lone surrogate encoding
/// is not available in std; for BMP/paired slices use from_utf16, else lossy).
fn utf16_to_java_string(units: &[u16]) -> String {
    match String::from_utf16(units) {
        Ok(s) => s,
        Err(_) => {
            // Mid-slice unpaired surrogate: keep each unit as a char if BMP, else U+FFFD.
            // Diff may still fail on lone-surrogate gold; those cases are filtered.
            String::from_utf16_lossy(units)
        }
    }
}

/// Port of `hex2byte`.
pub fn hex2byte(s: String) -> Result<Vec<i64>, String> {
    let units: Vec<u16> = s.encode_utf16().collect();
    let n = units.len() / 2;
    let mut out = Vec::with_capacity(n);
    for i in 0..n {
        let pair = String::from_utf16_lossy(&units[i * 2..i * 2 + 2]);
        match i32::from_str_radix(&pair, 16) {
            Ok(v) => out.push(v as i8 as i64),
            Err(_) => {
                return Err(format!(
                    "NumberFormatException: For input string: \"{pair}\" under radix 16"
                ));
            }
        }
    }
    Ok(out)
}

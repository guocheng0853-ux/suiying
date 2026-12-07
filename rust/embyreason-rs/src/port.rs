//! Port of `EmbyReasonRules.serverReason`.

#![forbid(unsafe_code)]

use fancy_regex::Regex;
use std::sync::LazyLock;

static SCRIPT_STYLE: LazyLock<Regex> = LazyLock::new(|| {
    Regex::new(r"(?is)<(script|style)[^>]*>.*?</\1>").expect("script/style")
});
static TAGS: LazyLock<Regex> = LazyLock::new(|| Regex::new(r"<[^>]+>").expect("tags"));
/// Java default `\S` is ASCII non-whitespace.
static URLS: LazyLock<Regex> =
    LazyLock::new(|| Regex::new(r"(?i)https?://[^\t\n\x0B\f\r ]+").expect("urls"));
static LONG_TOKEN: LazyLock<Regex> =
    LazyLock::new(|| Regex::new(r"[A-Za-z0-9_\-]{24,}").expect("token"));
/// Java default `\s` is ASCII whitespace.
static SPACES: LazyLock<Regex> =
    LazyLock::new(|| Regex::new(r"[ \t\n\x0B\f\r]+").expect("spaces"));

const JSON_KEYS: &[&str] = &["Message", "message", "error", "Error", "detail", "title"];

/// Port of `serverReason`.
pub fn server_reason(body: Option<String>) -> Result<String, String> {
    let Some(body) = body else {
        return Ok(String::new());
    };
    let mut t = body.trim().to_string();
    if t.is_empty() {
        return Ok(String::new());
    }
    if t.starts_with('{') {
        for k in JSON_KEYS {
            let v = json_string(&t, k);
            if !v.is_empty() {
                t = v;
                break;
            }
        }
    }
    t = SCRIPT_STYLE.replace_all(&t, " ").into_owned();
    t = TAGS.replace_all(&t, " ").into_owned();
    t = URLS.replace_all(&t, "[地址]").into_owned();
    t = LONG_TOKEN.replace_all(&t, "[已隐藏]").into_owned();
    t = SPACES.replace_all(&t, " ").into_owned();
    t = t.trim().to_string();
    if t.starts_with('{') || t.starts_with('[') {
        return Ok(String::new());
    }
    // Java String.length / substring are UTF-16 code units.
    let units: Vec<u16> = t.encode_utf16().collect();
    if units.len() > 80 {
        let cut = String::from_utf16_lossy(&units[..80]);
        return Ok(format!("{cut}…"));
    }
    Ok(t)
}

fn json_string(json: &str, key: &str) -> String {
    let pat = format!(r#""{key}"\s*:\s*"((?:\\.|[^"\\])*)""#);
    let Ok(re) = Regex::new(&pat) else {
        return String::new();
    };
    let Ok(Some(caps)) = re.captures(json) else {
        return String::new();
    };
    let Some(g) = caps.get(1) else {
        return String::new();
    };
    unescape_json(g.as_str())
}

fn unescape_json(s: &str) -> String {
    let mut out = String::with_capacity(s.len());
    let chars: Vec<char> = s.chars().collect();
    let mut i = 0;
    while i < chars.len() {
        let c = chars[i];
        if c != '\\' || i + 1 >= chars.len() {
            out.push(c);
            i += 1;
            continue;
        }
        i += 1;
        let n = chars[i];
        match n {
            '"' | '\\' | '/' => out.push(n),
            'b' => out.push('\u{0008}'),
            'f' => out.push('\u{000c}'),
            'n' => out.push('\n'),
            'r' => out.push('\r'),
            't' => out.push('\t'),
            'u' => {
                if i + 4 < chars.len() {
                    let hex: String = chars[i + 1..i + 5].iter().collect();
                    if let Ok(v) = u16::from_str_radix(&hex, 16) {
                        out.push(char::from_u32(u32::from(v)).unwrap_or('\u{fffd}'));
                        i += 4;
                    } else {
                        out.push('u');
                    }
                } else {
                    out.push('u');
                }
            }
            _ => out.push(n),
        }
        i += 1;
    }
    out
}

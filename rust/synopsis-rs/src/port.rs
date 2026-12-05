//! The Rust port of `portables/synopsis/com/guocheng/mediapocket/synopsis/`.

#![forbid(unsafe_code)]

use regex::Regex;
use std::collections::HashMap;
use std::sync::OnceLock;

fn named() -> &'static HashMap<&'static str, &'static str> {
    static M: OnceLock<HashMap<&'static str, &'static str>> = OnceLock::new();
    M.get_or_init(|| {
        HashMap::from([
            ("amp", "&"),
            ("lt", "<"),
            ("gt", ">"),
            ("quot", "\""),
            ("apos", "'"),
            ("nbsp", "\u{00A0}"),
            ("mdash", "\u{2014}"),
            ("ndash", "\u{2013}"),
            ("hellip", "\u{2026}"),
            ("ldquo", "\u{201C}"),
            ("rdquo", "\u{201D}"),
            ("lsquo", "\u{2018}"),
            ("rsquo", "\u{2019}"),
            ("bull", "\u{2022}"),
            ("middot", "\u{00B7}"),
            ("copy", "\u{00A9}"),
            ("reg", "\u{00AE}"),
            ("trade", "\u{2122}"),
            ("laquo", "\u{00AB}"),
            ("raquo", "\u{00BB}"),
        ])
    })
}

fn re_br() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| {
        Regex::new(r"(?i)<[ \t\n\x0B\x0C\r]*br[ \t\n\x0B\x0C\r]*/?[ \t\n\x0B\x0C\r]*>").expect("br")
    })
}

fn re_endp() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"(?i)</[ \t\n\x0B\x0C\r]*p[ \t\n\x0B\x0C\r]*>").expect("endp"))
}

fn re_p() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| {
        Regex::new(r"(?i)<[ \t\n\x0B\x0C\r]*/?[ \t\n\x0B\x0C\r]*p(?-u:\b)[^>]*>").expect("p")
    })
}

fn re_tag() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"<[^>]+>").expect("tag"))
}

fn re_spaces() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"[ \t\f\u{00A0}]+").expect("sp"))
}

fn re_nl_pad() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r" *\n *").expect("nlp"))
}

fn re_nl3() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"\n{3,}").expect("nl3"))
}

fn word_unit(u: u16) -> bool {
    (u >= b'0' as u16 && u <= b'9' as u16)
        || (u >= b'A' as u16 && u <= b'Z' as u16)
        || (u >= b'a' as u16 && u <= b'z' as u16)
}

/// Port of `letter`.
pub fn letter(c: i64) -> Result<bool, String> {
    let c = c as i32;
    Ok((c >= b'A' as i32 && c <= b'Z' as i32) || (c >= b'a' as i32 && c <= b'z' as i32))
}

/// Port of `numeric`.
pub fn numeric(body: String) -> Result<Option<String>, String> {
    if body.is_empty() {
        return Ok(None);
    }
    let cp = if body.as_bytes()[0] == b'x' || body.as_bytes()[0] == b'X' {
        if body.len() < 2 {
            return Ok(None);
        }
        match i32::from_str_radix(&body[1..], 16) {
            Ok(v) => v,
            Err(_) => return Ok(None),
        }
    } else {
        match body.parse::<i32>() {
            Ok(v) => v,
            Err(_) => return Ok(None),
        }
    };
    if cp < 0 || cp > 0x10FFFF || (0xD800..=0xDFFF).contains(&cp) {
        return Ok(None);
    }
    Ok(char::from_u32(cp as u32).map(|ch| ch.to_string()))
}

/// Port of `entity`.
pub fn entity(body: String) -> Result<Option<String>, String> {
    if body.is_empty() {
        return Ok(None);
    }
    if body.as_bytes()[0] == b'#' {
        return numeric(body[1..].to_string());
    }
    if !body.chars().all(|c| letter(c as i64).unwrap_or(false)) {
        return Ok(None);
    }
    Ok(named()
        .get(body.to_lowercase().as_str())
        .map(|s| (*s).to_string()))
}

fn utf16_slice_to_string(units: &[u16]) -> String {
    String::from_utf16_lossy(units)
}

/// Port of `scan` — indexes like Java `String` (UTF-16 code units).
pub fn scan(s: String, ampersand: bool) -> Result<String, String> {
    let units: Vec<u16> = s.encode_utf16().collect();
    let n = units.len();
    let mut out_units: Vec<u16> = Vec::with_capacity(n);
    let mut i = 0;
    while i < n {
        let c = units[i];
        let mut semi = None;
        for j in (i + 1)..n {
            if units[j] == b';' as u16 {
                semi = Some(j);
                break;
            }
        }
        if let Some(semi) = semi {
            if semi > i && semi - i <= 16 {
                let boundary = i == 0 || !word_unit(units[i - 1]);
                let mut value: Option<String> = None;
                if ampersand && c == b'&' as u16 {
                    value = entity(utf16_slice_to_string(&units[i + 1..semi]))?;
                } else if !ampersand && c == b'#' as u16 && boundary {
                    value = numeric(utf16_slice_to_string(&units[i + 1..semi]))?;
                } else if !ampersand && boundary && letter(c as i64)? {
                    let name = utf16_slice_to_string(&units[i..semi]);
                    if name.chars().all(|ch| letter(ch as i64).unwrap_or(false)) {
                        value = named()
                            .get(name.to_lowercase().as_str())
                            .map(|s| (*s).to_string());
                    }
                }
                if let Some(v) = value {
                    out_units.extend(v.encode_utf16());
                    i = semi + 1;
                    continue;
                }
            }
        }
        out_units.push(c);
        i += 1;
    }
    Ok(String::from_utf16_lossy(&out_units))
}

/// Port of `decode`.
pub fn decode(s: String) -> Result<String, String> {
    let mut cur = s;
    for _ in 0..4 {
        let next = scan(cur.clone(), true)?;
        if next == cur {
            break;
        }
        cur = next;
    }
    scan(cur, false)
}

/// Port of `plain`.
pub fn plain(html: String) -> Result<String, String> {
    let mut s = html.replace("\r\n", "\n").replace('\r', "\n");
    s = re_br().replace_all(&s, "\n").into_owned();
    s = re_endp().replace_all(&s, "\n").into_owned();
    s = re_p().replace_all(&s, "").into_owned();
    s = re_tag().replace_all(&s, "").into_owned();
    s = decode(s)?;
    s = re_spaces().replace_all(&s, " ").into_owned();
    s = re_nl_pad().replace_all(&s, "\n").into_owned();
    s = re_nl3().replace_all(&s, "\n\n").into_owned();
    Ok(s.trim().to_string())
}

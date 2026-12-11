//! The Rust port of `portables/magnet-links/com/guocheng/mediapocket/magnetlinks/`.

#![forbid(unsafe_code)]

use regex::Regex;
use std::collections::HashSet;
use std::sync::OnceLock;

const BASE32: &[u8] = b"ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";

fn hash_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| {
        Regex::new(r"(?i)(?:^|[?&])xt(?:\.[0-9]+)?=urn:btih:([0-9a-z]{32,40})").expect("HASH")
    })
}

fn tracker_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"(?i)(?:^|[?&])tr=([^&#]*)").expect("TRACKER"))
}

fn name_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"(?i)(?:^|[?&])dn=([^&#]*)").expect("NAME"))
}

fn hex40_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    // Java String.matches("(?i)[0-9a-f]{40}") — full match
    RE.get_or_init(|| Regex::new(r"(?i)^[0-9a-f]{40}$").expect("hex40"))
}

fn b32_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"(?i)^[a-z2-7]{32}$").expect("b32"))
}

fn region_matches_ignore_case(s: &str, toffset: usize, other: &str) -> bool {
    let Some(slice) = s.get(toffset..) else {
        return false;
    };
    slice.len() >= other.len()
        && slice
            .get(..other.len())
            .is_some_and(|p| p.eq_ignore_ascii_case(other))
}

fn url_decode(s: &str) -> String {
    // Match Java URLDecoder.decode(s, "UTF-8") for the cases we record.
    match urlencoding::decode(s) {
        Ok(cow) => cow.into_owned(),
        Err(_) => s.to_string(),
    }
}

/// Port of `normalize`.
pub fn normalize(raw: String) -> Result<String, String> {
    // Java null → ""; bridge uses String so empty covers recorded path.
    let mut v = raw.trim().to_string();
    if let Some(cut) = v.find(";md5;") {
        v = v[..cut].trim().to_string();
    }
    if region_matches_ignore_case(&v, 0, "thunder://") {
        if let Some(inner) = thunder_inner(&v) {
            v = inner.trim().to_string();
        }
    }
    let lower = v.to_ascii_lowercase();
    if !lower.contains("urn:btih:") && lower.contains("urn%3abtih") {
        v = url_decode(&v);
    }
    Ok(v)
}

/// Port of `isMagnet`.
pub fn is_magnet(raw: String) -> Result<bool, String> {
    let v = normalize(raw)?;
    Ok(region_matches_ignore_case(&v, 0, "magnet:"))
}

/// Port of `parseFields`.
pub fn parse_fields(raw: String) -> Result<Option<Vec<String>>, String> {
    let v = normalize(raw)?;
    if !region_matches_ignore_case(&v, 0, "magnet:") {
        return Ok(None);
    }
    let Some(h) = hash_inner(&v)? else {
        return Ok(None);
    };
    let mut seen = HashSet::new();
    let mut trackers = Vec::new();
    for caps in tracker_re().captures_iter(&v) {
        let mut t = caps.get(1).map(|m| m.as_str()).unwrap_or("").to_string();
        t = url_decode(&t);
        t = t.trim().to_string();
        if t.is_empty() || !seen.insert(t.clone()) {
            continue;
        }
        trackers.push(format!("tracker:{t}"));
    }
    let mut name = String::new();
    if let Some(caps) = name_re().captures(&v) {
        name = caps.get(1).map(|m| m.as_str()).unwrap_or("").to_string();
        name = url_decode(&name);
    }
    let mut out = Vec::with_capacity(2 + trackers.len());
    out.push(h);
    out.push(name.trim().to_string());
    out.extend(trackers);
    Ok(Some(out))
}

/// Port of `hash`.
pub fn hash(magnet: String) -> Result<Option<String>, String> {
    hash_inner(&magnet)
}

fn hash_inner(magnet: &str) -> Result<Option<String>, String> {
    let mut base32: Option<String> = None;
    for caps in hash_re().captures_iter(magnet) {
        let h = caps.get(1).map(|m| m.as_str()).unwrap_or("");
        if hex40_re().is_match(h) {
            return Ok(Some(h.to_ascii_lowercase()));
        }
        if base32.is_none() && b32_re().is_match(h) {
            base32 = base32_hex_inner(h);
        }
    }
    Ok(base32)
}

/// Port of `base32Hex`.
pub fn base32_hex(text: String) -> Result<Option<String>, String> {
    Ok(base32_hex_inner(&text))
}

fn base32_hex_inner(text: &str) -> Option<String> {
    let s = text.to_ascii_uppercase();
    if s.len() != 32 {
        return None;
    }
    let mut out = [0u8; 20];
    let mut buffer: u32 = 0;
    let mut bits: u32 = 0;
    let mut n: usize = 0;
    for ch in s.chars() {
        let v = BASE32.iter().position(|&b| b == ch as u8)?;
        buffer = (buffer << 5) | v as u32;
        bits += 5;
        if bits >= 8 {
            bits -= 8;
            if n >= out.len() {
                return None;
            }
            out[n] = ((buffer >> bits) & 0xff) as u8;
            n += 1;
        }
    }
    if n != 20 {
        return None;
    }
    let mut hex = String::with_capacity(40);
    for b in out {
        hex.push_str(&format!("{b:02x}"));
    }
    Some(hex)
}

/// Port of `thunder`.
pub fn thunder(url: String) -> Result<Option<String>, String> {
    Ok(thunder_inner(&url))
}

fn thunder_inner(url: &str) -> Option<String> {
    // Java String.substring(10) is UTF-16 code units; OOB → caught → null.
    let units: Vec<u16> = url.encode_utf16().collect();
    if units.len() < 10 {
        return None;
    }
    let encoded = String::from_utf16_lossy(&units[10..]);
    let encoded = encoded.trim();
    // Java Base64.getMimeDecoder() — strip whitespace then STANDARD decode.
    let compact: String = encoded
        .chars()
        .filter(|c| !c.is_ascii_whitespace())
        .collect();
    let raw = base64::Engine::decode(&base64::engine::general_purpose::STANDARD, &compact)
        .or_else(|_| {
            base64::Engine::decode(&base64::engine::general_purpose::STANDARD_NO_PAD, &compact)
        })
        .ok()?;
    let inner = String::from_utf8_lossy(&raw);
    if inner.starts_with("AA") && inner.ends_with("ZZ") && inner.len() >= 4 {
        // AA/ZZ markers are ASCII — byte/char indices align.
        Some(inner[2..inner.len() - 2].to_string())
    } else {
        None
    }
}

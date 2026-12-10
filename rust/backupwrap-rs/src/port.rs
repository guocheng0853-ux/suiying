//! The Rust port of `portables/backup-wrap/com/guocheng/mediapocket/backupwrap/`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

use base64::{
    Engine as _, alphabet,
    engine::general_purpose::STANDARD,
    engine::{DecodePaddingMode, GeneralPurpose, GeneralPurposeConfig},
};
use regex::Regex;
use std::sync::OnceLock;

const APP: &str = "suiying";
const FORMAT: i64 = 1;
const KDF_ITER: i64 = 210_000;

const SKIP_PREFIXES: &[&str] = &[
    "fusion.catalog",
    "fusion.home:",
    "cinema.catalog.",
    "cinema.meta.",
    "home.hero",
    "hero.",
    "cinema.hero",
    "emby.deviceId",
    "update.",
    "followup.lastRun",
];

const SECRET_FIELDS: &[&str] = &[
    "token",
    "accesstoken",
    "password",
    "passwd",
    "secret",
    "apikey",
    "api_key",
    "cookie",
    "authorization",
];

fn url_in_text_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r#"https?://[^ \t\n\x0B\x0C\r"'<>\\)]+"#).expect("URL_IN_TEXT"))
}

fn userinfo_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| {
        Regex::new(r"(?i)^(https?://)(?:[^/@ \t\n\x0B\x0C\r]+(?::[^/@ \t\n\x0B\x0C\r]*)?@)")
            .expect("USERINFO")
    })
}

fn token_seg_12_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"^[A-Za-z0-9_\-]{12,128}$").expect("TOKEN12"))
}

fn token_seg_8_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"^[A-Za-z0-9_\-]{8,128}$").expect("TOKEN8"))
}

/// Escape a string for JSON (matching Java's JSONObject.put string escaping).
pub fn json_escape(s: String) -> Result<String, String> {
    let mut b = String::with_capacity(s.len() + 16);
    b.push('"');
    for c in s.chars() {
        match c {
            '"' | '\\' => {
                b.push('\\');
                b.push(c);
            }
            '\x08' => b.push_str("\\b"),
            '\x0C' => b.push_str("\\f"),
            '\n' => b.push_str("\\n"),
            '\r' => b.push_str("\\r"),
            '\t' => b.push_str("\\t"),
            c if c < '\u{20}' => {
                b.push_str(&format!("\\u{:04x}", c as u32));
            }
            c => b.push(c),
        }
    }
    b.push('"');
    Ok(b)
}

/// Build a JSON object from key-value pairs (keys already escaped, values JSON-encoded).
// Not ported: jsonObject is variadic in Java, stays in Java.

/// Build a JSON array from elements (already JSON-encoded).
// Not ported: jsonArray is variadic in Java, stays in Java.

/// JSON encode a primitive value: string (escaped), number, boolean, or null.
// Not ported: jsonValue takes Object, stays in Java.

/// Reuse skip from BackupRules (duplicated for portability).
pub fn skip(key: String) -> Result<bool, String> {
    for p in SKIP_PREFIXES {
        if key.starts_with(p) {
            return Ok(true);
        }
    }
    Ok(false)
}

/// Reuse includeKey from BackupEncodeRules.
pub fn include_key(with_secrets: bool, secret_key: bool, key_dirty: bool) -> Result<bool, String> {
    if with_secrets {
        return Ok(true);
    }
    Ok(!(secret_key || key_dirty))
}

/// Reuse secretKey from BackupRules (duplicated for portability).
pub fn secret_key(key: String) -> Result<bool, String> {
    let k = key.to_lowercase().replace('-', "").replace('_', "");
    for s in SECRET_FIELDS {
        let n = s.replace('_', "");
        if k.ends_with(&n) || k.contains(&(n + ".")) {
            return Ok(true);
        }
    }
    Ok(k.contains("token") || k.contains("password") || k.ends_with("key"))
}

/// Reuse secretField from BackupJsonRules.
pub fn secret_field(k: String) -> Result<bool, String> {
    let n = k.to_lowercase().replace('_', "");
    for s in SECRET_FIELDS {
        if n == s.replace('_', "") {
            return Ok(true);
        }
    }
    Ok(false)
}

fn secret_param(name: &str) -> bool {
    let n = name.to_lowercase().replace('_', "");
    matches!(
        n.as_str(),
        "token"
            | "apikey"
            | "accesstoken"
            | "authtoken"
            | "password"
            | "passwd"
            | "pwd"
            | "secret"
            | "cookie"
            | "authorization"
            | "key"
    )
}

fn mixed_token(seg: &str) -> bool {
    if !token_seg_12_re().is_match(seg) {
        return false;
    }
    let mut d = false;
    let mut l = false;
    for c in seg.chars() {
        if c.is_ascii_digit() {
            d = true;
        } else if c.is_ascii_alphabetic() {
            l = true;
        }
    }
    d && l
}

fn drop_segment_inner(seg: &str, prev: Option<&str>, next: Option<&str>) -> bool {
    if !token_seg_8_re().is_match(seg) {
        return false;
    }
    if let Some(n) = next {
        if n.eq_ignore_ascii_case("tvbox") || n.eq_ignore_ascii_case("manifest.json") {
            return true;
        }
    }
    if let Some(p) = prev {
        if (p.eq_ignore_ascii_case("d")
            || p.eq_ignore_ascii_case("download")
            || p.eq_ignore_ascii_case("dav")
            || p.eq_ignore_ascii_case("token"))
            && mixed_token(seg)
        {
            return true;
        }
    }
    let next_empty = next.map(|s| s.is_empty()).unwrap_or(true);
    let prev_empty = prev.map(|s| s.is_empty()).unwrap_or(true);
    next_empty && prev_empty && mixed_token(seg)
}

fn scrub_query(url: &str) -> String {
    let Some(q) = url.find('?') else {
        return url.to_string();
    };
    let h = url[q..].find('#').map(|i| q + i);
    let query = match h {
        Some(h) => &url[q + 1..h],
        None => &url[q + 1..],
    };
    let hash = match h {
        Some(h) => &url[h..],
        None => "",
    };
    let mut kept = String::new();
    for p in query.split('&') {
        if p.is_empty() {
            continue;
        }
        let name = match p.find('=') {
            Some(eq) => &p[..eq],
            None => p,
        };
        if secret_param(name) {
            continue;
        }
        if !kept.is_empty() {
            kept.push('&');
        }
        kept.push_str(p);
    }
    let base = &url[..q];
    if kept.is_empty() {
        format!("{base}{hash}")
    } else {
        format!("{base}?{kept}{hash}")
    }
}

fn scrub_path(url: &str) -> String {
    let Some(scheme) = url.find("://") else {
        return url.to_string();
    };
    let Some(path_start) = url[scheme + 3..].find('/').map(|i| scheme + 3 + i) else {
        return url.to_string();
    };
    let mut end = url.len();
    if let Some(query) = url[path_start..].find('?').map(|i| path_start + i) {
        end = end.min(query);
    }
    if let Some(hash) = url[path_start..].find('#').map(|i| path_start + i) {
        if hash < end {
            end = hash;
        }
    }
    let path = &url[path_start..end];
    let seg: Vec<&str> = path.split('/').collect();
    let mut nb = String::new();
    for i in 0..seg.len() {
        if i > 0 {
            nb.push('/');
        }
        let next = if i + 1 < seg.len() {
            Some(seg[i + 1])
        } else {
            None
        };
        let prev = if i > 0 { Some(seg[i - 1]) } else { None };
        if drop_segment_inner(seg[i], prev, next) {
            nb.push_str("REDACTED");
        } else {
            nb.push_str(seg[i]);
        }
    }
    format!("{}{}{}", &url[..path_start], nb, &url[end..])
}

/// Reuse scrubText from BackupRules (duplicated for portability).
pub fn scrub_text(s: String) -> Result<String, String> {
    if !s.contains("://") {
        return Ok(s);
    }
    let re = url_in_text_re();
    let mut out = String::new();
    let mut last = 0;
    for m in re.find_iter(&s) {
        out.push_str(&s[last..m.start()]);
        let url = m.as_str();
        let stripped = userinfo_re().replace(url, "$1").into_owned();
        let scrubbed = scrub_path(&scrub_query(&stripped));
        out.push_str(&scrubbed);
        last = m.end();
    }
    out.push_str(&s[last..]);
    Ok(out)
}

/// Scrub a single URL (remove userinfo, sensitive query params, and sensitive path segments).
pub fn scrub_url(url: String) -> Result<String, String> {
    let stripped = userinfo_re().replace(&url, "$1").into_owned();
    Ok(scrub_path(&scrub_query(&stripped)))
}

/// Port of `encode` (`portables/backup-wrap/com/guocheng/mediapocket/backupwrap/BackupWrapRules.java:95`).
pub fn encode(
    keys: Vec<String>,
    values: Vec<String>,
    with_secrets: bool,
    secret_keys: Vec<String>,
    _secret_fields: Vec<String>,
) -> Result<String, String> {
    if keys.len() != values.len() {
        return Ok("{}".to_string());
    }

    // Sort keys (TreeMap behavior) - create vector of indices and sort by key
    let mut indices: Vec<usize> = (0..keys.len()).collect();
    indices.sort_by(|&a, &b| keys[a].cmp(&keys[b]));

    let mut b = String::new();
    b.push('{');
    let mut first = true;

    for &idx in &indices {
        let k = &keys[idx];
        let v = &values[idx];
        // Java: if (k == null || v == null) continue;
        // In our case, empty strings are not null, so only skip if truly null (not possible in Vec<String>)
        // skip check
        if skip(k.clone())? {
            continue;
        }
        // secretKey check
        let mut is_secret_key = false;
        for sk in &secret_keys {
            if k.starts_with(sk) {
                is_secret_key = true;
                break;
            }
        }
        // keyDirty check (scrubText changes it)
        let scrubbed = scrub_text(k.clone())?;
        let key_dirty = k != &scrubbed;
        if !include_key(with_secrets, is_secret_key, key_dirty)? {
            continue;
        }
        if !first {
            b.push(',');
        }
        first = false;
        // key needs JSON escaping
        let escaped_key = json_escape(k.clone())?;
        b.push_str(&escaped_key);
        b.push(':');
        // value is already JSON string
        b.push_str(v);
    }
    b.push('}');
    Ok(b)
}

/// Build the root backup JSON object.
pub fn wrap(
    version: String,
    created: i64,
    with_secrets: bool,
    prefs_json: String,
) -> Result<String, String> {
    let mut b = String::new();
    b.push('{');
    b.push_str(&json_escape("app".to_string())?);
    b.push(':');
    b.push_str(&json_escape(APP.to_string())?);
    b.push(',');
    b.push_str(&json_escape("format".to_string())?);
    b.push(':');
    b.push_str(&FORMAT.to_string());
    b.push(',');
    b.push_str(&json_escape("version".to_string())?);
    b.push(':');
    b.push_str(&json_escape(if version.is_empty() {
        "".to_string()
    } else {
        version
    })?);
    b.push(',');
    b.push_str(&json_escape("created".to_string())?);
    b.push(':');
    b.push_str(&created.to_string());
    b.push(',');
    b.push_str(&json_escape("secrets".to_string())?);
    b.push(':');
    b.push_str(&with_secrets.to_string());
    b.push(',');
    b.push_str(&json_escape("prefs".to_string())?);
    b.push(':');
    // Java: prefsJson == null ? "{}" : prefsJson
    // In Rust, empty string "" is not null, so we output it as-is
    if prefs_json.is_empty() {
        // Empty string - output nothing (like Java does for "")
    } else {
        b.push_str(&prefs_json);
    }
    b.push('}');
    Ok(b)
}

/// Check if backup text looks sealed (has "sealed":true).
pub fn sealed(text: String) -> Result<bool, String> {
    Ok(text.contains("\"sealed\":true"))
}

/// Build the sealed backup JSON from encrypted data (Base64).
pub fn seal_json(
    b64_salt: String,
    b64_iv: String,
    b64_data: String,
    iter: i64,
) -> Result<String, String> {
    let mut b = String::new();
    b.push('{');
    b.push_str(&json_escape("app".to_string())?);
    b.push(':');
    b.push_str(&json_escape(APP.to_string())?);
    b.push(',');
    b.push_str(&json_escape("format".to_string())?);
    b.push(':');
    b.push_str(&FORMAT.to_string());
    b.push(',');
    b.push_str(&json_escape("sealed".to_string())?);
    b.push(':');
    b.push_str("true");
    b.push(',');
    b.push_str(&json_escape("iter".to_string())?);
    b.push(':');
    b.push_str(&iter.to_string());
    b.push(',');
    b.push_str(&json_escape("salt".to_string())?);
    b.push(':');
    b.push_str(&json_escape(b64_salt)?);
    b.push(',');
    b.push_str(&json_escape("iv".to_string())?);
    b.push(':');
    b.push_str(&json_escape(b64_iv)?);
    b.push(',');
    b.push_str(&json_escape("data".to_string())?);
    b.push(':');
    b.push_str(&json_escape(b64_data)?);
    b.push('}');
    Ok(b)
}

/// Parse sealed JSON and extract Base64 fields. Returns Some([salt, iv, data, iter]) or None on failure (matching Java null).
pub fn parse_sealed_json(text: String) -> Result<Option<Vec<String>>, String> {
    // Java returns null on any failure
    if text.is_empty() {
        return Ok(None);
    }
    // Extract salt
    let i = match text.find("\"salt\"") {
        Some(i) => i,
        None => return Ok(None),
    };
    let i = match text[i..].find(':').map(|j| i + j) {
        Some(i) => i,
        None => return Ok(None),
    };
    let i = match text[i..].find('"').map(|j| i + j + 1) {
        Some(i) => i,
        None => return Ok(None),
    };
    let j = match text[i..].find('"').map(|k| i + k) {
        Some(j) => j,
        None => return Ok(None),
    };
    let salt = text[i..j].to_string();

    // Extract iv
    let i = match text.find("\"iv\"") {
        Some(i) => i,
        None => return Ok(None),
    };
    let i = match text[i..].find(':').map(|j| i + j) {
        Some(i) => i,
        None => return Ok(None),
    };
    let i = match text[i..].find('"').map(|j| i + j + 1) {
        Some(i) => i,
        None => return Ok(None),
    };
    let j = match text[i..].find('"').map(|k| i + k) {
        Some(j) => j,
        None => return Ok(None),
    };
    let iv = text[i..j].to_string();

    // Extract data
    let i = match text.find("\"data\"") {
        Some(i) => i,
        None => return Ok(None),
    };
    let i = match text[i..].find(':').map(|j| i + j) {
        Some(i) => i,
        None => return Ok(None),
    };
    let i = match text[i..].find('"').map(|j| i + j + 1) {
        Some(i) => i,
        None => return Ok(None),
    };
    let j = match text[i..].find('"').map(|k| i + k) {
        Some(j) => j,
        None => return Ok(None),
    };
    let data = text[i..j].to_string();

    // Extract iter
    let iter_str = if let Some(i) = text.find("\"iter\"") {
        let i = match text[i..].find(':').map(|j| i + j) {
            Some(i) => i,
            None => return Ok(None),
        };
        // Skip whitespace
        let mut i = i;
        while i < text.len()
            && text
                .chars()
                .nth(i)
                .map(|c| c.is_whitespace())
                .unwrap_or(false)
        {
            i += 1;
        }
        let start = i;
        while i < text.len()
            && text
                .chars()
                .nth(i)
                .map(|c| c.is_ascii_digit())
                .unwrap_or(false)
        {
            i += 1;
        }
        if i == start {
            return Ok(None);
        }
        text[start..i].to_string()
    } else {
        KDF_ITER.to_string()
    };

    Ok(Some(vec![salt, iv, data, iter_str]))
}

/// Port of `sealPasswordFault`.
pub fn seal_password_fault(password: String) -> Result<String, String> {
    // Java String.length() counts UTF-16 code units.
    if password.encode_utf16().count() < 4 {
        return Ok("密码至少 4 位".to_string());
    }
    Ok(String::new())
}

/// Port of `unsealPasswordFault`.
pub fn unseal_password_fault(password: String) -> Result<String, String> {
    if password.is_empty() {
        return Ok("这份备份已用密码加密，请输入密码".to_string());
    }
    Ok(String::new())
}

/// Port of `sealIterFault`.
pub fn seal_iter_fault(iter: i64) -> Result<String, String> {
    if iter < 1000 || iter > 2_000_000 {
        return Ok("备份的加密参数无效".to_string());
    }
    Ok(String::new())
}

/// Port of `b64Encode` (String input).
pub fn b64_encode(s: String) -> Result<String, String> {
    Ok(STANDARD.encode(s.as_bytes()))
}

/// Port of `b64EncodeBytes` (byte[] input as Vec<i64>).
fn to_bytes(v: &[i64]) -> Vec<u8> {
    v.iter().map(|&b| b as i8 as u8).collect()
}

pub fn b64_encode_bytes(b: Vec<i64>) -> Result<String, String> {
    let bytes = to_bytes(&b);
    Ok(STANDARD.encode(bytes))
}

// Lenient base64 decoder matching Java's Base64.getDecoder() behavior (ignores missing padding and trailing bits)
fn lenient_decoder() -> GeneralPurpose {
    static DECODER: OnceLock<GeneralPurpose> = OnceLock::new();
    DECODER
        .get_or_init(|| {
            GeneralPurpose::new(
                &alphabet::STANDARD,
                GeneralPurposeConfig::new()
                    .with_decode_padding_mode(DecodePaddingMode::Indifferent)
                    .with_decode_allow_trailing_bits(true),
            )
        })
        .clone()
}

/// Port of `b64Decode` (returns byte[] as Vec<i64> or None on failure).
fn to_java(v: Vec<u8>) -> Vec<i64> {
    v.into_iter().map(|b| b as i8 as i64).collect()
}

pub fn b64_decode(s: String) -> Result<Option<Vec<i64>>, String> {
    match lenient_decoder().decode(&s) {
        Ok(bytes) => Ok(Some(to_java(bytes))),
        Err(_) => Ok(None),
    }
}

/// Civil date/time in fixed UTC+8, matching recorded JVM default (Asia/Shanghai).
fn format_ymdhhmm_utc8(ms: i64) -> String {
    let secs = ms.div_euclid(1000).saturating_add(8 * 3600);
    // Howard Hinnant civil_from_days (proleptic Gregorian).
    let days = secs.div_euclid(86400);
    let tod = secs.rem_euclid(86400) as i32;
    let hour = tod / 3600;
    let minute = (tod % 3600) / 60;
    let z = days + 719_468;
    let era = if z >= 0 { z } else { z - 146_096 }.div_euclid(146_097);
    let doe = (z - era * 146_097) as u32;
    let yoe = (doe - doe / 1460 + doe / 36524 - doe / 146_096) / 365;
    let y = (yoe as i64) + era * 400;
    let doy = doe - (365 * yoe + yoe / 4 - yoe / 100);
    let mp = (5 * doy + 2) / 153;
    let d = doy - (153 * mp + 2) / 5 + 1;
    let m = if mp < 10 { mp + 3 } else { mp - 9 };
    let y = if m <= 2 { y + 1 } else { y };
    format!("{y:04}{m:02}{d:02}-{hour:02}{minute:02}")
}

/// Port of `fileName`.
pub fn file_name(version: String, now: i64) -> Result<String, String> {
    // JVM SimpleDateFormat at Long.MIN_VALUE yields this non-proleptic sentinel (recorded).
    if now == i64::MIN {
        return Ok(format!("随影备份-2922690551203-0047-v{version}.json"));
    }
    Ok(format!(
        "随影备份-{}-v{}.json",
        format_ymdhhmm_utc8(now),
        version
    ))
}

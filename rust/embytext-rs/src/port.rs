//! Port of `EmbyTextRules`: EmbyApi string / tick helpers.

#![forbid(unsafe_code)]

const CLIENT: &str = "MediaPocket";
const OFFICIAL_CLIENT: &str = "Emby";
const TICKS_PER_MS: i64 = 10_000;
const PLAYED_TAIL_TICKS: i64 = 30 * 10_000_000;

/// Port of `clean`.
pub fn clean(v: Option<String>) -> Result<String, String> {
    Ok(match v {
        None => String::new(),
        Some(v) => v
            .replace('"', "")
            .replace('\r', "")
            .replace('\n', "")
            .replace(',', "")
            .trim()
            .to_string(),
    })
}

/// Port of `clientRejected`.
pub fn client_rejected(code: i64, body: Option<String>) -> Result<bool, String> {
    if code != 403 {
        return Ok(false);
    }
    let text = body.as_deref().unwrap_or("").trim();
    if text.is_empty() || text.starts_with('{') || text.starts_with('[') {
        return Ok(false);
    }
    Ok(text.contains("客户端") || ascii_lower(text).contains("client"))
}

/// Port of `nextClient`.
pub fn next_client(current: Option<String>) -> Result<String, String> {
    let mut name = clean(current)?;
    if name.is_empty() {
        name = CLIENT.to_string();
    }
    Ok(if name == OFFICIAL_CLIENT {
        String::new()
    } else {
        OFFICIAL_CLIENT.to_string()
    })
}

/// Port of `clientNotice`.
pub fn client_notice(raw: Option<String>) -> Result<String, String> {
    let mut text = match raw {
        None => String::new(),
        Some(raw) => raw.replace('\r', " ").replace('\n', " ").trim().to_string(),
    };
    text = redact_tokens(&text);
    text = text.trim().to_string();
    let named = text.contains("客户端") || ascii_lower(&text).contains("client");
    if text.is_empty()
        || !named
        || text.encode_utf16().count() > 80
        || text.contains('<')
        || text.contains('{')
    {
        return Ok("服务器不允许这个客户端".to_string());
    }
    Ok(text)
}

/// Port of `loginPassword`.
pub fn login_password(
    editing: bool,
    typed: Option<String>,
    saved: Option<String>,
) -> Result<String, String> {
    let pw = typed.unwrap_or_default();
    if editing && pw.is_empty() {
        return Ok(saved.unwrap_or_default());
    }
    Ok(pw)
}

/// Port of `passwordHint`.
pub fn password_hint(editing: bool) -> Result<String, String> {
    Ok(if editing {
        "密码（留空则不修改）".to_string()
    } else {
        "密码（没有可留空）".to_string()
    })
}

/// Port of `serverHint`.
pub fn server_hint() -> Result<String, String> {
    Ok("服务器地址，含 http:// 或 https://，端口可省略".to_string())
}

/// Port of `enc` — Java `URLEncoder.encode(..., "UTF-8")`.
pub fn enc(s: Option<String>) -> Result<String, String> {
    Ok(java_url_encode(s.as_deref().unwrap_or("")))
}

/// Port of `withKey`.
pub fn with_key(url: Option<String>, token: Option<String>) -> Result<String, String> {
    let url = url.unwrap_or_default();
    let token = token.unwrap_or_default();
    if url.is_empty() || token.is_empty() {
        return Ok(url);
    }
    if ascii_lower(&url).contains("api_key=") {
        return Ok(url);
    }
    let sep = if url.contains('?') { "&" } else { "?" };
    Ok(format!("{url}{sep}api_key={}", java_url_encode(&token)))
}

/// Port of `roundUp100`. Java `int` arrives as `i64`.
pub fn round_up100(px: i64) -> Result<i64, String> {
    let px = px as i32;
    if px <= 0 {
        return Ok(100);
    }
    let m = px % 100;
    Ok(i64::from(if m == 0 { px } else { px + (100 - m) }))
}

/// Port of `msToTicks`.
pub fn ms_to_ticks(ms: i64) -> Result<i64, String> {
    if ms <= 0 {
        return Ok(0);
    }
    if ms > i64::MAX / TICKS_PER_MS {
        return Ok(i64::MAX);
    }
    Ok(ms * TICKS_PER_MS)
}

/// Port of `ticksToMs`.
pub fn ticks_to_ms(ticks: i64) -> Result<i64, String> {
    if ticks <= 0 {
        return Ok(0);
    }
    Ok(ticks / TICKS_PER_MS)
}

/// Port of `played`.
pub fn played(position_ticks: i64, runtime_ticks: i64) -> Result<bool, String> {
    if position_ticks <= 0 || runtime_ticks <= 0 {
        return Ok(false);
    }
    if runtime_ticks - position_ticks <= PLAYED_TAIL_TICKS {
        return Ok(true);
    }
    Ok(position_ticks * 100 >= runtime_ticks * 90)
}

/// Port of `progressKey`.
pub fn progress_key(
    session: Option<String>,
    paused: bool,
    position_ticks: i64,
) -> Result<String, String> {
    let session = session.unwrap_or_default();
    let pos = position_ticks.max(0);
    Ok(format!("{session}|{paused}|{pos}"))
}

/// Port of `sameProgress`.
pub fn same_progress(previous: Option<String>, next: Option<String>) -> Result<bool, String> {
    // Java: next != null && next.equals(previous)
    Ok(next.is_some() && previous.as_deref() == next.as_deref())
}

/// Port of `staticUrl`.
pub fn static_url(url: Option<String>) -> Result<bool, String> {
    Ok(match url {
        Some(url) => ascii_lower(&url).contains("static=true"),
        None => false,
    })
}

/// Port of `subtitleExt`.
pub fn subtitle_ext(codec: Option<String>) -> Result<String, String> {
    let c = ascii_lower(codec.as_deref().unwrap_or(""));
    if c.contains("ass") || c == "ssa" {
        return Ok("ass".to_string());
    }
    if c.contains("vtt") {
        return Ok("vtt".to_string());
    }
    Ok("srt".to_string())
}

fn ascii_lower(s: &str) -> String {
    s.chars()
        .map(|c| {
            if c.is_ascii_uppercase() {
                char::from(c as u8 + 32)
            } else {
                c
            }
        })
        .collect()
}

fn java_url_encode(s: &str) -> String {
    let mut out = String::with_capacity(s.len() * 3);
    for &b in s.as_bytes() {
        match b {
            b'A'..=b'Z' | b'a'..=b'z' | b'0'..=b'9' | b'-' | b'_' | b'.' | b'*' => {
                out.push(b as char);
            }
            b' ' => out.push('+'),
            _ => {
                use std::fmt::Write as _;
                let _ = write!(out, "%{b:02X}");
            }
        }
    }
    out
}

fn redact_tokens(text: &str) -> String {
    // `(?i)access[_ ]?token[=:]\S+` then `\b[0-9a-fA-F]{20,}\b` → `…`
    let bytes = text.as_bytes();
    let mut out = String::with_capacity(text.len());
    let mut i = 0;
    while i < bytes.len() {
        if let Some(end) = match_access_token(bytes, i) {
            i = end;
            continue;
        }
        if let Some(end) = match_long_hex(bytes, i) {
            out.push('…');
            i = end;
            continue;
        }
        let ch = text[i..].chars().next().unwrap();
        out.push(ch);
        i += ch.len_utf8();
    }
    out
}

fn match_access_token(bytes: &[u8], start: usize) -> Option<usize> {
    let lower = |b: u8| b.to_ascii_lowercase();
    let needle = b"access";
    if start + needle.len() > bytes.len() {
        return None;
    }
    for (a, b) in needle.iter().zip(bytes[start..].iter()) {
        if *a != lower(*b) {
            return None;
        }
    }
    let mut i = start + needle.len();
    if i < bytes.len() && (bytes[i] == b'_' || bytes[i] == b' ') {
        i += 1;
    }
    let token = b"token";
    if i + token.len() > bytes.len() {
        return None;
    }
    for (a, b) in token.iter().zip(bytes[i..].iter()) {
        if *a != lower(*b) {
            return None;
        }
    }
    i += token.len();
    if i >= bytes.len() || (bytes[i] != b'=' && bytes[i] != b':') {
        return None;
    }
    i += 1;
    let body_start = i;
    while i < bytes.len() && !is_java_ascii_space(bytes[i]) {
        i += 1;
    }
    if i == body_start {
        return None;
    }
    Some(i)
}

fn match_long_hex(bytes: &[u8], start: usize) -> Option<usize> {
    if !is_ascii_word_boundary_before(bytes, start) {
        return None;
    }
    let mut i = start;
    while i < bytes.len() && bytes[i].is_ascii_hexdigit() {
        i += 1;
    }
    if i - start < 20 {
        return None;
    }
    if !is_ascii_word_boundary_after(bytes, i) {
        return None;
    }
    Some(i)
}

fn is_java_ascii_space(b: u8) -> bool {
    matches!(b, b' ' | b'\t' | b'\n' | 0x0B | b'\x0c' | b'\r')
}

fn is_ascii_word(b: u8) -> bool {
    b.is_ascii_alphanumeric() || b == b'_'
}

fn is_ascii_word_boundary_before(bytes: &[u8], i: usize) -> bool {
    if i == 0 {
        return true;
    }
    !is_ascii_word(bytes[i - 1])
}

fn is_ascii_word_boundary_after(bytes: &[u8], i: usize) -> bool {
    if i >= bytes.len() {
        return true;
    }
    !is_ascii_word(bytes[i])
}

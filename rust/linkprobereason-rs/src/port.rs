//! Port of `LinkProbeReasonRules`: URL host and leaf-cause reason text.

#![forbid(unsafe_code)]

/// Port of `host` (`LinkProbeReasonRules.java:15`).
///
/// Java `new URL(url).getHost()`; any exception (including null URL) → `"服务器"`.
pub fn host(url: Option<String>) -> Result<String, String> {
    Ok(match url.as_deref().and_then(java_net_url_host) {
        Some(host) => host,
        None => "服务器".to_string(),
    })
}

/// Best-effort `java.net.URL` host extraction for http(s)-shaped strings.
/// Returns `None` when construction would throw (caller maps that to `"服务器"`).
fn java_net_url_host(raw: &str) -> Option<String> {
    let bytes = raw.as_bytes();
    let mut i = 0;
    while i < bytes.len() {
        let c = bytes[i];
        if c == b':' {
            break;
        }
        if !(c.is_ascii_alphanumeric() || matches!(c, b'+' | b'-' | b'.')) {
            return None;
        }
        i += 1;
    }
    if i == 0 || i + 2 >= bytes.len() || &bytes[i..i + 3] != b"://" {
        return None;
    }
    i += 3;
    let auth_start = i;
    while i < bytes.len() && !matches!(bytes[i], b'/' | b'?' | b'#') {
        i += 1;
    }
    let authority = &raw[auth_start..i];
    if authority.is_empty() {
        return Some(String::new());
    }
    let hostport = match authority.rfind('@') {
        Some(at) => &authority[at + 1..],
        None => authority,
    };
    if hostport.starts_with('[') {
        let end = hostport.find(']')?;
        return Some(hostport[..=end].to_string());
    }
    let host = match hostport.find(':') {
        Some(colon) => &hostport[..colon],
        None => hostport,
    };
    Some(host.to_string())
}

/// Port of `reason` (`LinkProbeReasonRules.java:27`).
///
/// `category` is chosen by the Java host after unwrapping causes. URL redaction uses
/// Java `replaceAll("https?://\\S+", "[地址]")` — `\S` without UNICODE_CHARACTER_CLASS
/// is only non-`[ \t\n\x0B\f\r]`.
pub fn reason(
    category: Option<String>,
    leaf_simple_name: Option<String>,
    message: Option<String>,
) -> Result<Option<String>, String> {
    match category.as_deref() {
        Some("timeout") => return Ok(Some("超时".to_string())),
        Some("dns") => return Ok(Some("域名解析失败".to_string())),
        Some("ssl") => return Ok(Some("TLS/证书错误".to_string())),
        Some("connect") => return Ok(Some("连接被拒绝".to_string())),
        _ => {}
    }
    let Some(message) = message else {
        // Java returns the null leafSimpleName as null, not "".
        return Ok(leaf_simple_name);
    };
    Ok(Some(redact_urls(&message)))
}

fn redact_urls(message: &str) -> String {
    let bytes = message.as_bytes();
    let mut out = String::with_capacity(message.len());
    let mut i = 0;
    while i < bytes.len() {
        if let Some(end) = match_url(bytes, i) {
            out.push_str("[地址]");
            i = end;
        } else {
            let ch = message[i..].chars().next().unwrap();
            out.push(ch);
            i += ch.len_utf8();
        }
    }
    out
}

fn match_url(bytes: &[u8], start: usize) -> Option<usize> {
    let rest = &bytes[start..];
    let prefix = if rest.starts_with(b"https://") {
        8
    } else if rest.starts_with(b"http://") {
        7
    } else {
        return None;
    };
    let mut end = start + prefix;
    while end < bytes.len() && !is_java_ascii_space(bytes[end]) {
        end += 1;
    }
    if end == start + prefix {
        None
    } else {
        Some(end)
    }
}

fn is_java_ascii_space(b: u8) -> bool {
    matches!(b, b' ' | b'\t' | b'\n' | 0x0B | b'\x0c' | b'\r')
}

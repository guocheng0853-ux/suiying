//! The Rust port of `portables/emby-explain/com/guocheng/mediapocket/embyexplain/`.

#![forbid(unsafe_code)]

const CLIENT_ERROR: &str = "EMBY_CLIENT ";

/// Port of `clientNotice`.
pub fn client_notice(raw: String) -> Result<String, String> {
    let mut text = raw.replace('\r', " ").replace('\n', " ").trim().to_string();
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

/// Port of `explain`.
pub fn explain(
    is_null: bool,
    illegal_arg: bool,
    illegal_msg: String,
    timeout: bool,
    unknown_host: bool,
    connect: bool,
    ssl: bool,
    message: String,
) -> Result<String, String> {
    if is_null {
        return Ok("未知错误".into());
    }
    if illegal_arg && !illegal_msg.is_empty() {
        return Ok(illegal_msg);
    }
    if timeout {
        return Ok("连接服务器超时，请稍后重试".into());
    }
    if unknown_host {
        return Ok("找不到服务器，请检查地址是否正确".into());
    }
    if connect {
        return Ok("无法连接服务器，请检查地址、端口和网络".into());
    }
    if ssl {
        return Ok("安全连接失败，请检查 https 证书或改用 http".into());
    }
    if message.starts_with("HTTP 401") {
        return Ok("用户名或密码不正确".into());
    }
    if let Some(rest) = message.strip_prefix(CLIENT_ERROR) {
        return client_notice(rest.to_string());
    }
    if message.starts_with("HTTP 403") {
        return Ok("服务器拒绝访问，请检查账号权限".into());
    }
    if message.starts_with("HTTP 404") {
        return Ok("服务器没有这个接口，请确认地址指向 Emby".into());
    }
    if message.starts_with("HTTP 409") {
        let detail = if message.encode_utf16().count() > 8 {
            // Java: m.length()>8 then substring(9).trim() — UTF-16 length / index
            let units: Vec<u16> = message.encode_utf16().collect();
            if units.len() > 8 {
                let rest = String::from_utf16_lossy(&units[9..]);
                format!("，服务器说：{}", rest.trim())
            } else {
                String::new()
            }
        } else {
            String::new()
        };
        return Ok(format!(
            "服务器拒绝了这次播放（HTTP 409{detail}）。共享服务器常限制同时播放的路数或设备数：关掉其他正在播的设备，等一两分钟再试。"
        ));
    }
    if message.starts_with("HTTP ") {
        return Ok(format!("服务器返回错误（{message}）"));
    }
    if message.contains("账号") || message.contains("地址") || message.contains("播放") {
        return Ok(message);
    }
    Ok("无法完成请求，请检查网络后重试".into())
}

fn ascii_lower(s: &str) -> String {
    s.chars()
        .map(|c| {
            if c.is_ascii_uppercase() {
                char::from((c as u8) + 32)
            } else {
                c
            }
        })
        .collect()
}

fn redact_tokens(text: &str) -> String {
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
    matches!(b, b' ' | b'\t' | b'\n' | 0x0B | 0x0C | b'\r')
}

fn is_ascii_word_boundary_before(bytes: &[u8], i: usize) -> bool {
    i == 0 || !is_ascii_word(bytes[i - 1])
}

fn is_ascii_word_boundary_after(bytes: &[u8], i: usize) -> bool {
    i >= bytes.len() || !is_ascii_word(bytes[i])
}

fn is_ascii_word(b: u8) -> bool {
    b.is_ascii_alphanumeric() || b == b'_'
}

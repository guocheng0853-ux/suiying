//! The Rust port of `portables/poster-reason/com/guocheng/mediapocket/posterreason/`.

#![forbid(unsafe_code)]

/// Port of `reason`.
pub fn reason(kind: String, message: String, simple_name: String) -> Result<String, String> {
    if kind == "timeout" {
        return Ok("连接或读取超时".to_string());
    }
    if kind == "dns" {
        return Ok("域名解析失败".to_string());
    }
    if kind == "ssl" {
        return Ok("TLS连接失败".to_string());
    }
    if message_kept(&message) {
        return Ok(message);
    }
    Ok(simple_name)
}

fn message_kept(message: &str) -> bool {
    if message == "返回内容不是图片" || message == "图片解码失败" {
        return true;
    }
    let b = message.as_bytes();
    b.len() == 8
        && b.starts_with(b"HTTP ")
        && b[5].is_ascii_digit()
        && b[6].is_ascii_digit()
        && b[7].is_ascii_digit()
}

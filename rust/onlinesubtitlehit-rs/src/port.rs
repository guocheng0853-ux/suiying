//! The Rust port of `portables/online-subtitle-hit/com/guocheng/mediapocket/onlinesubtitlehit/`.

#![forbid(unsafe_code)]

pub fn hit_label(source: String, name: String) -> Result<String, String> {
    let src = if source == "assrt" {
        "射手"
    } else if source == "xunlei" {
        "迅雷"
    } else {
        "OpenSubtitles"
    };
    let n = if name.is_empty() {
        source.as_str()
    } else {
        name.as_str()
    };
    Ok(format!("{src} · {n}"))
}

pub fn http_url_or_empty(url: String) -> Result<String, String> {
    if url.starts_with("https://") || url.starts_with("http://") {
        Ok(url)
    } else {
        Ok(String::new())
    }
}

pub fn assrt_status_fault(status: i64, msg: String) -> Result<String, String> {
    if status == 0 {
        return Ok(String::new());
    }
    if msg.is_empty() {
        return Ok(String::new());
    }
    Ok(format!("射手接口：{msg}"))
}

pub fn should_throw_os_message(message: String) -> Result<bool, String> {
    Ok(!message.is_empty())
}

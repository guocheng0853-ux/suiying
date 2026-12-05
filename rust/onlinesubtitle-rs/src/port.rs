//! The Rust port of `portables/online-subtitle/com/guocheng/mediapocket/onlinesubtitle/`.

#![forbid(unsafe_code)]

use percent_encoding::{AsciiSet, CONTROLS, utf8_percent_encode};
use regex::Regex;
use std::sync::OnceLock;

const ASSRT: &str = "https://api.assrt.net/v1/sub/search";
const ASSRT_DETAIL: &str = "https://api.assrt.net/v1/sub/detail";
const OPEN: &str = "https://api.opensubtitles.com/api/v1/subtitles";
const XUNLEI: &str = "https://api-shoulei-ssl.xunlei.com/oracle/subtitle";

const FORM: &AsciiSet = &CONTROLS
    .add(b' ')
    .add(b'"')
    .add(b'#')
    .add(b'%')
    .add(b'&')
    .add(b'\'')
    .add(b'+')
    .add(b',')
    .add(b'/')
    .add(b':')
    .add(b';')
    .add(b'<')
    .add(b'=')
    .add(b'>')
    .add(b'?')
    .add(b'@')
    .add(b'[')
    .add(b'\\')
    .add(b']')
    .add(b'^')
    .add(b'`')
    .add(b'{')
    .add(b'|')
    .add(b'}');

fn bad_name_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    // Java Pattern `\p{Cntrl}` without UNICODE_CHARACTER_CLASS = ASCII controls only.
    RE.get_or_init(|| Regex::new(r#"[\\/:*?"<>|\x00-\x1F\x7F]"#).expect("bad_name_re"))
}

fn ascii_ws_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"[ \t\n\x0B\f\r]+").expect("ascii_ws_re"))
}

fn java_url_enc(s: &str) -> String {
    utf8_percent_encode(s, FORM).to_string().replace("%20", "+")
}

fn utf16_len(s: &str) -> usize {
    s.encode_utf16().count()
}

fn utf16_prefix(s: &str, n: usize) -> String {
    let v: Vec<u16> = s.encode_utf16().take(n).collect();
    String::from_utf16_lossy(&v)
}

fn utf16_suffix(s: &str, n: usize) -> String {
    let v: Vec<u16> = s.encode_utf16().collect();
    if v.len() <= n {
        s.to_string()
    } else {
        String::from_utf16_lossy(&v[v.len() - n..])
    }
}

fn as_bytes(b: &[i64]) -> Vec<u8> {
    b.iter().map(|x| *x as u8).collect()
}

/// Port of `assrtReady`.
pub fn assrt_ready(token: String) -> Result<bool, String> {
    Ok(!token.trim().is_empty())
}

/// Port of `openReady`.
pub fn open_ready(key: String) -> Result<bool, String> {
    Ok(!key.trim().is_empty())
}

/// Port of `missing`. Java `null` → `None`.
pub fn missing(assrt: String, open: String) -> Result<Option<String>, String> {
    if assrt_ready(assrt)? || open_ready(open)? {
        return Ok(None);
    }
    Ok(Some(
        "在线字幕还没有密钥。请到「我的」里填写射手 Token 或 OpenSubtitles API Key。".into(),
    ))
}

/// Port of `enc`.
pub fn enc(raw: String) -> Result<String, String> {
    Ok(java_url_enc(&raw))
}

/// Port of `assrtSearch`.
pub fn assrt_search(token: String, query: String) -> Result<String, String> {
    Ok(format!(
        "{}?token={}&q={}&cnt=20",
        ASSRT,
        java_url_enc(token.trim()),
        java_url_enc(&query)
    ))
}

/// Port of `assrtDetail`.
pub fn assrt_detail(token: String, id: i64) -> Result<String, String> {
    Ok(format!(
        "{}?token={}&id={}",
        ASSRT_DETAIL,
        java_url_enc(token.trim()),
        id
    ))
}

/// Port of `openSearch`.
pub fn open_search(query: String) -> Result<String, String> {
    Ok(format!(
        "{}?query={}&languages=zh-cn,zh,en",
        OPEN,
        java_url_enc(&query)
    ))
}

/// Port of `xunleiSearch`.
pub fn xunlei_search(name: String) -> Result<String, String> {
    Ok(format!("{}?name={}", XUNLEI, java_url_enc(&name)))
}

/// Port of `joinLangs`.
pub fn join_langs(a: Vec<String>, sep: String) -> Result<String, String> {
    let mut s = String::new();
    for t in a {
        if t.is_empty() {
            continue;
        }
        if !s.is_empty() {
            s.push_str(&sep);
        }
        s.push_str(&t);
    }
    Ok(s)
}

/// Port of `folder`.
pub fn folder(title: String) -> Result<String, String> {
    let mut s = title.trim().to_string();
    if s.is_empty() {
        s = "未命名".into();
    }
    s = bad_name_re().replace_all(&s, "_").into_owned();
    s = ascii_ws_re().replace_all(&s, " ").into_owned();
    if utf16_len(&s) > 80 {
        s = utf16_prefix(&s, 80);
    }
    Ok(s)
}

/// Port of `file`.
pub fn file(name: String, content: Vec<i64>) -> Result<String, String> {
    let mut s = name.trim().to_string();
    let slash = s.rfind('/').into_iter().chain(s.rfind('\\')).max();
    if let Some(i) = slash {
        s = s[i + 1..].to_string();
    }
    s = bad_name_re().replace_all(&s, "_").into_owned();
    if s.is_empty() || s == "." || s == ".." {
        s = "subtitle".into();
    }
    if utf16_len(&s) > 96 {
        s = utf16_suffix(&s, 96);
    }
    let lower = s.to_lowercase();
    if lower.ends_with(".srt")
        || lower.ends_with(".ass")
        || lower.ends_with(".ssa")
        || lower.ends_with(".vtt")
    {
        return Ok(s);
    }
    if lower.ends_with(".zip") {
        s = s[..s.len() - 4].to_string();
    }
    Ok(format!("{}{}", s, ext_of(content)?))
}

/// Port of `extOf`.
pub fn ext_of(b: Vec<i64>) -> Result<String, String> {
    if b.len() < 8 {
        return Ok(".srt".into());
    }
    let bytes = as_bytes(&b);
    let mut s = 0usize;
    let mut utf16 = false;
    if bytes[0] == 0xEF && bytes[1] == 0xBB && bytes[2] == 0xBF {
        s = 3;
    } else if bytes[0] == 0xFF && bytes[1] == 0xFE {
        s = 2;
        utf16 = true;
    } else if bytes[0] == 0xFE && bytes[1] == 0xFF {
        s = 2;
        utf16 = true;
    }
    let head = if utf16 {
        let mut p = String::new();
        let mut i = s;
        while i + 1 < bytes.len() && i < s + 16 {
            let ch = (bytes[i] as u16) | ((bytes[i + 1] as u16) << 8);
            p.push(char::from_u32(ch as u32).unwrap_or('\u{FFFD}'));
            i += 2;
        }
        p
    } else {
        let end = (bytes.len() - s).min(16);
        String::from_utf8_lossy(&bytes[s..s + end]).into_owned()
    };
    let trim = head.trim();
    if trim.starts_with("[Script Info]") {
        return Ok(".ass".into());
    }
    if trim.starts_with("WEBVTT") {
        return Ok(".vtt".into());
    }
    Ok(".srt".into())
}

/// Port of `osMessage`.
pub fn os_message(raw: String) -> Result<String, String> {
    if raw.is_empty() {
        return Ok("字幕接口返回错误".into());
    }
    if raw.contains("cannot consume") {
        return Ok(
            "OpenSubtitles 拒绝了这个 Key：通常是邮箱没验证或账号无下载权限。去 opensubtitles.com 确认邮箱、重新复制 Key 再试"
                .into(),
        );
    }
    if raw.to_lowercase().contains("rate limit") {
        return Ok("触发了 OpenSubtitles 限流，免费档稍等几分钟再试".into());
    }
    Ok(raw)
}

/// Port of `choice`.
pub fn choice(source: String, id: i64, file_id: i64) -> Result<String, String> {
    let n = if file_id > 0 { file_id } else { id };
    Ok(format!("{source}:{n}"))
}

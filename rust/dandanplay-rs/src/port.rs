//! The Rust port of `portables/dandanplay/com/guocheng/mediapocket/dandanplay/`.

#![forbid(unsafe_code)]

use base64::{Engine, engine::general_purpose::STANDARD as B64};
use percent_encoding::{AsciiSet, CONTROLS, utf8_percent_encode};
use sha2::{Digest, Sha256};

const HOST_SEARCH: &str = "/api/v2/search/episodes";
const ANIME: &str = "/api/v2/bangumi/";
const COMMENT: &str = "/api/v2/comment/";
const BLOCKED_APP: &str = "rnraju78qs";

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

fn java_url_enc(s: &str) -> String {
    utf8_percent_encode(s, FORM).to_string().replace("%20", "+")
}

fn url_decode(s: &str) -> Result<String, ()> {
    let bytes = s.as_bytes();
    let mut out = Vec::with_capacity(bytes.len());
    let mut i = 0;
    while i < bytes.len() {
        match bytes[i] {
            b'+' => {
                out.push(b' ');
                i += 1;
            }
            b'%' if i + 2 < bytes.len() => {
                let h = hex(bytes[i + 1]).ok_or(())?;
                let l = hex(bytes[i + 2]).ok_or(())?;
                out.push((h << 4) | l);
                i += 3;
            }
            b'%' => return Err(()),
            c => {
                out.push(c);
                i += 1;
            }
        }
    }
    String::from_utf8(out).map_err(|_| ())
}

fn hex(b: u8) -> Option<u8> {
    match b {
        b'0'..=b'9' => Some(b - b'0'),
        b'a'..=b'f' => Some(b - b'a' + 10),
        b'A'..=b'F' => Some(b - b'A' + 10),
        _ => None,
    }
}

fn java_round_f64(a: f64) -> i64 {
    (a + 0.5).floor() as i64
}

fn fail_comment() -> Vec<String> {
    vec!["0".into(), "0".into(), "0".into(), "0".into(), "".into()]
}

/// Port of `ready`.
pub fn ready(app_id: String, secret: String) -> Result<bool, String> {
    Ok(reason(app_id, secret)?.is_none())
}

/// Port of `reason`. Java `null` → `None`.
pub fn reason(app_id: String, secret: String) -> Result<Option<String>, String> {
    let id = app_id.trim();
    let sec = secret.trim();
    if id.is_empty() || sec.is_empty() {
        return Ok(Some(
            "弹幕还没有配置。请到「我的」里填写自己申请的 AppId 和 AppSecret。".into(),
        ));
    }
    if id.eq_ignore_ascii_case(BLOCKED_APP) {
        return Ok(Some(
            "这个 AppId 不能使用。请到弹弹play开放平台申请自己的应用。".into(),
        ));
    }
    Ok(None)
}

/// Port of `signature`.
pub fn signature(
    app_id: String,
    timestamp: i64,
    path: String,
    secret: String,
) -> Result<String, String> {
    let data = format!(
        "{}{}{}{}",
        app_id.trim(),
        timestamp,
        path_only(path)?,
        secret.trim()
    );
    let hash = Sha256::digest(data.as_bytes());
    Ok(B64.encode(hash))
}

/// Port of `pathOnly`.
pub fn path_only(path: String) -> Result<String, String> {
    if path.is_empty() {
        return Ok("/".into());
    }
    let q = path.find('?').unwrap_or(path.len());
    let mut bare = path[..q].to_string();
    if !bare.starts_with('/') {
        bare = format!("/{bare}");
    }
    Ok(bare.to_lowercase())
}

/// Port of `url`.
pub fn url(raw: String) -> Result<String, String> {
    Ok(java_url_enc(&raw))
}

/// Port of `searchQuery`.
pub fn search_query(anime: String, episode: i64) -> Result<String, String> {
    let mut s = format!("{HOST_SEARCH}?anime={}", java_url_enc(&anime));
    if episode > 0 {
        s.push_str(&format!("&episode={episode}"));
    }
    Ok(s)
}

/// Port of `animeQuery`.
pub fn anime_query(anime_id: i64) -> Result<String, String> {
    Ok(format!("{ANIME}{anime_id}"))
}

/// Port of `commentQuery`.
pub fn comment_query(episode_id: i64) -> Result<String, String> {
    Ok(format!(
        "{COMMENT}{episode_id}?withRelated=true&chConvert=1"
    ))
}

/// Port of `comment`.
pub fn comment(p: String, text: String, shift_ms: i64) -> Result<Vec<String>, String> {
    if text.trim().is_empty() {
        return Ok(fail_comment());
    }
    let parts: Vec<&str> = p.split(',').collect();
    if parts.len() < 3 {
        return Ok(fail_comment());
    }
    let sec: f64 = match parts[0].trim().parse() {
        Ok(v) => v,
        Err(_) => return Ok(fail_comment()),
    };
    let mode: i32 = match parts[1].trim().parse() {
        Ok(v) => v,
        Err(_) => return Ok(fail_comment()),
    };
    let color: i64 = match parts[2].trim().parse() {
        Ok(v) => v,
        Err(_) => return Ok(fail_comment()),
    };
    if !(0.0..=(24.0 * 3600.0)).contains(&sec) {
        return Ok(fail_comment());
    }
    let kind = if mode == 4 {
        4
    } else if mode == 5 {
        5
    } else {
        1
    };
    let mut rgb = (color & 0xffffff) as i32;
    if rgb == 0 {
        rgb = 0xffffff;
    }
    let time_ms = java_round_f64(sec * 1000.0).wrapping_add(shift_ms);
    Ok(vec![
        "1".into(),
        time_ms.to_string(),
        kind.to_string(),
        (0xff000000u32 as i32 | rgb).to_string(),
        text.trim().to_string(),
    ])
}

/// Port of `fileName`.
pub fn file_name(url: String, title: String) -> Result<String, String> {
    let mut path = url;
    let q = path.find('?').unwrap_or(path.len());
    path.truncate(q);
    let slash = path.rfind('/').unwrap_or(usize::MAX);
    let mut name = if slash == usize::MAX {
        path
    } else {
        path[slash + 1..].to_string()
    };
    if let Ok(decoded) = url_decode(&name) {
        name = decoded;
    }
    let utf16_len = name.encode_utf16().count();
    if name.is_empty() || utf16_len > 180 || !name.contains('.') {
        let t = if title.trim().is_empty() {
            "video"
        } else {
            title.trim()
        };
        return Ok(format!("{t}.mp4"));
    }
    Ok(name)
}

/// Port of `failure`.
pub fn failure(
    error_message: String,
    error: String,
    success: bool,
    status: i64,
) -> Result<String, String> {
    let m = if error_message.is_empty() {
        error
    } else {
        error_message
    };
    if !m.is_empty() && !success {
        return Ok(m);
    }
    if status == 401 || status == 403 {
        return Ok("弹幕接口拒绝了这次请求，请核对 AppId、AppSecret 和手机时间。".into());
    }
    if status >= 400 {
        return Ok(format!("弹幕接口返回错误（HTTP {status}）"));
    }
    Ok("没有匹配到弹幕。".into())
}

//! The Rust port of `portables/emby-health-text/com/guocheng/mediapocket/embyhealthtext/`.

#![forbid(unsafe_code)]

/// Port of `httpReason` (`portables/emby-health-text/com/guocheng/mediapocket/embyhealthtext/EmbyHealthTextRules.java:12`).
pub fn http_reason(code: i64) -> Result<String, String> {
    let tail = if code == 401 {
        "：登录已失效，请重新登录"
    } else if code == 403 {
        "：服务器拒绝访问，请检查账号权限"
    } else if code == 404 {
        "：接口或影片不存在"
    } else if code == 409 {
        "：服务器存在播放会话限制"
    } else if code >= 500 {
        "：服务器暂时出错"
    } else {
        "：请求未成功"
    };
    Ok(format!("HTTP {code}{tail}"))
}

/// Port of `stateName` (`portables/emby-health-text/com/guocheng/mediapocket/embyhealthtext/EmbyHealthTextRules.java:22`).
/// RUNNING=1, PASS=2, FAIL=3, SKIP=4; anything else (including WAIT=0) reads as 等待.
pub fn state_name(s: i64) -> Result<String, String> {
    Ok(match s {
        1 => "检查中",
        2 => "通过",
        3 => "未通过",
        4 => "未检查",
        _ => "等待",
    }
    .to_string())
}

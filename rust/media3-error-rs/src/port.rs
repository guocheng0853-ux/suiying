//! The Rust port of `portables/media3-error/com/guocheng/mediapocket/media3error/`.

#![forbid(unsafe_code)]

const SKIP_ERROR: i32 = 2008;
const SKIP_MESSAGE: &str =
    "服务器不支持从中间读取。拖到这里要先下载很大一段，已停止。请从头播放或换一条线路。";

/// Port of `message`.
pub fn message(code: i64, status: i64) -> Result<String, String> {
    let code = code as i32;
    let status = status as i32;
    if code == SKIP_ERROR {
        return Ok(SKIP_MESSAGE.into());
    }
    if code == 2004 {
        let http = if status > 0 {
            format!("（HTTP {status}）")
        } else {
            String::new()
        };
        if status == 401 || status == 403 {
            return Ok(format!(
                "服务器拒绝访问{http}。请返回影片详情重新获取播放地址；这还不是解码失败。"
            ));
        }
        if status == 404 || status == 410 {
            return Ok(format!(
                "播放地址已失效或文件不存在{http}。请重新打开影片或选择其他版本。"
            ));
        }
        if status == 416 {
            return Ok(format!(
                "服务器不接受当前续播位置{http}。请从头播放后再试。"
            ));
        }
        return Ok(format!(
            "服务器返回了异常响应{http}。视频尚未正常读取，请重试或换个片源。"
        ));
    }
    if (2000..3000).contains(&code) {
        return Ok(format!(
            "无法读取片源（错误 {code}）。请检查连接或重新获取播放地址；这不代表设备不支持杜比解码。"
        ));
    }
    if (3000..4000).contains(&code) {
        return Ok(format!(
            "无法解析这个视频文件（错误 {code}）。可以尝试其他版本或服务器转码。"
        ));
    }
    Ok(format!(
        "内置播放器无法播放这个视频（错误 {code}）。可以尝试其他版本、服务器转码或外部播放器。"
    ))
}

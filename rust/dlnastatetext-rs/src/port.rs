//! The Rust port of `portables/dlna-state-text/com/guocheng/mediapocket/dlnastatetext/`.

#![forbid(unsafe_code)]

/// Port of `stateText`.
pub fn state_text(state: String) -> Result<String, String> {
    Ok(match state.as_str() {
        "PLAYING" => "电视报告：播放中".to_string(),
        "PAUSED_PLAYBACK" => "电视报告：已暂停".to_string(),
        "STOPPED" => "电视报告：已停止；若未出画面，请尝试其他片源或格式".to_string(),
        "TRANSITIONING" => "电视报告：正在准备播放".to_string(),
        "NO_MEDIA_PRESENT" => "电视报告：未载入媒体".to_string(),
        _ => format!(
            "电视返回状态：{}",
            if state.is_empty() {
                "未知"
            } else {
                state.as_str()
            }
        ),
    })
}

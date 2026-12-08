//! The Rust port of `portables/player-noise/com/guocheng/mediapocket/playernoise/`.

#![forbid(unsafe_code)]

/// Port of `noiseText` (`portables/player-noise/com/guocheng/mediapocket/playernoise/PlayerNoiseRules.java:7`).
/// Java `String.contains` is a plain UTF-16 substring test; the needles are BMP text, so a UTF-8
/// substring test on the same text gives the same answer.
pub fn noise_text(blob: String) -> Result<bool, String> {
    const NEEDLES: [&str; 10] = [
        "播放源",
        "准备连接",
        "缓冲",
        "视频轨",
        "窗口",
        "正在播放",
        "HTTP",
        "硬件",
        "本源还等",
        "总尝试",
    ];
    Ok(NEEDLES.iter().any(|needle| blob.contains(needle)))
}

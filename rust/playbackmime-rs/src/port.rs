//! The Rust port of `portables/playback-mime/com/guocheng/mediapocket/playbackmime/`.

#![forbid(unsafe_code)]

/// Port of `mime`.
pub fn mime(codec: String) -> Result<String, String> {
    // Java String.toLowerCase(Locale.ROOT): Unicode case mapping.
    let c: String = codec.chars().flat_map(|ch| ch.to_lowercase()).collect();
    Ok(match c.as_str() {
        "ac3" => "audio/ac3",
        "eac3" => "audio/eac3",
        "truehd" => "audio/true-hd",
        "dts" => "audio/vnd.dts",
        "dtshd" => "audio/vnd.dts.hd",
        "aac" => "audio/mp4a-latm",
        "flac" => "audio/flac",
        "opus" => "audio/opus",
        "mp3" => "audio/mpeg",
        _ => "",
    }
    .to_string())
}

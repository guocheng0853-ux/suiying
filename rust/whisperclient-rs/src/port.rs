//! The Rust port of `portables/whisper-client/com/guocheng/mediapocket/whisperclient/`.

#![forbid(unsafe_code)]

/// Java `String.trim()`: drops leading and trailing code units `<= U+0020` (not Unicode space).
fn java_trim(s: &str) -> &str {
    s.trim_matches(|c: char| c <= '\u{20}')
}

/// Port of `trim`: the base URL without surrounding whitespace and trailing `/` characters.
pub fn trim(base: String) -> Result<String, String> {
    Ok(java_trim(&base).trim_end_matches('/').to_string())
}

/// Port of `jobUrl`.
pub fn job_url(base: String) -> Result<String, String> {
    Ok(format!("{}/job", trim(base)?))
}

/// Port of `srtUrl`. A null `id` concatenates as `"null"`; the Java shell maps that before JNI.
pub fn srt_url(base: String, id: String) -> Result<String, String> {
    Ok(format!("{}/srt/{}", trim(base)?, id))
}

/// Port of `statusLabel`. A null `status` answers `""`; the Java shell maps that before JNI.
pub fn status_label(status: String) -> Result<String, String> {
    Ok(match status.as_str() {
        "queued" => "排队中",
        "downloading" => "云端下载视频",
        "transcribing" => "语音识别中",
        "done" => "完成",
        "failed" => "失败",
        _ => return Ok(status),
    }
    .to_string())
}

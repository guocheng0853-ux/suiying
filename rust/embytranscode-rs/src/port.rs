#![forbid(unsafe_code)]

fn java_url_encode(s: &str) -> String {
    let mut out = String::with_capacity(s.len() * 3);
    for &b in s.as_bytes() {
        match b {
            b'A'..=b'Z' | b'a'..=b'z' | b'0'..=b'9' | b'-' | b'_' | b'.' | b'*' => {
                out.push(b as char);
            }
            b' ' => out.push('+'),
            _ => {
                use std::fmt::Write as _;
                let _ = write!(out, "%{b:02X}");
            }
        }
    }
    out
}

pub fn transcode_query(
    item_id: String,
    media_source_id: String,
    play_session_id: String,
    device_id: String,
    now_ms: i64,
) -> Result<String, String> {
    let mut q = String::from("/Videos/");
    q.push_str(&java_url_encode(&item_id));
    q.push_str("/master.m3u8?VideoCodec=h264&AudioCodec=aac&MaxStreamingBitrate=20000000&VideoBitrate=18000000&AudioBitrate=192000&MaxWidth=1920&TranscodingMaxAudioChannels=2&SegmentContainer=ts&MinSegments=1&BreakOnNonKeyFrames=True&SubtitleMethod=External");
    if !media_source_id.is_empty() {
        q.push_str("&MediaSourceId=");
        q.push_str(&java_url_encode(&media_source_id));
    }
    let play = if play_session_id.is_empty() {
        format!("suiying-{now_ms}")
    } else {
        format!("{play_session_id}-tc")
    };
    q.push_str("&PlaySessionId=");
    q.push_str(&java_url_encode(&play));
    if !device_id.is_empty() {
        q.push_str("&DeviceId=");
        q.push_str(&java_url_encode(&device_id));
    }
    Ok(q)
}

//! The Rust port of `portables/playback-backend/com/guocheng/mediapocket/playbackbackend/`.

#![forbid(unsafe_code)]

const AUDIO_NOT_PLAYING: i64 = 804;
const AUDIO_IDLE_MS: i64 = 2000;
const MEDIA_PLAYER_TYPE: i64 = 2;
const AUDIO_SWITCH_ATTEMPTS: i64 = 3;

pub fn audio_not_playing() -> Result<i64, String> {
    Ok(AUDIO_NOT_PLAYING)
}

pub fn audio_idle_ms() -> Result<i64, String> {
    Ok(AUDIO_IDLE_MS)
}

pub fn media_player_type() -> Result<i64, String> {
    Ok(MEDIA_PLAYER_TYPE)
}

pub fn audio_switch_attempts() -> Result<i64, String> {
    Ok(AUDIO_SWITCH_ATTEMPTS)
}

pub fn software_audio(
    direct: bool,
    risky_video: bool,
    already_vlc: bool,
    known_codec: bool,
    supported: bool,
) -> Result<bool, String> {
    Ok(direct && !risky_video && !already_vlc && known_codec && !supported)
}

pub fn transcode_only(transcode_first: bool, dolby: String) -> Result<bool, String> {
    Ok(transcode_first && (dolby == "p5" || dolby == "dv"))
}

pub fn prefer_vlc(requested: bool, default_vlc: bool) -> Result<bool, String> {
    Ok(requested || default_vlc)
}

pub fn file_name(url: String) -> Result<String, String> {
    if url.is_empty() {
        return Ok(String::new());
    }
    let mut path = url;
    if let Some(q) = path.find('?') {
        path.truncate(q);
    }
    let slash = path.rfind('/').unwrap_or(usize::MAX);
    if slash != usize::MAX && slash + 1 < path.len() {
        path = path[slash + 1..].to_string();
    }
    Ok(url_decode(&path).unwrap_or(path))
}

pub fn audio_hint(
    stream_text: String,
    magnet_name: String,
    url: String,
    title: String,
) -> Result<String, String> {
    Ok(format!(
        "{} {} {} {}",
        stream_text,
        magnet_name,
        file_name(url)?,
        title
    )
    .replace('\n', " ")
    .trim()
    .to_string())
}

pub fn mime_for_label(label: String) -> Result<String, String> {
    Ok(match label.as_str() {
        "DD+" => "audio/eac3".into(),
        "AC3" => "audio/ac3".into(),
        "TrueHD" => "audio/true-hd".into(),
        "DTS" => "audio/vnd.dts".into(),
        "DTS-HD" => "audio/vnd.dts.hd".into(),
        _ => String::new(),
    })
}

pub fn device_supports(label: String, hint: String, types: Vec<String>) -> Result<bool, String> {
    if label.is_empty() {
        return Ok(false);
    }
    if label == "Atmos" {
        let u = hint.to_uppercase();
        let truehd = u.contains("TRUEHD");
        let eac3 =
            u.contains("EAC3") || u.contains("E-AC") || u.contains("DDP") || u.contains("DD+");
        if truehd && !eac3 {
            return Ok(contains(&types, "audio/true-hd"));
        }
        if eac3 && !truehd {
            return Ok(contains(&types, "audio/eac3") || contains(&types, "audio/eac3-joc"));
        }
        return Ok(contains(&types, "audio/true-hd")
            || contains(&types, "audio/eac3")
            || contains(&types, "audio/eac3-joc"));
    }
    let mime = mime_for_label(label)?;
    Ok(!mime.is_empty() && contains(&types, &mime))
}

pub fn cinema_mime(mime: String) -> Result<bool, String> {
    Ok(matches!(
        mime.to_ascii_lowercase().as_str(),
        "audio/ac3"
            | "audio/eac3"
            | "audio/eac3-joc"
            | "audio/true-hd"
            | "audio/vnd.dts"
            | "audio/vnd.dts.hd"
            | "audio/vnd.dts.uhd"
    ))
}

pub fn name_audio_fallback(
    risky_video: bool,
    already_vlc: bool,
    label: String,
    hint: String,
    codecs: Vec<String>,
) -> Result<bool, String> {
    let known = label == "Atmos" || !mime_for_label(label.clone())?.is_empty();
    software_audio(
        true,
        risky_video,
        already_vlc,
        known,
        device_supports(label, hint, codecs)?,
    )
}

pub fn counts_as_own_media_player(
    uid_known: bool,
    config_uid: i64,
    app_uid: i64,
    type_known: bool,
    player_type: i64,
) -> Result<bool, String> {
    Ok(uid_known && config_uid == app_uid && type_known && player_type == MEDIA_PLAYER_TYPE)
}

pub fn idle_from_own_players(own_seen: i64, own_started: i64) -> Result<bool, String> {
    Ok(own_seen > 0 && own_started == 0)
}

pub fn audio_switch_settled(vlc_confirmed: bool, attempts: i64) -> Result<bool, String> {
    Ok(vlc_confirmed || attempts >= AUDIO_SWITCH_ATTEMPTS)
}

pub fn runtime_audio_fallback(
    system_player: bool,
    risky_video: bool,
    already_vlc: bool,
    playing: bool,
    rendered: bool,
    since_render_ms: i64,
    info_what: i64,
    track_info_known: bool,
    audio_count: i64,
    selection_known: bool,
    selected_playable: bool,
    selected_unsupported: bool,
    any_playable: bool,
    any_unsupported: bool,
    saw_idle_media_player: bool,
    music_volume: i64,
    cinema_hint: bool,
) -> Result<bool, String> {
    if !system_player || risky_video || already_vlc || music_volume <= 0 {
        return Ok(false);
    }
    if selection_known && selected_playable {
        return Ok(false);
    }
    if track_info_known && audio_count == 0 {
        return Ok(false);
    }
    let ready = playing && rendered;
    if info_what == AUDIO_NOT_PLAYING && (playing || rendered) && !any_playable {
        return Ok(true);
    }
    if !ready {
        return Ok(false);
    }
    if selection_known && selected_unsupported {
        return Ok(true);
    }
    if any_unsupported && !any_playable {
        return Ok(true);
    }
    Ok(saw_idle_media_player
        && cinema_hint
        && since_render_ms >= AUDIO_IDLE_MS
        && (!track_info_known || audio_count > 0)
        && !any_playable)
}

fn contains(types: &[String], mime: &str) -> bool {
    types.iter().any(|t| t == mime)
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

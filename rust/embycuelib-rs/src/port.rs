//! The Rust port of `portables/emby-cue-lib/com/guocheng/mediapocket/embycuelib/`.

#![forbid(unsafe_code)]

/// Port of `hidden`.
pub fn hidden(ids: Option<Vec<String>>, library_id: Option<String>) -> Result<bool, String> {
    let Some(library_id) = library_id else {
        return Ok(false);
    };
    let Some(ids) = ids else {
        return Ok(false);
    };
    Ok(ids.iter().any(|id| id == &library_id))
}

/// Port of `toggleHidden`.
pub fn toggle_hidden(
    hidden: Option<Vec<String>>,
    library_id: Option<String>,
) -> Result<Vec<String>, String> {
    let mut out: Vec<String> = Vec::new();
    let mut found = false;
    if let Some(hidden) = hidden {
        for id in hidden {
            if id.is_empty() {
                continue;
            }
            if library_id.as_ref() == Some(&id) {
                found = true;
            } else {
                out.push(id);
            }
        }
    }
    if !found {
        if let Some(library_id) = library_id {
            if !library_id.is_empty() {
                out.push(library_id);
            }
        }
    }
    Ok(out)
}

/// Port of `backupLines`.
pub fn backup_lines(text: Option<String>) -> Result<Vec<String>, String> {
    let Some(text) = text else {
        return Ok(Vec::new());
    };
    let mut out: Vec<String> = Vec::new();
    for line in text.split('\n') {
        let line = line.strip_suffix('\r').unwrap_or(line);
        let s = line.trim();
        if !s.is_empty() {
            out.push(s.to_string());
        }
    }
    Ok(out)
}

/// Port of `retryable`.
pub fn retryable(root_class: Option<String>, message: Option<String>) -> Result<bool, String> {
    let root_class = root_class.unwrap_or_default();
    let message = message.unwrap_or_default();
    if matches!(
        root_class.as_str(),
        "SocketTimeoutException"
            | "UnknownHostException"
            | "ConnectException"
            | "SSLException"
            | "SSLHandshakeException"
            | "SSLPeerUnverifiedException"
    ) {
        return Ok(true);
    }
    Ok(message.starts_with("HTTP 5")
        || message.contains("没有可播放")
        || message.contains("没有返回播放信息")
        || message.contains("没有返回可播放"))
}

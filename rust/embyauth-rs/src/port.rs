//! The Rust port of `portables/emby-auth/com/guocheng/mediapocket/embyauth/`.

#![forbid(unsafe_code)]

const CLIENT: &str = "MediaPocket";
const OFFICIAL_CLIENT: &str = "Emby";
const CLIENT_ERROR: &str = "EMBY_CLIENT ";

fn clean(v: &str) -> String {
    v.replace('"', "")
        .replace('\r', "")
        .replace('\n', "")
        .replace(',', "")
        .trim()
        .to_string()
}

fn ascii_lower(s: &str) -> String {
    s.chars()
        .map(|c| {
            if c.is_ascii_uppercase() {
                char::from((c as u8) + 32)
            } else {
                c
            }
        })
        .collect()
}

fn client_rejected(code: i64, body: &str) -> bool {
    if code != 403 {
        return false;
    }
    let text = body.trim();
    if text.is_empty() || text.starts_with('{') || text.starts_with('[') {
        return false;
    }
    text.contains("客户端") || ascii_lower(text).contains("client")
}

fn next_client(current: &str) -> String {
    let mut name = clean(current);
    if name.is_empty() {
        name = CLIENT.to_string();
    }
    if name == OFFICIAL_CLIENT {
        String::new()
    } else {
        OFFICIAL_CLIENT.to_string()
    }
}

fn result(client: String, retry: bool, error: Option<String>) -> Vec<String> {
    vec![
        client,
        if retry { "1".into() } else { "0".into() },
        error.unwrap_or_default(),
    ]
}

/// Port of `authAttempt`.
pub fn auth_attempt(
    client: String,
    code: i64,
    body: String,
    already_retried: bool,
) -> Result<Vec<String>, String> {
    let mut name = clean(&client);
    if name.is_empty() {
        name = CLIENT.to_string();
    }
    if (200..300).contains(&code) {
        return Ok(result(name, false, None));
    }
    if code == 401 {
        return Ok(result(name, false, Some("HTTP 401".into())));
    }
    if !already_retried && client_rejected(code, &body) {
        let next = next_client(&name);
        if !next.is_empty() {
            return Ok(result(next, true, None));
        }
    }
    if client_rejected(code, &body) {
        return Ok(result(
            name,
            false,
            Some(format!("{CLIENT_ERROR}{body}")),
        ));
    }
    Ok(result(name, false, Some(format!("HTTP {code}"))))
}

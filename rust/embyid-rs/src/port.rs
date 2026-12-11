//! The Rust port of `portables/emby-id/com/guocheng/mediapocket/embyid/`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

/// Port of `watchId` (`portables/emby-id/com/guocheng/mediapocket/embyid/EmbyIdRules.java:10`).
pub fn watch_id(server_id: String, item_id: String) -> Result<String, String> {
    Ok(format!("emby:{server_id}:{item_id}"))
}

/// Java `String.split(regex)` (limit 0): trailing empty strings are discarded.
fn java_split_colon(id: &str) -> Vec<&str> {
    let mut parts: Vec<&str> = id.split(':').collect();
    while parts.last() == Some(&"") {
        parts.pop();
    }
    parts
}

/// Port of `isEmbyId` (`portables/emby-id/com/guocheng/mediapocket/embyid/EmbyIdRules.java:15`).
pub fn is_emby_id(id: String) -> Result<bool, String> {
    Ok(id.starts_with("emby:") && java_split_colon(&id).len() >= 3)
}

/// Port of `itemOf` (`portables/emby-id/com/guocheng/mediapocket/embyid/EmbyIdRules.java:19`).
pub fn item_of(watch_id: String) -> Result<String, String> {
    if !is_emby_id(watch_id.clone())? {
        return Ok(String::new());
    }
    // Java split(":", 3) keeps at most 3 parts (remainder in last).
    let mut iter = watch_id.splitn(3, ':');
    let _ = iter.next();
    let _ = iter.next();
    Ok(iter.next().unwrap_or("").to_string())
}

/// Port of `serverOf` (`portables/emby-id/com/guocheng/mediapocket/embyid/EmbyIdRules.java:25`).
pub fn server_of(watch_id: String) -> Result<String, String> {
    if !is_emby_id(watch_id.clone())? {
        return Ok(String::new());
    }
    let mut iter = watch_id.splitn(3, ':');
    let _ = iter.next();
    Ok(iter.next().unwrap_or("").to_string())
}

/// Port of `isEmbyHistory` (`portables/emby-id/com/guocheng/mediapocket/embyid/EmbyIdRules.java:35`).
pub fn is_emby_history(has_emby_server: bool, id: String) -> Result<bool, String> {
    Ok(has_emby_server || is_emby_id(id)?)
}

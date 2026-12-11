//! The Rust port of `portables/trans-lite/com/guocheng/mediapocket/translite/`.
#![forbid(unsafe_code)]

include!(concat!(env!("OUT_DIR"), "/s2t_map.rs"));
include!(concat!(env!("OUT_DIR"), "/t2s_map.rs"));

/// Port of `s2t` (简体转繁体).
pub fn s2t(text: String) -> Result<String, String> {
    let mut result = String::with_capacity(text.len());
    for ch in text.chars() {
        let s = ch.to_string();
        result.push_str(S2T_MAP.get(&s).copied().unwrap_or(&s));
    }
    Ok(result)
}

/// Port of `t2s` (繁体转简体).
pub fn t2s(text: String) -> Result<String, String> {
    let mut result = String::with_capacity(text.len());
    for ch in text.chars() {
        let s = ch.to_string();
        result.push_str(T2S_MAP.get(&s).copied().unwrap_or(&s));
    }
    Ok(result)
}

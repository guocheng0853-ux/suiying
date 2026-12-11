//! The Rust port of `portables/emby-subtitle-label/com/guocheng/mediapocket/embysubtitlelabel/`.

#![forbid(unsafe_code)]

/// Port of `subtitleLabel`.
pub fn subtitle_label(seed: String, external: bool) -> Result<String, String> {
    let name = if seed.is_empty() {
        if external {
            "外挂字幕".to_string()
        } else {
            "内嵌字幕".to_string()
        }
    } else {
        seed
    };
    Ok(if external {
        format!("{name} · 外挂")
    } else {
        format!("{name} · 内嵌")
    })
}

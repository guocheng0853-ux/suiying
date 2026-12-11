#![forbid(unsafe_code)]

pub fn audio_label(
    display_title: String,
    language: String,
    channels: i64,
    codec: String,
) -> Result<String, String> {
    let mut label = if !display_title.is_empty() {
        display_title
    } else if !language.is_empty() {
        language
    } else {
        "音轨".into()
    };
    if channels > 0 {
        label = format!("{label} · {channels}声道");
    }
    if !codec.is_empty() {
        // Java String.toUpperCase(Locale.ROOT): Unicode case mapping (ß→SS, ü→Ü).
        let upper: String = codec.chars().flat_map(|c| c.to_uppercase()).collect();
        label = format!("{label} · {upper}");
    }
    Ok(label)
}

//! The Rust port of `portables/emby-version-label/com/guocheng/mediapocket/embyversionlabel/`.

#![forbid(unsafe_code)]

/// Port of `fileName`.
pub fn file_name(path: String) -> Result<String, String> {
    if path.is_empty() {
        return Ok(String::new());
    }
    let slash = path
        .rfind('/')
        .into_iter()
        .chain(path.rfind('\\'))
        .max()
        .map(|i| i as isize)
        .unwrap_or(-1);
    let n = if slash >= 0 {
        &path[(slash as usize) + 1..]
    } else {
        path.as_str()
    };
    let q = n.find('?').unwrap_or(n.len());
    Ok(n[..q].to_string())
}

/// Port of `versionLabel`.
pub fn version_label(
    name: String,
    path: String,
    container: String,
    ordinal: i64,
    dolby_tag: String,
) -> Result<String, String> {
    let mut n = if !name.is_empty() {
        name
    } else {
        file_name(path)?
    };
    if n.is_empty() {
        n = format!("版本 {}", ordinal.wrapping_add(1));
    }
    let base = if container.is_empty() {
        n
    } else {
        // Java String.toUpperCase(Locale.ROOT)
        let upper: String = container.chars().flat_map(|c| c.to_uppercase()).collect();
        format!("{n} · {upper}")
    };
    Ok(format!("{base}{dolby_tag}"))
}

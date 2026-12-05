//! The Rust port of `portables/emby-resume/com/guocheng/mediapocket/embyresume/`.

#![forbid(unsafe_code)]

/// Port of `keep`.
/// Java: `replace && current != null && !current.isEmpty() && current.equals(requested) ? position : -1`
pub fn keep(
    replace: bool,
    current: Option<String>,
    requested: Option<String>,
    position: i64,
) -> Result<i64, String> {
    let position = position as i32;
    let ok = replace && current.as_ref().is_some_and(|c| !c.is_empty()) && current == requested;
    Ok(if ok { i64::from(position) } else { -1 })
}

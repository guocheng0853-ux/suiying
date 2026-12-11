//! The Rust port of `portables/subtitle-store/com/guocheng/mediapocket/subtitlestore/`.

#![forbid(unsafe_code)]

/// Port of `isLocal`.
pub fn is_local(path: String) -> Result<bool, String> {
    Ok(path.starts_with('/') || path.starts_with("file:"))
}

/// Port of `choiceKey`.
pub fn choice_key(id: String) -> Result<String, String> {
    Ok(format!("subtitle.choice:{id}"))
}

/// Port of `filePath`.
pub fn file_path(path: String) -> Result<String, String> {
    if path.starts_with("file://") {
        Ok(path[7..].to_string())
    } else if path.starts_with("file:") {
        Ok(path[5..].to_string())
    } else {
        Ok(path)
    }
}

/// Port of `stripFileUri`.
pub fn strip_file_uri(path: String) -> Result<String, String> {
    Ok(path.replace("file://", ""))
}

/// Port of `stripFileSlash`.
pub fn strip_file_slash(path: String) -> Result<String, String> {
    Ok(path.replace("file:/", ""))
}

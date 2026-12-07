//! The Rust port of `portables/emby-cue-home/com/guocheng/mediapocket/embycuehome/`.

#![forbid(unsafe_code)]

fn lower_root(s: &str) -> String {
    s.to_lowercase()
}

/// Port of `sectionKey`.
pub fn section_key(
    type_is_number: bool,
    type_num: i64,
    r#type: String,
    section: String,
    name: String,
    id: String,
) -> Result<String, String> {
    let raw = lower_root(&format!("{type} {section} {name} {id}"));
    if type_is_number {
        return Ok(match type_num {
            4 => "resume".into(),
            7 => "latest".into(),
            1 | 2 => "libraries".into(),
            _ => String::new(),
        });
    }
    if raw.contains("nextup") || raw.contains("next up") || raw.contains("下一集") {
        return Ok("nextup".into());
    }
    if raw.contains("latest") || raw.contains("最新") {
        return Ok("latest".into());
    }
    if raw.contains("resume") || raw.contains("continue") || raw.contains("继续") {
        return Ok("resume".into());
    }
    if raw.contains("library") || raw.contains("媒体库") {
        return Ok("libraries".into());
    }
    Ok(String::new())
}

/// Port of `homeOrder`. Callers skip null keys before calling.
pub fn home_order(keys: Vec<String>) -> Result<Vec<String>, String> {
    let mut out: Vec<String> = Vec::new();
    for key in keys {
        if key.is_empty() || out.iter().any(|k| k == &key) {
            continue;
        }
        out.push(key);
    }
    if out.is_empty() {
        return Ok(vec!["resume".into(), "nextup".into(), "latest".into()]);
    }
    Ok(out)
}

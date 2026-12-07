#![forbid(unsafe_code)]

pub fn without_resume(
    resume_ids: Vec<String>,
    next_ids: Vec<String>,
) -> Result<Vec<String>, String> {
    let mut seen = std::collections::HashSet::new();
    for id in &resume_ids {
        if !id.is_empty() {
            seen.insert(id.clone());
        }
    }
    let mut out = Vec::new();
    for id in next_ids {
        if id.is_empty() || seen.contains(&id) {
            continue;
        }
        out.push(id);
    }
    Ok(out)
}

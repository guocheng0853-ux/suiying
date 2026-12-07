#![forbid(unsafe_code)]

pub fn pick_hero_ids(
    resume_ids: Vec<String>,
    resume_has_backdrop: Vec<bool>,
    latest_ids: Vec<String>,
    latest_has_backdrop: Vec<bool>,
) -> Result<Vec<String>, String> {
    let mut out: Vec<String> = Vec::new();
    let mut seen = std::collections::HashSet::new();
    take(
        &mut out,
        &mut seen,
        &resume_ids,
        &resume_has_backdrop,
        true,
    );
    take(
        &mut out,
        &mut seen,
        &latest_ids,
        &latest_has_backdrop,
        true,
    );
    if out.len() < 3 {
        take(
            &mut out,
            &mut seen,
            &resume_ids,
            &resume_has_backdrop,
            false,
        );
        take(
            &mut out,
            &mut seen,
            &latest_ids,
            &latest_has_backdrop,
            false,
        );
    }
    Ok(out)
}

fn take(
    out: &mut Vec<String>,
    seen: &mut std::collections::HashSet<String>,
    ids: &[String],
    has_backdrop: &[bool],
    need_backdrop: bool,
) {
    for (i, id) in ids.iter().enumerate() {
        if out.len() >= 5 {
            break;
        }
        if id.is_empty() || seen.contains(id) {
            continue;
        }
        let bd = has_backdrop.get(i).copied().unwrap_or(false);
        if need_backdrop && !bd {
            continue;
        }
        seen.insert(id.clone());
        out.push(id.clone());
    }
}

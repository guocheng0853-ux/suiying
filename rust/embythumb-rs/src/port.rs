#![forbid(unsafe_code)]

pub fn thumbnail_ticks(has_position: Vec<bool>, ticks: Vec<i64>) -> Result<Vec<i64>, String> {
    let n = has_position.len().min(ticks.len());
    let mut out = Vec::new();
    for i in 0..n {
        if has_position[i] {
            out.push(ticks[i]);
        }
    }
    Ok(out)
}

pub fn thumbnail_tags(has_position: Vec<bool>, tags: Vec<String>) -> Result<Vec<String>, String> {
    let n = has_position.len().min(tags.len());
    let mut out = Vec::new();
    for i in 0..n {
        if has_position[i] {
            out.push(tags[i].clone());
        }
    }
    Ok(out)
}

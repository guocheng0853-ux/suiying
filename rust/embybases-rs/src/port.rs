#![forbid(unsafe_code)]

pub fn merge(normalized: Vec<String>) -> Result<Vec<String>, String> {
    let mut out: Vec<String> = Vec::new();
    for base in normalized {
        if base.is_empty() {
            continue;
        }
        if out.iter().any(|have| have.eq_ignore_ascii_case(&base)) {
            continue;
        }
        out.push(base);
    }
    Ok(out)
}

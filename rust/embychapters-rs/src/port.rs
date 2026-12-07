#![forbid(unsafe_code)]

pub fn is_marker(marker: String) -> Result<bool, String> {
    Ok(marker.eq_ignore_ascii_case("IntroStart")
        || marker.eq_ignore_ascii_case("IntroEnd")
        || marker.eq_ignore_ascii_case("CreditsStart"))
}

pub fn keep_indices(
    markers: Vec<String>,
    names: Vec<String>,
    image_tags: Vec<String>,
) -> Result<Vec<i64>, String> {
    let mut out = Vec::new();
    for (i, marker) in markers.iter().enumerate() {
        if is_marker(marker.clone())? {
            continue;
        }
        let name = names.get(i).map(|s| s.as_str()).unwrap_or("");
        let tag = image_tags.get(i).map(|s| s.as_str()).unwrap_or("");
        if name.is_empty() && tag.is_empty() {
            continue;
        }
        out.push(i as i64);
    }
    Ok(out)
}

pub fn display_name(name: String, out_index: i64) -> Result<String, String> {
    if !name.is_empty() {
        return Ok(name);
    }
    // Java int overflow: Integer.MAX_VALUE + 1 == Integer.MIN_VALUE
    let n = (out_index as i32).wrapping_add(1);
    Ok(format!("章节 {n}"))
}

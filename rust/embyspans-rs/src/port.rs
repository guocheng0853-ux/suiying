#![forbid(unsafe_code)]

pub fn spans_from_markers(
    marker_types: Vec<String>,
    start_ms: Vec<i64>,
) -> Result<Vec<i64>, String> {
    let mut intro = -1_i64;
    let mut end = -1_i64;
    let mut credits = -1_i64;
    let n = marker_types.len().min(start_ms.len());
    for i in 0..n {
        let t = marker_types[i].as_str();
        let ms = start_ms[i];
        if eq_ignore_ascii_case(t, "IntroStart") && intro < 0 {
            intro = ms;
        } else if eq_ignore_ascii_case(t, "IntroEnd") && end < 0 {
            end = ms;
        } else if eq_ignore_ascii_case(t, "CreditsStart") && credits < 0 {
            credits = ms;
        }
    }
    Ok(vec![intro, end, credits])
}

fn eq_ignore_ascii_case(a: &str, b: &str) -> bool {
    a.eq_ignore_ascii_case(b)
}

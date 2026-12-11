//! Gson-independent string and container rules.

#![forbid(unsafe_code)]

pub fn is_empty(kind: i64, array_size: i64, text: String) -> Result<bool, String> {
    Ok(match kind {
        1 => array_size == 0,
        2 => text.bytes().all(|byte| byte <= b' '),
        _ => true,
    })
}

pub fn trim_bounds(text: String) -> Result<i64, String> {
    Ok(bounds(&text))
}

pub fn trim_batch(values: Vec<String>) -> Result<Vec<i64>, String> {
    Ok(values.iter().map(|value| bounds(value)).collect())
}

fn bounds(text: &str) -> i64 {
    // Every removed byte represents exactly one Java UTF-16 code unit.
    let start = text.bytes().take_while(|byte| *byte <= b' ').count();
    let end = text.as_bytes()[start..]
        .iter()
        .rev()
        .take_while(|byte| **byte <= b' ')
        .count();
    ((start as i64) << 32) | end as i64
}

pub fn list_mode(present: bool, object: bool) -> Result<i64, String> {
    Ok(match (present, object) {
        (false, _) => 0,
        (true, true) => 1,
        (true, false) => 2,
    })
}

pub fn object_mode(empty: bool, primitive: bool) -> Result<i64, String> {
    Ok(match (empty, primitive) {
        (true, _) => 0,
        (false, true) => 1,
        (false, false) => 2,
    })
}

#[cfg(test)]
mod tests {
    use super::bounds;

    #[test]
    fn trim_counts_only_java_trim_units() {
        assert_eq!(bounds("\0 😀\t"), (2 << 32) | 1);
        assert_eq!(bounds("\u{a0} "), 1);
        assert_eq!(bounds("\t\r\n"), 3 << 32);
    }
}

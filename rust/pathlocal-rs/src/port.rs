//! Local-file rules over observations from Java File.

#![forbid(unsafe_code)]

pub fn exists_non_empty(exists: bool, length: i64) -> Result<bool, String> {
    Ok(exists && length > 0)
}

pub fn strip_file_slash(path: String) -> Result<String, String> {
    Ok(path.replace("file:/", ""))
}

pub fn sort_compare(
    directory_before_file: bool,
    file_after_directory: bool,
    first: String,
    second: String,
) -> Result<i64, String> {
    if directory_before_file {
        return Ok(-1);
    }
    if file_after_directory {
        return Ok(1);
    }
    if !(first.is_ascii() && second.is_ascii()) {
        return Ok(i64::from(i32::MIN));
    }
    for (left, right) in first.bytes().zip(second.bytes()) {
        let difference =
            i64::from(left.to_ascii_lowercase()) - i64::from(right.to_ascii_lowercase());
        if difference != 0 {
            return Ok(difference);
        }
    }
    Ok(first.len() as i64 - second.len() as i64)
}

#[cfg(test)]
mod tests {
    use super::sort_compare;

    #[test]
    fn ascii_ties_and_unicode_fallback_match_java_boundaries() {
        assert_eq!(
            sort_compare(false, false, "A.srt".into(), "a.SRT".into()),
            Ok(0)
        );
        assert_eq!(sort_compare(true, false, "Z".into(), "a".into()), Ok(-1));
        assert_eq!(
            sort_compare(false, false, "İ".into(), "i".into()),
            Ok(i64::from(i32::MIN))
        );
    }
}

//! CatVod Path child names and Number storage routing.

#![forbid(unsafe_code)]

pub fn wall_name(index: i64) -> Result<String, String> {
    Ok(format!("wallpaper_{}", index as i32))
}

pub fn wall_cache_name() -> Result<String, String> {
    Ok("wallpaper_cache".into())
}

fn storage_kind(text: &str) -> i64 {
    i64::from(text.contains('.'))
}

pub fn number_is_float(text: String) -> Result<bool, String> {
    Ok(storage_kind(&text) == 1)
}

pub fn number_kind(text: String) -> Result<i64, String> {
    Ok(storage_kind(&text))
}

#[cfg(test)]
mod tests {
    use super::storage_kind;

    #[test]
    fn decimal_separator_preserves_original_number_routing() {
        assert_eq!(storage_kind("1E+30"), 0);
        assert_eq!(storage_kind("1.0E+30"), 1);
        assert_eq!(storage_kind("0,25"), 0);
    }
}

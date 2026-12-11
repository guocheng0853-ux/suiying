//! The Rust port of `portables/playback-match/com/guocheng/mediapocket/playbackmatch/`.

#![forbid(unsafe_code)]

use regex::Regex;

/// Port of `has`.
pub fn has(n: String, code: String) -> Result<bool, String> {
    // Java: Pattern.compile("(^|[^a-z])" + code + "([^a-z]|$)") — code interpolated raw.
    let pat = format!("(^|[^a-z]){code}([^a-z]|$)");
    let re = Regex::new(&pat).map_err(|e| {
        // Surface as PatternSyntaxException so typed callers can catch; message need not
        // byte-match Java (invalid-code fuzz cases are dropped from cases.jsonl).
        format!("PatternSyntaxException: {e}")
    })?;
    Ok(re.is_match(&n))
}

/// Port of `matches`.
pub fn matches(n: String, pref: String) -> Result<bool, String> {
    matches_pref(&n, &pref)
}

fn matches_pref(n: &str, pref: &str) -> Result<bool, String> {
    match pref {
        "zh" => Ok(!matches_pref(n, "yue")?
            && (n.contains("国语")
                || n.contains("普通话")
                || n.contains("mandarin")
                || n.contains("chinese")
                || n.contains("中文")
                || n.contains("华语")
                || has_lit(n, "chi")?
                || has_lit(n, "zho")?
                || has_lit(n, "cmn")?
                || has_lit(n, "zh")?)),
        "yue" => Ok(n.contains("粤") || n.contains("cantonese") || has_lit(n, "yue")?),
        "en" => Ok(n.contains("english")
            || n.contains("英")
            || has_lit(n, "eng")?
            || has_lit(n, "en")?),
        _ => Ok(false),
    }
}

fn has_lit(n: &str, code: &str) -> Result<bool, String> {
    has(n.to_string(), code.to_string())
}

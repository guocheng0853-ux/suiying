//! The Rust port of `portables/media-badge-title/com/guocheng/mediapocket/mediabadgetitle/`.

#![forbid(unsafe_code)]

pub fn chinese_sub(language: String, display_title: String, title: String) -> Result<bool, String> {
    let all = format!("{language} {display_title} {title}").to_lowercase();
    Ok(all.contains("chi")
        || all.contains("zho")
        || all.contains("zh")
        || all.contains("中")
        || all.contains("简")
        || all.contains("繁")
        || all.contains("chs")
        || all.contains("cht"))
}

pub fn episode_title(index_number: i64, name: String) -> Result<String, String> {
    let n = name;
    if index_number > 0 {
        // Java String.matches() is full-string.
        let re = format!(r"(?i)\A(?:(第\s*)?0*{index_number}\s*集?|episode\s*0*{index_number})\z");
        let matched = regex::Regex::new(&re)
            .map(|r| r.is_match(&n))
            .unwrap_or(false);
        if !n.is_empty() && !matched {
            return Ok(format!("第 {index_number} 集 · {n}"));
        }
        return Ok(format!("第 {index_number} 集"));
    }
    Ok(if n.is_empty() {
        "剧集".to_string()
    } else {
        n
    })
}

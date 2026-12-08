//! The Rust port of `portables/track-langs/com/guocheng/mediapocket/tracklangs/`.

#![forbid(unsafe_code)]

use regex::Regex;
use std::sync::OnceLock;

fn has(n: &str, code: &str) -> Result<bool, String> {
    let pat = format!("(^|[^a-z]){code}([^a-z]|$)");
    let re = Regex::new(&pat).map_err(|e| format!("PatternSyntaxException: {e}"))?;
    Ok(re.is_match(n))
}

/// Port of `script`.
pub fn script(n: String) -> Result<String, String> {
    if n.is_empty() {
        return Ok("other".into());
    }
    if n.contains("无字幕")
        || n.contains("禁用")
        || n.contains("关闭")
        || n.contains("disable")
        || n.contains("no subtitle")
        || n == "none"
        || n == "off"
    {
        return Ok("off".into());
    }
    if n.contains("简体")
        || n.contains("简中")
        || n.contains("simplified")
        || n.contains("zh-hans")
        || n.contains("zh-cn")
        || n.contains("chs")
    {
        return Ok("hans".into());
    }
    if n.contains("繁体")
        || n.contains("繁體")
        || n.contains("繁中")
        || n.contains("traditional")
        || n.contains("zh-hant")
        || n.contains("zh-tw")
        || n.contains("zh-hk")
        || n.contains("cht")
        || n.contains("big5")
    {
        return Ok("hant".into());
    }
    if n.contains("中文")
        || n.contains("中字")
        || n.contains("chinese")
        || n.contains("国语")
        || n.contains("普通话")
        || has(&n, "chi")?
        || has(&n, "zho")?
        || has(&n, "zh")?
    {
        return Ok("zh".into());
    }
    if n.contains("英文")
        || n.contains("英语")
        || n.contains("english")
        || has(&n, "eng")?
        || has(&n, "en")?
    {
        return Ok("en".into());
    }
    Ok("other".into())
}

fn langs_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| {
        // Java Pattern.CASE_INSENSITIVE without UNICODE_CHARACTER_CLASS.
        Regex::new(
            r"(?i)简体中文|繁体中文|繁體中文|Chinese Simplified|Chinese Traditional|简体|繁体|繁體|简中|繁中|中文字幕|中文|中字|English|英文|英语|\bCHS\b|\bCHT\b|\bENG\b",
        )
        .expect("LANGS")
    })
}

/// Port of `languages`.
pub fn languages(text: String) -> Result<Vec<String>, String> {
    if text.is_empty() {
        return Ok(Vec::new());
    }
    let mut out = Vec::new();
    let mut seen = Vec::new();
    for m in langs_re().find_iter(&text) {
        let token = m.as_str().to_string();
        let k = script(token.to_lowercase())?;
        if k == "other" || k == "off" || seen.contains(&k) {
            continue;
        }
        seen.push(k);
        out.push(token);
    }
    Ok(out)
}

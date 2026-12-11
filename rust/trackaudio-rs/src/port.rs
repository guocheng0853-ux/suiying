//! The Rust port of `portables/track-audio/com/guocheng/mediapocket/trackaudio/`.

#![forbid(unsafe_code)]

use regex::Regex;

/// Port of `audioLanguage`.
pub fn audio_language(text: String, audio_pref: String) -> Result<String, String> {
    if audio_pref == "zh" || audio_pref == "yue" || audio_pref == "en" {
        return Ok(audio_pref);
    }
    let n = format!(" {} ", text.to_lowercase());
    let zh =
        n.contains("国语") || n.contains("普通话") || n.contains("中配") || n.contains("mandarin");
    let yue = n.contains("粤语") || n.contains("cantonese");
    let en = n.contains("english") || n.contains(" eng ") || n.contains("英语");
    if (zh || yue) && !en {
        return Ok(if yue && !zh { "yue" } else { "zh" }.to_string());
    }
    if en {
        return Ok("en".into());
    }
    Ok("unknown".into())
}

fn has(n: &str, code: &str) -> Result<bool, String> {
    let pat = format!("(^|[^a-z]){code}([^a-z]|$)");
    let re = Regex::new(&pat).map_err(|e| format!("PatternSyntaxException: {e}"))?;
    Ok(re.is_match(n))
}

fn script(n: &str) -> Result<String, String> {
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
        || has(n, "chi")?
        || has(n, "zho")?
        || has(n, "zh")?
    {
        return Ok("zh".into());
    }
    if n.contains("英文")
        || n.contains("英语")
        || n.contains("english")
        || has(n, "eng")?
        || has(n, "en")?
    {
        return Ok("en".into());
    }
    Ok("other".into())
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
                || has(n, "chi")?
                || has(n, "zho")?
                || has(n, "cmn")?
                || has(n, "zh")?)),
        "yue" => Ok(n.contains("粤") || n.contains("cantonese") || has(n, "yue")?),
        "en" => Ok(n.contains("english") || n.contains("英") || has(n, "eng")? || has(n, "en")?),
        _ => Ok(false),
    }
}

/// Port of `observedAudio`.
pub fn observed_audio(name: String) -> Result<String, String> {
    if name.is_empty() {
        return Ok("unknown".into());
    }
    let n = name.to_lowercase();
    if n.contains('粤') || n.contains("cantonese") || has(&n, "yue")? {
        return Ok("yue".into());
    }
    let k = script(&n)?;
    if k == "hans" || k == "hant" || k == "zh" {
        return Ok("zh".into());
    }
    if k == "en" {
        return Ok("en".into());
    }
    if n.contains("japan")
        || n.contains("日本")
        || n.contains("korean")
        || n.contains('韩')
        || n.contains("french")
        || n.contains("法语")
        || has(&n, "jpn")?
        || has(&n, "kor")?
    {
        return Ok("other".into());
    }
    Ok("unknown".into())
}

/// Port of `resolveAudio`.
///
/// Wire/JSON encode null arrays as empty; that matches Java null-skip for these loops.
pub fn resolve_audio(
    hinted: String,
    audio_pref: String,
    names: Vec<String>,
    ids: Vec<i64>,
    current: i64,
) -> Result<String, String> {
    let current = current as i32;
    if !audio_pref.is_empty() && audio_pref != "auto" {
        for name in &names {
            if matches_pref(&name.to_lowercase(), &audio_pref)? {
                return Ok(if audio_pref == "en" {
                    "en"
                } else if audio_pref == "yue" {
                    "yue"
                } else {
                    "zh"
                }
                .into());
            }
        }
    }
    let n = names.len().min(ids.len());
    for i in 0..n {
        if ids[i] as i32 == current {
            let o = observed_audio(names[i].clone())?;
            if o != "unknown" {
                return Ok(o);
            }
        }
    }
    // Java: hinted == null ? "unknown" : hinted — null coerced at APK facade.
    Ok(hinted)
}

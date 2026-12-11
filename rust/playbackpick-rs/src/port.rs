//! The Rust port of `portables/playback-pick/com/guocheng/mediapocket/playbackpick/`.

#![forbid(unsafe_code)]

use regex::Regex;

/// Port of `index`.
pub fn index(values: Vec<String>, v: String) -> Result<i64, String> {
    for (i, item) in values.iter().enumerate() {
        if item == &v {
            return Ok(i as i64);
        }
    }
    Ok(0)
}

fn has(n: &str, code: &str) -> Result<bool, String> {
    let pat = format!("(^|[^a-z]){code}([^a-z]|$)");
    let re = Regex::new(&pat).map_err(|e| format!("PatternSyntaxException: {e}"))?;
    Ok(re.is_match(n))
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
        "yue" => Ok(n.contains('粤') || n.contains("cantonese") || has(n, "yue")?),
        "en" => Ok(n.contains("english") || n.contains('英') || has(n, "eng")? || has(n, "en")?),
        _ => Ok(false),
    }
}

/// Port of `pick`.
pub fn pick(names: Vec<String>, ids: Vec<i64>, current: i64, pref: String) -> Result<i64, String> {
    // Java: pref.equals("auto")||names==null||ids==null → -1 (null→empty on wire).
    if pref == "auto" {
        return Ok(-1);
    }
    let current = current as i32;
    let n = names.len().min(ids.len());
    for i in 0..n {
        let id = ids[i] as i32;
        if id < 0 {
            continue;
        }
        let lower = names[i].to_lowercase();
        if lower.contains("commentary") || lower.contains("评论") {
            continue;
        }
        if matches_pref(&lower, &pref)? {
            return Ok(if id == current { -1 } else { ids[i] });
        }
    }
    Ok(-1)
}

fn java_round_f32(a: f32) -> i32 {
    (a + 0.5f32).floor() as i32
}

fn java_format_1f(v: f32) -> String {
    if v.is_nan() {
        return "NaN".into();
    }
    if v.is_infinite() {
        return if v.is_sign_negative() {
            "-Infinity".into()
        } else {
            "Infinity".into()
        };
    }
    if v == 0.0 {
        return if v.is_sign_negative() {
            "-0.0".into()
        } else {
            "0.0".into()
        };
    }
    if v.abs() >= 1e16 {
        let s = f64::from(v).to_string();
        if !s.contains(['e', 'E', '.']) {
            return format!("{s}.0");
        }
    }
    format!("{:.1}", f64::from(v))
}

fn clamp_rate(v: f64) -> f32 {
    let mut v = v as f32;
    if v.is_nan() || v.is_infinite() {
        return 1.0;
    }
    if v < 0.1f32 {
        v = 0.1f32;
    }
    if v > 8f32 {
        v = 8f32;
    }
    java_round_f32(v * 100f32) as f32 / 100f32
}

/// Port of `holdLabel`.
pub fn hold_label(v: f64) -> Result<String, String> {
    Ok(format!("长按加速：{}×", java_format_1f(clamp_rate(v))))
}

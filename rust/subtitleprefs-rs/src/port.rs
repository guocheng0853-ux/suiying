//! The Rust port of `portables/subtitle-prefs/com/guocheng/mediapocket/subtitleprefs/`.

#![forbid(unsafe_code)]

const SIZES: &[&str] = &["small", "normal", "large", "huge"];
const SIZE_LABELS: &[&str] = &["小", "标准", "大", "特大"];
const SIZE_SP: &[i32] = &[17, 21, 25, 30];
const LOOKS: &[&str] = &["shadow", "outline", "box"];
const LOOK_LABELS: &[&str] = &["阴影", "描边", "底框"];
const COLORS: &[&str] = &["white", "yellow", "cyan", "green"];
const COLOR_LABELS: &[&str] = &["白色", "黄色", "青色", "绿色"];
const COLOR_ARGB: &[i32] = &[
    0xffffffffu32 as i32,
    0xffffe14a_u32 as i32,
    0xff7fdbff_u32 as i32,
    0xffb6f5c2_u32 as i32,
];
const LIFTS: &[&str] = &["0", "1", "2", "3", "4"];
const LIFT_LABELS: &[&str] = &["贴底", "稍高", "中等", "较高", "靠上"];
const LIFT_DP: &[i32] = &[0, 24, 56, 96, 140];
const LANGS: &[&str] = &["zho", "hant", "eng", "off"];
const LANG_LABELS: &[&str] = &["简体优先", "繁体优先", "英文优先", "关闭"];

fn index_slice(values: &[&str], v: &str, def: i32) -> i32 {
    for (i, item) in values.iter().enumerate() {
        if *item == v {
            return i as i32;
        }
    }
    def
}

/// Port of `index`.
pub fn index(values: Vec<String>, v: String, def: i64) -> Result<i64, String> {
    let def = def as i32;
    for (i, item) in values.iter().enumerate() {
        if item == &v {
            return Ok(i as i64);
        }
    }
    Ok(def as i64)
}

/// Port of `pick`.
pub fn pick(values: Vec<String>, v: String, def: String) -> Result<String, String> {
    let def_i = index(values.clone(), def.clone(), 0)? as i32;
    let i = index(values.clone(), v, def_i as i64)? as i32;
    if i < 0 || i as usize >= values.len() {
        return Err("ArrayIndexOutOfBoundsException: Index out of bounds".into());
    }
    Ok(values[i as usize].clone())
}

/// Port of `clampOffset`.
pub fn clamp_offset(ms: i64) -> Result<i64, String> {
    let ms = ms as i32;
    Ok(if ms < -5000 {
        -5000
    } else if ms > 5000 {
        5000
    } else {
        ms
    } as i64)
}

/// Port of `language`.
pub fn language(off: bool, stored: String) -> Result<String, String> {
    if off {
        return Ok("off".into());
    }
    Ok(match stored.as_str() {
        "eng" => "eng".into(),
        "hant" => "hant".into(),
        "off" => "off".into(),
        _ => "zho".into(),
    })
}

/// Port of `languageLabel`.
pub fn language_label(lang: String) -> Result<String, String> {
    let key = language(false, lang)?;
    let i = index_slice(LANGS, &key, 0);
    Ok(LANG_LABELS[i as usize].to_string())
}

/// Port of `sizeLabel`.
pub fn size_label(v: String) -> Result<String, String> {
    let i = index_slice(SIZES, &v, 1);
    Ok(SIZE_LABELS[i as usize].to_string())
}

/// Port of `lookLabel`.
pub fn look_label(v: String) -> Result<String, String> {
    let i = index_slice(LOOKS, &v, 0);
    Ok(LOOK_LABELS[i as usize].to_string())
}

/// Port of `colorLabel`.
pub fn color_label(v: String) -> Result<String, String> {
    let i = index_slice(COLORS, &v, 0);
    Ok(COLOR_LABELS[i as usize].to_string())
}

/// Port of `liftLabel`.
pub fn lift_label(v: String) -> Result<String, String> {
    let i = index_slice(LIFTS, &v, 0);
    Ok(LIFT_LABELS[i as usize].to_string())
}

/// Port of `sizeSp`.
pub fn size_sp(v: String) -> Result<i64, String> {
    let i = index_slice(SIZES, &v, 1);
    Ok(SIZE_SP[i as usize] as i64)
}

/// Port of `liftDp`.
pub fn lift_dp(v: String) -> Result<i64, String> {
    let i = index_slice(LIFTS, &v, 0);
    Ok(LIFT_DP[i as usize] as i64)
}

/// Port of `colorArgb`.
pub fn color_argb(v: String) -> Result<i64, String> {
    let i = index_slice(COLORS, &v, 0);
    Ok(COLOR_ARGB[i as usize] as i64)
}

/// Port of `parseOffset`.
pub fn parse_offset(raw: String) -> Result<i64, String> {
    match raw.trim().parse::<i32>() {
        Ok(n) => clamp_offset(n as i64),
        Err(_) => Ok(0),
    }
}

/// Port of `flag`.
pub fn flag(raw: Option<String>, def: bool) -> Result<bool, String> {
    let Some(raw) = raw else {
        return Ok(def);
    };
    Ok(raw == "true" || raw == "1")
}

//! The Rust port of `portables/audio-effect/com/guocheng/mediapocket/audioeffect/`.

#![forbid(unsafe_code)]

const OFF: &str = "off";
const DIALOG: &str = "dialog";
const NIGHT: &str = "night";
const AKG: &str = "akg";
const ANIME: &str = "anime";
const CINEMA: &str = "cinema";
const DOCUMENTARY: &str = "documentary";
const VARIETY: &str = "variety";
const VINTAGE: &str = "vintage";
const PRESET: &str = "preset:";

const CURATED: &[&str] = &[
    OFF,
    CINEMA,
    DIALOG,
    NIGHT,
    DOCUMENTARY,
    VARIETY,
    VINTAGE,
    ANIME,
    AKG,
];

const CINEMA_BANDS: [f32; 10] = [5., 4.5, 2.5, 0., -1.5, -0.5, 1.5, 2.5, 2.5, 3.];
const CINEMA_PREAMP: f32 = -5.;
const DOCUMENTARY_BANDS: [f32; 10] = [0., 0.5, 1.5, 1.5, 0.5, 1., 3., 3., 1., -0.5];
const DOCUMENTARY_PREAMP: f32 = -3.;
const VARIETY_BANDS: [f32; 10] = [-3., -2., -0.5, 0., 1., 2., 3., 3., 2.5, 1.5];
const VARIETY_PREAMP: f32 = -3.;
const VINTAGE_BANDS: [f32; 10] = [1., 2., 2.5, 1.5, 0.5, 0., 1., 0., -2.5, -6.];
const VINTAGE_PREAMP: f32 = -2.5;
const AKG_BANDS: [f32; 10] = [4., 4., 2.5, 0., -1., 0., 1., 2., 1.5, 2.5];
const AKG_PREAMP: f32 = -3.;
const ANIME_BANDS: [f32; 10] = [1., 2., 1., -2., -1., 1., 3., 4., 3., 2.];
const ANIME_PREAMP: f32 = -3.5;
const DIALOG_BANDS: [f32; 10] = [-6., -5., -3., -1., 1., 3., 4.5, 4.5, 3., 0.];
const DIALOG_PREAMP: f32 = -4.;
const NIGHT_BANDS: [f32; 10] = [-12., -10., -7., -3., 0., 2., 3., 2., 0., -2.];
const NIGHT_PREAMP: f32 = -2.;

const NAMES: &[(&str, &str)] = &[
    ("Flat", "平直"),
    ("Classical", "古典"),
    ("Club", "俱乐部"),
    ("Dance", "舞曲"),
    ("Full bass", "重低音"),
    ("Full bass and treble", "低音 + 高音"),
    ("Full treble", "高音"),
    ("Headphones", "耳机"),
    ("Large Hall", "大厅"),
    ("Live", "现场"),
    ("Party", "派对"),
    ("Pop", "流行"),
    ("Reggae", "雷鬼"),
    ("Rock", "摇滚"),
    ("Ska", "斯卡"),
    ("Soft", "柔和"),
    ("Soft rock", "轻摇滚"),
    ("Techno", "电子"),
];

fn eq_ignore_ascii_case(a: &str, b: &str) -> bool {
    a.eq_ignore_ascii_case(b)
}

/// Port of `chinese`.
pub fn chinese(english: String) -> Result<String, String> {
    let trimmed = english.trim();
    for (en, zh) in NAMES {
        if eq_ignore_ascii_case(en, trimmed) {
            return Ok((*zh).to_string());
        }
    }
    Ok(english)
}

/// Port of `normalize`.
pub fn normalize(saved: String) -> Result<String, String> {
    if saved.is_empty() {
        return Ok(OFF.into());
    }
    for c in CURATED {
        if *c == saved {
            return Ok(saved);
        }
    }
    if let Some(rest) = saved.strip_prefix(PRESET) {
        if let Ok(n) = rest.parse::<i32>() {
            if (0..64).contains(&n) {
                return Ok(format!("{PRESET}{n}"));
            }
        }
    }
    Ok(OFF.into())
}

/// Port of `presetIndex`.
pub fn preset_index(saved: String) -> Result<i64, String> {
    let s = normalize(saved)?;
    if let Some(rest) = s.strip_prefix(PRESET) {
        Ok(rest.parse::<i64>().unwrap_or(-1))
    } else {
        Ok(-1)
    }
}

/// Port of `curve`.
pub fn curve(saved: String, bands: i64) -> Result<Option<Vec<f64>>, String> {
    let s = normalize(saved)?;
    let (src, pre): (&[f32], f32) = if s == DIALOG {
        (&DIALOG_BANDS, DIALOG_PREAMP)
    } else if s == NIGHT {
        (&NIGHT_BANDS, NIGHT_PREAMP)
    } else if s == AKG {
        (&AKG_BANDS, AKG_PREAMP)
    } else if s == ANIME {
        (&ANIME_BANDS, ANIME_PREAMP)
    } else if s == CINEMA {
        (&CINEMA_BANDS, CINEMA_PREAMP)
    } else if s == DOCUMENTARY {
        (&DOCUMENTARY_BANDS, DOCUMENTARY_PREAMP)
    } else if s == VARIETY {
        (&VARIETY_BANDS, VARIETY_PREAMP)
    } else if s == VINTAGE {
        (&VINTAGE_BANDS, VINTAGE_PREAMP)
    } else {
        return Ok(None);
    };
    let n = (bands.max(0) as usize).min(src.len());
    let mut out = Vec::with_capacity(n + 1);
    out.push(pre as f64);
    for i in 0..n {
        out.push(src[i] as f64);
    }
    Ok(Some(out))
}

/// Port of `label`.
pub fn label(saved: String, preset_name: String) -> Result<String, String> {
    let s = normalize(saved)?;
    Ok(if s == DIALOG {
        "对白增强".into()
    } else if s == NIGHT {
        "夜间模式".into()
    } else if s == AKG {
        "AKG 风格".into()
    } else if s == ANIME {
        "动漫".into()
    } else if s == CINEMA {
        "影院".into()
    } else if s == DOCUMENTARY {
        "纪录片旁白".into()
    } else if s == VARIETY {
        "综艺".into()
    } else if s == VINTAGE {
        "老剧修复".into()
    } else if s.starts_with(PRESET) {
        format!("均衡器 · {}", chinese(preset_name)?)
    } else {
        "关闭".into()
    })
}

/// Port of `hint`.
pub fn hint(value: String) -> Result<String, String> {
    Ok(match normalize(value)?.as_str() {
        CINEMA => "低音下潜、声场开阔，适合电影和大制作剧集".into(),
        DIALOG => "压低轰鸣，人声更清楚".into(),
        NIGHT => "大幅压低爆炸和重低音，小音量也听得清".into(),
        DOCUMENTARY => "旁白更厚、更清楚，适合纪录片".into(),
        VARIETY => "压掉现场轰隆，多人说话更清楚".into(),
        VINTAGE => "压掉老片和低码率片源的嘶声，补回厚度".into(),
        ANIME => "配音更清亮，配乐更亮".into(),
        AKG => "低音饱满、高音通透，适合耳机".into(),
        _ => String::new(),
    })
}

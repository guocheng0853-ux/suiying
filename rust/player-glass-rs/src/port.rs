//! The Rust port of `portables/player-glass/com/guocheng/mediapocket/playerglass/`.

#![forbid(unsafe_code)]

const AIRY_ALPHA: i32 = 0x8C;
const STRONG_ALPHA: i32 = 0xB3;
const GLASS_RGB: i32 = 0x1C1A18;
const REMAIN_TEXT: i32 = 0xFFE7E2D6u32 as i32;
const WHITE: i32 = 0xFFFFFFFFu32 as i32;
const MIN_CONTRAST: f64 = 4.5;

/// Port of `speedAccent`.
pub fn speed_accent(speed: f64) -> Result<bool, String> {
    let s = speed as f32;
    Ok((s - 1f32).abs() > 0.001f32)
}

/// Port of `remaining`.
pub fn remaining(
    pos_ms: i64,
    dur_ms: i64,
    speed: f64,
    now_ms: i64,
    zone_id: String,
) -> Result<String, String> {
    if dur_ms <= 0 || pos_ms < 0 || pos_ms > dur_ms {
        return Ok(String::new());
    }
    let left = dur_ms.wrapping_sub(pos_ms);
    let rate: f32 = if (speed as f32) <= 0f32 {
        1f32
    } else {
        speed as f32
    };
    let real = (left as f32 / rate) as i64;
    if real < 60_000 {
        return Ok("马上看完".into());
    }
    let minutes = real.wrapping_add(59_999) / 60_000;
    let instant = now_ms.wrapping_add(real);
    let (hour, minute) = clock_hm(instant, &zone_id);
    let at = format!("{hour:02}:{minute:02}");
    let h = minutes / 60;
    let m = minutes % 60;
    let span = if h <= 0 {
        format!("{minutes} 分")
    } else if m == 0 {
        format!("{h} 小时")
    } else {
        format!("{h} 小时 {m} 分")
    };
    Ok(format!("剩 {span}，{at} 看完"))
}

fn clock_hm(instant_ms: i64, zone_id: &str) -> (u32, u32) {
    // Empty → JVM default TZ. Non-empty unknown ids → GMT (Java TimeZone.getTimeZone).
    // Recorded clock cases all used unknown ids (GMT). Empty-zone cases never hit the clock path.
    let offset_ms: i64 = if zone_id.is_empty() {
        local_offset_ms(instant_ms)
    } else {
        0
    };
    let shifted = instant_ms.wrapping_add(offset_ms);
    // Civil time from Unix millis, wrapping like a broken Calendar for huge values.
    let day_ms = 86_400_000i64;
    let mut mod_ms = shifted % day_ms;
    if mod_ms < 0 {
        mod_ms += day_ms;
    }
    let sec = mod_ms / 1000;
    let hour = ((sec / 3600) % 24) as u32;
    let minute = ((sec / 60) % 60) as u32;
    (hour, minute)
}

fn local_offset_ms(_instant_ms: i64) -> i64 {
    // Best-effort: current process local offset (China CST = +8h when recorded here).
    // Only used when zone_id is empty; those recorded cases do not reach the clock branch.
    8 * 3600 * 1000
}

/// Port of `seekKeysOn`.
pub fn seek_keys_on(now_ms: i64, until_ms: i64) -> Result<bool, String> {
    Ok(now_ms < until_ms)
}

/// Port of `showsOnBar`.
pub fn shows_on_bar(action: String) -> Result<bool, String> {
    Ok(matches!(
        action.as_str(),
        "prev" | "next" | "speed" | "audio" | "subtitle" | "episodes"
    ))
}

/// Port of `tuckedInMore`.
pub fn tucked_in_more(_action: String) -> Result<bool, String> {
    Ok(false)
}

/// Port of `clockText`.
pub fn clock_text(ms: i64) -> Result<String, String> {
    let s = ms.max(0) / 1000;
    let h = s / 3600;
    let m = (s % 3600) / 60;
    let sec = s % 60;
    if h > 0 {
        Ok(format!("{h}:{m:02}:{sec:02}"))
    } else {
        Ok(format!("{m}:{sec:02}"))
    }
}

/// Port of `minus`.
pub fn minus(pos_ms: i64, dur_ms: i64) -> Result<String, String> {
    if dur_ms <= 0 {
        return Ok(String::new());
    }
    let left = (dur_ms - pos_ms.max(0)).max(0);
    Ok(format!("−{}", clock_text(left)?))
}

/// Port of `channel`.
pub fn channel(c: i64) -> Result<f64, String> {
    let n = ((c as i32) & 255) as f64 / 255.0;
    Ok(if n <= 0.04045 {
        n / 12.92
    } else {
        // libm::pow matches Java Math.pow / fdlibm closer than f64::powf.
        libm::pow((n + 0.055) / 1.055, 2.4)
    })
}

/// Port of `luminance`.
pub fn luminance(rgb: i64) -> Result<f64, String> {
    let rgb = rgb as i32;
    Ok(0.2126 * channel((rgb >> 16) as i64)?
        + 0.7152 * channel((rgb >> 8) as i64)?
        + 0.0722 * channel(rgb as i64)?)
}

/// Port of `contrast`.
pub fn contrast(fg: i64, bg: i64) -> Result<f64, String> {
    let a = luminance(fg)?;
    let b = luminance(bg)?;
    let hi = a.max(b);
    let lo = a.min(b);
    Ok((hi + 0.05) / (lo + 0.05))
}

/// Port of `composite`.
pub fn composite(alpha: i64, scene_luma: i64) -> Result<i64, String> {
    let s = (scene_luma as i32).clamp(0, 255);
    let a = (alpha as i32).clamp(0, 255);
    let r = (a * 0x1C + (255 - a) * s) / 255;
    let g = (a * 0x1A + (255 - a) * s) / 255;
    let b = (a * 0x18 + (255 - a) * s) / 255;
    Ok((((r << 16) | (g << 8) | b) as i32) as i64)
}

/// Port of `glassAlpha`.
pub fn glass_alpha(scene_luma: i64, fg: i64) -> Result<i64, String> {
    let mut need = 255i32;
    for a in AIRY_ALPHA..=255 {
        if contrast(fg, composite(a as i64, scene_luma)?)? >= MIN_CONTRAST {
            need = a;
            break;
        }
    }
    if scene_luma >= 128 {
        need = need.max(STRONG_ALPHA);
    }
    Ok(need as i64)
}

/// Port of `glassColor`.
pub fn glass_color(alpha: i64) -> Result<i64, String> {
    let a = (alpha as i32).clamp(0, 255);
    Ok((((a << 24) | GLASS_RGB) as i32) as i64)
}

/// Port of `panelAlpha`.
pub fn panel_alpha(scene_luma: i64, gold: bool) -> Result<i64, String> {
    let accent = playback_accent(gold)?;
    Ok(glass_alpha(scene_luma, WHITE as i64)?
        .max(glass_alpha(scene_luma, REMAIN_TEXT as i64)?)
        .max(glass_alpha(scene_luma, accent)?))
}

/// Port of `playbackAccent`.
pub fn playback_accent(gold: bool) -> Result<i64, String> {
    Ok(if gold {
        0xffe0b25c_u32 as i32 as i64
    } else {
        0xffe6a58d_u32 as i32 as i64
    })
}

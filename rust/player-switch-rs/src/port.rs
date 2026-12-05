//! The Rust port of `portables/player-switch/com/guocheng/mediapocket/playerswitch/`.

#![forbid(unsafe_code)]

const SEEK_SECONDS: [i32; 3] = [15, 30, 60];

fn as_i32(v: i64) -> i32 {
    v as i32
}

/// Port of `seekSeconds`.
pub fn seek_seconds(saved: i64) -> Result<i64, String> {
    let saved = as_i32(saved);
    for v in SEEK_SECONDS {
        if v == saved {
            return Ok(i64::from(v));
        }
    }
    Ok(15)
}

/// Port of `seekMs`.
pub fn seek_ms(seconds: i64) -> Result<i64, String> {
    Ok(seek_seconds(seconds)? * 1000)
}

/// Port of `fastestMode`.
/// Callers must not pass null arrays (Java would NPE on `.length`).
pub fn fastest_mode(
    widths: Vec<i64>,
    heights: Vec<i64>,
    rates: Vec<f64>,
    current_w: i64,
    current_h: i64,
    current_rate: f64,
) -> Result<i64, String> {
    let current_w = as_i32(current_w);
    let current_h = as_i32(current_h);
    let mut best: i64 = -1;
    let mut rate = current_rate as f32;
    let n = widths.len().min(heights.len()).min(rates.len());
    for i in 0..n {
        if as_i32(widths[i]) != current_w || as_i32(heights[i]) != current_h {
            continue;
        }
        let r = rates[i] as f32;
        if r > rate + 0.4f32 {
            rate = r;
            best = i as i64;
        }
    }
    Ok(best)
}

/// Port of `buffer`.
/// Java: NaN or < 0 → ""; `(long) float` truncates toward zero.
pub fn buffer(bytes_per_sec: f64) -> Result<String, String> {
    let f = bytes_per_sec as f32;
    if f.is_nan() || f < 0f32 {
        return Ok(String::new());
    }
    let b = f as i64;
    if b >= 1024 * 1024 {
        Ok(format!("缓冲 {:.1} MB/s", b as f64 / 1_048_576.0))
    } else {
        Ok(format!("缓冲 {} KB/s", b / 1024))
    }
}

/// Port of `seekLabel`.
pub fn seek_label(seconds: i64) -> Result<String, String> {
    Ok(format!("快进快退：{} 秒", seek_seconds(seconds)?))
}

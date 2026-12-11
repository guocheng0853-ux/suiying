//! The Rust port of `portables/playback-speed/com/guocheng/mediapocket/playbackspeed/`.

#![forbid(unsafe_code)]

const SPEEDS: [f32; 6] = [0.5, 0.75, 1.0, 1.25, 1.5, 2.0];

/// Java `Math.round(float)` = `(int) Math.floor(a + 0.5f)`.
fn java_round_f32(a: f32) -> i32 {
    (a + 0.5f32).floor() as i32
}

/// Java `String.valueOf(float)` ≈ `Float.toString` for the clamped label domain.
fn java_float_string(v: f32) -> String {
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
    let s = format!("{v}");
    // Rust Display drops ".0" for integers; Java Float.toString keeps it.
    if v.fract() == 0.0 && !s.contains('.') && !s.contains(['e', 'E']) {
        return format!("{s}.0");
    }
    s
}

/// Port of `normalizeSpeed`.
pub fn normalize_speed(v: f64) -> Result<f64, String> {
    let v = v as f32;
    let mut best = 1f32;
    let mut gap = f32::MAX;
    if v.is_nan() || v <= 0.0 {
        return Ok(1.0);
    }
    for &s in &SPEEDS {
        let d = (s - v).abs();
        if d < gap {
            gap = d;
            best = s;
        }
    }
    Ok(best as f64)
}

/// Port of `nextSpeed`.
pub fn next_speed(v: f64) -> Result<f64, String> {
    let n = normalize_speed(v)? as f32;
    for (i, &s) in SPEEDS.iter().enumerate() {
        if s == n {
            return Ok(SPEEDS[(i + 1) % SPEEDS.len()] as f64);
        }
    }
    Ok(1.0)
}

/// Port of `indexFromTrack`.
pub fn index_from_track(y: f64, height: f64) -> Result<i64, String> {
    let y = y as f32;
    let height = height as f32;
    let n = SPEEDS.len() as i32;
    if n == 0 || !(height > 0f32) || y.is_nan() || y.is_infinite() {
        return Ok(-1);
    }
    if y < 0f32 {
        return Ok((n - 1) as i64);
    }
    if y >= height {
        return Ok(0);
    }
    let mut from_top = (y / height * n as f32) as i32;
    if from_top < 0 {
        from_top = 0;
    }
    if from_top >= n {
        from_top = n - 1;
    }
    Ok((n - 1 - from_top) as i64)
}

/// Port of `speedFromTrack`.
pub fn speed_from_track(y: f64, height: f64) -> Result<f64, String> {
    let i = index_from_track(y, height)?;
    if i < 0 {
        return Ok(f64::NAN);
    }
    Ok(SPEEDS[i as usize] as f64)
}

/// Port of `clampRate`.
pub fn clamp_rate(v: f64) -> Result<f64, String> {
    let mut v = v as f32;
    if v.is_nan() || v.is_infinite() {
        return Ok(1.0);
    }
    if v < 0.1f32 {
        v = 0.1f32;
    }
    if v > 8f32 {
        v = 8f32;
    }
    Ok((java_round_f32(v * 100f32) as f32 / 100f32) as f64)
}

/// Port of `speedLabel`.
pub fn speed_label(v: f64) -> Result<String, String> {
    let n = clamp_rate(v)? as f32;
    let body = if n == (n as i32) as f32 {
        (n as i32).to_string()
    } else {
        // String.valueOf(float) for non-integral clamped rates.
        java_float_string(n)
    };
    Ok(format!("{body}×"))
}

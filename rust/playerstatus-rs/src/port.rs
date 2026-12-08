//! The Rust port of `portables/player-status/com/guocheng/mediapocket/playerstatus/`.

#![forbid(unsafe_code)]

const BARS: [&str; 9] = ["▁", "▂", "▃", "▄", "▅", "▆", "▇", "█", "⚡"];

/// Port of `clock`.
pub fn clock(hour: i64, minute: i64) -> Result<String, String> {
    let h = (hour as i32).rem_euclid(24);
    let m = (minute as i32).rem_euclid(60);
    Ok(format!("{h:02}:{m:02}"))
}

/// Port of `net`.
pub fn net(bytes_per_sec: i64) -> Result<String, String> {
    let b = if bytes_per_sec < 0 { 0 } else { bytes_per_sec };
    Ok(format!("{} KB/s", b / 1024))
}

/// Port of `batteryLevel`.
pub fn battery_level(percent: i64, charging: bool) -> Result<i64, String> {
    if charging {
        return Ok(8);
    }
    let mut percent = percent as i32;
    if percent >= 100 {
        return Ok(7);
    }
    if percent < 0 {
        percent = 0;
    }
    let bars = percent * 7 / 100;
    Ok(i64::from(if bars > 6 { 6 } else { bars }))
}

/// Port of `battery`.
pub fn battery(percent: i64, charging: bool) -> Result<String, String> {
    let level = battery_level(percent, charging)? as usize;
    let p = if percent < 0 {
        0
    } else if percent > 100 {
        100
    } else {
        percent
    };
    Ok(format!("{}{}%", BARS[level], p))
}

/// Port of `batteryPercent`.
pub fn battery_percent(percent: i64) -> Result<String, String> {
    let p = if percent < 0 {
        0
    } else if percent > 100 {
        100
    } else {
        percent
    };
    Ok(format!("{p}%"))
}

/// Port of `line`.
pub fn line(
    time: bool,
    net: bool,
    battery: bool,
    clock: String,
    speed: String,
    batt: String,
) -> Result<String, String> {
    let mut s = String::new();
    if time && !clock.is_empty() {
        s.push_str(&clock);
    }
    if net && !speed.is_empty() {
        if !s.is_empty() {
            s.push_str("  ");
        }
        s.push_str(&speed);
    }
    if battery && !batt.is_empty() {
        if !s.is_empty() {
            s.push_str("  ");
        }
        s.push_str(&batt);
    }
    Ok(s)
}

//! The Rust port of `portables/emby-recovery/com/guocheng/mediapocket/embyrecovery/`.

#![forbid(unsafe_code)]

const PERMANENT: &[&str] = &[
    "http 401",
    "http 403",
    "http 409",
    "用户名",
    "密码",
    "权限",
    "未授权",
    "格式不支持",
    "解码器不支持",
    "unsupported",
];

fn as_i32(v: i64) -> i32 {
    v as i32
}

/// Port of `eligible`.
pub fn eligible(
    enabled: bool,
    emby: bool,
    failure: bool,
    active: bool,
    blocked: bool,
    count: i64,
    raw: Option<String>,
) -> Result<bool, String> {
    let count = as_i32(count);
    if !enabled || !emby || !failure || !active || blocked || count >= 1 {
        return Ok(false);
    }
    let s = raw.unwrap_or_default().to_lowercase();
    for permanent in PERMANENT {
        if s.contains(permanent) {
            return Ok(false);
        }
    }
    Ok(true)
}

/// Port of `carry`.
pub fn carry(
    replace: bool,
    previous: Option<String>,
    next: Option<String>,
    count: i64,
) -> Result<i64, String> {
    let count = as_i32(count);
    if replace && previous.is_some() && previous == next {
        Ok(i64::from(count.clamp(0, 1)))
    } else {
        Ok(0)
    }
}

/// Port of `afterCancel`.
pub fn after_cancel(pending: bool, interrupted: bool, count: i64) -> Result<i64, String> {
    let count = as_i32(count);
    Ok(if pending && interrupted {
        0
    } else {
        i64::from(count.clamp(0, 1))
    })
}

/// Port of `keepMedia3`.
pub fn keep_media3(
    in_media3: bool,
    replace: bool,
    current: Option<String>,
    next: Option<String>,
) -> Result<bool, String> {
    Ok(in_media3 && replace && current.as_ref().is_some_and(|c| !c.is_empty()) && current == next)
}

/// Port of `resume`.
pub fn resume(current: i64, retained: i64, initial: i64) -> Result<i64, String> {
    let current = as_i32(current);
    let chosen = if current > 0 {
        i64::from(current)
    } else if retained > 0 {
        retained
    } else {
        initial.max(0)
    };
    Ok(chosen.min(i64::from(i32::MAX)))
}

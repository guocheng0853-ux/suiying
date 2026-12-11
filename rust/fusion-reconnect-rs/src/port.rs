//! The Rust port of `portables/fusion-reconnect/com/guocheng/mediapocket/fusionreconnect/`.

#![forbid(unsafe_code)]

const SAME_MAX: i32 = 2;
const ALT_MAX: i32 = 3;
const TOTAL_MAX: i32 = 8;
const RESET_AFTER_MS: i64 = 30_000;
const NONE: i32 = 0;
const SAME: i32 = 1;
const ALT: i32 = 2;

/// Port of `route`.
pub fn route(
    config: String,
    site: String,
    flag: String,
    value: String,
    emby_item: String,
) -> Result<bool, String> {
    if config.is_empty() || site.is_empty() || flag.is_empty() || value.is_empty() {
        return Ok(false);
    }
    if !emby_item.is_empty() {
        return Ok(false);
    }
    Ok(!value.trim().to_lowercase().starts_with("magnet:"))
}

/// Port of `usable`.
pub fn usable(value: String) -> Result<bool, String> {
    let t = value.trim();
    Ok(!t.is_empty() && !t.to_lowercase().starts_with("magnet:"))
}

/// Port of `playedMs`.
pub fn played_ms(resume_pos: i64, last_pos: i64) -> Result<i64, String> {
    Ok(resume_pos.max(last_pos))
}

/// Port of `holdOff`.
pub fn hold_off(now_ms: i64, grace_until_ms: i64) -> Result<bool, String> {
    Ok(grace_until_ms > now_ms)
}

/// Port of `eligible`.
pub fn eligible(
    enabled: bool,
    route: bool,
    failure: bool,
    active: bool,
    blocked: bool,
    total: i64,
) -> Result<bool, String> {
    Ok(enabled && route && failure && active && !blocked && (total as i32) < TOTAL_MAX)
}

/// Port of `next`.
pub fn next(same: i64, alt_tried: i64, alt_count: i64, total: i64) -> Result<i64, String> {
    let same = same as i32;
    let alt_tried = alt_tried as i32;
    let alt_count = alt_count as i32;
    let total = total as i32;
    if total >= TOTAL_MAX {
        return Ok(NONE as i64);
    }
    if same < SAME_MAX {
        return Ok(SAME as i64);
    }
    if alt_count < 0 {
        return Ok(if alt_tried < ALT_MAX {
            ALT as i64
        } else {
            NONE as i64
        });
    }
    Ok(if alt_tried < ALT_MAX.min(alt_count) {
        ALT as i64
    } else {
        NONE as i64
    })
}

/// Port of `settled`.
pub fn settled(position_ms: i64, attempt_position_ms: i64) -> Result<bool, String> {
    Ok(attempt_position_ms >= 0 && position_ms - attempt_position_ms >= RESET_AFTER_MS)
}

/// Port of `title`.
pub fn title() -> Result<String, String> {
    Ok("正在重新连接".into())
}

/// Port of `hint`.
pub fn hint(step: i64, same: i64, flag: String) -> Result<String, String> {
    if step as i32 == ALT {
        let name = if flag.is_empty() {
            "其他线路"
        } else {
            flag.as_str()
        };
        return Ok(format!("原线路没有恢复，正在换到「{name}」…"));
    }
    let n = 1i32.max(same as i32);
    Ok(format!("正在重新获取播放地址（{n}/{SAME_MAX}）…"))
}

/// Port of `resumed`.
pub fn resumed(mmss: String) -> Result<String, String> {
    Ok(format!("已重新连接 · 从 {mmss} 继续"))
}

/// Port of `exhausted`.
pub fn exhausted() -> Result<String, String> {
    Ok("重连未成功。可以再试一次，或选择其他片源。".into())
}

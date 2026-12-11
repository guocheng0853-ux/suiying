//! The Rust port of `portables/http-range/com/guocheng/mediapocket/httprange/`.

#![forbid(unsafe_code)]

const UNSET: i64 = -1;
const MAX_SKIP: i64 = 64 * 1024 * 1024;
const REASON_SEEK: i64 = 1;
const REASON_SEEK_ADJUSTMENT: i64 = 2;
const TIMEOUT_MS: i64 = 30_000;
const PROBE_SKIP: i64 = 64 * 1024;

/// Port of `rejectIgnoredRange`.
pub fn reject_ignored_range(skip: i64, user_seek: bool) -> Result<bool, String> {
    Ok(user_seek && skip > MAX_SKIP)
}

/// Port of `emptySeek`.
pub fn empty_seek() -> Result<Vec<i64>, String> {
    Ok(vec![0, -1, i64::MIN, -1, 0, 0])
}

fn copy_state(state: &[i64]) -> Vec<i64> {
    let mut s = vec![0, -1, i64::MIN, -1, 0, 0];
    let n = state.len().min(s.len());
    s[..n].copy_from_slice(&state[..n]);
    s
}

/// Port of `seekArm`.
pub fn seek_arm(state: Vec<i64>, target_ms: i64, now_ms: i64) -> Result<Vec<i64>, String> {
    let mut s = copy_state(&state);
    s[0] += 1;
    s[1] = target_ms.max(0);
    s[2] = i64::MIN;
    s[3] = -1;
    s[4] = 1;
    s[5] = now_ms + TIMEOUT_MS;
    Ok(s)
}

/// Port of `seekDisarm`.
pub fn seek_disarm(state: Vec<i64>) -> Result<Vec<i64>, String> {
    let mut s = copy_state(&state);
    s[4] = 0;
    Ok(s)
}

/// Port of `seekLanded`.
pub fn seek_landed(state: Vec<i64>, position_ms: i64) -> Result<Vec<i64>, String> {
    let mut s = copy_state(&state);
    if s[4] != 0 && (position_ms - s[1]).abs() <= 3000 {
        s[4] = 0;
    }
    Ok(s)
}

/// Port of `seekDiscontinuity`.
pub fn seek_discontinuity(
    state: Vec<i64>,
    reason: i64,
    position_ms: i64,
    ready: bool,
) -> Result<Vec<i64>, String> {
    let mut s = copy_state(&state);
    if s[4] == 0 {
        return Ok(s);
    }
    if reason == REASON_SEEK || reason == REASON_SEEK_ADJUSTMENT {
        if ready && (position_ms - s[1]).abs() <= 3000 {
            s[4] = 0;
        }
        return Ok(s);
    }
    s[4] = 0;
    Ok(s)
}

/// Port of `seekOpened`.
pub fn seek_opened(state: Vec<i64>, position: i64, skip: i64) -> Result<Vec<i64>, String> {
    let mut s = copy_state(&state);
    if s[4] == 0 || position <= 0 {
        return Ok(s);
    }
    if skip <= 0 {
        s[4] = 0;
        return Ok(s);
    }
    if position == s[2] && skip <= MAX_SKIP && skip > PROBE_SKIP {
        s[4] = 0;
    }
    Ok(s)
}

/// Port of `seekExpire`.
pub fn seek_expire(state: Vec<i64>, now_ms: i64) -> Result<Vec<i64>, String> {
    let mut s = copy_state(&state);
    if s[4] != 0 && now_ms > s[5] {
        s[4] = 0;
    }
    Ok(s)
}

/// Port of `seekRejects`.
pub fn seek_rejects(
    state: Vec<i64>,
    request_position: i64,
    skip: i64,
    now_ms: i64,
) -> Result<Vec<i64>, String> {
    let mut s = copy_state(&state);
    if s[4] == 0 || request_position <= 0 {
        let mut out = Vec::with_capacity(1 + s.len());
        out.push(0);
        out.extend_from_slice(&s);
        return Ok(out);
    }
    if now_ms > s[5] {
        s[4] = 0;
        let mut out = Vec::with_capacity(1 + s.len());
        out.push(0);
        out.extend_from_slice(&s);
        return Ok(out);
    }
    if s[2] == i64::MIN || skip > s[3] {
        s[2] = request_position;
        s[3] = skip;
    }
    let rejects = if request_position == s[2] && skip > MAX_SKIP {
        1
    } else {
        0
    };
    let mut out = Vec::with_capacity(1 + s.len());
    out.push(rejects);
    out.extend_from_slice(&s);
    Ok(out)
}

/// Port of `plan`.
pub fn plan(
    code: i64,
    position: i64,
    requested: i64,
    content_length: i64,
    document_size: i64,
) -> Result<Vec<i64>, String> {
    if code == 416 {
        if document_size >= 0 && position == document_size {
            return Ok(vec![
                0,
                if requested != UNSET { requested } else { 0 },
                1,
                0,
            ]);
        }
        return Ok(vec![0, UNSET, 0, 1]);
    }
    let skip = if code == 200 && position > 0 {
        position
    } else {
        0
    };
    let read = if requested != UNSET {
        requested
    } else if content_length >= 0 {
        if content_length >= skip {
            content_length - skip
        } else {
            UNSET
        }
    } else {
        UNSET
    };
    Ok(vec![skip, read, 0, 0])
}

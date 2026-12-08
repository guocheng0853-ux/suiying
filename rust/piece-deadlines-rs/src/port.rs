//! The Rust port of `portables/piece-deadlines/com/guocheng/mediapocket/piecedeadlines/`.

#![forbid(unsafe_code)]

const MAX: usize = 4096;

/// Port of `dueAt`.
pub fn due_at(now: i64, delay: i64) -> Result<i64, String> {
    Ok(now + delay.max(0))
}

/// Port of `keepOld`.
pub fn keep_old(old_due: i64, now: i64, due: i64) -> Result<bool, String> {
    Ok(old_due > now && old_due <= due)
}

/// Port of `advance`.
pub fn advance(
    pieces: Vec<i64>,
    dues: Vec<i64>,
    piece: i64,
    delay: i64,
    now: i64,
) -> Result<Vec<i64>, String> {
    let n = pieces.len().min(dues.len());
    let due = due_at(now, delay)?;
    for i in 0..n {
        if pieces[i] == piece {
            if keep_old(dues[i], now, due)? {
                let mut out = Vec::with_capacity(2 + n * 2);
                out.push(0);
                out.push(n as i64);
                for j in 0..n {
                    out.push(pieces[j]);
                    out.push(dues[j]);
                }
                return Ok(out);
            }
            break;
        }
    }
    let mut ps: Vec<i64> = Vec::with_capacity(n + 1);
    let mut ds: Vec<i64> = Vec::with_capacity(n + 1);
    for i in 0..n {
        if pieces[i] != piece {
            ps.push(pieces[i]);
            ds.push(dues[i]);
        }
    }
    ps.push(piece);
    ds.push(due);
    while ps.len() > MAX {
        ps.remove(0);
        ds.remove(0);
    }
    let mut out = Vec::with_capacity(2 + ps.len() * 2);
    out.push(1);
    out.push(ps.len() as i64);
    for j in 0..ps.len() {
        out.push(ps[j]);
        out.push(ds[j]);
    }
    Ok(out)
}

/// Port of `clear`.
pub fn clear(pieces: Vec<i64>, dues: Vec<i64>, piece: i64) -> Result<Vec<i64>, String> {
    let n = pieces.len().min(dues.len());
    let mut ps = Vec::new();
    let mut ds = Vec::new();
    for i in 0..n {
        if pieces[i] != piece {
            ps.push(pieces[i]);
            ds.push(dues[i]);
        }
    }
    let mut out = Vec::with_capacity(1 + ps.len() * 2);
    out.push(ps.len() as i64);
    for j in 0..ps.len() {
        out.push(ps[j]);
        out.push(ds[j]);
    }
    Ok(out)
}

/// Port of `reset`.
pub fn reset() -> Result<Vec<i64>, String> {
    Ok(vec![0])
}

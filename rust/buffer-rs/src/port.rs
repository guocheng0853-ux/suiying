//! The Rust port of `portables/buffer/com/guocheng/mediapocket/buffer/`.

#![forbid(unsafe_code)]

const MAX_SCAN: i32 = 4096;

fn as_i32(v: i64) -> i32 {
    v as i32
}

/// Port of `byteAt`.
pub fn byte_at(pos_ms: i64, dur_ms: i64, file_size: i64) -> Result<i64, String> {
    if dur_ms <= 0 || file_size <= 0 {
        return Ok(0);
    }
    let p = pos_ms.max(0).min(dur_ms);
    Ok(((p as f64) / (dur_ms as f64) * (file_size as f64)) as i64)
}

/// Port of `contiguousEndPieces`.
pub fn contiguous_end_pieces(
    file_offset: i64,
    file_size: i64,
    piece_size: i64,
    from_byte: i64,
    have: Vec<bool>,
) -> Result<i64, String> {
    let piece_size = as_i32(piece_size);
    if piece_size <= 0 || file_size <= 0 {
        return Ok(0);
    }
    let from = from_byte.max(0).min(file_size);
    // Java: (int) ((fileOffset + from) / pieceSize) — truncate toward zero.
    let mut p = ((file_offset + from) / (piece_size as i64)) as i32;
    let last = ((file_offset + file_size - 1) / (piece_size as i64)) as i32;
    let mut scanned = 0i32;
    while p <= last && scanned < MAX_SCAN {
        let present = (p as usize) < have.len() && have[p as usize];
        if !present {
            break;
        }
        p = p.wrapping_add(1);
        scanned += 1;
    }
    if scanned == 0 {
        return Ok(from);
    }
    let end = (p as i64) * (piece_size as i64) - file_offset;
    Ok(file_size.min(from.max(end)))
}

/// Port of `secondary`.
pub fn secondary(
    buffered_byte: i64,
    file_size: i64,
    max: i64,
    progress: i64,
) -> Result<i64, String> {
    let max = as_i32(max);
    let progress = as_i32(progress);
    if file_size <= 0 || max <= 0 {
        return Ok(progress.max(0) as i64);
    }
    // Java: (int) Math.min(max, Math.max(0, bufferedByte) * (long) max / fileSize)
    // long multiply wraps; do not clamp the quotient to ≥0 before Math.min.
    let bb = buffered_byte.max(0);
    let quot = bb.wrapping_mul(max as i64) / file_size;
    let v = as_i32(quot.min(max as i64));
    Ok(progress.max(v) as i64)
}

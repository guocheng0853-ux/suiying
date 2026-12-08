//! The Rust port of `portables/bif/com/guocheng/mediapocket/bif/`.

#![forbid(unsafe_code)]

const MAGIC: [u8; 8] = [0x89, b'B', b'I', b'F', 0x0d, 0x0a, 0x1a, 0x0a];

fn byte_at(d: &[i64], at: usize) -> u8 {
    d[at] as i32 as u8
}

fn oob(at: i64, len: usize) -> String {
    format!("ArrayIndexOutOfBoundsException: Index {at} out of bounds for length {len}")
}

fn read_u32(d: &[i64], at: i64) -> Result<i32, String> {
    let len = d.len();
    for i in 0..4 {
        let idx = at + i;
        if idx < 0 || idx as usize >= len {
            return Err(oob(idx, len));
        }
    }
    let at = at as usize;
    Ok((byte_at(d, at) as i32)
        | ((byte_at(d, at + 1) as i32) << 8)
        | ((byte_at(d, at + 2) as i32) << 16)
        | ((byte_at(d, at + 3) as i32) << 24))
}

/// Port of `u32`.
pub fn u32(d: Vec<i64>, at: i64) -> Result<i64, String> {
    Ok(read_u32(&d, at)? as i64)
}

struct Parsed {
    times: Vec<i64>,
    off: Vec<i64>,
}

fn parse(file: &[i64]) -> Option<Parsed> {
    if file.len() < 64 + 16 {
        return None;
    }
    for (i, m) in MAGIC.iter().enumerate() {
        if byte_at(file, i) != *m {
            return None;
        }
    }
    if read_u32(file, 8).ok()? != 0 {
        return None;
    }
    let count = read_u32(file, 12).ok()?;
    if count <= 0 || count > 20000 {
        return None;
    }
    let count = count as usize;
    let mut mult = (read_u32(file, 16).ok()? as u32) as i64;
    if mult <= 0 {
        mult = 1000;
    }
    if 64usize.saturating_add((count + 1).saturating_mul(8)) > file.len() {
        return None;
    }
    let mut times = vec![0i64; count];
    let mut off = vec![0i64; count + 1];
    for i in 0..=count {
        let at = (64 + i * 8) as i64;
        let pos = read_u32(file, at).ok()?;
        let start = read_u32(file, at + 4).ok()?;
        if i < count {
            times[i] = ((pos as u32) as i64) * mult;
        }
        off[i] = start as i64;
    }
    for i in 0..count {
        if off[i] < 64 || off[i + 1] <= off[i] || off[i + 1] > file.len() as i64 {
            return None;
        }
        if i > 0 && times[i] < times[i - 1] {
            return None;
        }
    }
    Some(Parsed { times, off })
}

/// Port of `parseOk`.
pub fn parse_ok(file: Vec<i64>) -> Result<bool, String> {
    Ok(parse(&file).is_some())
}

/// Port of `parseTimes`.
pub fn parse_times(file: Vec<i64>) -> Result<Option<Vec<i64>>, String> {
    Ok(parse(&file).map(|p| p.times))
}

/// Port of `parseOffsets`.
pub fn parse_offsets(file: Vec<i64>) -> Result<Option<Vec<i64>>, String> {
    Ok(parse(&file).map(|p| p.off))
}

/// Port of `nearest`.
pub fn nearest(time_ms: Vec<i64>, at_ms: i64) -> Result<i64, String> {
    if time_ms.is_empty() {
        return Ok(-1);
    }
    let mut lo: i32 = 0;
    let mut hi: i32 = time_ms.len() as i32 - 1;
    let mut ans: i32 = 0;
    while lo <= hi {
        let mid = ((lo as u32 + hi as u32) >> 1) as i32;
        if time_ms[mid as usize] <= at_ms {
            ans = mid;
            lo = mid + 1;
        } else {
            hi = mid - 1;
        }
    }
    Ok(ans as i64)
}

/// Port of `jpeg`.
pub fn jpeg(file: Vec<i64>, offset: Vec<i64>, index: i64) -> Result<Option<Vec<i64>>, String> {
    if index < 0 || (index as usize) >= offset.len().saturating_sub(1) {
        return Ok(None);
    }
    let a = offset[index as usize];
    let b = offset[index as usize + 1];
    if a < 0 || b < a || b > file.len() as i64 {
        return Ok(None);
    }
    Ok(Some(file[a as usize..b as usize].to_vec()))
}

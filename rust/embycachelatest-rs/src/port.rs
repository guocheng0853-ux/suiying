#![forbid(unsafe_code)]

pub fn cached_latest_index(
    converted: bool,
    lib_id: String,
    lib_ids: Vec<String>,
    latest_lens: Vec<i64>,
) -> Result<i64, String> {
    if converted {
        return Ok(-1);
    }
    if lib_id.is_empty() {
        return Ok(-1);
    }
    let n = lib_ids.len().min(latest_lens.len());
    for i in 0..n {
        if latest_lens[i] <= 0 {
            continue;
        }
        if lib_ids[i] == lib_id {
            return Ok(i as i64);
        }
    }
    Ok(-1)
}

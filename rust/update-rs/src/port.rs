//! The Rust port of `portables/update/com/guocheng/mediapocket/update/`.

#![forbid(unsafe_code)]

use regex::Regex;
use std::sync::OnceLock;

fn version_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    // Java Pattern `\d` is ASCII [0-9] only; Rust `\d` is Unicode — keep [0-9].
    RE.get_or_init(|| Regex::new(r"([0-9]+)(?:\.([0-9]+))?(?:\.([0-9]+))?(?:\.([0-9]+))?").unwrap())
}

/// Port of `parse`.
pub fn parse(v: String) -> Result<Vec<i64>, String> {
    // Java: if (v == null) return new int[0];
    let Some(caps) = version_re().captures(&v) else {
        return Ok(Vec::new());
    };
    let mut out = Vec::new();
    for i in 1..=4 {
        if let Some(m) = caps.get(i) {
            out.push(
                m.as_str()
                    .parse::<i64>()
                    .map_err(|e| format!("NumberFormatException: {e}"))?,
            );
        }
    }
    Ok(out)
}

/// Port of `compare`.
pub fn compare(a: String, b: String) -> Result<i64, String> {
    let x = parse(a)?;
    let y = parse(b)?;
    let n = x.len().max(y.len());
    for i in 0..n {
        let p = x.get(i).copied().unwrap_or(0);
        let q = y.get(i).copied().unwrap_or(0);
        if p != q {
            return Ok(p.cmp(&q) as i64);
        }
    }
    Ok(0)
}

/// Port of `newer`.
pub fn newer(remote: String, local: String) -> Result<bool, String> {
    let remote_parts = parse(remote.clone())?;
    Ok(!remote_parts.is_empty() && compare(remote, local)? > 0)
}

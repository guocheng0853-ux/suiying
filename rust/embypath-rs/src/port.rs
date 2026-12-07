//! Port of `EmbyPathRules`: EmbyApi auth header + path helpers.

#![forbid(unsafe_code)]

const VERSION: &str = "0.1.72";
const CLIENT: &str = "MediaPocket";
const TICKS_PER_MS: i64 = 10_000;

/// Port of `authorization`.
pub fn authorization(
    client: String,
    device: String,
    device_id: String,
    version: String,
    token: String,
) -> Result<String, String> {
    let mut name = clean(&client);
    if name.is_empty() {
        name = CLIENT.to_string();
    }
    let ver = if version.is_empty() {
        VERSION
    } else {
        version.as_str()
    };
    let mut h = format!(
        "MediaBrowser Client=\"{}\", Device=\"{}\", DeviceId=\"{}\", Version=\"{}\"",
        name,
        clean(&device),
        clean(&device_id),
        clean(ver)
    );
    let tok = token.trim();
    if !tok.is_empty() {
        let tok = tok.replace('"', "").replace('\r', "").replace('\n', "");
        h.push_str(", Token=\"");
        h.push_str(&tok);
        h.push('"');
    }
    Ok(h)
}

/// Port of `hideResumePath`.
pub fn hide_resume_path(user_id: String, item_id: String, hide: bool) -> Result<String, String> {
    Ok(format!(
        "/Users/{}/Items/{}/HideFromResume?Hide={}",
        java_url_encode(&user_id),
        java_url_encode(&item_id),
        if hide { "true" } else { "false" }
    ))
}

/// Port of `thumbnailSetPath`.
pub fn thumbnail_set_path(
    item_id: String,
    media_source_id: String,
    width: i64,
) -> Result<String, String> {
    let width = width as i32;
    let mut q = format!(
        "/Items/{}/ThumbnailSet?Width={}",
        java_url_encode(&item_id),
        round_up100(i32::max(100, width))
    );
    if !media_source_id.is_empty() {
        q.push_str("&MediaSourceId=");
        q.push_str(&java_url_encode(&media_source_id));
    }
    Ok(q)
}

/// Port of `bifPath`.
pub fn bif_path(item_id: String, media_source_id: String) -> Result<String, String> {
    let mut q = format!(
        "/Videos/{}/index.bif?width=320",
        java_url_encode(&item_id)
    );
    if !media_source_id.is_empty() {
        q.push_str("&mediaSourceId=");
        q.push_str(&java_url_encode(&media_source_id));
    }
    Ok(q)
}

/// Port of `thumbnailIndex`.
pub fn thumbnail_index(ticks: Vec<i64>, target: i64) -> Result<i64, String> {
    if ticks.is_empty() {
        return Ok(-1);
    }
    let mut lo: i32 = 0;
    let mut hi: i32 = (ticks.len() as i32) - 1;
    let mut ans: i32 = -1;
    while lo <= hi {
        // Java: (lo + hi) >>> 1
        let mid = ((lo as u32).wrapping_add(hi as u32) >> 1) as i32;
        if ticks[mid as usize] <= target {
            ans = mid;
            lo = mid + 1;
        } else {
            hi = mid - 1;
        }
    }
    Ok(i64::from(ans))
}

/// Port of `runtimeLabel`.
pub fn runtime_label(ticks: i64) -> Result<String, String> {
    let min = ticks_to_ms(ticks) / 60_000;
    if min <= 0 {
        return Ok(String::new());
    }
    let h = min / 60;
    let m = min % 60;
    if h > 0 {
        if m > 0 {
            Ok(format!("{h}h {m}m"))
        } else {
            Ok(format!("{h}h"))
        }
    } else {
        Ok(format!("{min} min"))
    }
}

fn clean(v: &str) -> String {
    v.replace('"', "")
        .replace('\r', "")
        .replace('\n', "")
        .replace(',', "")
        .trim()
        .to_string()
}

fn ticks_to_ms(ticks: i64) -> i64 {
    if ticks <= 0 {
        0
    } else {
        ticks / TICKS_PER_MS
    }
}

fn round_up100(px: i32) -> i32 {
    if px <= 0 {
        return 100;
    }
    let m = px % 100;
    if m == 0 {
        px
    } else {
        px + (100 - m)
    }
}

fn java_url_encode(s: &str) -> String {
    let mut out = String::with_capacity(s.len() * 3);
    for &b in s.as_bytes() {
        match b {
            b'A'..=b'Z' | b'a'..=b'z' | b'0'..=b'9' | b'-' | b'_' | b'.' | b'*' => {
                out.push(b as char);
            }
            b' ' => out.push('+'),
            _ => {
                use std::fmt::Write as _;
                let _ = write!(out, "%{b:02X}");
            }
        }
    }
    out
}

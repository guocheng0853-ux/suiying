//! The Rust port of `portables/offline/com/guocheng/mediapocket/offline/`.

#![forbid(unsafe_code)]

const VIDEO_EXT: &[&str] = &[
    "mp4", "mkv", "m4v", "mov", "avi", "webm", "flv", "ts", "wmv", "rmvb", "mpg", "mpeg", "iso",
    "m2ts", "mts",
];

fn ascii_lower(s: &str) -> String {
    s.chars()
        .map(|c| {
            if ('A'..='Z').contains(&c) {
                (c as u8 - b'A' + b'a') as char
            } else {
                c
            }
        })
        .collect()
}

/// Port of `refuse`.
pub fn refuse(url: String) -> Result<Option<String>, String> {
    if url.trim().is_empty() {
        return Ok(Some("这个片源是磁力 / 种子，暂不支持下载".into()));
    }
    let low = ascii_lower(url.trim());
    if low.starts_with("magnet:") {
        return Ok(Some("这个片源是磁力 / 种子，暂不支持下载".into()));
    }
    if !(low.starts_with("http://") || low.starts_with("https://")) {
        return Ok(Some("这个片源不是普通网络地址，无法下载".into()));
    }
    let p = path(low.clone())?;
    if p.ends_with(".m3u8")
        || p.ends_with(".m3u")
        || low.contains(".m3u8?")
        || low.contains("/master.m3u8")
        || low.contains("type=m3u8")
    {
        return Ok(Some("这个片源是分段流（m3u8），暂不支持下载".into()));
    }
    if p.ends_with(".mpd") {
        return Ok(Some("这个片源是 DASH 分段流，暂不支持下载".into()));
    }
    Ok(None)
}

/// Port of `path`.
pub fn path(url: String) -> Result<String, String> {
    let mut s = url;
    if let Some(q) = s.find('?') {
        s.truncate(q);
    }
    if let Some(h) = s.find('#') {
        s.truncate(h);
    }
    Ok(s)
}

/// Port of `extension`.
pub fn extension(container: String, url: String) -> Result<String, String> {
    let mut c = container.trim().to_ascii_lowercase();
    if let Some(i) = c.find(',') {
        c.truncate(i);
    }
    for e in VIDEO_EXT {
        if *e == c {
            return Ok((*e).to_string());
        }
    }
    let p = path(ascii_lower(&url))?;
    let dot = p.rfind('.').map(|i| i as isize).unwrap_or(-1);
    let slash = p.rfind('/').map(|i| i as isize).unwrap_or(-1);
    if dot > slash && dot >= 0 {
        let ext = &p[dot as usize + 1..];
        for e in VIDEO_EXT {
            if *e == ext {
                return Ok((*e).to_string());
            }
        }
    }
    Ok("mp4".into())
}

/// Port of `fileName`.
pub fn file_name(now: i64, ext: String) -> Result<String, String> {
    let e = if ext.is_empty() { "mp4" } else { &ext };
    Ok(format!("suiying-{now}.{e}"))
}

/// Port of `size`.
pub fn size(bytes: i64) -> Result<String, String> {
    if bytes <= 0 {
        return Ok(String::new());
    }
    let mut v = bytes as f64;
    let u = ["B", "KB", "MB", "GB", "TB"];
    let mut i = 0usize;
    while v >= 1024.0 && i < u.len() - 1 {
        v /= 1024.0;
        i += 1;
    }
    let num = if i >= 3 {
        format!("{v:.2}")
    } else {
        format!("{v:.0}")
    };
    Ok(format!("{} {}", num, u[i]))
}

/// Port of `line`.
pub fn line(status: i64, done: i64, total: i64, reason: i64) -> Result<String, String> {
    match status as i32 {
        8 => Ok(format!(
            "已下载 · {}",
            size(if total > 0 { total } else { done })?
        )),
        16 => Ok(format!(
            "下载失败{} · 长按删除后可重新下载",
            if reason > 0 {
                format!("（{}）", fail_reason(reason)?)
            } else {
                String::new()
            }
        )),
        4 => Ok(format!(
            "已暂停 · {}{}",
            if total > 0 {
                format!("{} · ", percent(done, total)?)
            } else {
                String::new()
            },
            pause_reason(reason)?
        )),
        1 => Ok("等待下载…".into()),
        2 => Ok(if total > 0 {
            format!(
                "下载中 {} · {} / {}",
                percent(done, total)?,
                size(done)?,
                size(total)?
            )
        } else {
            format!("下载中 · {}", size(done)?)
        }),
        _ => Ok("状态未知".into()),
    }
}

/// Port of `state`.
pub fn state(
    status: String,
    done: i64,
    total: i64,
    speed: i64,
    error: String,
) -> Result<String, String> {
    match status.as_str() {
        "done" => Ok(format!(
            "已下载 · {}",
            size(if total > 0 { total } else { done })?
        )),
        "running" => Ok(format!(
            "{}{} · 点一下暂停",
            if total > 0 {
                format!(
                    "下载中 {} · {} / {}",
                    percent(done, total)?,
                    size(done)?,
                    size(total)?
                )
            } else {
                format!("下载中 · {}", size(done)?)
            },
            if speed > 0 {
                format!(" · {}/s", size(speed)?)
            } else {
                String::new()
            }
        )),
        "paused" => Ok(format!(
            "已暂停{} · 点一下继续",
            if total > 0 {
                format!(" · {}", percent(done, total)?)
            } else {
                String::new()
            }
        )),
        "failed" => Ok(format!(
            "下载失败{} · 点一下重试，长按删除",
            if error.is_empty() {
                String::new()
            } else {
                format!("（{error}）")
            }
        )),
        "queued" => Ok(format!(
            "排队中…{}",
            if done > 0 {
                format!(" 已下 {}", size(done)?)
            } else {
                String::new()
            }
        )),
        _ => Ok("状态未知".into()),
    }
}

/// Port of `sameResource`.
pub fn same_resource(a: String, b: String) -> Result<bool, String> {
    let ka = resource_key(a)?;
    let kb = resource_key(b)?;
    Ok(!ka.is_empty() && ka == kb)
}

/// Port of `resourceKey`.
pub fn resource_key(url: String) -> Result<String, String> {
    let s = url.trim().to_string();
    path(s)
}

/// Port of `resumeOffset`.
pub fn resume_offset(
    same_source: bool,
    refreshed: bool,
    code: i64,
    have: i64,
    known_total: i64,
    response_total: i64,
) -> Result<i64, String> {
    if !same_source || code != 206 || have <= 0 {
        return Ok(0);
    }
    if response_total > 0 && have > response_total {
        return Ok(0);
    }
    if known_total > 0 && response_total > 0 && known_total != response_total {
        return Ok(0);
    }
    if refreshed && !(known_total > 0 && response_total == known_total) {
        return Ok(0);
    }
    Ok(have)
}

/// Port of `classify`.
pub fn classify(code: i64) -> Result<String, String> {
    let c = code as i32;
    if c == 200 || c == 206 {
        return Ok("ok".into());
    }
    if c == 401 || c == 403 || c == 404 || c == 410 {
        return Ok("refresh".into());
    }
    if c == 408 || c == 425 || c == 429 || c >= 500 {
        return Ok("retry".into());
    }
    Ok("fail".into())
}

/// Port of `totalFromContentRange`.
pub fn total_from_content_range(header: String) -> Result<i64, String> {
    match header.rfind('/') {
        None => Ok(-1),
        Some(slash) => match header[slash + 1..].trim().parse::<i64>() {
            Ok(n) => Ok(n),
            Err(_) => Ok(-1),
        },
    }
}

/// Port of `backoff`.
pub fn backoff(attempt: i64) -> Result<i64, String> {
    let a = attempt.max(0).min(10) as u32;
    let shifted = 2000i64 << a;
    Ok(shifted.min(30000))
}

/// Port of `looksLikePage`.
pub fn looks_like_page(content_type: String, done: i64) -> Result<bool, String> {
    if done > 0 {
        return Ok(false);
    }
    // Java: contentType == null → false; empty string still lowercases.
    // Bridged as String; empty means null-or-empty from traps that omit null.
    if content_type.is_empty() {
        // Distinguishing null vs "" : Java null → false; "" → check startsWith.
        // Recorded traps never pass null; empty string would be "".
        // For "" : toLowerCase is "" which does not start with the prefixes → false.
        return Ok(false);
    }
    let t = ascii_lower(&content_type);
    Ok(t.starts_with("text/html")
        || t.starts_with("application/json")
        || t.starts_with("text/plain"))
}

/// Port of `percent`.
pub fn percent(done: i64, total: i64) -> Result<String, String> {
    if total <= 0 {
        return Ok(String::new());
    }
    // Java Math.round(double) = floor(x + 0.5) for finite; then Math.min(100, long).
    let rounded = ((done as f64) * 100.0 / (total as f64) + 0.5).floor() as i64;
    let n = rounded.min(100);
    Ok(format!("{n}%"))
}

/// Port of `failReason`.
pub fn fail_reason(r: i64) -> Result<String, String> {
    let r = r as i32;
    if (400..600).contains(&r) {
        return Ok(format!("HTTP {r}"));
    }
    Ok(match r {
        1006 => "存储空间不足".into(),
        1007 => "找不到存储".into(),
        1001 => "文件错误".into(),
        1004 => "网络数据错误".into(),
        1005 => "重定向过多".into(),
        1002 => "服务器返回异常".into(),
        _ => format!("错误 {r}"),
    })
}

/// Port of `pauseReason`.
pub fn pause_reason(r: i64) -> Result<String, String> {
    Ok(match r as i32 {
        1 => "等待重试".into(),
        2 => "等待网络".into(),
        3 => "等待 Wi-Fi".into(),
        _ => "已暂停".into(),
    })
}

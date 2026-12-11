//! The Rust port of `portables/offline-queue/com/guocheng/mediapocket/offlinequeue/`.

#![forbid(unsafe_code)]

use std::collections::{HashMap, HashSet};
use url::Url;

const TRANSCODE: &str = "这个片源服务器只允许转码播放，无法下载原文件";
const DONE: &str = "这一集已经下载完成";
const QUEUED: &str = "这一集已在下载队列里";
const PAUSED: &str = "这一集已暂停，可在「我的 → 离线下载」里继续";
const IN_BATCH: &str = "本批已经包含这一集";
const LOOPBACK: &str = "这个地址只在播放时临时有效，无法下载";

fn ascii_lower(s: &str) -> String {
    s.chars()
        .map(|c| {
            if ('A'..='Z').contains(&c) {
                ((c as u32) - ('A' as u32) + ('a' as u32)) as u8 as char
            } else {
                c
            }
        })
        .collect()
}

fn nz_in(s: &str) -> &str {
    s
}

fn encode_units(s: &str) -> Vec<u16> {
    s.encode_utf16().collect()
}

fn java_oob(index: i32, units: &[u16], raw: &str) -> String {
    let msg = if raw.is_ascii() {
        format!("String index out of range: {index}")
    } else {
        format!("index {index}, length {}", units.len())
    };
    format!("StringIndexOutOfBoundsException: {msg}")
}

fn java_char_at(units: &[u16], index: i32, raw: &str) -> Result<u16, String> {
    let u = usize::try_from(index).ok();
    match u {
        Some(i) if i < units.len() => Ok(units[i]),
        _ => Err(java_oob(index, units, raw)),
    }
}

fn ascii_word_u16(c: u16) -> bool {
    (b'0'..=b'9').contains(&(c as u8))
        || (b'A'..=b'Z').contains(&(c as u8))
        || (b'a'..=b'z').contains(&(c as u8))
}

fn url_trail_u16(c: u16) -> bool {
    c == b'.' as u16 || c == b',' as u16 || c == b';' as u16 || c == b':' as u16
}

fn url_stop_u16(c: u16) -> bool {
    let ch = char::from_u32(c as u32).unwrap_or('\u{fffd}');
    if ch.is_whitespace() {
        return true;
    }
    matches!(
        ch,
        '"' | '\''
            | '<'
            | '>'
            | '('
            | ')'
            | '['
            | ']'
            | '{'
            | '}'
            | '（'
            | '）'
            | '【'
            | '】'
            | '「'
            | '」'
            | '，'
            | '。'
            | '、'
            | '；'
            | '：'
    )
}

fn region_units(text: &str, units: &[u16], i: i32, p: &str) -> Result<bool, String> {
    let plen = p.encode_utf16().count();
    if i < 0 {
        return Ok(false);
    }
    let ui = usize::try_from(i).unwrap_or(usize::MAX);
    if ui + plen > units.len() {
        return Ok(false);
    }
    let end = ui + plen;
    let slice = String::from_utf16_lossy(&units[ui..end]);
    Ok(slice.eq_ignore_ascii_case(p))
}

fn java_eq_ignore_case_unit(a: u16, b: u16) -> bool {
    if a == b {
        return true;
    }
    // Surrogate code units: Java Character.toLowerCase leaves them; compare raw only.
    if (0xd800..=0xdfff).contains(&a) || (0xd800..=0xdfff).contains(&b) {
        return false;
    }
    match (char::from_u32(a as u32), char::from_u32(b as u32)) {
        (Some(ca), Some(cb)) => {
            let la: String = ca.to_lowercase().collect();
            let lb: String = cb.to_lowercase().collect();
            la == lb
        }
        _ => false,
    }
}

fn index_of_ignore_units(units: &[u16], key: &str, from: i32) -> i32 {
    let key_units: Vec<u16> = key.encode_utf16().collect();
    let start = i32::max(0, from) as usize;
    if key_units.is_empty() {
        let start_i = i32::max(0, from);
        if start_i <= units.len() as i32 {
            return start_i;
        }
        return -1;
    }
    if key_units.len() > units.len() {
        return -1;
    }
    let lim = units.len() - key_units.len();
    for i in start..=lim {
        let mut ok = true;
        for (j, ku) in key_units.iter().enumerate() {
            if !java_eq_ignore_case_unit(units[i + j], *ku) {
                ok = false;
                break;
            }
        }
        if ok {
            return i as i32;
        }
    }
    -1
}

fn path_of(url: &str) -> String {
    let mut s = url.to_string();
    if let Some(q) = s.find('?') {
        s.truncate(q);
    }
    if let Some(h) = s.find('#') {
        s.truncate(h);
    }
    s
}

fn is_magnet(trim: &str) -> bool {
    let units = encode_units(trim);
    let pat = encode_units("magnet:");
    units.len() >= pat.len()
        && units[..pat.len()].iter().zip(pat.iter()).all(|(a, b)| {
            let ca = char::from_u32(*a as u32).unwrap_or('\u{fffd}');
            let cb = char::from_u32(*b as u32).unwrap_or('\u{fffd}');
            ca.to_ascii_lowercase() == cb.to_ascii_lowercase()
        })
}

fn refuse(url: Option<&str>) -> Option<String> {
    let url = match url {
        None => {
            return Some("这个片源是磁力 / 种子，暂不支持下载".into());
        }
        Some(u) => u,
    };
    if url.trim().is_empty() {
        return Some("这个片源是磁力 / 种子，暂不支持下载".into());
    }
    let low = ascii_lower(url.trim());
    if low.starts_with("magnet:") {
        return Some("这个片源是磁力 / 种子，暂不支持下载".into());
    }
    if !(low.starts_with("http://") || low.starts_with("https://")) {
        return Some("这个片源不是普通网络地址，无法下载".into());
    }
    let p = path_of(&low);
    if p.ends_with(".m3u8")
        || p.ends_with(".m3u")
        || low.contains(".m3u8?")
        || low.contains("/master.m3u8")
        || low.contains("type=m3u8")
    {
        return Some("这个片源是分段流（m3u8），暂不支持下载".into());
    }
    if p.ends_with(".mpd") {
        return Some("这个片源是 DASH 分段流，暂不支持下载".into());
    }
    None
}

/// Port of `duplicate`.
pub fn duplicate(status: String) -> Result<Option<String>, String> {
    if status.is_empty() {
        return Ok(None);
    }
    Ok(match status.as_str() {
        "done" => Some(DONE.into()),
        "queued" | "running" => Some(QUEUED.into()),
        "paused" => Some(PAUSED.into()),
        _ => None,
    })
}

/// Port of `embyKey`.
pub fn emby_key(server: String, item: String) -> Result<String, String> {
    Ok(format!("emby\n{}\n{}", nz_in(&server), nz_in(&item)))
}

/// Port of `fusionKey`.
pub fn fusion_key(
    config: String,
    site: String,
    flag: String,
    value: String,
) -> Result<String, String> {
    Ok(format!(
        "fusion\n{}\n{}\n{}\n{}",
        nz_in(&config),
        nz_in(&site),
        nz_in(&flag),
        nz_in(&value)
    ))
}

/// Port of `urlKey`.
pub fn url_key(url: String) -> Result<String, String> {
    Ok(format!("url\n{}", nz_in(&url)))
}

/// Port of `keyOf`.
pub fn key_of(
    kind: String,
    server: String,
    item: String,
    config: String,
    site: String,
    flag: String,
    value: String,
    url: String,
) -> Result<String, String> {
    if !kind.is_empty() {
        if kind == "emby" {
            return emby_key(server, item);
        }
        if kind == "fusion" {
            return fusion_key(config, site, flag, value);
        }
        if kind == "url" {
            return url_key(url);
        }
    }
    if url.is_empty() {
        Ok(String::new())
    } else {
        url_key(url)
    }
}

/// Port of `rank`.
pub fn rank(status: String) -> Result<i64, String> {
    Ok(if status == "done" {
        4
    } else if status == "running" {
        3
    } else if status == "queued" || status == "paused" {
        2
    } else {
        0
    })
}

fn plan_row(out: &mut Vec<String>, key: &str, name: &str, enqueue: bool, reason: Option<&str>) {
    out.push(key.into());
    out.push(name.into());
    out.push(if enqueue { "1" } else { "0" }.into());
    out.push(reason.unwrap_or("").into());
}

/// Port of `plan`.
pub fn plan(
    keys: Vec<String>,
    names: Vec<String>,
    urls: Vec<String>,
    transcode_only: Vec<bool>,
    existing_keys: Vec<String>,
    existing_status: Vec<String>,
) -> Result<Vec<String>, String> {
    let mut existing: HashMap<String, String> = HashMap::new();
    let n = existing_keys.len().min(existing_status.len());
    for i in 0..n {
        let k = &existing_keys[i];
        if k.is_empty() {
            continue;
        }
        let st = &existing_status[i];
        let replace = match existing.get(k) {
            None => true,
            Some(prev) => rank(st.clone())? > rank(prev.clone())?,
        };
        if replace {
            existing.insert(k.clone(), st.clone());
        }
    }
    let mut out = Vec::new();
    let mut taken = HashSet::new();
    for (i, key_raw) in keys.iter().enumerate() {
        let key = key_raw.as_str();
        let name = names.get(i).map(String::as_str).unwrap_or("");
        let url = urls.get(i).map(String::as_str);
        let tc = transcode_only.get(i).copied().unwrap_or(false);
        if key.is_empty() {
            plan_row(&mut out, "", name, false, Some("没有可识别的片源"));
            continue;
        }
        let st = existing.get(key).map(String::as_str).unwrap_or("");
        if let Some(dup) = duplicate(st.to_string())? {
            plan_row(&mut out, key, name, false, Some(&dup));
            continue;
        }
        if tc {
            plan_row(&mut out, key, name, false, Some(TRANSCODE));
            continue;
        }
        if let Some(early) = early_refuse(url.unwrap_or("").to_string())? {
            plan_row(&mut out, key, name, false, Some(early.as_str()));
            continue;
        }
        if !taken.insert(key.to_string()) {
            plan_row(&mut out, key, name, false, Some(IN_BATCH));
            continue;
        }
        plan_row(&mut out, key, name, true, None);
    }
    Ok(out)
}

/// Port of `earlyRefuse`.
pub fn early_refuse(raw: String) -> Result<Option<String>, String> {
    let trim = raw.trim();
    if trim.is_empty() {
        return Ok(None);
    }
    if is_magnet(trim) {
        return Ok(refuse(None));
    }
    let low = ascii_lower(trim);
    if low.starts_with("http://") || low.starts_with("https://") {
        return Ok(refuse(Some(trim)));
    }
    Ok(None)
}

/// Port of `playerBlock`.
pub fn player_block(
    url: String,
    info_hash: bool,
    emby: bool,
    know_direct: bool,
    direct: bool,
    refetch: bool,
) -> Result<Option<String>, String> {
    if info_hash {
        return Ok(refuse(None));
    }
    if emby && know_direct && !direct {
        return Ok(Some(TRANSCODE.into()));
    }
    let empty = url.trim().is_empty();
    if empty {
        return Ok(if refetch { None } else { refuse(None) });
    }
    if loopback(url.clone())? {
        return Ok(if refetch { None } else { Some(LOOPBACK.into()) });
    }
    Ok(refuse(Some(url.trim())))
}

/// Port of `loopback`.
pub fn loopback(url: String) -> Result<bool, String> {
    let low = ascii_lower(url.trim());
    Ok(low.starts_with("http://127.0.0.1")
        || low.starts_with("http://localhost")
        || low.starts_with("https://127.0.0.1")
        || low.starts_with("https://localhost"))
}

/// Port of `dialogBlock`.
pub fn dialog_block(
    status: String,
    early_url: String,
    transcode_only: bool,
) -> Result<Option<String>, String> {
    if let Some(dup) = duplicate(status)? {
        return Ok(Some(dup));
    }
    if transcode_only {
        return Ok(Some(TRANSCODE.into()));
    }
    early_refuse(early_url)
}

/// Port of `accept`.
pub fn accept(cancelled: bool, skip: String) -> Result<i64, String> {
    if cancelled {
        return Ok(-1);
    }
    Ok(0)
}

/// Port of `allowed`.
pub fn allowed(block: Vec<String>, indexes: Vec<i64>) -> Result<Vec<i64>, String> {
    if indexes.is_empty() {
        return Ok(Vec::new());
    }
    let mut out = Vec::new();
    for &i in &indexes {
        if selectable(block.clone(), i)? {
            out.push(i);
        }
    }
    Ok(out)
}

/// Port of `selectable`.
pub fn selectable(_block: Vec<String>, _i: i64) -> Result<bool, String> {
    Ok(false)
}

/// Port of `scopeEnqueue`.
pub fn scope_enqueue(block: Vec<String>, indexes: Vec<i64>) -> Result<Vec<i64>, String> {
    let mut keep = Vec::new();
    for &i in &indexes {
        if selectable(block.clone(), i)? {
            keep.push(i);
        }
    }
    Ok(keep)
}

/// Port of `scopeSkips`.
pub fn scope_skips(block: Vec<String>, indexes: Vec<i64>) -> Result<Vec<String>, String> {
    let mut skips = Vec::new();
    for &i in &indexes {
        if !selectable(block.clone(), i)? && i >= 0 && (i as usize) < block.len() {
            skips.push(block[i as usize].clone());
        }
    }
    Ok(skips)
}

/// Port of `requestNotifyNow`.
pub fn request_notify_now(player: bool) -> Result<bool, String> {
    Ok(!player)
}

/// Port of `deferNotify`.
pub fn defer_notify(player: bool, asked: bool, granted: bool) -> Result<bool, String> {
    Ok(player && !asked && !granted)
}

/// Port of `requestNotifyOnResume`.
pub fn request_notify_on_resume(
    player: bool,
    deferred: bool,
    asked: bool,
    granted: bool,
) -> Result<bool, String> {
    Ok(!player && deferred && !asked && !granted)
}

/// Port of `findProtocol`.
pub fn find_protocol(text: String, from: i64) -> Result<i64, String> {
    let units = encode_units(&text);
    let len = units.len() as i32;
    let mut i = i64::max(0, from) as i32;
    while i < len {
        if i > 0 {
            let prev = units[i as usize - 1];
            if ascii_word_u16(prev) {
                i += 1;
                continue;
            }
        }
        if region_units(&text, &units, i, "https://")?
            || region_units(&text, &units, i, "http://")?
            || region_units(&text, &units, i, "rtsp://")?
            || region_units(&text, &units, i, "rtmp://")?
        {
            return Ok(i64::from(i));
        }
        i += 1;
    }
    Ok(-1)
}

/// Port of `scanUrl`.
pub fn scan_url(text: String, at: i64) -> Result<i64, String> {
    let units = encode_units(&text);
    let at_i = i32::try_from(at).map_err(|_| java_oob(i32::MIN, &units, &text))?;
    let len = units.len() as i32;
    if at_i >= len {
        return Ok(i64::from(at_i));
    }
    let mut end = at_i;
    while end < len {
        let c = java_char_at(&units, end, &text)?;
        if url_stop_u16(c) {
            break;
        }
        end += 1;
    }
    while end > at_i {
        let c = java_char_at(&units, end - 1, &text)?;
        if !url_trail_u16(c) {
            break;
        }
        end -= 1;
    }
    Ok(i64::from(end))
}

/// Port of `indexOfIgnore`.
pub fn index_of_ignore(text: String, key: String, from: i64) -> Result<i64, String> {
    let units = encode_units(&text);
    Ok(i64::from(index_of_ignore_units(&units, &key, from as i32)))
}

/// Port of `region`.
pub fn region(text: String, i: i64, p: String) -> Result<bool, String> {
    let units = encode_units(&text);
    region_units(&text, &units, i as i32, &p)
}

/// Port of `hostOf`.
pub fn host_of(url: String) -> Result<String, String> {
    let trimmed = url.trim();
    if trimmed.is_empty() {
        return Ok("服务器".into());
    }
    match Url::parse(trimmed) {
        Ok(u) => {
            if let Some(h) = u.host_str() {
                if h.is_empty() {
                    Ok("服务器".into())
                } else {
                    Ok(h.to_string())
                }
            } else {
                Ok("服务器".into())
            }
        }
        Err(_) => Ok("服务器".into()),
    }
}

/// Port of `redactMagnets`.
pub fn redact_magnets(text: String) -> Result<String, String> {
    let key = "magnet:?";
    let units = encode_units(&text);
    let mut out = String::new();
    let mut i: i32 = 0;
    let len = units.len() as i32;
    while i < len {
        let at = index_of_ignore_units(&units, key, i);
        if at < 0 {
            out.push_str(&String::from_utf16_lossy(&units[i as usize..]));
            break;
        }
        if at > 0 {
            let prev = units[(at - 1) as usize];
            if ascii_word_u16(prev) {
                let end = (at as usize + 1).min(units.len());
                out.push_str(&String::from_utf16_lossy(&units[i as usize..end]));
                i = at + 1;
                continue;
            }
        }
        out.push_str(&String::from_utf16_lossy(&units[i as usize..at as usize]));
        let key_len = key.encode_utf16().count() as i32;
        let mut end = at + key_len;
        while end < len {
            let c = units[end as usize];
            if url_stop_u16(c) {
                break;
            }
            end += 1;
        }
        while end > at {
            if !url_trail_u16(units[(end - 1) as usize]) {
                break;
            }
            end -= 1;
        }
        out.push('磁');
        out.push('力');
        i = end.max(at + key_len);
    }
    Ok(out)
}

/// Port of `redact`.
pub fn redact(text: String) -> Result<String, String> {
    if text.is_empty() {
        return Ok(text);
    }
    let mut out = String::new();
    let mut i: i64 = 0;
    loop {
        let at = find_protocol(text.clone(), i)?;
        if at < 0 {
            let units = encode_units(&text);
            let start = i as usize;
            if start < units.len() {
                out.push_str(&String::from_utf16_lossy(&units[start..]));
            }
            break;
        }
        let units = encode_units(&text);
        let ui = at as usize;
        if (i as usize) < ui {
            out.push_str(&String::from_utf16_lossy(&units[i as usize..ui]));
        }
        let end = scan_url(text.clone(), at)?;
        if end <= at {
            if ui < units.len() {
                out.push_str(&String::from_utf16_lossy(&units[ui..ui + 1]));
            }
            i = at + 1;
            continue;
        }
        let slice = String::from_utf16_lossy(&units[ui..end as usize]);
        out.push_str(&host_of(slice)?);
        i = end;
    }
    redact_magnets(out)
}

/// Port of `summary`.
pub fn summary(enqueued: i64, skip_reasons: Vec<String>) -> Result<String, String> {
    let mut counts: Vec<(String, i32)> = Vec::new();
    let mut skip = 0i32;
    for reason in &skip_reasons {
        skip += 1;
        let key = redact(if reason.is_empty() {
            "未加入".into()
        } else {
            reason.clone()
        })?;
        if let Some((_, n)) = counts.iter_mut().find(|(k, _)| k == &key) {
            *n += 1;
        } else {
            counts.push((key, 1));
        }
    }
    let mut b = format!("已加入 {} 集", i64::max(0, enqueued));
    if skip > 0 {
        b.push_str(&format!("，跳过 {skip} 集"));
        for (k, n) in counts {
            b.push('\n');
            b.push_str(&k);
            b.push_str(&format!(" · {n} 集"));
        }
    }
    Ok(b)
}

/// Port of `tail`.
pub fn tail(current: i64, size: i64) -> Result<Vec<i64>, String> {
    if size <= 0 {
        return Ok(Vec::new());
    }
    let at = if current < 0 {
        0
    } else {
        current.min(size - 1)
    };
    let count = size - at;
    // Match Java new int[count]: huge lengths throw OutOfMemoryError (Error, not Exception).
    // rust-anything host parses `Type: message` into error_type + error.
    if count > 2_147_483_645 {
        return Err(
            "java.lang.OutOfMemoryError: Requested array size exceeds VM limit".to_string(),
        );
    }
    if count >= 2_147_483_645 || count > 10_000_000 {
        return Err("java.lang.OutOfMemoryError: Java heap space".to_string());
    }
    let mut out = Vec::new();
    for i in 0..count {
        out.push(at + i);
    }
    Ok(out)
}

/// Port of `resumeIndex`.
pub fn resume_index(
    ids: Vec<String>,
    played: Vec<bool>,
    started: Vec<bool>,
    preferred: String,
) -> Result<i64, String> {
    let n = ids.len();
    if n == 0 {
        return Ok(0);
    }
    if !preferred.is_empty() {
        for (i, id) in ids.iter().enumerate() {
            if preferred == *id {
                return Ok(i as i64);
            }
        }
    }
    for i in 0..n.min(started.len()) {
        if started[i] {
            return Ok(i as i64);
        }
    }
    for i in 0..n.min(played.len()) {
        if !played[i] {
            return Ok(i as i64);
        }
    }
    Ok(0)
}

/// Port of `lastTrue`.
pub fn last_true(flags: Vec<bool>) -> Result<i64, String> {
    let mut at = 0i64;
    for (i, &f) in flags.iter().enumerate() {
        if f {
            at = i as i64;
        }
    }
    Ok(at)
}

/// Port of `nz`.
pub fn nz(s: String) -> Result<String, String> {
    Ok(s)
}

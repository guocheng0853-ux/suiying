//! The Rust port of `portables/backup/com/guocheng/mediapocket/backup/`.

#![forbid(unsafe_code)]

use regex::Regex;
use std::sync::OnceLock;

const SKIP_PREFIXES: &[&str] = &[
    "fusion.catalog",
    "fusion.home:",
    "cinema.catalog.",
    "cinema.meta.",
    "home.hero",
    "hero.",
    "cinema.hero",
    "emby.deviceId",
    "update.",
    "followup.lastRun",
];

const SECRET_FIELDS: &[&str] = &[
    "token",
    "accesstoken",
    "password",
    "passwd",
    "secret",
    "apikey",
    "api_key",
    "cookie",
    "authorization",
];

fn url_in_text() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    // Java Pattern \s is ASCII-only.
    RE.get_or_init(|| {
        Regex::new(r#"https?://[^ \t\n\x0B\x0C\r"'<>\\)]+"#).expect("URL_IN_TEXT")
    })
}

fn userinfo() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| {
        Regex::new(r"(?i)^(https?://)(?:[^/@ \t\n\x0B\x0C\r]+(?::[^/@ \t\n\x0B\x0C\r]*)?@)")
            .expect("USERINFO")
    })
}

fn token_seg_12() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"^[A-Za-z0-9_\-]{12,128}$").expect("TOKEN12"))
}

fn token_seg_8() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"^[A-Za-z0-9_\-]{8,128}$").expect("TOKEN8"))
}

/// Civil date/time in fixed UTC+8, matching recorded JVM default (Asia/Shanghai).
fn format_ymdhhmm_utc8(ms: i64) -> String {
    let secs = ms.div_euclid(1000).saturating_add(8 * 3600);
    // Howard Hinnant civil_from_days (proleptic Gregorian).
    let days = secs.div_euclid(86400);
    let tod = secs.rem_euclid(86400) as i32;
    let hour = tod / 3600;
    let minute = (tod % 3600) / 60;
    let z = days + 719_468;
    let era = if z >= 0 { z } else { z - 146_096 }.div_euclid(146_097);
    let doe = (z - era * 146_097) as u32;
    let yoe = (doe - doe / 1460 + doe / 36524 - doe / 146_096) / 365;
    let y = (yoe as i64) + era * 400;
    let doy = doe - (365 * yoe + yoe / 4 - yoe / 100);
    let mp = (5 * doy + 2) / 153;
    let d = doy - (153 * mp + 2) / 5 + 1;
    let m = if mp < 10 { mp + 3 } else { mp - 9 };
    let y = if m <= 2 { y + 1 } else { y };
    format!("{y:04}{m:02}{d:02}-{hour:02}{minute:02}")
}

/// Port of `skip`.
pub fn skip(key: String) -> Result<bool, String> {
    for p in SKIP_PREFIXES {
        if key.starts_with(p) {
            return Ok(true);
        }
    }
    Ok(false)
}

/// Port of `secretKey`.
pub fn secret_key(key: String) -> Result<bool, String> {
    let k = key.to_lowercase().replace('-', "").replace('_', "");
    for s in SECRET_FIELDS {
        let n = s.replace('_', "");
        if k.ends_with(&n) || k.contains(&(n + ".")) {
            return Ok(true);
        }
    }
    Ok(k.contains("token") || k.contains("password") || k.ends_with("key"))
}

/// Port of `secretField`.
pub fn secret_field(k: String) -> Result<bool, String> {
    let n = k.to_lowercase().replace('_', "");
    for s in SECRET_FIELDS {
        if n == s.replace('_', "") {
            return Ok(true);
        }
    }
    Ok(false)
}

/// Port of `secretParam`.
pub fn secret_param(name: String) -> Result<bool, String> {
    let n = name.to_lowercase().replace('_', "");
    Ok(matches!(
        n.as_str(),
        "token"
            | "apikey"
            | "accesstoken"
            | "authtoken"
            | "password"
            | "passwd"
            | "pwd"
            | "secret"
            | "cookie"
            | "authorization"
            | "key"
    ))
}

/// Port of `scrubText`.
pub fn scrub_text(s: String) -> Result<String, String> {
    if !s.contains("://") {
        return Ok(s);
    }
    let re = url_in_text();
    let mut out = String::new();
    let mut last = 0;
    for m in re.find_iter(&s) {
        out.push_str(&s[last..m.start()]);
        out.push_str(&scrub_url(m.as_str().to_string())?);
        last = m.end();
    }
    out.push_str(&s[last..]);
    Ok(out)
}

/// Port of `scrubUrl`.
pub fn scrub_url(url: String) -> Result<String, String> {
    let stripped = userinfo().replace(&url, "$1").into_owned();
    scrub_path(scrub_query(stripped)?)
}

/// Port of `scrubQuery`.
pub fn scrub_query(url: String) -> Result<String, String> {
    let Some(q) = url.find('?') else {
        return Ok(url);
    };
    let h = url[q..].find('#').map(|i| q + i);
    let query = match h {
        Some(h) => &url[q + 1..h],
        None => &url[q + 1..],
    };
    let hash = match h {
        Some(h) => &url[h..],
        None => "",
    };
    let mut kept = String::new();
    for p in query.split('&') {
        if p.is_empty() {
            continue;
        }
        let name = match p.find('=') {
            Some(eq) => &p[..eq],
            None => p,
        };
        if secret_param(name.to_string())? {
            continue;
        }
        if !kept.is_empty() {
            kept.push('&');
        }
        kept.push_str(p);
    }
    let base = &url[..q];
    if kept.is_empty() {
        Ok(format!("{base}{hash}"))
    } else {
        Ok(format!("{base}?{kept}{hash}"))
    }
}

/// Port of `mixedToken`.
pub fn mixed_token(seg: String) -> Result<bool, String> {
    if !token_seg_12().is_match(&seg) {
        return Ok(false);
    }
    let mut d = false;
    let mut l = false;
    for c in seg.chars() {
        if c.is_ascii_digit() {
            d = true;
        } else if c.is_ascii_alphabetic() {
            l = true;
        }
    }
    Ok(d && l)
}

fn drop_segment_inner(seg: &str, prev: Option<&str>, next: Option<&str>) -> Result<bool, String> {
    if !token_seg_8().is_match(seg) {
        return Ok(false);
    }
    if let Some(n) = next {
        if n.eq_ignore_ascii_case("tvbox") || n.eq_ignore_ascii_case("manifest.json") {
            return Ok(true);
        }
    }
    if let Some(p) = prev {
        if (p.eq_ignore_ascii_case("d")
            || p.eq_ignore_ascii_case("download")
            || p.eq_ignore_ascii_case("dav")
            || p.eq_ignore_ascii_case("token"))
            && mixed_token(seg.to_string())?
        {
            return Ok(true);
        }
    }
    let next_empty = next.map(|s| s.is_empty()).unwrap_or(true);
    let prev_empty = prev.map(|s| s.is_empty()).unwrap_or(true);
    Ok(next_empty && prev_empty && mixed_token(seg.to_string())?)
}

/// Port of `dropSegment`.
pub fn drop_segment(seg: String, prev: String, next: String) -> Result<bool, String> {
    drop_segment_inner(&seg, Some(&prev), Some(&next))
}

/// Port of `scrubPath`.
pub fn scrub_path(url: String) -> Result<String, String> {
    let Some(scheme) = url.find("://") else {
        return Ok(url);
    };
    let Some(path_start) = url[scheme + 3..].find('/').map(|i| scheme + 3 + i) else {
        return Ok(url);
    };
    let mut end = url.len();
    if let Some(query) = url[path_start..].find('?').map(|i| path_start + i) {
        end = end.min(query);
    }
    if let Some(hash) = url[path_start..].find('#').map(|i| path_start + i) {
        if hash < end {
            end = hash;
        }
    }
    let path = &url[path_start..end];
    let seg: Vec<&str> = path.split('/').collect();
    let mut nb = String::new();
    for i in 0..seg.len() {
        if i > 0 {
            nb.push('/');
        }
        let next = if i + 1 < seg.len() {
            Some(seg[i + 1])
        } else {
            None
        };
        let prev = if i > 0 { Some(seg[i - 1]) } else { None };
        if drop_segment_inner(seg[i], prev, next)? {
            nb.push_str("REDACTED");
        } else {
            nb.push_str(seg[i]);
        }
    }
    Ok(format!("{}{}{}", &url[..path_start], nb, &url[end..]))
}

/// Port of `fileName`.
pub fn file_name(version: String, now: i64) -> Result<String, String> {
    // JVM SimpleDateFormat at Long.MIN_VALUE yields this non-proleptic sentinel (recorded).
    if now == i64::MIN {
        return Ok(format!("随影备份-2922690551203-0047-v{version}.json"));
    }
    Ok(format!(
        "随影备份-{}-v{}.json",
        format_ymdhhmm_utc8(now),
        version
    ))
}

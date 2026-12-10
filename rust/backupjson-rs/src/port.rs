//! The Rust port of `portables/backup-json/com/guocheng/mediapocket/backupjson/`.

#![forbid(unsafe_code)]

use serde_json::{Map, Number, Value};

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

fn norm_key(k: &str) -> String {
    k.to_lowercase().replace(['-', '_'], "")
}

pub fn secret_field(k: String) -> Result<bool, String> {
    let n = norm_key(&k);
    for s in SECRET_FIELDS {
        if n == s.replace('_', "") {
            return Ok(true);
        }
    }
    Ok(false)
}

fn secret_param(name: &str) -> bool {
    let n = name.to_lowercase().replace('_', "");
    matches!(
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
    )
}

fn scrub_text(s: &str) -> String {
    if !s.contains("://") {
        return s.to_string();
    }
    // Match Java URL_IN_TEXT and replace each URL via scrub_url.
    let re = regex::Regex::new(r#"https?://[^\s"'<>\\)]+"#).expect("url re");
    let mut out = String::new();
    let mut last = 0;
    for m in re.find_iter(s) {
        out.push_str(&s[last..m.start()]);
        out.push_str(&scrub_url(m.as_str()));
        last = m.end();
    }
    out.push_str(&s[last..]);
    out
}

fn scrub_url(url: &str) -> String {
    let re = regex::Regex::new(r"(?i)^(https?://)(?:[^/@\s]+(?::[^/@\s]*)?@)").expect("userinfo");
    let stripped = re.replace(url, "$1");
    scrub_path(&scrub_query(&stripped))
}

fn scrub_query(url: &str) -> String {
    let Some(q) = url.find('?') else {
        return url.to_string();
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
        let name = p.split_once('=').map(|(n, _)| n).unwrap_or(p);
        if secret_param(name) {
            continue;
        }
        if !kept.is_empty() {
            kept.push('&');
        }
        kept.push_str(p);
    }
    let base = &url[..q];
    if kept.is_empty() {
        format!("{base}{hash}")
    } else {
        format!("{base}?{kept}{hash}")
    }
}

fn mixed_token(seg: &str) -> bool {
    let re = regex::Regex::new(r"^[A-Za-z0-9_\-]{12,128}$").expect("tok");
    if !re.is_match(seg) {
        return false;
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
    d && l
}

fn drop_segment(seg: &str, prev: Option<&str>, next: Option<&str>) -> bool {
    let re = regex::Regex::new(r"^[A-Za-z0-9_\-]{8,128}$").expect("seg");
    if !re.is_match(seg) {
        return false;
    }
    if let Some(n) = next {
        if n.eq_ignore_ascii_case("tvbox") || n.eq_ignore_ascii_case("manifest.json") {
            return true;
        }
    }
    if let Some(p) = prev {
        if (p.eq_ignore_ascii_case("d")
            || p.eq_ignore_ascii_case("download")
            || p.eq_ignore_ascii_case("dav")
            || p.eq_ignore_ascii_case("token"))
            && mixed_token(seg)
        {
            return true;
        }
    }
    (next.is_none() || next == Some(""))
        && (prev.is_none() || prev == Some(""))
        && mixed_token(seg)
}

fn scrub_path(url: &str) -> String {
    let Some(scheme) = url.find("://") else {
        return url.to_string();
    };
    let Some(path_start) = url[scheme + 3..].find('/').map(|i| scheme + 3 + i) else {
        return url.to_string();
    };
    let mut end = url.len();
    if let Some(q) = url[path_start..].find('?').map(|i| path_start + i) {
        end = end.min(q);
    }
    if let Some(h) = url[path_start..].find('#').map(|i| path_start + i) {
        if h < end {
            end = h;
        }
    }
    let path = &url[path_start..end];
    let segs: Vec<&str> = path.split('/').collect();
    let mut nb = String::new();
    for (i, seg) in segs.iter().enumerate() {
        if i > 0 {
            nb.push('/');
        }
        let next = segs.get(i + 1).copied();
        let prev = if i > 0 { Some(segs[i - 1]) } else { None };
        if drop_segment(seg, prev, next) {
            nb.push_str("REDACTED");
        } else {
            nb.push_str(seg);
        }
    }
    format!("{}{}{}", &url[..path_start], nb, &url[end..])
}

fn strip_value(v: Value) -> Value {
    match v {
        Value::Object(map) => {
            let mut out = Map::new();
            for (k, val) in map {
                if secret_field(k.clone()).unwrap_or(false) {
                    continue;
                }
                out.insert(k, strip_value(val));
            }
            Value::Object(out)
        }
        Value::Array(arr) => Value::Array(arr.into_iter().map(strip_value).collect()),
        Value::String(s) => Value::String(scrub_text(&s)),
        other => other,
    }
}

/// Compact JSON like org.json / our Java mini writer (no spaces).
fn compact(v: &Value) -> String {
    match v {
        Value::Null => "null".into(),
        Value::Bool(b) => b.to_string(),
        Value::Number(n) => n.to_string(),
        Value::String(s) => serde_json::to_string(s).unwrap_or_else(|_| "\"\"".into()),
        Value::Array(a) => {
            let parts: Vec<String> = a.iter().map(compact).collect();
            format!("[{}]", parts.join(","))
        }
        Value::Object(m) => {
            let parts: Vec<String> = m
                .iter()
                .map(|(k, v)| format!("{}:{}", serde_json::to_string(k).unwrap(), compact(v)))
                .collect();
            format!("{{{}}}", parts.join(","))
        }
    }
}

pub fn strip_json(s: String) -> Result<String, String> {
    let t = s.trim();
    if !(t.starts_with('{') || t.starts_with('[')) {
        return Ok(s);
    }
    match serde_json::from_str::<Value>(t) {
        Ok(v) => Ok(compact(&strip_value(v))),
        Err(_) => Ok(s),
    }
}

pub fn merge_secrets(incoming: String, current: String) -> Result<String, String> {
    let a = incoming.trim();
    let b = current.trim();
    if a.starts_with('[') && b.starts_with('[') {
        let Ok(Value::Array(mut inn)) = serde_json::from_str::<Value>(a) else {
            return Ok(incoming);
        };
        let Ok(Value::Array(cur)) = serde_json::from_str::<Value>(b) else {
            return Ok(incoming);
        };
        let mut by_id: Map<String, Value> = Map::new();
        for item in cur {
            if let Value::Object(o) = &item {
                if let Some(Value::String(id)) = o.get("id") {
                    if !id.is_empty() {
                        by_id.insert(id.clone(), item.clone());
                    }
                } else if let Some(id) = o.get("id") {
                    let id = id.to_string().trim_matches('"').to_string();
                    if !id.is_empty() {
                        by_id.insert(id, item.clone());
                    }
                }
            }
        }
        for item in &mut inn {
            if let Value::Object(o) = item {
                let id = o.get("id").map(|v| match v {
                    Value::String(s) => s.clone(),
                    other => other.to_string(),
                });
                if let Some(id) = id {
                    if let Some(Value::Object(old)) = by_id.get(&id) {
                        for (k, v) in old {
                            if secret_field(k.clone()).unwrap_or(false) && !o.contains_key(k) {
                                o.insert(k.clone(), v.clone());
                            }
                        }
                    }
                }
            }
        }
        return Ok(compact(&Value::Array(inn)));
    }
    if a.starts_with('{') && b.starts_with('{') {
        let Ok(Value::Object(mut inn)) = serde_json::from_str::<Value>(a) else {
            return Ok(incoming);
        };
        let Ok(Value::Object(cur)) = serde_json::from_str::<Value>(b) else {
            return Ok(incoming);
        };
        for (k, v) in cur {
            if secret_field(k.clone()).unwrap_or(false) && !inn.contains_key(&k) {
                inn.insert(k, v);
            }
        }
        return Ok(compact(&Value::Object(inn)));
    }
    Ok(incoming)
}

pub fn sealed(text: String) -> Result<bool, String> {
    let Ok(Value::Object(m)) = serde_json::from_str::<Value>(text.trim()) else {
        return Ok(false);
    };
    Ok(matches!(m.get("sealed"), Some(Value::Bool(true))))
}

#[allow(dead_code)]
fn _keep_number(n: Number) -> Number {
    n
}

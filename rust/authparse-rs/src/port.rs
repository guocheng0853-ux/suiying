//! The Rust port of `portables/auth-parse/com/guocheng/mediapocket/authparse/`.

#![forbid(unsafe_code)]

use regex::Regex;
use serde_json::{Map, Value, json};
use std::sync::OnceLock;

fn digest_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    // Java `\w` without UNICODE_CHARACTER_CLASS is ASCII `[A-Za-z0-9_]`.
    RE.get_or_init(|| Regex::new(r#"([A-Za-z0-9_]+)=(?:"([^"]*)"|([^,\s"]+))"#).expect("digest re"))
}

/// Port of `parseDigestFlat`.
pub fn parse_digest_flat(header: String) -> Result<Vec<String>, String> {
    let mut out = Vec::new();
    for caps in digest_re().captures_iter(header.trim()) {
        let key = caps.get(1).map(|m| m.as_str()).unwrap_or("");
        // group(2) quoted, else group(3) bare — Java treats empty string as non-null.
        let value = if caps.get(2).is_some() {
            caps.get(2).unwrap().as_str().trim()
        } else if caps.get(3).is_some() {
            caps.get(3).unwrap().as_str().trim()
        } else {
            continue;
        };
        out.push(key.to_string());
        out.push(value.to_string());
    }
    Ok(out)
}

/// Port of `parseDigest` (LinkedHashMap → ordered JSON object).
pub fn parse_digest(header: String) -> Result<Value, String> {
    let flat = parse_digest_flat(header)?;
    let mut map = Map::new();
    let mut i = 0;
    while i + 1 < flat.len() {
        map.insert(flat[i].clone(), json!(flat[i + 1]));
        i += 2;
    }
    Ok(Value::Object(map))
}

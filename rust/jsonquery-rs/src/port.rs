//! The Rust port of `portables/json-query/com/guocheng/mediapocket/jsonquery/`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

use serde_json::Value;

/// Port of `isObj` (`portables/json-query/com/guocheng/mediapocket/jsonquery/JsonQueryRules.java:11`).
pub fn is_obj(json: String) -> Result<bool, String> {
    let trimmed = json.trim_start();
    Ok(trimmed.starts_with('{'))
}

/// Port of `isArray` (`portables/json-query/com/guocheng/mediapocket/jsonquery/JsonQueryRules.java:18`).
pub fn is_array(json: String) -> Result<bool, String> {
    let trimmed = json.trim_start();
    Ok(trimmed.starts_with('['))
}

/// Port of `isEmpty` (`portables/json-query/com/guocheng/mediapocket/jsonquery/JsonQueryRules.java:25`).
pub fn is_empty(json: String, key: String) -> Result<bool, String> {
    let v: Value = serde_json::from_str(&json).map_err(|e| e.to_string())?;
    let obj = match v.as_object() {
        Some(o) => o,
        None => return Ok(true),
    };
    let val = match obj.get(&key) {
        Some(v) => v,
        None => return Ok(true),
    };
    Ok(match val {
        Value::String(s) => s.is_empty(),
        Value::Array(a) => a.is_empty(),
        Value::Object(o) => o.is_empty(),
        Value::Null => true,
        _ => false,
    })
}

/// Port of `safeString` (`portables/json-query/com/guocheng/mediapocket/jsonquery/JsonQueryRules.java:35`).
pub fn safe_string(json: String, key: String) -> Result<String, String> {
    let v: Value = serde_json::from_str(&json).map_err(|e| e.to_string())?;
    let obj = match v.as_object() {
        Some(o) => o,
        None => return Ok(String::new()),
    };
    let val = match obj.get(&key) {
        Some(v) => v,
        None => return Ok(String::new()),
    };
    Ok(match val {
        Value::String(s) => s.clone(),
        _ => val.to_string(),
    })
}

/// Port of `safeListString` (`portables/json-query/com/guocheng/mediapocket/jsonquery/JsonQueryRules.java:45`).
pub fn safe_list_string(json: String, key: String) -> Result<String, String> {
    let v: Value = serde_json::from_str(&json).map_err(|e| e.to_string())?;
    let obj = match v.as_object() {
        Some(o) => o,
        None => return Ok("[]".to_string()),
    };
    let val = match obj.get(&key) {
        Some(v) => v,
        None => return Ok("[]".to_string()),
    };
    Ok(match val {
        Value::Array(_) => val.to_string(),
        _ => "[]".to_string(),
    })
}

/// Port of `toMap` (`portables/json-query/com/guocheng/mediapocket/jsonquery/JsonQueryRules.java:55`).
pub fn to_map(json: String) -> Result<String, String> {
    let v: Value = serde_json::from_str(&json).map_err(|e| e.to_string())?;
    let obj = match v.as_object() {
        Some(o) => o,
        None => return Ok("{}".to_string()),
    };
    let mut map = serde_json::Map::new();
    for (k, val) in obj {
        map.insert(k.clone(), val.clone());
    }
    Ok(Value::Object(map).to_string())
}

/// Port of `safeListElement` (`portables/json-query/com/guocheng/mediapocket/jsonquery/JsonQueryRules.java:65`).
pub fn safe_list_element(json: String, key: String, index: i64) -> Result<String, String> {
    let v: Value = serde_json::from_str(&json).map_err(|e| e.to_string())?;
    let obj = match v.as_object() {
        Some(o) => o,
        None => return Ok("null".to_string()),
    };
    let val = match obj.get(&key) {
        Some(v) => v,
        None => return Ok("null".to_string()),
    };
    let arr = match val.as_array() {
        Some(a) => a,
        None => return Ok("null".to_string()),
    };
    let idx = index as usize;
    if idx >= arr.len() {
        return Ok("null".to_string());
    }
    Ok(arr[idx].to_string())
}

/// Port of `safeObject` (`portables/json-query/com/guocheng/mediapocket/jsonquery/JsonQueryRules.java:75`).
pub fn safe_object(json: String, key: String) -> Result<String, String> {
    let v: Value = serde_json::from_str(&json).map_err(|e| e.to_string())?;
    let obj = match v.as_object() {
        Some(o) => o,
        None => return Ok("{}".to_string()),
    };
    let val = match obj.get(&key) {
        Some(v) => v,
        None => return Ok("{}".to_string()),
    };
    Ok(match val {
        Value::Object(_) => val.to_string(),
        _ => "{}".to_string(),
    })
}

/// Port of `parseJson` (`portables/json-query/com/guocheng/mediapocket/jsonquery/JsonQueryRules.java:85`).
pub fn parse_json(json: String) -> Result<String, String> {
    let v: Value = serde_json::from_str(&json).map_err(|e| e.to_string())?;
    Ok(v.to_string())
}

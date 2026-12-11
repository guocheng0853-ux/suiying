//! The Rust port of `portables/json-check/com/guocheng/mediapocket/jsoncheck/`.

#![forbid(unsafe_code)]

/// Port of `isObj` — match org.json.JSONObject constructor success.
pub fn is_obj(text: String) -> Result<bool, String> {
    if text.is_empty() {
        return Ok(false);
    }
    Ok(org_json_object_ok(&text))
}

/// Port of `isArray` — match org.json.JSONArray constructor success.
pub fn is_array(text: String) -> Result<bool, String> {
    if text.is_empty() {
        return Ok(false);
    }
    Ok(org_json_array_ok(&text))
}

fn org_json_object_ok(text: &str) -> bool {
    // org.json accepts the same grammar serde_json largely does for objects, but is more
    // permissive on a few edges. Prefer org.json-compatible parse via `json` crate? Use
    // serde_json first; for mismatches we refine from diff.
    match serde_json::from_str::<serde_json::Value>(text) {
        Ok(serde_json::Value::Object(_)) => true,
        Ok(_) => false,
        Err(_) => {
            // org.json.JSONObject also accepts bare objects after trim; try trim.
            let t = text.trim();
            if t.is_empty() || t == text {
                return false;
            }
            matches!(
                serde_json::from_str::<serde_json::Value>(t),
                Ok(serde_json::Value::Object(_))
            )
        }
    }
}

fn org_json_array_ok(text: &str) -> bool {
    match serde_json::from_str::<serde_json::Value>(text) {
        Ok(serde_json::Value::Array(_)) => true,
        Ok(_) => false,
        Err(_) => {
            let t = text.trim();
            if t.is_empty() || t == text {
                return false;
            }
            matches!(
                serde_json::from_str::<serde_json::Value>(t),
                Ok(serde_json::Value::Array(_))
            )
        }
    }
}

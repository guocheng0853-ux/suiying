//! The Rust port of `portables/install-defaults/com/guocheng/mediapocket/installdefaults/`.

#![forbid(unsafe_code)]

const SYSTEM: &str = "system";
const CLAY: &str = "clay";
const GOLD: &str = "gold";

/// Port of `normalize`.
pub fn normalize(stored: String) -> Result<String, String> {
    Ok(normalize_ref(&stored).to_string())
}

fn normalize_ref(stored: &str) -> &'static str {
    match stored {
        CLAY | "light" => CLAY,
        GOLD | "dark" => GOLD,
        _ => SYSTEM,
    }
}

/// Port of `effective`.
pub fn effective(stored: String, system_night: bool) -> Result<String, String> {
    let n = normalize_ref(&stored);
    if n == SYSTEM {
        Ok((if system_night { GOLD } else { CLAY }).to_string())
    } else {
        Ok(n.to_string())
    }
}

/// Port of `chooseFlat`.
pub fn choose_flat(already_used: bool, current_appearance: String) -> Result<Vec<String>, String> {
    let n = normalize_ref(&current_appearance);
    if already_used {
        let write = !n.eq(&current_appearance);
        Ok(vec![
            "0".to_string(),
            if write { "1" } else { "0" }.to_string(),
            n.to_string(),
        ])
    } else {
        Ok(vec!["1".to_string(), "1".to_string(), SYSTEM.to_string()])
    }
}

/// Port of `label`.
pub fn label(stored: String, system_night: bool) -> Result<String, String> {
    let n = normalize_ref(&stored);
    let e = if n == SYSTEM {
        if system_night { GOLD } else { CLAY }
    } else {
        n
    };
    let name = if e == CLAY {
        "暖白陶土"
    } else {
        "影院暗金"
    };
    if n == SYSTEM {
        Ok(format!("跟随系统 · 当前{name}"))
    } else {
        Ok(name.to_string())
    }
}

//! The Rust port of `portables/player-motion/com/guocheng/mediapocket/playermotion/`.

#![forbid(unsafe_code)]

pub fn chrome_in_ms() -> Result<i64, String> {
    Ok(280)
}

pub fn chrome_out_ms() -> Result<i64, String> {
    Ok(260)
}

pub fn controls_timeout_ms() -> Result<i64, String> {
    Ok(4000)
}

pub fn panel_in_ms() -> Result<i64, String> {
    Ok(220)
}

pub fn panel_out_ms() -> Result<i64, String> {
    Ok(180)
}

pub fn menu_dim_ms() -> Result<i64, String> {
    Ok(180)
}

pub fn menu_out_ms() -> Result<i64, String> {
    Ok(150)
}

pub fn menu_row_dp() -> Result<i64, String> {
    Ok(48)
}

pub fn menu_title_sp() -> Result<i64, String> {
    Ok(15)
}

pub fn menu_label_sp() -> Result<i64, String> {
    Ok(15)
}

pub fn menu_value_sp() -> Result<i64, String> {
    Ok(13)
}

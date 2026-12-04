//! The Rust port of `portables/glass/com/guocheng/mediapocket/glass/`.

#![forbid(unsafe_code)]

fn as_i32(v: i64) -> i32 {
    v as i32
}

/// Port of `dropDown`.
pub fn drop_down(
    screen_w: i64,
    screen_h: i64,
    menu_w: i64,
    anchor_right: i64,
    anchor_bottom: i64,
    edge: i64,
    gap: i64,
) -> Result<Vec<i32>, String> {
    let screen_w = as_i32(screen_w);
    let screen_h = as_i32(screen_h);
    let menu_w = as_i32(menu_w);
    let anchor_right = as_i32(anchor_right);
    let anchor_bottom = as_i32(anchor_bottom);
    let edge = as_i32(edge);
    let gap = as_i32(gap);
    let mut x = anchor_right - menu_w;
    x = edge.max(x.min(screen_w - menu_w - edge));
    let mut y = anchor_bottom + gap;
    let mut room = screen_h - y - edge;
    if room < screen_h / 3 {
        y = edge;
        room = screen_h - 2 * edge;
    }
    Ok(vec![x, y, 0i32.max(room)])
}

/// Port of `player`.
pub fn player(in_player: bool, paper: bool) -> Result<bool, String> {
    Ok(in_player && !paper)
}

/// Port of `tint`.
pub fn tint(blur: bool) -> Result<i32, String> {
    Ok(if blur {
        0x9E17_171A_u32 as i32
    } else {
        0xE617_171A_u32 as i32
    })
}

/// Port of `worstContrast`.
pub fn worst_contrast(blur: bool) -> Result<f64, String> {
    let t = tint(blur)? as u32;
    let alpha = ((t >> 24) & 0xff) as f64 / 255.0;
    let c = (t & 0xff) as f64;
    let mixed = (c * alpha + 255.0 * (1.0 - alpha)) / 255.0;
    let l = if mixed <= 0.03928 {
        mixed / 12.92
    } else {
        ((mixed + 0.055) / 1.055).powf(2.4)
    };
    Ok(1.05 / (l + 0.05))
}

/// Port of `sideWindow`.
pub fn side_window(screen_h: i64, panel_w: i64, edge_px: i64) -> Result<Vec<i32>, String> {
    let screen_h = as_i32(screen_h);
    let panel_w = as_i32(panel_w);
    let edge_px = as_i32(edge_px);
    if screen_h <= 0 || panel_w <= 0 {
        return Ok(vec![0, 0]);
    }
    Ok(vec![panel_w, 0i32.max(screen_h - 2 * edge_px)])
}

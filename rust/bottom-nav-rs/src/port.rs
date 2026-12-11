//! The Rust port of `portables/bottom-nav/com/guocheng/mediapocket/bottomnav/`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

const RAIL_MIN_DP: i32 = 600;
const PILL_HEIGHT_DP: i32 = 64;
const PILL_PAD_DP: i32 = 4;
const NAV_PAD_BOTTOM_DP: i32 = 8;
const PILL_CLEARANCE_DP: i32 = PILL_HEIGHT_DP + NAV_PAD_BOTTOM_DP + 12;
const PILL_KEYBOARD_DP: i32 = PILL_HEIGHT_DP + NAV_PAD_BOTTOM_DP;
const RAIL_WIDTH_DP: i32 = 80;
const RAIL_PAD_DP: i32 = 4;
const RAIL_LEFT_DP: i32 = 20;
const CONTENT_LEFT_DP: i32 = 112;
const PAGE_INSET_DP: i32 = 16;
const DETAIL_BOTTOM_DP: i32 = 24;
const LABEL_SP: i32 = 12;
const SLIDE_MS: i32 = 260;
const ICON_STROKE: f32 = 1.8;
const ICON_STROKE_LIT: f32 = 2.1;

const NIGHT_PAGE: i32 = 0xff0b0b0cu32 as i32;
const NIGHT_SURF: i32 = 0xff141416u32 as i32;
const NIGHT_MARK: i32 = 0xff2b2b2eu32 as i32;
const NIGHT_MARK_EDGE: i32 = 0x24f4f1ea_u32 as i32;
const NIGHT_INK: i32 = 0xfff4f1ea_u32 as i32;
const NIGHT_MUTED: i32 = 0xffa8a397_u32 as i32;
const NIGHT_EDGE: i32 = 0x1ff4f1ea;
const NIGHT_FOCUS: i32 = 0xffe0b25c_u32 as i32;
const NIGHT_SHADOW: i32 = 0x66000000;

const DAY_PAGE: i32 = 0xfffaf9f5_u32 as i32;
const DAY_SURF: i32 = 0xfffffefa_u32 as i32;
const DAY_MARK: i32 = 0xffe8e6dc_u32 as i32;
const DAY_MARK_EDGE: i32 = 0x66a58b74;
const DAY_INK: i32 = 0xff141413u32 as i32;
const DAY_MUTED: i32 = 0xff45423cu32 as i32;
const DAY_EDGE: i32 = 0x33a58b74;
const DAY_FOCUS: i32 = 0xffb5573a_u32 as i32;
const DAY_SHADOW: i32 = 0x243c2814;

const RAIL_SCRIM_ALPHA: i32 = 0xC0;
const RAIL_SCRIM_ALPHA_LIGHT: i32 = 0xE6;

fn ji(v: i64) -> i32 {
    v as i32
}

fn clamp01_f(t: f32) -> f32 {
    if t < 0f32 {
        0f32
    } else if t > 1f32 {
        1f32
    } else {
        t
    }
}

/// Java `Math.max(float, float)` — NaN propagates (unlike Rust `f32::max`).
fn java_max_f32(a: f32, b: f32) -> f32 {
    if a != a {
        return a;
    }
    if a >= b { a } else { b }
}

fn java_max_i(a: i32, b: i32) -> i32 {
    if a > b { a } else { b }
}

/// Port of `iconStroke` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:53`).
pub fn icon_stroke(lit: f64) -> Result<f64, String> {
    let lit = lit as f32;
    let u = clamp01_f(lit);
    Ok((ICON_STROKE + (ICON_STROKE_LIT - ICON_STROKE) * u) as f64)
}

/// Port of `indicator` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:59`).
pub fn indicator(
    vertical: bool,
    index: i64,
    count: i64,
    track: f64,
    cross: f64,
    pad: f64,
    inset: f64,
) -> Result<Vec<f64>, String> {
    let count = ji(count);
    let n = if count <= 0 { 1 } else { count };
    let i = kept_index_inner(index, n);
    let track = track as f32;
    let cross = cross as f32;
    let pad = pad as f32;
    let inset = inset as f32;
    let inner = java_max_f32(0f32, track - pad * 2f32);
    let slot = inner / n as f32;
    let along = pad + i as f32 * slot + inset;
    let size = java_max_f32(0f32, slot - inset * 2f32);
    let cross_pos = pad + inset;
    let cross_size = java_max_f32(0f32, cross - pad * 2f32 - inset * 2f32);
    let out = if vertical {
        [cross_pos, along, cross_size, size]
    } else {
        [along, cross_pos, size, cross_size]
    };
    Ok(out.into_iter().map(f64::from).collect())
}

fn kept_index_inner(index: i64, count: i32) -> i32 {
    if count <= 0 {
        return 0;
    }
    let index = ji(index);
    if index < 0 || index >= count {
        0
    } else {
        index
    }
}

/// Port of `lerp` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:70`).
pub fn lerp(
    ax: f64,
    ay: f64,
    aw: f64,
    ah: f64,
    bx: f64,
    by: f64,
    bw: f64,
    bh: f64,
    t: f64,
) -> Result<Vec<f64>, String> {
    let u = clamp01_f(t as f32);
    let ax = ax as f32;
    let ay = ay as f32;
    let aw = aw as f32;
    let ah = ah as f32;
    let bx = bx as f32;
    let by = by as f32;
    let bw = bw as f32;
    let bh = bh as f32;
    Ok(vec![
        f64::from(ax + (bx - ax) * u),
        f64::from(ay + (by - ay) * u),
        f64::from(aw + (bw - aw) * u),
        f64::from(ah + (bh - ah) * u),
    ])
}

/// Port of `markVisible` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:78`).
pub fn mark_visible(w: f64, h: f64) -> Result<bool, String> {
    Ok(w as f32 >= 1f32 && h as f32 >= 1f32)
}

/// Port of `railRightDp` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:82`).
pub fn rail_right_dp() -> Result<i64, String> {
    Ok((RAIL_LEFT_DP + RAIL_WIDTH_DP) as i64)
}

/// Port of `contentScreenLeftDp` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:86`).
pub fn content_screen_left_dp(rail: bool, safe_left_dp: i64) -> Result<i64, String> {
    Ok(ji(safe_left_dp) as i64 + content_left_dp(rail)?)
}

fn content_left_dp_inner(rail_visible: bool) -> i32 {
    if rail_visible {
        java_max_i(CONTENT_LEFT_DP, RAIL_LEFT_DP + RAIL_WIDTH_DP)
    } else {
        PAGE_INSET_DP
    }
}

/// Port of `fullBleedLeftMargin` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:90`).
pub fn full_bleed_left_margin(
    padding_left_px: i64,
    _rail_right_px: i64,
    _rail: bool,
) -> Result<i64, String> {
    Ok(-padding_left_px)
}

/// Port of `heroScreenLeft` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:94`).
pub fn hero_screen_left(padding_left_px: i64) -> Result<i64, String> {
    Ok(padding_left_px + full_bleed_left_margin(padding_left_px, 0, true)?)
}

/// Port of `rowStartPadding` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:98`).
pub fn row_start_padding(
    scroller_screen_left: i64,
    rail_right: i64,
    rail: bool,
) -> Result<i64, String> {
    if rail {
        Ok(java_max_i(0, ji(rail_right) - ji(scroller_screen_left)) as i64)
    } else {
        Ok(0)
    }
}

/// Port of `rowLeftMargin` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:102`).
pub fn row_left_margin(body_padding_left: i64, scroller_screen_left: i64) -> Result<i64, String> {
    Ok((ji(scroller_screen_left) - ji(body_padding_left)) as i64)
}

/// Port of `rowLeftMarginFor` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:106`).
pub fn row_left_margin_for(
    rail: bool,
    body_padding_left: i64,
    scroller_screen_left: i64,
) -> Result<i64, String> {
    if rail {
        row_left_margin(body_padding_left, scroller_screen_left)
    } else {
        Ok(0)
    }
}

/// Port of `rowStartPaddingFor` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:110`).
pub fn row_start_padding_for(
    rail: bool,
    scroller_screen_left: i64,
    rail_right: i64,
) -> Result<i64, String> {
    row_start_padding(scroller_screen_left, rail_right, rail)
}

/// Port of `rowRestScreenLeft` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:114`).
pub fn row_rest_screen_left(
    scroller_screen_left: i64,
    rail_right: i64,
    rail: bool,
) -> Result<i64, String> {
    Ok(scroller_screen_left + row_start_padding(scroller_screen_left, rail_right, rail)?)
}

/// Port of `railScrimAlpha` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:118`).
pub fn rail_scrim_alpha(day: bool) -> Result<i64, String> {
    Ok(if day {
        RAIL_SCRIM_ALPHA_LIGHT
    } else {
        RAIL_SCRIM_ALPHA
    } as i64)
}

fn surface_inner(day: bool) -> i32 {
    if day { DAY_SURF } else { NIGHT_SURF }
}

/// Port of `railSurface` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:122`).
pub fn rail_surface(day: bool) -> Result<i64, String> {
    let alpha = rail_scrim_alpha(day)? as i32;
    let surf = surface_inner(day);
    Ok(((alpha << 24) | (surf & 0xffffff)) as i64)
}

/// Port of `composite` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:126`).
pub fn composite(fg: i64, bg: i64) -> Result<i64, String> {
    let fg = ji(fg);
    let bg = ji(bg);
    let fg_u = fg as u32;
    let bg_u = bg as u32;
    let a = (fg_u >> 24) & 255;
    if a >= 255 {
        return Ok(((0xff000000u32 as i32) | (fg & 0xffffff)) as i64);
    }
    let inv = 255 - a;
    let r = ((((fg_u >> 16) & 255) * a + ((bg_u >> 16) & 255) * inv) / 255) as i32;
    let g = ((((fg_u >> 8) & 255) * a + ((bg_u >> 8) & 255) * inv) / 255) as i32;
    let b = (((fg_u & 255) * a + (bg_u & 255) * inv) / 255) as i32;
    Ok(((0xff000000u32 as i32) | (r << 16) | (g << 8) | b) as i64)
}

/// Port of `insideHit` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:136`).
pub fn inside_hit(
    rail: bool,
    x: f64,
    y: f64,
    view_w: f64,
    view_h: f64,
    min_px: f64,
) -> Result<bool, String> {
    let x = x as f32;
    let y = y as f32;
    let view_w = view_w as f32;
    let view_h = view_h as f32;
    let min_px = min_px as f32;
    if view_w <= 0f32 || view_h <= 0f32 {
        return Ok(false);
    }
    if !rail {
        return Ok(x >= 0f32 && y >= 0f32 && x <= view_w && y <= view_h);
    }
    if view_w < min_px || view_h < min_px {
        return Ok(x >= 0f32 && y >= 0f32 && x <= view_w && y <= view_h);
    }
    let left = (view_w - min_px) / 2f32;
    let top = (view_h - min_px) / 2f32;
    Ok(x >= left && x <= left + min_px && y >= top && y <= top + min_px)
}

/// Port of `useRail` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:145`).
pub fn use_rail(
    window_width_dp: i64,
    window_height_dp: i64,
    smallest_width_dp: i64,
) -> Result<bool, String> {
    let window_width_dp = ji(window_width_dp);
    let window_height_dp = ji(window_height_dp);
    let smallest_width_dp = ji(smallest_width_dp);
    if window_width_dp <= window_height_dp {
        return Ok(false);
    }
    if window_width_dp < RAIL_MIN_DP {
        return Ok(false);
    }
    if smallest_width_dp >= RAIL_MIN_DP {
        return Ok(true);
    }
    Ok(smallest_width_dp <= 0 && window_height_dp >= RAIL_MIN_DP)
}

/// Port of `keptIndex` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:152`).
pub fn kept_index(index: i64, count: i64) -> Result<i64, String> {
    Ok(kept_index_inner(index, ji(count)) as i64)
}

/// Port of `labelVisible` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:158`).
pub fn label_visible(_rail: bool, _selected: bool) -> Result<bool, String> {
    Ok(true)
}

/// Port of `labelSp` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:162`).
pub fn label_sp(_rail: bool) -> Result<i64, String> {
    Ok(LABEL_SP as i64)
}

/// Port of `contentLeftDp` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:166`).
pub fn content_left_dp(rail_visible: bool) -> Result<i64, String> {
    Ok(content_left_dp_inner(rail_visible) as i64)
}

/// Port of `contentBottomDp` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:170`).
pub fn content_bottom_dp(rail_visible: bool, detail: bool, keyboard: bool) -> Result<i64, String> {
    if detail {
        return Ok(DETAIL_BOTTOM_DP as i64);
    }
    if rail_visible {
        return Ok(if keyboard { 8 } else { DETAIL_BOTTOM_DP } as i64);
    }
    Ok(if keyboard {
        PILL_KEYBOARD_DP
    } else {
        PILL_CLEARANCE_DP
    } as i64)
}

/// Port of `bottomObstacle` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:176`).
pub fn bottom_obstacle(bar_bottom: i64, ime_bottom: i64) -> Result<i64, String> {
    Ok(java_max_i(0, java_max_i(ji(bar_bottom), ji(ime_bottom))) as i64)
}

/// Port of `pillBottomMarginDp` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:180`).
pub fn pill_bottom_margin_dp(safe_bottom_dp: i64) -> Result<i64, String> {
    Ok((ji(safe_bottom_dp) + NAV_PAD_BOTTOM_DP) as i64)
}

/// Port of `railLeftDp` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:184`).
pub fn rail_left_dp(safe_left_dp: i64) -> Result<i64, String> {
    Ok((ji(safe_left_dp) + RAIL_LEFT_DP) as i64)
}

/// Port of `railTop` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:188`).
pub fn rail_top(
    parent_height: i64,
    rail_height: i64,
    safe_top: i64,
    safe_bottom: i64,
) -> Result<i64, String> {
    let parent_height = ji(parent_height);
    let rail_height = ji(rail_height);
    let safe_top = ji(safe_top);
    let safe_bottom = ji(safe_bottom);
    let space = parent_height - safe_top - safe_bottom;
    if space <= rail_height {
        Ok(safe_top as i64)
    } else {
        Ok((safe_top + (space - rail_height) / 2) as i64)
    }
}

/// Port of `pillItemMinDp` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:194`).
pub fn pill_item_min_dp() -> Result<i64, String> {
    Ok((PILL_HEIGHT_DP - 2 * PILL_PAD_DP) as i64)
}

/// Port of `railItemWidthDp` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:198`).
pub fn rail_item_width_dp() -> Result<i64, String> {
    Ok((RAIL_WIDTH_DP - 2 * RAIL_PAD_DP) as i64)
}

/// Port of `railItemMinDp` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:202`).
pub fn rail_item_min_dp() -> Result<i64, String> {
    Ok(48)
}

/// Port of `page` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:206`).
pub fn page(day: bool) -> Result<i64, String> {
    Ok(if day { DAY_PAGE } else { NIGHT_PAGE } as i64)
}

/// Port of `surface` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:210`).
pub fn surface(day: bool) -> Result<i64, String> {
    Ok(surface_inner(day) as i64)
}

/// Port of `mark` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:214`).
pub fn mark(day: bool) -> Result<i64, String> {
    Ok(if day { DAY_MARK } else { NIGHT_MARK } as i64)
}

/// Port of `markEdge` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:218`).
pub fn mark_edge(day: bool) -> Result<i64, String> {
    Ok(if day { DAY_MARK_EDGE } else { NIGHT_MARK_EDGE } as i64)
}

/// Port of `ink` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:222`).
pub fn ink(day: bool) -> Result<i64, String> {
    Ok(if day { DAY_INK } else { NIGHT_INK } as i64)
}

/// Port of `muted` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:226`).
pub fn muted(day: bool) -> Result<i64, String> {
    Ok(if day { DAY_MUTED } else { NIGHT_MUTED } as i64)
}

/// Port of `edge` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:230`).
pub fn edge(day: bool) -> Result<i64, String> {
    Ok(if day { DAY_EDGE } else { NIGHT_EDGE } as i64)
}

/// Port of `focus` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:234`).
pub fn focus(day: bool) -> Result<i64, String> {
    Ok(if day { DAY_FOCUS } else { NIGHT_FOCUS } as i64)
}

/// Port of `shadow` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:238`).
pub fn shadow(day: bool) -> Result<i64, String> {
    Ok(if day { DAY_SHADOW } else { NIGHT_SHADOW } as i64)
}

/// Port of `drawsTvFocusRing` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:242`).
pub fn draws_tv_focus_ring(
    touch_mode: bool,
    text_field: bool,
    width: i64,
    inside_home_nav: bool,
) -> Result<bool, String> {
    Ok(!touch_mode && !text_field && width > 0 && !inside_home_nav)
}

/// Port of `motionEnabled` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:247`).
pub fn motion_enabled(
    animator_scale: f64,
    transition_scale: f64,
    window_scale: f64,
) -> Result<bool, String> {
    Ok(
        animator_scale as f32 > 0f32
            && transition_scale as f32 > 0f32
            && window_scale as f32 > 0f32,
    )
}

/// Port of `slideMs` (`portables/bottom-nav/com/guocheng/mediapocket/bottomnav/BottomNavRules.java:252`).
pub fn slide_ms(motion: bool) -> Result<i64, String> {
    Ok(if motion { SLIDE_MS } else { 0 } as i64)
}

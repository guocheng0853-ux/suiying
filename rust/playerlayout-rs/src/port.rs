//! The Rust port of `portables/player-layout/com/guocheng/mediapocket/playerlayout/`.

#![forbid(unsafe_code)]

const TOUCH_DP: i32 = 48;
const PILL_W_DP: i32 = 44;
const PILL_H_DP: i32 = 132;
const SEEK_DP: i32 = 3;
const SEEK_DRAG_DP: i32 = 4;
const THUMB_DP: i32 = 18;
const TIME_ROW_DP: i32 = TOUCH_DP;
const TIME_GAP_DP: i32 = 10;
const TRANSPORT_GAP_DP: i32 = 12;
const SIDE_GAP_DP: i32 = 16;
const MARGIN_DP: i32 = 16;
const TOP_H_DP: i32 = TOUCH_DP;
const TOP_GAP_DP: i32 = 4;
const TOP_BOTTOM_PAD_DP: i32 = 6;
const TITLE_GAP_DP: i32 = 4;
const DECODER_PAD_DP: i32 = 6;
const BOTTOM_TOP_PAD_DP: i32 = 12;
const BOTTOM_PAD_DP: i32 = 8;
const TRANSPORT_PAD_DP: i32 = 4;
const STATUS_SP: i32 = 11;
const DECODER_SP: i32 = 12;
const EPISODE_SP: i32 = 20;
const TIME_SP: i32 = 15;
const STATUS_ROW_DP: i32 = 26;
const STATUS_TOP_PAD_DP: i32 = 4;
const STATUS_NET_MAX_DP: i32 = 200;
const STATUS_TIME_HALF_DP: i32 = 120;
const EPISODE_LINE_EM: f32 = 1.35;
const SHOW_SPEED_PILL: bool = false;
const FLAT_LEN: usize = 5 + 22 * 4;

fn java_round_f32(x: f32) -> i32 {
    if x.is_nan() {
        return 0;
    }
    if x.is_infinite() {
        return if x.is_sign_positive() {
            i32::MAX
        } else {
            i32::MIN
        };
    }
    if x >= i32::MAX as f32 {
        return i32::MAX;
    }
    if x <= i32::MIN as f32 {
        return i32::MIN;
    }
    (x + 0.5f32).floor() as i32
}

fn java_max_i32(a: i32, b: i32) -> i32 {
    if a >= b { a } else { b }
}

fn java_min_i32(a: i32, b: i32) -> i32 {
    if a <= b { a } else { b }
}

fn dens(density: f64) -> f32 {
    let d = density as f32;
    if d <= 0f32 { 1f32 } else { d }
}

fn dp_i(density: f64, v: i32) -> i32 {
    java_round_f32(v as f32 * dens(density))
}

/// Port of `dp`.
pub fn dp(density: f64, v: i64) -> Result<i64, String> {
    Ok(i64::from(dp_i(density, v as i32)))
}

/// Port of `episodeLinePx`.
pub fn episode_line_px(density: f64) -> Result<i64, String> {
    let d = dens(density);
    Ok(i64::from(java_max_i32(
        1,
        java_round_f32(EPISODE_SP as f32 * d * EPISODE_LINE_EM),
    )))
}

/// Port of `statusY`.
pub fn status_y(density: f64, cut_t: i64) -> Result<i64, String> {
    Ok(i64::from(java_max_i32(
        dp_i(density, STATUS_TOP_PAD_DP),
        java_max_i32(0, cut_t as i32),
    )))
}

/// Port of `statusH`.
pub fn status_h(density: f64) -> Result<i64, String> {
    Ok(i64::from(dp_i(density, STATUS_ROW_DP)))
}

/// Port of `topY`.
pub fn top_y(density: f64, cut_t: i64) -> Result<i64, String> {
    Ok(status_y(density, cut_t)? + status_h(density)? + i64::from(dp_i(density, 2)))
}

/// Port of `topBarBottom`.
pub fn top_bar_bottom(density: f64, cut_t: i64) -> Result<i64, String> {
    Ok(top_y(density, cut_t)?
        + i64::from(dp_i(density, TOP_H_DP))
        + i64::from(dp_i(density, TOP_BOTTOM_PAD_DP)))
}

/// Port of `bottomPad`.
pub fn bottom_pad(density: f64, cut_b: i64) -> Result<i64, String> {
    Ok(i64::from(java_max_i32(
        dp_i(density, BOTTOM_PAD_DP),
        java_max_i32(0, cut_b as i32).wrapping_add(dp_i(density, BOTTOM_PAD_DP)),
    )))
}

/// Port of `bottomBarTop`.
pub fn bottom_bar_top(height: i64, density: f64, cut_b: i64) -> Result<i64, String> {
    let h = height as i32;
    let button_y = h
        .wrapping_sub(bottom_pad(density, cut_b)? as i32)
        .wrapping_sub(dp_i(density, TOUCH_DP));
    let time_y = button_y
        .wrapping_sub(dp_i(density, TRANSPORT_PAD_DP))
        .wrapping_sub(dp_i(density, TIME_ROW_DP));
    Ok(i64::from(
        time_y
            .wrapping_sub(episode_line_px(density)? as i32)
            .wrapping_sub(dp_i(density, BOTTOM_TOP_PAD_DP)),
    ))
}

/// Port of `sideMargin`.
pub fn side_margin(density: f64, cut_left: i64, cut_right: i64) -> Result<i64, String> {
    let base = dp_i(density, MARGIN_DP);
    let left = java_max_i32(
        base,
        java_max_i32(0, cut_left as i32).wrapping_add(dp_i(density, 8)),
    );
    let right = java_max_i32(
        base,
        java_max_i32(0, cut_right as i32).wrapping_add(dp_i(density, 8)),
    );
    Ok(i64::from(java_max_i32(left, right)))
}

fn put_box(out: &mut [i64], idx: usize, x: i32, y: i32, w: i32, h: i32) {
    let o = 5 + idx * 4;
    out[o] = i64::from(x);
    out[o + 1] = i64::from(y);
    out[o + 2] = i64::from(w);
    out[o + 3] = i64::from(h);
}

fn put_null(out: &mut [i64], idx: usize) {
    put_box(out, idx, -1, -1, -1, -1);
}

/// Port of `measureFlat`.
pub fn measure_flat(
    width: i64,
    height: i64,
    density: f64,
    cut_l: i64,
    cut_t: i64,
    cut_r: i64,
    cut_b: i64,
    prev_on: bool,
    next_on: bool,
    episodes_on: bool,
    dragging: bool,
    top_bottom: i64,
    bottom_top: i64,
    time_px: i64,
    status_px: i64,
    decoder_px: i64,
) -> Result<Vec<i64>, String> {
    let width = width as i32;
    let height = height as i32;
    let margin = side_margin(density, cut_l, cut_r)? as i32;
    let touch = dp_i(density, TOUCH_DP);
    let gap = dp_i(density, TRANSPORT_GAP_DP);
    let side_gap = dp_i(density, SIDE_GAP_DP);
    let y_top = top_y(density, cut_t)? as i32;
    let top_h = dp_i(density, TOP_H_DP);
    let tg = dp_i(density, TOP_GAP_DP);
    let gap_top = if top_bottom > 0 {
        top_bottom as i32
    } else {
        top_bar_bottom(density, cut_t)? as i32
    };
    let mut content_bottom = if bottom_top > 0 {
        bottom_top as i32
    } else {
        bottom_bar_top(i64::from(height), density, cut_b)? as i32
    };
    if content_bottom < gap_top.wrapping_add(touch) {
        content_bottom = java_min_i32(height, gap_top.wrapping_add(touch.wrapping_mul(3)));
    }
    let stack = touch.wrapping_mul(2).wrapping_add(side_gap);
    let stack_top = gap_top.wrapping_add(java_round_f32(
        java_max_i32(0, content_bottom.wrapping_sub(gap_top).wrapping_sub(stack)) as f32 * 0.30f32,
    ));
    let mut out = vec![0i64; FLAT_LEN];
    out[0] = i64::from(margin);
    out[1] = i64::from(touch);
    out[2] = i64::from(gap);
    out[3] = i64::from(dp_i(density, if dragging { SEEK_DRAG_DP } else { SEEK_DP }));
    out[4] = i64::from(dp_i(density, THUMB_DP));
    put_box(&mut out, 0, margin, stack_top, touch, touch);
    put_box(
        &mut out,
        1,
        margin,
        stack_top.wrapping_add(touch).wrapping_add(side_gap),
        touch,
        touch,
    );
    let pill_w = dp_i(density, PILL_W_DP);
    let pill_h = dp_i(density, PILL_H_DP);
    let speed_y = gap_top.wrapping_add(java_max_i32(
        0,
        content_bottom.wrapping_sub(gap_top).wrapping_sub(pill_h) / 2,
    ));
    if SHOW_SPEED_PILL {
        put_box(
            &mut out,
            2,
            width.wrapping_sub(margin).wrapping_sub(pill_w),
            speed_y,
            pill_w,
            pill_h,
        );
    } else {
        put_null(&mut out, 2);
    }
    let button_y = height
        .wrapping_sub(bottom_pad(density, cut_b)? as i32)
        .wrapping_sub(touch);
    let mut x = margin;
    if prev_on {
        put_box(&mut out, 3, x, button_y, touch, touch);
        x = x.wrapping_add(touch).wrapping_add(gap);
    } else {
        put_null(&mut out, 3);
    }
    put_box(&mut out, 4, x, button_y, touch, touch);
    x = x.wrapping_add(touch).wrapping_add(gap);
    if next_on {
        put_box(&mut out, 5, x, button_y, touch, touch);
    } else {
        put_null(&mut out, 5);
    }
    let mut rx = width.wrapping_sub(margin).wrapping_sub(touch);
    if episodes_on {
        put_box(&mut out, 8, rx, button_y, touch, touch);
        rx = rx.wrapping_sub(touch).wrapping_sub(gap);
    } else {
        put_null(&mut out, 8);
    }
    put_box(&mut out, 7, rx, button_y, touch, touch);
    rx = rx.wrapping_sub(touch).wrapping_sub(gap);
    put_box(&mut out, 6, rx, button_y, touch, touch);
    let mut cursor = width.wrapping_sub(margin).wrapping_sub(touch);
    put_box(&mut out, 15, cursor, y_top, touch, top_h);
    cursor = cursor.wrapping_sub(tg).wrapping_sub(touch);
    put_box(&mut out, 14, cursor, y_top, touch, top_h);
    cursor = cursor.wrapping_sub(tg).wrapping_sub(touch);
    put_box(&mut out, 13, cursor, y_top, touch, top_h);
    let dec_w = if decoder_px > 0 {
        decoder_px as i32
    } else {
        dp_i(density, DECODER_SP)
            .wrapping_add(dp_i(density, DECODER_PAD_DP).wrapping_mul(2))
            .wrapping_add(dp_i(density, 8))
    };
    cursor = cursor.wrapping_sub(tg).wrapping_sub(dec_w);
    put_box(&mut out, 12, cursor, y_top, dec_w, top_h);
    let st_w = if status_px > 0 {
        status_px as i32
    } else {
        dp_i(density, STATUS_SP).wrapping_mul(8)
    };
    cursor = cursor.wrapping_sub(tg).wrapping_sub(st_w);
    put_box(&mut out, 11, cursor, y_top, st_w, top_h);
    put_box(&mut out, 9, margin, y_top, touch, top_h);
    let title_x = margin
        .wrapping_add(touch)
        .wrapping_add(dp_i(density, TITLE_GAP_DP));
    let title_w = java_max_i32(0, cursor.wrapping_sub(tg).wrapping_sub(title_x));
    put_box(&mut out, 10, title_x, y_top, title_w, top_h);
    let time_h = dp_i(density, TIME_ROW_DP);
    let time_y = button_y
        .wrapping_sub(dp_i(density, TRANSPORT_PAD_DP))
        .wrapping_sub(time_h);
    let time_w = if time_px > 0 {
        time_px as i32
    } else {
        dp_i(density, TIME_SP).wrapping_mul(6)
    };
    put_box(&mut out, 17, margin, time_y, time_w, time_h);
    let seek_x = margin
        .wrapping_add(time_w)
        .wrapping_add(dp_i(density, TIME_GAP_DP));
    put_box(
        &mut out,
        18,
        seek_x,
        time_y,
        java_max_i32(0, width.wrapping_sub(margin).wrapping_sub(seek_x)),
        time_h,
    );
    let ep_h = episode_line_px(density)? as i32;
    put_box(
        &mut out,
        16,
        margin,
        time_y.wrapping_sub(ep_h),
        java_max_i32(0, width.wrapping_sub(margin.wrapping_mul(2))),
        ep_h,
    );
    let sw = dp_i(density, 180);
    let sh = dp_i(density, 32);
    put_box(
        &mut out,
        19,
        width.wrapping_sub(sw) / 2,
        height.wrapping_sub(sh) / 2,
        sw,
        sh,
    );
    let st_y = status_y(density, cut_t)? as i32;
    let st_h = status_h(density)? as i32;
    let half = dp_i(density, STATUS_TIME_HALF_DP);
    put_box(
        &mut out,
        20,
        width / 2 - half,
        st_y,
        half.wrapping_mul(2),
        st_h,
    );
    let net_w = dp_i(density, STATUS_NET_MAX_DP);
    put_box(
        &mut out,
        21,
        java_max_i32(0, width.wrapping_sub(margin).wrapping_sub(net_w)),
        st_y,
        net_w,
        st_h,
    );
    Ok(out)
}

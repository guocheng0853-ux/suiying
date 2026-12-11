//! The Rust port of `portables/home-hero/com/guocheng/mediapocket/homehero/`.

#![forbid(unsafe_code)]

/// Java `Math.round(float)` = `(int) Math.floor(a + 0.5f)`.
fn java_round_f32(a: f32) -> i32 {
    (a + 0.5f32).floor() as i32
}

/// Port of `underlap`.
pub fn underlap(hero_height: i64) -> Result<i64, String> {
    let _ = hero_height;
    Ok(0)
}

/// Port of `captionFadeEnd`.
pub fn caption_fade_end(height: i64, caption_top: i64) -> Result<i64, String> {
    let height = height as i32;
    let caption_top = caption_top as i32;
    let inner = if caption_top < 0 {
        java_round_f32(height as f32 * 0.64f32)
    } else {
        caption_top
    };
    let capped = if height < inner { height } else { inner };
    Ok(1i32.max(capped) as i64)
}

/// Port of `posterWidth`.
pub fn poster_width(screen_width: i64) -> Result<i64, String> {
    let screen_width = screen_width as i32;
    if screen_width <= 0 {
        return Ok(0);
    }
    Ok(java_round_f32(screen_width as f32 * 0.32f32) as i64)
}

/// Port of `posterHeight`.
pub fn poster_height(poster_width: i64) -> Result<i64, String> {
    let poster_width = poster_width as i32;
    Ok(java_round_f32(poster_width as f32 * 1.5f32) as i64)
}

fn ink_i(alpha: i32, rgb: i32) -> i32 {
    (alpha << 24) | (rgb & 0xffffff)
}

fn alpha_i(color: i32) -> i32 {
    ((color as u32) >> 24) as i32
}

fn channel_i(color: i32, shift: i32) -> i32 {
    (color >> shift) & 255
}

/// Port of `blendStops`.
pub fn blend_stops(page_color: i64, strong_scrim: bool) -> Result<Vec<i64>, String> {
    let page_color = page_color as i32;
    let rgb = page_color & 0xffffff;
    let clear = ink_i(0, rgb);
    let stops = if strong_scrim {
        [
            clear,
            clear,
            ink_i(0x28, rgb),
            ink_i(0x68, rgb),
            ink_i(0xa0, rgb),
            ink_i(0x88, rgb),
            ink_i(0x40, rgb),
            clear,
            clear,
        ]
    } else {
        [
            clear,
            clear,
            clear,
            clear,
            clear,
            ink_i(0x24, rgb),
            ink_i(0x48, rgb),
            clear,
            clear,
        ]
    };
    Ok(stops.into_iter().map(|c| c as i64).collect())
}

/// Port of `fadeMask`.
pub fn fade_mask() -> Result<Vec<i64>, String> {
    Ok(vec![
        0xff000000u32 as i32 as i64,
        0xd0000000u32 as i32 as i64,
        0x60000000u32 as i32 as i64,
        0x00000000,
        0x00000000,
    ])
}

/// Port of `fadeMaskPositions`.
pub fn fade_mask_positions() -> Result<Vec<f64>, String> {
    Ok(vec![0.0, 0.40, 0.70, 0.90, 1.0])
}

/// Port of `ink`.
pub fn ink(alpha: i64, rgb: i64) -> Result<i64, String> {
    Ok(ink_i(alpha as i32, rgb as i32) as i64)
}

/// Port of `alpha`.
pub fn alpha(color: i64) -> Result<i64, String> {
    Ok(alpha_i(color as i32) as i64)
}

/// Port of `channel`.
pub fn channel(color: i64, shift: i64) -> Result<i64, String> {
    Ok(channel_i(color as i32, shift as i32) as i64)
}

/// Port of `sampleAlpha`.
pub fn sample_alpha(colors: Vec<i64>, positions: Vec<f64>, t: f64) -> Result<i64, String> {
    if colors.is_empty() {
        return Ok(0);
    }
    let t = t as f32;
    let at: Vec<f32> = if positions.is_empty() || positions.len() != colors.len() {
        let n = colors.len();
        (0..n)
            .map(|i| {
                if n == 1 {
                    0f32
                } else {
                    i as f32 / (n as f32 - 1.0)
                }
            })
            .collect()
    } else {
        positions.iter().map(|&p| p as f32).collect()
    };
    if t <= at[0] {
        return Ok(alpha_i(colors[0] as i32) as i64);
    }
    if t >= at[at.len() - 1] {
        return Ok(alpha_i(colors[colors.len() - 1] as i32) as i64);
    }
    for i in 1..at.len() {
        if t <= at[i] {
            let span = at[i] - at[i - 1];
            let f = if span <= 0.0 {
                0f32
            } else {
                (t - at[i - 1]) / span
            };
            let a0 = alpha_i(colors[i - 1] as i32) as f32;
            let a1 = alpha_i(colors[i] as i32) as f32;
            return Ok(java_round_f32(a0 * (1.0 - f) + a1 * f) as i64);
        }
    }
    Ok(alpha_i(colors[colors.len() - 1] as i32) as i64)
}

/// Port of `over`.
pub fn over(src: i64, dst: i64) -> Result<i64, String> {
    let src = src as i32;
    let dst = dst as i32;
    let sa = alpha_i(src);
    if sa <= 0 {
        return Ok(dst as i64);
    }
    if sa >= 255 {
        return Ok((0xff000000u32 as i32 | (src & 0xffffff)) as i64);
    }
    let da = alpha_i(dst);
    let inv = 255 - sa;
    let out_a = sa + da * inv / 255;
    if out_a <= 0 {
        return Ok(0);
    }
    let r = (channel_i(src, 16) * sa + channel_i(dst, 16) * da * inv / 255) / out_a;
    let g = (channel_i(src, 8) * sa + channel_i(dst, 8) * da * inv / 255) / out_a;
    let b = (channel_i(src, 0) * sa + channel_i(dst, 0) * da * inv / 255) / out_a;
    Ok(((out_a << 24) | (r << 16) | (g << 8) | b) as i64)
}

/// Port of `portraitHero`.
pub fn portrait_hero(has_fusion_site: bool, poster: String, bg: String) -> Result<bool, String> {
    if !bg.is_empty() && !poster.is_empty() && bg != poster {
        return Ok(false);
    }
    Ok(has_fusion_site || !poster.is_empty())
}

/// Port of `backdropOf`.
pub fn backdrop_of(bg: String, poster: String) -> Result<String, String> {
    Ok(if bg.is_empty() { poster } else { bg })
}

/// Port of `posterOf`.
pub fn poster_of(poster: String, bg: String) -> Result<String, String> {
    Ok(if poster.is_empty() { bg } else { poster })
}

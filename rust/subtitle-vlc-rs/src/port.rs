//! The Rust port of `portables/subtitle-vlc/com/guocheng/mediapocket/subtitlevlc/`.

#![forbid(unsafe_code)]

const REL_SIZE: [i32; 4] = [20, 16, 13, 10];

fn options_inner(
    mut size_index: i32,
    look: &str,
    color_rgb24: i32,
    bold: bool,
    lift_dp: i32,
) -> Vec<String> {
    if size_index < 0 {
        size_index = 1;
    }
    if size_index as usize >= REL_SIZE.len() {
        size_index = REL_SIZE.len() as i32 - 1;
    }
    let mut o = Vec::new();
    o.push(format!(
        "freetype-rel-fontsize={}",
        REL_SIZE[size_index as usize]
    ));
    o.push(format!("freetype-color={}", color_rgb24 & 0xffffff));
    o.push(if bold {
        "freetype-bold".into()
    } else {
        "no-freetype-bold".into()
    });
    if look == "outline" {
        o.push("freetype-outline-thickness=4".into());
        o.push("freetype-shadow-opacity=0".into());
        o.push("freetype-background-opacity=0".into());
    } else if look == "box" {
        o.push("freetype-outline-thickness=0".into());
        o.push("freetype-shadow-opacity=0".into());
        o.push("freetype-background-color=0".into());
        o.push("freetype-background-opacity=170".into());
    } else {
        o.push("freetype-outline-thickness=2".into());
        o.push("freetype-shadow-opacity=160".into());
        o.push("freetype-background-opacity=0".into());
    }
    o.push(format!("sub-margin={}", lift_dp * 3));
    o
}

/// Port of `options`.
pub fn options(
    size_index: i64,
    look: String,
    color_rgb24: i64,
    bold: bool,
    lift_dp: i64,
) -> Result<Vec<String>, String> {
    Ok(options_inner(
        size_index as i32,
        &look,
        color_rgb24 as i32,
        bold,
        lift_dp as i32,
    ))
}

/// Port of `global`.
pub fn global(
    size_index: i64,
    look: String,
    color_rgb24: i64,
    bold: bool,
    lift_dp: i64,
) -> Result<Vec<String>, String> {
    Ok(options_inner(
        size_index as i32,
        &look,
        color_rgb24 as i32,
        bold,
        lift_dp as i32,
    )
    .into_iter()
    .map(|s| format!("--{s}"))
    .collect())
}

/// Port of `media`.
pub fn media(
    size_index: i64,
    look: String,
    color_rgb24: i64,
    bold: bool,
    lift_dp: i64,
) -> Result<Vec<String>, String> {
    Ok(options_inner(
        size_index as i32,
        &look,
        color_rgb24 as i32,
        bold,
        lift_dp as i32,
    )
    .into_iter()
    .map(|s| format!(":{s}"))
    .collect())
}

/// Port of `signature`.
pub fn signature(
    size_index: i64,
    look: String,
    color_rgb24: i64,
    bold: bool,
    lift_dp: i64,
) -> Result<String, String> {
    Ok(options_inner(
        size_index as i32,
        &look,
        color_rgb24 as i32,
        bold,
        lift_dp as i32,
    )
    .join("|"))
}

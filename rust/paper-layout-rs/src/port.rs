//! The Rust port of `portables/paper-layout/com/guocheng/mediapocket/paperlayout/`.

#![forbid(unsafe_code)]

const TABLET_SW: i64 = 600;
const TOUCH_DP: i64 = 48;

/// Port of `tablet`.
pub fn tablet(smallest_width_dp: i64) -> Result<bool, String> {
    Ok(smallest_width_dp >= TABLET_SW)
}

/// Port of `fadeSpanDp`.
pub fn fade_span_dp(tablet: bool, text_below: bool) -> Result<i64, String> {
    if tablet {
        return Ok(64);
    }
    Ok(if text_below { 90 } else { 180 })
}

/// Port of `stackCaptionBelow`.
pub fn stack_caption_below(wide: bool, tablet: bool) -> Result<bool, String> {
    Ok(!wide || tablet)
}

/// Port of `sectionSp`.
pub fn section_sp(tablet: bool) -> Result<i64, String> {
    Ok(if tablet { 25 } else { 22 })
}

/// Port of `posterSp`.
pub fn poster_sp(tablet: bool) -> Result<i64, String> {
    Ok(if tablet { 15 } else { 13 })
}

/// Port of `resumeSp`.
pub fn resume_sp(tablet: bool) -> Result<i64, String> {
    Ok(if tablet { 16 } else { 14 })
}

/// Port of `factsSp`.
pub fn facts_sp(tablet: bool) -> Result<i64, String> {
    Ok(if tablet { 14 } else { 13 })
}

/// Port of `synopsisSp`.
pub fn synopsis_sp(tablet: bool) -> Result<i64, String> {
    Ok(if tablet { 15 } else { 13 })
}

/// Port of `kickerBottomDp`.
pub fn kicker_bottom_dp(tablet: bool) -> Result<i64, String> {
    Ok(if tablet { 1 } else { 2 })
}

/// Port of `captionTopDp`.
pub fn caption_top_dp(_tablet: bool) -> Result<i64, String> {
    Ok(2)
}

/// Port of `metaTopDp`.
pub fn meta_top_dp(tablet: bool) -> Result<i64, String> {
    Ok(if tablet { 1 } else { 2 })
}

/// Port of `synopsisTopDp`.
pub fn synopsis_top_dp(tablet: bool) -> Result<i64, String> {
    Ok(if tablet { 2 } else { 4 })
}

/// Port of `actionsTopDp`.
pub fn actions_top_dp(tablet: bool) -> Result<i64, String> {
    Ok(if tablet { 6 } else { 8 })
}

/// Port of `dotsTopDp`.
pub fn dots_top_dp(tablet: bool) -> Result<i64, String> {
    Ok(if tablet { 4 } else { 6 })
}

/// Port of `buttonHeightDp`.
pub fn button_height_dp(_tablet: bool) -> Result<i64, String> {
    Ok(TOUCH_DP)
}

/// Port of `captionReserveDp`.
pub fn caption_reserve_dp() -> Result<i64, String> {
    Ok(200)
}

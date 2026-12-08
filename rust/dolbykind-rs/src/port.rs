//! The Rust port of `portables/dolby-kind/com/guocheng/mediapocket/dolbykind/`.

#![forbid(unsafe_code)]

use regex::Regex;
use std::sync::OnceLock;

const P5: &str = "p5";
const DV: &str = "dv";
const COMPATIBLE: &str = "dv-compatible";
const HDR: &str = "hdr";
const SDR: &str = "sdr";

fn profile_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"(?i)(?:dovi\s*profile|profile)\s*([0-9])").unwrap())
}

fn dv_token_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"(?i)(^|[ ._\-\[(])dv([ ._\-\])]|$)").unwrap())
}

fn profile_in(text: &str) -> i64 {
    let Some(caps) = profile_re().captures(text) else {
        return -1;
    };
    caps.get(1)
        .and_then(|m| m.as_str().parse::<i64>().ok())
        .unwrap_or(-1)
}

fn mentions_dv(text: &str) -> bool {
    if text.is_empty() {
        return false;
    }
    let t = text.to_lowercase();
    if t.contains("dolby vision")
        || t.contains("dolby.vision")
        || t.contains("dolbyvision")
        || t.contains("dovi")
        || t.contains("杜比视界")
    {
        return true;
    }
    dv_token_re().is_match(text)
}

pub fn kind(
    has_video: bool,
    dv_profile: i64,
    video_range_type: String,
    extended_video_type: String,
    sub_blob: String,
    display_title: String,
    title: String,
    video_range: String,
    source_name: String,
    path: String,
) -> Result<String, String> {
    if has_video {
        let range = video_range_type;
        let ext = extended_video_type;
        let sub = sub_blob;
        if dv_profile == 5 {
            return Ok(P5.into());
        }
        if dv_profile > 5 {
            return Ok(COMPATIBLE.into());
        }
        let pin = profile_in(&sub);
        if pin == 5 {
            return Ok(P5.into());
        }
        if pin > 5 {
            return Ok(COMPATIBLE.into());
        }
        if range.eq_ignore_ascii_case("DOVI") {
            return Ok(P5.into());
        }
        if range.to_uppercase().starts_with("DOVIWITH") {
            return Ok(COMPATIBLE.into());
        }
        if ext.eq_ignore_ascii_case("DolbyVision")
            || mentions_dv(&display_title)
            || mentions_dv(&title)
        {
            return Ok(DV.into());
        }
        let vr = video_range;
        if vr.eq_ignore_ascii_case("HDR")
            || range.to_uppercase().starts_with("HDR")
            || range.eq_ignore_ascii_case("HLG")
            || ext.to_lowercase().starts_with("hdr")
        {
            return Ok(HDR.into());
        }
    }
    let name = format!("{source_name} {path}");
    if mentions_dv(&name) {
        return Ok(DV.into());
    }
    Ok(SDR.into())
}

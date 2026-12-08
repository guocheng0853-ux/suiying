//! The Rust port of `portables/stream-info/com/guocheng/mediapocket/streaminfo/`.

#![forbid(unsafe_code)]

use regex::Regex;
use std::sync::OnceLock;

const SEEDS_4K: i64 = 60;
const SEEDS_1080: i64 = 12;
const SEEDS_720: i64 = 4;
const UNKNOWN_SEEDS: i64 = 8;
const DIRECT_BONUS: i64 = 3000;
const NO_SEEDS_PENALTY: i64 = 400_000;
const HEAVY_BYTES: i64 = 25_000_000_000;

fn size_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    // Java: (\d+(?:[.,]\d+)?)\s*(TB|GB|GiB|MB|MiB)\b  with CASE_INSENSITIVE
    // \d → [0-9]; \s → ASCII whitespace; \b → (?-u:\b)
    RE.get_or_init(|| {
        Regex::new(r"(?i)([0-9]+(?:[.,][0-9]+)?)[ \t\n\x0B\f\r]*(TB|GB|GiB|MB|MiB)(?-u:\b)")
            .expect("SIZE")
    })
}

fn seeds_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| {
        Regex::new(r"(?i)(?:👤|seeds?|seeders?|做种)[ \t\n\x0B\f\r]*[:：]?[ \t\n\x0B\f\r]*([0-9]+)")
            .expect("SEEDS")
    })
}

fn fps_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| {
        Regex::new(r"(?i)(?-u:\b)([0-9]{2,3}(?:\.[0-9]+)?)[ \t\n\x0B\f\r]*fps(?-u:\b)")
            .expect("FPS")
    })
}

fn java_regex(re: &str) -> String {
    // Minimal Java→Rust translation for Pattern.compile defaults.
    let mut out = String::with_capacity(re.len() + 8);
    let mut chars = re.chars().peekable();
    while let Some(c) = chars.next() {
        if c == '\\' {
            match chars.next() {
                Some('d') => out.push_str("[0-9]"),
                Some('D') => out.push_str("[^0-9]"),
                Some('s') => out.push_str("[ \t\n\x0B\x0C\r]"),
                Some('S') => out.push_str("[^ \t\n\x0B\x0C\r]"),
                Some('w') => out.push_str("[A-Za-z0-9_]"),
                Some('W') => out.push_str("[^A-Za-z0-9_]"),
                Some('b') => out.push_str("(?-u:\\b)"),
                Some('B') => out.push_str("(?-u:\\B)"),
                Some(other) => {
                    out.push('\\');
                    out.push(other);
                }
                None => out.push('\\'),
            }
        } else {
            out.push(c);
        }
    }
    out
}

fn pattern_syntax_error(desc: &str, index: usize, pattern: &str) -> String {
    // PatternSyntaxException has no (String) ctor, so RustAnythingError.make falls
    // back to RuntimeException("PatternSyntaxException: …"). Encode the type in a
    // form split_error accepts and keep the Java getMessage() body as the detail —
    // the host rethrows via make(); we patch StreamInfoRules.has to reconstruct.
    let mut caret = String::with_capacity(index + 1);
    for _ in 0..index {
        caret.push(' ');
    }
    caret.push('^');
    // Use a marker the Java facade recognizes.
    format!("PatternSyntaxException: {desc} near index {index}\r\n{pattern}\r\n{caret}")
}

/// Detect the PatternSyntaxException shapes that show up in recorded `has` cases.
fn java_pattern_early_error(pattern: &str) -> Option<String> {
    let cps: Vec<char> = pattern.chars().collect();
    let mut i = 0usize;
    while i < cps.len() {
        let c = cps[i];
        if c == '\\' {
            i += 2; // skip escape + next (best-effort)
            continue;
        }
        if c == '{' {
            let next = cps.get(i + 1).copied();
            if !matches!(next, Some('0'..='9')) {
                // Java cursor after '{'.
                return Some(pattern_syntax_error("Illegal repetition", i + 1, pattern));
            }
            i += 1;
            continue;
        }
        if matches!(c, '*' | '+' | '?') {
            // Dangling if previous atom was also a dangling quantifier start like another '*'.
            // For `./x/**/*.json`, the second '*' is dangling (after '*').
            if i > 0 && matches!(cps[i - 1], '*' | '+' | '?' | '{') {
                return Some(pattern_syntax_error(
                    &format!("Dangling meta character '{c}'"),
                    i,
                    pattern,
                ));
            }
            // Leading quantifier
            if i == 0 {
                return Some(pattern_syntax_error(
                    &format!("Dangling meta character '{c}'"),
                    i,
                    pattern,
                ));
            }
        }
        i += 1;
    }
    None
}

/// Port of `has`.
pub fn has(u: String, re: String) -> Result<bool, String> {
    if let Some(err) = java_pattern_early_error(&re) {
        return Err(err);
    }
    let translated = java_regex(&re);
    let compiled = Regex::new(&translated).map_err(|e| {
        // Fallback — should be rare for recorded cases after early checks.
        pattern_syntax_error(&e.to_string(), 0, &re)
    })?;
    Ok(compiled.is_match(&u))
}

fn has_ok(u: &str, re: &str) -> bool {
    has(u.to_string(), re.to_string()).unwrap_or(false)
}

/// Port of `dvToken`.
pub fn dv_token(raw: String, mentions_dv: bool) -> Result<bool, String> {
    if raw.is_empty() {
        return Ok(false);
    }
    Ok(mentions_dv || has_ok(&raw.to_uppercase(), r"\bDV\b"))
}

/// Port of `classifyHdr`.
pub fn classify_hdr(raw: String, mentions_dv: bool) -> Result<String, String> {
    let u = raw.to_uppercase();
    let dv = dv_token(raw.clone(), mentions_dv)?;
    let hdr10p = has_ok(&u, r"HDR10\+|HDR10PLUS");
    let hdr10 = has_ok(&u, r"HDR10\b");
    let hlg = has_ok(&u, r"\bHLG\b");
    let hdr = has_ok(&u, r"\bHDR\b");
    Ok(if dv && (hdr10p || hdr10 || hdr) {
        "DV+HDR".into()
    } else if dv {
        "DV".into()
    } else if hdr10p {
        "HDR10+".into()
    } else if hdr10 {
        "HDR10".into()
    } else if hlg {
        "HLG".into()
    } else if hdr {
        "HDR".into()
    } else {
        String::new()
    })
}

/// Port of `dvProfile`.
pub fn dv_profile(raw: String, mentions_dv: bool, profile_in: i64) -> Result<i64, String> {
    Ok(if dv_token(raw, mentions_dv)? {
        profile_in
    } else {
        -1
    })
}

/// Port of `fromTextFields`.
pub fn from_text_fields(
    t: String,
    release: String,
    mentions_dv: bool,
    profile_in: i64,
) -> Result<Vec<String>, String> {
    let u = t.to_uppercase();
    let height = if has_ok(&u, r"2160P|\b4K\b|\bUHD\b") {
        2160
    } else if has_ok(&u, r"1440P|\b2K\b") {
        1440
    } else if has_ok(&u, r"1080P|\bFHD\b") {
        1080
    } else if has_ok(&u, r"720P") {
        720
    } else if has_ok(&u, r"576P|480P|\bSD\b|DVDRIP") {
        480
    } else {
        0
    };
    let hdr_from = if release.is_empty() {
        t.clone()
    } else {
        release
    };
    let mut hdr = classify_hdr(hdr_from.clone(), mentions_dv)?;
    let dv = dv_profile(hdr_from, mentions_dv, profile_in)?;
    if dv == 5 && (hdr.starts_with("DV") || hdr.is_empty()) {
        hdr = "DV".into();
    } else if dv > 5 && (hdr == "DV" || hdr.is_empty()) {
        hdr = "DV+HDR".into();
    }
    let codec = if has_ok(&u, r"\bAV1\b") {
        "AV1"
    } else if has_ok(&u, r"HEVC|X265|H\.?265") {
        "HEVC"
    } else if has_ok(&u, r"\bAVC\b|X264|H\.?264") {
        "AVC"
    } else if has_ok(&u, r"\bVP9\b") {
        "VP9"
    } else {
        ""
    };
    let audio = if has_ok(&u, "ATMOS") {
        "Atmos"
    } else if has_ok(&u, "TRUEHD") {
        "TrueHD"
    } else if has_ok(&u, r"DTS-?HD|DTS:?X") {
        "DTS-HD"
    } else if has_ok(&u, r"\bDTS\b") {
        "DTS"
    } else if has_ok(&u, r"DDP|E-?AC-?3|DD\+") {
        "DD+"
    } else if has_ok(&u, r"\bAC-?3\b|\bDD5") {
        "AC3"
    } else if has_ok(&u, r"\bAAC\b") {
        "AAC"
    } else {
        ""
    };
    let mut fps = String::new();
    if let Some(caps) = fps_re().captures(&t) {
        let g = caps.get(1).map(|m| m.as_str()).unwrap_or("");
        // replaceAll("\\.0+$", "")
        static TRAIL: OnceLock<Regex> = OnceLock::new();
        let trail = TRAIL.get_or_init(|| Regex::new(r"\.0+$").expect("trail"));
        fps = trail.replace_all(g, "").into_owned();
    }
    let mut bytes: i64 = 0;
    if let Some(caps) = size_re().captures(&t) {
        let v_raw = caps
            .get(1)
            .map(|m| m.as_str())
            .unwrap_or("0")
            .replace(',', ".");
        let v: f64 = v_raw.parse().unwrap_or(0.0);
        let unit = caps
            .get(2)
            .map(|m| m.as_str().to_uppercase())
            .unwrap_or_default();
        let mul = if unit == "GIB" {
            1073741824.0
        } else if unit == "MIB" {
            1048576.0
        } else if unit.starts_with('T') {
            1e12
        } else if unit.starts_with('G') {
            1e9
        } else {
            1e6
        };
        bytes = (v * mul) as i64;
    }
    let mut seeds: i64 = -1;
    if let Some(caps) = seeds_re().captures(&t) {
        if let Ok(v) = caps.get(1).map(|m| m.as_str()).unwrap_or("").parse::<i64>() {
            seeds = v;
        }
    }
    Ok(vec![
        height.to_string(),
        hdr,
        dv.to_string(),
        codec.to_string(),
        audio.to_string(),
        fps,
        seeds.to_string(),
        bytes.to_string(),
    ])
}

/// Port of `resolution`.
pub fn resolution(height: i64) -> Result<String, String> {
    Ok(if height >= 2160 {
        "4K".into()
    } else if height > 0 {
        format!("{height}p")
    } else {
        String::new()
    })
}

/// Port of `minutes`.
pub fn minutes(runtime: String) -> Result<i64, String> {
    let h_re = Regex::new(r"([0-9]+)[ \t\n\x0B\f\r]*h").expect("h");
    let m_re = Regex::new(r"([0-9]+)[ \t\n\x0B\f\r]*m").expect("m");
    let mut total: i64 = 0;
    let mut any = false;
    if let Some(caps) = h_re.captures(&runtime) {
        total += caps
            .get(1)
            .and_then(|m| m.as_str().parse::<i64>().ok())
            .unwrap_or(0)
            * 60;
        any = true;
    }
    if let Some(caps) = m_re.captures(&runtime) {
        total += caps
            .get(1)
            .and_then(|m| m.as_str().parse::<i64>().ok())
            .unwrap_or(0);
        any = true;
    }
    if !any {
        let n_re = Regex::new(r"^[ \t\n\x0B\f\r]*([0-9]+)[ \t\n\x0B\f\r]*$").expect("n");
        if let Some(caps) = n_re.captures(&runtime) {
            total = caps
                .get(1)
                .and_then(|m| m.as_str().parse::<i64>().ok())
                .unwrap_or(0);
        }
    }
    Ok(total)
}

/// Port of `size`.
pub fn size(b: i64) -> Result<String, String> {
    if b <= 0 {
        return Ok(String::new());
    }
    let bf = b as f64;
    if bf >= 1e9 {
        // String.format(Locale.ROOT, "%.1f GB", b / 1e9)
        Ok(format!("{:.1} GB", bf / 1e9))
    } else {
        // Math.round(b / 1e6)
        let mb = (bf / 1e6).round() as i64;
        Ok(format!("{mb} MB"))
    }
}

/// Port of `effectiveCap`.
pub fn effective_cap(seeds: i64, heavy: bool) -> Result<i64, String> {
    let cap = if seeds >= SEEDS_4K {
        2160
    } else if seeds >= SEEDS_1080 {
        1080
    } else if seeds >= SEEDS_720 {
        720
    } else {
        480
    };
    Ok(if heavy { cap.min(1080) } else { cap })
}

/// Port of `p2pScore`.
pub fn p2p_score(height: i64, hdr: String, seeds: i64, bytes: i64) -> Result<i64, String> {
    let s = if seeds < 0 { UNKNOWN_SEEDS } else { seeds };
    let heavy = bytes > HEAVY_BYTES;
    let cap = effective_cap(s, heavy)?;
    let eff = height.min(cap);
    // Java: Math.log1p(Math.min(s, 2000)) == ln(1 + min(s, 2000))
    let mut v = eff * 100
        + (60.0 * (1.0 + (s.min(2000) as f64)).ln()).round() as i64
        + if hdr.is_empty() { 0 } else { 20 };
    if height > eff {
        v -= height - eff;
    }
    if heavy {
        v -= 2000;
    }
    if seeds == 0 {
        v -= NO_SEEDS_PENALTY;
    }
    Ok(v)
}

/// Port of `score`.
pub fn score(
    playable: bool,
    p2p: bool,
    height: i64,
    hdr: String,
    seeds: i64,
    bytes: i64,
) -> Result<i64, String> {
    let base = if playable { 1_000_000 } else { 0 };
    if !p2p {
        return Ok(base
            + height * 100
            + if hdr.is_empty() { 0 } else { 50 }
            + (if seeds < 0 { 0 } else { seeds }).min(49)
            + if playable { DIRECT_BONUS } else { 0 });
    }
    Ok(base + p2p_score(height, hdr, seeds, bytes)?)
}

/// Port of `matches`.
pub fn matches(
    height: i64,
    hdr: String,
    fps: String,
    p2p: bool,
    quality: String,
    hdr_filter: String,
    fps_filter: String,
    kind: String,
) -> Result<bool, String> {
    if quality == "4k" && height < 2160 {
        return Ok(false);
    }
    if quality == "1080" && height != 1080 && height != 1440 {
        return Ok(false);
    }
    if quality == "720" && (height == 0 || height > 720) {
        return Ok(false);
    }
    if hdr_filter == "hdr" && hdr.is_empty() {
        return Ok(false);
    }
    if hdr_filter == "dv" && !hdr.starts_with("DV") {
        return Ok(false);
    }
    if hdr_filter == "sdr" && !hdr.is_empty() {
        return Ok(false);
    }
    if fps_filter == "60" {
        let v: f64 = fps.parse().unwrap_or(0.0);
        if v < 50.0 {
            return Ok(false);
        }
    }
    if kind == "direct" && p2p {
        return Ok(false);
    }
    if kind == "p2p" && !p2p {
        return Ok(false);
    }
    Ok(true)
}

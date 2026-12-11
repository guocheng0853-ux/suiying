//! The Rust port of `portables/magnet-pack/com/guocheng/mediapocket/magnetpack/`.

#![forbid(unsafe_code)]

use std::sync::OnceLock;

use fancy_regex::Regex;

/// Java regex classes, written out so the Rust engine matches the Java (JDK 17) semantics:
/// - `<W>`: `\b` is decided by `_` or `Character.isLetterOrDigit` (letters `\p{L}` and digits `\p{Nd}`).
///   `\bX` where X is a word char means "previous char is not a word char", and `X\b` means "next is not".
/// - `<S>`: Java `\s` is ASCII only: space, \t, \n, \x0B, \f, \r.
/// - `<D>`: Java `.` excludes \n, \r, \u0085, \u2028, \u2029.
/// `(?i)` is ASCII-only in Java, so every letter is written as a two-case class (`[Ss]`, `[Ee]`, ...).
const TEMPLATE: &str = r"(?:(?<![\p{L}\p{Nd}_])[Ss][0-9]{1,2}(?![\p{L}\p{Nd}_])(?![ \t\n\x0B\f\r]*[Ee][0-9])|(?<![\p{L}\p{Nd}_])[Ss][0-9]{1,2}(?:[-~][Ss]?[0-9]{1,2})(?![\p{L}\p{Nd}_])|(?<![\p{L}\p{Nd}_])[Cc][Oo][Mm][Pp][Ll][Ee][Tt][Ee](?![\p{L}\p{Nd}_])|(?<![\p{L}\p{Nd}_])[Ss][Ee][Aa][Ss][Oo][Nn][ \t\n\x0B\f\r]*[0-9]+(?![\p{L}\p{Nd}_])(?![^\n\r\x{85}\x{2028}\x{2029}]*(?<![\p{L}\p{Nd}_])[Ee][0-9])|全集|合集|全[ \t\n\x0B\f\r]*[0-9]+[ \t\n\x0B\f\r]*集|[0-9]+[ \t\n\x0B\f\r]*[-~～][ \t\n\x0B\f\r]*[0-9]+[ \t\n\x0B\f\r]*集|第[ \t\n\x0B\f\r]*[0-9]+[ \t\n\x0B\f\r]*[-~～][ \t\n\x0B\f\r]*[0-9]+[ \t\n\x0B\f\r]*集)";

static PACK: OnceLock<Regex> = OnceLock::new();

/// Port of `packName` (`portables/magnet-pack/com/guocheng/mediapocket/magnetpack/MagnetPackRules.java`):
/// `PACK.matcher(magnetName).find()`.
pub fn pack_name(magnet_name: String) -> Result<bool, String> {
    let re = PACK.get_or_init(|| Regex::new(TEMPLATE).expect("PACK pattern compiles"));
    re.is_match(&magnet_name).map_err(|e| e.to_string())
}

static BTIH_HEX: OnceLock<regex::Regex> = OnceLock::new();

fn btih_hex(raw: &str) -> Option<String> {
    let re = BTIH_HEX.get_or_init(|| {
        regex::Regex::new(r"(?i)(?:^|[?&])xt(?:\.[0-9]+)?=urn:btih:([0-9a-f]{40})").expect("BTIH")
    });
    re.captures(raw.trim())
        .and_then(|c| c.get(1).map(|m| m.as_str().to_ascii_lowercase()))
}

/// Port of `sharedHash`: ≥2 `vod_play_url` episodes share `info_hash` (ignore case).
pub fn shared_hash(info_hash: String, vod_play_url: String) -> Result<bool, String> {
    if info_hash.is_empty() {
        return Ok(false);
    }
    let mut same = 0i32;
    for group in vod_play_url.split("$$$") {
        for item in group.split('#') {
            let mut parts = item.splitn(2, '$');
            let _name = parts.next();
            let Some(url) = parts.next() else {
                continue;
            };
            let Some(h) = btih_hex(url) else {
                continue;
            };
            if info_hash.eq_ignore_ascii_case(&h) {
                same += 1;
                if same >= 2 {
                    return Ok(true);
                }
            }
        }
    }
    Ok(false)
}

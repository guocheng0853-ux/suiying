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

/// Port of `packName` (`portables/magnet-pack/com/guocheng/mediapocket/magnetpack/MagnetPackRules.java:14`):
/// `PACK.matcher(magnetName).find()`.
pub fn pack_name(magnet_name: String) -> Result<bool, String> {
    let re = PACK.get_or_init(|| Regex::new(TEMPLATE).expect("PACK pattern compiles"));
    re.is_match(&magnet_name).map_err(|e| e.to_string())
}

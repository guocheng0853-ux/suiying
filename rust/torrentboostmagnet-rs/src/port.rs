//! The Rust port of `portables/torrent-boost-magnet/com/guocheng/mediapocket/torrentboostmagnet/`.

#![forbid(unsafe_code)]

use std::collections::HashSet;

/// ngosang/trackerslist trackers_best (2026-10-16) + the 3 built-in ones.
const TRACKERS: [&str; 22] = [
    "udp://tracker.opentrackr.org:1337/announce",
    "udp://open.stealth.si:80/announce",
    "udp://open.demonii.com:1337/announce",
    "udp://tracker.torrent.eu.org:451/announce",
    "udp://tracker.skynetcloud.site:6969/announce",
    "udp://tracker.qu.ax:6969/announce",
    "udp://exodus.desync.com:6969/announce",
    "udp://tracker.ducks.party:1984/announce",
    "udp://tracker.nyaa.vc:6969/announce",
    "udp://tracker.corpscorp.online:80/announce",
    "udp://tracker.bittor.pw:1337/announce",
    "udp://tracker-udp.gbitt.info:80/announce",
    "udp://retracker01-msk-virt.corbina.net:80/announce",
    "udp://tracker.theoks.net:6969/announce",
    "udp://explodie.org:6969/announce",
    "udp://tracker.dler.org:6969/announce",
    "http://tracker.dler.com:6969/announce",
    "udp://tracker2.dler.org:80/announce",
    "http://tracker.renfei.net:8080/announce",
    "udp://tracker.peerfect.org:6969/announce",
    "udp://tracker.opentrackr.com:6969/announce",
    "http://tracker.opentrackr.org:1337/announce",
];

/// Java `URLDecoder.decode(s, "UTF-8")`: `+` is a space, `%XX` is a byte, and any other char is
/// appended as the low byte of each of its UTF-16 code units; the bytes are then read as UTF-8.
/// `None` where Java throws `IllegalArgumentException` (a `%` without two hex digits after it).
fn url_decode(s: &str) -> Option<String> {
    let mut out = Vec::new();
    let mut chars = s.chars();
    while let Some(c) = chars.next() {
        match c {
            '+' => out.push(b' '),
            '%' => {
                let high = chars.next()?.to_digit(16)?;
                let low = chars.next()?.to_digit(16)?;
                out.push((high * 16 + low) as u8);
            }
            _ => {
                let mut units = [0u16; 2];
                for unit in c.encode_utf16(&mut units) {
                    out.push(*unit as u8);
                }
            }
        }
    }
    Some(String::from_utf8_lossy(&out).into_owned())
}

/// Java `URLEncoder.encode(s, "UTF-8")`: form encoding with uppercase hex.
fn form_encode(s: &str) -> String {
    let mut out = String::with_capacity(s.len());
    for b in s.bytes() {
        match b {
            b'a'..=b'z' | b'A'..=b'Z' | b'0'..=b'9' | b'.' | b'-' | b'*' | b'_' => {
                out.push(b as char)
            }
            b' ' => out.push('+'),
            _ => {
                use std::fmt::Write as _;
                let _ = write!(out, "%{b:02X}");
            }
        }
    }
    out
}

/// Port of `augment`; `None` where Java throws (a malformed `tr=` escape), which `magnet` swallows.
fn augment(uri: &str) -> Option<String> {
    let mut have: HashSet<String> = HashSet::new();
    for part in uri[8..].split('&') {
        if let Some(value) = part.strip_prefix("tr=") {
            have.insert(
                url_decode(value)?
                    .trim_matches(|c: char| c <= '\u{20}')
                    .to_lowercase(),
            );
        }
    }
    let mut b = String::from(uri);
    for t in TRACKERS {
        if have.insert(t.to_lowercase()) {
            b.push_str("&tr=");
            b.push_str(&form_encode(t));
        }
    }
    Some(b)
}

/// Port of `magnet`: the magnet link with the public trackers it does not already carry appended.
/// A null `uri`, or `enabled == false`, answers the input unchanged; the shell maps null before JNI.
pub fn magnet(enabled: bool, uri: String) -> Result<String, String> {
    if !enabled || !uri.starts_with("magnet:?") {
        return Ok(uri);
    }
    let out = augment(&uri);
    Ok(out.unwrap_or(uri))
}

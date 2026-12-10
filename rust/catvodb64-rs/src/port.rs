//! The Rust port of `portables/catvod-b64/com/guocheng/mediapocket/catvodb64/`.

#![forbid(unsafe_code)]

use base64::{
    alphabet,
    engine::{DecodePaddingMode, GeneralPurpose, GeneralPurposeConfig},
    Engine as _,
};

const NO_PADDING: i32 = 1;
const NO_WRAP: i32 = 2;
const URL_SAFE: i32 = 8;

fn flags(f: i64) -> i32 {
    f as i32
}

fn engine(url: bool, encode_pad: bool) -> GeneralPurpose {
    let alphabet = if url {
        alphabet::URL_SAFE
    } else {
        alphabet::STANDARD
    };
    let cfg = GeneralPurposeConfig::new()
        .with_encode_padding(encode_pad)
        .with_decode_padding_mode(DecodePaddingMode::Indifferent)
        .with_decode_allow_trailing_bits(true);
    GeneralPurpose::new(&alphabet, cfg)
}

fn insert_mime_crlf(s: &str) -> String {
    if s.len() <= 76 {
        return s.to_string();
    }
    let mut out = String::with_capacity(s.len() + s.len() / 76 * 2);
    let bytes = s.as_bytes();
    let mut i = 0;
    while i < bytes.len() {
        let end = (i + 76).min(bytes.len());
        if i > 0 {
            out.push_str("\r\n");
        }
        out.push_str(std::str::from_utf8(&bytes[i..end]).unwrap_or(""));
        i = end;
    }
    out
}

pub fn encode(s: String, flags_v: i64) -> Result<String, String> {
    encode_bytes(
        s.into_bytes().into_iter().map(|b| b as i8 as i64).collect(),
        flags_v,
    )
}

pub fn encode_bytes(bytes: Vec<i64>, flags_v: i64) -> Result<String, String> {
    let f = flags(flags_v);
    let url = f & URL_SAFE != 0;
    let pad = f & NO_PADDING == 0;
    let raw: Vec<u8> = bytes.iter().map(|&b| b as u8).collect();
    let mut out = engine(url, pad).encode(raw);
    if f & NO_WRAP == 0 {
        out = insert_mime_crlf(&out);
    }
    Ok(out)
}

fn is_alphabet(c: char, url: bool) -> bool {
    c.is_ascii_alphanumeric()
        || c == '='
        || if url {
            c == '-' || c == '_'
        } else {
            c == '+' || c == '/'
        }
}

fn decode_bytes(s: &str, f: i32) -> Result<Vec<u8>, String> {
    let url = f & URL_SAFE != 0;
    let mime = !url && (f & NO_WRAP == 0);
    let cleaned: String = if mime {
        s.chars().filter(|&c| is_alphabet(c, false)).collect()
    } else {
        s.to_string()
    };
    if cleaned.is_empty() {
        return Ok(Vec::new());
    }
    engine(url, true)
        .decode(cleaned.as_bytes())
        .map_err(|e| format!("IllegalArgumentException: {e}"))
}

pub fn decode_ints(s: String, flags_v: i64) -> Result<Vec<i64>, String> {
    let bytes = decode_bytes(&s, flags(flags_v))?;
    Ok(bytes.iter().map(|&b| b as i8 as i64).collect())
}

pub fn decode(s: String, flags_v: i64) -> Result<Vec<i64>, String> {
    decode_ints(s, flags_v)
}

//! The Rust port of `portables/trickplay/com/guocheng/mediapocket/trickplay/`.

#![forbid(unsafe_code)]

use percent_encoding::{utf8_percent_encode, AsciiSet, CONTROLS};

const FORM: &AsciiSet = &CONTROLS
    .add(b' ')
    .add(b'"')
    .add(b'#')
    .add(b'%')
    .add(b'&')
    .add(b'+')
    .add(b',')
    .add(b'/')
    .add(b':')
    .add(b';')
    .add(b'<')
    .add(b'=')
    .add(b'>')
    .add(b'?')
    .add(b'@')
    .add(b'[')
    .add(b'\\')
    .add(b']')
    .add(b'^')
    .add(b'`')
    .add(b'{')
    .add(b'|')
    .add(b'}');

fn enc(s: &str) -> String {
    utf8_percent_encode(s, FORM)
        .to_string()
        .replace("%20", "+")
}

fn div0() -> String {
    "ArithmeticException: / by zero".to_string()
}

/// Port of `locate`.
pub fn locate(
    width: i64,
    height: i64,
    tile_w: i64,
    tile_h: i64,
    count: i64,
    interval: i64,
    ms: i64,
) -> Result<Vec<i64>, String> {
    let width = width as i32;
    let height = height as i32;
    let tile_w = tile_w as i32;
    let tile_h = tile_h as i32;
    let count = count as i32;
    let interval = interval as i32;
    let denom = interval.max(1) as i64;
    let n = (ms / denom).clamp(0, (count - 1).max(0) as i64) as i32;
    // Java int mul can wrap to 0 → `/ by zero` on n/per and n%per.
    let per = tile_w.wrapping_mul(tile_h);
    if per == 0 {
        return Err(div0());
    }
    let tile = n / per;
    let in_tile = n % per;
    // inTile % tileW — tileW==0 also throws in Java.
    if tile_w == 0 {
        return Err(div0());
    }
    let x = (in_tile % tile_w).wrapping_mul(width);
    let y = (in_tile / tile_w).wrapping_mul(height);
    Ok(vec![tile as i64, x as i64, y as i64])
}

/// Port of `path`.
pub fn path(
    item_id: String,
    media_source_id: String,
    width: i64,
    tile: i64,
) -> Result<String, String> {
    let mut q = format!(
        "/Videos/{}/Trickplay/{}/{}.jpg",
        enc(&item_id),
        width as i32,
        tile as i32
    );
    if !media_source_id.is_empty() {
        q.push_str(&format!("?MediaSourceId={}", enc(&media_source_id)));
    }
    Ok(q)
}

//! The Rust port of `portables/player-icon/com/guocheng/mediapocket/playericon/`.

#![forbid(unsafe_code)]

const POLY: i32 = 1;
const FILL: i32 = 2;
const ROUND: i32 = 3;
const FILL_ROUND: i32 = 4;
const OVAL: i32 = 5;
const FILL_OVAL: i32 = 6;
const TEXT: i32 = 7;

const PIP: i64 = 1;
const LOCK: i64 = 2;
const UNLOCK: i64 = 3;
const BACK: i64 = 4;
const ASPECT: i64 = 5;
const MORE: i64 = 6;
const CAMERA: i64 = 7;
const PREV: i64 = 8;
const PLAY: i64 = 9;
const PAUSE: i64 = 10;
const NEXT: i64 = 11;
const NOTE: i64 = 12;
const CC: i64 = 13;
const LIST: i64 = 14;
const BATTERY: i64 = 15;

struct Built {
    shapes: Vec<Vec<f64>>,
    texts: Vec<String>,
}

fn add(shapes: &mut Vec<Vec<f64>>, texts: &mut Vec<String>, kind: i32, pts: &[f64]) {
    let mut row = Vec::with_capacity(1 + pts.len());
    row.push(f64::from(kind));
    row.extend_from_slice(pts);
    shapes.push(row);
    texts.push(String::new());
}

fn add_text(shapes: &mut Vec<Vec<f64>>, texts: &mut Vec<String>, text: &str, pts: &[f64]) {
    let mut row = Vec::with_capacity(1 + pts.len());
    row.push(f64::from(TEXT));
    row.extend_from_slice(pts);
    shapes.push(row);
    texts.push(text.to_string());
}

fn build(r#type: i64) -> Built {
    let mut s = Vec::new();
    let mut t = Vec::new();
    if r#type == PIP {
        add(&mut s, &mut t, ROUND, &[3.0, 6.0, 18.0, 12.0, 2.0]);
        add(&mut s, &mut t, FILL_ROUND, &[12.5, 11.0, 6.0, 5.0, 1.0]);
    } else if r#type == LOCK || r#type == UNLOCK {
        add(&mut s, &mut t, ROUND, &[6.0, 11.0, 12.0, 9.0, 2.0]);
        if r#type == LOCK {
            add(
                &mut s,
                &mut t,
                POLY,
                &[
                    8.0, 11.0, 8.2, 8.2, 9.2, 5.8, 10.6, 4.4, 12.0, 4.0, 13.4, 4.4, 14.8, 5.8,
                    15.8, 8.2, 16.0, 11.0,
                ],
            );
        } else {
            add(
                &mut s,
                &mut t,
                POLY,
                &[
                    8.0, 11.0, 8.2, 8.2, 9.2, 5.8, 10.6, 4.4, 12.0, 4.0, 13.4, 4.4, 14.8, 5.8,
                    15.8, 6.5,
                ],
            );
        }
        add(&mut s, &mut t, FILL_OVAL, &[12.0, 15.5, 1.15]);
    } else if r#type == BACK {
        add(&mut s, &mut t, POLY, &[15.0, 6.0, 8.0, 12.0, 15.0, 18.0]);
    } else if r#type == ASPECT {
        add(&mut s, &mut t, POLY, &[4.0, 9.0, 4.0, 4.0, 9.0, 4.0]);
        add(&mut s, &mut t, POLY, &[15.0, 4.0, 20.0, 4.0, 20.0, 9.0]);
        add(&mut s, &mut t, POLY, &[4.0, 15.0, 4.0, 20.0, 9.0, 20.0]);
        add(&mut s, &mut t, POLY, &[15.0, 20.0, 20.0, 20.0, 20.0, 15.0]);
        add(&mut s, &mut t, ROUND, &[8.0, 9.0, 8.0, 6.0, 1.2]);
    } else if r#type == MORE {
        add(&mut s, &mut t, FILL_OVAL, &[12.0, 6.0, 1.05]);
        add(&mut s, &mut t, FILL_OVAL, &[12.0, 12.0, 1.05]);
        add(&mut s, &mut t, FILL_OVAL, &[12.0, 18.0, 1.05]);
    } else if r#type == CAMERA {
        add(&mut s, &mut t, ROUND, &[3.5, 8.0, 17.0, 11.0, 2.0]);
        add(&mut s, &mut t, OVAL, &[12.0, 13.2, 2.8]);
        add(
            &mut s,
            &mut t,
            POLY,
            &[9.0, 8.0, 10.4, 5.8, 13.6, 5.8, 15.0, 8.0],
        );
    } else if r#type == PREV {
        add(&mut s, &mut t, POLY, &[5.5, 6.0, 5.5, 18.0]);
        add(
            &mut s,
            &mut t,
            POLY,
            &[17.2, 6.0, 9.2, 12.0, 17.2, 18.0, 17.2, 6.0],
        );
    } else if r#type == NEXT {
        add(
            &mut s,
            &mut t,
            POLY,
            &[6.8, 6.0, 14.8, 12.0, 6.8, 18.0, 6.8, 6.0],
        );
        add(&mut s, &mut t, POLY, &[18.5, 6.0, 18.5, 18.0]);
    } else if r#type == PLAY {
        add(
            &mut s,
            &mut t,
            POLY,
            &[9.0, 6.0, 9.0, 18.0, 18.0, 12.0, 9.0, 6.0],
        );
    } else if r#type == PAUSE {
        add(&mut s, &mut t, POLY, &[8.5, 6.0, 8.5, 18.0]);
        add(&mut s, &mut t, POLY, &[15.5, 6.0, 15.5, 18.0]);
    } else if r#type == NOTE {
        add(&mut s, &mut t, OVAL, &[8.0, 16.5, 2.4]);
        add(&mut s, &mut t, POLY, &[10.4, 16.5, 10.4, 6.0]);
        add(
            &mut s,
            &mut t,
            POLY,
            &[10.4, 6.0, 17.5, 8.0, 17.5, 11.0, 10.4, 9.5],
        );
    } else if r#type == CC {
        add(&mut s, &mut t, ROUND, &[3.2, 6.4, 17.6, 11.2, 2.4]);
        add_text(&mut s, &mut t, "CC", &[12.0, 14.4, 7.2]);
    } else if r#type == LIST {
        add(&mut s, &mut t, POLY, &[5.0, 8.0, 19.0, 8.0]);
        add(&mut s, &mut t, POLY, &[5.0, 12.0, 19.0, 12.0]);
        add(&mut s, &mut t, POLY, &[5.0, 16.0, 19.0, 16.0]);
    } else if r#type == BATTERY {
        add(&mut s, &mut t, ROUND, &[3.0, 8.0, 16.0, 9.0, 2.0]);
        add(&mut s, &mut t, ROUND, &[19.6, 10.4, 1.6, 4.2, 0.7]);
        add(
            &mut s,
            &mut t,
            FILL,
            &[
                12.6, 9.2, 10.2, 13.0, 12.2, 13.0, 11.2, 16.2, 13.6, 12.4, 11.9, 12.4, 12.9, 9.2,
            ],
        );
    }
    Built {
        shapes: s,
        texts: t,
    }
}

/// Port of `shapes`.
pub fn shapes(r#type: i64) -> Result<Vec<Vec<f64>>, String> {
    Ok(build(r#type).shapes)
}

/// Port of `shapeTexts`.
pub fn shape_texts(r#type: i64) -> Result<Vec<String>, String> {
    Ok(build(r#type).texts)
}

/// Port of `direction`.
pub fn direction(r#type: i64) -> Result<i64, String> {
    let shapes = build(r#type).shapes;
    for p in shapes {
        if p.is_empty() {
            continue;
        }
        let kind = p[0] as i32;
        if kind != POLY && kind != FILL {
            continue;
        }
        let n = p.len() - 1;
        let closed = n == 8 && p[1] == p[7] && p[2] == p[8];
        if n != 6 && !closed {
            continue;
        }
        let x0 = p[1] as f32;
        let x1 = p[3] as f32;
        let x2 = p[5] as f32;
        let max = x0.max(x1.max(x2));
        let min = x0.min(x1.min(x2));
        if max - min <= 1f32 {
            continue;
        }
        let hi = (if x0 == max { 1 } else { 0 })
            + (if x1 == max { 1 } else { 0 })
            + (if x2 == max { 1 } else { 0 });
        let lo = (if x0 == min { 1 } else { 0 })
            + (if x1 == min { 1 } else { 0 })
            + (if x2 == min { 1 } else { 0 });
        if hi == 1 {
            return Ok(1);
        }
        if lo == 1 {
            return Ok(-1);
        }
    }
    Ok(0)
}

/// Port of `externalArrow`.
pub fn external_arrow(r#type: i64) -> Result<bool, String> {
    let shapes = build(r#type).shapes;
    for p in shapes {
        if p.is_empty() || p[0] as i32 != POLY || p.len() < 5 {
            continue;
        }
        let mut i = 1;
        while i + 3 < p.len() {
            let x1 = p[i] as f32;
            let y1 = p[i + 1] as f32;
            let x2 = p[i + 2] as f32;
            let y2 = p[i + 3] as f32;
            if (x1 > 20.5f32 && y1 < 4.5f32) || (x2 > 20.5f32 && y2 < 4.5f32) {
                return Ok(true);
            }
            i += 2;
        }
    }
    Ok(false)
}

/// Port of `insideBox`.
pub fn inside_box(r#type: i64) -> Result<bool, String> {
    let built = build(r#type);
    for p in &built.shapes {
        if p.is_empty() {
            continue;
        }
        let kind = p[0] as i32;
        if kind == TEXT {
            continue;
        }
        let step = if kind == ROUND || kind == FILL_ROUND {
            5
        } else if kind == OVAL || kind == FILL_OVAL {
            3
        } else {
            2
        };
        if kind == ROUND || kind == FILL_ROUND {
            if p.len() < 5 {
                return Ok(false);
            }
            let x = p[1] as f32;
            let y = p[2] as f32;
            let w = p[3] as f32;
            let h = p[4] as f32;
            if x < 1f32 || y < 1f32 || x + w > 23f32 || y + h > 23f32 {
                return Ok(false);
            }
            continue;
        }
        if kind == OVAL || kind == FILL_OVAL {
            if p.len() < 4 {
                return Ok(false);
            }
            let r = p[3] as f32;
            if (p[1] as f32) - r < 1f32
                || (p[2] as f32) - r < 1f32
                || (p[1] as f32) + r > 23f32
                || (p[2] as f32) + r > 23f32
            {
                return Ok(false);
            }
            continue;
        }
        let mut i = 1;
        while i + 1 < p.len() {
            let x = p[i] as f32;
            let y = p[i + 1] as f32;
            if x < 1f32 || x > 23f32 || y < 1f32 || y > 23f32 {
                return Ok(false);
            }
            i += step;
        }
    }
    Ok(true)
}

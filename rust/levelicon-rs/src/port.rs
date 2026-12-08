//! The Rust port of `portables/level-icon/com/guocheng/mediapocket/levelicon/`.

#![forbid(unsafe_code)]

const MUTE: i64 = 1;
const LOW: i64 = 2;
const MID: i64 = 3;
const HIGH: i64 = 4;
const SUN: i64 = 5;
const OP_FILL: f64 = 1.0;
const OP_STROKE: f64 = 2.0;
const OP_CIRCLE: f64 = 3.0;
const OP_LINE: f64 = 4.0;

/// Port of `volume`.
pub fn volume(percent: i64) -> Result<i64, String> {
    if percent <= 0 {
        return Ok(MUTE);
    }
    if percent < 34 {
        return Ok(LOW);
    }
    if percent < 67 {
        return Ok(MID);
    }
    Ok(HIGH)
}

/// Port of `drawOps`. Java uses `float` after `Math.cos`/`sin` on `double`.
pub fn draw_ops(r#type: i64) -> Result<Vec<Vec<f64>>, String> {
    let mut out: Vec<Vec<f64>> = Vec::new();
    if r#type == SUN {
        out.push(vec![OP_CIRCLE, 12.0, 12.0, 3.6]);
        for i in 0..8 {
            let a = std::f64::consts::PI * i as f64 / 4.0;
            let c = a.cos() as f32;
            let n = a.sin() as f32;
            out.push(vec![
                OP_LINE,
                f64::from(12f32 + c * 6.5f32),
                f64::from(12f32 + n * 6.5f32),
                f64::from(12f32 + c * 9.6f32),
                f64::from(12f32 + n * 9.6f32),
            ]);
        }
        return Ok(out);
    }
    out.push(vec![
        OP_FILL, 3.5, 9.0, 3.5, 15.0, 8.0, 15.0, 13.2, 19.2, 13.2, 4.8, 8.0, 9.0,
    ]);
    if r#type == MUTE {
        out.push(vec![OP_LINE, 16.2, 8.4, 21.4, 15.6]);
        out.push(vec![OP_LINE, 21.4, 8.4, 16.2, 15.6]);
        return Ok(out);
    }
    out.push(vec![OP_STROKE, 16.2, 10.2, 17.8, 12.0, 16.2, 13.8]);
    if r#type == LOW {
        return Ok(out);
    }
    out.push(vec![OP_STROKE, 18.6, 8.2, 20.8, 12.0, 18.6, 15.8]);
    if r#type == MID {
        return Ok(out);
    }
    out.push(vec![OP_STROKE, 20.6, 6.2, 23.2, 12.0, 20.6, 17.8]);
    Ok(out)
}

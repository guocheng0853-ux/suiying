//! The Rust port of `portables/magnet-pick/com/guocheng/mediapocket/magnetpick/`.

#![forbid(unsafe_code)]

/// Java `a[i]`: out of range is the same `ArrayIndexOutOfBoundsException` the source throws.
fn at<T: Copy>(v: &[T], i: usize) -> Result<T, String> {
    v.get(i).copied().ok_or_else(|| {
        format!(
            "ArrayIndexOutOfBoundsException: Index {i} out of bounds for length {}",
            v.len()
        )
    })
}

/// Port of `pick` (`portables/magnet-pick/com/guocheng/mediapocket/magnetpick/MagnetPickRules.java:13`).
///
/// Arrays are read in the same order as the source (`gotSeason` only when `want_season >= 0`,
/// `sizes` only after the number and season checks), so a short array fails the same way Java does.
pub fn pick(
    video: Vec<bool>,
    got_number: Vec<i64>,
    got_season: Vec<i64>,
    sizes: Vec<i64>,
    want_number: i64,
    want_season: i64,
) -> Result<i64, String> {
    if want_number <= 0 {
        return Ok(-1);
    }
    let mut videos: i64 = 0;
    let mut best: i64 = -1;
    let mut best_size: i64 = -1;
    for i in 0..video.len() {
        if !video[i] {
            continue;
        }
        videos += 1;
        if at(&got_number, i)? != want_number {
            continue;
        }
        if want_season >= 0 {
            let got = at(&got_season, i)?;
            if got >= 0 && want_season != got {
                continue;
            }
        }
        let size = at(&sizes, i)?;
        if size > best_size {
            best_size = size;
            best = i as i64;
        }
    }
    Ok(if videos <= 1 { -1 } else { best })
}

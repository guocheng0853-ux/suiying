//! The Rust port of `portables/aggregate-fresh/com/guocheng/mediapocket/aggregatefresh/`.

#![forbid(unsafe_code)]

/// Port of `allFresh` (`portables/aggregate-fresh/com/guocheng/mediapocket/aggregatefresh/AggregateFreshRules.java:8`).
pub fn all_fresh(fresh: Vec<bool>) -> Result<bool, String> {
    Ok(fresh.iter().all(|&f| f))
}

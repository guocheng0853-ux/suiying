//! The Rust port of `portables/retired-source/com/guocheng/mediapocket/retiredsource/`.

#![forbid(unsafe_code)]

const SITES: &[&str] = &[
    "mp_public_ruyi",
    "mp_public_sony",
    "mp_public_360",
    "mp_public_ffzy",
];

const PROFILES: &[&str] = &[
    "https://raw.githubusercontent.com/qist/tvbox/master/fty.json",
    "http://home.jundie.top:81/top98.json",
    "https://tvbox-public.gaoops.top/",
];

/// Port of `site`.
pub fn site(key: String) -> Result<bool, String> {
    Ok(SITES.iter().any(|s| *s == key))
}

/// Port of `profile`.
pub fn profile(url: String) -> Result<bool, String> {
    Ok(PROFILES.iter().any(|s| *s == url))
}

/// Port of `cacheKey`.
pub fn cache_key(key: String) -> Result<bool, String> {
    let blob = key.starts_with("fusion.home:")
        || key.starts_with("fusion.catalog.")
        || key.starts_with("cinema.catalog.");
    if !blob {
        return Ok(false);
    }
    Ok(key.contains("mp_public_")
        || key.contains("home.jundie.top:81/top98.json")
        || key.contains("tvbox-public.gaoops.top")
        || key.contains("raw.githubusercontent.com/qist/tvbox/master/fty.json"))
}

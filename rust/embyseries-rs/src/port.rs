#![forbid(unsafe_code)]

const CLIENT: &str = "MediaPocket";

fn clean(v: &str) -> String {
    v.replace(['"', '\r', '\n', ','], "").trim().to_string()
}

pub fn client_of(saved_client: String) -> Result<String, String> {
    let name = clean(&saved_client);
    Ok(if name.is_empty() {
        CLIENT.into()
    } else {
        name
    })
}

pub fn series_key(
    emby_series: String,
    fusion_title: String,
    overlay_series: String,
) -> Result<String, String> {
    if !emby_series.is_empty() {
        return Ok(format!("emby:{emby_series}"));
    }
    if !fusion_title.is_empty() {
        return Ok(format!("title:{fusion_title}"));
    }
    if overlay_series.is_empty() {
        return Ok(String::new());
    }
    Ok(format!("title:{overlay_series}"))
}

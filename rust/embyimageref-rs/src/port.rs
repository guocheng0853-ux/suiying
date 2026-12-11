#![forbid(unsafe_code)]

fn nz(s: &str) -> &str {
    s
}

fn ref_of(item_id: &str, kind: &str, tag: &str) -> Vec<String> {
    let kind = if kind.is_empty() { "Primary" } else { kind };
    vec![item_id.to_string(), kind.to_string(), tag.to_string()]
}

pub fn fallback_image(
    id: String,
    want_kind: String,
    image_tags_primary: String,
    image_tags_series_primary: String,
    image_tags_logo: String,
    image_tags_want: String,
    series_id: String,
    series_primary_image_tag: String,
    primary_image_item_id: String,
    primary_image_tag: String,
    backdrop_tag: String,
    parent_backdrop_item_id: String,
    parent_backdrop_image_tags0: String,
    parent_backdrop_image_tag: String,
    parent_thumb_item_id: String,
    parent_thumb_image_tag: String,
    parent_logo_item_id: String,
    parent_logo_image_tag: String,
) -> Result<Vec<String>, String> {
    let want = if want_kind.is_empty() {
        "Primary"
    } else {
        want_kind.as_str()
    };
    let id = nz(&id);
    let series_id = nz(&series_id);
    if want == "Primary" {
        if !image_tags_primary.is_empty() {
            return Ok(ref_of(id, "Primary", &image_tags_primary));
        }
        if !series_primary_image_tag.is_empty() && !series_id.is_empty() {
            return Ok(ref_of(series_id, "Primary", &series_primary_image_tag));
        }
        if !image_tags_series_primary.is_empty() {
            return Ok(ref_of(id, "SeriesPrimary", &image_tags_series_primary));
        }
        if !primary_image_item_id.is_empty() {
            return Ok(ref_of(
                &primary_image_item_id,
                "Primary",
                &primary_image_tag,
            ));
        }
        if !series_id.is_empty() {
            return Ok(ref_of(series_id, "Primary", ""));
        }
        return Ok(ref_of(id, "Primary", ""));
    }
    if want == "Backdrop" {
        if !backdrop_tag.is_empty() {
            return Ok(ref_of(id, "Backdrop", &backdrop_tag));
        }
        if !parent_backdrop_item_id.is_empty() {
            let ptag = if !parent_backdrop_image_tags0.is_empty() {
                &parent_backdrop_image_tags0
            } else {
                &parent_backdrop_image_tag
            };
            return Ok(ref_of(&parent_backdrop_item_id, "Backdrop", ptag));
        }
        if !parent_thumb_item_id.is_empty() {
            return Ok(ref_of(
                &parent_thumb_item_id,
                "Thumb",
                &parent_thumb_image_tag,
            ));
        }
        return Ok(ref_of(id, "Backdrop", ""));
    }
    if want == "Logo" {
        if !image_tags_logo.is_empty() {
            return Ok(ref_of(id, "Logo", &image_tags_logo));
        }
        if !parent_logo_item_id.is_empty() {
            return Ok(ref_of(&parent_logo_item_id, "Logo", &parent_logo_image_tag));
        }
        return Ok(ref_of(id, "Logo", ""));
    }
    Ok(ref_of(id, want, &image_tags_want))
}

pub fn add_image(urls: Vec<String>, url: String) -> Result<Vec<String>, String> {
    if url.is_empty() {
        return Ok(urls);
    }
    if urls.is_empty() {
        return Ok(vec![url]);
    }
    if urls.iter().any(|h| h == &url) {
        return Ok(urls);
    }
    let mut out = urls;
    out.push(url);
    Ok(out)
}

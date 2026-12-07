//! The Rust port of `portables/dlna-didl/com/guocheng/mediapocket/dlnadidl/`.

#![forbid(unsafe_code)]

/// Port of `didl` (`portables/dlna-didl/com/guocheng/mediapocket/dlnadidl/DlnaDidlRules.java:15`).
///
/// The Java `escape` is five sequential `replace` calls. Each later replacement only targets
/// `>`, `"` or `'`, none of which appears in an earlier replacement's output, so mapping each
/// character once gives the same text.
pub fn didl(url: String, title: String, mime: String) -> Result<String, String> {
    Ok(format!(
        "<DIDL-Lite xmlns=\"urn:schemas-upnp-org:metadata-1-0/DIDL-Lite/\" xmlns:dc=\"http://purl.org/dc/elements/1.1/\" xmlns:upnp=\"urn:schemas-upnp-org:metadata-1-0/upnp/\"><item id=\"0\" parentID=\"-1\" restricted=\"1\"><dc:title>{}</dc:title><upnp:class>object.item.videoItem</upnp:class><res protocolInfo=\"http-get:*:{}:*\">{}</res></item></DIDL-Lite>",
        escape(&title),
        escape(&mime),
        escape(&url)
    ))
}

fn escape(s: &str) -> String {
    let mut out = String::with_capacity(s.len());
    for c in s.chars() {
        match c {
            '&' => out.push_str("&amp;"),
            '<' => out.push_str("&lt;"),
            '>' => out.push_str("&gt;"),
            '"' => out.push_str("&quot;"),
            '\'' => out.push_str("&apos;"),
            other => out.push(other),
        }
    }
    out
}

//! The Rust port of `portables/request-headers/com/guocheng/mediapocket/requestheaders/`.

#![forbid(unsafe_code)]

/// Port of `credential`.
pub fn credential(name: String) -> Result<bool, String> {
    Ok(name.eq_ignore_ascii_case("Cookie")
        || name.eq_ignore_ascii_case("Authorization")
        || name.eq_ignore_ascii_case("X-Emby-Token"))
}

/// Port of `referer`.
pub fn referer(name: String) -> Result<bool, String> {
    Ok(name.eq_ignore_ascii_case("Referer"))
}

/// Port of `sameOrigin`.
pub fn same_origin(
    a_proto: String,
    a_host: String,
    a_port: i64,
    b_proto: String,
    b_host: String,
    b_port: i64,
) -> Result<bool, String> {
    // Java: null host → false. Bridge never passes null; empty host still compared.
    Ok(a_proto.eq_ignore_ascii_case(&b_proto)
        && a_host.eq_ignore_ascii_case(&b_host)
        && a_port == b_port)
}

/// Port of `downgrade`.
pub fn downgrade(from_proto: String, to_proto: String) -> Result<bool, String> {
    Ok(from_proto.eq_ignore_ascii_case("https") && to_proto.eq_ignore_ascii_case("http"))
}

/// Port of `allow`.
pub fn allow(
    name: String,
    origin_proto: String,
    origin_host: String,
    origin_port: i64,
    current_proto: String,
    current_host: String,
    current_port: i64,
) -> Result<bool, String> {
    if name.is_empty() {
        return Ok(false);
    }
    if referer(name.clone())? {
        return Ok(!downgrade(origin_proto, current_proto)?);
    }
    if !credential(name)? {
        return Ok(true);
    }
    if downgrade(origin_proto.clone(), current_proto.clone())? {
        return Ok(false);
    }
    same_origin(
        origin_proto,
        origin_host,
        origin_port,
        current_proto,
        current_host,
        current_port,
    )
}

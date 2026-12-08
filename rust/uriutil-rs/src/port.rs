//! The Rust port of `portables/uri-util/com/guocheng/mediapocket/uriutil/`.
//!
//! All string offsets match Java UTF-16 code units.

#![forbid(unsafe_code)]

const SCHEME_COLON: usize = 0;
const PATH: usize = 1;
const QUERY: usize = 2;
const FRAGMENT: usize = 3;

/// Port of `resolve`.
pub fn resolve(base_uri: String, reference_uri: String) -> Result<String, String> {
    let base_uri = base_uri; // already non-null from bridge; empty if null in Java
    let reference_uri = reference_uri;
    let ref_indices = get_uri_indices(&reference_uri);
    if ref_indices[SCHEME_COLON] != -1 {
        let mut uri: Vec<u16> = reference_uri.encode_utf16().collect();
        remove_dot_segments(&mut uri, ref_indices[PATH], ref_indices[QUERY]);
        return Ok(String::from_utf16_lossy(&uri));
    }
    let base_indices = get_uri_indices(&base_uri);
    let base_units: Vec<u16> = base_uri.encode_utf16().collect();
    let ref_units: Vec<u16> = reference_uri.encode_utf16().collect();
    if ref_indices[FRAGMENT] == 0 {
        let mut uri = base_units[..base_indices[FRAGMENT] as usize].to_vec();
        uri.extend_from_slice(&ref_units);
        return Ok(String::from_utf16_lossy(&uri));
    }
    if ref_indices[QUERY] == 0 {
        let mut uri = base_units[..base_indices[QUERY] as usize].to_vec();
        uri.extend_from_slice(&ref_units);
        return Ok(String::from_utf16_lossy(&uri));
    }
    if ref_indices[PATH] != 0 {
        let base_limit = base_indices[SCHEME_COLON] + 1;
        let mut uri = base_units[..base_limit as usize].to_vec();
        uri.extend_from_slice(&ref_units);
        remove_dot_segments(
            &mut uri,
            base_limit + ref_indices[PATH],
            base_limit + ref_indices[QUERY],
        );
        return Ok(String::from_utf16_lossy(&uri));
    }
    // referenceUri.charAt(refIndices[PATH]) — PATH is 0 here
    if !ref_units.is_empty() && ref_units[ref_indices[PATH] as usize] == b'/' as u16 {
        let mut uri = base_units[..base_indices[PATH] as usize].to_vec();
        uri.extend_from_slice(&ref_units);
        remove_dot_segments(
            &mut uri,
            base_indices[PATH],
            base_indices[PATH] + ref_indices[QUERY],
        );
        return Ok(String::from_utf16_lossy(&uri));
    }
    if base_indices[SCHEME_COLON] + 2 < base_indices[PATH]
        && base_indices[PATH] == base_indices[QUERY]
    {
        let mut uri = base_units[..base_indices[PATH] as usize].to_vec();
        uri.push(b'/' as u16);
        uri.extend_from_slice(&ref_units);
        remove_dot_segments(
            &mut uri,
            base_indices[PATH],
            base_indices[PATH] + ref_indices[QUERY] + 1,
        );
        Ok(String::from_utf16_lossy(&uri))
    } else {
        let last_slash_index =
            last_index_of_char(&base_units, b'/' as u16, base_indices[QUERY] - 1);
        let base_limit = if last_slash_index == -1 {
            base_indices[PATH]
        } else {
            last_slash_index + 1
        };
        let mut uri = base_units[..base_limit as usize].to_vec();
        uri.extend_from_slice(&ref_units);
        remove_dot_segments(
            &mut uri,
            base_indices[PATH],
            base_limit + ref_indices[QUERY],
        );
        Ok(String::from_utf16_lossy(&uri))
    }
}

/// Port of `indices`.
pub fn indices(uri_string: String) -> Result<Vec<i64>, String> {
    Ok(get_uri_indices(&uri_string)
        .into_iter()
        .map(|v| v as i64)
        .collect())
}

fn get_uri_indices(uri_string: &str) -> [i32; 4] {
    let mut indices = [0i32; 4];
    if uri_string.is_empty() {
        indices[SCHEME_COLON] = -1;
        return indices;
    }
    let units: Vec<u16> = uri_string.encode_utf16().collect();
    let length = units.len() as i32;
    let mut fragment_index = index_of_char(&units, b'#' as u16, 0);
    if fragment_index == -1 {
        fragment_index = length;
    }
    let mut query_index = index_of_char(&units, b'?' as u16, 0);
    if query_index == -1 || query_index > fragment_index {
        query_index = fragment_index;
    }
    let mut scheme_index_limit = index_of_char(&units, b'/' as u16, 0);
    if scheme_index_limit == -1 || scheme_index_limit > query_index {
        scheme_index_limit = query_index;
    }
    let mut scheme_index = index_of_char(&units, b':' as u16, 0);
    if scheme_index > scheme_index_limit {
        scheme_index = -1;
    }
    let has_authority = scheme_index + 2 < query_index
        && (units.len() as i32) > scheme_index + 2
        && units[(scheme_index + 1) as usize] == b'/' as u16
        && units[(scheme_index + 2) as usize] == b'/' as u16;
    let path_index = if has_authority {
        let mut p = index_of_char(&units, b'/' as u16, scheme_index + 3);
        if p == -1 || p > query_index {
            p = query_index;
        }
        p
    } else {
        scheme_index + 1
    };
    indices[SCHEME_COLON] = scheme_index;
    indices[PATH] = path_index;
    indices[QUERY] = query_index;
    indices[FRAGMENT] = fragment_index;
    indices
}

fn remove_dot_segments(uri: &mut Vec<u16>, mut offset: i32, mut limit: i32) {
    if offset >= limit {
        return;
    }
    if uri[offset as usize] == b'/' as u16 {
        offset += 1;
    }
    let mut segment_start = offset;
    let mut i = offset;
    while i <= limit {
        let next_segment_start;
        if i == limit {
            next_segment_start = i;
        } else if uri[i as usize] == b'/' as u16 {
            next_segment_start = i + 1;
        } else {
            i += 1;
            continue;
        }
        if i == segment_start + 1 && uri[segment_start as usize] == b'.' as u16 {
            let del = (next_segment_start - segment_start) as usize;
            uri.drain(segment_start as usize..next_segment_start as usize);
            limit -= del as i32;
            i = segment_start;
        } else if i == segment_start + 2
            && uri[segment_start as usize] == b'.' as u16
            && uri[(segment_start + 1) as usize] == b'.' as u16
        {
            let prev_segment_start = last_index_of_char(uri, b'/' as u16, segment_start - 2) + 1;
            let remove_from = prev_segment_start.max(offset);
            let del = (next_segment_start - remove_from) as usize;
            uri.drain(remove_from as usize..next_segment_start as usize);
            limit -= del as i32;
            segment_start = prev_segment_start;
            i = prev_segment_start;
        } else {
            i += 1;
            segment_start = i;
        }
    }
}

fn index_of_char(units: &[u16], ch: u16, from: i32) -> i32 {
    let start = if from < 0 { 0 } else { from as usize };
    for (i, &u) in units.iter().enumerate().skip(start) {
        if u == ch {
            return i as i32;
        }
    }
    -1
}

fn last_index_of_char(units: &[u16], ch: u16, from: i32) -> i32 {
    // Java String.lastIndexOf(ch, from): search at most up to from inclusive
    if units.is_empty() {
        return -1;
    }
    let mut i = from;
    if i >= units.len() as i32 {
        i = units.len() as i32 - 1;
    }
    while i >= 0 {
        if units[i as usize] == ch {
            return i;
        }
        i -= 1;
    }
    -1
}

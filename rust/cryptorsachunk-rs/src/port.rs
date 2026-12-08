//! The Rust port of `portables/crypto-rsa-chunk/com/guocheng/mediapocket/cryptorsachunk/`.

#![forbid(unsafe_code)]

/// Port of `blockBytes`.
pub fn block_bytes(modulus_bits: i64) -> Result<i64, String> {
    let bits = modulus_bits as i32;
    Ok(((bits + 7) / 8) as i64)
}

/// Port of `inputBlockSize`.
pub fn input_block_size(
    encrypt: bool,
    block_bytes: i64,
    padding_overhead: i64,
) -> Result<i64, String> {
    let block = block_bytes as i32;
    let overhead = padding_overhead as i32;
    Ok(if encrypt {
        (block.wrapping_sub(overhead)) as i64
    } else {
        block as i64
    })
}

/// Port of `noPaddingBlock`.
pub fn no_padding_block(
    input: Vec<i64>,
    offset: i64,
    length: i64,
    block_size: i64,
) -> Result<Vec<i64>, String> {
    let offset = offset as i32;
    let length = length as i32;
    let block_size = block_size as i32;
    if block_size < 0 {
        return Err(format!("NegativeArraySizeException: {block_size}"));
    }
    if block_size as usize > 256 * 1024 * 1024 || block_size == i32::MAX {
        return Err("OutOfMemoryError: Requested array size exceeds VM limit".to_string());
    }
    if length < 0 {
        return Err(format!(
            "ArrayIndexOutOfBoundsException: arraycopy: length {length} is negative"
        ));
    }
    let src_len = input.len() as i32;
    if offset < 0 || offset > src_len {
        return Err(format!(
            "ArrayIndexOutOfBoundsException: arraycopy: source index {offset} out of bounds for byte[{src_len}]"
        ));
    }
    if length as i64 > (src_len as i64 - offset as i64) {
        return Err(format!(
            "ArrayIndexOutOfBoundsException: arraycopy: last source index {} out of bounds for byte[{src_len}]",
            offset as i64 + length as i64
        ));
    }
    if length == block_size {
        let mut out = vec![0i64; block_size as usize];
        out.copy_from_slice(&input[offset as usize..(offset + length) as usize]);
        return Ok(out);
    }
    let dest_pos = block_size.wrapping_sub(length);
    if dest_pos < 0 || dest_pos as i64 + length as i64 > block_size as i64 {
        return Err(format!(
            "ArrayIndexOutOfBoundsException: arraycopy: destination index {dest_pos} out of bounds for byte[{block_size}]"
        ));
    }
    let mut padded = vec![0i64; block_size as usize];
    padded[dest_pos as usize..(dest_pos + length) as usize]
        .copy_from_slice(&input[offset as usize..(offset + length) as usize]);
    Ok(padded)
}

/// Port of `chunkCount`.
pub fn chunk_count(input_len: i64, chunk_size: i64) -> Result<i64, String> {
    let input_len = input_len as i32;
    let chunk_size = chunk_size as i32;
    if input_len <= 0 {
        return Ok(0);
    }
    if chunk_size <= 0 {
        return Ok(0);
    }
    Ok(((input_len + chunk_size - 1) / chunk_size) as i64)
}

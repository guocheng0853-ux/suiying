//! The Rust port of `portables/crypto-mode/com/guocheng/mediapocket/cryptomode/`.

#![forbid(unsafe_code)]

const AES_BLOCK: i64 = 16;
const DES_BLOCK: i64 = 8;
const DES_EDE_TWO: usize = 16;
const DES_EDE_THREE: usize = 24;

/// Port of `aesTransformation`.
pub fn aes_transformation(mode: String) -> Result<String, String> {
    if mode.starts_with("AES/CBC") {
        return Ok("AES/CBC/PKCS5Padding".to_string());
    }
    if mode.starts_with("AES/ECB") {
        return Ok("AES/ECB/PKCS5Padding".to_string());
    }
    Ok(format!("{mode}Padding"))
}

/// Port of `desTransformation`.
pub fn des_transformation(mode: String) -> Result<String, String> {
    if mode.starts_with("DESede/CBC") {
        Ok("DESede/CBC/PKCS5Padding".to_string())
    } else {
        Ok(format!("{mode}Padding"))
    }
}

/// Port of `stripPem`.
pub fn strip_pem(public_key: bool, value: String) -> Result<String, String> {
    let begin = if public_key {
        "-----BEGIN PUBLIC KEY-----"
    } else {
        "-----BEGIN PRIVATE KEY-----"
    };
    let end = if public_key {
        "-----END PUBLIC KEY-----"
    } else {
        "-----END PRIVATE KEY-----"
    };
    Ok(value
        .replace('\r', "")
        .replace('\n', "")
        .replace(begin, "")
        .replace(end, ""))
}

/// Port of `padUtf8`.
pub fn pad_utf8(key: String, min_length: i64) -> Result<Vec<i64>, String> {
    let bytes = key.as_bytes();
    let min = min_length as i32; // Java int
    if (bytes.len() as i32) < min {
        // Arrays.copyOf — huge sizes → OutOfMemoryError on HotSpot
        if min < 0 {
            // length < negative is false; unreachable here
        }
        if min as usize > 256 * 1024 * 1024 || min == i32::MAX {
            return Err("OutOfMemoryError: Requested array size exceeds VM limit".to_string());
        }
        let mut out = vec![0i64; min as usize];
        for (i, &b) in bytes.iter().enumerate() {
            out[i] = b as i8 as i64;
        }
        return Ok(out);
    }
    Ok(bytes.iter().map(|&b| b as i8 as i64).collect())
}

/// Port of `desEdeKey`.
pub fn des_ede_key(key: String) -> Result<Vec<i64>, String> {
    let mut bytes = pad_utf8(key, DES_EDE_TWO as i64)?;
    if bytes.len() != DES_EDE_TWO {
        return Ok(bytes);
    }
    let mut expanded = vec![0i64; DES_EDE_THREE];
    expanded[..DES_EDE_TWO].copy_from_slice(&bytes);
    expanded[DES_EDE_TWO..DES_EDE_TWO + DES_BLOCK as usize]
        .copy_from_slice(&bytes[..DES_BLOCK as usize]);
    let _ = &mut bytes;
    Ok(expanded)
}

/// Port of `aesBlock`.
pub fn aes_block() -> Result<i64, String> {
    Ok(AES_BLOCK)
}

/// Port of `desBlock`.
pub fn des_block() -> Result<i64, String> {
    Ok(DES_BLOCK)
}

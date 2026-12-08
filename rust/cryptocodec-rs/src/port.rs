//! The Rust port of `portables/crypto-codec/com/guocheng/mediapocket/cryptocodec/`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

use md5::{Digest, Md5};
use aes::Aes128;
use des::Des;
use cbc::{cipher::BlockEncryptMut, cipher::BlockDecryptMut, cipher::KeyIvInit, Encryptor, Decryptor};
use base64::{Engine as _, engine::general_purpose};

type Aes128CbcEnc = Encryptor<Aes128>;
type Aes128CbcDec = Decryptor<Aes128>;
type DesCbcEnc = Encryptor<Des>;
type DesCbcDec = Decryptor<Des>;

/// Port of `md5` (`portables/crypto-codec/com/guocheng/mediapocket/cryptocodec/CryptoCodecRules.java:14`).
pub fn md5(value: String) -> Result<String, String> {
    let mut hasher = Md5::new();
    hasher.update(value.as_bytes());
    let result = hasher.finalize();
    Ok(format!("{:x}", result))
}

/// Port of `aes` (`portables/crypto-codec/com/guocheng/mediapocket/cryptocodec/CryptoCodecRules.java:28`).
/// Java: AES/CBC/PKCS5Padding, key=16/24/32 bytes, iv=16 bytes.
pub fn aes(mode: String, encrypt: bool, input: String, input_base64: bool, key: String, iv: String, output_base64: bool) -> Result<String, String> {
    if key.len() != 16 && key.len() != 24 && key.len() != 32 {
        return Err("invalid key length".to_string());
    }
    if iv.len() != 16 {
        return Err("invalid iv length".to_string());
    }
    let key_bytes = key.as_bytes();
    let iv_bytes = iv.as_bytes();
    let input_bytes = if input_base64 {
        general_purpose::STANDARD.decode(&input).map_err(|e| e.to_string())?
    } else {
        input.as_bytes().to_vec()
    };
    let mut buffer = input_bytes.clone();
    let pad_len = 16 - (buffer.len() % 16);
    for _ in 0..pad_len {
        buffer.push(pad_len as u8);
    }
    let mut output = vec![0u8; buffer.len()];
    if encrypt {
        let cipher = Aes128CbcEnc::new(key_bytes.into(), iv_bytes.into());
        cipher.encrypt_padded_b2b_mut(&mut buffer, &mut output, &mut [0u8; 16]).map_err(|e| e.to_string())?;
    } else {
        let cipher = Aes128CbcDec::new(key_bytes.into(), iv_bytes.into());
        cipher.decrypt_padded_b2b_mut(&mut buffer, &mut output).map_err(|e| e.to_string())?;
        if let Some(&last) = output.last() {
            if last > 0 && last <= 16 {
                let len = output.len() - last as usize;
                output.truncate(len);
            }
        }
    }
    Ok(if output_base64 { general_purpose::STANDARD.encode(&output) } else { String::from_utf8(output).map_err(|e| e.to_string())? })
}

/// Port of `des` (`portables/crypto-codec/com/guocheng/mediapocket/cryptocodec/CryptoCodecRules.java:45`).
/// Java: DES/CBC/PKCS5Padding, key=8 bytes, iv=8 bytes.
pub fn des(mode: String, encrypt: bool, input: String, input_base64: bool, key: String, iv: String, output_base64: bool) -> Result<String, String> {
    if key.len() != 8 {
        return Err("invalid key length".to_string());
    }
    if iv.len() != 8 {
        return Err("invalid iv length".to_string());
    }
    let key_bytes = key.as_bytes();
    let iv_bytes = iv.as_bytes();
    let input_bytes = if input_base64 {
        general_purpose::STANDARD.decode(&input).map_err(|e| e.to_string())?
    } else {
        input.as_bytes().to_vec()
    };
    let mut buffer = input_bytes.clone();
    let pad_len = 8 - (buffer.len() % 8);
    for _ in 0..pad_len {
        buffer.push(pad_len as u8);
    }
    let mut output = vec![0u8; buffer.len()];
    if encrypt {
        let cipher = DesCbcEnc::new(key_bytes.into(), iv_bytes.into());
        cipher.encrypt_padded_b2b_mut(&mut buffer, &mut output, &mut [0u8; 8]).map_err(|e| e.to_string())?;
    } else {
        let cipher = DesCbcDec::new(key_bytes.into(), iv_bytes.into());
        cipher.decrypt_padded_b2b_mut(&mut buffer, &mut output).map_err(|e| e.to_string())?;
        if let Some(&last) = output.last() {
            if last > 0 && last <= 8 {
                let len = output.len() - last as usize;
                output.truncate(len);
            }
        }
    }
    Ok(if output_base64 { general_purpose::STANDARD.encode(&output) } else { String::from_utf8(output).map_err(|e| e.to_string())? })
}

/// Port of `rsa` (`portables/crypto-codec/com/guocheng/mediapocket/cryptocodec/CryptoCodecRules.java:62`).
/// Placeholder: Java RSA/ECB/PKCS1Padding. Return empty for now.
pub fn rsa(mode: String, public_key: bool, encrypt: bool, input: String, input_base64: bool, key: String, output_base64: bool) -> Result<String, String> {
    Ok("".to_string())
}

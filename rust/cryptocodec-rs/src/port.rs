//! The Rust port of `portables/crypto-codec/com/guocheng/mediapocket/cryptocodec/`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

use aes::Aes128;
use base64::{Engine as _, engine::general_purpose};
use cbc::{
    Decryptor, Encryptor, cipher::BlockDecryptMut, cipher::BlockEncryptMut, cipher::KeyIvInit,
};
use cipher::block_padding::Pkcs7;
use des::Des;

type Aes128CbcEnc = Encryptor<Aes128>;
type Aes128CbcDec = Decryptor<Aes128>;
type DesCbcEnc = Encryptor<Des>;
type DesCbcDec = Decryptor<Des>;

/// Port of `md5` (`portables/crypto-codec/com/guocheng/mediapocket/cryptocodec/CryptoCodecRules.java:14`).
pub fn md5(value: String) -> Result<String, String> {
    Ok(format!("{:x}", md5::compute(value.as_bytes())))
}

/// Port of `aes` (`portables/crypto-codec/com/guocheng/mediapocket/cryptocodec/CryptoCodecRules.java:28`).
/// Java: AES/CBC/PKCS5Padding, key=16/24/32 bytes, iv=16 bytes.
pub fn aes(
    _mode: String,
    encrypt: bool,
    input: String,
    input_base64: bool,
    key: String,
    iv: String,
    output_base64: bool,
) -> Result<String, String> {
    if key.len() != 16 && key.len() != 24 && key.len() != 32 {
        return Err("invalid key length".to_string());
    }
    if iv.len() != 16 {
        return Err("invalid iv length".to_string());
    }
    let key_bytes = key.as_bytes();
    let iv_bytes = iv.as_bytes();
    let input_bytes = if input_base64 {
        general_purpose::STANDARD
            .decode(&input)
            .map_err(|e| e.to_string())?
    } else {
        input.as_bytes().to_vec()
    };
    let out = if encrypt {
        let mut output = vec![0u8; input_bytes.len() + 16];
        let cipher = Aes128CbcEnc::new(key_bytes.into(), iv_bytes.into());
        let written = cipher
            .encrypt_padded_b2b_mut::<Pkcs7>(&input_bytes, &mut output)
            .map_err(|e| e.to_string())?;
        written.to_vec()
    } else {
        let mut output = vec![0u8; input_bytes.len()];
        let cipher = Aes128CbcDec::new(key_bytes.into(), iv_bytes.into());
        let written = cipher
            .decrypt_padded_b2b_mut::<Pkcs7>(&input_bytes, &mut output)
            .map_err(|e| e.to_string())?;
        written.to_vec()
    };
    Ok(if output_base64 {
        general_purpose::STANDARD.encode(&out)
    } else {
        String::from_utf8(out).map_err(|e| e.to_string())?
    })
}

/// Port of `des` (`portables/crypto-codec/com/guocheng/mediapocket/cryptocodec/CryptoCodecRules.java:45`).
/// Java: DES/CBC/PKCS5Padding, key=8 bytes, iv=8 bytes.
pub fn des(
    _mode: String,
    encrypt: bool,
    input: String,
    input_base64: bool,
    key: String,
    iv: String,
    output_base64: bool,
) -> Result<String, String> {
    if key.len() != 8 {
        return Err("invalid key length".to_string());
    }
    if iv.len() != 8 {
        return Err("invalid iv length".to_string());
    }
    let key_bytes = key.as_bytes();
    let iv_bytes = iv.as_bytes();
    let input_bytes = if input_base64 {
        general_purpose::STANDARD
            .decode(&input)
            .map_err(|e| e.to_string())?
    } else {
        input.as_bytes().to_vec()
    };
    let out = if encrypt {
        let mut output = vec![0u8; input_bytes.len() + 8];
        let cipher = DesCbcEnc::new(key_bytes.into(), iv_bytes.into());
        let written = cipher
            .encrypt_padded_b2b_mut::<Pkcs7>(&input_bytes, &mut output)
            .map_err(|e| e.to_string())?;
        written.to_vec()
    } else {
        let mut output = vec![0u8; input_bytes.len()];
        let cipher = DesCbcDec::new(key_bytes.into(), iv_bytes.into());
        let written = cipher
            .decrypt_padded_b2b_mut::<Pkcs7>(&input_bytes, &mut output)
            .map_err(|e| e.to_string())?;
        written.to_vec()
    };
    Ok(if output_base64 {
        general_purpose::STANDARD.encode(&out)
    } else {
        String::from_utf8(out).map_err(|e| e.to_string())?
    })
}

/// Port of `rsa` (`portables/crypto-codec/com/guocheng/mediapocket/cryptocodec/CryptoCodecRules.java:62`).
/// Java stub always returns `""` (placeholder; matches recorded cases).
pub fn rsa(
    _mode: String,
    _public_key: bool,
    _encrypt: bool,
    _input: String,
    _input_base64: bool,
    _key: String,
    _output_base64: bool,
) -> Result<String, String> {
    Ok(String::new())
}

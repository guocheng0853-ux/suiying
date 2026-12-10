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
use rand::rngs::OsRng;
use rsa::pkcs8::{DecodePrivateKey, DecodePublicKey};
use rsa::{Pkcs1v15Encrypt, RsaPrivateKey, RsaPublicKey};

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
    mode: String,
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
    mode: String,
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
/// Java: RSA/ECB/PKCS1Padding.
/// key: X.509 PEM (public) 或 PKCS#8 PEM (private)。
/// mode: "encrypt" / "decrypt"（忽略，由 encrypt 参数决定）。
/// public_key: true=公钥操作, false=私钥操作。
/// encrypt: true=加密, false=解密。
/// input_base64/output_base64: 输入/输出是否 Base64。
pub fn rsa(
    mode: String,
    public_key: bool,
    encrypt: bool,
    input: String,
    input_base64: bool,
    key: String,
    output_base64: bool,
) -> Result<String, String> {
    let input_bytes = if input_base64 {
        general_purpose::STANDARD
            .decode(&input)
            .map_err(|e| e.to_string())?
    } else {
        input.as_bytes().to_vec()
    };

    let mut rng = OsRng;
    let output_bytes = if encrypt {
        if public_key {
            // 公钥加密
            let pub_key = RsaPublicKey::from_public_key_pem(&key).map_err(|e| e.to_string())?;
            pub_key
                .encrypt(&mut rng, Pkcs1v15Encrypt, &input_bytes)
                .map_err(|e| e.to_string())?
        } else {
            // 私钥加密（签名场景）
            let priv_key = RsaPrivateKey::from_pkcs8_pem(&key).map_err(|e| e.to_string())?;
            priv_key
                .encrypt(&mut rng, Pkcs1v15Encrypt, &input_bytes)
                .map_err(|e| e.to_string())?
        }
    } else {
        if public_key {
            // 公钥解密（验签场景）
            let pub_key = RsaPublicKey::from_public_key_pem(&key).map_err(|e| e.to_string())?;
            pub_key
                .decrypt(Pkcs1v15Encrypt, &input_bytes)
                .map_err(|e| e.to_string())?
        } else {
            // 私钥解密
            let priv_key = RsaPrivateKey::from_pkcs8_pem(&key).map_err(|e| e.to_string())?;
            priv_key
                .decrypt(Pkcs1v15Encrypt, &input_bytes)
                .map_err(|e| e.to_string())?
        }
    };

    Ok(if output_base64 {
        general_purpose::STANDARD.encode(&output_bytes)
    } else {
        String::from_utf8(output_bytes).map_err(|e| e.to_string())?
    })
}

//! The Rust port of `portables/backup-seal/com/guocheng/mediapocket/backupseal/`.

#![forbid(unsafe_code)]

use aes_gcm::aead::Aead;
use aes_gcm::{Aes256Gcm, KeyInit, Nonce};
use sha2::Sha256;

/// Java `byte[]` crosses as `Vec<i64>` holding signed bytes (-128..127).
fn to_bytes(v: &[i64]) -> Vec<u8> {
    v.iter().map(|&b| b as i8 as u8).collect()
}

fn to_java(v: Vec<u8>) -> Vec<i64> {
    v.into_iter().map(|b| b as i8 as i64).collect()
}

const BAD: &str = "IllegalStateException: bad ciphertext or password";

/// Same checks, in the same order, as `BackupSealRules.checkKdf`, then PBKDF2-HMAC-SHA256 to a 256-bit key.
fn kdf_key(password: &str, salt: &[u8], iter: i64) -> Result<[u8; 32], String> {
    if salt.is_empty() {
        return Err("IllegalArgumentException: the salt parameter must not be empty".into());
    }
    if iter <= 0 {
        return Err("IllegalArgumentException: iteration count must be positive".into());
    }
    let mut key = [0u8; 32];
    pbkdf2::pbkdf2_hmac::<Sha256>(password.as_bytes(), salt, iter as u32, &mut key);
    Ok(key)
}

/// Port of `encrypt` (`portables/backup-seal/com/guocheng/mediapocket/backupseal/BackupSealRules.java`).
/// Output is ciphertext followed by the 16-byte tag.
pub fn encrypt(
    password: String,
    salt: Vec<i64>,
    iv: Vec<i64>,
    iter: i64,
    plain: Vec<i64>,
) -> Result<Vec<i64>, String> {
    let (salt, iv, plain) = (to_bytes(&salt), to_bytes(&iv), to_bytes(&plain));
    let key = kdf_key(&password, &salt, iter)?;
    if iv.len() != 12 {
        return Err("IllegalArgumentException: iv must be 12 bytes".into());
    }
    let aead = Aes256Gcm::new(&key.into());
    let out = aead
        .encrypt(Nonce::from_slice(&iv), plain.as_ref())
        .map_err(|_| "IllegalStateException: encryption failed".to_string())?;
    Ok(to_java(out))
}

/// Port of `decrypt`. A wrong password, a changed byte, a short input or an odd IV all give the same failure.
pub fn decrypt(
    password: String,
    salt: Vec<i64>,
    iv: Vec<i64>,
    iter: i64,
    data: Vec<i64>,
) -> Result<Vec<i64>, String> {
    let (salt, iv, data) = (to_bytes(&salt), to_bytes(&iv), to_bytes(&data));
    let key = kdf_key(&password, &salt, iter)?;
    if iv.len() != 12 || data.len() < 16 {
        return Err(BAD.into());
    }
    let aead = Aes256Gcm::new(&key.into());
    match aead.decrypt(Nonce::from_slice(&iv), data.as_ref()) {
        Ok(plain) => Ok(to_java(plain)),
        Err(_) => Err(BAD.into()),
    }
}

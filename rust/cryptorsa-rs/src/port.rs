//! The Rust port of `portables/crypto-rsa/com/guocheng/mediapocket/cryptorsa/`.

#![forbid(unsafe_code)]

fn from(mode: &str) -> Result<(String, i64), String> {
    match mode {
        "RSA/PKCS1" => Ok(("RSA/ECB/PKCS1Padding".to_string(), 11)),
        "RSA/None/NoPadding" => Ok(("RSA/ECB/NoPadding".to_string(), 0)),
        "RSA/None/OAEPPadding" => Ok(("RSA/ECB/OAEPWithSHA-1AndMGF1Padding".to_string(), 42)),
        _ => Err(format!(
            "GeneralSecurityException: Unsupported RSA mode: {mode}"
        )),
    }
}

/// Port of `rsaTransformation` (`portables/crypto-rsa/com/guocheng/mediapocket/cryptorsa/CryptoRsaRules.java:12`).
pub fn rsa_transformation(mode: String) -> Result<String, String> {
    Ok(from(&mode)?.0)
}

/// Port of `rsaPaddingOverhead` (`portables/crypto-rsa/com/guocheng/mediapocket/cryptorsa/CryptoRsaRules.java:17`).
pub fn rsa_padding_overhead(mode: String) -> Result<i64, String> {
    Ok(from(&mode)?.1)
}

/// Port of `rsaModeFlat` (`portables/crypto-rsa/com/guocheng/mediapocket/cryptorsa/CryptoRsaRules.java:22`).
pub fn rsa_mode_flat(mode: String) -> Result<Vec<String>, String> {
    let (t, o) = from(&mode)?;
    Ok(vec![t, o.to_string()])
}

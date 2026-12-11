//! The Rust port of `portables/backup-encode/com/guocheng/mediapocket/backupencode/`.

#![forbid(unsafe_code)]

pub fn include_key(with_secrets: bool, secret_key: bool, key_dirty: bool) -> Result<bool, String> {
    if with_secrets {
        return Ok(true);
    }
    Ok(!(secret_key || key_dirty))
}

pub fn seal_password_fault(password: String) -> Result<String, String> {
    // Java String.length() counts UTF-16 code units.
    if password.encode_utf16().count() < 4 {
        return Ok("密码至少 4 位".into());
    }
    Ok(String::new())
}

pub fn unseal_password_fault(password: String) -> Result<String, String> {
    if password.is_empty() {
        return Ok("这份备份已用密码加密，请输入密码".into());
    }
    Ok(String::new())
}

pub fn seal_iter_fault(iter: i64) -> Result<String, String> {
    if iter < 1000 || iter > 2_000_000 {
        return Ok("备份的加密参数无效".into());
    }
    Ok(String::new())
}

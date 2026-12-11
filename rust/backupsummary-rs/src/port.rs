//! The Rust port of `portables/backup-summary/com/guocheng/mediapocket/backupsummary/`.

#![forbid(unsafe_code)]

pub fn cell_array_len(cell_v: String) -> Result<i64, String> {
    let t = cell_v.trim();
    if !t.starts_with('[') {
        return Ok(0);
    }
    match array_len(t) {
        Ok(n) => Ok(n),
        Err(_) => Ok(0),
    }
}

pub fn open_error(
    app: String,
    has_prefs: bool,
    format: i64,
    max_format: i64,
) -> Result<String, String> {
    if app != "suiying" || !has_prefs {
        return Ok("这不是随影的备份文件".into());
    }
    if format > max_format {
        return Ok("备份来自更新的版本，请先升级随影".into());
    }
    Ok(String::new())
}

pub fn summary(
    version: String,
    keys: i64,
    favorites: i64,
    history: i64,
    emby_servers: i64,
    secrets: bool,
) -> Result<String, String> {
    let ver = if version.is_empty() {
        "?"
    } else {
        version.as_str()
    };
    let mut b = format!("版本 {ver} · {keys} 项设置");
    if emby_servers > 0 {
        b.push_str(&format!(" · Emby 服务器 {emby_servers} 台"));
    }
    if favorites > 0 {
        b.push_str(&format!(" · 收藏 {favorites}"));
    }
    if history > 0 {
        b.push_str(&format!(" · 观看记录 {history}"));
    }
    b.push_str(if secrets {
        " · 含账号与令牌"
    } else {
        " · 不含账号与令牌（恢复后需重新登录 Emby）"
    });
    Ok(b)
}

fn array_len(s: &str) -> Result<i64, ()> {
    let bytes = s.as_bytes();
    let mut i = 0usize;
    if i >= bytes.len() || bytes[i] != b'[' {
        return Err(());
    }
    i += 1;
    while i < bytes.len() && bytes[i].is_ascii_whitespace() {
        i += 1;
    }
    if i < bytes.len() && bytes[i] == b']' {
        return Ok(0);
    }
    let mut count = 0i64;
    while i < bytes.len() {
        i = skip_value(s, i)?;
        count += 1;
        while i < bytes.len() && bytes[i].is_ascii_whitespace() {
            i += 1;
        }
        if i >= bytes.len() {
            return Err(());
        }
        let c = bytes[i];
        i += 1;
        if c == b']' {
            return Ok(count);
        }
        if c != b',' {
            return Err(());
        }
        while i < bytes.len() && bytes[i].is_ascii_whitespace() {
            i += 1;
        }
    }
    Err(())
}

fn skip_value(s: &str, mut i: usize) -> Result<usize, ()> {
    let bytes = s.as_bytes();
    while i < bytes.len() && bytes[i].is_ascii_whitespace() {
        i += 1;
    }
    if i >= bytes.len() {
        return Err(());
    }
    match bytes[i] {
        b'"' => {
            i += 1;
            while i < bytes.len() {
                let x = bytes[i];
                i += 1;
                if x == b'\\' {
                    if i >= bytes.len() {
                        return Err(());
                    }
                    i += 1;
                } else if x == b'"' {
                    return Ok(i);
                }
            }
            Err(())
        }
        b'{' => skip_balanced(s, i, b'{', b'}'),
        b'[' => skip_balanced(s, i, b'[', b']'),
        b't' => expect(s, i, "true"),
        b'f' => expect(s, i, "false"),
        b'n' => expect(s, i, "null"),
        _ => {
            let start = i;
            if bytes[i] == b'-' {
                i += 1;
            }
            while i < bytes.len()
                && (bytes[i].is_ascii_digit()
                    || matches!(bytes[i], b'.' | b'e' | b'E' | b'+' | b'-'))
            {
                i += 1;
            }
            if i == start || (bytes[start] == b'-' && i == start + 1) {
                return Err(());
            }
            Ok(i)
        }
    }
}

fn skip_balanced(s: &str, mut i: usize, open: u8, close: u8) -> Result<usize, ()> {
    let bytes = s.as_bytes();
    let mut depth = 0i32;
    let mut in_str = false;
    while i < bytes.len() {
        let c = bytes[i];
        if in_str {
            if c == b'\\' {
                i += 2;
                continue;
            }
            if c == b'"' {
                in_str = false;
            }
            i += 1;
            continue;
        }
        if c == b'"' {
            in_str = true;
            i += 1;
            continue;
        }
        if c == open {
            depth += 1;
        } else if c == close {
            depth -= 1;
            if depth == 0 {
                return Ok(i + 1);
            }
        }
        i += 1;
    }
    Err(())
}

fn expect(s: &str, i: usize, lit: &str) -> Result<usize, ()> {
    if s[i..].starts_with(lit) {
        Ok(i + lit.len())
    } else {
        Err(())
    }
}

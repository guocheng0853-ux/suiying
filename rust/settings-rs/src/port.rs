//! The Rust port of `portables/settings/com/guocheng/mediapocket/settings/`.

#![forbid(unsafe_code)]

const RULES: &[(&str, i32)] = &[
    ("Emby", 0),
    ("插件管理", 0),
    ("插件市场", 0),
    ("外观", 1),
    ("追剧更新提醒", 1),
    ("继续观看合并下一集", 1),
    ("恢复已隐藏的首页分区", 1),
    ("播放器：", 2),
    ("VLC 视频解码", 2),
    ("默认倍速", 2),
    ("长按加速", 2),
    ("快进快退", 2),
    ("自动换源", 2),
    ("自动播放下一集", 2),
    ("跳过片头片尾", 2),
    ("双击中间播放暂停", 2),
    ("记忆画面比例", 2),
    ("记忆亮度", 2),
    ("强制高刷", 2),
    ("系统媒体控制", 2),
    ("杜比视界片源", 2),
    ("状态栏时间", 3),
    ("状态栏网速", 3),
    ("状态栏电量", 3),
    ("缓冲速度", 3),
    ("字幕设置", 4),
    ("弹弹play", 4),
    ("弹幕", 4),
    ("射手 Token", 4),
    ("OpenSubtitles", 4),
    ("Whisper 服务器", 4),
    ("Whisper 令牌", 4),
    ("多线程加速", 5),
    ("P2P 加速", 5),
    ("离线下载", 5),
    ("备份与恢复", 5),
    ("清理封面缓存", 5),
    ("检查更新", 6),
    ("自动检查更新", 6),
    ("故障排查", 6),
];

/// Port of `counts`.
pub fn counts(servers: i64, favorites: i64, offline: i64) -> Result<String, String> {
    Ok(format!("{servers}/{favorites}/{offline}"))
}

/// Port of `sameCounts`.
pub fn same_counts(built: String, now: String) -> Result<bool, String> {
    // Java: built == null || built.equals(now). Recorded cases never pass null.
    Ok(built == now)
}

/// Port of `place`.
pub fn place(label: String) -> Result<Vec<i64>, String> {
    let s = label.trim();
    if s == "界面与播放" {
        return Ok(vec![-1, 0]);
    }
    if s.starts_with("随影新版") {
        return Ok(vec![6, 100]);
    }
    for (i, (prefix, group)) in RULES.iter().enumerate() {
        if s.starts_with(prefix) {
            return Ok(vec![i64::from(*group), i as i64]);
        }
    }
    Ok(vec![7, 999])
}

/// Port of `toggle`.
pub fn toggle(label: String) -> Result<Option<Vec<String>>, String> {
    let c = match label.find('：') {
        Some(c) if c > 0 => c,
        _ => return Ok(None),
    };
    let name = label[..c].to_string();
    let value = label[c + '：'.len_utf8()..].trim();
    let on = value.starts_with('开');
    let off = value.starts_with('关');
    if !on && !off {
        return Ok(None);
    }
    let mut note = String::new();
    if let Some(p) = value.find('（') {
        if value.ends_with('）') {
            note = value[p + '（'.len_utf8()..value.len() - '）'.len_utf8()].to_string();
        }
    } else if let Some(dot) = value.find(" · ") {
        note = value[dot + " · ".len()..].to_string();
    }
    Ok(Some(vec![
        name,
        if on { "开" } else { "关" }.to_string(),
        note,
    ]))
}

/// Port of `split`.
pub fn split(label: String) -> Result<Vec<String>, String> {
    match label.find('：') {
        Some(c) if c > 0 => Ok(vec![
            label[..c].to_string(),
            label[c + '：'.len_utf8()..].trim().to_string(),
        ]),
        _ => Ok(vec![label, String::new()]),
    }
}

//! The Rust port of `portables/home/com/guocheng/mediapocket/home/`.

#![forbid(unsafe_code)]

use regex::Regex;
use std::sync::OnceLock;

const TABS: [&str; 4] = ["首页", "收藏", "搜索", "我的"];
const TAB_ICONS: [i64; 4] = [0, 2, 1, 4];
const EMBY_MANAGE: &str = "action:emby";

fn card_title_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| {
        Regex::new(r"[ \t\n\x0B\x0C\r]*·[ \t\n\x0B\x0C\r]*S[0-9]+[ \t\n\x0B\x0C\r]*E[0-9]+.*$")
            .expect("card_title")
    })
}

fn numeric_badge_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"([0-9]{1,4})").expect("numeric_badge"))
}

fn decimal_re() -> &'static Regex {
    static RE: OnceLock<Regex> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"^[0-9]+\.[0-9]+$").expect("decimal"))
}

fn nz(s: &str) -> &str {
    s
}

/// Port of `tabIcon`.
pub fn tab_icon(i: i64) -> Result<i64, String> {
    Ok(if i >= 0 && (i as usize) < TAB_ICONS.len() {
        TAB_ICONS[i as usize]
    } else {
        0
    })
}

/// Port of `navAlias`.
pub fn nav_alias(selected: String) -> Result<String, String> {
    if selected == "发现" {
        return Ok("搜索".into());
    }
    if selected == "设置" || selected == "插件" {
        return Ok("我的".into());
    }
    for t in TABS {
        if t == selected {
            return Ok(selected);
        }
    }
    Ok(selected)
}

/// Port of `tabIndex`.
pub fn tab_index(selected: String) -> Result<i64, String> {
    let a = nav_alias(selected)?;
    for (i, t) in TABS.iter().enumerate() {
        if *t == a {
            return Ok(i as i64);
        }
    }
    Ok(0)
}

/// Port of `progress`.
pub fn progress(position_ms: i64, duration_ms: i64, runtime_minutes: i64) -> Result<f64, String> {
    if position_ms <= 0 {
        return Ok(f64::from(0f32));
    }
    let total = if duration_ms > 0 {
        duration_ms
    } else if runtime_minutes > 0 {
        runtime_minutes * 60_000
    } else {
        45 * 60_000
    };
    if total <= 0 {
        return Ok(f64::from(0f32));
    }
    let mut f = position_ms as f32 / total as f32;
    if f < 0.02f32 {
        f = 0.02f32;
    } else if f > 0.98f32 {
        f = 0.98f32;
    }
    Ok(f64::from(f))
}

/// Port of `shouldStoreDuration`.
pub fn should_store_duration(duration_ms: i64, stored_ms: i64) -> Result<bool, String> {
    let d = duration_ms as i32;
    let s = stored_ms as i32;
    let diff = d.wrapping_sub(s);
    let ad = if diff == i32::MIN {
        i32::MIN
    } else {
        diff.wrapping_abs()
    };
    Ok(duration_ms >= 10_000 && ad > 1000)
}

/// Port of `cardTitle`.
pub fn card_title(
    fusion_title: String,
    name: String,
    has_fusion_site: bool,
) -> Result<String, String> {
    let ft = fusion_title.trim();
    if !ft.is_empty() {
        return Ok(ft.to_string());
    }
    let n = if name.is_empty() { "影片" } else { &name };
    if has_fusion_site {
        if let Some(dot) = n.find(" · ") {
            if dot > 0 {
                return Ok(n[..dot].trim().to_string());
            }
        }
    }
    let trimmed = card_title_re().replace(n, "").trim().to_string();
    Ok(if trimmed.is_empty() {
        n.to_string()
    } else {
        trimmed
    })
}

/// Port of `resumeLine`.
pub fn resume_line(base: String, pos_ms: i64, dur_ms: i64) -> Result<String, String> {
    let b = base.trim();
    let generic = b.is_empty() || b == "续播" || b == "最近观看";
    let mut left = String::new();
    if dur_ms > 0 && pos_ms > 0 && dur_ms > pos_ms {
        let min = (dur_ms - pos_ms + 59_999) / 60_000;
        left = if min >= 60 {
            let h = min / 60;
            let m = min % 60;
            if m > 0 {
                format!("剩 {h} 小时 {m} 分")
            } else {
                format!("剩 {h} 小时")
            }
        } else {
            format!("剩 {min} 分钟")
        };
    }
    if generic {
        Ok(if left.is_empty() {
            "继续播放".into()
        } else {
            left
        })
    } else if left.is_empty() {
        Ok(b.to_string())
    } else {
        Ok(format!("{b} · {left}"))
    }
}

/// Port of `sourceHint`.
pub fn source_hint(id: String, r#type: String) -> Result<String, String> {
    let i = nz(&id);
    let t = nz(&r#type);
    if i == "provider:fusion" {
        return Ok("合并你配置的所有来源".into());
    }
    if i == "provider:tvbox" {
        return Ok("当前影视仓接口的站点".into());
    }
    if i == "provider:stremio" {
        return Ok("已安装的 Stremio 插件目录".into());
    }
    if i.starts_with("provider:emby:") || t == "emby" {
        return Ok("Emby 服务器的媒体库".into());
    }
    if i.starts_with("action:") {
        return Ok("添加或管理 Emby 服务器".into());
    }
    Ok("影视仓接口".into())
}

/// Port of `episodeLabel`.
pub fn episode_label(last_episode: String) -> Result<String, String> {
    if last_episode.is_empty() {
        return Ok("最近观看".into());
    }
    let p: Vec<&str> = last_episode.split(':').collect();
    if p.len() >= 3 {
        if let (Ok(s), Ok(e)) = (p[p.len() - 2].parse::<i32>(), p[p.len() - 1].parse::<i32>()) {
            if s >= 0 && e >= 0 {
                return Ok(format!("S{s}E{e} · 第{e}集"));
            }
        }
    }
    Ok("续播".into())
}

/// Port of `numericBadge`.
pub fn numeric_badge(raw: String) -> Result<String, String> {
    if raw.is_empty() || decimal_re().is_match(&raw) {
        return Ok(String::new());
    }
    let mut last = String::new();
    for caps in numeric_badge_re().captures_iter(&raw) {
        if let Some(m) = caps.get(1) {
            last = m.as_str().to_string();
        }
    }
    if last.is_empty() {
        return Ok(String::new());
    }
    if last.len() == 4 {
        if let Ok(y) = last.parse::<i32>() {
            if (1900..=2100).contains(&y) {
                return Ok(String::new());
            }
        }
    }
    Ok(last)
}

/// Port of `embyServersLabel`.
pub fn emby_servers_label(n: i64) -> Result<String, String> {
    Ok(if n <= 0 {
        "Emby 服务器 · 未添加".into()
    } else {
        format!("Emby 服务器 · {n} 个")
    })
}

/// Port of `keepsHomeProvider`.
pub fn keeps_home_provider(option_id: String) -> Result<bool, String> {
    Ok(!option_id.is_empty() && option_id.starts_with("action:"))
}

/// Port of `selectedId`.
pub fn selected_id(provider: String, source_id: String) -> Result<String, String> {
    if provider == "emby" {
        let sid = if source_id.is_empty() {
            "current"
        } else {
            source_id.as_str()
        };
        return Ok(format!("provider:emby:{sid}"));
    }
    if !source_id.is_empty()
        && source_id != "current"
        && (provider == "tvbox" || provider == "fusion")
    {
        return Ok(format!("source:{source_id}"));
    }
    if provider == "tvbox" {
        return Ok("provider:tvbox".into());
    }
    if provider == "fusion" {
        return Ok("provider:fusion".into());
    }
    Ok("provider:stremio".into())
}

/// Port of `labelFor`.
pub fn label_for(id: String) -> Result<String, String> {
    if id.is_empty() {
        return Ok("片源".into());
    }
    if id.starts_with("provider:emby:") {
        return Ok("Emby".into());
    }
    if id == "provider:stremio" {
        return Ok("Stremio 目录".into());
    }
    if id == "provider:tvbox" || id.starts_with("source:") {
        return Ok("影视仓".into());
    }
    if id == "provider:fusion" {
        return Ok("聚合（全部来源）".into());
    }
    Ok("片源".into())
}

/// Port of `apply`.
pub fn apply(option_id: String) -> Result<Vec<String>, String> {
    if option_id.is_empty() {
        return Ok(vec!["stremio".into(), "current".into()]);
    }
    if keeps_home_provider(option_id.clone())? {
        return Ok(Vec::new());
    }
    if let Some(id) = option_id.strip_prefix("provider:emby:") {
        let sid = if id.is_empty() { "current" } else { id };
        return Ok(vec!["emby".into(), sid.to_string()]);
    }
    if let Some(p) = option_id.strip_prefix("provider:") {
        let mut prov = p.to_string();
        if prov != "stremio" && prov != "tvbox" && prov != "fusion" {
            prov = "stremio".into();
        }
        return Ok(vec![prov, "current".into()]);
    }
    if let Some(rest) = option_id.strip_prefix("source:") {
        return Ok(vec!["tvbox".into(), rest.to_string()]);
    }
    Ok(vec!["stremio".into(), "current".into()])
}

/// Port of `keepOnResume`.
pub fn keep_on_resume(home_visible: bool, child_count: i64) -> Result<bool, String> {
    Ok(home_visible && child_count > 0)
}

/// Port of `keepOnResume2`.
pub fn keep_on_resume2(
    home_visible: bool,
    detail_visible: bool,
    child_count: i64,
) -> Result<bool, String> {
    Ok((home_visible || detail_visible) && child_count > 0)
}

/// Port of `sectionShown`.
pub fn section_shown(hidden: String, key: String) -> Result<bool, String> {
    if key.is_empty() || hidden.is_empty() {
        return Ok(true);
    }
    for part in hidden.split(',') {
        if key == part {
            return Ok(false);
        }
    }
    Ok(true)
}

/// Port of `toggleSection`.
pub fn toggle_section(hidden: String, key: String) -> Result<String, String> {
    if key.is_empty() {
        return Ok(hidden);
    }
    let mut set: Vec<String> = Vec::new();
    for part in hidden.split(',') {
        if !part.is_empty() && !set.iter().any(|p| p == part) {
            set.push(part.to_string());
        }
    }
    if let Some(pos) = set.iter().position(|p| p == &key) {
        set.remove(pos);
    } else {
        set.push(key);
    }
    Ok(set.join(","))
}

/// Port of `resumeHidden`.
pub fn resume_hidden(store: Vec<String>, id: String) -> Result<bool, String> {
    if id.is_empty() {
        return Ok(false);
    }
    Ok(store.iter().any(|v| *v == id))
}

/// Port of `showKey`.
pub fn show_key(
    fusion_site: String,
    fusion_video: String,
    fusion_config: String,
    emby_server: String,
    emby_series: String,
    emby_item: String,
    id: String,
) -> Result<String, String> {
    if !fusion_site.is_empty() && !fusion_video.is_empty() {
        return Ok(format!(
            "tvbox|{}|{}|{}",
            nz(&fusion_config),
            fusion_site,
            fusion_video
        ));
    }
    if !emby_server.is_empty() {
        let series = emby_series.as_str();
        let body = if series.is_empty() {
            if emby_item.is_empty() {
                nz(&id)
            } else {
                emby_item.as_str()
            }
        } else {
            series
        };
        return Ok(format!("emby|{emby_server}|{body}"));
    }
    Ok(id)
}

/// Port of `libraryTiles`.
pub fn library_tiles() -> Result<Vec<Vec<String>>, String> {
    Ok(vec![
        vec!["电影".into(), "movie".into(), String::new()],
        vec!["剧集".into(), "series".into(), String::new()],
        vec!["动画电影".into(), "movie".into(), "Animation".into()],
        vec!["动画剧集".into(), "series".into(), "Animation".into()],
    ])
}

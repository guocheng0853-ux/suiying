package com.guocheng.mediapocket.settings;

/** SettingsRules for the APK via {@link rustanything.SettingsRsNative} (ADR-010). */
public final class SettingsRules {
  private SettingsRules() {}

  public static final String[] GROUPS = {
    "来源与插件", "首页与外观", "播放", "播放页显示", "字幕与弹幕", "网络与存储", "关于与故障排查", "其他"
  };
  public static final String[][] RULES = {
    {"Emby", "0"},
    {"插件管理", "0"},
    {"插件市场", "0"},
    {"外观", "1"},
    {"追剧更新提醒", "1"},
    {"继续观看合并下一集", "1"},
    {"恢复已隐藏的首页分区", "1"},
    {"播放器：", "2"},
    {"VLC 视频解码", "2"},
    {"默认倍速", "2"},
    {"长按加速", "2"},
    {"快进快退", "2"},
    {"自动换源", "2"},
    {"自动播放下一集", "2"},
    {"跳过片头片尾", "2"},
    {"双击中间播放暂停", "2"},
    {"记忆画面比例", "2"},
    {"记忆亮度", "2"},
    {"强制高刷", "2"},
    {"系统媒体控制", "2"},
    {"杜比视界片源", "2"},
    {"状态栏时间", "3"},
    {"状态栏网速", "3"},
    {"状态栏电量", "3"},
    {"缓冲速度", "3"},
    {"字幕设置", "4"},
    {"弹弹play", "4"},
    {"弹幕", "4"},
    {"射手 Token", "4"},
    {"OpenSubtitles", "4"},
    {"Whisper 服务器", "4"},
    {"Whisper 令牌", "4"},
    {"多线程加速", "5"},
    {"P2P 加速", "5"},
    {"离线下载", "5"},
    {"备份与恢复", "5"},
    {"清理封面缓存", "5"},
    {"检查更新", "6"},
    {"自动检查更新", "6"},
    {"故障排查", "6"},
  };

  public static String counts(int servers, int favorites, int offline) {
    return rustanything.SettingsRsNative.call_counts(servers, favorites, offline);
  }

  public static boolean sameCounts(String built, String now) {
    return rustanything.SettingsRsNative.call_sameCounts(built, now);
  }

  public static int[] place(String label) {
    return rustanything.SettingsRsNative.call_place(label);
  }

  public static String[] toggle(String label) {
    Object raw = rustanything.SettingsRsNative.invoke("toggle", Object.class, label);
    if (raw == null) return null;
    return (String[]) rustanything.RustAnythingJson.convert(raw, String[].class);
  }

  public static String[] split(String label) {
    return rustanything.SettingsRsNative.call_split(label);
  }
}

package com.guocheng.mediapocket;

/** 详情片源弹窗：空态种类、读屏文案、失败判定（纯字符串，不改查询逻辑）。 */
final class StremioSourceRules {
  private StremioSourceRules() {}

  static final int ROW_MIN_DP = 48;
  /** 0=隐藏空态；1=全部无源；2=筛空。 */
  static final int EMPTY_HIDE = 0, EMPTY_NONE = 1, EMPTY_FILTERED = 2;

  static int emptyKind(boolean finished, boolean hasGroups, int totalCount, int matchCount) {
    if (!finished || !hasGroups) return EMPTY_HIDE;
    if (totalCount == 0) return EMPTY_NONE;
    if (matchCount == 0) return EMPTY_FILTERED;
    return EMPTY_HIDE;
  }

  static String emptyMessage(int kind) {
    if (kind == EMPTY_NONE) return "暂无播放源 · 可全部重试，或查看下方插件状态";
    if (kind == EMPTY_FILTERED) return "暂无符合筛选的播放源";
    return "";
  }

  static String emptyAction(int kind) {
    if (kind == EMPTY_FILTERED) return "清除筛选";
    if (kind == EMPTY_NONE) return "全部重试";
    return "";
  }

  static String noAddonMessage() {
    return "还没有支持此影片的视频源插件。请添加声明 stream 资源的插件后再试。";
  }

  static String streamTalk(String title, String meta, boolean playable) {
    String t = title == null || title.isEmpty() ? "片源" : title.trim();
    String m = meta == null || meta.isEmpty() ? "" : "，" + meta.trim();
    return t + m + (playable ? "，可播放" : "，不可播放");
  }

  static String filtersTalk(String... chipLabels) {
    StringBuilder b = new StringBuilder("当前筛选");
    if (chipLabels != null) for (String c : chipLabels) {
      if (c == null || c.isEmpty()) continue;
      String clean = c.replace("  ⌄", "").trim();
      if (clean.isEmpty()) continue;
      b.append('，').append(clean);
    }
    return b.toString();
  }

  static boolean failed(String status) {
    return status != null && status.startsWith("查询失败");
  }
}

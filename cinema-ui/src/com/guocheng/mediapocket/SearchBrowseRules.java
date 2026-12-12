package com.guocheng.mediapocket;

/** 搜索页空态文案与读屏（不改检索逻辑）。 */
final class SearchBrowseRules {
  private SearchBrowseRules() {}

  static final int TOUCH_DP = 48;

  static String idleMessage() {
    return "输入片名搜索电影或剧集。也可在上方 Emby 区同步查已添加的服务器。";
  }

  static String emptyQueryMessage() {
    return "请先输入片名再搜索。";
  }

  static String noResultMessage(String query) {
    String q = query == null ? "" : query.trim();
    if (q.isEmpty()) return "没有找到匹配的影片。";
    return "没有找到「" + q + "」。可换个关键词，或清空后重试。";
  }

  static String noResultAction() {
    return "清空关键词";
  }

  static String idleAction() {
    return "回首页";
  }

  static String embyNoneMessage(String reason) {
    if (reason != null && !reason.trim().isEmpty()) return reason.trim();
    return "Emby 没有匹配的影片";
  }

  static String embyRetryAction() {
    return "重试";
  }

  static String inputDescription() {
    return "搜索影片";
  }

  static String chipTalk(String label, boolean selected) {
    String name = label == null || label.isEmpty() ? "选项" : label;
    return selected ? name + "，已选" : name + "，可切换";
  }
}

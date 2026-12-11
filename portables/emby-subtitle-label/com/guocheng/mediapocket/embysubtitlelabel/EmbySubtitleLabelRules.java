package com.guocheng.mediapocket.embysubtitlelabel;

/**
 * Portable EmbyApi.subtitles() display name.
 * Host resolves {@code optString("DisplayTitle", optString("Language","字幕"))} into {@code seed}.
 */
public final class EmbySubtitleLabelRules {
  private EmbySubtitleLabelRules() {}

  public static String subtitleLabel(String seed, boolean external) {
    String name =
        seed == null || seed.isEmpty() ? (external ? "外挂字幕" : "内嵌字幕") : seed;
    return name + (external ? " · 外挂" : " · 内嵌");
  }
}

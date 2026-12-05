package com.guocheng.mediapocket;

/** 字幕文本门面。纯逻辑在 {@link com.guocheng.mediapocket.subtitletext.SubtitleTextRules}。 */
final class SubtitleTextRules {
  private SubtitleTextRules() {}

  static String decode(byte[] b) throws Exception {
    return com.guocheng.mediapocket.subtitletext.SubtitleTextRules.decode(b);
  }

  static String timeline(String text) {
    return com.guocheng.mediapocket.subtitletext.SubtitleTextRules.timeline(text);
  }

  static String time(String raw) {
    return com.guocheng.mediapocket.subtitletext.SubtitleTextRules.time(raw);
  }
}

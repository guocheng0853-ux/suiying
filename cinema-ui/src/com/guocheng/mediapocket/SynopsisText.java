package com.guocheng.mediapocket;

/**
 * TVBox vod_content HTML → plain text. Logic via {@link
 * com.guocheng.mediapocket.synopsis.SynopsisTextRules}.
 */
final class SynopsisText {
  private SynopsisText() {}

  static String plain(String html) {
    if (html == null) return "";
    return com.guocheng.mediapocket.synopsis.SynopsisTextRules.plain(html);
  }

  static String decode(String s) {
    return com.guocheng.mediapocket.synopsis.SynopsisTextRules.decode(s);
  }

  static String scan(String s, boolean ampersand) {
    return com.guocheng.mediapocket.synopsis.SynopsisTextRules.scan(s, ampersand);
  }

  static String entity(String body) {
    return com.guocheng.mediapocket.synopsis.SynopsisTextRules.entity(body);
  }

  static String numeric(String body) {
    return com.guocheng.mediapocket.synopsis.SynopsisTextRules.numeric(body);
  }

  static boolean word(char c) {
    return c >= '0' && c <= '9' || c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z';
  }

  static boolean letter(int c) {
    return com.guocheng.mediapocket.synopsis.SynopsisTextRules.letter(c);
  }
}

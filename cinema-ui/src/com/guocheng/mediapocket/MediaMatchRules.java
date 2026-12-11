package com.guocheng.mediapocket;

/**
 * 片名匹配门面。纯逻辑在 {@link
 * com.guocheng.mediapocket.mediamatch.MediaMatchRules}（rust-anything 可移植单元）。
 */
final class MediaMatchRules {
  private MediaMatchRules() {}

  static String clean(String title) {
    return com.guocheng.mediapocket.mediamatch.MediaMatchRules.clean(title);
  }

  static String key(String name) {
    return com.guocheng.mediapocket.mediamatch.MediaMatchRules.key(name);
  }

  static String imdb(String value) {
    return com.guocheng.mediapocket.mediamatch.MediaMatchRules.imdb(value);
  }

  static int[] episode(String value) {
    return com.guocheng.mediapocket.mediamatch.MediaMatchRules.episode(value);
  }
}
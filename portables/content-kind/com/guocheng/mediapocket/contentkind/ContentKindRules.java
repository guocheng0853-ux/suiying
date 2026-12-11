package com.guocheng.mediapocket.contentkind;

/**
 * Portable {@code NetworkTrace.kind}: classify response bytes without storing bodies.
 * Host / ThreadLocal event log stay in runtime-src.
 */
public final class ContentKindRules {
  private ContentKindRules() {}

  /**
   * Skip ASCII space/tab/LF/CR; first other byte decides {@code json_like} / {@code html_like} /
   * {@code other}. Empty or all-whitespace → {@code empty}.
   */
  public static String kind(byte[] bytes) {
    if (bytes == null) return "empty";
    for (byte b : bytes) {
      int c = b & 255;
      if (c == 32 || c == 9 || c == 10 || c == 13) continue;
      return c == '{' || c == '[' ? "json_like" : c == '<' ? "html_like" : "other";
    }
    return "empty";
  }
}

package com.guocheng.mediapocket.debugtext;

/**
 * Debug text sanitizer (no Android deps): keep hostnames of URLs, mask common token query params.
 */
public final class DebugTextRules {
  private DebugTextRules() {}

  public static String sanitize(String s) {
    if (s == null) return "";
    return s.replaceAll("(?i)\\b(https?|rtsp|rtmp|magnet):(//)?([^/\\s?#\"']*)[^\\s\"']*", "$1:$2$3/…")
        .replaceAll("(?i)(token|key|auth|sign|pwd|password|cookie)=([^&\\s]+)", "$1=…");
  }
}

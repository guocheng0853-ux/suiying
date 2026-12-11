package com.guocheng.mediapocket.onlinesubtitlehit;

/**
 * Flattened OnlineSubtitle Hit helpers: source label, HTTP URL gate, and Assrt status fault text.
 */
public final class OnlineSubtitleHitRules {
  private OnlineSubtitleHitRules() {}

  public static String hitLabel(String source, String name) {
    String src =
        "assrt".equals(source) ? "射手" : "xunlei".equals(source) ? "迅雷" : "OpenSubtitles";
    String n = name == null || name.isEmpty() ? (source == null ? "" : source) : name;
    return src + " · " + n;
  }

  /** Keep only http(s) URLs; otherwise empty. */
  public static String httpUrlOrEmpty(String url) {
    if (url == null) return "";
    return url.startsWith("https://") || url.startsWith("http://") ? url : "";
  }

  /**
   * Empty when status is ok ({@code 0}). Non-empty message should be thrown as {@code
   * IllegalArgumentException} by the facade when status != 0.
   */
  public static String assrtStatusFault(int status, String msg) {
    if (status == 0) return "";
    if (msg == null || msg.isEmpty()) return "";
    return "射手接口：" + msg;
  }

  /** OpenSubtitles message wrapper used when {@code data} is missing. */
  public static boolean shouldThrowOsMessage(String message) {
    return message != null && !message.isEmpty();
  }
}

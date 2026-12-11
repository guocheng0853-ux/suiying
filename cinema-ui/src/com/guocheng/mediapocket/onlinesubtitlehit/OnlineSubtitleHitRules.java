package com.guocheng.mediapocket.onlinesubtitlehit;

/** OnlineSubtitleHitRules for the APK via {@link rustanything.OnlinesubtitlehitRsNative} (ADR-010). */
public final class OnlineSubtitleHitRules {
  private OnlineSubtitleHitRules() {}

  public static String hitLabel(String source, String name) {
    return rustanything.OnlinesubtitlehitRsNative.call_hitLabel(
        source == null ? "" : source, name == null ? "" : name);
  }

  public static String httpUrlOrEmpty(String url) {
    return rustanything.OnlinesubtitlehitRsNative.call_httpUrlOrEmpty(url == null ? "" : url);
  }

  public static String assrtStatusFault(int status, String msg) {
    return rustanything.OnlinesubtitlehitRsNative.call_assrtStatusFault(
        status, msg == null ? "" : msg);
  }

  public static boolean shouldThrowOsMessage(String message) {
    return rustanything.OnlinesubtitlehitRsNative.call_shouldThrowOsMessage(
        message == null ? "" : message);
  }
}

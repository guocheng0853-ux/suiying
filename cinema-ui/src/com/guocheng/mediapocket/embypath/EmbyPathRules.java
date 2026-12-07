package com.guocheng.mediapocket.embypath;

/** EmbyPathRules for the APK via {@link rustanything.EmbypathRsNative} (ADR-010). */
public final class EmbyPathRules {
  public static final String VERSION = "0.1.72";
  public static final String CLIENT = "MediaPocket";
  public static final long TICKS_PER_MS = 10000L;

  private EmbyPathRules() {}

  public static String authorization(
      String client, String device, String deviceId, String version, String token) {
    return rustanything.EmbypathRsNative.call_authorization(
        client, device, deviceId, version, token);
  }

  public static String hideResumePath(String userId, String itemId, boolean hide) {
    return rustanything.EmbypathRsNative.call_hideResumePath(userId, itemId, hide);
  }

  public static String thumbnailSetPath(String itemId, String mediaSourceId, int width) {
    return rustanything.EmbypathRsNative.call_thumbnailSetPath(itemId, mediaSourceId, width);
  }

  public static String bifPath(String itemId, String mediaSourceId) {
    return rustanything.EmbypathRsNative.call_bifPath(itemId, mediaSourceId);
  }

  public static int thumbnailIndex(long[] ticks, long target) {
    return rustanything.EmbypathRsNative.call_thumbnailIndex(ticks, target);
  }

  public static String runtimeLabel(long ticks) {
    return rustanything.EmbypathRsNative.call_runtimeLabel(ticks);
  }
}

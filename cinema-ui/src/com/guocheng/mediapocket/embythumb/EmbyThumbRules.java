package com.guocheng.mediapocket.embythumb;

/** EmbyThumbRules for the APK via {@link rustanything.EmbythumbRsNative} (ADR-010). */
public final class EmbyThumbRules {
  private EmbyThumbRules() {}

  public static long[] thumbnailTicks(boolean[] hasPosition, long[] ticks) {
    return rustanything.EmbythumbRsNative.call_thumbnailTicks(
        hasPosition == null ? new boolean[0] : hasPosition,
        ticks == null ? new long[0] : ticks);
  }

  public static String[] thumbnailTags(boolean[] hasPosition, String[] tags) {
    return rustanything.EmbythumbRsNative.call_thumbnailTags(
        hasPosition == null ? new boolean[0] : hasPosition,
        tags == null ? new String[0] : tags);
  }
}

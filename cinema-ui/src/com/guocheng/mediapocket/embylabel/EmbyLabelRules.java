package com.guocheng.mediapocket.embylabel;

/** EmbyLabelRules for the APK via {@link rustanything.EmbylabelRsNative} (ADR-010). */
public final class EmbyLabelRules {
  private EmbyLabelRules() {}

  public static String rating(boolean hasValue, double value) {
    return rustanything.EmbylabelRsNative.call_rating(hasValue, value);
  }

  public static String line(
      String type,
      int season,
      int episode,
      String title,
      String series,
      long playbackPositionTicks) {
    return rustanything.EmbylabelRsNative.call_line(
        type == null ? "" : type,
        season,
        episode,
        title == null ? "" : title,
        series == null ? "" : series,
        playbackPositionTicks);
  }

  public static boolean libraryTypeOk(String type) {
    return rustanything.EmbylabelRsNative.call_libraryTypeOk(type == null ? "" : type);
  }

  public static boolean conflict(String message) {
    return rustanything.EmbylabelRsNative.call_conflict(message == null ? "" : message);
  }
}

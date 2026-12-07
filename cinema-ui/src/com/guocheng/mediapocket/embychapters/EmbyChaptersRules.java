package com.guocheng.mediapocket.embychapters;

/** EmbyChaptersRules for the APK via {@link rustanything.EmbychaptersRsNative} (ADR-010). */
public final class EmbyChaptersRules {
  private EmbyChaptersRules() {}

  public static boolean isMarker(String marker) {
    return rustanything.EmbychaptersRsNative.call_isMarker(marker == null ? "" : marker);
  }

  public static int[] keepIndices(String[] markers, String[] names, String[] imageTags) {
    return rustanything.EmbychaptersRsNative.call_keepIndices(
        markers == null ? new String[0] : markers,
        names == null ? new String[0] : names,
        imageTags == null ? new String[0] : imageTags);
  }

  public static String displayName(String name, int outIndex) {
    return rustanything.EmbychaptersRsNative.call_displayName(name == null ? "" : name, outIndex);
  }
}

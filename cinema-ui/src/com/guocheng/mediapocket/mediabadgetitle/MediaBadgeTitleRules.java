package com.guocheng.mediapocket.mediabadgetitle;

/** MediaBadgeTitleRules for the APK via {@link rustanything.MediabadgetitleRsNative} (ADR-010). */
public final class MediaBadgeTitleRules {
  private MediaBadgeTitleRules() {}

  public static boolean chineseSub(String language, String displayTitle, String title) {
    return rustanything.MediabadgetitleRsNative.call_chineseSub(
        language == null ? "" : language,
        displayTitle == null ? "" : displayTitle,
        title == null ? "" : title);
  }

  public static String episodeTitle(int indexNumber, String name) {
    return rustanything.MediabadgetitleRsNative.call_episodeTitle(
        indexNumber, name == null ? "" : name);
  }
}

package com.guocheng.mediapocket.sourcesearch;

import java.util.Arrays;
import java.util.List;

/** SourceSearchRules for the APK via {@link rustanything.SourceSearchRsNative} (ADR-010). */
public final class SourceSearchRules {
  private SourceSearchRules() {}

  public static List<String> keywords(String title) {
    String clean = com.guocheng.mediapocket.mediamatch.MediaMatchRules.clean(title);
    String[] out = rustanything.SourceSearchRsNative.call_keywordsFromClean(clean);
    return Arrays.asList(out == null ? new String[0] : out);
  }

  public static String year(String value) {
    return rustanything.SourceSearchRsNative.call_year(value);
  }

  public static boolean sameFilm(String name, String release, String wanted, String wantedYear) {
    return rustanything.SourceSearchRsNative.call_sameFilm(
        com.guocheng.mediapocket.mediamatch.MediaMatchRules.key(name),
        com.guocheng.mediapocket.mediamatch.MediaMatchRules.key(wanted),
        release,
        wantedYear);
  }
}

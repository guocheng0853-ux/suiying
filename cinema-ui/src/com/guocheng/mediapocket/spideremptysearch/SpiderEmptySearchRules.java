package com.guocheng.mediapocket.spideremptysearch;

/** SpiderEmptySearchRules for the APK via {@link rustanything.SpideremptysearchRsNative} (ADR-010). */
public final class SpiderEmptySearchRules {
  private SpiderEmptySearchRules() {}

  public static boolean emptySearch(String value) {
    return rustanything.SpideremptysearchRsNative.call_emptySearch(value == null ? "" : value);
  }
}

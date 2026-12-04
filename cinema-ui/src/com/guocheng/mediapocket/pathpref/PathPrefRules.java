package com.guocheng.mediapocket.pathpref;

/** PathPrefRules for the APK via {@link rustanything.PathprefRsNative} (ADR-010). */
public final class PathPrefRules {
  private PathPrefRules() {}

  public static String wallName(int index) {
    return rustanything.PathprefRsNative.call_wallName(index);
  }

  public static String wallCacheName() {
    return rustanything.PathprefRsNative.call_wallCacheName();
  }

  public static boolean numberIsFloat(String text) {
    if (text == null) return false;
    return rustanything.PathprefRsNative.call_numberIsFloat(text);
  }

  public static int numberKind(String text) {
    return text == null ? 0 : rustanything.PathprefRsNative.call_numberKind(text);
  }
}

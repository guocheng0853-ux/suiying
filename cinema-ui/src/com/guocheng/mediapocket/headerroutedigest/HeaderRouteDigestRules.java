package com.guocheng.mediapocket.headerroutedigest;

/** HeaderRouteDigestRules for the APK via {@link rustanything.HeaderroutedigestRsNative} (ADR-010). */
public final class HeaderRouteDigestRules {
  private HeaderRouteDigestRules() {}

  public static String digest(String s) {
    return rustanything.HeaderroutedigestRsNative.call_digest(s);
  }
}

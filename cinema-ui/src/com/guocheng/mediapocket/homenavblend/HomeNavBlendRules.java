package com.guocheng.mediapocket.homenavblend;

/** HomeNavBlendRules for the APK via {@link rustanything.HomenavblendRsNative} (ADR-010). */
public final class HomeNavBlendRules {
  private HomeNavBlendRules() {}

  public static int blend(int from, int to, float t) {
    return rustanything.HomenavblendRsNative.call_blend(from, to, t);
  }
}

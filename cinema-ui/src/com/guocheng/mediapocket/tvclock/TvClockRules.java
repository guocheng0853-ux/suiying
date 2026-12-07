package com.guocheng.mediapocket.tvclock;

/** TvClockRules for the APK via {@link rustanything.TvclockRsNative} (ADR-010). */
public final class TvClockRules {
  private TvClockRules() {}

  public static String clock(int ms) {
    return rustanything.TvclockRsNative.call_clock(ms);
  }
}

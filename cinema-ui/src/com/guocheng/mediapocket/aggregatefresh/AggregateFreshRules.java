package com.guocheng.mediapocket.aggregatefresh;

/** AggregateFreshRules for the APK via {@link rustanything.AggregatefreshRsNative} (ADR-010). */
public final class AggregateFreshRules {
  private AggregateFreshRules() {}

  public static boolean allFresh(boolean[] fresh) {
    if (fresh == null) throw new NullPointerException();
    return rustanything.AggregatefreshRsNative.call_allFresh(fresh);
  }
}

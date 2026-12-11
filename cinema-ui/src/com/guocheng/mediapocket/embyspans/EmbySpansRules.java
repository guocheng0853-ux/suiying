package com.guocheng.mediapocket.embyspans;

/** EmbySpansRules for the APK via {@link rustanything.EmbyspansRsNative} (ADR-010). */
public final class EmbySpansRules {
  private EmbySpansRules() {}

  public static long[] spansFromMarkers(String[] markerTypes, long[] startMs) {
    return rustanything.EmbyspansRsNative.call_spansFromMarkers(
        markerTypes == null ? new String[0] : markerTypes,
        startMs == null ? new long[0] : startMs);
  }
}

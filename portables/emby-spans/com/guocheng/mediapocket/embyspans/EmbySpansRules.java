package com.guocheng.mediapocket.embyspans;

/**
 * Portable EmbyCue.spans (flattened MarkerType + startMs).
 * Returns {@code {introStart, introEnd, creditsStart}} with -1 for missing.
 */
public final class EmbySpansRules {
  private EmbySpansRules() {}

  public static long[] spansFromMarkers(String[] markerTypes, long[] startMs) {
    long intro = -1, end = -1, credits = -1;
    if (markerTypes == null || startMs == null) return new long[] {intro, end, credits};
    int n = Math.min(markerTypes.length, startMs.length);
    for (int i = 0; i < n; i++) {
      String t = markerTypes[i] == null ? "" : markerTypes[i];
      long ms = startMs[i];
      if ("IntroStart".equalsIgnoreCase(t) && intro < 0) intro = ms;
      else if ("IntroEnd".equalsIgnoreCase(t) && end < 0) end = ms;
      else if ("CreditsStart".equalsIgnoreCase(t) && credits < 0) credits = ms;
    }
    return new long[] {intro, end, credits};
  }
}

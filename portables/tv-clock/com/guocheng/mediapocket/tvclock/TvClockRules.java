package com.guocheng.mediapocket.tvclock;

import java.util.Locale;

/** Portable TvSupport.clock: milliseconds to m:ss or h:mm:ss. */
public final class TvClockRules {
  private TvClockRules() {}

  public static String clock(int ms) {
    int s = Math.max(0, ms / 1000), h = s / 3600, m = s / 60 % 60, sec = s % 60;
    return h > 0
        ? String.format(Locale.ROOT, "%d:%02d:%02d", h, m, sec)
        : String.format(Locale.ROOT, "%02d:%02d", m, sec);
  }
}

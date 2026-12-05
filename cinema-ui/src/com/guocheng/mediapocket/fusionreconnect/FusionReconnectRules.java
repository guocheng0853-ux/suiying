package com.guocheng.mediapocket.fusionreconnect;

/** FusionReconnectRules for the APK via {@link rustanything.FusionReconnectRsNative} (ADR-010). */
public final class FusionReconnectRules {
  private FusionReconnectRules() {}

  public static final int SAME_MAX = 2, ALT_MAX = 3, TOTAL_MAX = 8;
  public static final long MIN_PLAYED_MS = 5000;
  public static final long RESET_AFTER_MS = 30000;
  public static final int NONE = 0, SAME = 1, ALT = 2;
  public static final long GRACE_MS = 2000;

  public static boolean route(String config, String site, String flag, String value, String embyItem) {
    return rustanything.FusionReconnectRsNative.call_route(config, site, flag, value, embyItem);
  }

  public static boolean usable(String value) {
    return rustanything.FusionReconnectRsNative.call_usable(value);
  }

  public static long playedMs(long resumePos, long lastPos) {
    return rustanything.FusionReconnectRsNative.call_playedMs(resumePos, lastPos);
  }

  public static boolean holdOff(long nowMs, long graceUntilMs) {
    return rustanything.FusionReconnectRsNative.call_holdOff(nowMs, graceUntilMs);
  }

  public static boolean eligible(
      boolean enabled, boolean route, boolean failure, boolean active, boolean blocked, int total) {
    return rustanything.FusionReconnectRsNative.call_eligible(
        enabled, route, failure, active, blocked, total);
  }

  public static int next(int same, int altTried, int altCount, int total) {
    return rustanything.FusionReconnectRsNative.call_next(same, altTried, altCount, total);
  }

  public static boolean settled(long positionMs, long attemptPositionMs) {
    return rustanything.FusionReconnectRsNative.call_settled(positionMs, attemptPositionMs);
  }

  public static String title() {
    return rustanything.FusionReconnectRsNative.call_title();
  }

  public static String hint(int step, int same, String flag) {
    return rustanything.FusionReconnectRsNative.call_hint(step, same, flag);
  }

  public static String resumed(String mmss) {
    return rustanything.FusionReconnectRsNative.call_resumed(mmss);
  }

  public static String exhausted() {
    return rustanything.FusionReconnectRsNative.call_exhausted();
  }
}

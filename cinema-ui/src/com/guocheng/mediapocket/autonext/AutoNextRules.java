package com.guocheng.mediapocket.autonext;

/** AutoNextRules for the APK via {@link rustanything.AutoNextRsNative} (ADR-010). */
public final class AutoNextRules {
  private AutoNextRules() {}

  public static final int COUNTDOWN_MS = 5000;
  public static final int[] LEADS = {0, 10000, 20000, 30000, 60000};
  public static final String[] LEAD_LABELS = {"仅播完时", "最后 10 秒", "最后 20 秒", "最后 30 秒", "最后 60 秒"};
  public static final int DEFAULT_LEAD = 20000;

  public static int lead(int saved) {
    return rustanything.AutoNextRsNative.call_lead(saved);
  }

  public static boolean offer(
      boolean enabled,
      boolean series,
      boolean hasNext,
      boolean cancelled,
      boolean ended,
      int posMs,
      int durMs,
      int leadMs) {
    return rustanything.AutoNextRsNative.call_offer(
        enabled, series, hasNext, cancelled, ended, posMs, durMs, leadMs);
  }

  public static int secondsLeft(long elapsedMs) {
    return rustanything.AutoNextRsNative.call_secondsLeft(elapsedMs);
  }
}

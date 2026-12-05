package com.guocheng.mediapocket.autonext;

/** AutoNextRules bridgeable subset (next/label stay in app). Portable for rust-anything. */
public final class AutoNextRules {
  private AutoNextRules() {}

  public static final int COUNTDOWN_MS = 5000;
  public static final int[] LEADS = {0, 10000, 20000, 30000, 60000};
  public static final String[] LEAD_LABELS = {"仅播完时", "最后 10 秒", "最后 20 秒", "最后 30 秒", "最后 60 秒"};
  public static final int DEFAULT_LEAD = 20000;

  public static int lead(int saved) {
    for (int v : LEADS) if (v == saved) return v;
    return DEFAULT_LEAD;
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
    if (!enabled || !series || !hasNext || cancelled) return false;
    if (ended) return true;
    if (leadMs <= 0 || durMs <= 60000 || posMs <= 0) return false;
    return durMs - posMs <= leadMs;
  }

  public static int secondsLeft(long elapsedMs) {
    long left = COUNTDOWN_MS - Math.max(0, elapsedMs);
    return left <= 0 ? 0 : (int) ((left + 999) / 1000);
  }
}

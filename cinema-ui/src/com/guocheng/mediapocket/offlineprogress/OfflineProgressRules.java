package com.guocheng.mediapocket.offlineprogress;

/** OfflineProgressRules for the APK via {@link rustanything.OfflineprogressRsNative} (ADR-010). */
public final class OfflineProgressRules {
  private OfflineProgressRules() {}

  public static final long FLUSH_MS = 5000;

  public static boolean due(long lastFlushMs, long nowMs) {
    return rustanything.OfflineprogressRsNative.call_due(lastFlushMs, nowMs);
  }
}

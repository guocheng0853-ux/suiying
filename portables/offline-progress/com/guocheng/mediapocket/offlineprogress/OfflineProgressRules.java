package com.guocheng.mediapocket.offlineprogress;

/** Download progress flush throttle (~5s) so the main prefs file is not rewritten every second. */
public final class OfflineProgressRules {
  private OfflineProgressRules() {}

  public static final long FLUSH_MS = 5000;

  public static boolean due(long lastFlushMs, long nowMs) {
    return lastFlushMs < 0 || nowMs - lastFlushMs >= FLUSH_MS;
  }
}

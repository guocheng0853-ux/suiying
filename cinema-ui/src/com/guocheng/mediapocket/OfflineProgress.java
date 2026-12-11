package com.guocheng.mediapocket;

final class OfflineProgress {
  private OfflineProgress() {}

  static final long FLUSH_MS = com.guocheng.mediapocket.offlineprogress.OfflineProgressRules.FLUSH_MS;

  static boolean due(long lastFlushMs, long nowMs) {
    return com.guocheng.mediapocket.offlineprogress.OfflineProgressRules.due(lastFlushMs, nowMs);
  }
}

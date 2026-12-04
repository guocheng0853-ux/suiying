package com.guocheng.mediapocket.fusionreconnect;

import java.util.Locale;

/** FusionReconnectRules bridgeable subset. Route-list helpers stay in app. */
public final class FusionReconnectRules {
  private FusionReconnectRules() {}

  public static final int SAME_MAX = 2, ALT_MAX = 3, TOTAL_MAX = 8;
  public static final long MIN_PLAYED_MS = 5000;
  public static final long RESET_AFTER_MS = 30000;
  public static final int NONE = 0, SAME = 1, ALT = 2;
  public static final long GRACE_MS = 2000;

  public static boolean route(String config, String site, String flag, String value, String embyItem) {
    if (config == null) config = "";
    if (site == null) site = "";
    if (flag == null) flag = "";
    if (value == null) value = "";
    if (embyItem == null) embyItem = "";
    if (config.isEmpty() || site.isEmpty() || flag.isEmpty() || value.isEmpty()) return false;
    if (!embyItem.isEmpty()) return false;
    return !value.trim().toLowerCase(Locale.ROOT).startsWith("magnet:");
  }

  public static boolean usable(String value) {
    if (value == null) value = "";
    return !value.trim().isEmpty() && !value.trim().toLowerCase(Locale.ROOT).startsWith("magnet:");
  }

  public static long playedMs(long resumePos, long lastPos) {
    return Math.max(resumePos, lastPos);
  }

  public static boolean holdOff(long nowMs, long graceUntilMs) {
    return graceUntilMs > nowMs;
  }

  public static boolean eligible(
      boolean enabled, boolean route, boolean failure, boolean active, boolean blocked, int total) {
    return enabled && route && failure && active && !blocked && total < TOTAL_MAX;
  }

  public static int next(int same, int altTried, int altCount, int total) {
    if (total >= TOTAL_MAX) return NONE;
    if (same < SAME_MAX) return SAME;
    if (altCount < 0) return altTried < ALT_MAX ? ALT : NONE;
    return altTried < Math.min(ALT_MAX, altCount) ? ALT : NONE;
  }

  public static boolean settled(long positionMs, long attemptPositionMs) {
    return attemptPositionMs >= 0 && positionMs - attemptPositionMs >= RESET_AFTER_MS;
  }

  public static String title() {
    return "正在重新连接";
  }

  public static String hint(int step, int same, String flag) {
    if (step == ALT)
      return "原线路没有恢复，正在换到「"
          + (flag == null || flag.isEmpty() ? "其他线路" : flag)
          + "」…";
    return "正在重新获取播放地址（" + Math.max(1, same) + "/" + SAME_MAX + "）…";
  }

  /** mmss already formatted by caller (PlaybackEndRules.mmss). */
  public static String resumed(String mmss) {
    return "已重新连接 · 从 " + (mmss == null ? "" : mmss) + " 继续";
  }

  public static String exhausted() {
    return "重连未成功。可以再试一次，或选择其他片源。";
  }
}

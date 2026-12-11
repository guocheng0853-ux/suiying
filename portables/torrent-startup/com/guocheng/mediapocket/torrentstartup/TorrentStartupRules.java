package com.guocheng.mediapocket.torrentstartup;

/**
 * TorrentStartupRules bridgeable subset. backups/Ranked stay in app (JSONObject + SourceCardRules).
 */
public final class TorrentStartupRules {
  private TorrentStartupRules() {}

  public static final long OBSERVE_MS = 15000, MIN_WAIT_MS = 30000, MAX_BUFFER = 8L * 1024 * 1024;

  public static long requiredRate(long fileBytes, int minutes) {
    return fileBytes > 0 && minutes > 0 ? fileBytes / (minutes * 60L) : 0;
  }

  public static boolean slow(long rate, long required) {
    return required >= 32 * 1024 && rate >= 0 && rate < required * 0.65;
  }

  public static boolean switchSource(
      long elapsed, int timeoutSeconds, long slowFor, long rate, long required, long verified) {
    long wait = Math.max(MIN_WAIT_MS, Math.max(0L, (long) timeoutSeconds) * 1000L);
    return elapsed >= wait
        && slowFor >= OBSERVE_MS
        && slow(rate, required)
        && verified >= 0
        && verified < Math.min(MAX_BUFFER, required * 20L);
  }

  /** Flat: hasInfoHash + url (null → ""). */
  public static boolean direct(boolean hasInfoHash, String url) {
    return !hasInfoHash && url != null && url.matches("(?i)^https?://.+");
  }
}

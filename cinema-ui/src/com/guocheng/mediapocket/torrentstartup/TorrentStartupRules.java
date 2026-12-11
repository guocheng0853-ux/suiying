package com.guocheng.mediapocket.torrentstartup;

/** TorrentStartupRules for the APK via {@link rustanything.TorrentStartupRsNative} (ADR-010). */
public final class TorrentStartupRules {
  private TorrentStartupRules() {}

  public static final long OBSERVE_MS = 15000, MIN_WAIT_MS = 30000, MAX_BUFFER = 8L * 1024 * 1024;

  public static long requiredRate(long fileBytes, int minutes) {
    return rustanything.TorrentStartupRsNative.call_requiredRate(fileBytes, minutes);
  }

  public static boolean slow(long rate, long required) {
    return rustanything.TorrentStartupRsNative.call_slow(rate, required);
  }

  public static boolean switchSource(
      long elapsed, int timeoutSeconds, long slowFor, long rate, long required, long verified) {
    return rustanything.TorrentStartupRsNative.call_switchSource(
        elapsed, timeoutSeconds, slowFor, rate, required, verified);
  }

  public static boolean direct(boolean hasInfoHash, String url) {
    return rustanything.TorrentStartupRsNative.call_direct(hasInfoHash, url);
  }
}

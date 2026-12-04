package com.guocheng.mediapocket.offline;

/** OfflineRules for the APK via {@link rustanything.OfflineRsNative} (ADR-010). */
public final class OfflineRules {
  private OfflineRules() {}

  public static final String[] VIDEO_EXT = {
    "mp4", "mkv", "m4v", "mov", "avi", "webm", "flv", "ts", "wmv", "rmvb", "mpg", "mpeg", "iso",
    "m2ts", "mts"
  };

  public static String refuse(String url) {
    return (String)
        rustanything.OfflineRsNative.invoke(
            "refuse", new rustanything.RustAnythingJson.TypeRef<String>() {}.type(), url);
  }

  public static String path(String url) {
    return rustanything.OfflineRsNative.call_path(url);
  }

  public static String extension(String container, String url) {
    return rustanything.OfflineRsNative.call_extension(container, url);
  }

  public static String fileName(long now, String ext) {
    return rustanything.OfflineRsNative.call_fileName(now, ext);
  }

  public static String size(long bytes) {
    return rustanything.OfflineRsNative.call_size(bytes);
  }

  public static String line(int status, long done, long total, int reason) {
    return rustanything.OfflineRsNative.call_line(status, done, total, reason);
  }

  public static String state(String status, long done, long total, long speed, String error) {
    return rustanything.OfflineRsNative.call_state(status, done, total, speed, error);
  }

  public static boolean sameResource(String a, String b) {
    return rustanything.OfflineRsNative.call_sameResource(a, b);
  }

  public static String resourceKey(String url) {
    return rustanything.OfflineRsNative.call_resourceKey(url);
  }

  public static long resumeOffset(
      boolean sameSource,
      boolean refreshed,
      int code,
      long have,
      long knownTotal,
      long responseTotal) {
    return rustanything.OfflineRsNative.call_resumeOffset(
        sameSource, refreshed, code, have, knownTotal, responseTotal);
  }

  public static String classify(int code) {
    return rustanything.OfflineRsNative.call_classify(code);
  }

  public static long totalFromContentRange(String header) {
    return rustanything.OfflineRsNative.call_totalFromContentRange(header);
  }

  public static long backoff(int attempt) {
    return rustanything.OfflineRsNative.call_backoff(attempt);
  }

  public static boolean looksLikePage(String contentType, long done) {
    return rustanything.OfflineRsNative.call_looksLikePage(contentType, done);
  }

  public static String percent(long done, long total) {
    return rustanything.OfflineRsNative.call_percent(done, total);
  }

  public static String failReason(int r) {
    return rustanything.OfflineRsNative.call_failReason(r);
  }

  public static String pauseReason(int r) {
    return rustanything.OfflineRsNative.call_pauseReason(r);
  }
}

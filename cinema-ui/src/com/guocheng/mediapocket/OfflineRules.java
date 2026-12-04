package com.guocheng.mediapocket;

/**
 * 离线下载门面。纯逻辑在 {@link com.guocheng.mediapocket.offline.OfflineRules}（rust-anything
 * 可移植单元）。
 */
final class OfflineRules {
  private OfflineRules() {}

  static final String[] VIDEO_EXT = com.guocheng.mediapocket.offline.OfflineRules.VIDEO_EXT;

  static String refuse(String url) {
    return com.guocheng.mediapocket.offline.OfflineRules.refuse(url);
  }

  static String path(String url) {
    return com.guocheng.mediapocket.offline.OfflineRules.path(url);
  }

  static String extension(String container, String url) {
    return com.guocheng.mediapocket.offline.OfflineRules.extension(container, url);
  }

  static String fileName(long now, String ext) {
    return com.guocheng.mediapocket.offline.OfflineRules.fileName(now, ext);
  }

  static String size(long bytes) {
    return com.guocheng.mediapocket.offline.OfflineRules.size(bytes);
  }

  static String line(int status, long done, long total, int reason) {
    return com.guocheng.mediapocket.offline.OfflineRules.line(status, done, total, reason);
  }

  static String state(String status, long done, long total, long speed, String error) {
    return com.guocheng.mediapocket.offline.OfflineRules.state(status, done, total, speed, error);
  }

  static boolean sameResource(String a, String b) {
    return com.guocheng.mediapocket.offline.OfflineRules.sameResource(a, b);
  }

  static String resourceKey(String url) {
    return com.guocheng.mediapocket.offline.OfflineRules.resourceKey(url);
  }

  static long resumeOffset(
      boolean sameSource,
      boolean refreshed,
      int code,
      long have,
      long knownTotal,
      long responseTotal) {
    return com.guocheng.mediapocket.offline.OfflineRules.resumeOffset(
        sameSource, refreshed, code, have, knownTotal, responseTotal);
  }

  static String classify(int code) {
    return com.guocheng.mediapocket.offline.OfflineRules.classify(code);
  }

  static long totalFromContentRange(String header) {
    return com.guocheng.mediapocket.offline.OfflineRules.totalFromContentRange(header);
  }

  static long backoff(int attempt) {
    return com.guocheng.mediapocket.offline.OfflineRules.backoff(attempt);
  }

  static boolean looksLikePage(String contentType, long done) {
    return com.guocheng.mediapocket.offline.OfflineRules.looksLikePage(contentType, done);
  }

  static String percent(long done, long total) {
    return com.guocheng.mediapocket.offline.OfflineRules.percent(done, total);
  }

  static String failReason(int r) {
    return com.guocheng.mediapocket.offline.OfflineRules.failReason(r);
  }

  static String pauseReason(int r) {
    return com.guocheng.mediapocket.offline.OfflineRules.pauseReason(r);
  }
}

package com.guocheng.mediapocket.backup;

/** BackupRules for the APK via {@link rustanything.BackupRsNative} (ADR-010). */
public final class BackupRules {
  private BackupRules() {}

  public static final String APP = "suiying";
  public static final int FORMAT = 1;
  public static final String[] SKIP_PREFIXES = {
    "fusion.catalog",
    "fusion.home:",
    "cinema.catalog.",
    "cinema.meta.",
    "home.hero",
    "hero.",
    "cinema.hero",
    "emby.deviceId",
    "update.",
    "followup.lastRun"
  };
  public static final String[] SECRET_FIELDS = {
    "token",
    "accesstoken",
    "password",
    "passwd",
    "secret",
    "apikey",
    "api_key",
    "cookie",
    "authorization"
  };
  public static final int KDF_ITER = 210000;

  public static boolean skip(String key) {
    return rustanything.BackupRsNative.call_skip(key);
  }

  public static boolean secretKey(String key) {
    return rustanything.BackupRsNative.call_secretKey(key);
  }

  public static boolean secretField(String k) {
    return rustanything.BackupRsNative.call_secretField(k);
  }

  public static boolean secretParam(String name) {
    return rustanything.BackupRsNative.call_secretParam(name);
  }

  public static String scrubText(String s) {
    return rustanything.BackupRsNative.call_scrubText(s);
  }

  public static String scrubUrl(String url) {
    return rustanything.BackupRsNative.call_scrubUrl(url);
  }

  public static String scrubQuery(String url) {
    return rustanything.BackupRsNative.call_scrubQuery(url);
  }

  public static boolean mixedToken(String seg) {
    return rustanything.BackupRsNative.call_mixedToken(seg);
  }

  public static boolean dropSegment(String seg, String prev, String next) {
    return rustanything.BackupRsNative.call_dropSegment(seg, prev, next);
  }

  public static String scrubPath(String url) {
    return rustanything.BackupRsNative.call_scrubPath(url);
  }

  public static String fileName(String version, long now) {
    return rustanything.BackupRsNative.call_fileName(version, now);
  }
}

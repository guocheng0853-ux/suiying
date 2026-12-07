package com.guocheng.mediapocket.cacheblob;

/** CacheBlobRules for the APK via {@link rustanything.CacheblobRsNative} (ADR-010). */
public final class CacheBlobRules {
  private CacheBlobRules() {}

  public static boolean isBlob(String key) {
    return rustanything.CacheblobRsNative.call_isBlob(key == null ? "" : key);
  }
}

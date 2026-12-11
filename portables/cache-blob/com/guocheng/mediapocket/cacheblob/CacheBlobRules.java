package com.guocheng.mediapocket.cacheblob;

/** Portable CacheFiles.isBlob. META_PREFIX is {@code cinema.meta.}. */
public final class CacheBlobRules {
  private CacheBlobRules() {}

  public static boolean isBlob(String key) {
    return key != null
        && (key.startsWith("cinema.catalog.")
            || key.startsWith("fusion.catalog")
            || key.startsWith("fusion.home:")
            || key.startsWith("cinema.meta.")
            || key.startsWith("cinema.hero"));
  }
}

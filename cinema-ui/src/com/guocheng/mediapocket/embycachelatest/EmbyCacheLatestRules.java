package com.guocheng.mediapocket.embycachelatest;

/** EmbyCacheLatestRules for the APK via {@link rustanything.EmbycachelatestRsNative} (ADR-010). */
public final class EmbyCacheLatestRules {
  private EmbyCacheLatestRules() {}

  public static int cachedLatestIndex(
      boolean converted, String libId, String[] libIds, int[] latestLens) {
    return rustanything.EmbycachelatestRsNative.call_cachedLatestIndex(
        converted,
        libId == null ? "" : libId,
        libIds == null ? new String[0] : libIds,
        latestLens == null ? new int[0] : latestLens);
  }
}

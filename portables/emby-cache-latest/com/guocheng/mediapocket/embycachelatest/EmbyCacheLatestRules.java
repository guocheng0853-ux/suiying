package com.guocheng.mediapocket.embycachelatest;

/**
 * Portable EmbyCue.cachedLatest index lookup.
 * Returns the index into parallel libIds/latestLens, or -1 when none.
 * Facade rebuilds {@code {"Items": latest[i]}} when index >= 0.
 */
public final class EmbyCacheLatestRules {
  private EmbyCacheLatestRules() {}

  /**
   * @param converted cached.converted
   * @param libId requested library id
   * @param libIds libs[i].Id
   * @param latestLens latest[i].length (0 means empty / missing)
   */
  public static int cachedLatestIndex(
      boolean converted, String libId, String[] libIds, int[] latestLens) {
    if (converted) return -1;
    if (libId == null || libId.isEmpty()) return -1;
    if (libIds == null || latestLens == null) return -1;
    int n = Math.min(libIds.length, latestLens.length);
    for (int i = 0; i < n; i++) {
      String id = libIds[i] == null ? "" : libIds[i];
      if (latestLens[i] <= 0) continue;
      if (libId.equals(id)) return i;
    }
    return -1;
  }
}

package com.guocheng.mediapocket.autonextids;

/** AutoNextIdsRules for the APK via {@link rustanything.AutonextidsRsNative} (ADR-010). */
public final class AutoNextIdsRules {
  private AutoNextIdsRules() {}

  public static int indexOf(String[] ids, String current) {
    return rustanything.AutonextidsRsNative.call_indexOf(
        ids, current == null ? "" : current);
  }

  public static String nextInList(String[] ids, String current) {
    return rustanything.AutonextidsRsNative.call_nextInList(
        ids, current == null ? "" : current);
  }

  public static String nextBySeasonEpisode(
      String[] ids, int[] seasons, int[] episodes, String current) {
    return rustanything.AutonextidsRsNative.call_nextBySeasonEpisode(
        ids, seasons, episodes, current == null ? "" : current);
  }

  public static String next(String[] ids, int[] seasons, int[] episodes, String current) {
    return rustanything.AutonextidsRsNative.call_next(
        ids, seasons, episodes, current == null ? "" : current);
  }

  public static String label(String[] ids, String[] labels, String id, String fallback) {
    return rustanything.AutonextidsRsNative.call_label(
        ids,
        labels,
        id == null ? "" : id,
        fallback == null ? "" : fallback);
  }
}

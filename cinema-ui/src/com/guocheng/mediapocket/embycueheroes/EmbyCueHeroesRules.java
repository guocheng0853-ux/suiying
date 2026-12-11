package com.guocheng.mediapocket.embycueheroes;

/** EmbyCueHeroesRules for the APK via {@link rustanything.EmbycueheroesRsNative} (ADR-010). */
public final class EmbyCueHeroesRules {
  private EmbyCueHeroesRules() {}

  public static String[] pickHeroIds(
      String[] resumeIds,
      boolean[] resumeHasBackdrop,
      String[] latestIds,
      boolean[] latestHasBackdrop) {
    return rustanything.EmbycueheroesRsNative.call_pickHeroIds(
        resumeIds == null ? new String[0] : resumeIds,
        resumeHasBackdrop == null ? new boolean[0] : resumeHasBackdrop,
        latestIds == null ? new String[0] : latestIds,
        latestHasBackdrop == null ? new boolean[0] : latestHasBackdrop);
  }
}

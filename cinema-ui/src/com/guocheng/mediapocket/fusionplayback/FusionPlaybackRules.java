package com.guocheng.mediapocket.fusionplayback;

/** FusionPlaybackRules for the APK via {@link rustanything.FusionPlaybackRsNative} (ADR-010). */
public final class FusionPlaybackRules {
  private FusionPlaybackRules() {}

  public static String episodeKey(String name) {
    return rustanything.FusionPlaybackRsNative.call_episodeKey(name == null ? "" : name);
  }

  /** Keys already normalized via MediaMatchRules.key in the facade. */
  public static boolean sameFilm(
      String candidateKey, String candidateYear, String wantedKey, String wantedYear) {
    return rustanything.FusionPlaybackRsNative.call_sameFilm(
        candidateKey == null ? "" : candidateKey,
        candidateYear == null ? "" : candidateYear,
        wantedKey == null ? "" : wantedKey,
        wantedYear == null ? "" : wantedYear);
  }

  public static int number(String text) {
    return rustanything.FusionPlaybackRsNative.call_number(text == null ? "" : text);
  }

  /** {season, number}; season -1 / number -1 when missing. */
  public static int[] episode(String text, String context) {
    return rustanything.FusionPlaybackRsNative.call_episode(
        text == null ? "" : text, context == null ? "" : context);
  }

  public static boolean sameEpisode(String wanted, String candidate, String flag) {
    return rustanything.FusionPlaybackRsNative.call_sameEpisode(
        wanted == null ? "" : wanted,
        candidate == null ? "" : candidate,
        flag == null ? "" : flag);
  }

  public static boolean differentEpisode(String wanted, String candidate, String flag) {
    return rustanything.FusionPlaybackRsNative.call_differentEpisode(
        wanted == null ? "" : wanted,
        candidate == null ? "" : candidate,
        flag == null ? "" : flag);
  }
}

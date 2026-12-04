package com.guocheng.mediapocket.episodeactions;

/** EpisodeActionsRules for the APK via {@link rustanything.EpisodeactionsRsNative} (ADR-010). */
public final class EpisodeActionsRules {
  private EpisodeActionsRules() {}

  public static final int SEGMENT = 30;

  public static int[] segmentsFlat(int count) {
    return rustanything.EpisodeactionsRsNative.call_segmentsFlat(count);
  }

  public static String segmentLabel(int from, int to) {
    return rustanything.EpisodeactionsRsNative.call_segmentLabel(from, to);
  }

  public static int segmentAt(int count, int position) {
    return rustanything.EpisodeactionsRsNative.call_segmentAt(count, position);
  }

  public static boolean inSeason(boolean hasSeason, int videoSeason, int season) {
    return rustanything.EpisodeactionsRsNative.call_inSeason(hasSeason, videoSeason, season);
  }

  public static String key(String type, String parent) {
    return rustanything.EpisodeactionsRsNative.call_key(
        type == null ? "" : type, parent == null ? "" : parent);
  }

  public static boolean belongs(String[] videoIds, String parent, String episode) {
    return rustanything.EpisodeactionsRsNative.call_belongs(
        videoIds == null ? new String[0] : videoIds,
        parent == null ? "" : parent,
        episode == null ? "" : episode);
  }

  public static int indexOf(String[] ids, String id) {
    return rustanything.EpisodeactionsRsNative.call_indexOf(
        ids == null ? new String[0] : ids, id == null ? "" : id);
  }

  public static boolean repeatsEpisode(
      String title, String prefix, int episode, boolean hasSeason, int season) {
    return rustanything.EpisodeactionsRsNative.call_repeatsEpisode(
        title == null ? "" : title, prefix == null ? "" : prefix, episode, hasSeason, season);
  }

  public static String labelPrefix(
      boolean hasSeason, boolean hasEpisodeField, int season, int episode, String stremioFallback) {
    return rustanything.EpisodeactionsRsNative.call_labelPrefix(
        hasSeason,
        hasEpisodeField,
        season,
        episode,
        stremioFallback == null ? "" : stremioFallback);
  }

  public static String label(
      String title,
      boolean hasSeason,
      boolean hasEpisodeField,
      int season,
      int episode,
      String stremioFallback) {
    return rustanything.EpisodeactionsRsNative.call_label(
        title == null ? "" : title,
        hasSeason,
        hasEpisodeField,
        season,
        episode,
        stremioFallback == null ? "" : stremioFallback);
  }
}

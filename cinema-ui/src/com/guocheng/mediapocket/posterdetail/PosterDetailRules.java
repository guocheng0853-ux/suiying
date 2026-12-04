package com.guocheng.mediapocket.posterdetail;

/** PosterDetailRules for the APK via {@link rustanything.PosterDetailRsNative} (ADR-010). */
public final class PosterDetailRules {
  private PosterDetailRules() {}

  public static final int WIDE_DP = 720;
  public static final int PAGE_EPISODE = 0, PAGE_SERIES = 1, PAGE_ENRICH = 2;

  public static boolean wide(int widthDp) {
    return rustanything.PosterDetailRsNative.call_wide(widthDp);
  }

  public static int infoColumn(int widthPx, float density) {
    return rustanything.PosterDetailRsNative.call_infoColumn(widthPx, density);
  }

  public static float spacerFraction(int widthDp, int heightDp) {
    return rustanything.PosterDetailRsNative.call_spacerFraction(widthDp, heightDp);
  }

  public static int spacer(int screenPx, int headerPx, int widthPx, float density) {
    return rustanything.PosterDetailRsNative.call_spacer(screenPx, headerPx, widthPx, density);
  }

  public static int fusionSpacer(int heightPx, int headerPx, int widthPx, float density) {
    return rustanything.PosterDetailRsNative.call_fusionSpacer(heightPx, headerPx, widthPx, density);
  }

  /** {show, seriesId, seasonId, focusId} where show is {@code "1"} or {@code "0"}. */
  public static String[] episodes(String type, String id, String seriesId, String seasonId) {
    return rustanything.PosterDetailRsNative.call_episodes(type, id, seriesId, seasonId);
  }

  public static int detailPage(
      boolean openedEpisode,
      boolean seriesItemOk,
      boolean seasonsOk,
      int episodeCount,
      int focusAt) {
    return rustanything.PosterDetailRsNative.call_detailPage(
        openedEpisode, seriesItemOk, seasonsOk, episodeCount, focusAt);
  }

  public static String join(String sep, String... parts) {
    return rustanything.PosterDetailRsNative.call_join(sep, parts);
  }

  public static String duration(long ticks) {
    return rustanything.PosterDetailRsNative.call_duration(ticks);
  }

  public static String day(String raw) {
    return rustanything.PosterDetailRsNative.call_day(raw);
  }

  public static String episodeMeta(
      int season, int episode, String name, String date, String duration) {
    return rustanything.PosterDetailRsNative.call_episodeMeta(
        season, episode, name, date, duration);
  }

  public static String episodeTitle(String name, int episode) {
    return rustanything.PosterDetailRsNative.call_episodeTitle(name, episode);
  }

  public static int fusionEpisodeNumber(String name) {
    return rustanything.PosterDetailRsNative.call_fusionEpisodeNumber(name);
  }

  public static int positive(String n) {
    return rustanything.PosterDetailRsNative.call_positive(n);
  }

  public static int fusionJump(String[] names, int episode) {
    return rustanything.PosterDetailRsNative.call_fusionJump(names, episode);
  }

  public static String fusionStill(String name, String playUrl, String vodPic) {
    return rustanything.PosterDetailRsNative.call_fusionStill(name, playUrl, vodPic);
  }

  public static boolean isImageUrl(String raw) {
    return rustanything.PosterDetailRsNative.call_isImageUrl(raw);
  }

  public static String imageIn(String text) {
    return rustanything.PosterDetailRsNative.call_imageIn(text);
  }

  public static String tileLabel(int index, String name) {
    return rustanything.PosterDetailRsNative.call_tileLabel(index, name);
  }

  public static boolean watchedMs(int pos, int dur) {
    return rustanything.PosterDetailRsNative.call_watchedMs(pos, dur);
  }

  public static float barMs(int pos, int dur) {
    return rustanything.PosterDetailRsNative.call_barMs(pos, dur);
  }

  public static String fileName(String name) {
    return rustanything.PosterDetailRsNative.call_fileName(name);
  }

  public static String bytes(long n) {
    return rustanything.PosterDetailRsNative.call_bytes(n);
  }

  public static String bitrate(long bps) {
    return rustanything.PosterDetailRsNative.call_bitrate(bps);
  }

  public static boolean usableFusionTitle(String title) {
    return rustanything.PosterDetailRsNative.call_usableFusionTitle(title);
  }

  public static String fusionTitle(String detail, String summary) {
    return rustanything.PosterDetailRsNative.call_fusionTitle(detail, summary);
  }

  public static String fusionPeople(String raw, String area) {
    return rustanything.PosterDetailRsNative.call_fusionPeople(raw, area);
  }

  public static String[] names(String raw) {
    return rustanything.PosterDetailRsNative.call_names(raw);
  }

  public static String fusionMeta(String episode, String year, String remarks) {
    return rustanything.PosterDetailRsNative.call_fusionMeta(episode, year, remarks);
  }

  public static String trimZeros(String n) {
    return rustanything.PosterDetailRsNative.call_trimZeros(n);
  }
}
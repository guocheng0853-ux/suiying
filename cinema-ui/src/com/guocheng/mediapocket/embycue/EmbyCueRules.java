package com.guocheng.mediapocket.embycue;

/** EmbyCueRules for the APK via {@link rustanything.EmbycueRsNative} (ADR-010). */
public final class EmbyCueRules {
  public static final String ASK = "ask";
  public static final String AUTO = "auto";
  public static final String OFF = "off";
  public static final long BUTTON_MS = 4000L;
  public static final long NEXT_COUNTDOWN_MS = 10000L;
  public static final long NEXT_FALLBACK_MS = 30000L;
  public static final int INTRO_COUNTDOWN_S = 5;
  public static final String EPISODE_FIELDS =
      "Overview,RunTimeTicks,UserData,ImageTags,BackdropImageTags,SeriesPrimaryImageTag,ParentBackdropItemId,ParentBackdropImageTag,ParentBackdropImageTags,ParentThumbItemId,ParentThumbImageTag";
  public static final int PAGE = 100;

  private EmbyCueRules() {}

  public static String skipMode(String raw) {
    return rustanything.EmbycueRsNative.call_skipMode(raw);
  }

  public static boolean isMarker(String marker) {
    return rustanything.EmbycueRsNative.call_isMarker(marker);
  }

  public static boolean anySpan(long introStart, long creditsStart) {
    return rustanything.EmbycueRsNative.call_anySpan(introStart, creditsStart);
  }

  public static long[] prefer(
      long introStart, long introEnd, long creditsStart, long manualStart, long manualEnd) {
    return rustanything.EmbycueRsNative.call_prefer(
        introStart, introEnd, creditsStart, manualStart, manualEnd);
  }

  /** Port of {@code EmbyCue.writeIntro}: null start/end leaves that field untouched. */
  public static String writeIntro(String json, String seriesId, Long start, Long end) {
    return rustanything.EmbycueRsNative.call_writeIntro(json, seriesId, start, end);
  }

  /** Port of {@code EmbyCue.clearIntro}: unparseable input yields {@code "{}"}. */
  public static String clearIntro(String json, String seriesId) {
    return rustanything.EmbycueRsNative.call_clearIntro(json, seriesId);
  }

  /** Port of {@code EmbyCue.readIntro}: missing/unparseable yields {@code [-1, -1]}. */
  public static long[] readIntro(String json, String seriesId) {
    return rustanything.EmbycueRsNative.call_readIntro(json, seriesId);
  }

  public static int introLeft(long shownAtMs, long nowMs) {
    return rustanything.EmbycueRsNative.call_introLeft(shownAtMs, nowMs);
  }

  public static String introCountdown(int seconds) {
    return rustanything.EmbycueRsNative.call_introCountdown(seconds);
  }

  public static int stepSubtitleOffset(int currentMs, int direction) {
    return rustanything.EmbycueRsNative.call_stepSubtitleOffset(currentMs, direction);
  }

  public static long skipToMs(
      long introStart, long introEnd, long creditsStart, long posMs, long durMs, String mode) {
    return rustanything.EmbycueRsNative.call_skipToMs(
        introStart, introEnd, creditsStart, posMs, durMs, mode);
  }

  public static String skipText(
      long introStart, long introEnd, long creditsStart, long posMs, long durMs) {
    return rustanything.EmbycueRsNative.call_skipText(
        introStart, introEnd, creditsStart, posMs, durMs);
  }

  public static boolean showChapterMarks(
      boolean controlsShown, boolean seekShown, int duration, boolean hasMarkers) {
    return rustanything.EmbycueRsNative.call_showChapterMarks(
        controlsShown, seekShown, duration, hasMarkers);
  }

  public static boolean showSkipButton(
      String mode, boolean textEmpty, boolean controlsOn, long visibleMs) {
    return rustanything.EmbycueRsNative.call_showSkipButton(
        mode, textEmpty, controlsOn, visibleMs);
  }

  public static boolean nextDue(
      boolean enabled,
      boolean hasNext,
      boolean cancelled,
      long posMs,
      long durMs,
      long creditsStartMs) {
    return rustanything.EmbycueRsNative.call_nextDue(
        enabled, hasNext, cancelled, posMs, durMs, creditsStartMs);
  }

  public static int countdownSeconds(long elapsedMs) {
    return rustanything.EmbycueRsNative.call_countdownSeconds(elapsedMs);
  }

  public static String playLabel(long resumeMs) {
    return rustanything.EmbycueRsNative.call_playLabel(resumeMs);
  }

  public static String fileName(String path) {
    return rustanything.EmbycueRsNative.call_fileName(path);
  }

  public static boolean episodePageDone(int start, int pageCount, int limit, int total) {
    return rustanything.EmbycueRsNative.call_episodePageDone(start, pageCount, limit, total);
  }

  public static float mark(long startMs, long durMs) {
    return rustanything.EmbycueRsNative.call_mark(startMs, durMs);
  }

  public static String episodesPath(
      String userId, String seriesId, String seasonId, int start, int limit) {
    return rustanything.EmbycueRsNative.call_episodesPath(
        userId, seriesId, seasonId, start, limit);
  }

  public static String libraryPath(
      String userId, String parentId, String types, int start, String genre, boolean favorite) {
    return rustanything.EmbycueRsNative.call_libraryPath(
        userId, parentId, types, start, genre, favorite);
  }
}

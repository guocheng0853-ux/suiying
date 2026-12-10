package com.guocheng.mediapocket.embycue;

import java.net.URLEncoder;
import java.util.Locale;
import rustanything.EmbycueRsNative;

/**
 * Portable EmbyCue helpers without JSONObject/Throwable (flattened Span → longs).
 * Constants match {@code EmbyCue}.
 */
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

  private static String enc(String s) {
    try {
      return URLEncoder.encode(s == null ? "" : s, "UTF-8");
    } catch (Exception e) {
      return "";
    }
  }

  public static String skipMode(String raw) {
    if (AUTO.equals(raw) || "自动".equals(raw)) return AUTO;
    if (OFF.equals(raw) || "关闭".equals(raw)) return OFF;
    return ASK;
  }

  public static boolean isMarker(String marker) {
    return "IntroStart".equalsIgnoreCase(marker)
        || "IntroEnd".equalsIgnoreCase(marker)
        || "CreditsStart".equalsIgnoreCase(marker);
  }

  public static boolean anySpan(long introStart, long creditsStart) {
    return introStart >= 0 || creditsStart >= 0;
  }

  /** Flattened {@code prefer}: returns {introStart, introEnd, creditsStart}. */
  public static long[] prefer(
      long introStart, long introEnd, long creditsStart, long manualStart, long manualEnd) {
    return EmbycueRsNative.call_prefer(
        introStart, introEnd, creditsStart, manualStart, manualEnd);
  }

  /** Port of {@code EmbyCue.writeIntro}: updates the series row's start/end; null leaves that field untouched. */
  public static String writeIntro(String json, String seriesId, Long start, Long end) {
    return EmbycueRsNative.call_writeIntro(json, seriesId, start, end);
  }

  /** Port of {@code EmbyCue.clearIntro}: removes the series row; unparseable input yields {@code "{}"}. */
  public static String clearIntro(String json, String seriesId) {
    return EmbycueRsNative.call_clearIntro(json, seriesId);
  }

  /** Port of {@code EmbyCue.readIntro}: returns {@code [start, end]}; missing record or unparseable input yields {@code [-1, -1]}. */
  public static long[] readIntro(String json, String seriesId) {
    return EmbycueRsNative.call_readIntro(json, seriesId);
  }

  public static int introLeft(long shownAtMs, long nowMs) {
    if (shownAtMs < 0) return INTRO_COUNTDOWN_S;
    int gone = (int) Math.max(0L, (nowMs - shownAtMs) / 1000L);
    int left = INTRO_COUNTDOWN_S - gone;
    return left < 0 ? 0 : left;
  }

  public static String introCountdown(int seconds) {
    return Math.max(0, seconds) + " 秒后跳过片头，点击取消";
  }

  public static int stepSubtitleOffset(int currentMs, int direction) {
    int n = currentMs + (direction < 0 ? -100 : 100);
    if (n < -5000) n = -5000;
    if (n > 5000) n = 5000;
    return n;
  }

  /**
   * Flattened {@code skipTo}. Returns target ms, or {@code -1} when Java would return null.
   */
  public static long skipToMs(
      long introStart, long introEnd, long creditsStart, long posMs, long durMs, String mode) {
    if (OFF.equals(skipMode(mode)) || posMs < 0) return -1L;
    if (introStart >= 0 && introEnd > introStart && posMs >= introStart && posMs < introEnd) {
      return introEnd;
    }
    if (creditsStart >= 0
        && durMs > creditsStart + 1500
        && posMs >= creditsStart
        && posMs < durMs - 1500) {
      return durMs - 800;
    }
    return -1L;
  }

  /** Flattened {@code skipText}. Empty string means Java null (no button text). */
  public static String skipText(
      long introStart, long introEnd, long creditsStart, long posMs, long durMs) {
    if (posMs < 0) return "";
    if (introStart >= 0 && introEnd > introStart && posMs >= introStart && posMs < introEnd) {
      return "跳过片头";
    }
    if (creditsStart >= 0
        && durMs > creditsStart + 1500
        && posMs >= creditsStart
        && posMs < durMs - 1500) {
      return "跳过片尾";
    }
    return "";
  }

  public static boolean showChapterMarks(
      boolean controlsShown, boolean seekShown, int duration, boolean hasMarkers) {
    return controlsShown && seekShown && duration > 0 && hasMarkers;
  }

  /**
   * {@code textEmpty} stands for Java {@code text == null} (no skip text). Empty non-null text still
   * fails the ASK check via {@code textEmpty}.
   */
  public static boolean showSkipButton(
      String mode, boolean textEmpty, boolean controlsOn, long visibleMs) {
    if (!ASK.equals(skipMode(mode)) || textEmpty) return false;
    if (controlsOn) return true;
    return visibleMs >= 0 && visibleMs < BUTTON_MS;
  }

  public static boolean nextDue(
      boolean enabled,
      boolean hasNext,
      boolean cancelled,
      long posMs,
      long durMs,
      long creditsStartMs) {
    if (!enabled || !hasNext || cancelled || posMs < 0) return false;
    if (creditsStartMs >= 0) return posMs >= creditsStartMs;
    if (durMs <= 60000) return false;
    return durMs - posMs <= NEXT_FALLBACK_MS;
  }

  public static int countdownSeconds(long elapsedMs) {
    long left = NEXT_COUNTDOWN_MS - Math.max(0, elapsedMs);
    return left <= 0 ? 0 : (int) ((left + 999) / 1000);
  }

  public static String playLabel(long resumeMs) {
    if (resumeMs < 10000) return "播放";
    long s = resumeMs / 1000L, h = s / 3600, m = (s % 3600) / 60, sec = s % 60;
    return h > 0
        ? String.format(Locale.ROOT, "继续 %d:%02d:%02d", h, m, sec)
        : String.format(Locale.ROOT, "继续 %d:%02d", m, sec);
  }

  public static String fileName(String path) {
    if (path == null || path.isEmpty()) return "";
    int slash = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));
    String n = slash >= 0 ? path.substring(slash + 1) : path;
    int q = n.indexOf('?');
    return q >= 0 ? n.substring(0, q) : n;
  }

  public static boolean episodePageDone(int start, int pageCount, int limit, int total) {
    if (pageCount <= 0 || pageCount < limit) return true;
    return total >= 0 && start + pageCount >= total;
  }

  public static float mark(long startMs, long durMs) {
    if (durMs <= 0 || startMs < 0) return -1f;
    float f = startMs / (float) durMs;
    return f < 0f ? 0f : (f > 1f ? 1f : f);
  }

  public static String episodesPath(
      String userId, String seriesId, String seasonId, int start, int limit) {
    String q =
        "/Shows/"
            + enc(seriesId)
            + "/Episodes?UserId="
            + enc(userId)
            + "&Fields="
            + EPISODE_FIELDS
            + "&StartIndex="
            + Math.max(0, start)
            + "&Limit="
            + Math.max(1, limit);
    if (seasonId != null && !seasonId.isEmpty()) q += "&SeasonId=" + enc(seasonId);
    return q;
  }

  public static String libraryPath(
      String userId, String parentId, String types, int start, String genre, boolean favorite) {
    String q =
        "/Users/"
            + enc(userId)
            + "/Items?ParentId="
            + enc(parentId)
            + "&Recursive=true&IncludeItemTypes="
            + enc(types)
            + "&SortBy=SortName&SortOrder=Ascending&StartIndex="
            + Math.max(0, start)
            + "&Limit="
            + PAGE
            + "&Fields=Overview,ProductionYear,CommunityRating,RunTimeTicks,Genres,UserData";
    if (genre != null && !genre.isEmpty()) q += "&Genres=" + enc(genre);
    if (favorite) q += "&Filters=IsFavorite";
    return q;
  }
}

package com.guocheng.mediapocket.dandanplay;

/** DanDanPlayRules for the APK via {@link rustanything.DandanplayRsNative} (ADR-010). */
public final class DanDanPlayRules {
  private DanDanPlayRules() {}

  public static final String HOST = "https://api.dandanplay.net";
  public static final String SEARCH = "/api/v2/search/episodes";
  public static final String ANIME = "/api/v2/bangumi/";
  public static final String MATCH = "/api/v2/match";
  public static final String COMMENT = "/api/v2/comment/";
  public static final String BLOCKED_APP = "rnraju78qs";

  public static boolean ready(String appId, String secret) {
    return rustanything.DandanplayRsNative.call_ready(
        appId == null ? "" : appId, secret == null ? "" : secret);
  }

  public static String reason(String appId, String secret) {
    return (String)
        rustanything.DandanplayRsNative.invoke(
            "reason",
            new rustanything.RustAnythingJson.TypeRef<String>() {}.type(),
            appId == null ? "" : appId,
            secret == null ? "" : secret);
  }

  public static String signature(String appId, long timestamp, String path, String secret) {
    return rustanything.DandanplayRsNative.call_signature(
        appId == null ? "" : appId,
        timestamp,
        path == null ? "" : path,
        secret == null ? "" : secret);
  }

  public static String pathOnly(String path) {
    return rustanything.DandanplayRsNative.call_pathOnly(path == null ? "" : path);
  }

  public static String url(String raw) {
    return rustanything.DandanplayRsNative.call_url(raw == null ? "" : raw);
  }

  public static String searchQuery(String anime, int episode) {
    return rustanything.DandanplayRsNative.call_searchQuery(anime == null ? "" : anime, episode);
  }

  public static String animeQuery(long animeId) {
    return rustanything.DandanplayRsNative.call_animeQuery(animeId);
  }

  public static String commentQuery(long episodeId) {
    return rustanything.DandanplayRsNative.call_commentQuery(episodeId);
  }

  /** {ok, timeMs, mode, colorArgb, text}; ok is "1" or "0". */
  public static String[] comment(String p, String text, long shiftMs) {
    return rustanything.DandanplayRsNative.call_comment(
        p == null ? "" : p, text == null ? "" : text, shiftMs);
  }

  public static String fileName(String url, String title) {
    return rustanything.DandanplayRsNative.call_fileName(
        url == null ? "" : url, title == null ? "" : title);
  }

  public static String failure(String errorMessage, String error, boolean success, int status) {
    return rustanything.DandanplayRsNative.call_failure(
        errorMessage == null ? "" : errorMessage, error == null ? "" : error, success, status);
  }
}

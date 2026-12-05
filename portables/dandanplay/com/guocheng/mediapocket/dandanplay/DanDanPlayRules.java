package com.guocheng.mediapocket.dandanplay;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Locale;

/**
 * DanDanPlayRules bridgeable subset. JSON Hit/Cue parsers + autoPick/sameEpisode stay in app.
 * comment returns {ok, timeMs, mode, colorArgb, text}.
 */
public final class DanDanPlayRules {
  private DanDanPlayRules() {}

  public static final String HOST = "https://api.dandanplay.net";
  public static final String SEARCH = "/api/v2/search/episodes";
  public static final String ANIME = "/api/v2/bangumi/";
  public static final String MATCH = "/api/v2/match";
  public static final String COMMENT = "/api/v2/comment/";
  public static final String BLOCKED_APP = "rnraju78qs";

  public static boolean ready(String appId, String secret) {
    return reason(appId, secret) == null;
  }

  public static String reason(String appId, String secret) {
    String id = appId == null ? "" : appId.trim(), sec = secret == null ? "" : secret.trim();
    if (id.isEmpty() || sec.isEmpty())
      return "弹幕还没有配置。请到「我的」里填写自己申请的 AppId 和 AppSecret。";
    if (id.equalsIgnoreCase(BLOCKED_APP))
      return "这个 AppId 不能使用。请到弹弹play开放平台申请自己的应用。";
    return null;
  }

  public static String signature(String appId, long timestamp, String path, String secret) {
    try {
      String data =
          (appId == null ? "" : appId.trim())
              + timestamp
              + pathOnly(path)
              + (secret == null ? "" : secret.trim());
      byte[] hash =
          MessageDigest.getInstance("SHA-256").digest(data.getBytes(StandardCharsets.UTF_8));
      return Base64.getEncoder().encodeToString(hash);
    } catch (Exception e) {
      return "";
    }
  }

  public static String pathOnly(String path) {
    if (path == null || path.isEmpty()) return "/";
    int q = path.indexOf('?');
    String bare = q < 0 ? path : path.substring(0, q);
    if (!bare.startsWith("/")) bare = "/" + bare;
    return bare.toLowerCase(Locale.ROOT);
  }

  public static String url(String raw) {
    try {
      return java.net.URLEncoder.encode(raw == null ? "" : raw, "UTF-8");
    } catch (Exception e) {
      return "";
    }
  }

  public static String searchQuery(String anime, int episode) {
    StringBuilder s =
        new StringBuilder(SEARCH).append("?anime=").append(url(anime == null ? "" : anime));
    if (episode > 0) s.append("&episode=").append(episode);
    return s.toString();
  }

  public static String animeQuery(long animeId) {
    return ANIME + animeId;
  }

  public static String commentQuery(long episodeId) {
    return COMMENT + episodeId + "?withRelated=true&chConvert=1";
  }

  /** {ok, timeMs, mode, colorArgb, text}; ok is "1" or "0". */
  public static String[] comment(String p, String text, long shiftMs) {
    if (text == null || text.trim().isEmpty() || p == null)
      return new String[] {"0", "0", "0", "0", ""};
    String[] parts = p.split(",");
    if (parts.length < 3) return new String[] {"0", "0", "0", "0", ""};
    try {
      double sec = Double.parseDouble(parts[0].trim());
      int mode = Integer.parseInt(parts[1].trim());
      long color = Long.parseLong(parts[2].trim());
      if (sec < 0 || sec > 24 * 3600) return new String[] {"0", "0", "0", "0", ""};
      int kind = mode == 4 ? 4 : mode == 5 ? 5 : 1;
      int rgb = (int) (color & 0xffffff);
      if (rgb == 0) rgb = 0xffffff;
      long timeMs = Math.round(sec * 1000.0) + shiftMs;
      return new String[] {
        "1",
        String.valueOf(timeMs),
        String.valueOf(kind),
        String.valueOf(0xff000000 | rgb),
        text.trim()
      };
    } catch (Exception e) {
      return new String[] {"0", "0", "0", "0", ""};
    }
  }

  public static String fileName(String url, String title) {
    String path = url == null ? "" : url;
    int q = path.indexOf('?');
    if (q >= 0) path = path.substring(0, q);
    int slash = path.lastIndexOf('/');
    String name = slash >= 0 ? path.substring(slash + 1) : path;
    try {
      name = java.net.URLDecoder.decode(name, "UTF-8");
    } catch (Exception ignored) {
    }
    if (name.isEmpty() || name.length() > 180 || !name.contains(".")) {
      String t = title == null || title.trim().isEmpty() ? "video" : title.trim();
      return t + ".mp4";
    }
    return name;
  }

  public static String failure(String errorMessage, String error, boolean success, int status) {
    String m =
        errorMessage == null || errorMessage.isEmpty()
            ? (error == null ? "" : error)
            : errorMessage;
    if (!m.isEmpty() && !success) return m;
    if (status == 401 || status == 403)
      return "弹幕接口拒绝了这次请求，请核对 AppId、AppSecret 和手机时间。";
    if (status >= 400) return "弹幕接口返回错误（HTTP " + status + "）";
    return "没有匹配到弹幕。";
  }
}

package com.guocheng.mediapocket.embystaticurl;

import java.net.URLEncoder;
import java.util.Locale;

/**
 * Portable pieces of EmbyApi.explicitStatic (after host resolves join/sameServer/withKey).
 */
public final class EmbyStaticUrlRules {
  private EmbyStaticUrlRules() {}

  /** Prefer DirectStreamUrl; else Path when it is already http(s). */
  public static String pickDirectRaw(String directStreamUrl, String path) {
    if (directStreamUrl != null && !directStreamUrl.isEmpty()) return directStreamUrl;
    if (path != null && (path.startsWith("http://") || path.startsWith("https://"))) return path;
    return "";
  }

  public static boolean staticUrl(String url) {
    return url != null && url.toLowerCase(Locale.ROOT).contains("static=true");
  }

  public static String ensureStatic(String url) {
    if (url == null || url.isEmpty()) return url == null ? "" : url;
    if (staticUrl(url)) return url;
    return url + (url.contains("?") ? "&" : "?") + "static=true";
  }

  private static String enc(String s) {
    try {
      return URLEncoder.encode(s == null ? "" : s, "UTF-8");
    } catch (Exception e) {
      return "";
    }
  }

  public static String withPlaySession(String url, String playSessionId) {
    if (url == null || url.isEmpty()) return url == null ? "" : url;
    if (playSessionId == null || playSessionId.isEmpty()) return url;
    if (url.toLowerCase(Locale.ROOT).contains("playsessionid=")) return url;
    return url + (url.contains("?") ? "&" : "?") + "PlaySessionId=" + enc(playSessionId);
  }
}

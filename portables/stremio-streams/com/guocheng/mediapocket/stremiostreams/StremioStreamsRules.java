package com.guocheng.mediapocket.stremiostreams;

/**
 * Stremio stream entry classification (flattened, no JSONObject). Network fetch stays in app.
 */
public final class StremioStreamsRules {
  private StremioStreamsRules() {}

  public static boolean playable(String externalUrl, boolean hasInfoHash, String url) {
    if (externalUrl != null && !externalUrl.isEmpty()) return true;
    if (hasInfoHash) return true;
    String u = url == null ? "" : url;
    return u.matches("(?i)^(https?|rtmp|rtsp)://.+");
  }

  public static String kind(
      String externalUrl,
      boolean hasInfoHash,
      String url,
      String ytId,
      String nzbUrl,
      boolean proxyHeaders) {
    if (externalUrl != null && !externalUrl.isEmpty()) return "外部网页 · 不在应用内播放";
    if (hasInfoHash) return "P2P · 种子";
    String u = url == null ? "" : url;
    if (u.matches("(?i)^https?://.+"))
      return "直链" + (proxyHeaders ? " · 需请求头" : "");
    if (u.matches("(?i)^(rtmp|rtsp)://.+")) return "直播流";
    if (ytId != null && !ytId.isEmpty()) return "YouTube · 本应用不支持";
    if (nzbUrl != null && !nzbUrl.isEmpty()) return "Usenet · 本应用不支持";
    return "没有视频地址";
  }
}
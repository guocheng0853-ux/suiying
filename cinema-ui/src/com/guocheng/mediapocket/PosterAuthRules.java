package com.guocheng.mediapocket;

/** Emby 封面鉴权：坏 api_key → 401；无 key 的 200 可能是错图，不能当成功。 */
final class PosterAuthRules {
  private PosterAuthRules() {}

  static boolean unauthorized(String message) {
    if (message == null) return false;
    String m = message.toLowerCase();
    return m.contains("http 401") || m.contains("unauthorized");
  }

  static boolean embyImage(String url) {
    if (url == null || url.isEmpty()) return false;
    return url.contains("/Items/") && url.contains("/Images/");
  }

  /** 无 api_key 的 Emby 图会 200 错剧海报，必须先补令牌，不能当成功。 */
  static boolean needsToken(String url) {
    return embyImage(url) && apiKey(url).isEmpty();
  }

  static String apiKey(String url) {
    if (url == null) return "";
    int i = url.indexOf("api_key=");
    if (i < 0) return "";
    int start = i + 8, end = url.indexOf('&', start);
    String raw = end < 0 ? url.substring(start) : url.substring(start, end);
    try {
      return java.net.URLDecoder.decode(raw, "UTF-8");
    } catch (Exception e) {
      return raw;
    }
  }

  /** 去掉 api_key；若本来就没有则原样返回。 */
  static String stripApiKey(String url) {
    if (url == null || url.isEmpty() || !url.contains("api_key=")) return url == null ? "" : url;
    String next = url.replaceAll("([?&])api_key=[^&]*&?", "$1");
    if (next.endsWith("?") || next.endsWith("&")) next = next.substring(0, next.length() - 1);
    next = next.replace("?&", "?").replace("&&", "&");
    return next;
  }

  static String withApiKey(String url, String token) {
    String base = stripApiKey(url == null ? "" : url);
    if (base.isEmpty() || token == null || token.isEmpty()) return base;
    try {
      return base
          + (base.contains("?") ? "&" : "?")
          + "api_key="
          + java.net.URLEncoder.encode(token, "UTF-8");
    } catch (Exception e) {
      return base + (base.contains("?") ? "&" : "?") + "api_key=" + token;
    }
  }

  /** @deprecated 仅测试：无 key 重试会出错图，生产路径不要当成功。 */
  @Deprecated
  static String withoutApiKey(String url) {
    if (url == null || url.isEmpty() || !url.contains("api_key=")) return "";
    String next = stripApiKey(url);
    return next.equals(url) ? "" : next;
  }
}

package com.guocheng.mediapocket.embystream;

import java.net.URI;
import java.net.URLEncoder;
import java.util.Locale;

/**
 * Portable EmbyApi stream/image URL builders (direct / chapter / thumbnail / authenticate).
 * Self-contained server/join/withKey/enc copies for rust-anything.
 */
public final class EmbyStreamRules {
  private EmbyStreamRules() {}

  private static String enc(String s) {
    try {
      return URLEncoder.encode(s == null ? "" : s, "UTF-8");
    } catch (Exception e) {
      return "";
    }
  }

  private static String withKey(String url, String token) {
    if (url == null || url.isEmpty() || token == null || token.isEmpty()) return url == null ? "" : url;
    if (url.toLowerCase(Locale.ROOT).contains("api_key=")) return url;
    return url + (url.contains("?") ? "&" : "?") + "api_key=" + enc(token);
  }

  private static String server(String raw) {
    if (raw == null || raw.trim().isEmpty()) throw new IllegalArgumentException("请填写服务器地址");
    String s = raw.trim();
    while (s.endsWith("/")) s = s.substring(0, s.length() - 1);
    URI u;
    try {
      u = new URI(s);
    } catch (Exception e) {
      throw new IllegalArgumentException("服务器地址无效，请填写以 http:// 或 https:// 开头的地址（可带端口）");
    }
    String scheme = u.getScheme();
    if (scheme == null
        || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))) {
      throw new IllegalArgumentException("服务器地址需要以 http:// 或 https:// 开头");
    }
    if (u.getHost() == null || u.getHost().isEmpty()) {
      throw new IllegalArgumentException("服务器地址缺少主机名");
    }
    if (u.getUserInfo() != null) {
      throw new IllegalArgumentException("请不要把账号写在地址里，填写下方的用户名和密码");
    }
    String path = u.getRawPath() == null ? "" : u.getRawPath();
    while (path.endsWith("/") && path.length() > 1) path = path.substring(0, path.length() - 1);
    if ("/".equals(path)) path = "";
    try {
      return new URI(
              scheme.toLowerCase(Locale.ROOT),
              null,
              u.getHost(),
              u.getPort(),
              path.isEmpty() ? null : path,
              null,
              null)
          .toASCIIString();
    } catch (Exception e) {
      throw new IllegalArgumentException("服务器地址无效，请检查端口和主机名");
    }
  }

  private static String join(String base, String path) {
    if (path == null || path.isEmpty()) return base;
    if (path.startsWith("http://") || path.startsWith("https://")) return path;
    return base + (path.startsWith("/") ? path : "/" + path);
  }

  public static String authenticateUrl(String base) {
    return join(server(base), "/Users/AuthenticateByName");
  }

  public static String thumbnailImageUrl(
      String base,
      String itemId,
      String token,
      long positionTicks,
      String mediaSourceId,
      String tag) {
    String q =
        "/Items/"
            + enc(itemId)
            + "/Images/Thumbnail?quality=90&PositionTicks="
            + Math.max(0L, positionTicks);
    if (mediaSourceId != null && !mediaSourceId.isEmpty()) {
      q += "&MediaSourceId=" + enc(mediaSourceId);
    }
    if (tag != null && !tag.isEmpty()) q += "&tag=" + enc(tag);
    return withKey(join(server(base), q), token);
  }

  public static String chapterImage(
      String base, String itemId, int index, String token, String tag) {
    String q =
        "/Items/"
            + enc(itemId)
            + "/Images/Chapter/"
            + Math.max(0, index)
            + "?maxWidth=320&quality=80";
    if (tag != null && !tag.isEmpty()) q += "&tag=" + enc(tag);
    return withKey(join(server(base), q), token);
  }

  public static String directUrl(
      String base, String itemId, String mediaSourceId, String playSessionId, String token) {
    StringBuilder q =
        new StringBuilder("/Videos/").append(enc(itemId)).append("/stream?static=true");
    if (mediaSourceId != null && !mediaSourceId.isEmpty()) {
      q.append("&MediaSourceId=").append(enc(mediaSourceId));
    }
    if (playSessionId != null && !playSessionId.isEmpty()) {
      q.append("&PlaySessionId=").append(enc(playSessionId));
    }
    return withKey(join(server(base), q.toString()), token);
  }
}

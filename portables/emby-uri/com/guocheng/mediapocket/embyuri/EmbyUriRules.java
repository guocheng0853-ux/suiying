package com.guocheng.mediapocket.embyuri;

import java.net.URI;
import java.net.URLEncoder;
import java.util.Locale;

/**
 * Portable EmbyApi URI helpers (server / join / sameServer / withClient / imageUrl / keyed).
 * Self-contained copies of clean/enc/withKey/roundUp100 so rust-anything can bridge alone.
 */
public final class EmbyUriRules {
  public static final String OFFICIAL_CLIENT = "Emby";

  private EmbyUriRules() {}

  private static String clean(String v) {
    return v == null
        ? ""
        : v.replace("\"", "").replace("\r", "").replace("\n", "").replace(",", "").trim();
  }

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

  private static int roundUp100(int px) {
    if (px <= 0) return 100;
    int m = px % 100;
    return m == 0 ? px : px + (100 - m);
  }

  private static int port(URI u) {
    if (u.getPort() > 0) return u.getPort();
    return "https".equalsIgnoreCase(u.getScheme()) ? 443 : 80;
  }

  /** 直链不带令牌头。改用官方名称的服务器要在地址上标明客户端，否则取流同样被拒绝。 */
  public static String withClient(String base, String url, String client) {
    if (url == null || url.isEmpty()) return url == null ? "" : url;
    if (!OFFICIAL_CLIENT.equals(clean(client))) return url;
    if (!sameServer(base, url)) return url;
    if (url.toLowerCase(Locale.ROOT).contains("x-emby-client=")) return url;
    return url + (url.contains("?") ? "&" : "?") + "X-Emby-Client=" + enc(OFFICIAL_CLIENT);
  }

  /** 保留 http/https、端口和路径前缀，去掉末尾斜杠、账号和片段。没写端口时 https 用 443、http 用 80。 */
  public static String server(String raw) {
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

  public static String join(String base, String path) {
    if (path == null || path.isEmpty()) return base;
    if (path.startsWith("http://") || path.startsWith("https://")) return path;
    return base + (path.startsWith("/") ? path : "/" + path);
  }

  /** 地址指向 Emby 服务器本身吗？外部主机不能带 api_key。 */
  public static boolean sameServer(String base, String url) {
    try {
      URI b = new URI(server(base)), u = new URI(url);
      if (u.getHost() == null) return true;
      return u.getHost().equalsIgnoreCase(b.getHost()) && port(u) == port(b);
    } catch (Exception e) {
      return false;
    }
  }

  /** 只给本服务器地址加 api_key。 */
  public static String keyed(String base, String url, String token) {
    return sameServer(base, url) ? withKey(url, token) : url;
  }

  /** maxHeight &lt;= 0 时不带 maxHeight 查询参数（对应 EmbyApi 六参重载）。 */
  public static String imageUrl(
      String base,
      String itemId,
      String kind,
      String token,
      int maxWidth,
      int maxHeight,
      String tag) {
    String k = kind == null || kind.isEmpty() ? "Primary" : kind;
    String q =
        "/Items/"
            + enc(itemId)
            + "/Images/"
            + enc(k)
            + "?maxWidth="
            + roundUp100(Math.max(100, maxWidth))
            + "&quality=90";
    if (maxHeight > 0) q += "&maxHeight=" + roundUp100(maxHeight);
    if (tag != null && !tag.isEmpty()) q += "&tag=" + enc(tag);
    return withKey(join(server(base), q), token);
  }
}

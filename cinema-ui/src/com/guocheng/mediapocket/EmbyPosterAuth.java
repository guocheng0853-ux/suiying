package com.guocheng.mediapocket;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.net.URI;

/** 仅允许已配置的 Emby 线路取得对应账号的令牌。 */
final class EmbyPosterAuth {
  private EmbyPosterAuth() {}

  static String ensureKey(Context c, String imageUrl) {
    if (c == null || imageUrl == null || imageUrl.isEmpty()) return "";
    if (!PosterAuthRules.apiKey(imageUrl).isEmpty()) return imageUrl;
    JSONObject server = match(c, imageUrl);
    if (server == null) {
      // 0.1.317：未匹配到配置的 Emby 线路，允许无令牌尝试（兼容旧版本、公开图片、或服务器配置不全的情况）
      // 由 fetch() 负责在下载后校验图片有效性（valid() 会拦截占位图/错误页）
      return imageUrl;
    }
    String token = server.optString("token");
    if (!token.isEmpty()) return PosterAuthRules.withApiKey(imageUrl, token);
    return rekey(c, imageUrl);
  }

  static String rekey(Context c, String imageUrl) {
    if (c == null || imageUrl == null || imageUrl.isEmpty()) return "";
    JSONObject server = match(c, imageUrl);
    if (server == null) return "";
    String user = server.optString("username"), pass = server.optString("password");
    if (user.isEmpty()) return "";
    try {
      EmbyClient.authenticate(c, server, user, pass);
      EmbyStore.mergeAuth(c, server);
      String token = server.optString("token");
      if (token.isEmpty()) return "";
      return PosterAuthRules.withApiKey(imageUrl, token);
    } catch (Exception e) {
      DebugLog.event("Emby封面", "重新登录失败 · " + EmbyApi.explain(e));
      return "";
    }
  }

  static JSONObject match(Context c, String imageUrl) {
    return matchServer(EmbyStore.list(c), imageUrl);
  }

  static JSONObject matchServer(JSONArray all, String imageUrl) {
    JSONObject found = null;
    for (int i = 0; i < all.length(); i++) {
      JSONObject s = all.optJSONObject(i);
      if (s == null) continue;
      boolean matches = ownsImage(s.optString("url"), imageUrl);
      JSONArray alts = s.optJSONArray("alts");
      for (int a = 0; !matches && alts != null && a < alts.length(); a++) {
        matches = ownsImage(alts.optString(a), imageUrl);
      }
      if (matches) {
        if (found != null) return null; // 同一线路配置了多个账号，不能猜测归属
        found = s;
      }
    }
    return found;
  }

  private static int port(URI uri) {
    if (uri.getPort() != -1) return uri.getPort();
    return "https".equalsIgnoreCase(uri.getScheme()) ? 443 : 80;
  }

  private static boolean ownsImage(String base, String image) {
    try {
      URI server = new URI(base), target = new URI(image);
      String scheme = server.getScheme();
      if (!"https".equalsIgnoreCase(scheme) && !"http".equalsIgnoreCase(scheme)) return false;
      if (!scheme.equalsIgnoreCase(target.getScheme()) || server.getHost() == null
          || !server.getHost().equalsIgnoreCase(target.getHost()) || port(server) != port(target)
          || target.getRawUserInfo() != null || target.getRawFragment() != null) return false;
      String prefix = server.getRawPath().replaceFirst("/+$", "");
      String path = target.getRawPath();
      if (!path.startsWith(prefix + "/")) return false;
      return path.substring(prefix.length()).matches("/(?:emby/)?Items/[a-zA-Z0-9_-]+/Images/[a-zA-Z0-9_-]+(?:/[0-9]+)?");
    } catch (java.net.URISyntaxException | NullPointerException e) {
      return false;
    }
  }
}

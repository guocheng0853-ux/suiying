package com.guocheng.mediapocket.externalplay;

import java.net.URI;
import java.net.URLDecoder;
import java.util.Locale;

/**
 * ExternalPlayRules bridgeable subset. stream/pairs/addProfile (JSON) stay in app.
 */
public final class ExternalPlayRules {
  private ExternalPlayRules() {}

  public static final String LABEL = "随影 (VLC)";

  public static boolean playable(String action, String data, String mime) {
    if (action == null || !action.equals("android.intent.action.VIEW") || data == null || data.isEmpty())
      return false;
    if (mime != null && mime.toLowerCase(Locale.ROOT).startsWith("video/")) return allowedVideo(data);
    return videoPath(data);
  }

  public static boolean allowedVideo(String data) {
    try {
      URI u = URI.create(data);
      String scheme = u.getScheme() == null ? "" : u.getScheme().toLowerCase(Locale.ROOT);
      return scheme.equals("http")
          || scheme.equals("https")
          || scheme.equals("file")
          || scheme.equals("content")
          || scheme.isEmpty();
    } catch (Exception e) {
      return schemeVideo(data);
    }
  }

  public static boolean videoPath(String data) {
    try {
      URI u = URI.create(data);
      String scheme = u.getScheme() == null ? "" : u.getScheme().toLowerCase(Locale.ROOT);
      if (!(scheme.equals("http") || scheme.equals("https") || scheme.equals("file"))) return false;
      String path = u.getPath() == null ? "" : u.getPath().toLowerCase(Locale.ROOT);
      return videoName(path);
    } catch (Exception e) {
      return schemeVideo(data) && videoName(rawName(data));
    }
  }

  public static boolean schemeVideo(String data) {
    if (data == null) return false;
    String low = data.trim().toLowerCase(Locale.ROOT);
    return low.startsWith("http://")
        || low.startsWith("https://")
        || low.startsWith("file:/")
        || low.startsWith("content://");
  }

  public static String rawName(String data) {
    if (data == null) return "";
    int q = data.indexOf('?');
    String tail = q >= 0 ? data.substring(0, q) : data;
    int slash = Math.max(tail.lastIndexOf('/'), tail.lastIndexOf('\\'));
    String name = slash >= 0 ? tail.substring(slash + 1) : tail;
    try {
      name = URLDecoder.decode(name, "UTF-8");
    } catch (Exception ignored) {
    }
    return name;
  }

  public static boolean videoName(String name) {
    if (name == null) return false;
    String low = name.toLowerCase(Locale.ROOT);
    return low.endsWith(".mp4")
        || low.endsWith(".mkv")
        || low.endsWith(".webm")
        || low.endsWith(".avi")
        || low.endsWith(".ts")
        || low.endsWith(".m4v")
        || low.endsWith(".mov")
        || low.endsWith(".flv")
        || low.endsWith(".m3u8");
  }

  public static String title(String data, String extra) {
    if (extra != null && !extra.trim().isEmpty()) return extra.trim();
    try {
      URI u = URI.create(data == null ? "" : data);
      String path = u.getPath();
      if (path == null || path.isEmpty()) return "外部视频";
      int slash = path.lastIndexOf('/');
      String name = slash >= 0 ? path.substring(slash + 1) : path;
      name = URLDecoder.decode(name, "UTF-8");
      return name.isEmpty() ? "外部视频" : name;
    } catch (Exception e) {
      String name = rawName(data);
      return name.isEmpty() ? "外部视频" : name;
    }
  }

  public static String watchId(String data) {
    int h = data == null ? 0 : data.hashCode();
    return "external:" + Integer.toUnsignedString(h, 16);
  }

  public static String importUrl(String raw) {
    if (raw == null || raw.isEmpty()) return null;
    try {
      URI u = URI.create(raw.trim());
      if (!"suiying".equalsIgnoreCase(u.getScheme()) || !"import".equalsIgnoreCase(u.getHost()))
        return null;
      String query = u.getRawQuery();
      String found = queryValue(query, "url");
      if (found == null) found = queryValue(query, "config");
      if (found == null && u.getPath() != null && u.getPath().length() > 1)
        found = URLDecoder.decode(u.getPath().substring(1), "UTF-8");
      return httpConfig(found);
    } catch (Exception e) {
      return null;
    }
  }

  public static String queryValue(String query, String key) {
    if (query == null) return null;
    for (String part : query.split("&")) {
      int eq = part.indexOf('=');
      if (eq <= 0) continue;
      if (!part.substring(0, eq).equals(key)) continue;
      try {
        return URLDecoder.decode(part.substring(eq + 1), "UTF-8");
      } catch (Exception e) {
        return null;
      }
    }
    return null;
  }

  public static String httpConfig(String value) {
    if (value == null) return null;
    try {
      URI u = URI.create(value.trim());
      String scheme = u.getScheme();
      if (scheme == null
          || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))
          || u.getHost() == null
          || u.getRawUserInfo() != null) return null;
      return u.toString();
    } catch (Exception e) {
      return null;
    }
  }
}

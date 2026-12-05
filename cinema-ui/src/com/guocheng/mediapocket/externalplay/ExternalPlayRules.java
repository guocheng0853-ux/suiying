package com.guocheng.mediapocket.externalplay;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * ExternalPlayRules for the APK via {@link rustanything.ExternalPlayRsNative} (ADR-010).
 * stream/pairs/addProfile stay Java (JSON).
 */
public final class ExternalPlayRules {
  private ExternalPlayRules() {}

  public static final String LABEL = "随影 (VLC)";

  public static boolean playable(String action, String data, String mime) {
    return rustanything.ExternalPlayRsNative.call_playable(action, data, mime);
  }

  public static boolean allowedVideo(String data) {
    return rustanything.ExternalPlayRsNative.call_allowedVideo(data);
  }

  public static boolean videoPath(String data) {
    return rustanything.ExternalPlayRsNative.call_videoPath(data);
  }

  public static boolean schemeVideo(String data) {
    return rustanything.ExternalPlayRsNative.call_schemeVideo(data);
  }

  public static String rawName(String data) {
    return rustanything.ExternalPlayRsNative.call_rawName(data);
  }

  public static boolean videoName(String name) {
    return rustanything.ExternalPlayRsNative.call_videoName(name);
  }

  public static String title(String data, String extra) {
    return rustanything.ExternalPlayRsNative.call_title(data, extra);
  }

  public static String watchId(String data) {
    return rustanything.ExternalPlayRsNative.call_watchId(data);
  }

  public static String importUrl(String raw) {
    return rustanything.ExternalPlayRsNative.call_importUrl(raw);
  }

  public static String queryValue(String query, String key) {
    return rustanything.ExternalPlayRsNative.call_queryValue(query, key);
  }

  public static String httpConfig(String value) {
    return rustanything.ExternalPlayRsNative.call_httpConfig(value);
  }

  public static JSONObject stream(String data, String title, String[] headerPairs)
      throws JSONException {
    JSONObject headers = pairs(headerPairs);
    JSONObject stream =
        new JSONObject()
            .put("url", data == null ? "" : data)
            .put("name", "外部视频")
            .put("title", title);
    if (headers.length() > 0)
      stream
          .put("header", headers)
          .put(
              "behaviorHints",
              new JSONObject().put("proxyHeaders", new JSONObject().put("request", headers)));
    return stream;
  }

  public static JSONObject pairs(String[] headerPairs) throws JSONException {
    JSONObject out = new JSONObject();
    if (headerPairs == null) return out;
    for (int i = 0; i + 1 < headerPairs.length; i += 2) {
      String k = headerPairs[i], v = headerPairs[i + 1];
      if (k == null
          || v == null
          || com.guocheng.mediapocket.externalplayer.ExternalPlayerRules.sensitive(k)) continue;
      out.put(k, v);
    }
    return out;
  }

  public static JSONArray addProfile(JSONArray profiles, String url) throws JSONException {
    JSONArray out = profiles == null ? new JSONArray() : profiles;
    for (int i = 0; i < out.length(); i++) if (url.equals(out.optString(i))) return out;
    out.put(url);
    return out;
  }
}

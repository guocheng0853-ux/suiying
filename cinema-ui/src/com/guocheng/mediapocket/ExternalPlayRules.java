package com.guocheng.mediapocket;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** 外部打开门面。纯逻辑在 {@link com.guocheng.mediapocket.externalplay.ExternalPlayRules}。 */
final class ExternalPlayRules {
  private ExternalPlayRules() {}

  static final String LABEL = com.guocheng.mediapocket.externalplay.ExternalPlayRules.LABEL;

  static boolean playable(String action, String data, String mime) {
    return com.guocheng.mediapocket.externalplay.ExternalPlayRules.playable(action, data, mime);
  }

  static boolean allowedVideo(String data) {
    return com.guocheng.mediapocket.externalplay.ExternalPlayRules.allowedVideo(data);
  }

  static boolean videoPath(String data) {
    return com.guocheng.mediapocket.externalplay.ExternalPlayRules.videoPath(data);
  }

  static boolean schemeVideo(String data) {
    return com.guocheng.mediapocket.externalplay.ExternalPlayRules.schemeVideo(data);
  }

  static String rawName(String data) {
    return com.guocheng.mediapocket.externalplay.ExternalPlayRules.rawName(data);
  }

  static boolean videoName(String name) {
    return com.guocheng.mediapocket.externalplay.ExternalPlayRules.videoName(name);
  }

  static String title(String data, String extra) {
    return com.guocheng.mediapocket.externalplay.ExternalPlayRules.title(data, extra);
  }

  static String watchId(String data) {
    return com.guocheng.mediapocket.externalplay.ExternalPlayRules.watchId(data);
  }

  static String importUrl(String raw) {
    return com.guocheng.mediapocket.externalplay.ExternalPlayRules.importUrl(raw);
  }

  static String queryValue(String query, String key) {
    return com.guocheng.mediapocket.externalplay.ExternalPlayRules.queryValue(query, key);
  }

  static String httpConfig(String value) {
    return com.guocheng.mediapocket.externalplay.ExternalPlayRules.httpConfig(value);
  }

  static JSONObject stream(String data, String title, String[] headerPairs) throws JSONException {
    return com.guocheng.mediapocket.externalplay.ExternalPlayRules.stream(data, title, headerPairs);
  }

  static JSONObject pairs(String[] headerPairs) throws JSONException {
    return com.guocheng.mediapocket.externalplay.ExternalPlayRules.pairs(headerPairs);
  }

  static JSONArray addProfile(JSONArray profiles, String url) throws JSONException {
    return com.guocheng.mediapocket.externalplay.ExternalPlayRules.addProfile(profiles, url);
  }
}

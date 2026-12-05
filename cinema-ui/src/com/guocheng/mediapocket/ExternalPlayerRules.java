package com.guocheng.mediapocket;

import java.util.LinkedHashMap;
import java.util.Map;
import org.json.JSONObject;

/** 外部播放器门面。纯逻辑在 {@link com.guocheng.mediapocket.externalplayer.ExternalPlayerRules}。 */
final class ExternalPlayerRules {
  private ExternalPlayerRules() {}

  static boolean sensitive(String name) {
    return com.guocheng.mediapocket.externalplayer.ExternalPlayerRules.sensitive(name);
  }

  static LinkedHashMap<String, String> sanitize(JSONObject request) {
    return com.guocheng.mediapocket.externalplayer.ExternalPlayerRules.sanitize(request);
  }

  static String[] pairs(Map<String, String> headers) {
    return com.guocheng.mediapocket.externalplayer.ExternalPlayerRules.pairs(headers);
  }
}

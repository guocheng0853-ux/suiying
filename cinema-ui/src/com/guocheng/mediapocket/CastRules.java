package com.guocheng.mediapocket;

import org.json.JSONObject;

/** 投屏门面。纯逻辑在 {@link com.guocheng.mediapocket.cast.CastRules}。 */
final class CastRules {
  private CastRules() {}

  static String problem(JSONObject source) {
    return com.guocheng.mediapocket.cast.CastRules.problem(source);
  }

  static String mime(String url) {
    return com.guocheng.mediapocket.cast.CastRules.mime(url);
  }
}

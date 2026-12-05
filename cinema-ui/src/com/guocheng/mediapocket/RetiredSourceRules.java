package com.guocheng.mediapocket;

import org.json.JSONArray;
import org.json.JSONObject;

/** 下线源门面。纯逻辑在 {@link com.guocheng.mediapocket.retiredsource.RetiredSourceRules}。 */
final class RetiredSourceRules {
  private RetiredSourceRules() {}

  static boolean site(String key) {
    return com.guocheng.mediapocket.retiredsource.RetiredSourceRules.site(key);
  }

  static boolean profile(String url) {
    return com.guocheng.mediapocket.retiredsource.RetiredSourceRules.profile(url);
  }

  static boolean cacheKey(String key) {
    return com.guocheng.mediapocket.retiredsource.RetiredSourceRules.cacheKey(key);
  }

  static JSONObject clean(JSONObject config) throws Exception {
    return com.guocheng.mediapocket.retiredsource.RetiredSourceRules.clean(config);
  }

  static JSONArray profiles(JSONArray old) throws Exception {
    return com.guocheng.mediapocket.retiredsource.RetiredSourceRules.profiles(old);
  }
}

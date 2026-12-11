package com.guocheng.mediapocket.retiredsource;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * RetiredSourceRules for the APK via {@link rustanything.RetiredSourceRsNative} (ADR-010).
 * clean/profiles stay Java (JSON mutation).
 */
public final class RetiredSourceRules {
  private RetiredSourceRules() {}

  public static boolean site(String key) {
    return rustanything.RetiredSourceRsNative.call_site(key);
  }

  public static boolean profile(String url) {
    return rustanything.RetiredSourceRsNative.call_profile(url);
  }

  public static boolean cacheKey(String key) {
    return rustanything.RetiredSourceRsNative.call_cacheKey(key);
  }

  public static JSONObject clean(JSONObject config) throws Exception {
    JSONArray old = config.optJSONArray("sites");
    if (old == null) return config;
    JSONArray kept = new JSONArray();
    for (int i = 0; i < old.length(); i++) {
      JSONObject s = old.optJSONObject(i);
      if (s == null || !site(s.optString("key"))) kept.put(old.get(i));
    }
    config.put("sites", kept);
    return config;
  }

  public static JSONArray profiles(JSONArray old) throws Exception {
    JSONArray kept = new JSONArray();
    for (int i = 0; i < old.length(); i++) if (!profile(old.optString(i))) kept.put(old.get(i));
    return kept;
  }
}

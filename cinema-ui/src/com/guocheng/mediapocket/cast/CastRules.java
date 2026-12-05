package com.guocheng.mediapocket.cast;

import org.json.JSONObject;

/** CastRules for the APK via {@link rustanything.CastRsNative} (ADR-010). */
public final class CastRules {
  private CastRules() {}

  public static String problem(JSONObject source) {
    if (source == null) return "请先选择片源";
    String raw = source.optString("url");
    JSONObject hints = source.optJSONObject("behaviorHints");
    JSONObject proxy = hints == null ? null : hints.optJSONObject("proxyHeaders");
    JSONObject headers = proxy == null ? null : proxy.optJSONObject("request");
    boolean hasRequestHeaders = headers != null && headers.length() > 0;
    return rustanything.CastRsNative.call_problem(raw, hasRequestHeaders);
  }

  public static String mime(String url) {
    return rustanything.CastRsNative.call_mime(url);
  }
}

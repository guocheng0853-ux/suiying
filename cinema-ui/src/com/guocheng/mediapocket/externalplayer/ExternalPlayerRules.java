package com.guocheng.mediapocket.externalplayer;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import org.json.JSONObject;

/** ExternalPlayerRules for the APK via {@link rustanything.ExternalPlayerRsNative} (ADR-010). */
public final class ExternalPlayerRules {
  private ExternalPlayerRules() {}

  public static boolean sensitive(String name) {
    return rustanything.ExternalPlayerRsNative.call_sensitive(name);
  }

  public static LinkedHashMap<String, String> sanitize(JSONObject request) {
    LinkedHashMap<String, String> out = new LinkedHashMap<>();
    if (request == null) return out;
    java.util.ArrayList<String> keys = new java.util.ArrayList<>();
    java.util.ArrayList<String> values = new java.util.ArrayList<>();
    Iterator<String> it = request.keys();
    while (it.hasNext()) {
      String k = it.next();
      keys.add(k);
      values.add(request.optString(k));
    }
    String[] pairs =
        rustanything.ExternalPlayerRsNative.call_sanitize(
            keys.toArray(new String[0]), values.toArray(new String[0]));
    if (pairs == null) return out;
    for (int i = 0; i + 1 < pairs.length; i += 2) out.put(pairs[i], pairs[i + 1]);
    return out;
  }

  public static String[] pairs(Map<String, String> headers) {
    if (headers == null || headers.isEmpty()) return new String[0];
    String[] keys = new String[headers.size()];
    String[] values = new String[headers.size()];
    int i = 0;
    for (Map.Entry<String, String> e : headers.entrySet()) {
      keys[i] = e.getKey();
      values[i] = e.getValue();
      i++;
    }
    return rustanything.ExternalPlayerRsNative.call_pairs(keys, values);
  }
}

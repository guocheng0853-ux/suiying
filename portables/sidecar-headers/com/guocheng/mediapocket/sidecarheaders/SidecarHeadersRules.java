package com.guocheng.mediapocket.sidecarheaders;

import java.util.ArrayList;

/**
 * Portable SubtitleAuto.sidecarHeaders without JSONObject.
 * Input parallel key/value arrays from {@code header}; drop null keys and empty values.
 * Output flat {@code [k1, v1, k2, v2, …]} preserving order.
 */
public final class SidecarHeadersRules {
  private SidecarHeadersRules() {}

  public static String[] pairs(String[] keys, String[] values) {
    ArrayList<String> out = new ArrayList<>();
    if (keys == null) return new String[0];
    int n = keys.length;
    for (int i = 0; i < n; i++) {
      String key = keys[i];
      if (key == null) continue;
      String value = values != null && i < values.length && values[i] != null ? values[i] : "";
      if (value.isEmpty()) continue;
      out.add(key);
      out.add(value);
    }
    return out.toArray(new String[0]);
  }
}

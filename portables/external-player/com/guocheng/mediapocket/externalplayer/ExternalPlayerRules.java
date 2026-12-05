package com.guocheng.mediapocket.externalplayer;

import java.util.ArrayList;
import java.util.Locale;

/**
 * ExternalPlayerRules bridgeable subset. sanitize takes parallel key/value arrays
 * (JSONObject stays in app).
 */
public final class ExternalPlayerRules {
  private ExternalPlayerRules() {}

  public static boolean sensitive(String name) {
    if (name == null || name.isEmpty()) return true;
    String l = name.trim().toLowerCase(Locale.ROOT);
    if (l.equals("cookie")
        || l.equals("authorization")
        || l.equals("proxy-authorization")
        || l.equals("set-cookie")
        || l.equals("cookie2")
        || l.equals("x-api-key")
        || l.equals("api-key")
        || l.equals("x-auth-token")
        || l.equals("authentication")
        || l.equals("access-token")
        || l.equals("x-access-token")) return true;
    if (l.contains("authorization") || l.contains("cookie")) return true;
    return false;
  }

  /** Flat pairs [k,v,k,v,...] from parallel arrays; drops sensitive / empty values. */
  public static String[] sanitize(String[] keys, String[] values) {
    ArrayList<String> out = new ArrayList<>();
    if (keys == null) return new String[0];
    int n = keys.length;
    if (values != null && values.length < n) n = values.length;
    for (int i = 0; i < n; i++) {
      String k = keys[i];
      if (sensitive(k)) continue;
      String v = values == null ? null : values[i];
      if (v == null || v.isEmpty()) continue;
      out.add(k);
      out.add(v);
    }
    return out.toArray(new String[0]);
  }

  public static String[] pairs(String[] keys, String[] values) {
    if (keys == null || keys.length == 0) return new String[0];
    ArrayList<String> pairs = new ArrayList<>();
    int n = keys.length;
    if (values != null && values.length < n) n = values.length;
    for (int i = 0; i < n; i++) {
      pairs.add(keys[i]);
      pairs.add(values == null ? null : values[i]);
    }
    return pairs.toArray(new String[0]);
  }
}

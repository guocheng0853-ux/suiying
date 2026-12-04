package com.guocheng.mediapocket.update;

import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

/** UpdateRules for the APK via {@link rustanything.UpdateRsNative} (ADR-010). */
public final class UpdateRules {
  private UpdateRules() {}

  public static final String REPO = "guocheng0853-ux/suiying";
  public static final String LATEST = "https://api.github.com/repos/" + REPO + "/releases/latest";
  public static final String PAGE = "https://github.com/" + REPO + "/releases";

  public static int[] parse(String v) {
    return rustanything.UpdateRsNative.call_parse(v);
  }

  public static int compare(String a, String b) {
    return rustanything.UpdateRsNative.call_compare(a, b);
  }

  public static boolean newer(String remote, String local) {
    return rustanything.UpdateRsNative.call_newer(remote, local);
  }

  /** Release JSON → {version, apk url, notes, size}; draft/prerelease → null. */
  public static String[] release(JSONObject r) {
    if (r == null || r.optBoolean("draft") || r.optBoolean("prerelease")) return null;
    String tag = r.optString("tag_name", r.optString("name"));
    if (parse(tag).length == 0) tag = r.optString("name");
    if (parse(tag).length == 0) return null;
    String url = r.optString("html_url", PAGE), size = "";
    JSONArray assets = r.optJSONArray("assets");
    for (int i = 0; assets != null && i < assets.length(); i++) {
      JSONObject a = assets.optJSONObject(i);
      if (a == null) continue;
      String n = a.optString("name").toLowerCase(Locale.ROOT);
      if (n.endsWith(".apk")) {
        url = a.optString("browser_download_url", url);
        long s = a.optLong("size");
        size = s > 0 ? com.guocheng.mediapocket.offline.OfflineRules.size(s) : "";
        break;
      }
    }
    String notes = r.optString("body", "").trim();
    if (notes.length() > 800) notes = notes.substring(0, 800) + "…";
    String version = tag.replaceFirst("^[^0-9]*", "");
    return new String[] {version, url, notes, size};
  }
}

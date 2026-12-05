package com.guocheng.mediapocket.follow;

import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** FollowRules for the APK via Follow / Followjson RsNative (ADR-010). */
public final class FollowRules {
  private FollowRules() {}

  public static JSONObject favoriteEntry(JSONObject meta) throws JSONException {
    JSONObject m = new JSONObject(meta.toString());
    m.remove("emby.resumeMs");
    m.remove("emby.directPlay");
    m.remove("emby.play");
    if ("Series".equals(m.optString("emby.type"))) m.put("type", "series");
    if (m.optString("id").isEmpty()) throw new JSONException("缺少编号");
    return m;
  }

  public static boolean contains(JSONArray favorites, String id) {
    if (favorites == null || id == null) return false;
    List<String> ids = new ArrayList<>(favorites.length());
    for (int i = 0; i < favorites.length(); i++) {
      JSONObject f = favorites.optJSONObject(i);
      if (f != null) ids.add(f.optString("id"));
    }
    return rustanything.FollowjsonRsNative.call_contains(ids.toArray(new String[0]), id);
  }

  public static JSONArray toggle(JSONArray favorites, JSONObject entry) {
    JSONArray out = new JSONArray();
    String id = entry.optString("id");
    boolean had = contains(favorites, id);
    if (!had) out.put(entry);
    for (int i = 0; favorites != null && i < favorites.length(); i++) {
      JSONObject f = favorites.optJSONObject(i);
      if (f != null && !id.equals(f.optString("id"))) out.put(f);
    }
    return out;
  }

  public static boolean trackable(JSONObject f) {
    if (f == null) return false;
    return rustanything.FollowjsonRsNative.call_trackable(
        f.has("emby.server"), f.optString("emby.type"), f.has("fusion.site"));
  }

  public static int fusionCount(String playUrl) {
    return rustanything.FollowRsNative.call_fusionCount(playUrl);
  }

  public static String fusionLatest(String playUrl) {
    return rustanything.FollowRsNative.call_fusionLatest(playUrl);
  }

  public static boolean record(JSONObject state, String id, int count, String latest, long now)
      throws JSONException {
    if (count <= 0) return false;
    JSONObject s = state.optJSONObject(id);
    if (s == null) {
      state.put(
          id,
          new JSONObject()
              .put("count", count)
              .put("seen", count)
              .put("latest", latest)
              .put("checked", now));
      return false;
    }
    int before = s.optInt("count", 0);
    int seen = s.optInt("seen", 0);
    s.put("count", count).put("latest", latest).put("checked", now);
    if (rustanything.FollowjsonRsNative.call_recordNotify(before, seen, count)) {
      s.put("notified", false);
      return true;
    }
    return false;
  }

  public static boolean hasNew(JSONObject state, String id) {
    JSONObject s = state == null ? null : state.optJSONObject(id);
    if (s == null) return false;
    return rustanything.FollowjsonRsNative.call_hasNew(s.optInt("count", 0), s.optInt("seen", 0));
  }

  public static int newCount(JSONObject state, String id) {
    JSONObject s = state == null ? null : state.optJSONObject(id);
    if (s == null) return 0;
    return rustanything.FollowjsonRsNative.call_newCount(s.optInt("count", 0), s.optInt("seen", 0));
  }

  public static void seen(JSONObject state, String id, int count) throws JSONException {
    JSONObject s = state.optJSONObject(id);
    boolean missing = s == null;
    int curCount = missing ? 0 : s.optInt("count", 0);
    int curSeen = missing ? 0 : s.optInt("seen", 0);
    int[] next = rustanything.FollowjsonRsNative.call_seenUpdate(missing, curCount, curSeen, count);
    if (missing) {
      if (count > 0)
        state.put(
            id,
            new JSONObject()
                .put("count", next[1])
                .put("seen", next[0])
                .put("latest", "")
                .put("checked", 0));
      return;
    }
    s.put("seen", next[0]);
    s.put("count", next[1]);
  }

  /** Hardened: empty → empty array; short rows no longer throw. */
  public static String[] notice(List<String[]> updates) {
    Object raw = rustanything.FollowRsNative.invoke("notice", Object.class, updates);
    if (raw == null) return new String[0];
    return (String[]) rustanything.RustAnythingJson.convert(raw, String[].class);
  }

  public static boolean due(long last, long now, int hours) {
    return rustanything.FollowRsNative.call_due(last, now, hours);
  }
}

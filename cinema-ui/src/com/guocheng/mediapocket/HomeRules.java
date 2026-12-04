package com.guocheng.mediapocket;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Hills/Emby 首页门面。可移植子集在 {@link com.guocheng.mediapocket.home.HomeRules}；JSONArray/StreamInfo/HomeHero 仍留 Java。 */
final class HomeRules {
  private HomeRules() {}

  static final String[] TABS = com.guocheng.mediapocket.home.HomeRules.TABS;
  static final int[] TAB_ICONS = com.guocheng.mediapocket.home.HomeRules.TAB_ICONS;
  static final String EMBY_MANAGE = com.guocheng.mediapocket.home.HomeRules.EMBY_MANAGE;

  static int tabIcon(int i) {
    return com.guocheng.mediapocket.home.HomeRules.tabIcon(i);
  }

  static String navAlias(String selected) {
    return com.guocheng.mediapocket.home.HomeRules.navAlias(selected);
  }

  static int tabIndex(String selected) {
    return com.guocheng.mediapocket.home.HomeRules.tabIndex(selected);
  }

  static float progress(int positionMs, int durationMs, int runtimeMinutes) {
    return com.guocheng.mediapocket.home.HomeRules.progress(
        positionMs, durationMs, runtimeMinutes);
  }

  static boolean shouldStoreDuration(int durationMs, int storedMs) {
    return com.guocheng.mediapocket.home.HomeRules.shouldStoreDuration(durationMs, storedMs);
  }

  static int runtimeMinutes(JSONObject meta) {
    if (meta == null) return 0;
    int m = StreamInfo.minutes(meta.optString("runtime"));
    if (m > 0) return m;
    String y = meta.optString("vod_duration", meta.optString("duration", ""));
    return StreamInfo.minutes(y.isEmpty() ? meta.optString("runtime", "") : y);
  }

  static String cardTitle(JSONObject m) {
    if (m == null) return "影片";
    return com.guocheng.mediapocket.home.HomeRules.cardTitle(
        m.optString("fusion.title"),
        m.optString("name", "影片"),
        m.has("fusion.site"));
  }

  static String resumeLine(String base, int posMs, int durMs) {
    return com.guocheng.mediapocket.home.HomeRules.resumeLine(base, posMs, durMs);
  }

  static String sourceHint(String id, String type) {
    return com.guocheng.mediapocket.home.HomeRules.sourceHint(id, type);
  }

  static String episodeLabel(String lastEpisode) {
    return com.guocheng.mediapocket.home.HomeRules.episodeLabel(lastEpisode);
  }

  static String badge(JSONObject meta) {
    if (meta == null) return "";
    for (String k : new String[] {"vod_remarks", "releaseInfo"}) {
      String v = meta.optString(k, "").trim();
      if (v.isEmpty() || v.equals("null")) continue;
      String num = numericBadge(v);
      if (!num.isEmpty()) return num;
    }
    String r = meta.optString("imdbRating", "").trim();
    return r.isEmpty() || r.equals("null") ? "" : "★ " + r;
  }

  static String numericBadge(String raw) {
    return com.guocheng.mediapocket.home.HomeRules.numericBadge(raw);
  }

  static String heroFacts(JSONObject m) {
    if (m == null || HomeHeroRules.tvboxHero(m)) return "";
    ArrayList<String> parts = new ArrayList<>();
    String score = m.optString("imdbRating", "").trim();
    if (!score.isEmpty() && !score.equals("null")) parts.add("★ " + score);
    String year = m.optString("releaseInfo", m.optString("vod_year", "")).trim();
    if (!year.isEmpty()) parts.add(year.split("[–-]")[0].trim());
    String g = genresJoined(m, "/");
    if (!g.isEmpty()) parts.add(g);
    return String.join("  ·  ", parts);
  }

  static String genresJoined(JSONObject m, String sep) {
    JSONArray genres = m == null ? null : m.optJSONArray("genres");
    if (genres == null || genres.length() == 0) {
      String t = m == null ? "" : m.optString("vod_class", m.optString("genre", ""));
      return t.replace(",", "/").replace("，", "/");
    }
    ArrayList<String> g = new ArrayList<>();
    for (int i = 0; i < genres.length() && i < 4; i++) {
      String s = genres.optString(i);
      if (!s.isEmpty()) g.add(s);
    }
    return String.join(sep, g);
  }

  static String heroCert(JSONObject m) {
    if (m == null || HomeHeroRules.tvboxHero(m)) return "";
    String cert = m.optString("certification", m.optString("OfficialRating", "")).trim();
    if (cert.isEmpty() || cert.equalsIgnoreCase("null")) return "";
    return cert;
  }

  static String heroDescription(JSONObject m) {
    if (m == null) return "";
    String d = m.optString("description", m.optString("vod_content", "")).trim();
    if (d.isEmpty()) return HomeHeroRules.tvboxHero(m) ? "" : "点开影片，查看简介与选集";
    d = d.replaceAll("<[^>]+>", "").replace("&nbsp;", " ").replaceAll("\\s+", " ").trim();
    return d.length() > 90 ? d.substring(0, 90) + "…" : d;
  }

  static JSONArray sourceOptions(JSONArray homeSources) throws Exception {
    return sourceOptions(homeSources, null);
  }

  static JSONArray sourceOptions(JSONArray homeSources, JSONArray embyServers) throws Exception {
    JSONArray out = new JSONArray();
    out.put(opt("provider:fusion", "聚合（全部来源）", "provider"));
    out.put(opt("provider:stremio", "Stremio 目录", "provider"));
    out.put(opt("provider:tvbox", "影视仓", "provider"));
    if (homeSources != null)
      for (int i = 0; i < homeSources.length(); i++) {
        JSONObject s = homeSources.optJSONObject(i);
        if (s == null) continue;
        String id = s.optString("id");
        if (id.isEmpty()) continue;
        out.put(opt("source:" + id, s.optString("name", id), "tvbox"));
      }
    int emby = 0;
    if (embyServers != null)
      for (int i = 0; i < embyServers.length(); i++) {
        JSONObject s = embyServers.optJSONObject(i);
        if (s == null) continue;
        String id = s.optString("id");
        if (id.isEmpty()) continue;
        out.put(opt("provider:emby:" + id, s.optString("name", "Emby") + " · Emby", "emby"));
        emby++;
      }
    out.put(
        opt(EMBY_MANAGE, emby == 0 ? "添加 Emby 服务器" : "管理 Emby 服务器", "action"));
    return out;
  }

  static String embyServersLabel(JSONArray servers) {
    int n = 0;
    if (servers != null)
      for (int i = 0; i < servers.length(); i++) {
        JSONObject s = servers.optJSONObject(i);
        if (s != null && !s.optString("id").isEmpty()) n++;
      }
    return com.guocheng.mediapocket.home.HomeRules.embyServersLabel(n);
  }

  static boolean keepsHomeProvider(String optionId) {
    return com.guocheng.mediapocket.home.HomeRules.keepsHomeProvider(optionId);
  }

  static JSONObject opt(String id, String label, String kind) throws Exception {
    return new JSONObject().put("id", id).put("label", label).put("kind", kind);
  }

  static JSONObject selectedEmbyServer(JSONArray servers, String id) {
    JSONObject first = null;
    if (servers != null)
      for (int i = 0; i < servers.length(); i++) {
        JSONObject s = servers.optJSONObject(i);
        if (s == null || s.optString("id").isEmpty()) continue;
        if (first == null) first = s;
        if (s.optString("id").equals(id)) return s;
      }
    return first;
  }

  static String selectedId(String provider, String sourceId) {
    return com.guocheng.mediapocket.home.HomeRules.selectedId(provider, sourceId);
  }

  static String labelFor(JSONArray options, String id) {
    if (options != null)
      for (int i = 0; i < options.length(); i++) {
        JSONObject o = options.optJSONObject(i);
        if (o != null && id != null && id.equals(o.optString("id"))) {
          String label = o.optString("label").trim();
          if (!label.isEmpty()) return label;
        }
      }
    return com.guocheng.mediapocket.home.HomeRules.labelFor(id);
  }

  static String[] apply(String optionId) {
    return com.guocheng.mediapocket.home.HomeRules.apply(optionId);
  }

  static boolean keepOnResume(boolean homeVisible, int childCount) {
    return com.guocheng.mediapocket.home.HomeRules.keepOnResume(homeVisible, childCount);
  }

  static boolean keepOnResume(boolean homeVisible, boolean detailVisible, int childCount) {
    return com.guocheng.mediapocket.home.HomeRules.keepOnResume2(
        homeVisible, detailVisible, childCount);
  }

  static boolean sectionShown(String hidden, String key) {
    return com.guocheng.mediapocket.home.HomeRules.sectionShown(hidden, key);
  }

  static String toggleSection(String hidden, String key) {
    return com.guocheng.mediapocket.home.HomeRules.toggleSection(hidden, key);
  }

  static String hideResume(String store, String id) {
    JSONArray out = new JSONArray();
    if (id == null || id.isEmpty()) return store == null ? "[]" : store;
    try {
      JSONArray old =
          store == null || store.isEmpty() ? new JSONArray() : new JSONArray(store);
      for (int i = 0; i < old.length(); i++) {
        String v = old.optString(i);
        if (!v.isEmpty() && !v.equals(id)) out.put(v);
      }
    } catch (Exception ignored) {
    }
    out.put(id);
    return out.toString();
  }

  static boolean resumeHidden(String store, String id) {
    if (id == null || id.isEmpty() || store == null || store.isEmpty()) return false;
    try {
      JSONArray old = new JSONArray(store);
      String[] arr = new String[old.length()];
      for (int i = 0; i < old.length(); i++) arr[i] = old.optString(i);
      return com.guocheng.mediapocket.home.HomeRules.resumeHidden(arr, id);
    } catch (Exception ignored) {
      return false;
    }
  }

  static String showKey(JSONObject m) {
    if (m == null) return "";
    return com.guocheng.mediapocket.home.HomeRules.showKey(
        m.optString("fusion.site"),
        m.optString("fusion.video"),
        m.optString("fusion.config"),
        m.optString("emby.server"),
        m.optString("emby.series"),
        m.optString("emby.item"),
        m.optString("id"));
  }

  static JSONArray dedupeHistory(JSONArray items) {
    JSONArray out = new JSONArray();
    if (items == null) return out;
    java.util.HashSet<String> seen = new java.util.HashSet<>();
    for (int i = 0; i < items.length(); i++) {
      JSONObject m = items.optJSONObject(i);
      if (m == null) continue;
      String key = showKey(m);
      if (!key.isEmpty() && !seen.add(key)) continue;
      out.put(m);
    }
    return out;
  }

  static JSONArray withoutHidden(JSONArray items, String store) {
    JSONArray out = new JSONArray();
    if (items == null) return out;
    for (int i = 0; i < items.length(); i++) {
      JSONObject m = items.optJSONObject(i);
      if (m == null) continue;
      String hid = m.optString("id");
      if (hid.isEmpty()) hid = m.optString("Id");
      if (resumeHidden(store, hid)) continue;
      out.put(m);
    }
    return out;
  }

  /**
   * 0.1.257：本机 history 里的 Emby 条目 ID 在共享服上常被回收成别的片。
   * 有 Emby 服务器时，继续观看改走线上 Resume，丢掉这些过期 ID。
   */
  static JSONArray withoutEmby(JSONArray items) {
    JSONArray out = new JSONArray();
    if (items == null) return out;
    for (int i = 0; i < items.length(); i++) {
      JSONObject m = items.optJSONObject(i);
      if (m == null) continue;
      if (m.has("emby.server") || EmbyApi.isEmbyId(m.optString("id"))) continue;
      out.put(m);
    }
    return out;
  }

  static String[][] libraryTiles() {
    return com.guocheng.mediapocket.home.HomeRules.libraryTiles();
  }
}
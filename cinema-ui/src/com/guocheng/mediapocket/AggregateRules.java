package com.guocheng.mediapocket;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * 聚合首页门面。字符串/正则/时间 helpers 在 {@link com.guocheng.mediapocket.aggregate.AggregateRules}；
 * merge、resume、JSONArray 与 Ident/Mix 仍留 Java。
 */
final class AggregateRules {
  private AggregateRules() {}

  static final String EMBY = com.guocheng.mediapocket.aggregate.AggregateRules.EMBY;
  static final String TVBOX = com.guocheng.mediapocket.aggregate.AggregateRules.TVBOX;
  static final String STREMIO = com.guocheng.mediapocket.aggregate.AggregateRules.STREMIO;
  static final String[][] ROWS = com.guocheng.mediapocket.aggregate.AggregateRules.ROWS;
  static final String[] FETCH_ROWS = com.guocheng.mediapocket.aggregate.AggregateRules.FETCH_ROWS;
  static final long FRESH_MS = com.guocheng.mediapocket.aggregate.AggregateRules.FRESH_MS;

  static String source(JSONObject m) {
    return com.guocheng.mediapocket.aggregate.AggregateRules.source(
        m != null && m.has("emby.server"), m != null && m.has("fusion.site"));
  }

  static String label(String source) {
    return com.guocheng.mediapocket.aggregate.AggregateRules.label(source);
  }

  static boolean animeText(String s) {
    return com.guocheng.mediapocket.aggregate.AggregateRules.animeText(s);
  }

  static boolean docText(String s) {
    return com.guocheng.mediapocket.aggregate.AggregateRules.docText(s);
  }

  static boolean blockedLibrary(String type, String name) {
    return com.guocheng.mediapocket.aggregate.AggregateRules.blockedLibrary(type, name);
  }

  static String rowForCategory(String name) {
    return com.guocheng.mediapocket.aggregate.AggregateRules.rowForCategory(name);
  }

  static String rowForEmby(JSONObject card, String libraryName, String collectionType) {
    String cardType = card == null ? "" : card.optString("type");
    String genres = "";
    if (card != null) {
      JSONArray g = card.optJSONArray("genres");
      for (int i = 0; g != null && i < g.length(); i++) genres += " " + g.optString(i);
    }
    return com.guocheng.mediapocket.aggregate.AggregateRules.rowForEmby(
        cardType, genres, libraryName, collectionType);
  }

  static Map<String, JSONArray> groupCategories(JSONArray categories) throws JSONException {
    Map<String, JSONArray> out = new LinkedHashMap<>();
    for (String row : FETCH_ROWS) out.put(row, new JSONArray());
    if (categories == null) return out;
    for (int i = 0; i < categories.length(); i++) {
      JSONObject c = categories.optJSONObject(i);
      if (c == null) continue;
      String row = rowForCategory(c.optString("type_name"));
      if (row.isEmpty() || !out.containsKey(row)) continue;
      out.get(row).put(c);
    }
    return out;
  }

  static String key(String name) {
    return com.guocheng.mediapocket.aggregate.AggregateRules.key(name);
  }

  static String stripSequel(String name) {
    return com.guocheng.mediapocket.aggregate.AggregateRules.stripSequel(name);
  }

  static String sequelTag(String name) {
    return com.guocheng.mediapocket.aggregate.AggregateRules.sequelTag(name);
  }

  static String fold(String name) {
    return com.guocheng.mediapocket.aggregate.AggregateRules.fold(name);
  }

  static int cnNum(String s) {
    return com.guocheng.mediapocket.aggregate.AggregateRules.cnNum(s);
  }

  static int enNum(String s) {
    return com.guocheng.mediapocket.aggregate.AggregateRules.enNum(s);
  }

  static String resumeTitle(JSONObject m) {
    return com.guocheng.mediapocket.aggregate.AggregateRules.resumeTitle(HomeRules.cardTitle(m));
  }

  static int year(JSONObject m) {
    if (m == null) return 0;
    return com.guocheng.mediapocket.aggregate.AggregateRules.yearOf(
        m.optString("year"),
        m.optString("releaseInfo"),
        m.optString("emby.year"),
        m.optString("name"));
  }

  static final class Ident {
    final String key;
    final int year;
    final String sequel;

    Ident(JSONObject m) {
      this(m, false);
    }

    Ident(JSONObject m, boolean resumeNames) {
      String raw = m == null ? "" : m.optString("name");
      String titled = resumeNames ? resumeTitle(m) : raw;
      key =
          com.guocheng.mediapocket.aggregate.AggregateRules.key(
              com.guocheng.mediapocket.aggregate.AggregateRules.stripSequel(titled));
      year = year(m);
      sequel =
          com.guocheng.mediapocket.aggregate.AggregateRules.sequelTag(
              resumeNames ? titled : raw);
    }

    boolean same(Ident o) {
      if (o == null) return false;
      return com.guocheng.mediapocket.aggregate.AggregateRules.sameIdent(
          key, year, sequel, o.key, o.year, o.sequel);
    }
  }

  static boolean same(JSONObject a, JSONObject b) {
    return new Ident(a).same(new Ident(b));
  }

  static JSONObject copy(JSONObject m) {
    JSONObject c = new JSONObject();
    if (m == null) return c;
    for (Iterator<String> it = m.keys(); it.hasNext(); ) {
      String k = it.next();
      try {
        c.put(k, m.opt(k));
      } catch (JSONException ignored) {
      }
    }
    return c;
  }

  static void fillEmpty(JSONObject win, JSONObject other) {
    if (win == null || other == null) return;
    try {
      if (win.optString("poster").isEmpty() && !other.optString("poster").isEmpty())
        win.put("poster", other.optString("poster"));
      if (win.optString("description").isEmpty() && !other.optString("description").isEmpty())
        win.put("description", other.optString("description"));
      if (win.optString("logo").isEmpty() && !other.optString("logo").isEmpty())
        win.put("logo", other.optString("logo"));
      String bg = win.optString("background"),
          poster = win.optString("poster"),
          obg = other.optString("background");
      if (!obg.isEmpty() && (bg.isEmpty() || (!poster.isEmpty() && bg.equals(poster))))
        win.put("background", obg);
    } catch (JSONException ignored) {
    }
  }

  static long epoch(String s) {
    return com.guocheng.mediapocket.aggregate.AggregateRules.epoch(s);
  }

  static long utc(int y, int mo, int d, int h, int mi, int se) {
    return com.guocheng.mediapocket.aggregate.AggregateRules.utc(y, mo, d, h, mi, se);
  }

  static long timeOf(JSONObject m) {
    if (m == null) return 0;
    long t = m.optLong("agg.time", 0);
    if (t > 0) return t;
    t = epoch(m.optString("released"));
    if (t > 0) return t;
    return epoch(m.optString("releaseInfo"));
  }

  static boolean finishedItem(JSONObject m) {
    return m != null && (m.optBoolean("emby.played") || m.optBoolean("agg.finished"));
  }

  static boolean landscape(JSONObject m) {
    if (m == null) return false;
    return com.guocheng.mediapocket.aggregate.AggregateRules.landscape(
        m.optString("background"), m.optString("poster"));
  }

  static boolean almostFinished(long pos, long dur) {
    return com.guocheng.mediapocket.aggregate.AggregateRules.almostFinished(pos, dur);
  }

  static void markKey(Set<String> set, JSONObject m) {
    if (set == null || m == null) return;
    String id = m.optString("id");
    if (!id.isEmpty()) set.add("id:" + id);
    String titled = key(resumeTitle(m));
    if (!titled.isEmpty()) set.add("k:" + titled);
    String raw = key(m.optString("name"));
    if (!raw.isEmpty()) set.add("k:" + raw);
    String show = HomeRules.showKey(m);
    if (show != null && !show.isEmpty()) set.add("s:" + show);
  }

  static final class Mix {
    final boolean fresh;
    final Set<String> favorites, finished;

    Mix(boolean fresh, Set<String> favorites, Set<String> finished) {
      this.fresh = fresh;
      this.favorites = favorites == null ? Collections.<String>emptySet() : favorites;
      this.finished = finished == null ? Collections.<String>emptySet() : finished;
    }

    boolean hit(Set<String> set, JSONObject m) {
      if (set == null || set.isEmpty() || m == null) return false;
      String id = m.optString("id");
      if (!id.isEmpty() && set.contains("id:" + id)) return true;
      String titled = key(resumeTitle(m));
      if (!titled.isEmpty() && set.contains("k:" + titled)) return true;
      String raw = key(m.optString("name"));
      if (!raw.isEmpty() && set.contains("k:" + raw)) return true;
      String show = HomeRules.showKey(m);
      return show != null && !show.isEmpty() && set.contains("s:" + show);
    }

    int band(JSONObject m) {
      if (finishedItem(m) || hit(finished, m)) return 0;
      if (hit(favorites, m)) return 2;
      return 1;
    }
  }

  static final class Slot {
    final Ident id;
    final JSONObject obj;

    Slot(Ident id, JSONObject obj) {
      this.id = id;
      this.obj = obj;
    }
  }

  static JSONArray merge(List<JSONArray> lists, int limit) {
    return merge(lists, limit, null);
  }

  static JSONArray merge(List<JSONArray> lists, int limit, Mix mix) {
    List<JSONObject> out = new ArrayList<>();
    int longest = 0;
    if (lists == null) lists = Collections.emptyList();
    for (JSONArray l : lists) if (l != null) longest = Math.max(longest, l.length());
    Map<String, List<Slot>> byKey = new HashMap<>();
    int cap = mix == null ? Math.max(0, limit) * 3 : 100000;
    for (int i = 0; i < longest && out.size() < cap; i++)
      for (int lane = 0; lane < lists.size(); lane++) {
        JSONArray l = lists.get(lane);
        if (l == null || i >= l.length()) continue;
        JSONObject m = l.optJSONObject(i);
        if (m == null || m.optString("name").isEmpty()) continue;
        Ident id = new Ident(m);
        Slot hit = null;
        if (!id.key.isEmpty()) {
          List<Slot> slots = byKey.get(id.key);
          if (slots != null)
            for (Slot s : slots)
              if (id.same(s.id)) {
                hit = s;
                break;
              }
        }
        try {
          if (hit != null) {
            fillEmpty(hit.obj, m);
            hit.obj.put("agg.count", hit.obj.optInt("agg.count", 1) + 1);
            continue;
          }
          JSONObject c = copy(m);
          c.put("agg.source", source(m));
          c.put("agg.count", 1);
          if (mix != null) {
            c.put("agg.lane", lane);
            if (mix.band(c) == 0) c.put("agg.finished", true);
          }
          out.add(c);
          if (!id.key.isEmpty()) {
            List<Slot> slots = byKey.get(id.key);
            if (slots == null) {
              slots = new ArrayList<>(1);
              byKey.put(id.key, slots);
            }
            slots.add(new Slot(id, c));
          }
        } catch (JSONException ignored) {
        }
      }
    if (mix != null) out = arrange(out, mix);
    JSONArray r = new JSONArray();
    for (int i = 0; i < out.size() && i < limit; i++) r.put(out.get(i));
    return r;
  }

  static List<JSONObject> arrange(List<JSONObject> items, Mix mix) {
    List<JSONObject> out = new ArrayList<>();
    if (items == null) return out;
    for (int band = 2; band >= 0; band--) {
      Map<Integer, List<JSONObject>> lanes = new TreeMap<>();
      for (JSONObject m : items) {
        if (m == null || mix.band(m) != band) continue;
        int lane = m.optInt("agg.lane", 0);
        List<JSONObject> laneItems = lanes.get(lane);
        if (laneItems == null) {
          laneItems = new ArrayList<>();
          lanes.put(lane, laneItems);
        }
        laneItems.add(m);
      }
      if (mix.fresh)
        for (List<JSONObject> laneItems : lanes.values())
          laneItems.sort((a, b) -> Long.compare(timeOf(b), timeOf(a)));
      int max = 0;
      for (List<JSONObject> laneItems : lanes.values()) max = Math.max(max, laneItems.size());
      for (int i = 0; i < max; i++)
        for (List<JSONObject> laneItems : lanes.values())
          if (i < laneItems.size()) out.add(laneItems.get(i));
    }
    return out;
  }

  static JSONArray resume(JSONArray emby, JSONArray local) {
    JSONArray out = new JSONArray();
    Map<String, List<Ident>> byKey = new HashMap<>();
    Map<String, Boolean> ids = new HashMap<>();
    for (JSONArray l : new JSONArray[] {emby, local})
      for (int i = 0; l != null && i < l.length(); i++) {
        JSONObject m = l.optJSONObject(i);
        if (m == null) continue;
        String id = m.optString("id");
        if (!id.isEmpty() && ids.containsKey(id)) continue;
        Ident ident = new Ident(m, true);
        boolean dup = false;
        if (!ident.key.isEmpty()) {
          List<Ident> slots = byKey.get(ident.key);
          if (slots != null)
            for (Ident s : slots)
              if (ident.same(s)) {
                dup = true;
                break;
              }
        }
        if (dup) continue;
        if (!id.isEmpty()) ids.put(id, Boolean.TRUE);
        if (!ident.key.isEmpty()) {
          List<Ident> slots = byKey.get(ident.key);
          if (slots == null) {
            slots = new ArrayList<>(1);
            byKey.put(ident.key, slots);
          }
          slots.add(ident);
        }
        out.put(m);
      }
    return out;
  }

  static JSONArray orderedResume(List<JSONArray> servers, JSONArray local) {
    JSONArray emby = new JSONArray();
    if (servers != null)
      for (JSONArray l : servers)
        for (int i = 0; l != null && i < l.length(); i++) emby.put(l.opt(i));
    return resume(emby, local);
  }

  static void collectShown(JSONArray items, Set<String> ids, List<Ident> idents) {
    if (items == null) return;
    for (int i = 0; i < items.length(); i++) {
      JSONObject m = items.optJSONObject(i);
      if (m == null) continue;
      String id = m.optString("id");
      if (!id.isEmpty() && ids != null) ids.add(id);
      Ident ident = new Ident(m);
      if (!ident.key.isEmpty() && idents != null) idents.add(ident);
    }
  }

  static JSONArray withoutShown(JSONArray items, Set<String> ids, List<Ident> idents) {
    JSONArray out = new JSONArray();
    if (items == null) return out;
    if (ids == null) ids = Collections.emptySet();
    if (idents == null) idents = Collections.emptyList();
    for (int i = 0; i < items.length(); i++) {
      JSONObject m = items.optJSONObject(i);
      if (m == null) continue;
      String id = m.optString("id");
      if (!id.isEmpty() && ids.contains(id)) continue;
      Ident ident = new Ident(m);
      boolean dup = false;
      if (!ident.key.isEmpty())
        for (Ident s : idents)
          if (ident.same(s)) {
            dup = true;
            break;
          }
      if (!dup) out.put(m);
    }
    return out;
  }

  static boolean done(JSONObject m, Set<String> fin) {
    if (m == null || finishedItem(m)) return true;
    if (fin == null || fin.isEmpty()) return false;
    String id = m.optString("id");
    if (!id.isEmpty() && fin.contains("id:" + id)) return true;
    String raw = key(m.optString("name"));
    if (!raw.isEmpty() && fin.contains("k:" + raw)) return true;
    String titled = key(resumeTitle(m));
    return !titled.isEmpty() && fin.contains("k:" + titled);
  }

  static JSONArray pickHomeHeroes(
      JSONArray resume,
      JSONArray emby,
      JSONArray tvbox,
      JSONArray stremio,
      boolean othersReady) {
    return pickHomeHeroes(resume, emby, tvbox, stremio, othersReady, null);
  }

  static JSONArray pickHomeHeroes(
      JSONArray resume,
      JSONArray emby,
      JSONArray tvbox,
      JSONArray stremio,
      boolean othersReady,
      Set<String> finished) {
    JSONArray out = new JSONArray();
    Set<String> ids = new HashSet<>();
    List<Ident> idents = new ArrayList<>();
    JSONObject cont = null;
    for (int i = 0; resume != null && i < resume.length(); i++) {
      JSONObject m = resume.optJSONObject(i);
      if (m == null || done(m, finished)) continue;
      if (m.optString("background").isEmpty() && m.optString("poster").isEmpty()) continue;
      cont = m;
      break;
    }
    if (cont != null) {
      JSONObject c = copy(cont);
      try {
        c.put("agg.hero", "resume");
        c.put("agg.source", source(cont));
      } catch (JSONException ignored) {
      }
      out.put(c);
      remember(c, ids, idents);
    }
    boolean haveOwn =
        hasLandscape(emby, finished)
            || hasLandscape(tvbox, finished)
            || (cont != null && (EMBY.equals(source(cont)) || TVBOX.equals(source(cont))));
    JSONArray pool;
    if (haveOwn) {
      pool = new JSONArray();
      append(pool, emby);
      append(pool, tvbox);
    } else if (othersReady) pool = stremio == null ? new JSONArray() : stremio;
    else return out;
    for (int i = 0; pool != null && i < pool.length() && out.length() < 5; i++) {
      JSONObject m = pool.optJSONObject(i);
      if (m == null || done(m, finished) || !landscape(m) || seen(m, ids, idents)) continue;
      JSONObject c = copy(m);
      try {
        c.put("agg.hero", "new");
        c.put("agg.source", source(m));
      } catch (JSONException ignored) {
      }
      out.put(c);
      remember(c, ids, idents);
    }
    return out;
  }

  static boolean hasLandscape(JSONArray items, Set<String> finished) {
    for (int i = 0; items != null && i < items.length(); i++) {
      JSONObject m = items.optJSONObject(i);
      if (m != null && !done(m, finished) && landscape(m)) return true;
    }
    return false;
  }

  static void append(JSONArray out, JSONArray items) {
    for (int i = 0; items != null && i < items.length(); i++) out.put(items.opt(i));
  }

  static void remember(JSONObject m, Set<String> ids, List<Ident> idents) {
    String id = m.optString("id");
    if (!id.isEmpty()) ids.add(id);
    Ident ident = new Ident(m);
    if (!ident.key.isEmpty()) idents.add(ident);
  }

  static boolean seen(JSONObject m, Set<String> ids, List<Ident> idents) {
    String id = m.optString("id");
    if (!id.isEmpty() && ids.contains(id)) return true;
    Ident ident = new Ident(m);
    if (ident.key.isEmpty()) return false;
    for (Ident s : idents) if (ident.same(s)) return true;
    return false;
  }

  static boolean sameHeroIds(JSONArray a, JSONArray b) {
    if (a == null || b == null) return false;
    int na = Math.min(5, a.length()), nb = Math.min(5, b.length());
    if (na != nb) return false;
    for (int i = 0; i < na; i++) {
      JSONObject x = a.optJSONObject(i), y = b.optJSONObject(i);
      String ix = x == null ? "" : x.optString("id"), iy = y == null ? "" : y.optString("id");
      if (!ix.equals(iy)) return false;
    }
    return true;
  }

  static String heroKicker(JSONObject m) {
    if (m == null) return "今日推荐";
    return com.guocheng.mediapocket.aggregate.AggregateRules.heroKicker(
        m.optString("agg.hero"),
        m.optString("agg.source"),
        m.has("emby.server"),
        m.has("fusion.site"));
  }

  static int waitMs(long deadlineNs, long nowNs, int capMs) {
    return com.guocheng.mediapocket.aggregate.AggregateRules.waitMs(deadlineNs, nowNs, capMs);
  }

  static int latestCount(JSONObject data) {
    if (data == null) return 0;
    JSONArray latest = data.optJSONArray("latest");
    if (latest == null) return 0;
    int n = 0;
    for (int i = 0; i < latest.length(); i++) {
      JSONArray lib = latest.optJSONArray(i);
      if (lib != null) n += lib.length();
    }
    return n;
  }

  static boolean weakerEmbyLatest(JSONObject cached, JSONObject incoming) {
    return com.guocheng.mediapocket.aggregate.AggregateRules.weakerLatest(
        latestCount(cached), latestCount(incoming));
  }

  static final class EmbyKeep {
    final boolean writeCache, keepRows;

    EmbyKeep(boolean writeCache, boolean keepRows) {
      this.writeCache = writeCache;
      this.keepRows = keepRows;
    }
  }

  static EmbyKeep embyKeep(JSONObject cached, JSONObject incoming, boolean failed) {
    boolean[] plan =
        com.guocheng.mediapocket.aggregate.AggregateRules.embyKeep(
            latestCount(cached), latestCount(incoming), failed);
    return new EmbyKeep(plan[0], plan[1]);
  }

  static boolean stale(long savedAt, long now) {
    return com.guocheng.mediapocket.aggregate.AggregateRules.stale(savedAt, now);
  }
}
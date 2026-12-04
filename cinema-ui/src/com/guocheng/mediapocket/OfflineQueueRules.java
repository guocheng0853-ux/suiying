package com.guocheng.mediapocket;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * 离线下载入队门面。可移植子集在 {@link com.guocheng.mediapocket.offlinequeue.OfflineQueueRules}；
 * JSONObject 片源键、索引、FIFO 与 rememberLine 仍留 Java。
 */
final class OfflineQueueRules {
  private OfflineQueueRules() {}

  static final String TRANSCODE =
      com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.TRANSCODE;
  static final String DONE = com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.DONE;
  static final String QUEUED = com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.QUEUED;
  static final String PAUSED = com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.PAUSED;
  static final String IN_BATCH =
      com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.IN_BATCH;
  static final String LOOPBACK =
      com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.LOOPBACK;

  static String duplicate(String status) {
    return com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.duplicate(status);
  }

  static String embyKey(String server, String item) {
    return com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.embyKey(server, item);
  }

  static String fusionKey(String config, String site, String flag, String value) {
    return com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.fusionKey(
        config, site, flag, value);
  }

  static String urlKey(String url) {
    return com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.urlKey(url);
  }

  /** 一条下载记录对应的片源。同一集不管链接是否换过，键都一样。 */
  static String keyOf(JSONObject rec) {
    if (rec == null) return "";
    JSONObject src = rec.optJSONObject("src");
    String kind = "", server = "", item = "", config = "", site = "", flag = "", value = "", url = "";
    if (src != null) {
      kind = src.optString("kind");
      server = src.optString("server");
      item = src.optString("item");
      config = src.optString("config");
      site = src.optString("site");
      flag = src.optString("flag");
      value = src.optString("value");
      url = src.optString("url");
    } else {
      url = rec.optString("url");
    }
    return com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.keyOf(
        kind, server, item, config, site, flag, value, url);
  }

  /** 同一片源有多条记录时，留下更该拦住再次入队的状态。 */
  static Map<String, String> index(JSONArray all) {
    Map<String, String> out = new LinkedHashMap<>();
    if (all == null) return out;
    for (int i = 0; i < all.length(); i++) {
      JSONObject o = all.optJSONObject(i);
      if (o == null) continue;
      String key = keyOf(o);
      if (key.isEmpty()) continue;
      String st = o.optString("status");
      String prev = out.get(key);
      if (prev == null
          || com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.rank(st)
              > com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.rank(prev))
        out.put(key, st);
    }
    return out;
  }

  static int rank(String status) {
    return com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.rank(status);
  }

  static final class Item {
    final String key, name, url;
    final boolean transcodeOnly;

    Item(String key, String name, String url, boolean transcodeOnly) {
      this.key = key == null ? "" : key;
      this.name = name == null ? "" : name;
      this.url = url;
      this.transcodeOnly = transcodeOnly;
    }
  }

  static final class Row {
    final String key, name, reason;
    final boolean enqueue;

    Row(String key, String name, boolean enqueue, String reason) {
      this.key = key;
      this.name = name;
      this.enqueue = enqueue;
      this.reason = reason;
    }
  }

  static List<Row> plan(List<Item> items, Map<String, String> existing) {
    ArrayList<Row> out = new ArrayList<>();
    if (items == null) return out;
    ArrayList<Item> use = new ArrayList<>();
    for (Item it : items) if (it != null) use.add(it);
    if (use.isEmpty()) return out;
    int n = use.size();
    String[] keys = new String[n], names = new String[n], urls = new String[n];
    boolean[] tc = new boolean[n];
    for (int i = 0; i < n; i++) {
      Item it = use.get(i);
      keys[i] = it.key;
      names[i] = it.name;
      urls[i] = it.url;
      tc[i] = it.transcodeOnly;
    }
    String[] ek = null, es = null;
    if (existing != null && !existing.isEmpty()) {
      ek = new String[existing.size()];
      es = new String[existing.size()];
      int w = 0;
      for (Map.Entry<String, String> e : existing.entrySet()) {
        ek[w] = e.getKey();
        es[w++] = e.getValue();
      }
    }
    String[] flat =
        com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.plan(
            keys, names, urls, tc, ek, es);
    for (int i = 0; i + 3 < flat.length; i += 4) {
      String reason = flat[i + 3];
      out.add(
          new Row(
              flat[i], flat[i + 1], "1".equals(flat[i + 2]), reason.isEmpty() ? null : reason));
    }
    return out;
  }

  static String earlyRefuse(String raw) {
    return com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.earlyRefuse(raw);
  }

  static String playerBlock(
      String url, boolean infoHash, boolean emby, boolean knowDirect, boolean direct, boolean refetch) {
    return com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.playerBlock(
        url, infoHash, emby, knowDirect, direct, refetch);
  }

  static boolean loopback(String url) {
    return com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.loopback(url);
  }

  static JSONArray prependFifo(JSONArray existing, List<JSONObject> batchInOrder)
      throws JSONException {
    JSONArray next = new JSONArray();
    if (batchInOrder != null)
      for (int i = batchInOrder.size() - 1; i >= 0; i--) {
        JSONObject rec = batchInOrder.get(i);
        if (rec != null) next.put(rec);
      }
    if (existing != null) for (int i = 0; i < existing.length(); i++) next.put(existing.opt(i));
    return next;
  }

  static List<String> downloadOrder(JSONArray all) {
    ArrayList<String> out = new ArrayList<>();
    if (all == null) return out;
    for (int i = all.length() - 1; i >= 0; i--) {
      JSONObject o = all.optJSONObject(i);
      if (o != null && "queued".equals(o.optString("status"))) out.add(o.optString("name"));
    }
    return out;
  }

  static String dialogBlock(String status, String earlyUrl, boolean transcodeOnly) {
    return com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.dialogBlock(
        status, earlyUrl, transcodeOnly);
  }

  static final class Scope {
    final int[] enqueue;
    final List<String> skips;

    Scope(int[] enqueue, List<String> skips) {
      this.enqueue = enqueue;
      this.skips = skips;
    }
  }

  static Scope scope(String[] block, int[] indexes) {
    int[] enqueue =
        com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.scopeEnqueue(block, indexes);
    String[] skipArr =
        com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.scopeSkips(block, indexes);
    ArrayList<String> skips = new ArrayList<>();
    if (skipArr != null) Collections.addAll(skips, skipArr);
    return new Scope(enqueue, skips);
  }

  static int accept(boolean cancelled, String skip) {
    return com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.accept(cancelled, skip);
  }

  static int[] allowed(String[] block, int[] indexes) {
    return com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.allowed(block, indexes);
  }

  static boolean selectable(String[] block, int i) {
    return com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.selectable(block, i);
  }

  static boolean requestNotifyNow(boolean player) {
    return com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.requestNotifyNow(player);
  }

  static boolean deferNotify(boolean player, boolean asked, boolean granted) {
    return com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.deferNotify(
        player, asked, granted);
  }

  static boolean requestNotifyOnResume(
      boolean player, boolean deferred, boolean asked, boolean granted) {
    return com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.requestNotifyOnResume(
        player, deferred, asked, granted);
  }

  static String redact(String text) {
    return com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.redact(text);
  }

  static String summary(int enqueued, List<String> skipReasons) {
    if (skipReasons == null || skipReasons.isEmpty())
      return com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.summary(enqueued, null);
    return com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.summary(
        enqueued, skipReasons.toArray(new String[0]));
  }

  static int[] tail(int current, int size) {
    return com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.tail(current, size);
  }

  static int resumeIndex(
      String[] ids, boolean[] played, boolean[] started, String preferred) {
    return com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.resumeIndex(
        ids, played, started, preferred);
  }

  static int lastTrue(boolean[] flags) {
    return com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.lastTrue(flags);
  }

  static String nz(String s) {
    return com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.nz(s);
  }

  static JSONObject downloadSource(JSONObject stream, JSONObject meta, String watch) {
    try {
      if (stream != null && !stream.optString("emby.item").isEmpty())
        return new JSONObject()
            .put("kind", "emby")
            .put("server", stream.optString("emby.server"))
            .put("item", stream.optString("emby.item"));
      JSONObject playing = playingFusion(stream, meta);
      if (playing != null) return playing;
      JSONObject video = fusionVideo(meta, watch);
      if (video == null || meta == null)
        return stream != null && !stream.optString("url").isEmpty()
            ? urlSource(stream.optString("url"))
            : null;
      return new JSONObject()
          .put("kind", "fusion")
          .put("config", meta.optString("fusion.config"))
          .put("site", meta.optString("fusion.site"))
          .put("flag", video.optString("fusion.flag"))
          .put("value", video.optString("fusion.value"));
    } catch (JSONException e) {
      return null;
    }
  }

  static JSONObject playingFusion(JSONObject stream, JSONObject meta) throws JSONException {
    JSONObject line = lineOf(stream);
    if (line == null) line = lineOf(meta);
    if (line == null) return null;
    String config = line.optString("fusion.config"), site = line.optString("fusion.site");
    if (config.isEmpty() && meta != null) config = meta.optString("fusion.config");
    if (site.isEmpty() && meta != null) site = meta.optString("fusion.site");
    if (config.isEmpty() || site.isEmpty()) return null;
    return new JSONObject()
        .put("kind", "fusion")
        .put("config", config)
        .put("site", site)
        .put("flag", line.optString("fusion.flag"))
        .put("value", line.optString("fusion.value"));
  }

  static JSONObject lineOf(JSONObject o) {
    if (o == null
        || o.optString("fusion.flag").isEmpty()
        || o.optString("fusion.value").isEmpty()) return null;
    return o;
  }

  static JSONObject fusionVideo(JSONObject meta, String watch) {
    JSONArray videos = meta == null ? null : meta.optJSONArray("videos");
    if (videos == null || watch == null || watch.isEmpty()) return null;
    for (int i = 0; i < videos.length(); i++) {
      JSONObject v = videos.optJSONObject(i);
      if (v != null
          && watch.equals(v.optString("id"))
          && !v.optString("fusion.value").isEmpty()) return v;
    }
    return null;
  }

  static JSONObject urlSource(String url) {
    try {
      return new JSONObject().put("kind", "url").put("url", url == null ? "" : url);
    } catch (JSONException e) {
      return new JSONObject();
    }
  }

  static void rememberLine(
      JSONObject stream,
      JSONObject meta,
      String config,
      String site,
      String flag,
      String value) {
    try {
      String f = flag == null ? "" : flag, v = value == null ? "" : value;
      if (f.isEmpty() || v.isEmpty()) return;
      String c = config == null ? "" : config, s = site == null ? "" : site;
      if (stream != null) {
        if (!c.isEmpty()) stream.put("fusion.config", c);
        if (!s.isEmpty()) stream.put("fusion.site", s);
        stream.put("fusion.flag", f).put("fusion.value", v);
      }
      if (meta != null) {
        if (!c.isEmpty()) meta.put("fusion.config", c);
        if (!s.isEmpty()) meta.put("fusion.site", s);
        meta.put("fusion.flag", f).put("fusion.value", v);
      }
    } catch (JSONException ignored) {
    }
  }
}
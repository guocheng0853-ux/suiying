package com.guocheng.mediapocket.offlinequeue;

import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * OfflineQueueRules bridgeable subset. JSONObject keyOf/index/prepend/downloadSource stay in app;
 * Item/Row flattened; OfflineRules.refuse / magnet checks inlined.
 */
public final class OfflineQueueRules {
  private OfflineQueueRules() {}

  public static final String TRANSCODE = "这个片源服务器只允许转码播放，无法下载原文件";
  public static final String DONE = "这一集已经下载完成";
  public static final String QUEUED = "这一集已在下载队列里";
  public static final String PAUSED = "这一集已暂停，可在「我的 → 离线下载」里继续";
  public static final String IN_BATCH = "本批已经包含这一集";
  public static final String LOOPBACK = "这个地址只在播放时临时有效，无法下载";

  public static String duplicate(String status) {
    if (status == null) return null;
    switch (status) {
      case "done":
        return DONE;
      case "queued":
      case "running":
        return QUEUED;
      case "paused":
        return PAUSED;
      default:
        return null;
    }
  }

  public static String embyKey(String server, String item) {
    return "emby\n" + nz(server) + "\n" + nz(item);
  }

  public static String fusionKey(String config, String site, String flag, String value) {
    return "fusion\n" + nz(config) + "\n" + nz(site) + "\n" + nz(flag) + "\n" + nz(value);
  }

  public static String urlKey(String url) {
    return "url\n" + nz(url);
  }

  public static String keyOf(
      String kind, String server, String item, String config, String site, String flag, String value, String url) {
    if (kind != null) {
      if ("emby".equals(kind)) return embyKey(server, item);
      if ("fusion".equals(kind)) return fusionKey(config, site, flag, value);
      if ("url".equals(kind)) return urlKey(url);
    }
    return url == null || url.isEmpty() ? "" : urlKey(url);
  }

  public static int rank(String status) {
    if ("done".equals(status)) return 4;
    if ("running".equals(status)) return 3;
    if ("queued".equals(status) || "paused".equals(status)) return 2;
    return 0;
  }

  /** Flat plan: keys/names/urls/transcode parallel; returns flat rows key,name,enqueue(0|1),reason. */
  public static String[] plan(
      String[] keys, String[] names, String[] urls, boolean[] transcodeOnly, String[] existingKeys, String[] existingStatus) {
    Map<String, String> existing = new LinkedHashMap<>();
    if (existingKeys != null && existingStatus != null) {
      int n = Math.min(existingKeys.length, existingStatus.length);
      for (int i = 0; i < n; i++) {
        String k = existingKeys[i];
        if (k == null || k.isEmpty()) continue;
        String st = existingStatus[i];
        String prev = existing.get(k);
        if (prev == null || rank(st) > rank(prev)) existing.put(k, st);
      }
    }
    ArrayList<String> out = new ArrayList<>();
    HashSet<String> taken = new HashSet<>();
    if (keys == null) return new String[0];
    for (int i = 0; i < keys.length; i++) {
      String key = keys[i] == null ? "" : keys[i];
      String name = names != null && i < names.length && names[i] != null ? names[i] : "";
      String url = urls != null && i < urls.length ? urls[i] : null;
      boolean tc = transcodeOnly != null && i < transcodeOnly.length && transcodeOnly[i];
      if (key.isEmpty()) {
        row(out, "", name, false, "没有可识别的片源");
        continue;
      }
      String dup = duplicate(existing.get(key));
      if (dup != null) {
        row(out, key, name, false, dup);
        continue;
      }
      if (tc) {
        row(out, key, name, false, TRANSCODE);
        continue;
      }
      String early = earlyRefuse(url);
      if (early != null) {
        row(out, key, name, false, early);
        continue;
      }
      if (!taken.add(key)) {
        row(out, key, name, false, IN_BATCH);
        continue;
      }
      row(out, key, name, true, null);
    }
    return out.toArray(new String[0]);
  }

  private static void row(ArrayList<String> out, String key, String name, boolean enqueue, String reason) {
    out.add(key);
    out.add(name);
    out.add(enqueue ? "1" : "0");
    out.add(reason == null ? "" : reason);
  }

  public static String earlyRefuse(String raw) {
    if (raw == null) return null;
    String trim = raw.trim();
    if (trim.isEmpty()) return null;
    if (isMagnet(trim)) return refuse(null);
    String low = trim.toLowerCase(Locale.ROOT);
    if (low.startsWith("http://") || low.startsWith("https://")) return refuse(trim);
    return null;
  }

  public static String playerBlock(
      String url, boolean infoHash, boolean emby, boolean knowDirect, boolean direct, boolean refetch) {
    if (infoHash) return refuse(null);
    if (emby && knowDirect && !direct) return TRANSCODE;
    boolean empty = url == null || url.trim().isEmpty();
    if (empty) return refetch ? null : refuse(null);
    if (loopback(url)) return refetch ? null : LOOPBACK;
    return refuse(url);
  }

  public static boolean loopback(String url) {
    if (url == null) return false;
    String low = url.trim().toLowerCase(Locale.ROOT);
    return low.startsWith("http://127.0.0.1")
        || low.startsWith("http://localhost")
        || low.startsWith("https://127.0.0.1")
        || low.startsWith("https://localhost");
  }

  public static String dialogBlock(String status, String earlyUrl, boolean transcodeOnly) {
    String dup = duplicate(status);
    if (dup != null) return dup;
    if (transcodeOnly) return TRANSCODE;
    return earlyRefuse(earlyUrl);
  }

  public static int accept(boolean cancelled, String skip) {
    if (cancelled) return -1;
    return skip == null ? 1 : 0;
  }

  public static int[] allowed(String[] block, int[] indexes) {
    if (indexes == null || indexes.length == 0) return new int[0];
    int n = 0;
    for (int i : indexes) if (selectable(block, i)) n++;
    int[] out = new int[n];
    int w = 0;
    for (int i : indexes) if (selectable(block, i)) out[w++] = i;
    return out;
  }

  public static boolean selectable(String block[], int i) {
    return block != null && i >= 0 && i < block.length && block[i] == null;
  }

  public static int[] scopeEnqueue(String[] block, int[] indexes) {
    ArrayList<Integer> keep = new ArrayList<>();
    if (indexes != null)
      for (int i : indexes) if (selectable(block, i)) keep.add(i);
    int[] out = new int[keep.size()];
    for (int n = 0; n < out.length; n++) out[n] = keep.get(n);
    return out;
  }

  public static String[] scopeSkips(String[] block, int[] indexes) {
    ArrayList<String> skips = new ArrayList<>();
    if (indexes != null)
      for (int i : indexes)
        if (!selectable(block, i) && block != null && i >= 0 && i < block.length && block[i] != null)
          skips.add(block[i]);
    return skips.toArray(new String[0]);
  }

  public static boolean requestNotifyNow(boolean player) {
    return !player;
  }

  public static boolean deferNotify(boolean player, boolean asked, boolean granted) {
    return player && !asked && !granted;
  }

  public static boolean requestNotifyOnResume(
      boolean player, boolean deferred, boolean asked, boolean granted) {
    return !player && deferred && !asked && !granted;
  }

  public static String redact(String text) {
    if (text == null || text.isEmpty()) return text == null ? "" : text;
    StringBuilder out = new StringBuilder();
    int i = 0;
    while (i < text.length()) {
      int at = findProtocol(text, i);
      if (at < 0) {
        out.append(text.substring(i));
        break;
      }
      out.append(text, i, at);
      int end = scanUrl(text, at);
      out.append(hostOf(text.substring(at, end)));
      i = end;
    }
    return redactMagnets(out.toString());
  }

  public static int findProtocol(String text, int from) {
    for (int i = Math.max(0, from); i < text.length(); i++) {
      if (i > 0 && asciiWord(text.charAt(i - 1))) continue;
      if (region(text, i, "https://")
          || region(text, i, "http://")
          || region(text, i, "rtsp://")
          || region(text, i, "rtmp://")) return i;
    }
    return -1;
  }

  public static int scanUrl(String text, int at) {
    int end = at;
    while (end < text.length() && !urlStop(text.charAt(end))) end++;
    while (end > at && urlTrail(text.charAt(end - 1))) end--;
    return end;
  }

  public static String redactMagnets(String text) {
    String key = "magnet:?";
    StringBuilder out = new StringBuilder();
    int i = 0;
    while (i < text.length()) {
      int at = indexOfIgnore(text, key, i);
      if (at < 0) {
        out.append(text.substring(i));
        break;
      }
      if (at > 0 && asciiWord(text.charAt(at - 1))) {
        out.append(text, i, at + 1);
        i = at + 1;
        continue;
      }
      out.append(text, i, at);
      int end = at + key.length();
      while (end < text.length() && !urlStop(text.charAt(end))) end++;
      while (end > at && urlTrail(text.charAt(end - 1))) end--;
      out.append("磁力");
      i = end;
    }
    return out.toString();
  }

  public static int indexOfIgnore(String text, String key, int from) {
    for (int i = Math.max(0, from); i + key.length() <= text.length(); i++)
      if (text.regionMatches(true, i, key, 0, key.length())) return i;
    return -1;
  }

  public static boolean region(String text, int i, String p) {
    return i + p.length() <= text.length() && text.regionMatches(true, i, p, 0, p.length());
  }

  public static boolean asciiWord(char c) {
    return c >= '0' && c <= '9' || c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z';
  }

  public static boolean urlTrail(char c) {
    return c == '.' || c == ',' || c == ';' || c == ':';
  }

  public static boolean urlStop(char c) {
    if (Character.isWhitespace(c)) return true;
    switch (c) {
      case '"':
      case '\'':
      case '<':
      case '>':
      case '(':
      case ')':
      case '[':
      case ']':
      case '{':
      case '}':
      case '（':
      case '）':
      case '【':
      case '】':
      case '「':
      case '」':
      case '，':
      case '。':
      case '、':
      case '；':
      case '：':
        return true;
      default:
        return false;
    }
  }

  public static String hostOf(String url) {
    try {
      String h = new URL(url).getHost();
      return h == null || h.isEmpty() ? "服务器" : h;
    } catch (Exception e) {
      return "服务器";
    }
  }

  public static String summary(int enqueued, String[] skipReasons) {
    LinkedHashMap<String, Integer> counts = new LinkedHashMap<>();
    int skip = 0;
    if (skipReasons != null)
      for (String reason : skipReasons) {
        skip++;
        String key = redact(reason == null || reason.isEmpty() ? "未加入" : reason);
        Integer n = counts.get(key);
        counts.put(key, n == null ? 1 : n + 1);
      }
    StringBuilder b = new StringBuilder();
    b.append("已加入 ").append(Math.max(0, enqueued)).append(" 集");
    if (skip > 0) {
      b.append("，跳过 ").append(skip).append(" 集");
      for (Map.Entry<String, Integer> e : counts.entrySet())
        b.append('\n').append(e.getKey()).append(" · ").append(e.getValue()).append(" 集");
    }
    return b.toString();
  }

  public static int[] tail(int current, int size) {
    if (size <= 0) return new int[0];
    int at = current < 0 ? 0 : Math.min(current, size - 1);
    int[] out = new int[size - at];
    for (int i = 0; i < out.length; i++) out[i] = at + i;
    return out;
  }

  public static int resumeIndex(String[] ids, boolean[] played, boolean[] started, String preferred) {
    int n = ids == null ? 0 : ids.length;
    if (n == 0) return 0;
    if (preferred != null && !preferred.isEmpty())
      for (int i = 0; i < n; i++) if (preferred.equals(ids[i])) return i;
    if (started != null)
      for (int i = 0; i < n && i < started.length; i++) if (started[i]) return i;
    if (played != null)
      for (int i = 0; i < n && i < played.length; i++) if (!played[i]) return i;
    return 0;
  }

  public static int lastTrue(boolean[] flags) {
    int at = 0;
    if (flags == null) return 0;
    for (int i = 0; i < flags.length; i++) if (flags[i]) at = i;
    return at;
  }

  public static String nz(String s) {
    return s == null ? "" : s;
  }

  private static boolean isMagnet(String trim) {
    return trim.regionMatches(true, 0, "magnet:", 0, 7);
  }

  /** Inlined OfflineRules.refuse. */
  private static String refuse(String url) {
    if (url == null || url.trim().isEmpty()) return "这个片源是磁力 / 种子，暂不支持下载";
    String low = url.trim().toLowerCase(Locale.ROOT);
    if (low.startsWith("magnet:")) return "这个片源是磁力 / 种子，暂不支持下载";
    if (!(low.startsWith("http://") || low.startsWith("https://")))
      return "这个片源不是普通网络地址，无法下载";
    String path = path(low);
    if (path.endsWith(".m3u8")
        || path.endsWith(".m3u")
        || low.contains(".m3u8?")
        || low.contains("/master.m3u8")
        || low.contains("type=m3u8")) return "这个片源是分段流（m3u8），暂不支持下载";
    if (path.endsWith(".mpd")) return "这个片源是 DASH 分段流，暂不支持下载";
    return null;
  }

  private static String path(String url) {
    String s = url;
    int q = s.indexOf('?');
    if (q >= 0) s = s.substring(0, q);
    int h = s.indexOf('#');
    if (h >= 0) s = s.substring(0, h);
    return s;
  }
}

package com.guocheng.mediapocket;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.json.JSONArray;
import org.json.JSONObject;

/** 射手与 OpenSubtitles 的查询、结果解析和落盘文件名。密钥只由调用方传入。 */
final class OnlineSubtitleRules {
  static final String ASSRT = com.guocheng.mediapocket.onlinesubtitle.OnlineSubtitleRules.ASSRT;
  static final String ASSRT_DETAIL =
      com.guocheng.mediapocket.onlinesubtitle.OnlineSubtitleRules.ASSRT_DETAIL;
  static final String OPEN = com.guocheng.mediapocket.onlinesubtitle.OnlineSubtitleRules.OPEN;
  static final String OPEN_DOWNLOAD =
      com.guocheng.mediapocket.onlinesubtitle.OnlineSubtitleRules.OPEN_DOWNLOAD;
  static final String XUNLEI = com.guocheng.mediapocket.onlinesubtitle.OnlineSubtitleRules.XUNLEI;
  static final String UA = com.guocheng.mediapocket.onlinesubtitle.OnlineSubtitleRules.UA;

  private OnlineSubtitleRules() {}

  static boolean assrtReady(String token) {
    return com.guocheng.mediapocket.onlinesubtitle.OnlineSubtitleRules.assrtReady(token);
  }

  static boolean openReady(String key) {
    return com.guocheng.mediapocket.onlinesubtitle.OnlineSubtitleRules.openReady(key);
  }

  static String missing(String assrt, String open) {
    return com.guocheng.mediapocket.onlinesubtitle.OnlineSubtitleRules.missing(assrt, open);
  }

  static String assrtSearch(String token, String query) {
    return com.guocheng.mediapocket.onlinesubtitle.OnlineSubtitleRules.assrtSearch(token, query);
  }

  static String assrtDetail(String token, long id) {
    return com.guocheng.mediapocket.onlinesubtitle.OnlineSubtitleRules.assrtDetail(token, id);
  }

  static String openSearch(String query) {
    return com.guocheng.mediapocket.onlinesubtitle.OnlineSubtitleRules.openSearch(query);
  }

  static String xunleiSearch(String name) {
    return com.guocheng.mediapocket.onlinesubtitle.OnlineSubtitleRules.xunleiSearch(name);
  }

  static String joinLangs(JSONArray a, String sep) {
    if (a == null) return "";
    String[] parts = new String[a.length()];
    for (int i = 0; i < a.length(); i++) parts[i] = a.optString(i);
    return com.guocheng.mediapocket.onlinesubtitle.OnlineSubtitleRules.joinLangs(parts, sep);
  }

  static List<Hit> xunlei(JSONObject json) {
    ArrayList<Hit> out = new ArrayList<>();
    if (json == null) return out;
    if (json.optInt("code", -1) != 0 || !"ok".equals(json.optString("result"))) return out;
    JSONArray data = json.optJSONArray("data");
    if (data == null) return out;
    for (int i = 0; i < data.length() && out.size() < 30; i++) {
      JSONObject d = data.optJSONObject(i);
      if (d == null) continue;
      String url =
          com.guocheng.mediapocket.onlinesubtitlehit.OnlineSubtitleHitRules.httpUrlOrEmpty(
              d.optString("url"));
      if (url.isEmpty()) continue;
      String simple = d.optString("simple_name", "");
      String name = simple.isEmpty() ? d.optString("name", "字幕") : simple;
      String langs = joinLangs(d.optJSONArray("languages"), "+");
      if (simple.isEmpty() && !langs.isEmpty()) name = langs + " · " + name;
      out.add(new Hit("xunlei", name, 0, 0, url));
    }
    return out;
  }

  static String enc(String raw) {
    return com.guocheng.mediapocket.onlinesubtitle.OnlineSubtitleRules.enc(raw);
  }

  static final class Hit {
    final String source, name, url;
    final long id, fileId;

    Hit(String source, String name, long id, long fileId, String url) {
      this.source = source;
      this.name = name == null ? source : name;
      this.id = id;
      this.fileId = fileId;
      this.url = url == null ? "" : url;
    }

    String label() {
      return com.guocheng.mediapocket.onlinesubtitlehit.OnlineSubtitleHitRules.hitLabel(
          source, name);
    }
  }

  static List<Hit> assrt(JSONObject json) {
    ArrayList<Hit> out = new ArrayList<>();
    if (json == null) return out;
    if (json.optInt("status", 0) != 0) {
      String fault =
          com.guocheng.mediapocket.onlinesubtitlehit.OnlineSubtitleHitRules.assrtStatusFault(
              json.optInt("status", 0), json.optString("msg", ""));
      if (!fault.isEmpty()) throw new IllegalArgumentException(fault);
      return out;
    }
    JSONObject sub = json.optJSONObject("sub");
    JSONArray subs = sub == null ? null : sub.optJSONArray("subs");
    if (subs == null) return out;
    for (int i = 0; i < subs.length() && out.size() < 30; i++) {
      JSONObject s = subs.optJSONObject(i);
      if (s == null) continue;
      long id = s.optLong("id");
      if (id <= 0) continue;
      JSONObject lang = s.optJSONObject("lang");
      String desc = lang == null ? "" : lang.optString("desc");
      String name = s.optString("native_name", s.optString("videoname", "字幕"));
      if (!desc.isEmpty()) name = desc + " · " + name;
      out.add(new Hit("assrt", name, id, 0, ""));
    }
    return out;
  }

  static String assrtFile(JSONObject json) {
    if (json == null || json.optInt("status", 0) != 0) return "";
    JSONObject sub = json.optJSONObject("sub");
    JSONArray subs = sub == null ? null : sub.optJSONArray("subs");
    if (subs == null) return "";
    for (int i = 0; i < subs.length(); i++) {
      JSONObject s = subs.optJSONObject(i);
      if (s == null) continue;
      JSONArray files = s.optJSONArray("filelist");
      if (files == null) continue;
      for (int j = 0; j < files.length(); j++) {
        JSONObject f = files.optJSONObject(j);
        if (f == null) continue;
        String url =
            com.guocheng.mediapocket.onlinesubtitlehit.OnlineSubtitleHitRules.httpUrlOrEmpty(
                f.optString("url"));
        if (!url.isEmpty()) return url;
      }
    }
    return "";
  }

  static List<Hit> opensubtitles(JSONObject json) {
    ArrayList<Hit> out = new ArrayList<>();
    if (json == null) return out;
    JSONArray data = json.optJSONArray("data");
    if (data == null) {
      String m = json.optString("message", "");
      if (com.guocheng.mediapocket.onlinesubtitlehit.OnlineSubtitleHitRules.shouldThrowOsMessage(m))
        throw new IllegalArgumentException(osMessage(m));
      return out;
    }
    for (int i = 0; i < data.length() && out.size() < 30; i++) {
      JSONObject row = data.optJSONObject(i);
      if (row == null) continue;
      JSONObject attr = row.optJSONObject("attributes");
      if (attr == null) continue;
      JSONArray files = attr.optJSONArray("files");
      JSONObject file = files == null || files.length() == 0 ? null : files.optJSONObject(0);
      long fileId = file == null ? 0 : file.optLong("file_id");
      if (fileId <= 0) continue;
      String lang = attr.optString("language", "字幕");
      String release = attr.optString("release", file.optString("file_name", "字幕"));
      out.add(new Hit("opensubtitles", lang + " · " + release, row.optLong("id"), fileId, ""));
    }
    return out;
  }

  static String openLink(JSONObject json) {
    if (json == null) return "";
    return com.guocheng.mediapocket.onlinesubtitlehit.OnlineSubtitleHitRules.httpUrlOrEmpty(
        json.optString("link"));
  }

  static String folder(String title) {
    return com.guocheng.mediapocket.onlinesubtitle.OnlineSubtitleRules.folder(title);
  }

  static String file(String name) {
    return file(name, null);
  }

  static String file(String name, byte[] content) {
    return com.guocheng.mediapocket.onlinesubtitle.OnlineSubtitleRules.file(name, content);
  }

  static String extOf(byte[] b) {
    return com.guocheng.mediapocket.onlinesubtitle.OnlineSubtitleRules.extOf(b);
  }

  static byte[] unwrap(byte[] raw) throws IOException {
    if (raw == null || raw.length < 4 || raw[0] != 'P' || raw[1] != 'K') return raw;
    byte[] best = null;
    int bestScore = -1;
    try (ZipInputStream in = new ZipInputStream(new ByteArrayInputStream(raw))) {
      ZipEntry entry;
      byte[] buf = new byte[4096];
      while ((entry = in.getNextEntry()) != null) {
        if (entry.isDirectory()) continue;
        String name = entry.getName().toLowerCase(Locale.ROOT);
        int score =
            name.endsWith(".ass") || name.endsWith(".ssa")
                ? 3
                : name.endsWith(".srt") ? 2 : name.endsWith(".vtt") ? 1 : 0;
        if (score == 0) continue;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int n, total = 0;
        while ((n = in.read(buf)) != -1) {
          total += n;
          if (total > 2 * 1024 * 1024) throw new IOException("字幕文件过大");
          out.write(buf, 0, n);
        }
        if (score > bestScore) {
          bestScore = score;
          best = out.toByteArray();
        }
      }
    }
    if (best == null) throw new IOException("压缩包里没有可用字幕");
    return best;
  }

  static String osMessage(String raw) {
    return com.guocheng.mediapocket.onlinesubtitle.OnlineSubtitleRules.osMessage(raw);
  }

  static String choice(String source, long id, long fileId) {
    return com.guocheng.mediapocket.onlinesubtitle.OnlineSubtitleRules.choice(source, id, fileId);
  }
}

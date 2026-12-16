package com.guocheng.mediapocket;

import org.json.JSONArray;
import org.json.JSONObject;
import java.util.HashSet;

/**
 * 继续观看封面挑选：剧集优先系列静态海报（不依赖服务器抽帧），再退回单集剧照 / 背景。
 * 电影/视频优先横图背景，再退海报。
 */
final class HomeContinueRules {
  private HomeContinueRules() {}

  /**
   * Emby Resume 常对同一部剧回多集（如 S1E101 与 S1E1）；继续观看一行只留最先出现的那集（接口已按最近播放排序）。
   * 无 {@code emby.series} 的条目（电影等）原样保留。
   */
  static JSONArray onePerSeries(JSONArray resume) {
    JSONArray out = new JSONArray();
    if (resume == null) return out;
    HashSet<String> seen = new HashSet<>();
    for (int i = 0; i < resume.length(); i++) {
      JSONObject m = resume.optJSONObject(i);
      if (m == null) continue;
      String sid = m.optString("emby.series");
      if (!sid.isEmpty() && !seen.add(sid)) continue;
      out.put(m);
    }
    return out;
  }

  /**
   * 继续观看展示用：优先按显示片名去重（同一部剧不同 SeriesId / 缺 series 也会收成一张），再记 series id。
   */
  static JSONArray collapseContinue(JSONArray items) {
    JSONArray out = new JSONArray();
    if (items == null) return out;
    HashSet<String> series = new HashSet<>();
    HashSet<String> titles = new HashSet<>();
    for (int i = 0; i < items.length(); i++) {
      JSONObject m = items.optJSONObject(i);
      if (m == null) continue;
      String tk = titleKey(displayName(m));
      if (!tk.isEmpty() && !titles.add(tk)) continue;
      String sid = m.optString("emby.series");
      if (!sid.isEmpty() && !series.add(sid)) continue;
      out.put(m);
    }
    return out;
  }

  static String displayName(JSONObject m) {
    if (m == null) return "";
    String n = m.optString("name");
    if (!n.isEmpty()) return n;
    return m.optString("title");
  }

  static boolean isEpisode(JSONObject meta) {
    if (meta == null) return false;
    if ("Episode".equals(meta.optString("emby.type"))) return true;
    if (!meta.optString("emby.series").isEmpty()) return true;
    String id = meta.optString("id");
    return "series".equals(meta.optString("type"))
        && (!meta.optString("emby.server").isEmpty() || id.startsWith("emby:"));
  }

  /** 片名去重键：去掉「 · 第 x 集」一类后缀。 */
  static String titleKey(String name) {
    if (name == null) return "";
    String t = name.trim();
    if (t.isEmpty()) return "";
    int cut = t.indexOf('·');
    if (cut < 0) cut = t.indexOf('•');
    if (cut > 0) t = t.substring(0, cut).trim();
    return t.toLowerCase(java.util.Locale.ROOT);
  }

  /**
   * 返回 [主图, 备胎…]。剧集：系列静态图优先，再单集剧照/背景；若系列 URL 带 tag，再追加去 tag 的同地址（防 tag 过期 404）。
   */
  static String[] artChain(boolean episode, String poster, String background, String seriesPoster) {
    String p = nz(poster), bg = nz(background), series = nz(seriesPoster);
    java.util.ArrayList<String> out = new java.util.ArrayList<>();
    if (episode) {
      add(out, series);
      add(out, stripTag(series));
      add(out, p);
      add(out, bg);
    } else {
      add(out, bg.isEmpty() ? p : bg);
      add(out, p);
      add(out, bg);
      add(out, series);
      add(out, stripTag(series));
    }
    return out.toArray(new String[0]);
  }

  /** 去掉 query 里的 tag=…，保留 api_key 等其它参数。 */
  static String stripTag(String url) {
    if (url.isEmpty() || !url.contains("tag=")) return "";
    String next = url.replaceAll("([?&])tag=[^&]*&?", "$1");
    if (next.endsWith("?") || next.endsWith("&")) next = next.substring(0, next.length() - 1);
    next = next.replace("?&", "?").replace("&&", "&");
    return next.equals(url) ? "" : next;
  }

  /** 只为已核对片名的同一条目换图，不借用历史里可能指错条目的海报。 */
  static String[] sameItemFallbacks(String primary) {
    String suffix = "/Images/Primary";
    int query = primary.indexOf('?');
    String path = query < 0 ? primary : primary.substring(0, query);
    if (!path.endsWith(suffix) || !path.contains("/Items/")) return new String[0];
    String base = path.substring(0, path.length() - suffix.length()) + "/Images/";
    String params = query < 0 ? "" : primary.substring(query);
    return new String[]{base + "Backdrop" + params, base + "Thumb" + params};
  }

  private static String nz(String s) {
    return s == null ? "" : s.trim();
  }

  private static void add(java.util.ArrayList<String> out, String url) {
    if (url.isEmpty()) return;
    for (String have : out) if (have.equals(url)) return;
    out.add(url);
  }
}

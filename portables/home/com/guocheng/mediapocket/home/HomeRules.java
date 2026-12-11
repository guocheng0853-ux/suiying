package com.guocheng.mediapocket.home;

import java.util.LinkedHashSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * HomeRules bridgeable subset. JSONArray/JSONObject builders (sourceOptions, dedupeHistory, …)
 * stay in the app; fields flattened where needed.
 */
public final class HomeRules {
  private HomeRules() {}

  public static final String[] TABS = {"首页", "收藏", "搜索", "我的"};
  public static final int[] TAB_ICONS = {0, 2, 1, 4};
  public static final String EMBY_MANAGE = "action:emby";

  public static int tabIcon(int i) {
    return i >= 0 && i < TAB_ICONS.length ? TAB_ICONS[i] : 0;
  }

  public static String navAlias(String selected) {
    if (selected == null) return "首页";
    if (selected.equals("发现")) return "搜索";
    if (selected.equals("设置") || selected.equals("插件")) return "我的";
    for (String t : TABS) if (t.equals(selected)) return selected;
    return selected;
  }

  public static int tabIndex(String selected) {
    String a = navAlias(selected);
    for (int i = 0; i < TABS.length; i++) if (TABS[i].equals(a)) return i;
    return 0;
  }

  public static float progress(int positionMs, int durationMs, int runtimeMinutes) {
    if (positionMs <= 0) return 0f;
    long total =
        durationMs > 0
            ? durationMs
            : (runtimeMinutes > 0 ? runtimeMinutes * 60000L : 45L * 60000L);
    if (total <= 0) return 0f;
    float f = positionMs / (float) total;
    if (f < 0.02f) return 0.02f;
    return f > 0.98f ? 0.98f : f;
  }

  public static boolean shouldStoreDuration(int durationMs, int storedMs) {
    return durationMs >= 10000 && Math.abs(durationMs - storedMs) > 1000;
  }

  public static String cardTitle(String fusionTitle, String name, boolean hasFusionSite) {
    if (fusionTitle != null && !fusionTitle.trim().isEmpty()) return fusionTitle.trim();
    String n = name == null || name.isEmpty() ? "影片" : name;
    if (hasFusionSite) {
      int dot = n.indexOf(" · ");
      if (dot > 0) return n.substring(0, dot).trim();
    }
    String trimmed = n.replaceAll("\\s*·\\s*S\\d+\\s*E\\d+.*$", "").trim();
    return trimmed.isEmpty() ? n : trimmed;
  }

  public static String resumeLine(String base, int posMs, int durMs) {
    String b = base == null ? "" : base.trim();
    boolean generic = b.isEmpty() || b.equals("续播") || b.equals("最近观看");
    String left = "";
    if (durMs > 0 && posMs > 0 && durMs > posMs) {
      long min = (durMs - posMs + 59999L) / 60000L;
      left =
          min >= 60
              ? "剩 " + (min / 60) + " 小时" + (min % 60 > 0 ? " " + (min % 60) + " 分" : "")
              : "剩 " + min + " 分钟";
    }
    if (generic) return left.isEmpty() ? "继续播放" : left;
    return left.isEmpty() ? b : b + " · " + left;
  }

  public static String sourceHint(String id, String type) {
    String i = id == null ? "" : id, t = type == null ? "" : type;
    if (i.equals("provider:fusion")) return "合并你配置的所有来源";
    if (i.equals("provider:tvbox")) return "当前影视仓接口的站点";
    if (i.equals("provider:stremio")) return "已安装的 Stremio 插件目录";
    if (i.startsWith("provider:emby:") || t.equals("emby")) return "Emby 服务器的媒体库";
    if (i.startsWith("action:")) return "添加或管理 Emby 服务器";
    return "影视仓接口";
  }

  public static String episodeLabel(String lastEpisode) {
    if (lastEpisode == null || lastEpisode.isEmpty()) return "最近观看";
    String[] p = lastEpisode.split(":");
    if (p.length >= 3) {
      try {
        int s = Integer.parseInt(p[p.length - 2]), e = Integer.parseInt(p[p.length - 1]);
        if (s >= 0 && e >= 0) return "S" + s + "E" + e + " · 第" + e + "集";
      } catch (Exception ignored) {
      }
    }
    return "续播";
  }

  public static String numericBadge(String raw) {
    if (raw == null || raw.matches("\\d+\\.\\d+")) return "";
    Matcher m = Pattern.compile("(\\d{1,4})").matcher(raw);
    String last = "";
    while (m.find()) last = m.group(1);
    if (last.isEmpty()) return "";
    if (last.length() == 4) {
      int y = Integer.parseInt(last);
      if (y >= 1900 && y <= 2100) return "";
    }
    return last;
  }

  public static String embyServersLabel(int n) {
    return n <= 0 ? "Emby 服务器 · 未添加" : "Emby 服务器 · " + n + " 个";
  }

  public static boolean keepsHomeProvider(String optionId) {
    return optionId != null && optionId.startsWith("action:");
  }

  public static String selectedId(String provider, String sourceId) {
    if ("emby".equals(provider))
      return "provider:emby:" + (sourceId == null || sourceId.isEmpty() ? "current" : sourceId);
    if (sourceId != null
        && !sourceId.isEmpty()
        && !sourceId.equals("current")
        && ("tvbox".equals(provider) || "fusion".equals(provider))) return "source:" + sourceId;
    if ("tvbox".equals(provider)) return "provider:tvbox";
    if ("fusion".equals(provider)) return "provider:fusion";
    return "provider:stremio";
  }

  public static String labelFor(String id) {
    if (id == null) return "片源";
    if (id.startsWith("provider:emby:")) return "Emby";
    if (id.equals("provider:stremio")) return "Stremio 目录";
    if (id.equals("provider:tvbox") || id.startsWith("source:")) return "影视仓";
    if (id.equals("provider:fusion")) return "聚合（全部来源）";
    return "片源";
  }

  public static String[] apply(String optionId) {
    if (optionId == null || optionId.isEmpty()) return new String[] {"stremio", "current"};
    if (keepsHomeProvider(optionId)) return null;
    if (optionId.startsWith("provider:emby:")) {
      String id = optionId.substring("provider:emby:".length());
      return new String[] {"emby", id.isEmpty() ? "current" : id};
    }
    if (optionId.startsWith("provider:")) {
      String p = optionId.substring(9);
      if (!p.equals("stremio") && !p.equals("tvbox") && !p.equals("fusion")) p = "stremio";
      return new String[] {p, "current"};
    }
    if (optionId.startsWith("source:")) return new String[] {"tvbox", optionId.substring(7)};
    return new String[] {"stremio", "current"};
  }

  public static boolean keepOnResume(boolean homeVisible, int childCount) {
    return homeVisible && childCount > 0;
  }

  public static boolean keepOnResume2(boolean homeVisible, boolean detailVisible, int childCount) {
    return (homeVisible || detailVisible) && childCount > 0;
  }

  public static boolean sectionShown(String hidden, String key) {
    if (key == null || key.isEmpty() || hidden == null || hidden.isEmpty()) return true;
    for (String part : hidden.split(",")) if (key.equals(part)) return false;
    return true;
  }

  public static String toggleSection(String hidden, String key) {
    if (key == null || key.isEmpty()) return hidden == null ? "" : hidden;
    LinkedHashSet<String> set = new LinkedHashSet<>();
    if (hidden != null) for (String part : hidden.split(",")) if (!part.isEmpty()) set.add(part);
    if (!set.add(key)) set.remove(key);
    StringBuilder s = new StringBuilder();
    for (String part : set) {
      if (s.length() > 0) s.append(',');
      s.append(part);
    }
    return s.toString();
  }

  public static boolean resumeHidden(String[] store, String id) {
    if (id == null || id.isEmpty() || store == null) return false;
    for (String v : store) if (id.equals(v)) return true;
    return false;
  }

  public static String showKey(
      String fusionSite,
      String fusionVideo,
      String fusionConfig,
      String embyServer,
      String embySeries,
      String embyItem,
      String id) {
    if (fusionSite != null
        && !fusionSite.isEmpty()
        && fusionVideo != null
        && !fusionVideo.isEmpty())
      return "tvbox|" + nz(fusionConfig) + "|" + fusionSite + "|" + fusionVideo;
    if (embyServer != null && !embyServer.isEmpty()) {
      String series = embySeries == null ? "" : embySeries;
      return "emby|"
          + embyServer
          + "|"
          + (series.isEmpty()
              ? (embyItem == null || embyItem.isEmpty() ? nz(id) : embyItem)
              : series);
    }
    return id == null ? "" : id;
  }

  public static String[][] libraryTiles() {
    return new String[][] {
      {"电影", "movie", ""},
      {"剧集", "series", ""},
      {"动画电影", "movie", "Animation"},
      {"动画剧集", "series", "Animation"}
    };
  }

  private static String nz(String s) {
    return s == null ? "" : s;
  }
}

package com.guocheng.mediapocket.trackflags;

import java.util.Locale;

/**
 * Portable TrackSelection flag / need helpers (no Activity / JSON / PlaybackPrefs).
 */
public final class TrackFlagsRules {
  private TrackFlagsRules() {}

  public static boolean isOff(String n) {
    if (n == null) n = "";
    return n.contains("无字幕")
        || n.contains("禁用")
        || n.contains("关闭")
        || n.contains("disable")
        || n.contains("no subtitle")
        || n.equals("none")
        || n.equals("off");
  }

  /** Classifies a track label already lowercased with Locale.ROOT. */
  public static String script(String n) {
    if (n.isEmpty()) return "other";
    if (isOff(n)) return "off";
    if (n.contains("简体") || n.contains("简中") || n.contains("simplified")
        || n.contains("zh-hans") || n.contains("zh-cn") || n.contains("chs")) return "hans";
    if (n.contains("繁体") || n.contains("繁體") || n.contains("繁中") || n.contains("traditional")
        || n.contains("zh-hant") || n.contains("zh-tw") || n.contains("zh-hk")
        || n.contains("cht") || n.contains("big5")) return "hant";
    if (n.contains("中文") || n.contains("中字") || n.contains("chinese") || n.contains("国语")
        || n.contains("普通话") || has(n, "chi") || has(n, "zho") || has(n, "zh")) return "zh";
    if (n.contains("英文") || n.contains("英语") || n.contains("english")
        || has(n, "eng") || has(n, "en")) return "en";
    return "other";
  }

  private static boolean has(String n, String code) {
    return java.util.regex.Pattern.compile("(^|[^a-z])" + code + "([^a-z]|$)").matcher(n).find();
  }

  /** Scores a label already lowercased with Locale.ROOT, as TrackSelection does. */
  public static int score(String label, String pref) {
    if (commentary(label)) return -1;
    String k = script(label);
    if (k.equals("off") || k.equals("other")) return -1;
    int base;
    if ("eng".equals(pref)) {
      base = k.equals("en") ? 300 : k.equals("hans") ? 120 : k.equals("zh") ? 100 : k.equals("hant") ? 80 : -1;
    } else {
      base = k.equals("hans") ? 300 : k.equals("zh") ? 220 : k.equals("hant") ? 160 : k.equals("en") ? 40 : -1;
    }
    if (base < 0) return -1;
    return sparse(label) ? base - 50 : base;
  }

  public static int rank(String language, String preferred) {
    if (preferred.equals("all")) return 0;
    String k = script(language);
    if (commentary(language)) return 8;
    if ("eng".equals(preferred)) return k.equals("en") ? 0 : k.equals("hans") ? 1 : k.equals("zh") ? 2 : k.equals("hant") ? 3 : 9;
    if ("hant".equals(preferred)) return k.equals("hant") ? 0 : k.equals("zh") ? 1 : k.equals("hans") ? 2 : k.equals("en") ? 3 : 9;
    return k.equals("hans") ? 0 : k.equals("zh") ? 1 : k.equals("hant") ? 2 : k.equals("en") ? 3 : 9;
  }

  /** Indices of unnamed tracks when every one can be paired with a title language. */
  public static int[] mapIndexes(String[] labels, int titleCount) {
    int unnamed = 0;
    for (String label : labels) {
      if ("other".equals(script(label)) && !commentary(label)) unnamed++;
    }
    if (unnamed == 0 || unnamed != titleCount) return new int[0];
    int[] indexes = new int[unnamed];
    int next = 0;
    for (int i = 0; i < labels.length; i++) {
      if ("other".equals(script(labels[i])) && !commentary(labels[i])) indexes[next++] = i;
    }
    return indexes;
  }

  public static boolean commentary(String n) {
    String l = n == null ? "" : n.toLowerCase(Locale.ROOT);
    return l.contains("commentary") || l.contains("评论");
  }

  /** TrackSelection sparse (forced/signs/songs/…) — broader than SubtitleAuto.sparse. */
  public static boolean sparse(String n) {
    String l = n == null ? "" : n.toLowerCase(Locale.ROOT);
    return l.contains("forced")
        || l.contains("signs")
        || l.contains("songs")
        || l.contains("lyrics")
        || l.contains("歌词")
        || l.contains("特效");
  }

  /**
   * Prefer-language subtitle is unnecessary when audio already matches.
   * {@code audioLang} null treated as empty (not equal to zh/yue/en).
   */
  public static boolean needed(String pref, String audioLang) {
    if (pref == null || pref.equals("off")) return false;
    if (audioLang == null) audioLang = "";
    if (pref.equals("zho") && (audioLang.equals("zh") || audioLang.equals("yue"))) return false;
    if (pref.equals("eng") && audioLang.equals("en")) return false;
    return true;
  }

  /**
   * Pair unnamed tracks with title languages when counts match. Preserves original label
   * strings; only fills slots that script as {@code other} and are not commentary.
   */
  public static String[] mapped(String[] labels, String[] titleLangs) {
    if (labels == null) return null;
    String[] mapped = new String[labels.length];
    for (int i = 0; i < labels.length; i++) {
      mapped[i] = labels[i] == null ? "" : labels[i];
    }
    if (titleLangs == null || titleLangs.length == 0 || titleLangs.length > labels.length) {
      return mapped;
    }
    String[] normalized = new String[mapped.length];
    for (int i = 0; i < mapped.length; i++) {
      normalized[i] = mapped[i].toLowerCase(Locale.ROOT);
    }
    int[] indexes = mapIndexes(normalized, titleLangs.length);
    for (int i = 0; i < indexes.length; i++) {
      mapped[indexes[i]] = titleLangs[i];
    }
    return mapped;
  }

  /**
   * TrackSelection.pick: DISABLE (-1) when labels null / pref off / audio already matches;
   * UNCHANGED (-2) when no positive score; otherwise winning index (embedded +15, first wins
   * ties via strict {@code >}).
   */
  public static int pick(
      String[] labels, boolean[] embedded, String pref, String audioLang, String[] titleLangs) {
    if (labels == null || "off".equals(pref)) return -1;
    String[] use = mapped(labels, titleLangs);
    if (!needed(pref, audioLang == null ? "unknown" : audioLang)) return -1;
    int best = -1;
    int bestScore = 0;
    for (int i = 0; i < use.length; i++) {
      String label = use[i] == null ? "" : use[i].toLowerCase(Locale.ROOT);
      int s = score(label, pref == null ? "" : pref);
      if (s < 0) continue;
      if (embedded != null && i < embedded.length && embedded[i]) s += 15;
      if (s > bestScore) {
        bestScore = s;
        best = i;
      }
    }
    return best >= 0 ? best : -2;
  }
}

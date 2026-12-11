package com.guocheng.mediapocket.playbackpick;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Portable PlaybackPrefs.pick / index / holdLabel (no SharedPreferences / Android).
 */
public final class PlaybackPickRules {
  private PlaybackPickRules() {}

  public static int index(String[] values, String v) {
    if (values == null) return 0;
    if (v == null) v = "";
    for (int i = 0; i < values.length; i++) if (values[i].equals(v)) return i;
    return 0;
  }

  private static boolean has(String n, String code) {
    if (n == null) n = "";
    if (code == null) code = "";
    return Pattern.compile("(^|[^a-z])" + code + "([^a-z]|$)").matcher(n).find();
  }

  private static boolean matches(String n, String pref) {
    if (n == null) n = "";
    if (pref == null) return false;
    return switch (pref) {
      case "zh" ->
          !matches(n, "yue")
              && (n.contains("国语")
                  || n.contains("普通话")
                  || n.contains("mandarin")
                  || n.contains("chinese")
                  || n.contains("中文")
                  || n.contains("华语")
                  || has(n, "chi")
                  || has(n, "zho")
                  || has(n, "cmn")
                  || has(n, "zh"));
      case "yue" -> n.contains("粤") || n.contains("cantonese") || has(n, "yue");
      case "en" -> n.contains("english") || n.contains("英") || has(n, "eng") || has(n, "en");
      default -> false;
    };
  }

  /** 按偏好挑选音轨 id；无偏好、无匹配或已在匹配轨上时返回 -1。 */
  public static int pick(String[] names, int[] ids, int current, String pref) {
    if (pref == null || pref.equals("auto") || names == null || ids == null) return -1;
    for (int i = 0; i < Math.min(names.length, ids.length); i++) {
      if (ids[i] < 0) continue;
      String n = names[i] == null ? "" : names[i].toLowerCase(Locale.ROOT);
      if (n.contains("commentary") || n.contains("评论")) continue;
      if (matches(n, pref)) return ids[i] == current ? -1 : ids[i];
    }
    return -1;
  }

  private static float clampRate(float v) {
    if (Float.isNaN(v) || Float.isInfinite(v)) return 1f;
    if (v < 0.1f) v = 0.1f;
    if (v > 8f) v = 8f;
    return Math.round(v * 100f) / 100f;
  }

  public static String holdLabel(float v) {
    return String.format(Locale.ROOT, "长按加速：%.1f×", clampRate(v));
  }
}

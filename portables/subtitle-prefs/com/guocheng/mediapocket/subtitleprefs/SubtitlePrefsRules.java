package com.guocheng.mediapocket.subtitleprefs;

/**
 * Portable SubtitlePrefs table lookups / clamps (no SharedPreferences / Android).
 */
public final class SubtitlePrefsRules {
  private SubtitlePrefsRules() {}

  private static final String[] SIZES = {"small", "normal", "large", "huge"};
  private static final String[] SIZE_LABELS = {"小", "标准", "大", "特大"};
  private static final int[] SIZE_SP = {17, 21, 25, 30};
  private static final String[] LOOKS = {"shadow", "outline", "box"};
  private static final String[] LOOK_LABELS = {"阴影", "描边", "底框"};
  private static final String[] COLORS = {"white", "yellow", "cyan", "green"};
  private static final String[] COLOR_LABELS = {"白色", "黄色", "青色", "绿色"};
  private static final int[] COLOR_ARGB = {0xffffffff, 0xffffe14a, 0xff7fdbff, 0xffb6f5c2};
  private static final String[] LIFTS = {"0", "1", "2", "3", "4"};
  private static final String[] LIFT_LABELS = {"贴底", "稍高", "中等", "较高", "靠上"};
  private static final int[] LIFT_DP = {0, 24, 56, 96, 140};
  private static final String[] LANGS = {"zho", "hant", "eng", "off"};
  private static final String[] LANG_LABELS = {"简体优先", "繁体优先", "英文优先", "关闭"};

  public static int index(String[] values, String v, int def) {
    if (values == null) return def;
    for (int i = 0; i < values.length; i++) if (values[i].equals(v)) return i;
    return def;
  }

  public static String pick(String[] values, String v, String def) {
    return values[index(values, v, index(values, def, 0))];
  }

  public static int clampOffset(int ms) {
    if (ms < -5000) return -5000;
    if (ms > 5000) return 5000;
    return ms;
  }

  public static String language(boolean off, String stored) {
    if (off) return "off";
    if ("eng".equals(stored)) return "eng";
    if ("hant".equals(stored)) return "hant";
    if ("off".equals(stored)) return "off";
    return "zho";
  }

  public static String languageLabel(String lang) {
    return LANG_LABELS[index(LANGS, language(false, lang), 0)];
  }

  public static String sizeLabel(String v) {
    return SIZE_LABELS[index(SIZES, v, 1)];
  }

  public static String lookLabel(String v) {
    return LOOK_LABELS[index(LOOKS, v, 0)];
  }

  public static String colorLabel(String v) {
    return COLOR_LABELS[index(COLORS, v, 0)];
  }

  public static String liftLabel(String v) {
    return LIFT_LABELS[index(LIFTS, v, 0)];
  }

  public static int sizeSp(String v) {
    return SIZE_SP[index(SIZES, v, 1)];
  }

  public static int liftDp(String v) {
    return LIFT_DP[index(LIFTS, v, 0)];
  }

  public static int colorArgb(String v) {
    return COLOR_ARGB[index(COLORS, v, 0)];
  }

  public static int parseOffset(String raw) {
    if (raw == null) return 0;
    try {
      return clampOffset(Integer.parseInt(raw.trim()));
    } catch (Exception e) {
      return 0;
    }
  }

  public static boolean flag(String raw, boolean def) {
    if (raw == null) return def;
    return "true".equals(raw) || "1".equals(raw);
  }
}

package com.guocheng.mediapocket.playbackmatch;

/**
 * Portable PlaybackPrefs.has / matches (no SharedPreferences / Android).
 * {@code n} is expected already lowercased with Locale.ROOT when matching.
 */
public final class PlaybackMatchRules {
  private PlaybackMatchRules() {}

  /** Word-ish boundary for language codes: {@code (^|[^a-z])code([^a-z]|$)}. */
  public static boolean has(String n, String code) {
    if (n == null) n = "";
    if (code == null) code = "";
    // Same as PlaybackPrefs.has: code is interpolated raw (callers pass literal chi/zho/…).
    return java.util.regex.Pattern.compile("(^|[^a-z])" + code + "([^a-z]|$)").matcher(n).find();
  }

  /** Audio preference match against a lowercased track name. */
  public static boolean matches(String n, String pref) {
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
}

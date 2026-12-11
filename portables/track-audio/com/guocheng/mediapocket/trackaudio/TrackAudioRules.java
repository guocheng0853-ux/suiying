package com.guocheng.mediapocket.trackaudio;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Portable TrackSelection audio helpers (no PlaybackPrefs / Activity).
 */
public final class TrackAudioRules {
  private TrackAudioRules() {}

  /**
   * Prefer explicit audioPref when zh/yue/en; else sniff title text for 国语/粤语/英语.
   * Subtitle-style 「简体/中字」 markers are not treated as audio here.
   */
  public static String audioLanguage(String text, String audioPref) {
    if ("zh".equals(audioPref) || "yue".equals(audioPref) || "en".equals(audioPref)) {
      return audioPref;
    }
    String n = " " + (text == null ? "" : text.toLowerCase(Locale.ROOT)) + " ";
    boolean zh =
        n.contains("国语") || n.contains("普通话") || n.contains("中配") || n.contains("mandarin");
    boolean yue = n.contains("粤语") || n.contains("cantonese");
    boolean en = n.contains("english") || n.contains(" eng ") || n.contains("英语");
    if ((zh || yue) && !en) return yue && !zh ? "yue" : "zh";
    if (en) return "en";
    return "unknown";
  }

  /** Word-ish boundary for language codes: {@code (^|[^a-z])code([^a-z]|$)}. */
  private static boolean has(String n, String code) {
    if (n == null) n = "";
    if (code == null) code = "";
    return Pattern.compile("(^|[^a-z])" + code + "([^a-z]|$)").matcher(n).find();
  }

  /** Same classification as TrackFlagsRules.script on an already-lowercased label. */
  private static String script(String n) {
    if (n == null || n.isEmpty()) return "other";
    if (n.contains("无字幕")
        || n.contains("禁用")
        || n.contains("关闭")
        || n.contains("disable")
        || n.contains("no subtitle")
        || n.equals("none")
        || n.equals("off")) return "off";
    if (n.contains("简体")
        || n.contains("简中")
        || n.contains("simplified")
        || n.contains("zh-hans")
        || n.contains("zh-cn")
        || n.contains("chs")) return "hans";
    if (n.contains("繁体")
        || n.contains("繁體")
        || n.contains("繁中")
        || n.contains("traditional")
        || n.contains("zh-hant")
        || n.contains("zh-tw")
        || n.contains("zh-hk")
        || n.contains("cht")
        || n.contains("big5")) return "hant";
    if (n.contains("中文")
        || n.contains("中字")
        || n.contains("chinese")
        || n.contains("国语")
        || n.contains("普通话")
        || has(n, "chi")
        || has(n, "zho")
        || has(n, "zh")) return "zh";
    if (n.contains("英文")
        || n.contains("英语")
        || n.contains("english")
        || has(n, "eng")
        || has(n, "en")) return "en";
    return "other";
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

  /** Observe language from an audio track name (TrackSelection.observedAudio). */
  public static String observedAudio(String name) {
    if (name == null || name.isEmpty()) return "unknown";
    String n = name.toLowerCase(Locale.ROOT);
    if (n.contains("粤") || n.contains("cantonese") || has(n, "yue")) return "yue";
    String k = script(n);
    if (k.equals("hans") || k.equals("hant") || k.equals("zh")) return "zh";
    if (k.equals("en")) return "en";
    if (n.contains("japan")
        || n.contains("日本")
        || n.contains("korean")
        || n.contains("韩")
        || n.contains("french")
        || n.contains("法语")
        || has(n, "jpn")
        || has(n, "kor")) return "other";
    return "unknown";
  }

  /**
   * Resolve current audio language from preference / observed track
   * (TrackSelection.resolveAudio).
   */
  public static String resolveAudio(
      String hinted, String audioPref, String[] names, int[] ids, int current) {
    if (names != null && audioPref != null && !audioPref.equals("auto")) {
      for (String name : names)
        if (name != null && matches(name.toLowerCase(Locale.ROOT), audioPref))
          return audioPref.equals("en") ? "en" : audioPref.equals("yue") ? "yue" : "zh";
    }
    if (names != null && ids != null)
      for (int i = 0; i < Math.min(names.length, ids.length); i++)
        if (ids[i] == current) {
          String o = observedAudio(names[i]);
          if (!o.equals("unknown")) return o;
        }
    return hinted == null ? "unknown" : hinted;
  }
}

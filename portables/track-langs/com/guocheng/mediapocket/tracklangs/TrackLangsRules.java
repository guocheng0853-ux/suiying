package com.guocheng.mediapocket.tracklangs;

import java.util.ArrayList;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Portable TrackSelection.languages (no Activity / JSON).
 * {@code script} mirrors TrackFlagsRules.script on a Locale.ROOT-lowercased token.
 */
public final class TrackLangsRules {
  private TrackLangsRules() {}

  static final Pattern LANGS =
      Pattern.compile(
          "简体中文|繁体中文|繁體中文|Chinese Simplified|Chinese Traditional|简体|繁体|繁體|简中|繁中|中文字幕|中文|中字|English|英文|英语|\\bCHS\\b|\\bCHT\\b|\\bENG\\b",
          Pattern.CASE_INSENSITIVE);

  private static boolean has(String n, String code) {
    return Pattern.compile("(^|[^a-z])" + code + "([^a-z]|$)").matcher(n).find();
  }

  /** Same classification as TrackFlagsRules.script on an already-lowercased label. */
  public static String script(String n) {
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

  /** Stremio 标题/简介里按出现顺序抽出的字幕语言，同字形只留第一次。 */
  public static String[] languages(String text) {
    if (text == null || text.isEmpty()) return new String[0];
    Matcher m = LANGS.matcher(text);
    ArrayList<String> out = new ArrayList<>(), seen = new ArrayList<>();
    while (m.find()) {
      String token = m.group();
      String k = script(token.toLowerCase(Locale.ROOT));
      if (k.equals("other") || k.equals("off") || seen.contains(k)) continue;
      seen.add(k);
      out.add(token);
    }
    return out.toArray(new String[0]);
  }
}

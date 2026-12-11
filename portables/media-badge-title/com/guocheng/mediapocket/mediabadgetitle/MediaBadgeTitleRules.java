package com.guocheng.mediapocket.mediabadgetitle;

import java.util.Locale;

/** Flattened MediaBadge episodeTitle / chineseSub without org.json. */
public final class MediaBadgeTitleRules {
  private MediaBadgeTitleRules() {}

  public static boolean chineseSub(String language, String displayTitle, String title) {
    String all =
        ((language == null ? "" : language)
                + " "
                + (displayTitle == null ? "" : displayTitle)
                + " "
                + (title == null ? "" : title))
            .toLowerCase(Locale.ROOT);
    return all.contains("chi")
        || all.contains("zho")
        || all.contains("zh")
        || all.contains("中")
        || all.contains("简")
        || all.contains("繁")
        || all.contains("chs")
        || all.contains("cht");
  }

  public static String episodeTitle(int indexNumber, String name) {
    String n = name == null ? "" : name;
    if (indexNumber > 0
        && !n.isEmpty()
        && !n.matches("(?i)(第\\s*)?0*" + indexNumber + "\\s*集?|episode\\s*0*" + indexNumber))
      return "第 " + indexNumber + " 集 · " + n;
    if (indexNumber > 0) return "第 " + indexNumber + " 集";
    return n.isEmpty() ? "剧集" : n;
  }
}

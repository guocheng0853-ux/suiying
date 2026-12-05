package com.guocheng.mediapocket.fusionplayback;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * FusionPlaybackRules bridgeable subset. routeList/alternatives/episodeChoices stay in app.
 */
public final class FusionPlaybackRules {
  private FusionPlaybackRules() {}

  private static final Pattern EXT =
      Pattern.compile("(?i)\\.(mkv|mp4|avi|ts|m4v)$");
  private static final Pattern SE =
      Pattern.compile("(?i)S([0-9]+)E([0-9]+)");
  private static final Pattern SEASON =
      Pattern.compile(
          "(?i)(?:第\\s*([零〇一二两三四五六七八九十百0-9]+)\\s*季|(?:Season\\s+|\\bS)([0-9]+)\\b)");
  private static final Pattern EP_CN =
      Pattern.compile("第\\s*([零〇一二两三四五六七八九十百0-9]+)\\s*集");
  private static final Pattern EP_EN =
      Pattern.compile(
          "(?i)^\\s*(?:EP?|Episode\\s*)?([0-9]{1,3})(?:\\s*集|\\.(?:mkv|mp4|ts)|\\s*$)");

  public static String episodeKey(String name) {
    String value = EXT.matcher(name == null ? "" : name).replaceAll("").trim();
    Matcher m = SE.matcher(value);
    if (m.find())
      return "s" + Integer.parseInt(m.group(1)) + "e" + Integer.parseInt(m.group(2));
    return value.toLowerCase(Locale.ROOT).replaceAll("\\s+", "");
  }

  /**
   * Keys already normalized (MediaMatchRules.key in app). Years may be empty.
   */
  public static boolean sameFilm(
      String candidateKey, String candidateYear, String wantedKey, String wantedYear) {
    if (candidateKey == null) candidateKey = "";
    if (candidateYear == null) candidateYear = "";
    if (wantedKey == null) wantedKey = "";
    if (wantedYear == null) wantedYear = "";
    return candidateKey.equals(wantedKey)
        && (wantedYear.isEmpty() || (!candidateYear.isEmpty() && wantedYear.equals(candidateYear)));
  }

  public static int number(String text) {
    try {
      return Integer.parseInt(text);
    } catch (Exception ignored) {
    }
    String digits = "零一二三四五六七八九";
    text = text.replace('〇', '零').replace('两', '二');
    int total = 0, current = 0;
    if (text.indexOf('十') < 0 && text.indexOf('百') < 0) {
      for (char c : text.toCharArray()) {
        int n = digits.indexOf(c);
        if (n < 0) return -1;
        total = total * 10 + n;
      }
      return total;
    }
    for (char c : text.toCharArray()) {
      int n = digits.indexOf(c);
      if (n >= 0) current = n;
      else if (c == '十' || c == '百') {
        total += (current == 0 ? 1 : current) * (c == '十' ? 10 : 100);
        current = 0;
      } else return -1;
    }
    return total + current;
  }

  /** {season, number}; season -1 / number -1 when missing. */
  public static int[] episode(String text, String context) {
    Matcher se = SE.matcher(text == null ? "" : text);
    if (se.find()) return new int[] {number(se.group(1)), number(se.group(2))};
    Matcher season = SEASON.matcher((text == null ? "" : text) + " " + (context == null ? "" : context));
    int s = season.find() ? number(season.group(1) == null ? season.group(2) : season.group(1)) : -1;
    Matcher ep = EP_CN.matcher(text == null ? "" : text);
    if (ep.find()) return new int[] {s, number(ep.group(1))};
    ep = EP_EN.matcher(text == null ? "" : text);
    return new int[] {s, ep.find() ? number(ep.group(1)) : -1};
  }

  public static boolean sameEpisode(String wanted, String candidate, String flag) {
    int[] a = episode(wanted, ""), b = episode(candidate, flag);
    if (a[1] > 0 && b[1] > 0)
      return a[0] >= 0 && b[0] >= 0 && a[0] == b[0] && a[1] == b[1];
    return episodeKey(wanted).equals(episodeKey(candidate));
  }

  public static boolean differentEpisode(String wanted, String candidate, String flag) {
    int[] a = episode(wanted, ""), b = episode(candidate, flag);
    return a[1] > 0 && b[1] > 0 && (a[1] != b[1] || (a[0] >= 0 && b[0] >= 0 && a[0] != b[0]));
  }
}

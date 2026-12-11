package com.guocheng.mediapocket.fusionchoices;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Portable FusionPlaybackRules.episodeChoices. Each row is {@code {id, title, flag, value, name,
 * season, episode}} with season/episode empty when absent. Cap 3000.
 */
public final class FusionChoicesRules {
  private FusionChoicesRules() {}

  private static final Pattern EXT = Pattern.compile("(?i)\\.(mkv|mp4|avi|ts|m4v)$");
  private static final Pattern SE = Pattern.compile("(?i)S([0-9]+)E([0-9]+)");
  private static final Pattern SEASON =
      Pattern.compile(
          "(?i)(?:第\\s*([零〇一二两三四五六七八九十百0-9]+)\\s*季|(?:Season\\s+|\\bS)([0-9]+)\\b)");
  private static final Pattern EP_CN =
      Pattern.compile("第\\s*([零〇一二两三四五六七八九十百0-9]+)\\s*集");
  private static final Pattern EP_EN =
      Pattern.compile(
          "(?i)^\\s*(?:EP?|Episode\\s*)?([0-9]{1,3})(?:\\s*集|\\.(?:mkv|mp4|ts)|\\s*$)");

  /**
   * Rows of {@code {id, title, flag, value, name, season, episode}}. Same episode keeps the first
   * route only. Playing id overrides when the playing name key matches.
   */
  public static String[][] episodeChoices(
      String flagText, String groupText, String playingId, String playingName) {
    ArrayList<String[]> out = new ArrayList<>();
    HashSet<String> seen = new HashSet<>();
    if (flagText == null) flagText = "";
    if (groupText == null) groupText = "";
    String[] flags = flagText.split("\\$\\$\\$", -1), groups = groupText.split("\\$\\$\\$", -1);
    String playing = playingName == null ? "" : episodeKey(playingName);
    for (int g = 0; g < groups.length; g++)
      for (String encoded : groups[g].split("#")) {
        String[] ep = encoded.split("\\$", 2);
        if (ep.length < 2 || ep[1].isEmpty()) continue;
        String flag = g < flags.length ? flags[g] : "线路 " + (g + 1);
        String key = episodeKey(ep[0]);
        if (key.isEmpty() || !seen.add(key)) continue;
        int[] parsed = episode(ep[0], flag);
        String id = "tv:" + key;
        if (!playing.isEmpty() && playing.equals(key) && playingId != null && !playingId.isEmpty())
          id = playingId;
        out.add(
            new String[] {
              id,
              ep[0],
              flag,
              ep[1],
              ep[0],
              parsed[0] >= 0 ? Integer.toString(parsed[0]) : "",
              parsed[1] > 0 ? Integer.toString(parsed[1]) : ""
            });
        if (out.size() >= 3000) return out.toArray(new String[0][]);
      }
    return out.toArray(new String[0][]);
  }

  static String episodeKey(String name) {
    String value = EXT.matcher(name == null ? "" : name).replaceAll("").trim();
    Matcher m = SE.matcher(value);
    if (m.find())
      return "s" + Integer.parseInt(m.group(1)) + "e" + Integer.parseInt(m.group(2));
    return value.toLowerCase(Locale.ROOT).replaceAll("\\s+", "");
  }

  static int[] episode(String text, String context) {
    Matcher se = SE.matcher(text == null ? "" : text);
    if (se.find()) return new int[] {number(se.group(1)), number(se.group(2))};
    Matcher season =
        SEASON.matcher((text == null ? "" : text) + " " + (context == null ? "" : context));
    int s =
        season.find()
            ? number(season.group(1) == null ? season.group(2) : season.group(1))
            : -1;
    Matcher ep = EP_CN.matcher(text == null ? "" : text);
    if (ep.find()) return new int[] {s, number(ep.group(1))};
    ep = EP_EN.matcher(text == null ? "" : text);
    return new int[] {s, ep.find() ? number(ep.group(1)) : -1};
  }

  static int number(String text) {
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
}

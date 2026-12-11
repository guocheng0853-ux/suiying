package com.guocheng.mediapocket.fusionrerooutes;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Portable FusionReconnect Route-list helpers. Rows are {@code {flag, name, value}}. Episode helpers
 * match {@code FusionPlaybackRules}.
 */
public final class FusionRerooutesRules {
  private FusionRerooutesRules() {}

  public static final int ALT_MAX = 3;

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

  /** Filter rows to the wanted episode when {@code episodic}; otherwise return a copy. */
  public static String[][] sameDetailRoutes(
      String[][] choices, String wanted, String title, boolean episodic) {
    if (choices == null) return new String[0][];
    if (!episodic) {
      ArrayList<String[]> copy = new ArrayList<>();
      for (String[] row : choices) {
        if (row != null && row.length >= 3) copy.add(new String[] {row[0], row[1], row[2]});
      }
      return copy.toArray(new String[0][]);
    }
    if (wanted == null) wanted = "";
    if (title == null) title = "";
    ArrayList<String[]> out = new ArrayList<>();
    int[] expected = episode(wanted, "");
    for (String[] row : choices) {
      if (row == null || row.length < 3) continue;
      int[] actual = episode(row[1], row[0] + " " + title);
      if (expected[0] >= 0 && actual[0] >= 0 && expected[0] != actual[0]) continue;
      if (expected[1] > 0 && actual[1] > 0) {
        if (expected[1] == actual[1]) out.add(new String[] {row[0], row[1], row[2]});
      } else if (!wanted.isEmpty() && episodeKey(wanted).equals(episodeKey(row[1]))) {
        out.add(new String[] {row[0], row[1], row[2]});
      }
    }
    return out.toArray(new String[0][]);
  }

  /**
   * Find a refreshed row with the same flag and a usable value. Ambiguous different values keep the
   * original. Returns {@code {flag, name, value}} (one row).
   */
  public static String[][] refreshSameRoute(
      String flag, String name, String value, String[][] refreshed) {
    if (flag == null) flag = "";
    if (name == null) name = "";
    if (value == null) value = "";
    String[][] original = new String[][] {new String[] {flag, name, value}};
    if (refreshed == null) return original;
    String[] match = null;
    for (String[] candidate : refreshed) {
      if (candidate == null || candidate.length < 3) continue;
      if (!flag.equals(candidate[0]) || !usable(candidate[2])) continue;
      if (match != null && !match[2].equals(candidate[2])) return original;
      match = candidate;
    }
    if (match == null) return original;
    return new String[][] {new String[] {match[0], match[1], match[2]}};
  }

  /** Alternate flags with usable values, at most {@link #ALT_MAX}, unique by flag+value. */
  public static String[][] alternatives(String[][] refreshed, String currentFlag) {
    ArrayList<String[]> out = new ArrayList<>();
    HashSet<String> seen = new HashSet<>();
    if (refreshed == null) return out.toArray(new String[0][]);
    if (currentFlag == null) currentFlag = "";
    for (String[] candidate : refreshed) {
      if (candidate == null || candidate.length < 3) continue;
      if (currentFlag.equals(candidate[0]) || !usable(candidate[2])) continue;
      String key = candidate[0] + "\n" + candidate[2];
      if (!seen.add(key)) continue;
      out.add(new String[] {candidate[0], candidate[1], candidate[2]});
      if (out.size() == ALT_MAX) break;
    }
    return out.toArray(new String[0][]);
  }

  static boolean usable(String value) {
    if (value == null) value = "";
    return !value.trim().isEmpty() && !value.trim().toLowerCase(Locale.ROOT).startsWith("magnet:");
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

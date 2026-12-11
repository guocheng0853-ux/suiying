package com.guocheng.mediapocket.magnetchoose;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Portable MagnetFiles.choose: VIDEO filter, path split, episode parse, then pick.
 * Episode patterns match {@code FusionPlaybackRules}; pick matches {@code MagnetPickRules}.
 */
public final class MagnetChooseRules {
  private MagnetChooseRules() {}

  static final Pattern VIDEO =
      Pattern.compile("(?i)\\.(mkv|mp4|avi|webm|ts|m2ts|mov|wmv|flv)$");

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
   * Pick a video file index by episode. Only video paths count; season must match when both known.
   * Several hits: largest size. One video file or no hit: -1.
   */
  public static int choose(String[] paths, long[] sizes, String episode, String context) {
    if (paths == null || paths.length == 0) return -1;
    int[] want = episode(episode == null ? "" : episode, context == null ? "" : context);
    int n = paths.length;
    boolean[] video = new boolean[n];
    int[] num = new int[n], season = new int[n];
    long[] size = new long[n];
    for (int i = 0; i < n; i++) {
      String path = paths[i] == null ? "" : paths[i];
      if (!VIDEO.matcher(path).find()) continue;
      video[i] = true;
      String name =
          path.substring(Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\')) + 1);
      String folder = path.length() > name.length() ? path.substring(0, path.length() - name.length()) : "";
      int[] got = episode(name, folder);
      num[i] = got[1];
      season[i] = got[0];
      size[i] = sizes != null && i < sizes.length ? sizes[i] : 0;
    }
    return pick(video, num, season, size, want[1], want[0]);
  }

  /** {season, number}; season -1 / number -1 when missing. */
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

  static int pick(
      boolean[] video, int[] gotNumber, int[] gotSeason, long[] sizes, int wantNumber, int wantSeason) {
    if (wantNumber <= 0) return -1;
    int videos = 0, best = -1;
    long bestSize = -1;
    for (int i = 0; i < video.length; i++) {
      if (!video[i]) continue;
      videos++;
      if (gotNumber[i] != wantNumber) continue;
      if (wantSeason >= 0 && gotSeason[i] >= 0 && wantSeason != gotSeason[i]) continue;
      long size = sizes[i];
      if (size > bestSize) {
        bestSize = size;
        best = i;
      }
    }
    return videos <= 1 ? -1 : best;
  }
}

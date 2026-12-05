package com.guocheng.mediapocket.autonextids;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Flattened AutoNext {@code next}/{@code label} without JSONObject: callers project episode id /
 * season / episode / label arrays.
 */
public final class AutoNextIdsRules {
  private AutoNextIdsRules() {}

  private static final Pattern ID = Pattern.compile("(.+):([0-9]+):([0-9]+)");

  /** Index of {@code current} in {@code ids}, or -1. */
  public static int indexOf(String[] ids, String current) {
    if (ids == null || current == null) return -1;
    for (int i = 0; i < ids.length; i++) if (current.equals(ids[i])) return i;
    return -1;
  }

  /**
   * Next id after {@code current} in list order; empty string when none (Java null is coerced by the
   * facade).
   */
  public static String nextInList(String[] ids, String current) {
    int i = indexOf(ids, current);
    if (i < 0 || i + 1 >= (ids == null ? 0 : ids.length)) return "";
    String n = ids[i + 1];
    return n == null ? "" : n;
  }

  /**
   * When {@code current} is missing from the list, try {@code parent:season:episode+1} match.
   * Returns empty when none.
   */
  public static String nextBySeasonEpisode(
      String[] ids, int[] seasons, int[] episodes, String current) {
    if (ids == null || seasons == null || episodes == null || current == null || current.isEmpty())
      return "";
    int n = Math.min(ids.length, Math.min(seasons.length, episodes.length));
    Matcher m = ID.matcher(current);
    if (!m.matches()) return "";
    int s = Integer.parseInt(m.group(2)), e = Integer.parseInt(m.group(3));
    for (int i = 0; i < n; i++) {
      if (seasons[i] == s && episodes[i] == e + 1) {
        String id = ids[i];
        return id == null ? "" : id;
      }
    }
    return "";
  }

  /** Combined next: list order first, then season/episode fallback. */
  public static String next(
      String[] ids, int[] seasons, int[] episodes, String current) {
    String a = nextInList(ids, current);
    if (!a.isEmpty()) return a;
    return nextBySeasonEpisode(ids, seasons, episodes, current);
  }

  /** Label for id, or {@code fallback} when missing. */
  public static String label(String[] ids, String[] labels, String id, String fallback) {
    if (ids == null || labels == null || id == null) return fallback == null ? "" : fallback;
    int n = Math.min(ids.length, labels.length);
    for (int i = 0; i < n; i++) {
      if (id.equals(ids[i])) {
        String lab = labels[i];
        return lab == null || lab.isEmpty() ? (fallback == null ? "" : fallback) : lab;
      }
    }
    return fallback == null ? "" : fallback;
  }
}

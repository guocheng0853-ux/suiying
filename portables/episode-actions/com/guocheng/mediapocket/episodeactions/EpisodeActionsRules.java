package com.guocheng.mediapocket.episodeactions;

import java.util.regex.Pattern;

/**
 * Flattened EpisodeActions helpers without JSONObject: segments, labels, belongs-by-ids, and
 * title-repeat detection. List/sort stay in the app.
 */
public final class EpisodeActionsRules {
  private EpisodeActionsRules() {}

  public static final int SEGMENT = 30;

  /** Packed [from,to, from,to, ...]; empty when {@code count <= SEGMENT}. */
  public static int[] segmentsFlat(int count) {
    if (count <= SEGMENT) return new int[0];
    int n = (count + SEGMENT - 1) / SEGMENT;
    int[] out = new int[n * 2];
    for (int i = 0, from = 0; from < count; i++, from += SEGMENT) {
      out[i * 2] = from;
      out[i * 2 + 1] = Math.min(count, from + SEGMENT);
    }
    return out;
  }

  public static String segmentLabel(int from, int to) {
    return (from + 1) + "-" + to;
  }

  public static int segmentAt(int count, int position) {
    if (count <= SEGMENT || position < 0) return -1;
    int index = position / SEGMENT, last = (count - 1) / SEGMENT;
    return index > last ? last : index;
  }

  public static boolean inSeason(boolean hasSeason, int videoSeason, int season) {
    if (season < 0) return true;
    return hasSeason && videoSeason == season;
  }

  public static String key(String type, String parent) {
    return (type == null ? "" : type) + "|" + (parent == null ? "" : parent);
  }

  /**
   * Episode belongs to parent: either id is in {@code videoIds}, or matches {@code parent:N:N}
   * pattern.
   */
  public static boolean belongs(String[] videoIds, String parent, String episode) {
    if (parent == null
        || episode == null
        || parent.isEmpty()
        || episode.isEmpty()
        || parent.equals(episode)) return false;
    if (videoIds != null) {
      for (String id : videoIds) if (episode.equals(id)) return true;
    }
    return episode.matches(Pattern.quote(parent) + ":[0-9]+:[0-9]+");
  }

  public static int indexOf(String[] ids, String id) {
    if (ids == null || id == null) return -1;
    for (int i = 0; i < ids.length; i++) if (id.equals(ids[i])) return i;
    return -1;
  }

  public static boolean repeatsEpisode(
      String title, String prefix, int episode, boolean hasSeason, int season) {
    if (title == null) title = "";
    if (prefix == null) prefix = "";
    String compact = title.replaceAll("\\s+", "");
    if (!prefix.isEmpty() && compact.equals(prefix.replaceAll("\\s+", ""))) return true;
    if (episode > 0 && compact.equals("第" + episode + "集")) return true;
    if (hasSeason && episode > 0) {
      String seasonLabel = "第" + season + "季";
      if (compact.equals(seasonLabel + "第" + episode + "集")
          || compact.equals(seasonLabel + "·第" + episode + "集")) return true;
    }
    return false;
  }

  /**
   * Label prefix before optional title. {@code stremioFallback} is used when season/episode fields
   * are absent (caller may pass {@link com.guocheng.mediapocket.StremioStreams#episodeLabel}).
   */
  public static String labelPrefix(
      boolean hasSeason, boolean hasEpisodeField, int season, int episode, String stremioFallback) {
    if (hasSeason && hasEpisodeField) return "第 " + season + " 季 · 第 " + episode + " 集";
    if (episode > 0) return "第 " + episode + " 集";
    String p = stremioFallback == null ? "" : stremioFallback;
    return p.isEmpty() ? "剧集" : p;
  }

  public static String label(
      String title,
      boolean hasSeason,
      boolean hasEpisodeField,
      int season,
      int episode,
      String stremioFallback) {
    String prefix = labelPrefix(hasSeason, hasEpisodeField, season, episode, stremioFallback);
    if (prefix.isEmpty()) prefix = "剧集";
    String t = title == null ? "" : title;
    if (t.isEmpty() || repeatsEpisode(t, prefix, episode, hasSeason, season)) return prefix;
    return prefix + " · " + t;
  }
}

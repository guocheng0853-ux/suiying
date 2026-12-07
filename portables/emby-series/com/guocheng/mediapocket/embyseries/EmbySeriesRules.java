package com.guocheng.mediapocket.embyseries;

/**
 * Portable EmbyApi.clientOf / EmbyCue.seriesKey (flattened; no JSONObject).
 * Overlay series title is resolved by the facade before calling {@link #seriesKey}.
 */
public final class EmbySeriesRules {
  public static final String CLIENT = "MediaPocket";

  private EmbySeriesRules() {}

  private static String clean(String v) {
    return v == null
        ? ""
        : v.replace("\"", "").replace("\r", "").replace("\n", "").replace(",", "").trim();
  }

  /** Saved server client name, or MediaPocket when empty. */
  public static String clientOf(String savedClient) {
    String name = clean(savedClient);
    return name.isEmpty() ? CLIENT : name;
  }

  /**
   * Prefers emby.series, then fusion.title, then overlay-derived series title.
   * Empty inputs mean that source is absent.
   */
  public static String seriesKey(String embySeries, String fusionTitle, String overlaySeries) {
    if (embySeries != null && !embySeries.isEmpty()) return "emby:" + embySeries;
    if (fusionTitle != null && !fusionTitle.isEmpty()) return "title:" + fusionTitle;
    if (overlaySeries == null || overlaySeries.isEmpty()) return "";
    return "title:" + overlaySeries;
  }
}

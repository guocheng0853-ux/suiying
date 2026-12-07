package com.guocheng.mediapocket.embyseries;

/** EmbySeriesRules for the APK via {@link rustanything.EmbyseriesRsNative} (ADR-010). */
public final class EmbySeriesRules {
  public static final String CLIENT = "MediaPocket";

  private EmbySeriesRules() {}

  public static String clientOf(String savedClient) {
    return rustanything.EmbyseriesRsNative.call_clientOf(savedClient == null ? "" : savedClient);
  }

  public static String seriesKey(String embySeries, String fusionTitle, String overlaySeries) {
    return rustanything.EmbyseriesRsNative.call_seriesKey(
        embySeries == null ? "" : embySeries,
        fusionTitle == null ? "" : fusionTitle,
        overlaySeries == null ? "" : overlaySeries);
  }
}

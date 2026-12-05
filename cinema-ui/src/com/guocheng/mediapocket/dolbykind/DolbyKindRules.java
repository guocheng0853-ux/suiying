package com.guocheng.mediapocket.dolbykind;

/** DolbyKindRules for the APK via {@link rustanything.DolbykindRsNative} (ADR-010). */
public final class DolbyKindRules {
  private DolbyKindRules() {}

  public static final String P5 = "p5",
      DV = "dv",
      COMPATIBLE = "dv-compatible",
      HDR = "hdr",
      SDR = "sdr";

  public static String kind(
      boolean hasVideo,
      int dvProfile,
      String videoRangeType,
      String extendedVideoType,
      String subBlob,
      String displayTitle,
      String title,
      String videoRange,
      String sourceName,
      String path) {
    return rustanything.DolbykindRsNative.call_kind(
        hasVideo,
        dvProfile,
        videoRangeType == null ? "" : videoRangeType,
        extendedVideoType == null ? "" : extendedVideoType,
        subBlob == null ? "" : subBlob,
        displayTitle == null ? "" : displayTitle,
        title == null ? "" : title,
        videoRange == null ? "" : videoRange,
        sourceName == null ? "" : sourceName,
        path == null ? "" : path);
  }
}

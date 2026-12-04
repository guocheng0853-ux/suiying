package com.guocheng.mediapocket.dolby;

import org.json.JSONArray;
import org.json.JSONObject;

/** DolbyRules for the APK via Dolby / Dolbykind RsNative (ADR-010). */
public final class DolbyRules {
  private DolbyRules() {}

  public static final String P5 = com.guocheng.mediapocket.dolbykind.DolbyKindRules.P5,
      DV = com.guocheng.mediapocket.dolbykind.DolbyKindRules.DV,
      COMPATIBLE = com.guocheng.mediapocket.dolbykind.DolbyKindRules.COMPATIBLE,
      HDR = com.guocheng.mediapocket.dolbykind.DolbyKindRules.HDR,
      SDR = com.guocheng.mediapocket.dolbykind.DolbyKindRules.SDR;

  /** MediaSource 视频类型。JSON 路径仍在 Java；判定走 Rust. */
  public static String kind(JSONObject source) {
    if (source == null) return SDR;
    JSONObject video = null;
    JSONArray streams = source.optJSONArray("MediaStreams");
    for (int i = 0; streams != null && i < streams.length(); i++) {
      JSONObject s = streams.optJSONObject(i);
      if (s != null && "Video".equalsIgnoreCase(s.optString("Type"))) {
        video = s;
        break;
      }
    }
    boolean hasVideo = video != null;
    int profile = hasVideo ? video.optInt("DvProfile", -1) : -1;
    String range = hasVideo ? video.optString("VideoRangeType") : "";
    String ext = hasVideo ? video.optString("ExtendedVideoType") : "";
    String sub =
        hasVideo
            ? video.optString("ExtendedVideoSubType")
                + " "
                + video.optString("ExtendedVideoSubTypeDescription")
            : "";
    String displayTitle = hasVideo ? video.optString("DisplayTitle") : "";
    String title = hasVideo ? video.optString("Title") : "";
    String vr = hasVideo ? video.optString("VideoRange") : "";
    return com.guocheng.mediapocket.dolbykind.DolbyKindRules.kind(
        hasVideo,
        profile,
        range,
        ext,
        sub,
        displayTitle,
        title,
        vr,
        source.optString("Name"),
        source.optString("Path"));
  }

  public static int profileIn(String text) {
    return rustanything.DolbyRsNative.call_profileIn(text);
  }

  public static boolean mentionsDv(String text) {
    return rustanything.DolbyRsNative.call_mentionsDv(text);
  }

  public static boolean risky(String kind) {
    return rustanything.DolbyRsNative.call_risky(kind);
  }

  public static String tag(String kind) {
    return rustanything.DolbyRsNative.call_tag(kind);
  }

  public static String mode(String saved) {
    return rustanything.DolbyRsNative.call_mode(saved);
  }
}

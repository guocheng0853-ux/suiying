package com.guocheng.mediapocket.mediabadge;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

/** MediaBadgeRules for the APK via {@link rustanything.MediaBadgeRsNative} (ADR-010). */
public final class MediaBadgeRules {
  private MediaBadgeRules() {}

  public static List<String> badges(JSONObject item) {
    List<String> out = new ArrayList<>();
    JSONArray sources = item == null ? null : item.optJSONArray("MediaSources");
    JSONObject source = sources == null ? null : sources.optJSONObject(0);
    if (source == null) return out;
    JSONArray streams = source.optJSONArray("MediaStreams");
    JSONObject video = null, audio = null;
    int audioCount = 0;
    boolean chinese = false;
    for (int i = 0; streams != null && i < streams.length(); i++) {
      JSONObject s = streams.optJSONObject(i);
      if (s == null) continue;
      String t = s.optString("Type");
      if ("Video".equalsIgnoreCase(t) && video == null) video = s;
      else if ("Audio".equalsIgnoreCase(t)) {
        audioCount++;
        if (audio == null || s.optBoolean("IsDefault")) audio = s;
      } else if ("Subtitle".equalsIgnoreCase(t) && chineseSub(s)) chinese = true;
    }
    if (video != null) {
      String res = resolution(video.optInt("Width"), video.optInt("Height"));
      if (!res.isEmpty()) out.add(res);
      String kind = com.guocheng.mediapocket.dolby.DolbyRules.kind(source);
      if (com.guocheng.mediapocket.dolby.DolbyRules.P5.equals(kind)
          || com.guocheng.mediapocket.dolby.DolbyRules.DV.equals(kind)
          || com.guocheng.mediapocket.dolby.DolbyRules.COMPATIBLE.equals(kind)) out.add("杜比视界");
      else if (com.guocheng.mediapocket.dolby.DolbyRules.HDR.equals(kind))
        out.add(
            video.optString("VideoRangeType").toUpperCase(Locale.ROOT).contains("PLUS")
                ? "HDR10+"
                : "HDR");
      String vc = videoCodec(video.optString("Codec"));
      if (!vc.isEmpty()) out.add(vc);
    }
    if (audio != null) {
      String ch = channels(audio.optInt("Channels"), audio.optString("ChannelLayout"));
      if (!ch.isEmpty()) out.add(ch);
      String title =
          (audio.optString("DisplayTitle")
                  + " "
                  + audio.optString("Title")
                  + " "
                  + audio.optString("Profile"))
              .toLowerCase(Locale.ROOT);
      if (title.contains("atmos")) out.add("全景声");
      String ac = audioCodec(audio.optString("Codec"), audio.optString("Profile"));
      if (!ac.isEmpty()) out.add(ac);
    }
    if (chinese) out.add("中字");
    if (audioCount > 1) out.add("多音轨");
    return out;
  }

  public static String resolution(int w, int h) {
    return rustanything.MediaBadgeRsNative.call_resolution(w, h);
  }

  public static String videoCodec(String c) {
    return rustanything.MediaBadgeRsNative.call_videoCodec(c);
  }

  public static String channels(int n, String layout) {
    return rustanything.MediaBadgeRsNative.call_channels(n, layout);
  }

  public static String audioCodec(String c, String profile) {
    return rustanything.MediaBadgeRsNative.call_audioCodec(c, profile);
  }

  static boolean chineseSub(JSONObject s) {
    if (s == null) return false;
    return com.guocheng.mediapocket.mediabadgetitle.MediaBadgeTitleRules.chineseSub(
        s.optString("Language"), s.optString("DisplayTitle"), s.optString("Title"));
  }

  public static String episodeLine(long runtimeTicks, long positionTicks, boolean played) {
    return rustanything.MediaBadgeRsNative.call_episodeLine(runtimeTicks, positionTicks, played);
  }

  public static float progress(long runtimeTicks, long positionTicks, boolean played) {
    return rustanything.MediaBadgeRsNative.call_progress(runtimeTicks, positionTicks, played);
  }

  public static String episodeTitle(JSONObject ep) {
    int n = ep == null ? 0 : ep.optInt("IndexNumber", 0);
    String name = ep == null ? "" : ep.optString("Name");
    return com.guocheng.mediapocket.mediabadgetitle.MediaBadgeTitleRules.episodeTitle(n, name);
  }
}

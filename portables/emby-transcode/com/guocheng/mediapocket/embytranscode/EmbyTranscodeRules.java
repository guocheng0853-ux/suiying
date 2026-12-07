package com.guocheng.mediapocket.embytranscode;

import java.net.URLEncoder;

/**
 * Portable EmbyApi.transcodeUrl query path (no server join / withKey).
 * Facade: {@code withKey(join(server(base), transcodeQuery(...)), token)}.
 */
public final class EmbyTranscodeRules {
  private EmbyTranscodeRules() {}

  private static String enc(String s) {
    try {
      return URLEncoder.encode(s == null ? "" : s, "UTF-8");
    } catch (Exception e) {
      return "";
    }
  }

  /**
   * Path + query for H.264/AAC HLS fallback. Empty playSessionId → {@code suiying-{nowMs}}.
   */
  public static String transcodeQuery(
      String itemId, String mediaSourceId, String playSessionId, String deviceId, long nowMs) {
    StringBuilder q =
        new StringBuilder("/Videos/")
            .append(enc(itemId))
            .append(
                "/master.m3u8?VideoCodec=h264&AudioCodec=aac&MaxStreamingBitrate=20000000&VideoBitrate=18000000&AudioBitrate=192000&MaxWidth=1920&TranscodingMaxAudioChannels=2&SegmentContainer=ts&MinSegments=1&BreakOnNonKeyFrames=True&SubtitleMethod=External");
    if (mediaSourceId != null && !mediaSourceId.isEmpty()) {
      q.append("&MediaSourceId=").append(enc(mediaSourceId));
    }
    String play =
        playSessionId == null || playSessionId.isEmpty()
            ? "suiying-" + nowMs
            : playSessionId + "-tc";
    q.append("&PlaySessionId=").append(enc(play));
    if (deviceId != null && !deviceId.isEmpty()) {
      q.append("&DeviceId=").append(enc(deviceId));
    }
    return q.toString();
  }
}

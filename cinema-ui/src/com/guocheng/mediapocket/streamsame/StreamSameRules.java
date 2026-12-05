package com.guocheng.mediapocket.streamsame;

/** StreamSameRules for the APK via {@link rustanything.StreamsameRsNative} (ADR-010). */
public final class StreamSameRules {
  private StreamSameRules() {}

  public static boolean sameSource(
      String urlA, String hashA, int fileIdxA, String urlB, String hashB, int fileIdxB) {
    return rustanything.StreamsameRsNative.call_sameSource(
        urlA == null ? "" : urlA,
        hashA == null ? "" : hashA,
        fileIdxA,
        urlB == null ? "" : urlB,
        hashB == null ? "" : hashB,
        fileIdxB);
  }
}
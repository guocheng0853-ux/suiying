package com.guocheng.mediapocket.streamsame;

/**
 * Portable TrackSelection.sameSource value equality (no JSONObject identity).
 * Callers still short-circuit on reference equality in Java.
 */
public final class StreamSameRules {
  private StreamSameRules() {}

  public static boolean sameSource(
      String urlA, String hashA, int fileIdxA, String urlB, String hashB, int fileIdxB) {
    if (urlA == null) urlA = "";
    if (hashA == null) hashA = "";
    if (urlB == null) urlB = "";
    if (hashB == null) hashB = "";
    return urlA.equals(urlB) && hashA.equals(hashB) && fileIdxA == fileIdxB;
  }
}

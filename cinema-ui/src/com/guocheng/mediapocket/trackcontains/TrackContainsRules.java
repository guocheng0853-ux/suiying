package com.guocheng.mediapocket.trackcontains;

/** TrackContainsRules for the APK via {@link rustanything.TrackcontainsRsNative} (ADR-010). */
public final class TrackContainsRules {
  private TrackContainsRules() {}

  public static boolean contains(int[] ids, int target) {
    return rustanything.TrackcontainsRsNative.call_contains(ids, target);
  }
}
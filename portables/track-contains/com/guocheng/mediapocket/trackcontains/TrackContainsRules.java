package com.guocheng.mediapocket.trackcontains;

/**
 * Portable TrackSelection.contains on already-extracted track ids (no reflection).
 */
public final class TrackContainsRules {
  private TrackContainsRules() {}

  public static boolean contains(int[] ids, int target) {
    if (target == -1) return true;
    if (ids == null) return false;
    for (int id : ids) if (id == target) return true;
    return false;
  }
}

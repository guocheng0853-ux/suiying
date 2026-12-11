package com.guocheng.mediapocket.magnetpick;

/** MagnetPickRules for the APK via {@link rustanything.MagnetpickRsNative} (ADR-010). */
public final class MagnetPickRules {
  private MagnetPickRules() {}

  public static int pick(boolean[] video, int[] gotNumber, int[] gotSeason, long[] sizes, int wantNumber, int wantSeason) {
    if (video == null || gotNumber == null || gotSeason == null || sizes == null) throw new NullPointerException();
    return rustanything.MagnetpickRsNative.call_pick(video, gotNumber, gotSeason, sizes, wantNumber, wantSeason);
  }
}

package com.guocheng.mediapocket.embycuenext;

/** EmbyCueNextRules for the APK via {@link rustanything.EmbycuenextRsNative} (ADR-010). */
public final class EmbyCueNextRules {
  private EmbyCueNextRules() {}

  public static String[] withoutResume(String[] resumeIds, String[] nextIds) {
    return rustanything.EmbycuenextRsNative.call_withoutResume(
        resumeIds == null ? new String[0] : resumeIds,
        nextIds == null ? new String[0] : nextIds);
  }
}

package com.guocheng.mediapocket.subtitlevlc;

/** SubtitleVlcRules for the APK via {@link rustanything.SubtitleVlcRsNative} (ADR-010). */
public final class SubtitleVlcRules {
  private SubtitleVlcRules() {}

  public static final int[] REL_SIZE = {20, 16, 13, 10};

  public static String[] options(int sizeIndex, String look, int colorRgb24, boolean bold, int liftDp) {
    return rustanything.SubtitleVlcRsNative.call_options(sizeIndex, look, colorRgb24, bold, liftDp);
  }

  public static String[] global(int sizeIndex, String look, int colorRgb24, boolean bold, int liftDp) {
    return rustanything.SubtitleVlcRsNative.call_global(sizeIndex, look, colorRgb24, bold, liftDp);
  }

  public static String[] media(int sizeIndex, String look, int colorRgb24, boolean bold, int liftDp) {
    return rustanything.SubtitleVlcRsNative.call_media(sizeIndex, look, colorRgb24, bold, liftDp);
  }

  public static String signature(int sizeIndex, String look, int colorRgb24, boolean bold, int liftDp) {
    return rustanything.SubtitleVlcRsNative.call_signature(sizeIndex, look, colorRgb24, bold, liftDp);
  }
}

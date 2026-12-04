package com.guocheng.mediapocket.levelicon;

/** LevelIconGeometryRules for the APK via {@link rustanything.LeveliconRsNative} (ADR-010). */
public final class LevelIconGeometryRules {
  private LevelIconGeometryRules() {}

  public static final int MUTE = 1, LOW = 2, MID = 3, HIGH = 4, SUN = 5;
  public static final int OP_FILL = 1, OP_STROKE = 2, OP_CIRCLE = 3, OP_LINE = 4;

  public static int volume(int percent) {
    return rustanything.LeveliconRsNative.call_volume(percent);
  }

  @SuppressWarnings("unchecked")
  public static float[][] drawOps(int type) {
    return (float[][])
        rustanything.LeveliconRsNative.invoke(
            "drawOps", new rustanything.RustAnythingJson.TypeRef<float[][]>() {}.type(), type);
  }
}

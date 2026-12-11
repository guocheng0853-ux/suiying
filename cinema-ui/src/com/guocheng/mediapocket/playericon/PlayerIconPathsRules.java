package com.guocheng.mediapocket.playericon;

/** PlayerIconPathsRules for the APK via {@link rustanything.PlayericonRsNative} (ADR-010). */
public final class PlayerIconPathsRules {
  private PlayerIconPathsRules() {}

  public static final float BOX = 24f, STROKE = 2f;
  public static final int POLY = 1,
      FILL = 2,
      ROUND = 3,
      FILL_ROUND = 4,
      OVAL = 5,
      FILL_OVAL = 6,
      TEXT = 7;

  @SuppressWarnings("unchecked")
  public static float[][] shapes(int type) {
    return (float[][])
        rustanything.PlayericonRsNative.invoke(
            "shapes", new rustanything.RustAnythingJson.TypeRef<float[][]>() {}.type(), type);
  }

  public static String[] shapeTexts(int type) {
    return rustanything.PlayericonRsNative.call_shapeTexts(type);
  }

  public static int direction(int type) {
    return rustanything.PlayericonRsNative.call_direction(type);
  }

  public static boolean externalArrow(int type) {
    return rustanything.PlayericonRsNative.call_externalArrow(type);
  }

  public static boolean insideBox(int type) {
    return rustanything.PlayericonRsNative.call_insideBox(type);
  }
}

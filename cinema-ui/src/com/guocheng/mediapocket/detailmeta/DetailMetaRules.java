package com.guocheng.mediapocket.detailmeta;

/** DetailMetaRules for the APK via {@link rustanything.DetailmetaRsNative} (ADR-010). */
public final class DetailMetaRules {
  private DetailMetaRules() {}

  public static String infoLine(String rating, String date, String runtime) {
    if (rating == null) rating = "";
    if (date == null) date = "";
    if (runtime == null) runtime = "";
    return rustanything.DetailmetaRsNative.call_infoLine(rating, date, runtime);
  }

  public static boolean usefulFlat(String name, String description) {
    if (name == null) name = "";
    if (description == null) description = "";
    return rustanything.DetailmetaRsNative.call_usefulFlat(name, description);
  }
}

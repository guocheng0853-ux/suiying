package com.guocheng.mediapocket.contentkind;

/** ContentKindRules for the APK via {@link rustanything.ContentkindRsNative} (ADR-010). */
public final class ContentKindRules {
  private ContentKindRules() {}

  public static String kind(byte[] bytes) {
    if (bytes == null) return "empty";
    return (String) rustanything.ContentkindRsNative.invoke(
        "kind", new rustanything.RustAnythingJson.TypeRef<String>() {}.type(), bytes);
  }
}

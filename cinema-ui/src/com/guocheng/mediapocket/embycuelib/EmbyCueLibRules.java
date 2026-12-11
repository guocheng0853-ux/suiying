package com.guocheng.mediapocket.embycuelib;

/** EmbyCueLibRules for the APK via {@link rustanything.EmbycuelibRsNative} (ADR-010). */
public final class EmbyCueLibRules {
  private EmbyCueLibRules() {}

  public static boolean hidden(String[] ids, String libraryId) {
    return (Boolean)
        rustanything.EmbycuelibRsNative.invoke(
            "hidden",
            new rustanything.RustAnythingJson.TypeRef<Boolean>() {}.type(),
            ids,
            libraryId);
  }

  public static String[] toggleHidden(String[] hidden, String libraryId) {
    return (String[])
        rustanything.EmbycuelibRsNative.invoke(
            "toggleHidden",
            new rustanything.RustAnythingJson.TypeRef<String[]>() {}.type(),
            hidden,
            libraryId);
  }

  public static String[] backupLines(String text) {
    return (String[])
        rustanything.EmbycuelibRsNative.invoke(
            "backupLines",
            new rustanything.RustAnythingJson.TypeRef<String[]>() {}.type(),
            text);
  }

  public static boolean retryable(String rootClass, String message) {
    return (Boolean)
        rustanything.EmbycuelibRsNative.invoke(
            "retryable",
            new rustanything.RustAnythingJson.TypeRef<Boolean>() {}.type(),
            rootClass,
            message);
  }
}

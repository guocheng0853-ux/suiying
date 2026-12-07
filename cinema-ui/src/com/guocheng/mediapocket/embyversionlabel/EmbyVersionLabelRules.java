package com.guocheng.mediapocket.embyversionlabel;

/** EmbyVersionLabelRules for the APK via {@link rustanything.EmbyversionlabelRsNative} (ADR-010). */
public final class EmbyVersionLabelRules {
  private EmbyVersionLabelRules() {}

  public static String fileName(String path) {
    return rustanything.EmbyversionlabelRsNative.call_fileName(path == null ? "" : path);
  }

  public static String versionLabel(
      String name, String path, String container, int ordinal, String dolbyTag) {
    return rustanything.EmbyversionlabelRsNative.call_versionLabel(
        name == null ? "" : name,
        path == null ? "" : path,
        container == null ? "" : container,
        ordinal,
        dolbyTag == null ? "" : dolbyTag);
  }
}

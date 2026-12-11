package com.guocheng.mediapocket.embycuehome;

/** EmbyCueHomeRules for the APK via {@link rustanything.EmbycuehomeRsNative} (ADR-010). */
public final class EmbyCueHomeRules {
  private EmbyCueHomeRules() {}

  public static String sectionKey(
      boolean typeIsNumber, int typeNum, String type, String section, String name, String id) {
    return rustanything.EmbycuehomeRsNative.call_sectionKey(
        typeIsNumber,
        typeNum,
        type == null ? "" : type,
        section == null ? "" : section,
        name == null ? "" : name,
        id == null ? "" : id);
  }

  public static String[] homeOrder(String[] keys) {
    return rustanything.EmbycuehomeRsNative.call_homeOrder(keys == null ? new String[0] : keys);
  }
}

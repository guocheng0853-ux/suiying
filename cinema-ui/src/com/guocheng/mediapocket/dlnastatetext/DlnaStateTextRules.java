package com.guocheng.mediapocket.dlnastatetext;

/** DlnaStateTextRules for the APK via {@link rustanything.DlnastatetextRsNative} (ADR-010). */
public final class DlnaStateTextRules {
  private DlnaStateTextRules() {}

  public static String stateText(String state) {
    return rustanything.DlnastatetextRsNative.call_stateText(state == null ? "" : state);
  }
}

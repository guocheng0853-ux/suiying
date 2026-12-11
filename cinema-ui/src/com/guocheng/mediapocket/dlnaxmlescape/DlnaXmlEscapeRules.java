package com.guocheng.mediapocket.dlnaxmlescape;

/** DlnaXmlEscapeRules for the APK via {@link rustanything.DlnaxmlescapeRsNative} (ADR-010). */
public final class DlnaXmlEscapeRules {
  private DlnaXmlEscapeRules() {}

  public static String escape(String s) {
    return rustanything.DlnaxmlescapeRsNative.call_escape(s == null ? "" : s);
  }
}

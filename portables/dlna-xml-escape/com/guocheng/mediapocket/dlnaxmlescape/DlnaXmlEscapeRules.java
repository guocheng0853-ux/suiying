package com.guocheng.mediapocket.dlnaxmlescape;

/** Portable DlnaClient.escape: XML text and attribute escaping for the DIDL-Lite and SOAP bodies. */
public final class DlnaXmlEscapeRules {
  private DlnaXmlEscapeRules() {}

  public static String escape(String s) {
    return s.replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&apos;");
  }
}

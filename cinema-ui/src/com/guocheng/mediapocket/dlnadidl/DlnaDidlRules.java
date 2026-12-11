package com.guocheng.mediapocket.dlnadidl;

/** DlnaDidlRules for the APK via {@link rustanything.DlnadidlRsNative} (ADR-010). The caller passes the MIME type. */
public final class DlnaDidlRules {
  private DlnaDidlRules() {}

  public static String didl(String url, String title, String mime) {
    if (url == null || title == null || mime == null) throw new NullPointerException();
    return rustanything.DlnadidlRsNative.call_didl(url, title, mime);
  }
}

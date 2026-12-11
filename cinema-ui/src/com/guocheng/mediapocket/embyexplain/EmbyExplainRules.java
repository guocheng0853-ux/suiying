package com.guocheng.mediapocket.embyexplain;

/** EmbyExplainRules for the APK via {@link rustanything.EmbyexplainRsNative} (ADR-010). */
public final class EmbyExplainRules {
  public static final String CLIENT_ERROR = "EMBY_CLIENT ";

  private EmbyExplainRules() {}

  public static String clientNotice(String raw) {
    return rustanything.EmbyexplainRsNative.call_clientNotice(raw == null ? "" : raw);
  }

  public static String explain(
      boolean isNull,
      boolean illegalArg,
      String illegalMsg,
      boolean timeout,
      boolean unknownHost,
      boolean connect,
      boolean ssl,
      String message) {
    return rustanything.EmbyexplainRsNative.call_explain(
        isNull,
        illegalArg,
        illegalMsg == null ? "" : illegalMsg,
        timeout,
        unknownHost,
        connect,
        ssl,
        message == null ? "" : message);
  }
}

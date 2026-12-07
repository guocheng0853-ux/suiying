package com.guocheng.mediapocket.embytext;

/** EmbyTextRules for the APK via {@link rustanything.EmbytextRsNative} (ADR-010). */
public final class EmbyTextRules {
  public static final String CLIENT = "MediaPocket";
  public static final String OFFICIAL_CLIENT = "Emby";
  public static final String CLIENT_ERROR = "EMBY_CLIENT ";
  public static final long TICKS_PER_MS = 10000L;
  public static final long PLAYED_TAIL_TICKS = 30L * 10000000L;

  private EmbyTextRules() {}

  public static String clean(String v) {
    return (String)
        rustanything.EmbytextRsNative.invoke(
            "clean", new rustanything.RustAnythingJson.TypeRef<String>() {}.type(), v);
  }

  public static boolean clientRejected(int code, String body) {
    return (Boolean)
        rustanything.EmbytextRsNative.invoke(
            "clientRejected",
            new rustanything.RustAnythingJson.TypeRef<Boolean>() {}.type(),
            code,
            body);
  }

  public static String nextClient(String current) {
    return (String)
        rustanything.EmbytextRsNative.invoke(
            "nextClient",
            new rustanything.RustAnythingJson.TypeRef<String>() {}.type(),
            current);
  }

  public static String clientNotice(String raw) {
    return (String)
        rustanything.EmbytextRsNative.invoke(
            "clientNotice",
            new rustanything.RustAnythingJson.TypeRef<String>() {}.type(),
            raw);
  }

  public static String loginPassword(boolean editing, String typed, String saved) {
    return (String)
        rustanything.EmbytextRsNative.invoke(
            "loginPassword",
            new rustanything.RustAnythingJson.TypeRef<String>() {}.type(),
            editing,
            typed,
            saved);
  }

  public static String passwordHint(boolean editing) {
    return rustanything.EmbytextRsNative.call_passwordHint(editing);
  }

  public static String serverHint() {
    return rustanything.EmbytextRsNative.call_serverHint();
  }

  public static String enc(String s) {
    return (String)
        rustanything.EmbytextRsNative.invoke(
            "enc", new rustanything.RustAnythingJson.TypeRef<String>() {}.type(), s);
  }

  public static String withKey(String url, String token) {
    return (String)
        rustanything.EmbytextRsNative.invoke(
            "withKey",
            new rustanything.RustAnythingJson.TypeRef<String>() {}.type(),
            url,
            token);
  }

  public static int roundUp100(int px) {
    return rustanything.EmbytextRsNative.call_roundUp100(px);
  }

  public static long msToTicks(long ms) {
    return rustanything.EmbytextRsNative.call_msToTicks(ms);
  }

  public static long ticksToMs(long ticks) {
    return rustanything.EmbytextRsNative.call_ticksToMs(ticks);
  }

  public static boolean played(long positionTicks, long runtimeTicks) {
    return rustanything.EmbytextRsNative.call_played(positionTicks, runtimeTicks);
  }

  public static String progressKey(String session, boolean paused, long positionTicks) {
    return (String)
        rustanything.EmbytextRsNative.invoke(
            "progressKey",
            new rustanything.RustAnythingJson.TypeRef<String>() {}.type(),
            session,
            paused,
            positionTicks);
  }

  public static boolean sameProgress(String previous, String next) {
    return (Boolean)
        rustanything.EmbytextRsNative.invoke(
            "sameProgress",
            new rustanything.RustAnythingJson.TypeRef<Boolean>() {}.type(),
            previous,
            next);
  }

  public static boolean staticUrl(String url) {
    return (Boolean)
        rustanything.EmbytextRsNative.invoke(
            "staticUrl",
            new rustanything.RustAnythingJson.TypeRef<Boolean>() {}.type(),
            url);
  }

  public static String subtitleExt(String codec) {
    return (String)
        rustanything.EmbytextRsNative.invoke(
            "subtitleExt",
            new rustanything.RustAnythingJson.TypeRef<String>() {}.type(),
            codec);
  }
}

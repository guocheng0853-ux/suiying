package com.guocheng.mediapocket.onlinesubtitle;

/** OnlineSubtitleRules for the APK via {@link rustanything.OnlinesubtitleRsNative} (ADR-010). */
public final class OnlineSubtitleRules {
  private OnlineSubtitleRules() {}

  public static final String ASSRT = "https://api.assrt.net/v1/sub/search";
  public static final String ASSRT_DETAIL = "https://api.assrt.net/v1/sub/detail";
  public static final String OPEN = "https://api.opensubtitles.com/api/v1/subtitles";
  public static final String OPEN_DOWNLOAD = "https://api.opensubtitles.com/api/v1/downloads";
  public static final String XUNLEI = "https://api-shoulei-ssl.xunlei.com/oracle/subtitle";
  public static final String UA = "suiying/0.1.89";

  public static boolean assrtReady(String token) {
    return rustanything.OnlinesubtitleRsNative.call_assrtReady(token == null ? "" : token);
  }

  public static boolean openReady(String key) {
    return rustanything.OnlinesubtitleRsNative.call_openReady(key == null ? "" : key);
  }

  public static String missing(String assrt, String open) {
    return (String)
        rustanything.OnlinesubtitleRsNative.invoke(
            "missing",
            new rustanything.RustAnythingJson.TypeRef<String>() {}.type(),
            assrt == null ? "" : assrt,
            open == null ? "" : open);
  }

  public static String enc(String raw) {
    return rustanything.OnlinesubtitleRsNative.call_enc(raw == null ? "" : raw);
  }

  public static String assrtSearch(String token, String query) {
    return rustanything.OnlinesubtitleRsNative.call_assrtSearch(
        token == null ? "" : token, query == null ? "" : query);
  }

  public static String assrtDetail(String token, long id) {
    return rustanything.OnlinesubtitleRsNative.call_assrtDetail(token == null ? "" : token, id);
  }

  public static String openSearch(String query) {
    return rustanything.OnlinesubtitleRsNative.call_openSearch(query == null ? "" : query);
  }

  public static String xunleiSearch(String name) {
    return rustanything.OnlinesubtitleRsNative.call_xunleiSearch(name == null ? "" : name);
  }

  public static String joinLangs(String[] a, String sep) {
    return rustanything.OnlinesubtitleRsNative.call_joinLangs(
        a == null ? new String[0] : a, sep == null ? "" : sep);
  }

  public static String folder(String title) {
    return rustanything.OnlinesubtitleRsNative.call_folder(title == null ? "" : title);
  }

  public static String file(String name, byte[] content) {
    return (String)
        rustanything.OnlinesubtitleRsNative.invoke(
            "file",
            new rustanything.RustAnythingJson.TypeRef<String>() {}.type(),
            name == null ? "" : name,
            content);
  }

  public static String extOf(byte[] b) {
    return (String)
        rustanything.OnlinesubtitleRsNative.invoke(
            "extOf", new rustanything.RustAnythingJson.TypeRef<String>() {}.type(), b);
  }

  public static String osMessage(String raw) {
    return rustanything.OnlinesubtitleRsNative.call_osMessage(raw == null ? "" : raw);
  }

  public static String choice(String source, long id, long fileId) {
    return rustanything.OnlinesubtitleRsNative.call_choice(
        source == null ? "" : source, id, fileId);
  }
}

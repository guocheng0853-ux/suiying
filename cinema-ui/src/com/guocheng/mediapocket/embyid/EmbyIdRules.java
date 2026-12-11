package com.guocheng.mediapocket.embyid;

/** EmbyIdRules for the APK via {@link rustanything.EmbyidRsNative} (ADR-010). */
public final class EmbyIdRules {
  private EmbyIdRules() {}

  public static String watchId(String serverId, String itemId) {
    return rustanything.EmbyidRsNative.call_watchId(
        serverId == null ? "" : serverId, itemId == null ? "" : itemId);
  }

  public static boolean isEmbyId(String id) {
    return id != null && rustanything.EmbyidRsNative.call_isEmbyId(id);
  }

  public static String itemOf(String watchId) {
    if (watchId == null) return "";
    return rustanything.EmbyidRsNative.call_itemOf(watchId);
  }

  public static String serverOf(String watchId) {
    if (watchId == null) return "";
    return rustanything.EmbyidRsNative.call_serverOf(watchId);
  }

  public static boolean isEmbyHistory(boolean hasEmbyServer, String id) {
    return rustanything.EmbyidRsNative.call_isEmbyHistory(hasEmbyServer, id == null ? "" : id);
  }
}

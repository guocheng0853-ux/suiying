package com.guocheng.mediapocket.embyid;

/**
 * Portable Emby watch-id helpers ({@code emby:server:item}). Used by history continue-watching
 * gates when Shared Emby servers recycle numeric item ids.
 */
public final class EmbyIdRules {
  private EmbyIdRules() {}

  public static String watchId(String serverId, String itemId) {
    return "emby:" + (serverId == null ? "" : serverId) + ":" + (itemId == null ? "" : itemId);
  }

  /** {@code emby:<server>:<item…>} with at least three colon-split parts. */
  public static boolean isEmbyId(String id) {
    return id != null && id.startsWith("emby:") && id.split(":").length >= 3;
  }

  public static String itemOf(String watchId) {
    if (!isEmbyId(watchId)) return "";
    String[] p = watchId.split(":", 3);
    return p.length < 3 ? "" : p[2];
  }

  public static String serverOf(String watchId) {
    if (!isEmbyId(watchId)) return "";
    String[] p = watchId.split(":", 3);
    return p.length < 3 ? "" : p[1];
  }

  /**
   * True when a history/continue row should be treated as Emby (has {@code emby.server} flag or an
   * emby: watch id).
   */
  public static boolean isEmbyHistory(boolean hasEmbyServer, String id) {
    return hasEmbyServer || isEmbyId(id);
  }
}

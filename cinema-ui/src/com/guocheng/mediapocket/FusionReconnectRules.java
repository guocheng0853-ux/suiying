package com.guocheng.mediapocket;

import java.util.*;

/**
 * 影视仓开播失败或中途断流后的自动重连。不依赖 Android。
 * 标量逻辑走 {@link com.guocheng.mediapocket.fusionreconnect.FusionReconnectRules}（JNI）；
 * Route 列表辅助走 {@link com.guocheng.mediapocket.fusionrerooutes.FusionRerooutesRules}。
 */
final class FusionReconnectRules {
  private FusionReconnectRules() {}

  static final int SAME_MAX = com.guocheng.mediapocket.fusionreconnect.FusionReconnectRules.SAME_MAX;
  static final int ALT_MAX = com.guocheng.mediapocket.fusionreconnect.FusionReconnectRules.ALT_MAX;
  static final int TOTAL_MAX = com.guocheng.mediapocket.fusionreconnect.FusionReconnectRules.TOTAL_MAX;
  static final long MIN_PLAYED_MS =
      com.guocheng.mediapocket.fusionreconnect.FusionReconnectRules.MIN_PLAYED_MS;
  static final long RESET_AFTER_MS =
      com.guocheng.mediapocket.fusionreconnect.FusionReconnectRules.RESET_AFTER_MS;
  static final int NONE = com.guocheng.mediapocket.fusionreconnect.FusionReconnectRules.NONE;
  static final int SAME = com.guocheng.mediapocket.fusionreconnect.FusionReconnectRules.SAME;
  static final int ALT = com.guocheng.mediapocket.fusionreconnect.FusionReconnectRules.ALT;
  static final long GRACE_MS = com.guocheng.mediapocket.fusionreconnect.FusionReconnectRules.GRACE_MS;

  static boolean route(String config, String site, String flag, String value, String embyItem) {
    return com.guocheng.mediapocket.fusionreconnect.FusionReconnectRules.route(
        config, site, flag, value, embyItem);
  }

  static List<FusionPlaybackRules.Route> sameDetailRoutes(
      List<FusionPlaybackRules.Route> choices, String wanted, String title, boolean episodic) {
    return toRoutes(
        com.guocheng.mediapocket.fusionrerooutes.FusionRerooutesRules.sameDetailRoutes(
            fromRoutes(choices), wanted, title, episodic));
  }

  static String routeKey(FusionPlaybackRules.Route route) {
    return route.flag + "\n" + route.value;
  }

  static FusionPlaybackRules.Route refreshSameRoute(
      FusionPlaybackRules.Route original, List<FusionPlaybackRules.Route> refreshed) {
    String[][] rows =
        com.guocheng.mediapocket.fusionrerooutes.FusionRerooutesRules.refreshSameRoute(
            original.flag, original.name, original.value, fromRoutes(refreshed));
    if (rows == null || rows.length == 0 || rows[0] == null || rows[0].length < 3)
      return original;
    return new FusionPlaybackRules.Route(rows[0][0], rows[0][1], rows[0][2]);
  }

  static List<FusionPlaybackRules.Route> alternatives(
      List<FusionPlaybackRules.Route> refreshed, String currentFlag) {
    return toRoutes(
        com.guocheng.mediapocket.fusionrerooutes.FusionRerooutesRules.alternatives(
            fromRoutes(refreshed), currentFlag));
  }

  private static String[][] fromRoutes(List<FusionPlaybackRules.Route> routes) {
    if (routes == null) return new String[0][];
    String[][] out = new String[routes.size()][];
    for (int i = 0; i < routes.size(); i++) {
      FusionPlaybackRules.Route r = routes.get(i);
      out[i] = new String[] {r.flag, r.name, r.value};
    }
    return out;
  }

  private static List<FusionPlaybackRules.Route> toRoutes(String[][] rows) {
    ArrayList<FusionPlaybackRules.Route> out = new ArrayList<>();
    if (rows == null) return out;
    for (String[] row : rows) {
      if (row == null || row.length < 3) continue;
      out.add(new FusionPlaybackRules.Route(row[0], row[1], row[2]));
    }
    return out;
  }

  static long playedMs(long resumePos, long lastPos) {
    return com.guocheng.mediapocket.fusionreconnect.FusionReconnectRules.playedMs(resumePos, lastPos);
  }

  static boolean holdOff(long nowMs, long graceUntilMs) {
    return com.guocheng.mediapocket.fusionreconnect.FusionReconnectRules.holdOff(nowMs, graceUntilMs);
  }

  static boolean eligible(
      boolean enabled, boolean route, boolean failure, boolean active, boolean blocked, int total) {
    return com.guocheng.mediapocket.fusionreconnect.FusionReconnectRules.eligible(
        enabled, route, failure, active, blocked, total);
  }

  static int next(int same, int altTried, int altCount, int total) {
    return com.guocheng.mediapocket.fusionreconnect.FusionReconnectRules.next(
        same, altTried, altCount, total);
  }

  static boolean settled(long positionMs, long attemptPositionMs) {
    return com.guocheng.mediapocket.fusionreconnect.FusionReconnectRules.settled(
        positionMs, attemptPositionMs);
  }

  static String title() {
    return com.guocheng.mediapocket.fusionreconnect.FusionReconnectRules.title();
  }

  static String hint(int step, int same, String flag) {
    return com.guocheng.mediapocket.fusionreconnect.FusionReconnectRules.hint(step, same, flag);
  }

  static String resumed(long positionMs) {
    return com.guocheng.mediapocket.fusionreconnect.FusionReconnectRules.resumed(
        PlaybackEndRules.mmss(positionMs));
  }

  static String exhausted() {
    return com.guocheng.mediapocket.fusionreconnect.FusionReconnectRules.exhausted();
  }
}

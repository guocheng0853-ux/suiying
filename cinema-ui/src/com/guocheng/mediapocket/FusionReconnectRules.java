package com.guocheng.mediapocket;

import java.util.*;

/**
 * 影视仓开播失败或中途断流后的自动重连。不依赖 Android。
 * 标量逻辑走 {@link com.guocheng.mediapocket.fusionreconnect.FusionReconnectRules}（JNI）；
 * Route 列表辅助仍留 Java。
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
    if (!episodic) return choices;
    ArrayList<FusionPlaybackRules.Route> out = new ArrayList<>();
    FusionPlaybackRules.Episode expected = FusionPlaybackRules.episode(wanted, "");
    for (FusionPlaybackRules.Route route : choices) {
      FusionPlaybackRules.Episode actual =
          FusionPlaybackRules.episode(route.name, route.flag + " " + title);
      if (expected.season >= 0 && actual.season >= 0 && expected.season != actual.season) continue;
      if (expected.number > 0 && actual.number > 0) {
        if (expected.number == actual.number) out.add(route);
      } else if (!wanted.isEmpty()
          && FusionPlaybackRules.episodeKey(wanted)
              .equals(FusionPlaybackRules.episodeKey(route.name))) {
        out.add(route);
      }
    }
    return out;
  }

  static String routeKey(FusionPlaybackRules.Route route) {
    return route.flag + "\n" + route.value;
  }

  static FusionPlaybackRules.Route refreshSameRoute(
      FusionPlaybackRules.Route original, List<FusionPlaybackRules.Route> refreshed) {
    FusionPlaybackRules.Route match = null;
    for (FusionPlaybackRules.Route candidate : refreshed) {
      if (!original.flag.equals(candidate.flag)
          || !com.guocheng.mediapocket.fusionreconnect.FusionReconnectRules.usable(candidate.value))
        continue;
      if (match != null && !match.value.equals(candidate.value)) return original;
      match = candidate;
    }
    return match == null ? original : match;
  }

  static List<FusionPlaybackRules.Route> alternatives(
      List<FusionPlaybackRules.Route> refreshed, String currentFlag) {
    ArrayList<FusionPlaybackRules.Route> out = new ArrayList<>();
    Set<String> seen = new HashSet<>();
    for (FusionPlaybackRules.Route candidate : refreshed) {
      if (currentFlag.equals(candidate.flag)
          || !com.guocheng.mediapocket.fusionreconnect.FusionReconnectRules.usable(candidate.value)
          || !seen.add(routeKey(candidate))) continue;
      out.add(candidate);
      if (out.size() == ALT_MAX) break;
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

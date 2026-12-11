package com.guocheng.mediapocket;

/**
 * Emby 自动恢复门面。纯逻辑在 {@link
 * com.guocheng.mediapocket.embyrecovery.EmbyRecoveryRules}（rust-anything 可移植单元）。
 */
final class EmbyRecoveryRules {
  static final String COUNT = com.guocheng.mediapocket.embyrecovery.EmbyRecoveryRules.COUNT;
  static final String ITEM = com.guocheng.mediapocket.embyrecovery.EmbyRecoveryRules.ITEM;
  static final String RESUMED = com.guocheng.mediapocket.embyrecovery.EmbyRecoveryRules.RESUMED;

  private EmbyRecoveryRules() {}

  static boolean eligible(
      boolean enabled,
      boolean emby,
      boolean failure,
      boolean active,
      boolean blocked,
      int count,
      String raw) {
    return com.guocheng.mediapocket.embyrecovery.EmbyRecoveryRules.eligible(
        enabled, emby, failure, active, blocked, count, raw);
  }

  static int carry(boolean replace, String previous, String next, int count) {
    return com.guocheng.mediapocket.embyrecovery.EmbyRecoveryRules.carry(
        replace, previous, next, count);
  }

  static int afterCancel(boolean pending, boolean interrupted, int count) {
    return com.guocheng.mediapocket.embyrecovery.EmbyRecoveryRules.afterCancel(
        pending, interrupted, count);
  }

  static boolean keepMedia3(boolean inMedia3, boolean replace, String current, String next) {
    return com.guocheng.mediapocket.embyrecovery.EmbyRecoveryRules.keepMedia3(
        inMedia3, replace, current, next);
  }

  static int resume(int current, long retained, long initial) {
    return com.guocheng.mediapocket.embyrecovery.EmbyRecoveryRules.resume(
        current, retained, initial);
  }
}
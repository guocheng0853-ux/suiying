package com.guocheng.mediapocket;

/**
 * 设置分组门面。纯逻辑在 {@link com.guocheng.mediapocket.settings.SettingsRules}（rust-anything
 * 可移植单元）。
 */
final class SettingsRules {
  private SettingsRules() {}

  static final String[] GROUPS = com.guocheng.mediapocket.settings.SettingsRules.GROUPS;
  static final String[][] RULES = com.guocheng.mediapocket.settings.SettingsRules.RULES;

  static String counts(int servers, int favorites, int offline) {
    return com.guocheng.mediapocket.settings.SettingsRules.counts(servers, favorites, offline);
  }

  static boolean sameCounts(String built, String now) {
    return com.guocheng.mediapocket.settings.SettingsRules.sameCounts(built, now);
  }

  static int[] place(String label) {
    return com.guocheng.mediapocket.settings.SettingsRules.place(label);
  }

  static String[] toggle(String label) {
    return com.guocheng.mediapocket.settings.SettingsRules.toggle(label);
  }

  static String[] split(String label) {
    return com.guocheng.mediapocket.settings.SettingsRules.split(label);
  }
}

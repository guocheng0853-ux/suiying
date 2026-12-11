package com.guocheng.mediapocket.installdefaults;

/**
 * Appearance triad: clay / gold / system. {@code chooseFlat} returns {@code
 * [writeProvider, writeAppearance, appearance]} as strings {@code "0"|"1"} plus the appearance id.
 */
public final class InstallDefaultsRules {
  private InstallDefaultsRules() {}

  public static final String SYSTEM = "system", CLAY = "clay", GOLD = "gold";

  public static String normalize(String stored) {
    if (stored == null) return SYSTEM;
    switch (stored) {
      case CLAY:
      case "light":
        return CLAY;
      case GOLD:
      case "dark":
        return GOLD;
      default:
        return SYSTEM;
    }
  }

  public static String effective(String stored, boolean systemNight) {
    String n = normalize(stored);
    return SYSTEM.equals(n) ? (systemNight ? GOLD : CLAY) : n;
  }

  public static String[] chooseFlat(boolean alreadyUsed, String currentAppearance) {
    String n = normalize(currentAppearance);
    if (alreadyUsed) {
      boolean write = currentAppearance == null || !n.equals(currentAppearance);
      return new String[] {"0", write ? "1" : "0", n};
    }
    return new String[] {"1", "1", SYSTEM};
  }

  public static String label(String stored, boolean systemNight) {
    String n = normalize(stored), e = effective(stored, systemNight);
    String name = CLAY.equals(e) ? "暖白陶土" : "影院暗金";
    return SYSTEM.equals(n) ? "跟随系统 · 当前" + name : name;
  }
}

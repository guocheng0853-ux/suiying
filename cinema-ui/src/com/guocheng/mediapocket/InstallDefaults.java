package com.guocheng.mediapocket;

/**
 * Appearance triad: clay / gold / system. Logic lives in {@link
 * com.guocheng.mediapocket.installdefaults.InstallDefaultsRules} (JNI).
 */
final class InstallDefaults {
  private InstallDefaults() {}

  static final String SYSTEM = com.guocheng.mediapocket.installdefaults.InstallDefaultsRules.SYSTEM,
      CLAY = com.guocheng.mediapocket.installdefaults.InstallDefaultsRules.CLAY,
      GOLD = com.guocheng.mediapocket.installdefaults.InstallDefaultsRules.GOLD;

  static final class Choice {
    final boolean writeProvider, writeAppearance;
    final String appearance;

    Choice(boolean writeProvider, boolean writeAppearance, String appearance) {
      this.writeProvider = writeProvider;
      this.writeAppearance = writeAppearance;
      this.appearance =
          com.guocheng.mediapocket.installdefaults.InstallDefaultsRules.normalize(appearance);
    }
  }

  static String normalize(String stored) {
    return com.guocheng.mediapocket.installdefaults.InstallDefaultsRules.normalize(stored);
  }

  static String effective(String stored, boolean systemNight) {
    return com.guocheng.mediapocket.installdefaults.InstallDefaultsRules.effective(
        stored, systemNight);
  }

  static Choice choose(boolean alreadyUsed, String currentAppearance) {
    // Preserve null semantics for writeAppearance before coercing for JNI.
    boolean nullAppearance = currentAppearance == null;
    String[] flat =
        com.guocheng.mediapocket.installdefaults.InstallDefaultsRules.chooseFlat(
            alreadyUsed, currentAppearance == null ? "" : currentAppearance);
    boolean writeProvider = "1".equals(flat[0]);
    boolean writeAppearance =
        alreadyUsed && nullAppearance ? true : "1".equals(flat[1]);
    return new Choice(writeProvider, writeAppearance, flat[2]);
  }

  static String label(String stored, boolean systemNight) {
    return com.guocheng.mediapocket.installdefaults.InstallDefaultsRules.label(
        stored, systemNight);
  }
}

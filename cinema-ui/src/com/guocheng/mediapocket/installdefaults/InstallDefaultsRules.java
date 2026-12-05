package com.guocheng.mediapocket.installdefaults;

/** InstallDefaultsRules for the APK via {@link rustanything.InstalldefaultsRsNative} (ADR-010). */
public final class InstallDefaultsRules {
  private InstallDefaultsRules() {}

  public static final String SYSTEM = "system", CLAY = "clay", GOLD = "gold";

  public static String normalize(String stored) {
    if (stored == null) return SYSTEM;
    return rustanything.InstalldefaultsRsNative.call_normalize(stored);
  }

  public static String effective(String stored, boolean systemNight) {
    if (stored == null) stored = "";
    return rustanything.InstalldefaultsRsNative.call_effective(stored, systemNight);
  }

  public static String[] chooseFlat(boolean alreadyUsed, String currentAppearance) {
    if (currentAppearance == null) currentAppearance = "";
    // Java null currentAppearance ⇒ writeAppearance; empty string matches that for normalize≠.
    // Re-apply null semantics: alreadyUsed && original null ⇒ write.
    return rustanything.InstalldefaultsRsNative.call_chooseFlat(alreadyUsed, currentAppearance);
  }

  public static String label(String stored, boolean systemNight) {
    if (stored == null) stored = "";
    return rustanything.InstalldefaultsRsNative.call_label(stored, systemNight);
  }
}

package com.guocheng.mediapocket.backupsummary;

/** BackupSummaryRules for the APK via {@link rustanything.BackupsummaryRsNative} (ADR-010). */
public final class BackupSummaryRules {
  private BackupSummaryRules() {}

  public static int cellArrayLen(String cellV) {
    return rustanything.BackupsummaryRsNative.call_cellArrayLen(cellV == null ? "" : cellV);
  }

  public static String openError(String app, boolean hasPrefs, int format, int maxFormat) {
    return rustanything.BackupsummaryRsNative.call_openError(
        app == null ? "" : app, hasPrefs, format, maxFormat);
  }

  public static String summary(
      String version, int keys, int favorites, int history, int embyServers, boolean secrets) {
    return rustanything.BackupsummaryRsNative.call_summary(
        version == null ? "" : version, keys, favorites, history, embyServers, secrets);
  }
}

package com.guocheng.mediapocket.backupjson;

/** BackupJsonRules for the APK via {@link rustanything.BackupjsonRsNative} (ADR-010). */
public final class BackupJsonRules {
  private BackupJsonRules() {}

  public static boolean secretField(String k) {
    if (k == null) return false;
    return rustanything.BackupjsonRsNative.call_secretField(k);
  }

  public static String stripJson(String s) {
    if (s == null) return null;
    return rustanything.BackupjsonRsNative.call_stripJson(s);
  }

  public static String mergeSecrets(String incoming, String current) {
    if (incoming == null || current == null) return incoming;
    return rustanything.BackupjsonRsNative.call_mergeSecrets(incoming, current);
  }

  public static boolean sealed(String text) {
    if (text == null) return false;
    return rustanything.BackupjsonRsNative.call_sealed(text);
  }
}

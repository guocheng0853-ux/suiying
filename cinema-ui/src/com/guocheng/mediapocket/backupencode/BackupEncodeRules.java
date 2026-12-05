package com.guocheng.mediapocket.backupencode;

/** BackupEncodeRules for the APK via {@link rustanything.BackupencodeRsNative} (ADR-010). */
public final class BackupEncodeRules {
  private BackupEncodeRules() {}

  public static boolean includeKey(boolean withSecrets, boolean secretKey, boolean keyDirty) {
    return rustanything.BackupencodeRsNative.call_includeKey(withSecrets, secretKey, keyDirty);
  }

  public static String sealPasswordFault(String password) {
    return rustanything.BackupencodeRsNative.call_sealPasswordFault(
        password == null ? "" : password);
  }

  public static String unsealPasswordFault(String password) {
    return rustanything.BackupencodeRsNative.call_unsealPasswordFault(
        password == null ? "" : password);
  }

  public static String sealIterFault(int iter) {
    return rustanything.BackupencodeRsNative.call_sealIterFault(iter);
  }
}

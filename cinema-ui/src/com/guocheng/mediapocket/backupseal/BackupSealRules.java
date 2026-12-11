package com.guocheng.mediapocket.backupseal;

/** BackupSealRules for the APK via {@link rustanything.BackupsealRsNative} (ADR-010). */
public final class BackupSealRules {
  private BackupSealRules() {}

  public static byte[] encrypt(String password, byte[] salt, byte[] iv, int iter, byte[] plain) {
    if (password == null || salt == null || iv == null || plain == null) throw new NullPointerException();
    return (byte[]) rustanything.BackupsealRsNative.invoke("encrypt", byte[].class, password, salt, iv, iter, plain);
  }

  public static byte[] decrypt(String password, byte[] salt, byte[] iv, int iter, byte[] data) {
    if (password == null || salt == null || iv == null || data == null) throw new NullPointerException();
    return (byte[]) rustanything.BackupsealRsNative.invoke("decrypt", byte[].class, password, salt, iv, iter, data);
  }
}
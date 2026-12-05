package com.guocheng.mediapocket.backupencode;

/**
 * Flattened BackupRules encode/seal gates. Scrub/skip/secretKey stay on BackupRsNative; callers
 * project those bits into {@link #includeKey}.
 */
public final class BackupEncodeRules {
  private BackupEncodeRules() {}

  /**
   * Keep the prefs key when secrets are on, or when it is neither a secret key nor a scrub-dirty
   * key name ({@code !key.equals(scrubText(key))}).
   */
  public static boolean includeKey(boolean withSecrets, boolean secretKey, boolean keyDirty) {
    if (withSecrets) return true;
    return !(secretKey || keyDirty);
  }

  /** Empty → password ok; otherwise the IllegalArgumentException message. */
  public static String sealPasswordFault(String password) {
    if (password == null || password.length() < 4) return "密码至少 4 位";
    return "";
  }

  /** Empty → need password for sealed backup; otherwise the exception message. */
  public static String unsealPasswordFault(String password) {
    if (password == null || password.isEmpty()) return "这份备份已用密码加密，请输入密码";
    return "";
  }

  /** Empty → iter ok; otherwise the exception message. */
  public static String sealIterFault(int iter) {
    if (iter < 1000 || iter > 2_000_000) return "备份的加密参数无效";
    return "";
  }
}

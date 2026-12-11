package com.guocheng.mediapocket.embyauth;

/** EmbyAuthRules for the APK via {@link rustanything.EmbyauthRsNative} (ADR-010). */
public final class EmbyAuthRules {
  private EmbyAuthRules() {}

  /** Returns {@code {client, "0"|"1", error}} — empty error means null. */
  public static String[] authAttempt(String client, int code, String body, boolean alreadyRetried) {
    return rustanything.EmbyauthRsNative.call_authAttempt(
        client == null ? "" : client, code, body == null ? "" : body, alreadyRetried);
  }
}

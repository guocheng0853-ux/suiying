package com.guocheng.mediapocket.playback;

/**
 * PlaybackEndRules for the APK: most methods via {@link rustanything.PlaybackEndRsNative};
 * {@code unwindDecodeSession} stays in Java (nullable {@code String[]}; ADR-010 — only Native added).
 */
public final class PlaybackEndRules {
  private PlaybackEndRules() {}

  public static final int VLC_ENDED = 6;

  public static boolean endReached(int playerState) {
    return rustanything.PlaybackEndRsNative.call_endReached(playerState);
  }

  public static boolean premature(long lastPosMs, long runtimeMs, long durationMs) {
    return rustanything.PlaybackEndRsNative.call_premature(lastPosMs, runtimeMs, durationMs);
  }

  public static boolean prematureFlag(
      boolean terminal, int playerState, long lastPosMs, long runtimeMs, long durationMs) {
    return rustanything.PlaybackEndRsNative.call_prematureFlag(
        terminal, playerState, lastPosMs, runtimeMs, durationMs);
  }

  public static boolean naturalFinish(boolean terminal, boolean premature) {
    return rustanything.PlaybackEndRsNative.call_naturalFinish(terminal, premature);
  }

  public static String mmss(long ms) {
    return rustanything.PlaybackEndRsNative.call_mmss(ms);
  }

  public static String prematureText(long lastPosMs, long runtimeMs) {
    return rustanything.PlaybackEndRsNative.call_prematureText(lastPosMs, runtimeMs);
  }

  public static long ticksToMs(long ticks) {
    return rustanything.PlaybackEndRsNative.call_ticksToMs(ticks);
  }

  public static boolean playingWithoutVout(
      boolean rendered, boolean outputReady, boolean playing, int videoWidth, long timeMs) {
    return rustanything.PlaybackEndRsNative.call_playingWithoutVout(
        rendered, outputReady, playing, videoWidth, timeMs);
  }

  public static boolean imageSubtitle(String codec, String name) {
    return rustanything.PlaybackEndRsNative.call_imageSubtitle(codec, name);
  }

  public static String pathPattern(String path) {
    return rustanything.PlaybackEndRsNative.call_pathPattern(path);
  }

  public static boolean resetLegacyDecode(String mode, boolean migrated) {
    return rustanything.PlaybackEndRsNative.call_resetLegacyDecode(mode, migrated);
  }

  /** Kept in Java — nullable {@code String[]} (rust-anything js_only). */
  public static String[] unwindDecodeSession(boolean open, String prevMode, String prevTier) {
    if (!open) return null;
    return new String[] {prevMode == null ? "" : prevMode, prevTier == null ? "" : prevTier};
  }

  public static boolean dropPremature(String previousAttempt, String attempt) {
    return rustanything.PlaybackEndRsNative.call_dropPremature(previousAttempt, attempt);
  }
}

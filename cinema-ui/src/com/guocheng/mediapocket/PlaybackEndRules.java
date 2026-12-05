package com.guocheng.mediapocket;

/**
 * 播放收尾门面。纯逻辑在 {@link com.guocheng.mediapocket.playback.PlaybackEndRules}（rust-anything 可移植单元）。
 */
final class PlaybackEndRules {
  private PlaybackEndRules() {}

  static final int VLC_ENDED = com.guocheng.mediapocket.playback.PlaybackEndRules.VLC_ENDED;

  static boolean endReached(int playerState) {
    return com.guocheng.mediapocket.playback.PlaybackEndRules.endReached(playerState);
  }

  static boolean premature(long lastPosMs, long runtimeMs, long durationMs) {
    return com.guocheng.mediapocket.playback.PlaybackEndRules.premature(
        lastPosMs, runtimeMs, durationMs);
  }

  static boolean prematureFlag(
      boolean terminal, int playerState, long lastPosMs, long runtimeMs, long durationMs) {
    return com.guocheng.mediapocket.playback.PlaybackEndRules.prematureFlag(
        terminal, playerState, lastPosMs, runtimeMs, durationMs);
  }

  static boolean naturalFinish(boolean terminal, boolean premature) {
    return com.guocheng.mediapocket.playback.PlaybackEndRules.naturalFinish(terminal, premature);
  }

  static String mmss(long ms) {
    return com.guocheng.mediapocket.playback.PlaybackEndRules.mmss(ms);
  }

  static String prematureText(long lastPosMs, long runtimeMs) {
    return com.guocheng.mediapocket.playback.PlaybackEndRules.prematureText(lastPosMs, runtimeMs);
  }

  static long ticksToMs(long ticks) {
    return com.guocheng.mediapocket.playback.PlaybackEndRules.ticksToMs(ticks);
  }

  static boolean playingWithoutVout(
      boolean rendered, boolean outputReady, boolean playing, int videoWidth, long timeMs) {
    return com.guocheng.mediapocket.playback.PlaybackEndRules.playingWithoutVout(
        rendered, outputReady, playing, videoWidth, timeMs);
  }

  static boolean imageSubtitle(String codec, String name) {
    return com.guocheng.mediapocket.playback.PlaybackEndRules.imageSubtitle(codec, name);
  }

  static String pathPattern(String path) {
    return com.guocheng.mediapocket.playback.PlaybackEndRules.pathPattern(path);
  }

  static boolean resetLegacyDecode(String mode, boolean migrated) {
    return com.guocheng.mediapocket.playback.PlaybackEndRules.resetLegacyDecode(mode, migrated);
  }

  static String[] unwindDecodeSession(boolean open, String prevMode, String prevTier) {
    return com.guocheng.mediapocket.playback.PlaybackEndRules.unwindDecodeSession(
        open, prevMode, prevTier);
  }

  static boolean dropPremature(String previousAttempt, String attempt) {
    return com.guocheng.mediapocket.playback.PlaybackEndRules.dropPremature(
        previousAttempt, attempt);
  }
}

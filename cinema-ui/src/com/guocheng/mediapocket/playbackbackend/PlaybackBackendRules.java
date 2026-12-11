package com.guocheng.mediapocket.playbackbackend;

/** PlaybackBackendRules for the APK via {@link rustanything.PlaybackbackendRsNative} (ADR-010). */
public final class PlaybackBackendRules {
  private PlaybackBackendRules() {}

  public static int audioNotPlaying() {
    return rustanything.PlaybackbackendRsNative.call_audioNotPlaying();
  }

  public static long audioIdleMs() {
    return rustanything.PlaybackbackendRsNative.call_audioIdleMs();
  }

  public static int mediaPlayerType() {
    return rustanything.PlaybackbackendRsNative.call_mediaPlayerType();
  }

  public static int audioSwitchAttempts() {
    return rustanything.PlaybackbackendRsNative.call_audioSwitchAttempts();
  }

  public static boolean softwareAudio(
      boolean direct, boolean riskyVideo, boolean alreadyVlc, boolean knownCodec, boolean supported) {
    return rustanything.PlaybackbackendRsNative.call_softwareAudio(
        direct, riskyVideo, alreadyVlc, knownCodec, supported);
  }

  public static boolean transcodeOnly(boolean transcodeFirst, String dolby) {
    return rustanything.PlaybackbackendRsNative.call_transcodeOnly(
        transcodeFirst, dolby == null ? "" : dolby);
  }

  public static boolean preferVlc(boolean requested, boolean defaultVlc) {
    return rustanything.PlaybackbackendRsNative.call_preferVlc(requested, defaultVlc);
  }

  public static String fileName(String url) {
    return rustanything.PlaybackbackendRsNative.call_fileName(url == null ? "" : url);
  }

  public static String audioHint(String streamText, String magnetName, String url, String title) {
    return rustanything.PlaybackbackendRsNative.call_audioHint(
        streamText == null ? "" : streamText,
        magnetName == null ? "" : magnetName,
        url == null ? "" : url,
        title == null ? "" : title);
  }

  public static String mimeForLabel(String label) {
    return rustanything.PlaybackbackendRsNative.call_mimeForLabel(label == null ? "" : label);
  }

  public static boolean deviceSupports(String label, String hint, String[] types) {
    return rustanything.PlaybackbackendRsNative.call_deviceSupports(
        label == null ? "" : label,
        hint == null ? "" : hint,
        types == null ? new String[0] : types);
  }

  public static boolean cinemaMime(String mime) {
    return rustanything.PlaybackbackendRsNative.call_cinemaMime(mime == null ? "" : mime);
  }

  public static boolean nameAudioFallback(
      boolean riskyVideo, boolean alreadyVlc, String label, String hint, String[] codecs) {
    if (codecs == null) return false;
    return rustanything.PlaybackbackendRsNative.call_nameAudioFallback(
        riskyVideo,
        alreadyVlc,
        label == null ? "" : label,
        hint == null ? "" : hint,
        codecs);
  }

  public static boolean countsAsOwnMediaPlayer(
      boolean uidKnown, int configUid, int appUid, boolean typeKnown, int playerType) {
    return rustanything.PlaybackbackendRsNative.call_countsAsOwnMediaPlayer(
        uidKnown, configUid, appUid, typeKnown, playerType);
  }

  public static boolean idleFromOwnPlayers(int ownSeen, int ownStarted) {
    return rustanything.PlaybackbackendRsNative.call_idleFromOwnPlayers(ownSeen, ownStarted);
  }

  public static boolean audioSwitchSettled(boolean vlcConfirmed, int attempts) {
    return rustanything.PlaybackbackendRsNative.call_audioSwitchSettled(vlcConfirmed, attempts);
  }

  public static boolean runtimeAudioFallback(
      boolean systemPlayer,
      boolean riskyVideo,
      boolean alreadyVlc,
      boolean playing,
      boolean rendered,
      long sinceRenderMs,
      int infoWhat,
      boolean trackInfoKnown,
      int audioCount,
      boolean selectionKnown,
      boolean selectedPlayable,
      boolean selectedUnsupported,
      boolean anyPlayable,
      boolean anyUnsupported,
      boolean sawIdleMediaPlayer,
      int musicVolume,
      boolean cinemaHint) {
    return rustanything.PlaybackbackendRsNative.call_runtimeAudioFallback(
        systemPlayer,
        riskyVideo,
        alreadyVlc,
        playing,
        rendered,
        sinceRenderMs,
        infoWhat,
        trackInfoKnown,
        audioCount,
        selectionKnown,
        selectedPlayable,
        selectedUnsupported,
        anyPlayable,
        anyUnsupported,
        sawIdleMediaPlayer,
        musicVolume,
        cinemaHint);
  }
}

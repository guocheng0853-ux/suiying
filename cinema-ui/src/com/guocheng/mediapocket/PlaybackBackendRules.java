package com.guocheng.mediapocket;

import java.util.Set;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Per-playback fallbacks 门面。可移植子集在 {@link
 * com.guocheng.mediapocket.playbackbackend.PlaybackBackendRules}；StreamInfo / SourceCard 依赖仍留
 * Java。
 */
final class PlaybackBackendRules {
  private PlaybackBackendRules() {}

  static final int AUDIO_NOT_PLAYING =
      com.guocheng.mediapocket.playbackbackend.PlaybackBackendRules.audioNotPlaying();
  static final long AUDIO_IDLE_MS =
      com.guocheng.mediapocket.playbackbackend.PlaybackBackendRules.audioIdleMs();
  static final int MEDIA_PLAYER_TYPE =
      com.guocheng.mediapocket.playbackbackend.PlaybackBackendRules.mediaPlayerType();
  static final int AUDIO_SWITCH_ATTEMPTS =
      com.guocheng.mediapocket.playbackbackend.PlaybackBackendRules.audioSwitchAttempts();

  static boolean softwareAudio(
      boolean direct, boolean riskyVideo, boolean alreadyVlc, boolean knownCodec, boolean supported) {
    return com.guocheng.mediapocket.playbackbackend.PlaybackBackendRules.softwareAudio(
        direct, riskyVideo, alreadyVlc, knownCodec, supported);
  }

  static boolean transcodeOnly(boolean transcodeFirst, String dolby) {
    return com.guocheng.mediapocket.playbackbackend.PlaybackBackendRules.transcodeOnly(
        transcodeFirst, dolby);
  }

  static boolean preferVlc(boolean requested, boolean defaultVlc) {
    return com.guocheng.mediapocket.playbackbackend.PlaybackBackendRules.preferVlc(
        requested, defaultVlc);
  }

  static boolean preferVlcForSource(
      boolean requested, boolean defaultVlc, String hint, boolean riskyKind, Set<String> codecs) {
    return preferVlc(requested, defaultVlc) || namedCinemaAudio(hint, riskyKind, false, codecs);
  }

  static String audioHint(String streamText, String magnetName, String url, String title) {
    return com.guocheng.mediapocket.playbackbackend.PlaybackBackendRules.audioHint(
        streamText, magnetName, url, title);
  }

  static String fileName(String url) {
    return com.guocheng.mediapocket.playbackbackend.PlaybackBackendRules.fileName(url);
  }

  static boolean namedCinemaAudio(
      String hint, boolean riskyKind, boolean alreadyVlc, Set<String> codecs) {
    if (hint == null || hint.isEmpty() || codecs == null || riskyKind || riskyHint(hint))
      return false;
    String label = labelOf(hint);
    return nameAudioFallback(false, alreadyVlc, label, hint, codecs);
  }

  static boolean riskyHint(String hint) {
    try {
      return SourceCardRules.vlcRisky(
          StreamInfo.parse(new JSONObject().put("title", hint == null ? "" : hint)));
    } catch (JSONException e) {
      return false;
    }
  }

  static String labelOf(String hint) {
    try {
      return StreamInfo.parse(new JSONObject().put("title", hint == null ? "" : hint)).audio;
    } catch (JSONException e) {
      return "";
    }
  }

  static boolean nameAudioFallback(
      boolean riskyVideo, boolean alreadyVlc, String label, String hint, Set<String> codecs) {
    if (codecs == null) return false;
    return com.guocheng.mediapocket.playbackbackend.PlaybackBackendRules.nameAudioFallback(
        riskyVideo, alreadyVlc, label, hint, codecs.toArray(new String[0]));
  }

  static String mimeForLabel(String label) {
    return com.guocheng.mediapocket.playbackbackend.PlaybackBackendRules.mimeForLabel(label);
  }

  static boolean deviceSupports(String label, String hint, Set<String> types) {
    if (types == null || label == null) return false;
    return com.guocheng.mediapocket.playbackbackend.PlaybackBackendRules.deviceSupports(
        label, hint, types.toArray(new String[0]));
  }

  static boolean cinemaMime(String mime) {
    return com.guocheng.mediapocket.playbackbackend.PlaybackBackendRules.cinemaMime(mime);
  }

  static boolean cinemaHint(String hint) {
    String label = labelOf(hint);
    return "Atmos".equals(label) || !mimeForLabel(label).isEmpty();
  }

  static boolean countsAsOwnMediaPlayer(
      boolean uidKnown, int configUid, int appUid, boolean typeKnown, int playerType) {
    return com.guocheng.mediapocket.playbackbackend.PlaybackBackendRules.countsAsOwnMediaPlayer(
        uidKnown, configUid, appUid, typeKnown, playerType);
  }

  static boolean idleFromOwnPlayers(int ownSeen, int ownStarted) {
    return com.guocheng.mediapocket.playbackbackend.PlaybackBackendRules.idleFromOwnPlayers(
        ownSeen, ownStarted);
  }

  static boolean audioSwitchSettled(boolean vlcConfirmed, int attempts) {
    return com.guocheng.mediapocket.playbackbackend.PlaybackBackendRules.audioSwitchSettled(
        vlcConfirmed, attempts);
  }

  static boolean runtimeAudioFallback(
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
    return com.guocheng.mediapocket.playbackbackend.PlaybackBackendRules.runtimeAudioFallback(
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

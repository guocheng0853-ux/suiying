package com.guocheng.mediapocket.playbackbackend;

/**
 * PlaybackBackendRules bridgeable subset. StreamInfo/SourceCard deps stay in app;
 * pass label / riskyKind / cinemaHint / codecs flattened.
 */
public final class PlaybackBackendRules {
  private PlaybackBackendRules() {}

  public static final int AUDIO_NOT_PLAYING = 804;
  public static final long AUDIO_IDLE_MS = 2000;
  public static final int MEDIA_PLAYER_TYPE = 2;
  public static final int AUDIO_SWITCH_ATTEMPTS = 3;

  public static int audioNotPlaying() {
    return AUDIO_NOT_PLAYING;
  }

  public static long audioIdleMs() {
    return AUDIO_IDLE_MS;
  }

  public static int mediaPlayerType() {
    return MEDIA_PLAYER_TYPE;
  }

  public static int audioSwitchAttempts() {
    return AUDIO_SWITCH_ATTEMPTS;
  }

  public static boolean softwareAudio(
      boolean direct, boolean riskyVideo, boolean alreadyVlc, boolean knownCodec, boolean supported) {
    return direct && !riskyVideo && !alreadyVlc && knownCodec && !supported;
  }

  public static boolean transcodeOnly(boolean transcodeFirst, String dolby) {
    return transcodeFirst && ("p5".equals(dolby) || "dv".equals(dolby));
  }

  public static boolean preferVlc(boolean requested, boolean defaultVlc) {
    return requested || defaultVlc;
  }

  public static String fileName(String url) {
    if (url == null || url.isEmpty()) return "";
    String path = url;
    int q = path.indexOf('?');
    if (q >= 0) path = path.substring(0, q);
    int slash = path.lastIndexOf('/');
    if (slash >= 0 && slash + 1 < path.length()) path = path.substring(slash + 1);
    try {
      path = java.net.URLDecoder.decode(path, "UTF-8");
    } catch (Exception ignored) {
    }
    return path;
  }

  public static String audioHint(String streamText, String magnetName, String url, String title) {
    return ((streamText == null ? "" : streamText)
            + " "
            + (magnetName == null ? "" : magnetName)
            + " "
            + fileName(url)
            + " "
            + (title == null ? "" : title))
        .replace('\n', ' ')
        .trim();
  }

  public static String mimeForLabel(String label) {
    if (label == null) return "";
    switch (label) {
      case "DD+":
        return "audio/eac3";
      case "AC3":
        return "audio/ac3";
      case "TrueHD":
        return "audio/true-hd";
      case "DTS":
        return "audio/vnd.dts";
      case "DTS-HD":
        return "audio/vnd.dts.hd";
      default:
        return "";
    }
  }

  public static boolean deviceSupports(String label, String hint, String[] types) {
    if (types == null || label == null) return false;
    if ("Atmos".equals(label)) {
      String u = hint == null ? "" : hint.toUpperCase(java.util.Locale.ROOT);
      boolean truehd = u.contains("TRUEHD"),
          eac3 = u.contains("EAC3") || u.contains("E-AC") || u.contains("DDP") || u.contains("DD+");
      if (truehd && !eac3) return contains(types, "audio/true-hd");
      if (eac3 && !truehd)
        return contains(types, "audio/eac3") || contains(types, "audio/eac3-joc");
      return contains(types, "audio/true-hd")
          || contains(types, "audio/eac3")
          || contains(types, "audio/eac3-joc");
    }
    String mime = mimeForLabel(label);
    return !mime.isEmpty() && contains(types, mime);
  }

  public static boolean cinemaMime(String mime) {
    if (mime == null) return false;
    switch (mime.toLowerCase(java.util.Locale.ROOT)) {
      case "audio/ac3":
      case "audio/eac3":
      case "audio/eac3-joc":
      case "audio/true-hd":
      case "audio/vnd.dts":
      case "audio/vnd.dts.hd":
      case "audio/vnd.dts.uhd":
        return true;
      default:
        return false;
    }
  }

  public static boolean nameAudioFallback(
      boolean riskyVideo, boolean alreadyVlc, String label, String hint, String[] codecs) {
    if (codecs == null) return false;
    boolean known = "Atmos".equals(label) || !mimeForLabel(label).isEmpty();
    return softwareAudio(true, riskyVideo, alreadyVlc, known, deviceSupports(label, hint, codecs));
  }

  public static boolean countsAsOwnMediaPlayer(
      boolean uidKnown, int configUid, int appUid, boolean typeKnown, int playerType) {
    return uidKnown && configUid == appUid && typeKnown && playerType == MEDIA_PLAYER_TYPE;
  }

  public static boolean idleFromOwnPlayers(int ownSeen, int ownStarted) {
    return ownSeen > 0 && ownStarted == 0;
  }

  public static boolean audioSwitchSettled(boolean vlcConfirmed, int attempts) {
    return vlcConfirmed || attempts >= AUDIO_SWITCH_ATTEMPTS;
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
    if (!systemPlayer || riskyVideo || alreadyVlc || musicVolume <= 0) return false;
    if (selectionKnown && selectedPlayable) return false;
    if (trackInfoKnown && audioCount == 0) return false;
    boolean ready = playing && rendered;
    if (infoWhat == AUDIO_NOT_PLAYING && (playing || rendered) && !anyPlayable) return true;
    if (!ready) return false;
    if (selectionKnown && selectedUnsupported) return true;
    if (anyUnsupported && !anyPlayable) return true;
    return sawIdleMediaPlayer
        && cinemaHint
        && sinceRenderMs >= AUDIO_IDLE_MS
        && (!trackInfoKnown || audioCount > 0)
        && !anyPlayable;
  }

  private static boolean contains(String[] types, String mime) {
    for (String t : types) if (mime.equals(t)) return true;
    return false;
  }
}

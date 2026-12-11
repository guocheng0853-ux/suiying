package com.guocheng.mediapocket.playbackmime;

import java.util.Locale;

/** Portable PlaybackBackend.mime: audio codec name to the MIME type the VLC/ExoPlayer route asks for. */
public final class PlaybackMimeRules {
  private PlaybackMimeRules() {}

  public static String mime(String codec) {
    String c = codec == null ? "" : codec.toLowerCase(Locale.ROOT);
    switch (c) {
      case "ac3":
        return "audio/ac3";
      case "eac3":
        return "audio/eac3";
      case "truehd":
        return "audio/true-hd";
      case "dts":
        return "audio/vnd.dts";
      case "dtshd":
        return "audio/vnd.dts.hd";
      case "aac":
        return "audio/mp4a-latm";
      case "flac":
        return "audio/flac";
      case "opus":
        return "audio/opus";
      case "mp3":
        return "audio/mpeg";
      default:
        return "";
    }
  }
}

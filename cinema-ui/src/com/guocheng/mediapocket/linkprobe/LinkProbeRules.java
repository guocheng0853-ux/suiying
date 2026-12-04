package com.guocheng.mediapocket.linkprobe;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Portable {@code LinkProbe.kind}: classify response head bytes + Content-Type.
 * Playlist sniff stays in {@code HeaderRoute.Sniff}; the host passes {@code playlist}.
 */
public final class LinkProbeRules {
  private LinkProbeRules() {}

  /**
   * @param playlist already {@code HeaderRoute.Sniff.isPlaylist(b, min(n,16))}
   */
  public static String kind(byte[] b, String type, boolean playlist) {
    if (b == null) b = new byte[0];
    if (type == null) type = "";
    int n = b.length;
    if (n == 0) return "空响应";
    if (playlist) return "m3u8";
    if (n >= 8) {
      String box = new String(b, 4, 4, StandardCharsets.ISO_8859_1);
      if (box.matches("ftyp|moov|styp|moof|mdat|free|wide")) return "MP4";
    }
    if (n >= 4
        && (b[0] & 0xff) == 0x1A
        && (b[1] & 0xff) == 0x45
        && (b[2] & 0xff) == 0xDF
        && (b[3] & 0xff) == 0xA3) {
      return "MKV/WebM";
    }
    if (n >= 3 && b[0] == 'F' && b[1] == 'L' && b[2] == 'V') return "FLV";
    if ((b[0] & 0xff) == 0x47 && (n < 189 || (b[188] & 0xff) == 0x47)) return "MPEG-TS";
    if (n >= 3 && b[0] == 'I' && b[1] == 'D' && b[2] == '3') return "MP3/ID3";
    if (n >= 4 && new String(b, 0, 4, StandardCharsets.ISO_8859_1).equals("RIFF")) {
      return "AVI/RIFF";
    }
    if (n >= 8 && (b[0] & 0xff) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') {
      for (int i = 8; i + 188 < n; i++) {
        if ((b[i] & 0xff) == 0x47 && (b[i + 188] & 0xff) == 0x47) return "PNG 伪装分片";
      }
      return "图片";
    }
    String head =
        new String(b, 0, Math.min(n, 512), StandardCharsets.UTF_8).trim().toLowerCase(Locale.ROOT);
    String t = type.toLowerCase(Locale.ROOT);
    if (head.startsWith("<!doctype html")
        || head.startsWith("<html")
        || head.contains("<head")
        || head.contains("<script")
        || t.contains("text/html")) {
      return "网页";
    }
    if (head.startsWith("{") || head.startsWith("[")) return "JSON";
    if (t.startsWith("video/") || t.startsWith("audio/")) return t;
    return "未知";
  }
}

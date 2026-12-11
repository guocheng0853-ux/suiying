package com.guocheng.mediapocket;

import java.util.*;

/**
 * 0.1.169：把「字幕设置」翻成 VLC 字幕渲染（freetype）的选项，不依赖 Android。
 * 纯逻辑在 {@link com.guocheng.mediapocket.subtitlevlc.SubtitleVlcRules}（JNI）。
 */
final class SubtitleVlcRules {
  private SubtitleVlcRules() {}

  static final int[] REL_SIZE = com.guocheng.mediapocket.subtitlevlc.SubtitleVlcRules.REL_SIZE;

  private static Object[] flat(SubtitlePrefs.Values v) {
    SubtitlePrefs.Values d = v == null ? SubtitlePrefs.defaults() : v;
    return new Object[] {
      SubtitlePrefs.index(SubtitlePrefs.SIZES, d.size, 1),
      d.look,
      SubtitlePrefs.colorArgb(d.color) & 0xffffff,
      d.bold,
      SubtitlePrefs.liftDp(d.lift)
    };
  }

  static List<String> options(SubtitlePrefs.Values v) {
    Object[] f = flat(v);
    return Arrays.asList(
        com.guocheng.mediapocket.subtitlevlc.SubtitleVlcRules.options(
            (Integer) f[0], (String) f[1], (Integer) f[2], (Boolean) f[3], (Integer) f[4]));
  }

  static List<String> global(SubtitlePrefs.Values v) {
    Object[] f = flat(v);
    return Arrays.asList(
        com.guocheng.mediapocket.subtitlevlc.SubtitleVlcRules.global(
            (Integer) f[0], (String) f[1], (Integer) f[2], (Boolean) f[3], (Integer) f[4]));
  }

  static List<String> media(SubtitlePrefs.Values v) {
    Object[] f = flat(v);
    return Arrays.asList(
        com.guocheng.mediapocket.subtitlevlc.SubtitleVlcRules.media(
            (Integer) f[0], (String) f[1], (Integer) f[2], (Boolean) f[3], (Integer) f[4]));
  }

  static String signature(SubtitlePrefs.Values v) {
    Object[] f = flat(v);
    return com.guocheng.mediapocket.subtitlevlc.SubtitleVlcRules.signature(
        (Integer) f[0], (String) f[1], (Integer) f[2], (Boolean) f[3], (Integer) f[4]);
  }
}

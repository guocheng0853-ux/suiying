package com.guocheng.mediapocket.onlinesubtitleunwrap;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Portable {@code OnlineSubtitleRules.unwrap}: prefer .ass/.ssa &gt; .srt &gt; .vtt inside a ZIP;
 * non-ZIP bytes pass through. Cap 2 MiB per entry.
 */
public final class OnlineSubtitleUnwrapRules {
  private OnlineSubtitleUnwrapRules() {}

  /** Score a ZIP entry name; 0 means skip. */
  public static int entryScore(String name) {
    if (name == null) return 0;
    String n = name.toLowerCase(Locale.ROOT);
    if (n.endsWith(".ass") || n.endsWith(".ssa")) return 3;
    if (n.endsWith(".srt")) return 2;
    if (n.endsWith(".vtt")) return 1;
    return 0;
  }

  /**
   * If {@code raw} is a ZIP (PK…), return the best subtitle entry bytes; otherwise return {@code
   * raw}. Throws {@code IOException} with the same Chinese messages as the host.
   */
  public static byte[] unwrap(byte[] raw) throws IOException {
    if (raw == null || raw.length < 4 || raw[0] != 'P' || raw[1] != 'K') return raw;
    byte[] best = null;
    int bestScore = -1;
    try (ZipInputStream in = new ZipInputStream(new ByteArrayInputStream(raw))) {
      ZipEntry entry;
      byte[] buf = new byte[4096];
      while ((entry = in.getNextEntry()) != null) {
        if (entry.isDirectory()) continue;
        int score = entryScore(entry.getName());
        if (score == 0) continue;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int n, total = 0;
        while ((n = in.read(buf)) != -1) {
          total += n;
          if (total > 2 * 1024 * 1024) throw new IOException("字幕文件过大");
          out.write(buf, 0, n);
        }
        if (score > bestScore) {
          bestScore = score;
          best = out.toByteArray();
        }
      }
    }
    if (best == null) throw new IOException("压缩包里没有可用字幕");
    return best;
  }
}

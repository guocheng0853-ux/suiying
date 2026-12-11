package com.guocheng.mediapocket;

import java.util.ArrayList;
import java.util.List;

/** 弹幕门面。数值策略走 Rust；layout 仍用本包 Cue。 */
final class DanmuRules {
  private DanmuRules() {}

  static final int SCROLL = com.guocheng.mediapocket.danmu.DanmuRules.SCROLL;
  static final int BOTTOM = com.guocheng.mediapocket.danmu.DanmuRules.BOTTOM;
  static final int TOP = com.guocheng.mediapocket.danmu.DanmuRules.TOP;

  static final class Config {
    final boolean shown;
    final int opacity, textSp, topLines, scrollLines, bottomLines;
    final float speedSec;
    final String block, match;
    final boolean remember;

    Config(
        boolean shown,
        int opacity,
        float speedSec,
        int textSp,
        int topLines,
        int scrollLines,
        int bottomLines,
        String block,
        String match,
        boolean remember) {
      this.shown = shown;
      this.opacity = clamp(opacity, 10, 100);
      this.speedSec = clampSpeed(speedSec);
      this.textSp = clamp(textSp, 12, 32);
      this.topLines = clamp(topLines, 0, 8);
      this.scrollLines = clamp(scrollLines, 0, 16);
      this.bottomLines = clamp(bottomLines, 0, 8);
      this.block = block == null ? "" : block;
      this.match = normalizeMatch(match);
      this.remember = remember;
    }

    static Config defaults() {
      return new Config(true, 80, 8f, 16, 3, 8, 3, "", "auto", true);
    }

    boolean same(Config o) {
      return o != null
          && shown == o.shown
          && opacity == o.opacity
          && textSp == o.textSp
          && topLines == o.topLines
          && scrollLines == o.scrollLines
          && bottomLines == o.bottomLines
          && speedSec == o.speedSec
          && block.equals(o.block)
          && match.equals(o.match)
          && remember == o.remember;
    }
  }

  static int clamp(int v, int min, int max) {
    return com.guocheng.mediapocket.danmu.DanmuRules.clamp(v, min, max);
  }

  static int alpha(int opacity) {
    return com.guocheng.mediapocket.danmu.DanmuRules.alpha(opacity);
  }

  static boolean blocked(String text, String words) {
    return com.guocheng.mediapocket.danmu.DanmuRules.blocked(text, words);
  }

  static long clearTime(float textWidth, int viewWidth, long travel) {
    return com.guocheng.mediapocket.danmu.DanmuRules.clearTime(textWidth, viewWidth, travel);
  }

  static float clampSpeed(float speedSec) {
    return com.guocheng.mediapocket.danmu.DanmuRules.clampSpeed(speedSec);
  }

  static String normalizeMatch(String match) {
    return com.guocheng.mediapocket.danmu.DanmuRules.normalizeMatch(match);
  }

  static final class Draw {
    final String text;
    final float x, y;
    final int color, mode;

    Draw(String text, float x, float y, int color, int mode) {
      this.text = text;
      this.x = x;
      this.y = y;
      this.color = color;
      this.mode = mode;
    }
  }

  interface Measure {
    float width(String text);
  }

  static List<Draw> layout(
      List<DanDanPlayRules.Cue> cues,
      long nowMs,
      int width,
      int height,
      float textPx,
      Measure measure,
      Config config) {
    ArrayList<Draw> out = new ArrayList<>();
    if (cues == null || config == null || !config.shown || width < 8 || height < 8) return out;
    float line = Math.max(textPx * 1.35f, textPx + 4f);
    long travel = Math.round(config.speedSec * 1000f);
    long hold = 4000L;
    long[] topFree = new long[Math.max(0, config.topLines)];
    long[] bottomFree = new long[Math.max(0, config.bottomLines)];
    long[] scrollFree = new long[Math.max(0, config.scrollLines)];
    float[] scrollWidth = new float[scrollFree.length];
    for (DanDanPlayRules.Cue cue : cues) {
      if (cue == null || blocked(cue.text, config.block)) continue;
      long start = cue.timeMs;
      int mode = cue.mode == TOP ? TOP : cue.mode == BOTTOM ? BOTTOM : SCROLL;
      long life = mode == SCROLL ? travel : hold;
      if (nowMs < start || nowMs >= start + life) continue;
      float tw =
          measure == null
              ? textPx * cue.text.length()
              : Math.max(textPx, measure.width(cue.text));
      if (mode == TOP) {
        int lane = lane(topFree, start);
        if (lane < 0) continue;
        topFree[lane] = start + hold;
        out.add(new Draw(cue.text, (width - tw) / 2f, line * (lane + 1), cue.color, TOP));
      } else if (mode == BOTTOM) {
        int lane = lane(bottomFree, start);
        if (lane < 0) continue;
        bottomFree[lane] = start + hold;
        out.add(
            new Draw(
                cue.text,
                (width - tw) / 2f,
                height - line * (config.bottomLines - lane) + textPx * 0.2f,
                cue.color,
                BOTTOM));
      } else {
        int lane = scrollLane(scrollFree, scrollWidth, start, tw, width, travel);
        if (lane < 0) continue;
        float span = width + tw;
        float moved = (nowMs - start) / (float) travel * span;
        out.add(
            new Draw(
                cue.text, width - moved, line * (config.topLines + lane + 1), cue.color, SCROLL));
      }
      if (out.size() >= 80) break;
    }
    return out;
  }

  static int lane(long[] free, long start) {
    for (int i = 0; i < free.length; i++) if (free[i] <= start) return i;
    return -1;
  }

  static int scrollLane(
      long[] free, float[] widths, long start, float textWidth, int viewWidth, long travel) {
    for (int i = 0; i < free.length; i++) {
      if (free[i] <= start) {
        free[i] = start + clearTime(textWidth, viewWidth, travel);
        widths[i] = textWidth;
        return i;
      }
    }
    return -1;
  }
}

package com.guocheng.mediapocket;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;

/** Match release phrases in the lower 45% of hero artwork. */
final class HeroPromo {
  private HeroPromo() {}
  /** 目标字符：0=上, 1=映, 2=定, 3=档, 4=月, 5=日。 */
  private static final String GLYPHS = "上映定档月日";
  private static final int SIDE = 12;

  static Bitmap trim(Bitmap source) {
    int width = source.getWidth(), height = source.getHeight();
    if (width < 160 || height < 100) return source;
    float scale = Math.min(1f, 640f / Math.max(width, height));
    int w = Math.round(width * scale), h = Math.round(height * scale);
    if (w < 128 || h < 90) return source;
    Bitmap small = Bitmap.createScaledBitmap(source, w, h, true);
    int[] pixels = new int[w * h];
    small.getPixels(pixels, 0, w, 0, 0, w, h);
    if (small != source) small.recycle();
    int cut = find(pixels, w, h, Templates.masks);
    if (cut == h) {
      android.util.Log.d("HeroPromo", "未识别到上映行，保留原图 " + width + "x" + height);
      return source;
    }
    android.util.Log.d("HeroPromo", "裁切 " + width + "x" + height + " -> " + cut + "/" + h);
    return Bitmap.createBitmap(source, 0, 0, width, Math.round(height * (cut / (float) h)));
  }

  private static final class Templates {
    static final boolean[][] masks = render();
    static boolean[][] render() {
      boolean[][] out = new boolean[GLYPHS.length() * 2][];
      Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
      p.setColor(Color.WHITE);
      p.setTextSize(48);
      Bitmap b = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888);
      Canvas canvas = new Canvas(b);
      int[] pixels = new int[4096];
      boolean[] mask = new boolean[4096];
      for (int i = 0; i < out.length; i++) {
        p.setTypeface(i % 2 == 0 ? Typeface.DEFAULT : Typeface.DEFAULT_BOLD);
        b.eraseColor(Color.BLACK);
        canvas.drawText(GLYPHS, i / 2, i / 2 + 1, 6, 50, p);
        b.getPixels(pixels, 0, 64, 0, 0, 64, 64);
        for (int j = 0; j < pixels.length; j++) mask[j] = (pixels[j] & 255) >= 128;
        out[i] = sample(mask, 64, 0, 0, 64, 64);
      }
      b.recycle();
      return out;
    }
  }

  static int find(int[] pixels, int w, int h, boolean[][] templates) {
    boolean[] ink = new boolean[pixels.length];
    int first = h * 55 / 100;
    for (int mode = 0; mode < 4; mode++) {
      if (mode == 3) java.util.Arrays.fill(ink, false);
      int start = -1;
      for (int y = first; y <= h; y++) {
        int count = 0;
        // Red borders can join unrelated rows. Retry the center with a lower
        // contrast threshold for fine red strokes lost during downsampling.
        int inset = mode == 3 ? w / 5 : 0;
        if (y < h) for (int i = y * w + inset; i < (y + 1) * w - inset; i++) {
          int c = pixels[i], r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255;
          ink[i] = mode == 3 ? r > 90 && r > g + 26 && r > b + 24
              : mode == 0 ? r > 105 && r > g + 62 && r > b + 48
              : mode == 1 ? Math.min(r, Math.min(g, b)) > 203
                  : Math.max(r, Math.max(g, b)) < 48;
          if (ink[i]) count++;
        }
        if (count >= 3) {
          if (start < 0) start = y;
        } else {
          if (start >= 0 && y - start >= 8 && y - start <= h * 0.25f) {
            if (releaseLine(ink, w, start, y, templates)) return start - 3;
          }
          start = -1;
        }
      }
    }
    return h;
  }

  private static boolean releaseLine(boolean[] ink, int w, int top, int bottom, boolean[][] templates) {
    int size = bottom - top;
    int left = -1, previous = -1, end = -1, month = -1;
    for (int x = 0; x <= w; x++) {
      boolean marked = false;
      if (x < w) for (int y = top; y < bottom; y++) {
        if (ink[y * w + x]) {
          marked = true;
          break;
        }
      }
      if (marked) {
        if (left < 0) left = x;
      } else if (left >= 0) {
        // 映、档的左右部件常有一个窄间隙，不要把偏旁算成独立字。
        if (x - left < size * 0.48f && x < w - 1) {
          boolean next = false;
          for (int col = x + 1; col <= Math.min(w - 1, x + Math.max(2, size / 7)); col++)
            for (int row = top; row < bottom; row++)
              if (ink[row * w + col]) next = true;
          if (next) continue;
        }
        if (x - left >= size * 0.55f && x - left <= size * 1.3f) {
          boolean[] glyph = sample(ink, w, left, top, x, bottom);
          int best = -1, errors = 55;
          for (int i = 0; i < templates.length; i++) {
            int diff = 0;
            for (int j = 0; j < glyph.length; j++) if (glyph[j] != templates[i][j]) diff++;
            if (diff < errors) {
              best = i / 2;
              errors = diff;
            }
          }
          if (left - end < size && ((previous == 0 && best == 1)
              || (previous == 2 && best == 3))) return true;
          if (best == 5 && month >= 0 && left - month >= size * 0.3f
              && left - month < size * 4) return true;
          if (best == 4) month = x;
          previous = best;
          end = x;
        } else {
          previous = -1;
        }
        // Finish the glyph even after a successful match.
        left = -1;
      }
    }
    return false;
  }

  static boolean[] sample(boolean[] ink, int stride, int l, int t, int r, int b) {
    int x0 = r, y0 = b, x1 = l, y1 = t;
    for (int y = t; y < b; y++)
      for (int x = l; x < r; x++)
        if (ink[y * stride + x]) {
          x0 = Math.min(x0, x);
          y0 = Math.min(y0, y);
          x1 = Math.max(x1, x + 1);
          y1 = Math.max(y1, y + 1);
        }
    boolean[] out = new boolean[SIDE * SIDE];
    if (x1 <= x0 || y1 <= y0) return out;
    for (int y = 0; y < SIDE; y++)
      for (int x = 0; x < SIDE; x++) {
        int px = x0 + (2 * x + 1) * (x1 - x0) / (2 * SIDE);
        int py = y0 + (2 * y + 1) * (y1 - y0) / (2 * SIDE);
        out[y * SIDE + x] = ink[py * stride + px];
      }
    return out;
  }
}

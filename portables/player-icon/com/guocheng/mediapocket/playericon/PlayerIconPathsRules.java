package com.guocheng.mediapocket.playericon;

import java.util.ArrayList;
import java.util.List;

/**
 * 24×24 player icons. Shape lists flatten to {@code float[][]} where each row is {@code
 * [kind,...points]}; TEXT shapes put the glyph in the parallel {@link #shapeTexts} entry.
 */
public final class PlayerIconPathsRules {
  private PlayerIconPathsRules() {}

  public static final float BOX = 24f, STROKE = 2f;
  public static final int POLY = 1,
      FILL = 2,
      ROUND = 3,
      FILL_ROUND = 4,
      OVAL = 5,
      FILL_OVAL = 6,
      TEXT = 7;
  /** Inlined PlayerIcons ids. */
  public static final int PIP = 1,
      LOCK = 2,
      UNLOCK = 3,
      BACK = 4,
      ASPECT = 5,
      MORE = 6,
      CAMERA = 7,
      PREV = 8,
      PLAY = 9,
      PAUSE = 10,
      NEXT = 11,
      NOTE = 12,
      CC = 13,
      LIST = 14,
      BATTERY = 15;

  public static float[][] shapes(int type) {
    return build(type).shapes;
  }

  public static String[] shapeTexts(int type) {
    return build(type).texts;
  }

  public static int direction(int type) {
    float[][] shapes = shapes(type);
    for (float[] p : shapes) {
      if (p == null || p.length < 1) continue;
      int kind = (int) p[0];
      if (kind != POLY && kind != FILL) continue;
      int n = p.length - 1;
      boolean closed = n == 8 && p[1] == p[7] && p[2] == p[8];
      if (n != 6 && !closed) continue;
      float x0 = p[1], x1 = p[3], x2 = p[5];
      float max = Math.max(x0, Math.max(x1, x2)), min = Math.min(x0, Math.min(x1, x2));
      if (max - min <= 1f) continue;
      int hi = (x0 == max ? 1 : 0) + (x1 == max ? 1 : 0) + (x2 == max ? 1 : 0);
      int lo = (x0 == min ? 1 : 0) + (x1 == min ? 1 : 0) + (x2 == min ? 1 : 0);
      if (hi == 1) return 1;
      if (lo == 1) return -1;
    }
    return 0;
  }

  public static boolean externalArrow(int type) {
    float[][] shapes = shapes(type);
    for (float[] p : shapes) {
      if (p == null || p.length < 1 || (int) p[0] != POLY || p.length < 5) continue;
      for (int i = 1; i + 3 < p.length; i += 2) {
        float x1 = p[i], y1 = p[i + 1], x2 = p[i + 2], y2 = p[i + 3];
        if ((x1 > 20.5f && y1 < 4.5f) || (x2 > 20.5f && y2 < 4.5f)) return true;
      }
    }
    return false;
  }

  public static boolean insideBox(int type) {
    float[][] shapes = shapes(type);
    String[] texts = shapeTexts(type);
    for (int si = 0; si < shapes.length; si++) {
      float[] p = shapes[si];
      if (p == null || p.length < 1) continue;
      int kind = (int) p[0];
      if (kind == TEXT) continue;
      int step = kind == ROUND || kind == FILL_ROUND ? 5 : kind == OVAL || kind == FILL_OVAL ? 3 : 2;
      if (kind == ROUND || kind == FILL_ROUND) {
        if (p.length < 5) return false;
        float x = p[1], y = p[2], w = p[3], h = p[4];
        if (x < 1 || y < 1 || x + w > 23 || y + h > 23) return false;
        continue;
      }
      if (kind == OVAL || kind == FILL_OVAL) {
        if (p.length < 4) return false;
        float r = p[3];
        if (p[1] - r < 1 || p[2] - r < 1 || p[1] + r > 23 || p[2] + r > 23) return false;
        continue;
      }
      for (int i = 1; i + 1 < p.length; i += step) {
        if (p[i] < 1 || p[i] > 23 || p[i + 1] < 1 || p[i + 1] > 23) return false;
      }
      if (texts != null && si < texts.length && texts[si] != null && !texts[si].isEmpty() && kind != TEXT) {
        // ignore
      }
    }
    return true;
  }

  private static final class Built {
    final float[][] shapes;
    final String[] texts;

    Built(float[][] shapes, String[] texts) {
      this.shapes = shapes;
      this.texts = texts;
    }
  }

  private static void add(List<float[]> shapes, List<String> texts, int kind, float[] pts) {
    float[] row = new float[1 + pts.length];
    row[0] = kind;
    System.arraycopy(pts, 0, row, 1, pts.length);
    shapes.add(row);
    texts.add("");
  }

  private static void addText(List<float[]> shapes, List<String> texts, String text, float[] pts) {
    float[] row = new float[1 + pts.length];
    row[0] = TEXT;
    System.arraycopy(pts, 0, row, 1, pts.length);
    shapes.add(row);
    texts.add(text == null ? "" : text);
  }

  private static Built build(int type) {
    List<float[]> s = new ArrayList<>();
    List<String> t = new ArrayList<>();
    if (type == PIP) {
      add(s, t, ROUND, new float[] {3, 6, 18, 12, 2});
      add(s, t, FILL_ROUND, new float[] {12.5f, 11, 6, 5, 1});
    } else if (type == LOCK || type == UNLOCK) {
      add(s, t, ROUND, new float[] {6, 11, 12, 9, 2});
      add(
          s,
          t,
          POLY,
          type == LOCK
              ? new float[] {8, 11, 8.2f, 8.2f, 9.2f, 5.8f, 10.6f, 4.4f, 12, 4, 13.4f, 4.4f, 14.8f, 5.8f, 15.8f, 8.2f, 16, 11}
              : new float[] {8, 11, 8.2f, 8.2f, 9.2f, 5.8f, 10.6f, 4.4f, 12, 4, 13.4f, 4.4f, 14.8f, 5.8f, 15.8f, 6.5f});
      add(s, t, FILL_OVAL, new float[] {12, 15.5f, 1.15f});
    } else if (type == BACK) {
      add(s, t, POLY, new float[] {15, 6, 8, 12, 15, 18});
    } else if (type == ASPECT) {
      add(s, t, POLY, new float[] {4, 9, 4, 4, 9, 4});
      add(s, t, POLY, new float[] {15, 4, 20, 4, 20, 9});
      add(s, t, POLY, new float[] {4, 15, 4, 20, 9, 20});
      add(s, t, POLY, new float[] {15, 20, 20, 20, 20, 15});
      add(s, t, ROUND, new float[] {8, 9, 8, 6, 1.2f});
    } else if (type == MORE) {
      add(s, t, FILL_OVAL, new float[] {12, 6, 1.05f});
      add(s, t, FILL_OVAL, new float[] {12, 12, 1.05f});
      add(s, t, FILL_OVAL, new float[] {12, 18, 1.05f});
    } else if (type == CAMERA) {
      add(s, t, ROUND, new float[] {3.5f, 8, 17, 11, 2});
      add(s, t, OVAL, new float[] {12, 13.2f, 2.8f});
      add(s, t, POLY, new float[] {9, 8, 10.4f, 5.8f, 13.6f, 5.8f, 15, 8});
    } else if (type == PREV) {
      add(s, t, POLY, new float[] {5.5f, 6, 5.5f, 18});
      add(s, t, POLY, new float[] {17.2f, 6, 9.2f, 12, 17.2f, 18, 17.2f, 6});
    } else if (type == NEXT) {
      add(s, t, POLY, new float[] {6.8f, 6, 14.8f, 12, 6.8f, 18, 6.8f, 6});
      add(s, t, POLY, new float[] {18.5f, 6, 18.5f, 18});
    } else if (type == PLAY) {
      add(s, t, POLY, new float[] {9, 6, 9, 18, 18, 12, 9, 6});
    } else if (type == PAUSE) {
      add(s, t, POLY, new float[] {8.5f, 6, 8.5f, 18});
      add(s, t, POLY, new float[] {15.5f, 6, 15.5f, 18});
    } else if (type == NOTE) {
      add(s, t, OVAL, new float[] {8, 16.5f, 2.4f});
      add(s, t, POLY, new float[] {10.4f, 16.5f, 10.4f, 6});
      add(s, t, POLY, new float[] {10.4f, 6, 17.5f, 8, 17.5f, 11, 10.4f, 9.5f});
    } else if (type == CC) {
      add(s, t, ROUND, new float[] {3.2f, 6.4f, 17.6f, 11.2f, 2.4f});
      addText(s, t, "CC", new float[] {12, 14.4f, 7.2f});
    } else if (type == LIST) {
      add(s, t, POLY, new float[] {5, 8, 19, 8});
      add(s, t, POLY, new float[] {5, 12, 19, 12});
      add(s, t, POLY, new float[] {5, 16, 19, 16});
    } else if (type == BATTERY) {
      add(s, t, ROUND, new float[] {3, 8, 16, 9, 2});
      add(s, t, ROUND, new float[] {19.6f, 10.4f, 1.6f, 4.2f, 0.7f});
      add(
          s,
          t,
          FILL,
          new float[] {12.6f, 9.2f, 10.2f, 13, 12.2f, 13, 11.2f, 16.2f, 13.6f, 12.4f, 11.9f, 12.4f, 12.9f, 9.2f});
    }
    return new Built(s.toArray(new float[0][]), t.toArray(new String[0]));
  }
}

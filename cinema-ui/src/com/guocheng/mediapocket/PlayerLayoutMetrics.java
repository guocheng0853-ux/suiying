package com.guocheng.mediapocket;

/**
 * 横屏控件的位置，和 PlayerOverlay / PlayerChrome 用同一套 dp、sp。
 * 顶栏：返回、标题、时间/网速/电量、解码、比例、画中画、更多。
 * 底栏：集标题、时间文字、进度条拉到右侧安全边距、传输键。
 * 左侧截图和锁屏成组，落在顶栏和底栏之间的中线上。画面上不再放倍速药丸。
 */
final class PlayerLayoutMetrics {
  static final boolean SHOW_SPEED_PILL =
      com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.SHOW_SPEED_PILL;
  static final int TOUCH_DP = com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.TOUCH_DP,
      ICON_DP = com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.ICON_DP,
      PILL_W_DP = com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.PILL_W_DP,
      PILL_H_DP = com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.PILL_H_DP,
      PILL_RADIUS_DP = com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.PILL_RADIUS_DP;
  static final int SEEK_DP = com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.SEEK_DP,
      SEEK_DRAG_DP = com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.SEEK_DRAG_DP,
      THUMB_DP = com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.THUMB_DP,
      TIME_ROW_DP = com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.TIME_ROW_DP,
      TIME_GAP_DP = com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.TIME_GAP_DP;
  static final int TRANSPORT_GAP_DP =
          com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.TRANSPORT_GAP_DP,
      SIDE_GAP_DP = com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.SIDE_GAP_DP,
      MARGIN_DP = com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.MARGIN_DP,
      TOP_H_DP = com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.TOP_H_DP,
      TOP_GAP_DP = com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.TOP_GAP_DP;
  static final int TOP_PAD_DP = com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.TOP_PAD_DP,
      TOP_CUT_PAD_DP = com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.TOP_CUT_PAD_DP,
      TOP_BOTTOM_PAD_DP =
          com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.TOP_BOTTOM_PAD_DP,
      TITLE_GAP_DP = com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.TITLE_GAP_DP,
      DECODER_PAD_DP = com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.DECODER_PAD_DP;
  static final int BOTTOM_TOP_PAD_DP =
          com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.BOTTOM_TOP_PAD_DP,
      BOTTOM_PAD_DP = com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.BOTTOM_PAD_DP,
      TRANSPORT_PAD_DP =
          com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.TRANSPORT_PAD_DP;
  static final int TITLE_SP = com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.TITLE_SP,
      STATUS_SP = com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.STATUS_SP,
      DECODER_SP = com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.DECODER_SP,
      EPISODE_SP = com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.EPISODE_SP,
      TIME_SP = com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.TIME_SP,
      SPEED_SP = com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.SPEED_SP,
      SPEED_BTN_SP = com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.SPEED_BTN_SP,
      STATUS_ROW_DP = com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.STATUS_ROW_DP,
      STATUS_TOP_PAD_DP =
          com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.STATUS_TOP_PAD_DP,
      STATUS_NET_MAX_DP =
          com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.STATUS_NET_MAX_DP,
      STATUS_TIME_HALF_DP =
          com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.STATUS_TIME_HALF_DP;
  static final int PILL_COLOR = com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.PILL_COLOR;
  static final float EPISODE_LINE_EM =
      com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.EPISODE_LINE_EM;

  private PlayerLayoutMetrics() {}

  static int dp(float density, int v) {
    return com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.dp(density, v);
  }

  static int episodeLinePx(float density) {
    return com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.episodeLinePx(density);
  }

  static int statusY(float density, int cutT) {
    return com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.statusY(density, cutT);
  }

  static int statusH(float density) {
    return com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.statusH(density);
  }

  static int topY(float density, int cutT) {
    return com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.topY(density, cutT);
  }

  static int topBarBottom(float density, int cutT) {
    return com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.topBarBottom(density, cutT);
  }

  static int bottomPad(float density, int cutB) {
    return com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.bottomPad(density, cutB);
  }

  static int bottomBarTop(int height, float density, int cutB) {
    return com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.bottomBarTop(
        height, density, cutB);
  }

  static int sideMargin(float density, int cutLeft, int cutRight) {
    return com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.sideMargin(
        density, cutLeft, cutRight);
  }

  static final class Box {
    final int x, y, w, h;

    Box(int x, int y, int w, int h) {
      this.x = x;
      this.y = y;
      this.w = w;
      this.h = h;
    }

    int cx() {
      return x + w / 2;
    }

    int cy() {
      return y + h / 2;
    }

    int right() {
      return x + w;
    }

    int bottom() {
      return y + h;
    }
  }

  static final class Overlay {
    final int margin, touch, gap, seekTrack, thumb;
    final Box camera,
        lock,
        speed,
        prev,
        play,
        next,
        audio,
        cc,
        episodes,
        back,
        title,
        topStatus,
        decoder,
        aspect,
        pip,
        more,
        episode,
        time,
        seek,
        status,
        statusTime,
        statusNet;

    Overlay(
        int margin,
        int touch,
        int gap,
        int seekTrack,
        int thumb,
        Box camera,
        Box lock,
        Box speed,
        Box prev,
        Box play,
        Box next,
        Box audio,
        Box cc,
        Box episodes,
        Box back,
        Box title,
        Box topStatus,
        Box decoder,
        Box aspect,
        Box pip,
        Box more,
        Box episode,
        Box time,
        Box seek,
        Box status,
        Box statusTime,
        Box statusNet) {
      this.margin = margin;
      this.touch = touch;
      this.gap = gap;
      this.seekTrack = seekTrack;
      this.thumb = thumb;
      this.camera = camera;
      this.lock = lock;
      this.speed = speed;
      this.prev = prev;
      this.play = play;
      this.next = next;
      this.audio = audio;
      this.cc = cc;
      this.episodes = episodes;
      this.back = back;
      this.title = title;
      this.topStatus = topStatus;
      this.decoder = decoder;
      this.aspect = aspect;
      this.pip = pip;
      this.more = more;
      this.episode = episode;
      this.time = time;
      this.seek = seek;
      this.status = status;
      this.statusTime = statusTime;
      this.statusNet = statusNet;
    }
  }

  static Overlay measure(
      int width,
      int height,
      float density,
      int cutL,
      int cutT,
      int cutR,
      int cutB,
      boolean prevOn,
      boolean nextOn,
      boolean episodesOn,
      boolean dragging,
      int topBottom,
      int bottomTop) {
    return measure(
        width,
        height,
        density,
        cutL,
        cutT,
        cutR,
        cutB,
        prevOn,
        nextOn,
        episodesOn,
        dragging,
        topBottom,
        bottomTop,
        0,
        0,
        0);
  }

  static Overlay measure(
      int width,
      int height,
      float density,
      int cutL,
      int cutT,
      int cutR,
      int cutB,
      boolean prevOn,
      boolean nextOn,
      boolean episodesOn,
      boolean dragging,
      int topBottom,
      int bottomTop,
      int timePx,
      int statusPx,
      int decoderPx) {
    int[] flat =
        com.guocheng.mediapocket.playerlayout.PlayerLayoutMetricsRules.measureFlat(
            width,
            height,
            density,
            cutL,
            cutT,
            cutR,
            cutB,
            prevOn,
            nextOn,
            episodesOn,
            dragging,
            topBottom,
            bottomTop,
            timePx,
            statusPx,
            decoderPx);
    return fromFlat(flat);
  }

  private static Box boxAt(int[] flat, int idx) {
    int o = 5 + idx * 4;
    if (flat == null || o + 3 >= flat.length) return null;
    if (flat[o] == -1 && flat[o + 1] == -1 && flat[o + 2] == -1 && flat[o + 3] == -1) return null;
    return new Box(flat[o], flat[o + 1], flat[o + 2], flat[o + 3]);
  }

  private static Overlay fromFlat(int[] flat) {
    if (flat == null || flat.length < 5) {
      return new Overlay(0, 0, 0, 0, 0, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null);
    }
    return new Overlay(
        flat[0],
        flat[1],
        flat[2],
        flat[3],
        flat[4],
        boxAt(flat, 0),
        boxAt(flat, 1),
        boxAt(flat, 2),
        boxAt(flat, 3),
        boxAt(flat, 4),
        boxAt(flat, 5),
        boxAt(flat, 6),
        boxAt(flat, 7),
        boxAt(flat, 8),
        boxAt(flat, 9),
        boxAt(flat, 10),
        boxAt(flat, 11),
        boxAt(flat, 12),
        boxAt(flat, 13),
        boxAt(flat, 14),
        boxAt(flat, 15),
        boxAt(flat, 16),
        boxAt(flat, 17),
        boxAt(flat, 18),
        boxAt(flat, 19),
        boxAt(flat, 20),
        boxAt(flat, 21));
  }
}

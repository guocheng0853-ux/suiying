package com.guocheng.mediapocket.playernoise;

/** Portable PlayerOverlay.noiseText: true when a text view carries player status noise to hide. */
public final class PlayerNoiseRules {
  private PlayerNoiseRules() {}

  public static boolean noiseText(String blob) {
    return blob.contains("播放源") || blob.contains("准备连接") || blob.contains("缓冲") || blob.contains("视频轨")
        || blob.contains("窗口") || blob.contains("正在播放") || blob.contains("HTTP") || blob.contains("硬件")
        || blob.contains("本源还等") || blob.contains("总尝试");
  }
}

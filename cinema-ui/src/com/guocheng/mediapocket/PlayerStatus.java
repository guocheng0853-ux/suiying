package com.guocheng.mediapocket;

/** 顶栏状态行：系统时间、网速、电量。每一项都能单独关掉。 */
final class PlayerStatus {
  private PlayerStatus() {}

  static String clock(int hour, int minute) {
    return com.guocheng.mediapocket.playerstatus.PlayerStatusRules.clock(hour, minute);
  }

  static String net(long bytesPerSec) {
    return com.guocheng.mediapocket.playerstatus.PlayerStatusRules.net(bytesPerSec);
  }

  /** 0–6 格、7 满格、8 充电，一共 9 档。 */
  static int batteryLevel(int percent, boolean charging) {
    return com.guocheng.mediapocket.playerstatus.PlayerStatusRules.batteryLevel(percent, charging);
  }

  static String battery(int percent, boolean charging) {
    return com.guocheng.mediapocket.playerstatus.PlayerStatusRules.battery(percent, charging);
  }

  static String batteryPercent(int percent) {
    return com.guocheng.mediapocket.playerstatus.PlayerStatusRules.batteryPercent(percent);
  }

  static String line(
      boolean time, boolean net, boolean battery, String clock, String speed, String batt) {
    return com.guocheng.mediapocket.playerstatus.PlayerStatusRules.line(
        time, net, battery, clock, speed, batt);
  }
}

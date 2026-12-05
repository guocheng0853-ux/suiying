package com.guocheng.mediapocket.playerstatus;

/** PlayerStatusRules for the APK via {@link rustanything.PlayerstatusRsNative} (ADR-010). */
public final class PlayerStatusRules {
  private PlayerStatusRules() {}

  public static String clock(int hour, int minute) {
    return rustanything.PlayerstatusRsNative.call_clock(hour, minute);
  }

  public static String net(long bytesPerSec) {
    return rustanything.PlayerstatusRsNative.call_net(bytesPerSec);
  }

  public static int batteryLevel(int percent, boolean charging) {
    return rustanything.PlayerstatusRsNative.call_batteryLevel(percent, charging);
  }

  public static String battery(int percent, boolean charging) {
    return rustanything.PlayerstatusRsNative.call_battery(percent, charging);
  }

  public static String batteryPercent(int percent) {
    return rustanything.PlayerstatusRsNative.call_batteryPercent(percent);
  }

  public static String line(
      boolean time, boolean net, boolean battery, String clock, String speed, String batt) {
    return rustanything.PlayerstatusRsNative.call_line(
        time,
        net,
        battery,
        clock == null ? "" : clock,
        speed == null ? "" : speed,
        batt == null ? "" : batt);
  }
}

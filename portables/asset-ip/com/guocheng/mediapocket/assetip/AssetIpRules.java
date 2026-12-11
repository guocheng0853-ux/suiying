package com.guocheng.mediapocket.assetip;

import java.util.Locale;

/**
 * Portable Asset path strip + WifiManager IPv4 int formatting (no Android I/O).
 */
public final class AssetIpRules {
  private AssetIpRules() {}

  /** CatVod {@code Asset.open}: strip {@code assets://} prefix. */
  public static String stripAssets(String fileName) {
    if (fileName == null) return "";
    return fileName.replace("assets://", "");
  }

  /**
   * CatVod {@code Util.getWifiAddress} dotted-quad from little-endian int
   * ({@code WifiManager.getConnectionInfo().getIpAddress()}). {@code 0} → empty.
   */
  public static String formatIpv4(int ip) {
    if (ip == 0) return "";
    return String.format(
        Locale.US, "%d.%d.%d.%d", ip & 0xFF, (ip >> 8) & 0xFF, (ip >> 16) & 0xFF, (ip >> 24) & 0xFF);
  }

  /** True when {@code nifName} should be considered for {@code getHostAddress(keyword)}. */
  public static boolean ifaceMatch(String nifName, String keyword) {
    if (nifName == null) nifName = "";
    if (keyword == null) keyword = "";
    return keyword.isEmpty() || nifName.startsWith(keyword);
  }
}

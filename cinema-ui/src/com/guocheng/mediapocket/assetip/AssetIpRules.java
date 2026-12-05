package com.guocheng.mediapocket.assetip;

/** AssetIpRules for the APK via {@link rustanything.AssetipRsNative} (ADR-010). */
public final class AssetIpRules {
  private AssetIpRules() {}

  public static String stripAssets(String fileName) {
    if (fileName == null) return "";
    return rustanything.AssetipRsNative.call_stripAssets(fileName);
  }

  public static String formatIpv4(int ip) {
    return rustanything.AssetipRsNative.call_formatIpv4(ip);
  }

  public static boolean ifaceMatch(String nifName, String keyword) {
    if (nifName == null) nifName = "";
    if (keyword == null) keyword = "";
    return rustanything.AssetipRsNative.call_ifaceMatch(nifName, keyword);
  }
}

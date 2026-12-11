package com.guocheng.mediapocket;

/**
 * 插件市场安装链接门面。纯逻辑在 {@link
 * com.guocheng.mediapocket.marketinstall.MarketInstallRules}（rust-anything 可移植单元）。
 */
final class MarketInstallRules {
  private MarketInstallRules() {}

  static String manifest(String value) {
    return com.guocheng.mediapocket.marketinstall.MarketInstallRules.manifest(value);
  }
}

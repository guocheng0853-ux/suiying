package com.guocheng.mediapocket.marketinstall;

/** MarketInstallRules for the APK via {@link rustanything.MarketInstallRsNative} (ADR-010). */
public final class MarketInstallRules {
    private MarketInstallRules() {}

    @SuppressWarnings("unchecked")
    public static String manifest(String value) {
        return (String) rustanything.MarketInstallRsNative.invoke(
            "manifest",
            new rustanything.RustAnythingJson.TypeRef<String>() {}.type(),
            value);
    }
}
package com.github.catvod.utils;

import com.github.catvod.Init;

import java.io.InputStream;

public class Asset {

    public static InputStream open(String fileName) {
        try {
            String path;
            try {
                Class<?> c = Class.forName("com.guocheng.mediapocket.assetip.AssetIpRules");
                path = (String) c.getMethod("stripAssets", String.class).invoke(null, fileName);
            } catch (Throwable e) {
                path = fileName.replace("assets://", "");
            }
            return Init.context().getAssets().open(path);
        } catch (Exception e) {
            return null;
        }
    }

    public static String read(String fileName) {
        try {
            return Path.read(open(fileName));
        } catch (Exception e) {
            return "";
        }
    }
}

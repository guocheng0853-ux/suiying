package com.github.catvod.utils;

import java.util.Locale;

/** CatVod Trans facade: locale gate stays here; conversion via TransRules (Rust JNI). */
public class Trans {

    private static final boolean ENABLE;

    static {
        ENABLE = "TW".equals(Locale.getDefault().getCountry());
    }

    public static boolean pass() {
        return !ENABLE;
    }

    public static String s2t(String text) {
        return text == null ? null : s2t(pass(), text);
    }

    public static String t2s(String text) {
        return text == null ? null : t2s(pass(), text);
    }

    public static String s2t(boolean pass, String text) {
        try {
            Class<?> c = Class.forName("com.guocheng.mediapocket.trans.TransRules");
            return (String) c.getMethod("s2t", boolean.class, String.class).invoke(null, pass, text);
        } catch (Throwable e) {
            return pass || text == null || text.isEmpty() ? text : text;
        }
    }

    public static String t2s(boolean pass, String text) {
        try {
            Class<?> c = Class.forName("com.guocheng.mediapocket.trans.TransRules");
            return (String) c.getMethod("t2s", boolean.class, String.class).invoke(null, pass, text);
        } catch (Throwable e) {
            return pass || text == null || text.isEmpty() ? text : text;
        }
    }
}

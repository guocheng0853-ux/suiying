package com.guocheng.mediapocket.backupwrap;

import rustanything.BackupwrapRsNative;
import rustanything.RustAnythingError;

/** BackupWrapRules for the APK via {@link rustanything.BackupwrapRsNative} (ADR-010). */
public final class BackupWrapRules {
    private BackupWrapRules() {}

    /** The Rust port of `com.guocheng.mediapocket.backupwrap.BackupWrapRules.jsonEscape(String s)` (`portables/backup-wrap/com/guocheng/mediapocket/backupwrap/BackupWrapRules.java:23`). */
    @SuppressWarnings("unchecked")
    public static String jsonEscape(String s) {
        return BackupwrapRsNative.call_jsonEscape(s);
    }

    /** The Rust port of `com.guocheng.mediapocket.backupwrap.BackupWrapRules.encode(String[] keys, String[] values, boolean withSecrets, String[] secretKeys, String[] secretFields)` (`portables/backup-wrap/com/guocheng/mediapocket/backupwrap/BackupWrapRules.java:95`). */
    @SuppressWarnings("unchecked")
    public static String encode(String[] keys, String[] values, boolean withSecrets, String[] secretKeys, String[] secretFields) {
        return BackupwrapRsNative.call_encode(keys, values, withSecrets, secretKeys, secretFields);
    }

    /** The Rust port of `com.guocheng.mediapocket.backupwrap.BackupWrapRules.skip(String key)` (`portables/backup-wrap/com/guocheng/mediapocket/backupwrap/BackupWrapRules.java:137`). */
    @SuppressWarnings("unchecked")
    public static boolean skip(String key) {
        return BackupwrapRsNative.call_skip(key);
    }

    /** The Rust port of `com.guocheng.mediapocket.backupwrap.BackupWrapRules.includeKey(boolean withSecrets, boolean secretKey, boolean keyDirty)` (`portables/backup-wrap/com/guocheng/mediapocket/backupwrap/BackupWrapRules.java:148`). */
    @SuppressWarnings("unchecked")
    public static boolean includeKey(boolean withSecrets, boolean secretKey, boolean keyDirty) {
        return BackupwrapRsNative.call_includeKey(withSecrets, secretKey, keyDirty);
    }

    /** The Rust port of `com.guocheng.mediapocket.backupwrap.BackupWrapRules.secretKey(String key)` (`portables/backup-wrap/com/guocheng/mediapocket/backupwrap/BackupWrapRules.java:154`). */
    @SuppressWarnings("unchecked")
    public static boolean secretKey(String key) {
        return BackupwrapRsNative.call_secretKey(key);
    }

    /** The Rust port of `com.guocheng.mediapocket.backupwrap.BackupWrapRules.secretField(String k)` (`portables/backup-wrap/com/guocheng/mediapocket/backupwrap/BackupWrapRules.java:168`). */
    @SuppressWarnings("unchecked")
    public static boolean secretField(String k) {
        return BackupwrapRsNative.call_secretField(k);
    }

    /** The Rust port of `com.guocheng.mediapocket.backupwrap.BackupWrapRules.scrubText(String s)` (`portables/backup-wrap/com/guocheng/mediapocket/backupwrap/BackupWrapRules.java:179`). */
    @SuppressWarnings("unchecked")
    public static String scrubText(String s) {
        return BackupwrapRsNative.call_scrubText(s);
    }

    /** The Rust port of `com.guocheng.mediapocket.backupwrap.BackupWrapRules.wrap(String version, long created, boolean withSecrets, String prefsJson)` (`portables/backup-wrap/com/guocheng/mediapocket/backupwrap/BackupWrapRules.java:260`). */
    @SuppressWarnings("unchecked")
    public static String wrap(String version, long created, boolean withSecrets, String prefsJson) {
        return BackupwrapRsNative.call_wrap(version, created, withSecrets, prefsJson);
    }

    /** The Rust port of `com.guocheng.mediapocket.backupwrap.BackupWrapRules.sealed(String text)` (`portables/backup-wrap/com/guocheng/mediapocket/backupwrap/BackupWrapRules.java:276`). */
    @SuppressWarnings("unchecked")
    public static boolean sealed(String text) {
        return BackupwrapRsNative.call_sealed(text);
    }

    /** The Rust port of `com.guocheng.mediapocket.backupwrap.BackupWrapRules.sealJson(String b64Salt, String b64Iv, String b64Data, int iter)` (`portables/backup-wrap/com/guocheng/mediapocket/backupwrap/BackupWrapRules.java:287`). */
    @SuppressWarnings("unchecked")
    public static String sealJson(String b64Salt, String b64Iv, String b64Data, int iter) {
        return BackupwrapRsNative.call_sealJson(b64Salt, b64Iv, b64Data, iter);
    }

    /** The Rust port of `com.guocheng.mediapocket.backupwrap.BackupWrapRules.parseSealedJson(String text)` (`portables/backup-wrap/com/guocheng/mediapocket/backupwrap/BackupWrapRules.java:302`). */
    @SuppressWarnings("unchecked")
    public static String[] parseSealedJson(String text) {
        return BackupwrapRsNative.call_parseSealedJson(text);
    }

    /** The Rust port of `com.guocheng.mediapocket.backupwrap.BackupWrapRules.sealPasswordFault(String password)` (`portables/backup-wrap/com/guocheng/mediapocket/backupwrap/BackupWrapRules.java:353`). */
    @SuppressWarnings("unchecked")
    public static String sealPasswordFault(String password) {
        return BackupwrapRsNative.call_sealPasswordFault(password);
    }

    /** The Rust port of `com.guocheng.mediapocket.backupwrap.BackupWrapRules.unsealPasswordFault(String password)` (`portables/backup-wrap/com/guocheng/mediapocket/backupwrap/BackupWrapRules.java:358`). */
    @SuppressWarnings("unchecked")
    public static String unsealPasswordFault(String password) {
        return BackupwrapRsNative.call_unsealPasswordFault(password);
    }

    /** The Rust port of `com.guocheng.mediapocket.backupwrap.BackupWrapRules.sealIterFault(int iter)` (`portables/backup-wrap/com/guocheng/mediapocket/backupwrap/BackupWrapRules.java:363`). */
    @SuppressWarnings("unchecked")
    public static String sealIterFault(int iter) {
        return BackupwrapRsNative.call_sealIterFault(iter);
    }

    /** The Rust port of `com.guocheng.mediapocket.backupwrap.BackupWrapRules.b64Encode(String s)` (`portables/backup-wrap/com/guocheng/mediapocket/backupwrap/BackupWrapRules.java:370`). */
    @SuppressWarnings("unchecked")
    public static String b64Encode(String s) {
        return BackupwrapRsNative.call_b64Encode(s);
    }

    /** The Rust port of `com.guocheng.mediapocket.backupwrap.BackupWrapRules.b64EncodeBytes(byte[] b)` (`portables/backup-wrap/com/guocheng/mediapocket/backupwrap/BackupWrapRules.java:375`). */
    @SuppressWarnings("unchecked")
    public static String b64EncodeBytes(byte[] b) {
        return BackupwrapRsNative.call_b64EncodeBytes(b);
    }

    /** The Rust port of `com.guocheng.mediapocket.backupwrap.BackupWrapRules.b64Decode(String s)` (`portables/backup-wrap/com/guocheng/mediapocket/backupwrap/BackupWrapRules.java:380`). */
    @SuppressWarnings("unchecked")
    public static byte[] b64Decode(String s) {
        return BackupwrapRsNative.call_b64Decode(s);
    }

    /** The Rust port of `com.guocheng.mediapocket.backupwrap.BackupWrapRules.fileName(String version, long now)` (`portables/backup-wrap/com/guocheng/mediapocket/backupwrap/BackupWrapRules.java:391`). */
    @SuppressWarnings("unchecked")
    public static String fileName(String version, long now) {
        return BackupwrapRsNative.call_fileName(version, now);
    }
}

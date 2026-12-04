package com.guocheng.mediapocket.offlinequeue;

/** OfflineQueueRules for the APK via {@link rustanything.OfflinequeueRsNative} (ADR-010). */
public final class OfflineQueueRules {
    private OfflineQueueRules() {}

    public static final String TRANSCODE = "这个片源服务器只允许转码播放，无法下载原文件";
    public static final String DONE = "这一集已经下载完成";
    public static final String QUEUED = "这一集已在下载队列里";
    public static final String PAUSED = "这一集已暂停，可在「我的 → 离线下载」里继续";
    public static final String IN_BATCH = "本批已经包含这一集";
    public static final String LOOPBACK = "这个地址只在播放时临时有效，无法下载";


    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.duplicate(String status)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:26`). */
    @SuppressWarnings("unchecked")
    public static String duplicate(String status) {
        return (String) rustanything.OfflinequeueRsNative.invoke("duplicate", new rustanything.RustAnythingJson.TypeRef<String>() {}.type(), status);
    }

    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.embyKey(String server, String item)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:41`). */
    @SuppressWarnings("unchecked")
    public static String embyKey(String server, String item) {
        return rustanything.OfflinequeueRsNative.call_embyKey(server, item);
    }

    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.fusionKey(String config, String site, String flag, String value)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:45`). */
    @SuppressWarnings("unchecked")
    public static String fusionKey(String config, String site, String flag, String value) {
        return rustanything.OfflinequeueRsNative.call_fusionKey(config, site, flag, value);
    }

    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.urlKey(String url)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:49`). */
    @SuppressWarnings("unchecked")
    public static String urlKey(String url) {
        return rustanything.OfflinequeueRsNative.call_urlKey(url);
    }

    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.keyOf(String kind, String server, String item, String config, String site, String flag, String value, String url)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:53`). */
    @SuppressWarnings("unchecked")
    public static String keyOf(String kind, String server, String item, String config, String site, String flag, String value, String url) {
        return rustanything.OfflinequeueRsNative.call_keyOf(kind, server, item, config, site, flag, value, url);
    }

    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.rank(String status)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:63`). */
    @SuppressWarnings("unchecked")
    public static int rank(String status) {
        return rustanything.OfflinequeueRsNative.call_rank(status);
    }

    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.plan(String[] keys, String[] names, String[] urls, boolean[] transcodeOnly, String[] existingKeys, String[] existingStatus)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:71`). */
    @SuppressWarnings("unchecked")
    public static String[] plan(String[] keys, String[] names, String[] urls, boolean[] transcodeOnly, String[] existingKeys, String[] existingStatus) {
        return rustanything.OfflinequeueRsNative.call_plan(keys, names, urls, transcodeOnly, existingKeys, existingStatus);
    }

    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.earlyRefuse(String raw)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:126`). */
    @SuppressWarnings("unchecked")
    public static String earlyRefuse(String raw) {
        return (String) rustanything.OfflinequeueRsNative.invoke("earlyRefuse", new rustanything.RustAnythingJson.TypeRef<String>() {}.type(), raw);
    }

    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.playerBlock(String url, boolean infoHash, boolean emby, boolean knowDirect, boolean direct, boolean refetch)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:136`). */
    @SuppressWarnings("unchecked")
    public static String playerBlock(String url, boolean infoHash, boolean emby, boolean knowDirect, boolean direct, boolean refetch) {
        return (String) rustanything.OfflinequeueRsNative.invoke("playerBlock", new rustanything.RustAnythingJson.TypeRef<String>() {}.type(), url, infoHash, emby, knowDirect, direct, refetch);
    }

    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.loopback(String url)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:146`). */
    @SuppressWarnings("unchecked")
    public static boolean loopback(String url) {
        return rustanything.OfflinequeueRsNative.call_loopback(url);
    }

    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.dialogBlock(String status, String earlyUrl, boolean transcodeOnly)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:155`). */
    @SuppressWarnings("unchecked")
    public static String dialogBlock(String status, String earlyUrl, boolean transcodeOnly) {
        return (String) rustanything.OfflinequeueRsNative.invoke("dialogBlock", new rustanything.RustAnythingJson.TypeRef<String>() {}.type(), status, earlyUrl, transcodeOnly);
    }

    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.accept(boolean cancelled, String skip)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:162`). */
    @SuppressWarnings("unchecked")
    public static int accept(boolean cancelled, String skip) {
        return rustanything.OfflinequeueRsNative.call_accept(cancelled, skip);
    }

    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.allowed(String[] block, int[] indexes)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:167`). */
    @SuppressWarnings("unchecked")
    public static int[] allowed(String[] block, int[] indexes) {
        return rustanything.OfflinequeueRsNative.call_allowed(block, indexes);
    }

    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.selectable(String[] block, int i)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:177`). */
    @SuppressWarnings("unchecked")
    public static boolean selectable(String[] block, int i) {
        return rustanything.OfflinequeueRsNative.call_selectable(block, i);
    }

    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.scopeEnqueue(String[] block, int[] indexes)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:181`). */
    @SuppressWarnings("unchecked")
    public static int[] scopeEnqueue(String[] block, int[] indexes) {
        return rustanything.OfflinequeueRsNative.call_scopeEnqueue(block, indexes);
    }

    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.scopeSkips(String[] block, int[] indexes)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:190`). */
    @SuppressWarnings("unchecked")
    public static String[] scopeSkips(String[] block, int[] indexes) {
        return rustanything.OfflinequeueRsNative.call_scopeSkips(block, indexes);
    }

    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.requestNotifyNow(boolean player)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:199`). */
    @SuppressWarnings("unchecked")
    public static boolean requestNotifyNow(boolean player) {
        return rustanything.OfflinequeueRsNative.call_requestNotifyNow(player);
    }

    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.deferNotify(boolean player, boolean asked, boolean granted)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:203`). */
    @SuppressWarnings("unchecked")
    public static boolean deferNotify(boolean player, boolean asked, boolean granted) {
        return rustanything.OfflinequeueRsNative.call_deferNotify(player, asked, granted);
    }

    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.requestNotifyOnResume(boolean player, boolean deferred, boolean asked, boolean granted)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:207`). */
    @SuppressWarnings("unchecked")
    public static boolean requestNotifyOnResume(boolean player, boolean deferred, boolean asked, boolean granted) {
        return rustanything.OfflinequeueRsNative.call_requestNotifyOnResume(player, deferred, asked, granted);
    }

    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.redact(String text)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:212`). */
    @SuppressWarnings("unchecked")
    public static String redact(String text) {
        return rustanything.OfflinequeueRsNative.call_redact(text);
    }

    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.findProtocol(String text, int from)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:230`). */
    @SuppressWarnings("unchecked")
    public static int findProtocol(String text, int from) {
        return rustanything.OfflinequeueRsNative.call_findProtocol(text, from);
    }

    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.scanUrl(String text, int at)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:241`). */
    @SuppressWarnings("unchecked")
    public static int scanUrl(String text, int at) {
        return rustanything.OfflinequeueRsNative.call_scanUrl(text, at);
    }

    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.redactMagnets(String text)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:248`). */
    @SuppressWarnings("unchecked")
    public static String redactMagnets(String text) {
        return rustanything.OfflinequeueRsNative.call_redactMagnets(text);
    }

    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.indexOfIgnore(String text, String key, int from)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:273`). */
    @SuppressWarnings("unchecked")
    public static int indexOfIgnore(String text, String key, int from) {
        return rustanything.OfflinequeueRsNative.call_indexOfIgnore(text, key, from);
    }

    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.region(String text, int i, String p)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:279`). */
    @SuppressWarnings("unchecked")
    public static boolean region(String text, int i, String p) {
        return rustanything.OfflinequeueRsNative.call_region(text, i, p);
    }

    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.hostOf(String url)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:321`). */
    @SuppressWarnings("unchecked")
    public static String hostOf(String url) {
        return rustanything.OfflinequeueRsNative.call_hostOf(url);
    }

    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.summary(int enqueued, String[] skipReasons)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:330`). */
    @SuppressWarnings("unchecked")
    public static String summary(int enqueued, String[] skipReasons) {
        return rustanything.OfflinequeueRsNative.call_summary(enqueued, skipReasons);
    }

    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.tail(int current, int size)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:350`). */
    @SuppressWarnings("unchecked")
    public static int[] tail(int current, int size) {
        return rustanything.OfflinequeueRsNative.call_tail(current, size);
    }

    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.resumeIndex(String[] ids, boolean[] played, boolean[] started, String preferred)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:358`). */
    @SuppressWarnings("unchecked")
    public static int resumeIndex(String[] ids, boolean[] played, boolean[] started, String preferred) {
        return rustanything.OfflinequeueRsNative.call_resumeIndex(ids, played, started, preferred);
    }

    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.lastTrue(boolean[] flags)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:370`). */
    @SuppressWarnings("unchecked")
    public static int lastTrue(boolean[] flags) {
        return rustanything.OfflinequeueRsNative.call_lastTrue(flags);
    }

    /** The Rust port of `com.guocheng.mediapocket.offlinequeue.OfflineQueueRules.nz(String s)` (`portables/offline-queue/com/guocheng/mediapocket/offlinequeue/OfflineQueueRules.java:377`). */
    @SuppressWarnings("unchecked")
    public static String nz(String s) {
        return rustanything.OfflinequeueRsNative.call_nz(s);
    }
}

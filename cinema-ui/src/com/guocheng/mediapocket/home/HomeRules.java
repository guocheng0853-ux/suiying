package com.guocheng.mediapocket.home;

/** HomeRules for the APK via {@link rustanything.HomeRsNative} (ADR-010). */
public final class HomeRules {
    private HomeRules() {}

    public static final String[] TABS = {"首页", "收藏", "搜索", "我的"};
    public static final int[] TAB_ICONS = {0, 2, 1, 4};
    public static final String EMBY_MANAGE = "action:emby";


    /** The Rust port of `com.guocheng.mediapocket.home.HomeRules.tabIcon(int i)` (`portables/home/com/guocheng/mediapocket/home/HomeRules.java:18`). */
    @SuppressWarnings("unchecked")
    public static int tabIcon(int i) {
        return rustanything.HomeRsNative.call_tabIcon(i);
    }

    /** The Rust port of `com.guocheng.mediapocket.home.HomeRules.navAlias(String selected)` (`portables/home/com/guocheng/mediapocket/home/HomeRules.java:22`). */
    @SuppressWarnings("unchecked")
    public static String navAlias(String selected) {
        return rustanything.HomeRsNative.call_navAlias(selected);
    }

    /** The Rust port of `com.guocheng.mediapocket.home.HomeRules.tabIndex(String selected)` (`portables/home/com/guocheng/mediapocket/home/HomeRules.java:30`). */
    @SuppressWarnings("unchecked")
    public static int tabIndex(String selected) {
        return rustanything.HomeRsNative.call_tabIndex(selected);
    }

    /** The Rust port of `com.guocheng.mediapocket.home.HomeRules.progress(int positionMs, int durationMs, int runtimeMinutes)` (`portables/home/com/guocheng/mediapocket/home/HomeRules.java:36`). */
    @SuppressWarnings("unchecked")
    public static float progress(int positionMs, int durationMs, int runtimeMinutes) {
        return rustanything.HomeRsNative.call_progress(positionMs, durationMs, runtimeMinutes);
    }

    /** The Rust port of `com.guocheng.mediapocket.home.HomeRules.shouldStoreDuration(int durationMs, int storedMs)` (`portables/home/com/guocheng/mediapocket/home/HomeRules.java:48`). */
    @SuppressWarnings("unchecked")
    public static boolean shouldStoreDuration(int durationMs, int storedMs) {
        return rustanything.HomeRsNative.call_shouldStoreDuration(durationMs, storedMs);
    }

    /** The Rust port of `com.guocheng.mediapocket.home.HomeRules.cardTitle(String fusionTitle, String name, boolean hasFusionSite)` (`portables/home/com/guocheng/mediapocket/home/HomeRules.java:52`). */
    @SuppressWarnings("unchecked")
    public static String cardTitle(String fusionTitle, String name, boolean hasFusionSite) {
        return rustanything.HomeRsNative.call_cardTitle(fusionTitle, name, hasFusionSite);
    }

    /** The Rust port of `com.guocheng.mediapocket.home.HomeRules.resumeLine(String base, int posMs, int durMs)` (`portables/home/com/guocheng/mediapocket/home/HomeRules.java:63`). */
    @SuppressWarnings("unchecked")
    public static String resumeLine(String base, int posMs, int durMs) {
        return rustanything.HomeRsNative.call_resumeLine(base, posMs, durMs);
    }

    /** The Rust port of `com.guocheng.mediapocket.home.HomeRules.sourceHint(String id, String type)` (`portables/home/com/guocheng/mediapocket/home/HomeRules.java:78`). */
    @SuppressWarnings("unchecked")
    public static String sourceHint(String id, String type) {
        return rustanything.HomeRsNative.call_sourceHint(id, type);
    }

    /** The Rust port of `com.guocheng.mediapocket.home.HomeRules.episodeLabel(String lastEpisode)` (`portables/home/com/guocheng/mediapocket/home/HomeRules.java:88`). */
    @SuppressWarnings("unchecked")
    public static String episodeLabel(String lastEpisode) {
        return rustanything.HomeRsNative.call_episodeLabel(lastEpisode);
    }

    /** The Rust port of `com.guocheng.mediapocket.home.HomeRules.numericBadge(String raw)` (`portables/home/com/guocheng/mediapocket/home/HomeRules.java:101`). */
    @SuppressWarnings("unchecked")
    public static String numericBadge(String raw) {
        return rustanything.HomeRsNative.call_numericBadge(raw);
    }

    /** The Rust port of `com.guocheng.mediapocket.home.HomeRules.embyServersLabel(int n)` (`portables/home/com/guocheng/mediapocket/home/HomeRules.java:114`). */
    @SuppressWarnings("unchecked")
    public static String embyServersLabel(int n) {
        return rustanything.HomeRsNative.call_embyServersLabel(n);
    }

    /** The Rust port of `com.guocheng.mediapocket.home.HomeRules.keepsHomeProvider(String optionId)` (`portables/home/com/guocheng/mediapocket/home/HomeRules.java:118`). */
    @SuppressWarnings("unchecked")
    public static boolean keepsHomeProvider(String optionId) {
        return rustanything.HomeRsNative.call_keepsHomeProvider(optionId);
    }

    /** The Rust port of `com.guocheng.mediapocket.home.HomeRules.selectedId(String provider, String sourceId)` (`portables/home/com/guocheng/mediapocket/home/HomeRules.java:122`). */
    @SuppressWarnings("unchecked")
    public static String selectedId(String provider, String sourceId) {
        return rustanything.HomeRsNative.call_selectedId(provider, sourceId);
    }

    /** The Rust port of `com.guocheng.mediapocket.home.HomeRules.labelFor(String id)` (`portables/home/com/guocheng/mediapocket/home/HomeRules.java:134`). */
    @SuppressWarnings("unchecked")
    public static String labelFor(String id) {
        return rustanything.HomeRsNative.call_labelFor(id);
    }

    /** The Rust port of `com.guocheng.mediapocket.home.HomeRules.apply(String optionId)` (`portables/home/com/guocheng/mediapocket/home/HomeRules.java:143`). */
    @SuppressWarnings("unchecked")
    public static String[] apply(String optionId) {
        return rustanything.HomeRsNative.call_apply(optionId);
    }

    /** The Rust port of `com.guocheng.mediapocket.home.HomeRules.keepOnResume(boolean homeVisible, int childCount)` (`portables/home/com/guocheng/mediapocket/home/HomeRules.java:159`). */
    @SuppressWarnings("unchecked")
    public static boolean keepOnResume(boolean homeVisible, int childCount) {
        return rustanything.HomeRsNative.call_keepOnResume(homeVisible, childCount);
    }

    /** The Rust port of `com.guocheng.mediapocket.home.HomeRules.keepOnResume2(boolean homeVisible, boolean detailVisible, int childCount)` (`portables/home/com/guocheng/mediapocket/home/HomeRules.java:163`). */
    @SuppressWarnings("unchecked")
    public static boolean keepOnResume2(boolean homeVisible, boolean detailVisible, int childCount) {
        return rustanything.HomeRsNative.call_keepOnResume2(homeVisible, detailVisible, childCount);
    }

    /** The Rust port of `com.guocheng.mediapocket.home.HomeRules.sectionShown(String hidden, String key)` (`portables/home/com/guocheng/mediapocket/home/HomeRules.java:167`). */
    @SuppressWarnings("unchecked")
    public static boolean sectionShown(String hidden, String key) {
        return rustanything.HomeRsNative.call_sectionShown(hidden, key);
    }

    /** The Rust port of `com.guocheng.mediapocket.home.HomeRules.toggleSection(String hidden, String key)` (`portables/home/com/guocheng/mediapocket/home/HomeRules.java:173`). */
    @SuppressWarnings("unchecked")
    public static String toggleSection(String hidden, String key) {
        return rustanything.HomeRsNative.call_toggleSection(hidden, key);
    }

    /** The Rust port of `com.guocheng.mediapocket.home.HomeRules.resumeHidden(String[] store, String id)` (`portables/home/com/guocheng/mediapocket/home/HomeRules.java:186`). */
    @SuppressWarnings("unchecked")
    public static boolean resumeHidden(String[] store, String id) {
        return rustanything.HomeRsNative.call_resumeHidden(store, id);
    }

    /** The Rust port of `com.guocheng.mediapocket.home.HomeRules.showKey(String fusionSite, String fusionVideo, String fusionConfig, String embyServer, String embySeries, String embyItem, String id)` (`portables/home/com/guocheng/mediapocket/home/HomeRules.java:192`). */
    @SuppressWarnings("unchecked")
    public static String showKey(String fusionSite, String fusionVideo, String fusionConfig, String embyServer, String embySeries, String embyItem, String id) {
        return rustanything.HomeRsNative.call_showKey(fusionSite, fusionVideo, fusionConfig, embyServer, embySeries, embyItem, id);
    }

    /** The Rust port of `com.guocheng.mediapocket.home.HomeRules.libraryTiles()` (`portables/home/com/guocheng/mediapocket/home/HomeRules.java:217`). */
    @SuppressWarnings("unchecked")
    public static String[][] libraryTiles() {
        return rustanything.HomeRsNative.call_libraryTiles();
    }
}

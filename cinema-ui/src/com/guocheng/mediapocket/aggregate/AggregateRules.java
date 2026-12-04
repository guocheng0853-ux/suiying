package com.guocheng.mediapocket.aggregate;

/** AggregateRules for the APK via {@link rustanything.AggregateRsNative} (ADR-010). */
public final class AggregateRules {
    private AggregateRules() {}

    public static final String EMBY = "emby", TVBOX = "tvbox", STREMIO = "stremio";
    public static final String[][] ROWS = {
      {"fresh", "最近更新", "movie"},
      {"movie", "电影", "movie"},
      {"series", "剧集", "series"},
      {"anime", "动漫", "series"},
      {"doc", "纪录片", "movie"}
    };
    public static final String[] FETCH_ROWS = {"movie", "series", "anime", "doc", "fresh"};
    public static final long FRESH_MS = 6L * 60L * 60L * 1000L;


    /** The Rust port of `com.guocheng.mediapocket.aggregate.AggregateRules.source(boolean hasEmbyServer, boolean hasFusionSite)` (`portables/aggregate/com/guocheng/mediapocket/aggregate/AggregateRules.java:60`). */
    @SuppressWarnings("unchecked")
    public static String source(boolean hasEmbyServer, boolean hasFusionSite) {
        return rustanything.AggregateRsNative.call_source(hasEmbyServer, hasFusionSite);
    }

    /** The Rust port of `com.guocheng.mediapocket.aggregate.AggregateRules.label(String source)` (`portables/aggregate/com/guocheng/mediapocket/aggregate/AggregateRules.java:66`). */
    @SuppressWarnings("unchecked")
    public static String label(String source) {
        return rustanything.AggregateRsNative.call_label(source);
    }

    /** The Rust port of `com.guocheng.mediapocket.aggregate.AggregateRules.animeText(String s)` (`portables/aggregate/com/guocheng/mediapocket/aggregate/AggregateRules.java:70`). */
    @SuppressWarnings("unchecked")
    public static boolean animeText(String s) {
        return rustanything.AggregateRsNative.call_animeText(s);
    }

    /** The Rust port of `com.guocheng.mediapocket.aggregate.AggregateRules.docText(String s)` (`portables/aggregate/com/guocheng/mediapocket/aggregate/AggregateRules.java:74`). */
    @SuppressWarnings("unchecked")
    public static boolean docText(String s) {
        return rustanything.AggregateRsNative.call_docText(s);
    }

    /** The Rust port of `com.guocheng.mediapocket.aggregate.AggregateRules.blockedLibrary(String type, String name)` (`portables/aggregate/com/guocheng/mediapocket/aggregate/AggregateRules.java:78`). */
    @SuppressWarnings("unchecked")
    public static boolean blockedLibrary(String type, String name) {
        return rustanything.AggregateRsNative.call_blockedLibrary(type, name);
    }

    /** The Rust port of `com.guocheng.mediapocket.aggregate.AggregateRules.rowForCategory(String name)` (`portables/aggregate/com/guocheng/mediapocket/aggregate/AggregateRules.java:84`). */
    @SuppressWarnings("unchecked")
    public static String rowForCategory(String name) {
        return rustanything.AggregateRsNative.call_rowForCategory(name);
    }

    /** The Rust port of `com.guocheng.mediapocket.aggregate.AggregateRules.rowForEmby(String cardType, String genresBlob, String libraryName, String collectionType)` (`portables/aggregate/com/guocheng/mediapocket/aggregate/AggregateRules.java:96`). */
    @SuppressWarnings("unchecked")
    public static String rowForEmby(String cardType, String genresBlob, String libraryName, String collectionType) {
        return rustanything.AggregateRsNative.call_rowForEmby(cardType, genresBlob, libraryName, collectionType);
    }

    /** The Rust port of `com.guocheng.mediapocket.aggregate.AggregateRules.key(String name)` (`portables/aggregate/com/guocheng/mediapocket/aggregate/AggregateRules.java:108`). */
    @SuppressWarnings("unchecked")
    public static String key(String name) {
        return rustanything.AggregateRsNative.call_key(name);
    }

    /** The Rust port of `com.guocheng.mediapocket.aggregate.AggregateRules.stripSequel(String name)` (`portables/aggregate/com/guocheng/mediapocket/aggregate/AggregateRules.java:117`). */
    @SuppressWarnings("unchecked")
    public static String stripSequel(String name) {
        return rustanything.AggregateRsNative.call_stripSequel(name);
    }

    /** The Rust port of `com.guocheng.mediapocket.aggregate.AggregateRules.sequelTag(String name)` (`portables/aggregate/com/guocheng/mediapocket/aggregate/AggregateRules.java:134`). */
    @SuppressWarnings("unchecked")
    public static String sequelTag(String name) {
        return rustanything.AggregateRsNative.call_sequelTag(name);
    }

    /** The Rust port of `com.guocheng.mediapocket.aggregate.AggregateRules.fold(String name)` (`portables/aggregate/com/guocheng/mediapocket/aggregate/AggregateRules.java:155`). */
    @SuppressWarnings("unchecked")
    public static String fold(String name) {
        return rustanything.AggregateRsNative.call_fold(name);
    }

    /** The Rust port of `com.guocheng.mediapocket.aggregate.AggregateRules.cnNum(String s)` (`portables/aggregate/com/guocheng/mediapocket/aggregate/AggregateRules.java:166`). */
    @SuppressWarnings("unchecked")
    public static int cnNum(String s) {
        return rustanything.AggregateRsNative.call_cnNum(s);
    }

    /** The Rust port of `com.guocheng.mediapocket.aggregate.AggregateRules.enNum(String s)` (`portables/aggregate/com/guocheng/mediapocket/aggregate/AggregateRules.java:181`). */
    @SuppressWarnings("unchecked")
    public static int enNum(String s) {
        return rustanything.AggregateRsNative.call_enNum(s);
    }

    /** The Rust port of `com.guocheng.mediapocket.aggregate.AggregateRules.resumeTitle(String cardTitle)` (`portables/aggregate/com/guocheng/mediapocket/aggregate/AggregateRules.java:191`). */
    @SuppressWarnings("unchecked")
    public static String resumeTitle(String cardTitle) {
        return rustanything.AggregateRsNative.call_resumeTitle(cardTitle);
    }

    /** The Rust port of `com.guocheng.mediapocket.aggregate.AggregateRules.yearOf(String year, String releaseInfo, String embyYear, String name)` (`portables/aggregate/com/guocheng/mediapocket/aggregate/AggregateRules.java:197`). */
    @SuppressWarnings("unchecked")
    public static int yearOf(String year, String releaseInfo, String embyYear, String name) {
        return rustanything.AggregateRsNative.call_yearOf(year, releaseInfo, embyYear, name);
    }

    /** The Rust port of `com.guocheng.mediapocket.aggregate.AggregateRules.sameIdent(String keyA, int yearA, String sequelA, String keyB, int yearB, String sequelB)` (`portables/aggregate/com/guocheng/mediapocket/aggregate/AggregateRules.java:206`). */
    @SuppressWarnings("unchecked")
    public static boolean sameIdent(String keyA, int yearA, String sequelA, String keyB, int yearB, String sequelB) {
        return rustanything.AggregateRsNative.call_sameIdent(keyA, yearA, sequelA, keyB, yearB, sequelB);
    }

    /** The Rust port of `com.guocheng.mediapocket.aggregate.AggregateRules.epoch(String s)` (`portables/aggregate/com/guocheng/mediapocket/aggregate/AggregateRules.java:213`). */
    @SuppressWarnings("unchecked")
    public static long epoch(String s) {
        return rustanything.AggregateRsNative.call_epoch(s);
    }

    /** The Rust port of `com.guocheng.mediapocket.aggregate.AggregateRules.utc(int y, int mo, int d, int h, int mi, int se)` (`portables/aggregate/com/guocheng/mediapocket/aggregate/AggregateRules.java:233`). */
    @SuppressWarnings("unchecked")
    public static long utc(int y, int mo, int d, int h, int mi, int se) {
        return rustanything.AggregateRsNative.call_utc(y, mo, d, h, mi, se);
    }

    /** The Rust port of `com.guocheng.mediapocket.aggregate.AggregateRules.almostFinished(long pos, long dur)` (`portables/aggregate/com/guocheng/mediapocket/aggregate/AggregateRules.java:240`). */
    @SuppressWarnings("unchecked")
    public static boolean almostFinished(long pos, long dur) {
        return rustanything.AggregateRsNative.call_almostFinished(pos, dur);
    }

    /** The Rust port of `com.guocheng.mediapocket.aggregate.AggregateRules.landscape(String background, String poster)` (`portables/aggregate/com/guocheng/mediapocket/aggregate/AggregateRules.java:244`). */
    @SuppressWarnings("unchecked")
    public static boolean landscape(String background, String poster) {
        return rustanything.AggregateRsNative.call_landscape(background, poster);
    }

    /** The Rust port of `com.guocheng.mediapocket.aggregate.AggregateRules.heroKicker(String aggHero, String aggSource, boolean hasEmby, boolean hasFusion)` (`portables/aggregate/com/guocheng/mediapocket/aggregate/AggregateRules.java:250`). */
    @SuppressWarnings("unchecked")
    public static String heroKicker(String aggHero, String aggSource, boolean hasEmby, boolean hasFusion) {
        return rustanything.AggregateRsNative.call_heroKicker(aggHero, aggSource, hasEmby, hasFusion);
    }

    /** The Rust port of `com.guocheng.mediapocket.aggregate.AggregateRules.waitMs(long deadlineNs, long nowNs, int capMs)` (`portables/aggregate/com/guocheng/mediapocket/aggregate/AggregateRules.java:256`). */
    @SuppressWarnings("unchecked")
    public static int waitMs(long deadlineNs, long nowNs, int capMs) {
        return rustanything.AggregateRsNative.call_waitMs(deadlineNs, nowNs, capMs);
    }

    /** The Rust port of `com.guocheng.mediapocket.aggregate.AggregateRules.stale(long savedAt, long now)` (`portables/aggregate/com/guocheng/mediapocket/aggregate/AggregateRules.java:263`). */
    @SuppressWarnings("unchecked")
    public static boolean stale(long savedAt, long now) {
        return rustanything.AggregateRsNative.call_stale(savedAt, now);
    }

    /** The Rust port of `com.guocheng.mediapocket.aggregate.AggregateRules.weakerLatest(int oldN, int newN)` (`portables/aggregate/com/guocheng/mediapocket/aggregate/AggregateRules.java:267`). */
    @SuppressWarnings("unchecked")
    public static boolean weakerLatest(int oldN, int newN) {
        return rustanything.AggregateRsNative.call_weakerLatest(oldN, newN);
    }

    /** The Rust port of `com.guocheng.mediapocket.aggregate.AggregateRules.embyKeep(int oldN, int newN, boolean failed)` (`portables/aggregate/com/guocheng/mediapocket/aggregate/AggregateRules.java:272`). */
    @SuppressWarnings("unchecked")
    public static boolean[] embyKeep(int oldN, int newN, boolean failed) {
        return rustanything.AggregateRsNative.call_embyKeep(oldN, newN, failed);
    }
}

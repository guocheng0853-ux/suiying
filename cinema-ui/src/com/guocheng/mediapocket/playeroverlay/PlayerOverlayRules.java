package com.guocheng.mediapocket.playeroverlay;

/** PlayerOverlayRules for the APK via {@link rustanything.PlayeroverlayRsNative} (ADR-010). */
public final class PlayerOverlayRules {
  private PlayerOverlayRules() {}

  public static final String AUDIO = "audio", SUBTITLE = "subtitle", EPISODES = "episodes";

  public static String bottomAction(int index) {
    return rustanything.PlayeroverlayRsNative.call_bottomAction(index);
  }

  public static String decoderLabel(String mode, boolean softwareKnown, boolean software) {
    return rustanything.PlayeroverlayRsNative.call_decoderLabel(
        mode == null ? "" : mode, softwareKnown, software);
  }

  public static String toggleDecode(String mode, boolean softwareKnown, boolean software) {
    return rustanything.PlayeroverlayRsNative.call_toggleDecode(
        mode == null ? "" : mode, softwareKnown, software);
  }

  public static String[] decodeChoices() {
    return rustanything.PlayeroverlayRsNative.call_decodeChoices();
  }

  public static String decoderDisplay(String label) {
    return rustanything.PlayeroverlayRsNative.call_decoderDisplay(label == null ? "" : label);
  }

  public static String gestureGuide(int seek, float hold, boolean doubleTapCenterPauses) {
    return rustanything.PlayeroverlayRsNative.call_gestureGuide(seek, hold, doubleTapCenterPauses);
  }

  public static String decodeChoiceLabel(String mode) {
    return rustanything.PlayeroverlayRsNative.call_decodeChoiceLabel(mode == null ? "" : mode);
  }

  public static boolean canToggleDecode(boolean hasVideo, boolean hasUrl) {
    return rustanything.PlayeroverlayRsNative.call_canToggleDecode(hasVideo, hasUrl);
  }

  public static boolean chipReceivesTap(
      boolean button, int width, int height, boolean clickable, boolean focusable) {
    return rustanything.PlayeroverlayRsNative.call_chipReceivesTap(
        button, width, height, clickable, focusable);
  }

  public static String decodeHud(String tier) {
    return rustanything.PlayeroverlayRsNative.call_decodeHud(tier == null ? "" : tier);
  }

  public static boolean hwEnabled(String tier) {
    return rustanything.PlayeroverlayRsNative.call_hwEnabled(tier == null ? "" : tier);
  }

  public static boolean directRendering(String tier) {
    return rustanything.PlayeroverlayRsNative.call_directRendering(tier == null ? "" : tier);
  }

  public static String header(String[] headerPairs, String name) {
    return rustanything.PlayeroverlayRsNative.call_header(
        headerPairs == null ? new String[0] : headerPairs, name == null ? "" : name);
  }

  public static String[] decodeOptions(String tier, boolean file, String[] headerPairs) {
    return rustanything.PlayeroverlayRsNative.call_decodeOptions(
        tier == null ? "" : tier, file, headerPairs == null ? new String[0] : headerPairs);
  }

  public static float clampRate(float v) {
    return rustanything.PlayeroverlayRsNative.call_clampRate(v);
  }

  public static float stepSpeed(float current, int direction) {
    return rustanything.PlayeroverlayRsNative.call_stepSpeed(current, direction);
  }

  public static String speedPill(float v) {
    return rustanything.PlayeroverlayRsNative.call_speedPill(v);
  }

  public static int panelWidthPx(int screenPx, float density) {
    return rustanything.PlayeroverlayRsNative.call_panelWidthPx(screenPx, density);
  }

  public static String mmss(long ms) {
    return rustanything.PlayeroverlayRsNative.call_mmss(ms);
  }

  public static String clock(int posMs, int durMs) {
    return rustanything.PlayeroverlayRsNative.call_clock(posMs, durMs);
  }

  public static boolean showStatus(boolean rendered, boolean terminal, String text) {
    return rustanything.PlayeroverlayRsNative.call_showStatus(
        rendered, terminal, text == null ? "" : text);
  }

  public static String presentEpisode(String raw) {
    return rustanything.PlayeroverlayRsNative.call_presentEpisode(raw == null ? "" : raw);
  }

  public static boolean showNeighbor(String id) {
    return rustanything.PlayeroverlayRsNative.call_showNeighbor(id == null ? "" : id);
  }

  public static boolean showEpisodes(int videos, boolean series, boolean tvbox) {
    return rustanything.PlayeroverlayRsNative.call_showEpisodes(videos, series, tvbox);
  }

  public static String embyLine(String line) {
    return rustanything.PlayeroverlayRsNative.call_embyLine(line == null ? "" : line);
  }

  public static String tidyEpisode(String raw) {
    return rustanything.PlayeroverlayRsNative.call_tidyEpisode(raw == null ? "" : raw);
  }

  public static String fromId(String id) {
    return rustanything.PlayeroverlayRsNative.call_fromId(id == null ? "" : id);
  }

  public static boolean one(String text, String description, String key) {
    return rustanything.PlayeroverlayRsNative.call_one(
        text == null ? "" : text,
        description == null ? "" : description,
        key == null ? "" : key);
  }

  public static boolean starts(String value, String prefix) {
    return rustanything.PlayeroverlayRsNative.call_starts(
        value == null ? "" : value, prefix == null ? "" : prefix);
  }

  public static boolean retiredBottom(String text, String description, boolean legacySpeed) {
    return rustanything.PlayeroverlayRsNative.call_retiredBottom(
        text == null ? "" : text, description == null ? "" : description, legacySpeed);
  }
}

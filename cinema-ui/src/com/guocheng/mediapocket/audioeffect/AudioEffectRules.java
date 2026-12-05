package com.guocheng.mediapocket.audioeffect;

/** AudioEffectRules for the APK via {@link rustanything.AudioEffectRsNative} (ADR-010). */
public final class AudioEffectRules {
  private AudioEffectRules() {}

  public static final String OFF = "off",
      DIALOG = "dialog",
      NIGHT = "night",
      AKG = "akg",
      ANIME = "anime",
      CINEMA = "cinema",
      DOCUMENTARY = "documentary",
      VARIETY = "variety",
      VINTAGE = "vintage",
      PRESET = "preset:";
  public static final float[] CINEMA_BANDS = {5f, 4.5f, 2.5f, 0f, -1.5f, -0.5f, 1.5f, 2.5f, 2.5f, 3f};
  public static final float CINEMA_PREAMP = -5f;
  public static final float[] DOCUMENTARY_BANDS = {
    0f, 0.5f, 1.5f, 1.5f, 0.5f, 1f, 3f, 3f, 1f, -0.5f
  };
  public static final float DOCUMENTARY_PREAMP = -3f;
  public static final float[] VARIETY_BANDS = {-3f, -2f, -0.5f, 0f, 1f, 2f, 3f, 3f, 2.5f, 1.5f};
  public static final float VARIETY_PREAMP = -3f;
  public static final float[] VINTAGE_BANDS = {1f, 2f, 2.5f, 1.5f, 0.5f, 0f, 1f, 0f, -2.5f, -6f};
  public static final float VINTAGE_PREAMP = -2.5f;
  public static final String[] CURATED = {
    OFF, CINEMA, DIALOG, NIGHT, DOCUMENTARY, VARIETY, VINTAGE, ANIME, AKG
  };
  public static final float[] AKG_BANDS = {4f, 4f, 2.5f, 0f, -1f, 0f, 1f, 2f, 1.5f, 2.5f};
  public static final float AKG_PREAMP = -3f;
  public static final float[] ANIME_BANDS = {1f, 2f, 1f, -2f, -1f, 1f, 3f, 4f, 3f, 2f};
  public static final float ANIME_PREAMP = -3.5f;
  public static final float[] DIALOG_BANDS = {-6f, -5f, -3f, -1f, 1f, 3f, 4.5f, 4.5f, 3f, 0f};
  public static final float DIALOG_PREAMP = -4f;
  public static final float[] NIGHT_BANDS = {-12f, -10f, -7f, -3f, 0f, 2f, 3f, 2f, 0f, -2f};
  public static final float NIGHT_PREAMP = -2f;
  public static final String[][] NAMES = {
    {"Flat", "平直"},
    {"Classical", "古典"},
    {"Club", "俱乐部"},
    {"Dance", "舞曲"},
    {"Full bass", "重低音"},
    {"Full bass and treble", "低音 + 高音"},
    {"Full treble", "高音"},
    {"Headphones", "耳机"},
    {"Large Hall", "大厅"},
    {"Live", "现场"},
    {"Party", "派对"},
    {"Pop", "流行"},
    {"Reggae", "雷鬼"},
    {"Rock", "摇滚"},
    {"Ska", "斯卡"},
    {"Soft", "柔和"},
    {"Soft rock", "轻摇滚"},
    {"Techno", "电子"}
  };

  public static String chinese(String english) {
    return rustanything.AudioEffectRsNative.call_chinese(english);
  }

  public static String normalize(String saved) {
    return rustanything.AudioEffectRsNative.call_normalize(saved);
  }

  public static int presetIndex(String saved) {
    return rustanything.AudioEffectRsNative.call_presetIndex(saved);
  }

  public static float[] curve(String saved, int bands) {
    Object raw = rustanything.AudioEffectRsNative.invoke("curve", Object.class, saved, bands);
    if (raw == null) return null;
    return (float[]) rustanything.RustAnythingJson.convert(raw, float[].class);
  }

  public static String label(String saved, String presetName) {
    return rustanything.AudioEffectRsNative.call_label(saved, presetName);
  }

  public static String hint(String value) {
    return rustanything.AudioEffectRsNative.call_hint(value);
  }
}

package com.guocheng.mediapocket;

/**
 * 音效门面。纯逻辑在 {@link com.guocheng.mediapocket.audioeffect.AudioEffectRules}（rust-anything
 * 可移植单元）。
 */
final class AudioEffectRules {
  private AudioEffectRules() {}

  static final String OFF = com.guocheng.mediapocket.audioeffect.AudioEffectRules.OFF;
  static final String DIALOG = com.guocheng.mediapocket.audioeffect.AudioEffectRules.DIALOG;
  static final String NIGHT = com.guocheng.mediapocket.audioeffect.AudioEffectRules.NIGHT;
  static final String AKG = com.guocheng.mediapocket.audioeffect.AudioEffectRules.AKG;
  static final String ANIME = com.guocheng.mediapocket.audioeffect.AudioEffectRules.ANIME;
  static final String CINEMA = com.guocheng.mediapocket.audioeffect.AudioEffectRules.CINEMA;
  static final String DOCUMENTARY =
      com.guocheng.mediapocket.audioeffect.AudioEffectRules.DOCUMENTARY;
  static final String VARIETY = com.guocheng.mediapocket.audioeffect.AudioEffectRules.VARIETY;
  static final String VINTAGE = com.guocheng.mediapocket.audioeffect.AudioEffectRules.VINTAGE;
  static final String PRESET = com.guocheng.mediapocket.audioeffect.AudioEffectRules.PRESET;
  static final float[] CINEMA_BANDS =
      com.guocheng.mediapocket.audioeffect.AudioEffectRules.CINEMA_BANDS;
  static final float CINEMA_PREAMP =
      com.guocheng.mediapocket.audioeffect.AudioEffectRules.CINEMA_PREAMP;
  static final float[] DOCUMENTARY_BANDS =
      com.guocheng.mediapocket.audioeffect.AudioEffectRules.DOCUMENTARY_BANDS;
  static final float DOCUMENTARY_PREAMP =
      com.guocheng.mediapocket.audioeffect.AudioEffectRules.DOCUMENTARY_PREAMP;
  static final float[] VARIETY_BANDS =
      com.guocheng.mediapocket.audioeffect.AudioEffectRules.VARIETY_BANDS;
  static final float VARIETY_PREAMP =
      com.guocheng.mediapocket.audioeffect.AudioEffectRules.VARIETY_PREAMP;
  static final float[] VINTAGE_BANDS =
      com.guocheng.mediapocket.audioeffect.AudioEffectRules.VINTAGE_BANDS;
  static final float VINTAGE_PREAMP =
      com.guocheng.mediapocket.audioeffect.AudioEffectRules.VINTAGE_PREAMP;
  static final String[] CURATED = com.guocheng.mediapocket.audioeffect.AudioEffectRules.CURATED;
  static final float[] AKG_BANDS = com.guocheng.mediapocket.audioeffect.AudioEffectRules.AKG_BANDS;
  static final float AKG_PREAMP = com.guocheng.mediapocket.audioeffect.AudioEffectRules.AKG_PREAMP;
  static final float[] ANIME_BANDS =
      com.guocheng.mediapocket.audioeffect.AudioEffectRules.ANIME_BANDS;
  static final float ANIME_PREAMP =
      com.guocheng.mediapocket.audioeffect.AudioEffectRules.ANIME_PREAMP;
  static final float[] DIALOG_BANDS =
      com.guocheng.mediapocket.audioeffect.AudioEffectRules.DIALOG_BANDS;
  static final float DIALOG_PREAMP =
      com.guocheng.mediapocket.audioeffect.AudioEffectRules.DIALOG_PREAMP;
  static final float[] NIGHT_BANDS =
      com.guocheng.mediapocket.audioeffect.AudioEffectRules.NIGHT_BANDS;
  static final float NIGHT_PREAMP =
      com.guocheng.mediapocket.audioeffect.AudioEffectRules.NIGHT_PREAMP;
  static final String[][] NAMES = com.guocheng.mediapocket.audioeffect.AudioEffectRules.NAMES;

  static String chinese(String english) {
    return com.guocheng.mediapocket.audioeffect.AudioEffectRules.chinese(english);
  }

  static String normalize(String saved) {
    return com.guocheng.mediapocket.audioeffect.AudioEffectRules.normalize(saved);
  }

  static int presetIndex(String saved) {
    return com.guocheng.mediapocket.audioeffect.AudioEffectRules.presetIndex(saved);
  }

  static float[] curve(String saved, int bands) {
    return com.guocheng.mediapocket.audioeffect.AudioEffectRules.curve(saved, bands);
  }

  static String label(String saved, String presetName) {
    return com.guocheng.mediapocket.audioeffect.AudioEffectRules.label(saved, presetName);
  }

  static String hint(String value) {
    return com.guocheng.mediapocket.audioeffect.AudioEffectRules.hint(value);
  }
}

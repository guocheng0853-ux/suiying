package com.guocheng.mediapocket;

import android.content.Context;
import android.graphics.Matrix;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;

/** Reframe on both async image delivery and rotation, without allocating a bitmap. */
final class HeroImage extends ImageView {
  HeroImage(Context context) {
    super(context);
    setScaleType(ScaleType.MATRIX);
  }

  @Override public void setImageDrawable(Drawable drawable) {
    super.setImageDrawable(drawable);
    reframe();
  }

  @Override protected void onSizeChanged(int w, int h, int oldW, int oldH) {
    super.onSizeChanged(w, h, oldW, oldH);
    reframe();
  }

  private void reframe() {
    Drawable d = getDrawable();
    int w = getWidth(), h = getHeight();
    if (d == null || w <= 0 || h <= 0) return;
    float iw = d.getIntrinsicWidth(), ih = d.getIntrinsicHeight();
    if (iw <= 0 || ih <= 0) return;
    float scale = Math.max(w / iw, h / ih);
    float bias = HeroArt.verticalBias(iw / ih, (float) w / h);
    Matrix m = new Matrix();
    m.setScale(scale, scale);
    m.postTranslate((w - iw * scale) * .5f, (h - ih * scale) * bias);
    setImageMatrix(m);
  }
}

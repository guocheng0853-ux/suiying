package com.guocheng.mediapocket;
import android.content.Context;import android.graphics.*;import android.widget.FrameLayout;
/**
 * 首页海报页（横版大图，以及影视仓的模糊底 + 竖图）。
 * 片名和操作区保留画面，轮播指示点下方才完全过渡到页面底色。
 */
final class FadeFrame extends FrameLayout {
 final Paint mask=new Paint(Paint.ANTI_ALIAS_FLAG);
 int captionTop=-1,fadeSpan=1,maskHeight=-1,overlay;float fadeStart;
 FadeFrame(Context c){super(c);fadeSpan=Math.round(180*c.getResources().getDisplayMetrics().density);setBackgroundColor(0);setWillNotDraw(false);}
 void setCaptionTop(int top,int span){if(top==captionTop&&span==fadeSpan)return;captionTop=top;fadeSpan=span;maskHeight=-1;invalidate();}
 /** 底色到透明的普通渐变，盖在画面上。不再每帧 saveLayer + DST_IN。 */
 void setOverlay(int color){if(color==overlay)return;overlay=color;maskHeight=-1;invalidate();}
 void ensureMask(int h){if(h==maskHeight||h<=0)return;maskHeight=h;
  float caption=captionTop>0 ? Math.min(h*.76f,captionTop) : h*.60f;
  fadeStart=Math.max(0,caption-Math.min(fadeSpan,h*.34f));
  int rgb=overlay&0x00ffffff;
  boolean light=Color.luminance(overlay)>.45f;
  // 标题处先建立对比度，按钮下仍透出海报，最后一小段再融入货架底色。
  float titleStop=(caption-fadeStart)/(h-fadeStart);
  float actionStop=(h*.89f-fadeStart)/(h-fadeStart);
  if(light){
   // 浅色主题：画面从透明自然过渡到页面底色，避免黑灰"发白"。
   // 标题区加一层很浅的深色（18% 黑）托住片名对比度，
   // 轮播点下方再融入浅色底。
   mask.setShader(new LinearGradient(0,fadeStart,0,h,
       new int[]{0x00000000,0x2e000000,rgb|0x4d000000,rgb|0x99000000,rgb|0xff000000},
       new float[]{0f,titleStop,actionStop,(h*.94f-fadeStart)/(h-fadeStart),1f},Shader.TileMode.CLAMP));
  }else{
   mask.setShader(new LinearGradient(0,fadeStart,0,h,
       new int[]{rgb,rgb|0x80000000,rgb|0x9c000000,rgb|0xff000000},
       new float[]{0f,titleStop,actionStop,1f},Shader.TileMode.CLAMP));
  }}
 @Override public void draw(Canvas c){
  int w=getWidth(),h=getHeight();if(w==0||h==0){super.draw(c);return;}
  super.draw(c);if(overlay==0)return;ensureMask(h);c.drawRect(0,fadeStart,w,h,mask);
 }
}

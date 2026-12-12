package com.guocheng.mediapocket;
import android.app.Activity;import android.graphics.drawable.GradientDrawable;import android.os.Build;import android.view.*;import android.widget.*;
/**
 * 方向 A：海报铺满到系统栏后面，标题和播放在左下。片源卡跟标题、按钮同一列，不浮在人物上。
 * 宽屏这一列大约 42% 宽，窄屏通栏。离开详情时 restore 把滚动区放回去。
 */
final class PosterDetail {
 static final int CHROME=0x6d70506f,BACK_TEXT=0x6d705070,BACK_W=0x6d705071,SEARCH_TEXT=0x6d705076,SEARCH_W=0x6d705077;
 private PosterDetail(){}
 static int dp(Activity a,int n){return Math.round(n*a.getResources().getDisplayMetrics().density);}
 static boolean wide(Activity a){float d=a.getResources().getDisplayMetrics().density;int px=a.getResources().getDisplayMetrics().widthPixels;return PosterDetailRules.wide(d<=0?0:Math.round(px/d));}
 static abstract class Clicks {void play(){}void line(){}void download(){}void favorite(){}void more(){}}
 static final class Page {
  final Button play;final TextView meta;final View card,videoRow,audioRow,videoChev,audioChev,fav;final TextView videoTitle,videoSub,audioTitle,audioSub;final ImageView favIcon;
  Page(Button play,TextView meta,View card,View videoRow,TextView videoTitle,TextView videoSub,View videoChev,View audioRow,TextView audioTitle,TextView audioSub,View audioChev,View fav,ImageView favIcon){this.play=play;this.meta=meta;this.card=card;this.videoRow=videoRow;this.videoTitle=videoTitle;this.videoSub=videoSub;this.videoChev=videoChev;this.audioRow=audioRow;this.audioTitle=audioTitle;this.audioSub=audioSub;this.audioChev=audioChev;this.fav=fav;this.favIcon=favIcon;}
  void setMeta(String text){String s=text==null?"":text;meta.setText(s);meta.setVisibility(s.isEmpty()?View.GONE:View.VISIBLE);}
  void setPlay(String label,boolean enabled,Runnable action){play.setText(label==null||label.isEmpty()?"播放":label);play.setContentDescription(play.getText());play.setEnabled(enabled);play.setOnClickListener(enabled&&action!=null?v->action.run():null);}
  void setTracks(PosterDetailRules.Card c,Runnable video,Runnable audio){PosterDetailRules.Card cardInfo=c==null?PosterDetailRules.empty():c;boolean showV=!cardInfo.videoTitle.isEmpty(),showA=!cardInfo.audioTitle.isEmpty();card.setVisibility(showV||showA?View.VISIBLE:View.GONE);bindRow(videoRow,videoTitle,videoSub,videoChev,showV,cardInfo.videoTitle,cardInfo.videoSub,video);bindRow(audioRow,audioTitle,audioSub,audioChev,showA,cardInfo.audioTitle,cardInfo.audioSub,audio);}
  void setFavorite(boolean on){GradientDrawable bg=fav.getBackground() instanceof GradientDrawable?(GradientDrawable)fav.getBackground():null;if(bg!=null)bg.setStroke(Math.max(1,dp((Activity)fav.getContext(),1)),on?CinemaTheme.GOLD:0x55f4f1ea);int glyph=Math.max(14,fav.getLayoutParams()!=null&&fav.getLayoutParams().width>0?Math.round(fav.getLayoutParams().width/((Activity)fav.getContext()).getResources().getDisplayMetrics().density)-22:18);favIcon.setImageDrawable(new PosterGlyphs(on?PosterGlyphs.HEART_ON:PosterGlyphs.HEART,dp((Activity)fav.getContext(),glyph)).tint(on?CinemaTheme.GOLD:CinemaTheme.INK));String talk=on?"取消收藏":"收藏";fav.setContentDescription(talk);CinemaControls.action(fav,talk);fav.setSelected(on);}
  static void bindRow(View row,TextView title,TextView sub,View chev,boolean show,String titleText,String subText,Runnable click){row.setVisibility(show?View.VISIBLE:View.GONE);if(!show)return;title.setText(titleText);sub.setText(subText==null?"":subText);sub.setVisibility(sub.getText().length()==0?View.GONE:View.VISIBLE);chev.setVisibility(click==null?View.GONE:View.VISIBLE);row.setOnClickListener(click==null?null:v->click.run());row.setClickable(click!=null);row.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);String talk=titleText+(subText==null||subText.isEmpty()?"":"，"+subText)+(click!=null?"，可切换":"");if(click!=null)CinemaControls.group(row,talk);else{row.setContentDescription(talk);row.setFocusable(false);}}
 }
 /** 固定海报铺在滚动内容后面，并让顶栏浮在画面上。 */
 static ImageView mount(Activity a,LinearLayout body,int card,boolean light){if(!(body.getParent() instanceof ScrollView))return new ImageView(a);ScrollView sv=(ScrollView)body.getParent();if(sv.getParent() instanceof FrameLayout&&"mp-poster".equals(((FrameLayout)sv.getParent()).getTag())){View art=((FrameLayout)sv.getParent()).findViewWithTag("mp-poster-art");return art instanceof ImageView?(ImageView)art:new ImageView(a);}
  LinearLayout root=(LinearLayout)sv.getParent();int idx=root.indexOfChild(sv);ViewGroup.LayoutParams lp=sv.getLayoutParams();root.removeView(sv);
  FrameLayout stage=new FrameLayout(a);stage.setTag("mp-poster");ImageView art=new ImageView(a);art.setTag("mp-poster-art");art.setScaleType(ImageView.ScaleType.CENTER_CROP);art.setBackgroundColor(0xff080706);art.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
  View veil=new View(a);veil.setBackground(new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP,new int[]{0xff080706,0xf2080706,0xc0080706,0x66080706,0x00080706}));veil.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
  View side=new View(a);side.setBackground(new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{0xb0080706,0x00080706,0x00000000}));side.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
  stage.addView(art,new FrameLayout.LayoutParams(-1,-1));stage.addView(veil,new FrameLayout.LayoutParams(-1,-1));stage.addView(side,new FrameLayout.LayoutParams(-1,-1));stage.addView(sv,new FrameLayout.LayoutParams(-1,-1));root.addView(stage,idx,lp);
  LinearLayout header=root.getChildCount()>0&&root.getChildAt(0) instanceof LinearLayout?(LinearLayout)root.getChildAt(0):null;
  Runnable lift=()->{if(!"mp-poster".equals(stage.getTag())||header==null)return;DetailLandscape.tuck(a,root,header);};
  if(header!=null)header.post(lift);else lift.run();
  chrome(a,root,true,card,light);DetailLandscape.posterEdge(a,root,true);return art;
 }
 static void restore(Activity a,LinearLayout body,int card,boolean light){if(a==null||body==null||!(body.getParent() instanceof ScrollView))return;ScrollView sv=(ScrollView)body.getParent();ViewParent parent=sv.getParent();  if(parent instanceof FrameLayout&&"mp-poster".equals(((FrameLayout)parent).getTag())){FrameLayout stage=(FrameLayout)parent;ViewGroup root=(ViewGroup)stage.getParent();int idx=root.indexOfChild(stage);ViewGroup.LayoutParams lp=stage.getLayoutParams();if(lp instanceof LinearLayout.LayoutParams){LinearLayout.LayoutParams sl=(LinearLayout.LayoutParams)lp;sl.topMargin=0;sl.height=0;sl.weight=1f;}stage.setTag(null);stage.removeView(sv);root.removeView(stage);root.addView(sv,idx,lp);parent=root;}
  if(parent instanceof LinearLayout){DetailLandscape.posterEdge(a,(LinearLayout)parent,false);chrome(a,(LinearLayout)parent,false,card,light);}
 }
 /** 海报态顶栏：返回 / 搜索收成 48dp 圆钮，半透明黑底+细描边，与下载收藏同系。 */
 static void chromeIcon(Activity a,TextView b,boolean on,int glyph,String a11y,int textTag,int wTag,int card){
  if(on){if(b.getTag(textTag)==null)b.setTag(textTag,b.getText().toString());ViewGroup.LayoutParams raw=b.getLayoutParams();if(b.getTag(wTag)==null&&raw!=null)b.setTag(wTag,raw.width);b.setText("");b.setContentDescription(a11y);b.setCompoundDrawables(null,null,null,null);b.setMinWidth(0);b.setMinimumWidth(0);b.setMinHeight(0);b.setMinimumHeight(0);b.setBackground(circle(a,0x66000000,0x55f4f1ea));b.setBackgroundTintList(null);if(raw instanceof LinearLayout.LayoutParams){raw.width=dp(a,48);raw.height=dp(a,48);b.setLayoutParams(raw);}b.setForeground(new PosterGlyphs(glyph,dp(a,18)).tint(CinemaTheme.INK));b.setForegroundGravity(Gravity.CENTER);b.setPadding(0,0,0,0);}
  else{Object saved=b.getTag(textTag);if(saved!=null)b.setText(saved.toString());b.setForeground(null);b.setCompoundDrawables(null,null,null,null);b.setBackground(round(a,card,12));b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(card));b.setTextColor(Ui.onFill(card));ViewGroup.LayoutParams raw=b.getLayoutParams();Object w=b.getTag(wTag);if(raw instanceof LinearLayout.LayoutParams&&w instanceof Integer){raw.width=(Integer)w;raw.height=-2;b.setLayoutParams(raw);}}
 }
 static void chrome(Activity a,LinearLayout root,boolean on,int card,boolean light){if(root==null||root.getChildCount()==0||!(root.getChildAt(0) instanceof LinearLayout))return;LinearLayout header=(LinearLayout)root.getChildAt(0);if(!on&&!"1".equals(header.getTag(CHROME)))return;header.setTag(CHROME,on?"1":null);header.setBackgroundColor(0);View back=header.getChildAt(0);
  if(back instanceof TextView)chromeIcon(a,(TextView)back,on,PosterGlyphs.BACK,"返回",BACK_TEXT,BACK_W,card);
  for(int i=1;i<header.getChildCount();i++){View child=header.getChildAt(i);if(child instanceof Button){Button button=(Button)child;String label=button.getText()==null?"":button.getText().toString();Object saved=button.getTag(SEARCH_TEXT);boolean search="搜索".equals(label)||(saved!=null&&"搜索".equals(saved.toString()))||"搜索".equals(button.getContentDescription()==null?null:button.getContentDescription().toString());if(search)chromeIcon(a,button,on,PosterGlyphs.SEARCH,"搜索",SEARCH_TEXT,SEARCH_W,card);else if(on){button.setTextColor(CinemaTheme.INK);button.setBackground(round(a,0x66000000,100));button.setBackgroundTintList(null);}else{button.setBackground(round(a,card,12));button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(card));button.setTextColor(Ui.onFill(card));}}
   else if(child instanceof TextView)child.setVisibility(on?View.INVISIBLE:View.VISIBLE);}
  if(root.getChildCount()>1&&root.getChildAt(1) instanceof TextView)root.getChildAt(1).setVisibility(on?View.GONE:View.VISIBLE);
  CinemaTheme.barIcons(a,on?false:light);
 }
 static void shadow(Activity a,TextView t){if(t==null||a==null)return;t.setShadowLayer(dp(a,4),0,dp(a,1),0xf0000000);}
 static Page hero(Activity a,LinearLayout body,String title,int accent,int onAccent,Clicks clicks){
  return hero(a,body,title,accent,onAccent,clicks,false);
 }
 static Page hero(Activity a,LinearLayout body,String title,int accent,int onAccent,Clicks clicks,boolean compact){boolean wide=wide(a);android.util.DisplayMetrics dm=a.getResources().getDisplayMetrics();int screen=dm.heightPixels,widthPx=dm.widthPixels;View spacer=new View(a);
  // 影院精修：略收 spacer，让标题+播放更稳坐在第一屏
  int rawSpacer=compact?PosterDetailRules.fusionSpacer(screen,dp(a,56),widthPx,dm.density):PosterDetailRules.spacer(screen,dp(a,56),widthPx,dm.density);
  int spacerHeight=Math.max(dp(a,120),(int)(rawSpacer*0.92f));
  body.addView(spacer,new LinearLayout.LayoutParams(-1,spacerHeight));
  if(compact){
   View frame=body.getParent() instanceof View ? (View)((View)body.getParent()).getParent() : null;
   if(frame!=null&&frame.getParent() instanceof LinearLayout){
    View header=((LinearLayout)frame.getParent()).getChildAt(0);
    spacer.post(()->{
     if(header.getHeight()<=0||frame.getHeight()<=0||spacer.getParent()!=body)return;
     int height=Math.max(dp(a,120),(int)(PosterDetailRules.fusionSpacer(frame.getHeight(),header.getHeight(),frame.getWidth(),dm.density)*0.92f));
     if(height!=spacerHeight)spacer.setLayoutParams(new LinearLayout.LayoutParams(-1,height));
    });
   }
  }
  LinearLayout top=new LinearLayout(a);top.setOrientation(LinearLayout.VERTICAL);
  LinearLayout left=new LinearLayout(a);left.setOrientation(LinearLayout.VERTICAL);int column=PosterDetailRules.infoColumn(widthPx,dm.density);
  TextView name=text(a,title==null||title.isEmpty()?"影片":title,28,CinemaTheme.INK);name.setTypeface(compact?android.graphics.Typeface.create("sans-serif-medium",android.graphics.Typeface.NORMAL):CinemaTheme.paperTitle(a));name.setMaxLines(2);name.setEllipsize(android.text.TextUtils.TruncateAt.END);shadow(a,name);left.addView(name);
  TextView meta=text(a,"",14,CinemaTheme.SOFT);meta.setPadding(0,dp(a,6),0,0);meta.setVisibility(View.GONE);meta.setMaxLines(3);meta.setEllipsize(android.text.TextUtils.TruncateAt.END);shadow(a,meta);left.addView(meta);
  // 第一屏：播放胶囊独占主行；次要动作缩到下一行，降低抢戏
  LinearLayout playRow=new LinearLayout(a);playRow.setGravity(Gravity.CENTER_VERTICAL);playRow.setPadding(0,dp(a,14),0,0);
  Button play=new CinemaButton(a,false);play.setText("播放");play.setTextSize(Ui.BODY);play.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);play.setTextColor(onAccent);play.setAllCaps(false);play.setBackground(round(a,accent,compact?14:100));play.setBackgroundTintList(null);play.setPadding(dp(a,20),0,dp(a,24),0);play.setCompoundDrawablePadding(dp(a,8));play.setCompoundDrawablesWithIntrinsicBounds(new PosterGlyphs(PosterGlyphs.PLAY,dp(a,16)).tint(onAccent),null,null,null);play.setElevation(dp(a,4));play.setEnabled(false);CinemaControls.action(play,"播放");playRow.addView(play,new LinearLayout.LayoutParams(compact?0:-2,dp(a,48),compact?1f:0f));
  left.addView(playRow);
  LinearLayout secondary=new LinearLayout(a);secondary.setGravity(Gravity.CENTER_VERTICAL);secondary.setPadding(0,dp(a,10),0,0);
  View line=icon(a,PosterGlyphs.GLOBE,"线路",clicks==null?null:clicks::line,Ui.TOUCH);View down=icon(a,PosterGlyphs.DOWN,"下载",clicks==null?null:clicks::download,Ui.TOUCH);FrameLayout fav=(FrameLayout)icon(a,PosterGlyphs.HEART,"收藏",clicks==null?null:clicks::favorite,Ui.TOUCH);View more=icon(a,PosterGlyphs.MORE,"更多",clicks==null?null:clicks::more,Ui.TOUCH);if(!compact)secondary.addView(line);
  if(compact)for(View v:new View[]{down,fav,more})v.setBackground(round(a,0xff242226,12));
  secondary.addView(down);secondary.addView(fav);secondary.addView(more);left.addView(secondary);
  View[] rows=trackCard(a);LinearLayout card=(LinearLayout)rows[0];LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.topMargin=dp(a,16);left.addView(card,cp);
  top.addView(left,new LinearLayout.LayoutParams(wide&&column>0&&column<widthPx?column:-1,-2));
  body.addView(top,new LinearLayout.LayoutParams(-1,-2));card.setVisibility(View.GONE);
  Page page=new Page(play,meta,card,(View)rows[1],(TextView)rows[2],(TextView)rows[3],(View)rows[4],(View)rows[5],(TextView)rows[6],(TextView)rows[7],(View)rows[8],fav,(ImageView)fav.getChildAt(0));
  page.setFavorite(false);if(compact)page.fav.setBackground(round(a,0xff242226,12));return page;
 }
 static View[] trackCard(Activity a){LinearLayout card=new LinearLayout(a);card.setOrientation(LinearLayout.VERTICAL);card.setPadding(dp(a,10),dp(a,6),dp(a,10),dp(a,6));card.setBackground(glassLight(a));
  View[] video=trackRow(a,PosterGlyphs.FILM);View[] audio=trackRow(a,0);card.addView((View)video[0]);card.addView((View)audio[0]);
  return new View[]{card,(View)video[0],(TextView)video[1],(TextView)video[2],(View)video[3],(View)audio[0],(TextView)audio[1],(TextView)audio[2],(View)audio[3]};}
 static View[] trackRow(Activity a,int glyph){LinearLayout row=new LinearLayout(a);row.setGravity(Gravity.CENTER_VERTICAL);row.setMinimumHeight(dp(a,Ui.TOUCH));row.setPadding(dp(a,2),dp(a,2),dp(a,2),dp(a,2));
  FrameLayout mark=new FrameLayout(a);GradientDrawable plate=new GradientDrawable();plate.setCornerRadius(dp(a,7));plate.setColor(0x662e2920);mark.setBackground(plate);
  ImageView icon=new ImageView(a);if(glyph==0)icon.setImageDrawable(new PlayerIcons(PlayerIcons.NOTE,dp(a,14)).tint(CinemaTheme.SOFT));else icon.setImageDrawable(new PosterGlyphs(glyph,dp(a,14)).tint(CinemaTheme.SOFT));mark.addView(icon,new FrameLayout.LayoutParams(dp(a,14),dp(a,14),Gravity.CENTER));row.addView(mark,new LinearLayout.LayoutParams(dp(a,24),dp(a,24)));
  LinearLayout words=new LinearLayout(a);words.setOrientation(LinearLayout.VERTICAL);words.setPadding(dp(a,8),0,dp(a,6),0);
  TextView title=text(a,"",12,CinemaTheme.SOFT);title.setTypeface(android.graphics.Typeface.create("sans-serif-medium",android.graphics.Typeface.NORMAL));title.setMaxLines(1);title.setEllipsize(android.text.TextUtils.TruncateAt.END);words.addView(title);
  TextView sub=text(a,"",12,CinemaTheme.MUTED);sub.setMaxLines(1);sub.setEllipsize(android.text.TextUtils.TruncateAt.END);words.addView(sub);row.addView(words,new LinearLayout.LayoutParams(0,-2,1f));
  ImageView chev=new ImageView(a);chev.setImageDrawable(new PosterGlyphs(PosterGlyphs.CHEV,dp(a,12)).tint(CinemaTheme.MUTED));row.addView(chev,new LinearLayout.LayoutParams(dp(a,12),dp(a,12)));
  return new View[]{row,title,sub,chev};}
 static View icon(Activity a,int glyph,String label,Runnable click){return icon(a,glyph,label,click,48);}
 static View icon(Activity a,int glyph,String label,Runnable click,int sizeDp){FrameLayout box=new FrameLayout(a);box.setBackground(circle(a,0x33000000,0x55f4f1ea));int glyphSize=Math.max(14,sizeDp-22);ImageView icon=new ImageView(a);icon.setImageDrawable(new PosterGlyphs(glyph,dp(a,glyphSize)).tint(CinemaTheme.INK));icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);box.addView(icon,new FrameLayout.LayoutParams(dp(a,glyphSize),dp(a,glyphSize),Gravity.CENTER));CinemaControls.action(box,label);if(click!=null)box.setOnClickListener(v->click.run());LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(a,sizeDp),dp(a,sizeDp));lp.leftMargin=dp(a,sizeDp>=48?10:8);box.setLayoutParams(lp);return box;}
 static TextView section(Activity a,LinearLayout body,String label,boolean chevron,Runnable click){return section(a,body,label,chevron,click,null);}
 /** jump 非空时，右侧箭头打开「跳至」。季 / 线路切换仍走 click，避免和跳集抢同一个入口。 */
 static TextView section(Activity a,LinearLayout body,String label,boolean chevron,Runnable click,Runnable jump){LinearLayout row=new LinearLayout(a);row.setOrientation(LinearLayout.HORIZONTAL);row.setGravity(Gravity.CENTER_VERTICAL);if(click!=null||jump!=null)row.setMinimumHeight(dp(a,48));
  TextView t=text(a,label,13,CinemaTheme.SOFT);t.setTypeface(android.graphics.Typeface.create("sans-serif-medium",android.graphics.Typeface.NORMAL));shadow(a,t);if(Build.VERSION.SDK_INT>=28)t.setAccessibilityHeading(true);row.addView(t,new LinearLayout.LayoutParams(-2,-2));
  if(chevron){ImageView c=new ImageView(a);c.setImageDrawable(new PosterGlyphs(PosterGlyphs.CHEV,dp(a,16)).tint(CinemaTheme.MUTED));c.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(dp(a,16),dp(a,16));ip.leftMargin=dp(a,6);row.addView(c,ip);}
  if(jump!=null){row.addView(new View(a),new LinearLayout.LayoutParams(0,dp(a,1),1f));FrameLayout hit=new FrameLayout(a);ImageView c=new ImageView(a);c.setImageDrawable(new PosterGlyphs(PosterGlyphs.CHEV,dp(a,16)).tint(CinemaTheme.MUTED));c.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);hit.addView(c,new FrameLayout.LayoutParams(dp(a,16),dp(a,16),Gravity.CENTER));hit.setOnClickListener(v->jump.run());CinemaControls.action(hit,"跳至");row.addView(hit,new LinearLayout.LayoutParams(dp(a,48),dp(a,48)));}
  Runnable rowClick=click!=null?click:jump;if(rowClick!=null){row.setOnClickListener(v->rowClick.run());CinemaControls.action(row,click!=null?label:"跳至");}
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(a,18);p.bottomMargin=dp(a,6);body.addView(row,p);return t;}
 /** 返回 true 时关掉对话框。集数无效或找不到时返回 false，对话框留着。 */
 interface EpisodePick {boolean pick(int episode);}
 static void askEpisode(Activity a,EpisodePick pick){if(a==null||a.isFinishing())return;
  android.app.Dialog d=new android.app.Dialog(a);d.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
  LinearLayout card=new LinearLayout(a);card.setOrientation(LinearLayout.VERTICAL);card.setPadding(dp(a,18),dp(a,16),dp(a,18),dp(a,14));
  GradientDrawable bg=new GradientDrawable();bg.setColor(0xf21c1914);bg.setCornerRadius(dp(a,16));card.setBackground(bg);
  TextView title=text(a,"跳至",18,CinemaTheme.INK);title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);card.addView(title);
  EditText input=new EditText(a);input.setSingleLine(true);input.setHint("输入要跳至的集数");input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);input.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);input.setTextColor(CinemaTheme.INK);input.setHintTextColor(CinemaTheme.MUTED);input.setTextSize(Ui.BODY);
  GradientDrawable box=new GradientDrawable();box.setColor(0x00000000);box.setCornerRadius(dp(a,8));box.setStroke(Math.max(1,dp(a,1)),CinemaTheme.GOLD);input.setBackground(box);input.setPadding(dp(a,12),0,dp(a,12),0);
  LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(-1,dp(a,48));ip.topMargin=dp(a,12);card.addView(input,ip);
  LinearLayout actions=new LinearLayout(a);actions.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);
  TextView cancel=text(a,"取消",15,CinemaTheme.SOFT);cancel.setGravity(Gravity.CENTER);cancel.setPadding(dp(a,12),0,dp(a,12),0);CinemaControls.action(cancel,"取消");cancel.setOnClickListener(v->d.dismiss());actions.addView(cancel,new LinearLayout.LayoutParams(-2,dp(a,Ui.TOUCH)));
  TextView ok=text(a,"确定",15,CinemaTheme.ON_GOLD);ok.setGravity(Gravity.CENTER);ok.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);ok.setBackground(round(a,CinemaTheme.GOLD,100));ok.setPadding(dp(a,16),0,dp(a,16),0);CinemaControls.action(ok,"确定");
  LinearLayout.LayoutParams op=new LinearLayout.LayoutParams(-2,dp(a,Ui.TOUCH));op.leftMargin=dp(a,8);actions.addView(ok,op);
  LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2);rp.topMargin=dp(a,12);card.addView(actions,rp);
  Runnable submit=()->{String raw=input.getText()==null?"":input.getText().toString().trim();int n;try{n=Integer.parseInt(raw);}catch(Exception bad){n=-1;}if(n<=0||n>100000){Toast.makeText(a,"请输入集数",Toast.LENGTH_SHORT).show();return;}if(pick!=null&&pick.pick(n))d.dismiss();};
  ok.setOnClickListener(v->submit.run());input.setOnEditorActionListener((v,action,ev)->{submit.run();return true;});
  d.setContentView(card);
  d.setOnShowListener(x->{android.view.Window w=d.getWindow();if(w==null)return;w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0));int sw=a.getResources().getDisplayMetrics().widthPixels;w.setLayout(Math.min(sw-dp(a,48),dp(a,360)),ViewGroup.LayoutParams.WRAP_CONTENT);w.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);});
  d.show();input.requestFocus();input.post(()->{android.view.inputmethod.InputMethodManager imm=(android.view.inputmethod.InputMethodManager)a.getSystemService(android.content.Context.INPUT_METHOD_SERVICE);if(imm!=null)imm.showSoftInput(input,android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);});
 }
 static HorizontalScrollView scroller(Activity a,LinearLayout strip){HorizontalScrollView hs=new HorizontalScrollView(a);hs.setHorizontalScrollBarEnabled(false);hs.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);strip.setOrientation(LinearLayout.HORIZONTAL);hs.addView(strip,new FrameLayout.LayoutParams(-2,-2));return hs;}
 static void reveal(HorizontalScrollView hs,View current){if(hs==null||current==null)return;hs.post(()->hs.scrollTo(Math.max(0,current.getLeft()-dp((Activity)hs.getContext(),16)),0));}
 static View tile(Activity a,String label,float progress,boolean watched,boolean current,Runnable play,Runnable more,Thumb thumb){boolean wide=wide(a);int w=dp(a,wide?148:132),h=dp(a,wide?84:74);
  FrameLayout frame=new FrameLayout(a);GradientDrawable clip=new GradientDrawable();clip.setCornerRadius(dp(a,9));clip.setColor(0xff19191c);frame.setBackground(clip);frame.setClipToOutline(true);
  ImageView image=new ImageView(a);image.setScaleType(ImageView.ScaleType.CENTER_CROP);frame.addView(image,new FrameLayout.LayoutParams(-1,-1));if(thumb!=null)thumb.into(image,w);
  View shade=new View(a);shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0x00000000,0xcc000000}));frame.addView(shade,new FrameLayout.LayoutParams(-1,dp(a,40),Gravity.BOTTOM));
  TextView lab=text(a,label,12,0xffffffff);lab.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);lab.setMaxLines(1);lab.setEllipsize(android.text.TextUtils.TruncateAt.END);lab.setShadowLayer(dp(a,3),0,dp(a,1),0xcc000000);FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM);lp.setMargins(dp(a,6),0,dp(a,6),progress>0?dp(a,8):dp(a,6));frame.addView(lab,lp);
  if(progress>0){View track=new View(a);track.setBackgroundColor(0x2effffff);frame.addView(track,new FrameLayout.LayoutParams(-1,dp(a,3),Gravity.BOTTOM));View bar=new View(a);bar.setBackgroundColor(CinemaTheme.GOLD);frame.addView(bar,new FrameLayout.LayoutParams(Math.max(dp(a,2),Math.round(w*Math.max(0f,Math.min(1f,progress)))),dp(a,3),Gravity.BOTTOM|Gravity.START));}
  if(watched){FrameLayout badge=new FrameLayout(a);GradientDrawable dot=new GradientDrawable();dot.setShape(GradientDrawable.OVAL);dot.setColor(CinemaTheme.GOLD);badge.setBackground(dot);ImageView check=new ImageView(a);check.setImageDrawable(new PosterGlyphs(PosterGlyphs.CHECK,dp(a,12)).tint(CinemaTheme.ON_GOLD));badge.addView(check,new FrameLayout.LayoutParams(dp(a,12),dp(a,12),Gravity.CENTER));FrameLayout.LayoutParams bp=new FrameLayout.LayoutParams(dp(a,18),dp(a,18),Gravity.TOP|Gravity.END);bp.setMargins(0,dp(a,5),dp(a,5),0);frame.addView(badge,bp);}
  if(current){GradientDrawable border=new GradientDrawable();border.setCornerRadius(dp(a,9));border.setStroke(dp(a,2),CinemaTheme.GOLD);border.setColor(0);frame.setForeground(border);frame.setTag("mp-ep-current");}
  frame.setOnClickListener(play==null?null:v->play.run());if(more!=null)frame.setOnLongClickListener(v->{more.run();return true;});
  String desc=(label==null?"剧集":label)+(watched?"，已看完":"")+(current?"，已选，当前":"")+"，播放";CinemaControls.action(frame,desc);frame.setSelected(current);
  LinearLayout.LayoutParams outer=new LinearLayout.LayoutParams(w,h);outer.rightMargin=dp(a,10);frame.setLayoutParams(outer);return frame;}
 interface Thumb {void into(ImageView image,int widthPx);}
 static View moreTile(Activity a,String label,Runnable click){boolean wide=wide(a);TextView t=text(a,label,12,CinemaTheme.SOFT);t.setGravity(Gravity.CENTER);t.setBackground(round(a,0x6619191c,9));t.setOnClickListener(v->click.run());CinemaControls.action(t,label);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(a,96),dp(a,wide?84:74));lp.rightMargin=dp(a,10);t.setLayoutParams(lp);return t;}
 static void placeholders(Activity a,LinearLayout strip,int n){boolean wide=wide(a);int w=dp(a,wide?148:132),h=dp(a,wide?84:74);for(int i=0;i<n;i++){View v=new View(a);GradientDrawable g=new GradientDrawable();g.setCornerRadius(dp(a,9));g.setColor(0xff19191c);v.setBackground(g);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(w,h);lp.rightMargin=dp(a,10);strip.addView(v,lp);}}
 static void overview(Activity a,LinearLayout body,String text){if(text==null||text.trim().isEmpty())return;TextView t=text(a,text.trim(),14,CinemaTheme.SOFT);t.setLineSpacing(dp(a,3),1f);t.setMaxLines(3);t.setEllipsize(android.text.TextUtils.TruncateAt.END);t.setOnClickListener(v->t.setMaxLines(t.getMaxLines()==Integer.MAX_VALUE?3:Integer.MAX_VALUE));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(a,8);body.addView(t,p);}
 static View infoCard(Activity a,LinearLayout body){LinearLayout card=new LinearLayout(a);card.setOrientation(LinearLayout.VERTICAL);card.setPadding(dp(a,12),dp(a,10),dp(a,12),dp(a,10));card.setBackground(glassLight(a));TextView head=text(a,"媒体信息",13,CinemaTheme.SOFT);head.setTypeface(android.graphics.Typeface.create("sans-serif-medium",android.graphics.Typeface.NORMAL));card.addView(head);TextView bodyText=text(a,"",13,CinemaTheme.MUTED);bodyText.setLineSpacing(dp(a,3),1f);bodyText.setPadding(0,dp(a,4),0,0);card.addView(bodyText);card.setTag(bodyText);card.setVisibility(View.GONE);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(a,14);body.addView(card,p);return card;}
 static void infoText(View card,String text){if(card==null)return;String s=text==null?"":text.trim();card.setVisibility(s.isEmpty()?View.GONE:View.VISIBLE);if(card.getTag() instanceof TextView)((TextView)card.getTag()).setText(s);}
 static void people(Activity a,LinearLayout body,String[] names,String[] roles){if(names==null||names.length==0)return;section(a,body,"演职人员",false,null);HorizontalScrollView hs=new HorizontalScrollView(a);hs.setHorizontalScrollBarEnabled(false);LinearLayout row=new LinearLayout(a);hs.addView(row);
  for(int i=0;i<names.length;i++){String name=names[i];String role=roles!=null&&i<roles.length&&roles[i]!=null?roles[i]:"";LinearLayout cell=new LinearLayout(a);cell.setOrientation(LinearLayout.VERTICAL);cell.setGravity(Gravity.CENTER_HORIZONTAL);
   FrameLayout face=new FrameLayout(a);GradientDrawable bg=new GradientDrawable();bg.setCornerRadius(dp(a,10));bg.setColor(0xff2e2920);face.setBackground(bg);TextView initial=text(a,name.isEmpty()?"演":name.substring(0,1),20,CinemaTheme.MUTED);initial.setGravity(Gravity.CENTER);face.addView(initial,new FrameLayout.LayoutParams(-1,-1));cell.addView(face,new LinearLayout.LayoutParams(dp(a,70),dp(a,92)));
   TextView n=text(a,name,12,0xffffffff);n.setGravity(Gravity.CENTER);n.setMaxLines(2);n.setEllipsize(android.text.TextUtils.TruncateAt.END);n.setPadding(0,dp(a,6),0,0);shadow(a,n);cell.addView(n,new LinearLayout.LayoutParams(dp(a,76),-2));
   if(!role.isEmpty()){TextView r=text(a,role,12,CinemaTheme.SOFT);r.setGravity(Gravity.CENTER);r.setMaxLines(1);r.setEllipsize(android.text.TextUtils.TruncateAt.END);shadow(a,r);cell.addView(r,new LinearLayout.LayoutParams(dp(a,76),-2));}
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(a,84),-2);lp.rightMargin=dp(a,8);row.addView(cell,lp);}
  body.addView(hs);}
 static TextView text(Activity a,String value,int sp,int color){TextView t=new TextView(a);t.setText(value);t.setTextColor(color);t.setTextSize(sp<=12?Ui.CAPTION:sp<=14?Ui.SMALL:sp<=17?Ui.BODY:sp<=22?Ui.SECTION:Ui.DISPLAY);t.setIncludeFontPadding(false);return t;}
 static GradientDrawable round(Activity a,int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(a,radius>=100?100:Ui.radius(radius)));return d;}
 static GradientDrawable circle(Activity a,int color,int stroke){GradientDrawable d=new GradientDrawable();d.setShape(GradientDrawable.OVAL);d.setColor(color);d.setStroke(Math.max(1,dp(a,1)),stroke);return d;}
 static GradientDrawable glass(Activity a){GradientDrawable d=new GradientDrawable();d.setColor(0xc816161a);d.setCornerRadius(dp(a,14));d.setStroke(Math.max(1,dp(a,1)),0x14ffffff);return d;}
 /** 影院精修：轨卡更轻，接近无边框信息行，不抢第一屏。 */
 static GradientDrawable glassLight(Activity a){GradientDrawable d=new GradientDrawable();d.setColor(0x6616161a);d.setCornerRadius(dp(a,12));d.setStroke(Math.max(1,dp(a,1)),0x0affffff);return d;}
}

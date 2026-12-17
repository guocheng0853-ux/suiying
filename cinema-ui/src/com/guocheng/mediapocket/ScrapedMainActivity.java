package com.guocheng.mediapocket;

import android.app.*;import android.os.*;import android.content.*;import android.content.res.*;import android.graphics.drawable.*;import android.view.*;import android.widget.*;import android.text.TextUtils;import org.json.*;

/** UI-only overlay on the stable 0.1.20 APK. Player, media engines and native libraries stay in that base. */
public final class ScrapedMainActivity extends MainActivity {
 /** 0.1.147（C1）：「我的」页概览卡片和构建时的数量，返回本页时数量变了就重建。 */
 View settingsSummary;String settingsCounts;
 boolean light,gold,clay,homeCanvas,keepHome,resumed,detailPage,heroScrimStrong;int pendingScroll=-1;String detailId="",detailType="",detailError="";JSONObject openingMeta;String homeProvider="fusion";FusionCatalog.Session fusionSession;String appearance;int epoch,safeTop,safeBottom,safeLeft,safeRight,imeBottom,heroIndex,heroPriority=-1;
 FrostedBar frost;FrameLayout stage,hero,heroPage;LinearLayout heroMetaRow,heroCaption;TextView heroCert;HomeAtmosphere homeAtmosphere;final java.util.Set<String> pendingHeroMetadata=java.util.Collections.synchronizedSet(new java.util.HashSet<>());HeroSwipe heroSwipe;View appBarScrim;GradientDrawable topGradient;LinearLayout topBar,heroInfo,dots;ImageView heroImage,heroLogo;TextView heroTitle,heroFacts,heroDescription,heroPlay;HomeNavBar homeNav;
 JSONArray heroes=new JSONArray();String heroType="series";volatile String heroCachePayload="";volatile int heroSaveGen;JSONArray pendingHeroes;String pendingHeroType="";int pendingHeroPriority=-1;final Handler carousel=new Handler(Looper.getMainLooper());
 final String[] tabs=HomeRules.TABS;HomeChrome homeChrome;
 @Override public void onCreate(Bundle saved){
  if(adbExport(getIntent())){/* 先把含账号备份写到外部 files，再照常启动 */}
  if(adbImport(getIntent())){super.onCreate(saved);return;}
  android.content.SharedPreferences p=getSharedPreferences("data",0);appearance=p.getString("cinemaAppearance",null);boolean hadUse=p.contains("history")||p.contains("addons")||p.contains("emby.servers")||p.contains("fusion.homeProvider")||p.contains("cinemaAppearance")||p.getBoolean("ui.aggIntro",false)||p.getBoolean("ui.goldIntro",false)||p.contains("home.source.v1");InstallDefaults.Choice intro=InstallDefaults.choose(hadUse,appearance);android.content.SharedPreferences.Editor introEdit=p.edit().putBoolean("ui.aggIntro",true).putBoolean("ui.goldIntro",true);if(intro.writeAppearance){appearance=intro.appearance;introEdit.putString("cinemaAppearance",appearance);}introEdit.apply();DebugLog.install(this);HeaderRoute.accelerate=p.getBoolean("accelerate.v1",true);TorrentBoost.enabled=p.getBoolean("torrentBoost.v1",true);
  appearance=InstallDefaults.normalize(appearance);String look=InstallDefaults.effective(appearance,CinemaTheme.night(this));
  clay=look.equals(InstallDefaults.CLAY);gold=!clay;light=clay;p.edit().putString("themeMode",light?"light":"dark").putBoolean("ui.gold",gold).putBoolean("ui.clay",clay).apply();
  getTheme().applyStyle(light?android.R.style.Theme_Material_Light_NoActionBar:android.R.style.Theme_Material_NoActionBar,true);UiImages.configure(getCacheDir());
  TvSupport.install(getApplication());HomeSources.seed(this);if(intro.writeProvider)p.edit().putString("fusion.homeProvider","fusion").apply();String imported=ConfigImport.consume(this);if(saved!=null)pendingScroll=saved.getInt("home.scrollY",-1);super.onCreate(saved);try{addons=PrivateTorrentAddons.sync(this,addons,false);}catch(Exception e){say("私用播放源初始化失败："+e.getClass().getSimpleName());}if(imported!=null)android.widget.Toast.makeText(this,"已导入影视仓配置",0).show();if(saved!=null&&saved.getBoolean("cinema.settings"))preferences();FollowUp.start(this);Media3VideoView.warmDecoder();if(body!=null)body.postDelayed(()->{if(!isFinishing())UpdateCheck.auto(this);},8000);job(()->{try{HomeSources.pruneRetiredCaches(this);CacheFiles.of(this).migrateAll(getSharedPreferences("data",0));}catch(Exception ignored){}});
 }
 @Override protected void onNewIntent(Intent intent){super.onNewIntent(intent);setIntent(intent);adbExport(intent);if(adbImport(intent))return;String imported=ConfigImport.consume(this);if(imported!=null){homeProvider="tvbox";android.widget.Toast.makeText(this,"已导入影视仓配置",0).show();home();}}
 /** adb：am start … --ez mp.adb.export true  （含 Emby / 影视仓账号） */
 boolean adbExport(Intent intent){if(intent==null||!intent.getBooleanExtra("mp.adb.export",false))return false;intent.removeExtra("mp.adb.export");try{String path=BackupActivity.exportToMigrate(this,true);android.widget.Toast.makeText(this,"已导出迁移文件\n"+path,android.widget.Toast.LENGTH_LONG).show();DebugLog.event("迁移","导出 "+path);}catch(Exception e){android.widget.Toast.makeText(this,"导出失败："+e.getMessage(),android.widget.Toast.LENGTH_LONG).show();DebugLog.event("迁移","导出失败 "+e);}return true;}
 /** adb：把 suiying-migrate.json 放进外部 files 后 --ez mp.adb.import true */
 boolean adbImport(Intent intent){if(intent==null||!intent.getBooleanExtra("mp.adb.import",false))return false;intent.removeExtra("mp.adb.import");try{String summary=BackupActivity.importFromMigrate(this);android.widget.Toast.makeText(this,"已从手机迁移\n"+summary,android.widget.Toast.LENGTH_LONG).show();DebugLog.event("迁移","导入 "+summary);Intent home=new Intent(this,ScrapedMainActivity.class);home.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK);startActivity(home);finish();}catch(Exception e){android.widget.Toast.makeText(this,"导入失败："+e.getMessage(),android.widget.Toast.LENGTH_LONG).show();DebugLog.event("迁移","导入失败 "+e);}return true;}
 int surface(){return light?(clay?CinemaTheme.PAPER:0xffedf5f5):gold?CinemaTheme.BG:0xff1c1b21;}int card(){return light?(clay?CinemaTheme.SHEET:0xffffffff):gold?CinemaTheme.CARD:0xff27252e;}int ink(){return light?(clay?CinemaTheme.SLATE:0xff173740):gold?CinemaTheme.INK:0xfff5fafb;}int muted(){return light?(clay?CinemaTheme.STONE:0xff52757c):gold?CinemaTheme.MUTED:0xffafcbd2;}int accent(){return light?(clay?CinemaTheme.CLAY_DEEP:0xff67549c):gold?CinemaTheme.GOLD:0xffd0bfff;}
 /** 0.1.141 栏目标题右侧的灰色「全部」（替代标题尾巴的「›」）：TextView 铺满宽度时 drawableEnd 落在最右边。 */
 static final class EndLabel extends Drawable {final android.graphics.Paint p=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);final String s;
  EndLabel(String s,int color,float px){this.s=s;p.setColor(color);p.setTextSize(px);}
  @Override public int getIntrinsicWidth(){return (int)Math.ceil(p.measureText(s));}
  @Override public int getIntrinsicHeight(){android.graphics.Paint.FontMetrics f=p.getFontMetrics();return (int)Math.ceil(f.descent-f.ascent);}
  @Override public void draw(android.graphics.Canvas c){android.graphics.Rect b=getBounds();android.graphics.Paint.FontMetrics f=p.getFontMetrics();c.drawText(s,b.left,b.top-f.ascent,p);}
  @Override public void setAlpha(int alpha){p.setAlpha(alpha);}
  @Override public void setColorFilter(android.graphics.ColorFilter cf){p.setColorFilter(cf);}
  @Override public int getOpacity(){return android.graphics.PixelFormat.TRANSLUCENT;}}
 boolean editorial(){return gold||clay;}int hi(){return clay?CinemaTheme.CLAY:CinemaTheme.GOLD;}int onHi(){return Ui.onFill(hi());}
 boolean tablet(){return PaperLayoutRules.tablet(getResources().getConfiguration().smallestScreenWidthDp);}
 int map(int c){if(c==0xff0b0b12||c==0xff101018||c==0xff10101c)return surface();if(c==0xff1b1b29||c==0xff11111c)return card();if(c==0xfff4f3fa)return ink();if(c==0xff9693aa)return muted();if(c==0xff8d68f5||c==0xff6844ce)return accent();return c;}
 GradientDrawable rounded(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(Ui.radius(radius)));return d;}
 @Override GradientDrawable bg(int c){return rounded(map(c),12);}
 @Override TextView text(String s,int size,int c){TextView t=super.text(s,size,map(c));t.setTextSize(Ui.sp(size));t.setIncludeFontPadding(false);return t;}
 @Override TextView heading(String label){boolean more=Ui.hadArrow(label);TextView t=text(Ui.plain(label).replace("TorrentClaw · ","插件："),16,ink());if(more){t.setCompoundDrawablesWithIntrinsicBounds(null,null,new EndLabel("全部",muted(),Ui.SMALL*getResources().getDisplayMetrics().scaledDensity),null);t.setCompoundDrawablePadding(dp(Ui.S2));}t.setTypeface(editorial()?CinemaTheme.paperTitle(this):android.graphics.Typeface.DEFAULT_BOLD);if(editorial()){t.setTextSize(PaperLayoutRules.sectionSp(tablet()));t.setLetterSpacing(0f);}t.setPadding(0,dp(clay?28:22),0,dp(clay?14:10));return t;}
 @Override Button button(String label,Runnable action){CinemaButton b=new CinemaButton(this,light);b.setText(label);b.setMinHeight(dp(Ui.TOUCH));b.setMinimumHeight(dp(Ui.TOUCH));b.setBackground(rounded(card(),12));b.setBackgroundTintList(ColorStateList.valueOf(card()));b.setOnClickListener(v->action.run());return b;}
 @Override void shell(){
  FullscreenMode.immersive(this);super.shell();topBar=(LinearLayout)root.getChildAt(0);root.removeView(topBar);root.removeView(nav);
  if(root.getParent() instanceof ViewGroup)((ViewGroup)root.getParent()).removeView(root);
  stage=new FrameLayout(this);stage.setBackgroundColor(surface());homeAtmosphere=new HomeAtmosphere(this);stage.addView(homeAtmosphere,new FrameLayout.LayoutParams(-1,-1));stage.addView(root,new FrameLayout.LayoutParams(-1,-1));root.setBackgroundColor(surface());body.setClipChildren(false);body.setClipToPadding(false);scroll.setClipToPadding(false);
  topBar.removeAllViews();topBar.setGravity(Gravity.CENTER_VERTICAL);
  frost=new FrostedBar(this,scroll,dp(20));frost.setAlpha(0);frost.fallback=()->{frost=null;styleScrim();};stage.addView(frost,new FrameLayout.LayoutParams(-1,0,Gravity.TOP));
  appBarScrim=new View(this);appBarScrim.setAlpha(0);stage.addView(appBarScrim,new FrameLayout.LayoutParams(-1,0,Gravity.TOP));stage.addView(topBar,new FrameLayout.LayoutParams(-1,-2,Gravity.TOP));pull=new PullRefresh(this,stage);
  topBar.addOnLayoutChangeListener((v,l,t,rr,b,ol,ot,orr,ob)->{if(frost!=null&&frost.getLayoutParams().height!=b-t){frost.getLayoutParams().height=b-t;frost.requestLayout();}if(appBarScrim!=null&&appBarScrim.getLayoutParams().height!=b-t){appBarScrim.getLayoutParams().height=b-t;appBarScrim.requestLayout();}});
  scroll.setOnScrollChangeListener((v,x,y,ox,oy)->updateScrim());
  homeChrome=new HomeChrome(this);nav.removeAllViews();navItems.clear();nav.setVisibility(View.GONE);
  for(String tab:tabs){TextView t=text(tab,12,muted());t.setContentDescription(tab);navItems.add(t);nav.addView(t);}
  homeNav=new HomeNavBar(this,tabs,this::navClick);stage.addView(homeNav,new FrameLayout.LayoutParams(-1,-1));stage.bringChildToFront(topBar);
  stage.setOnApplyWindowInsetsListener((v,insets)->{readInsets(insets);updateInsets();return insets;});
  root.getViewTreeObserver().addOnGlobalLayoutListener(()->recolor(root));setContentView(stage);selectNav(selectedTab);updateInsets();
  getWindow().setStatusBarColor(0x00000000);getWindow().setNavigationBarColor(0x00000000);if(Build.VERSION.SDK_INT>=30)getWindow().setDecorFitsSystemWindows(false);if(Build.VERSION.SDK_INT>=29)getWindow().setNavigationBarContrastEnforced(false);
 }
 /** 有毛玻璃时深色层更透（0x99），否则沿用原来的 0xf0 实色底栏。 */
 void styleScrim(){if(appBarScrim==null)return;int bar=surface();boolean glass=!clay&&frost!=null&&frost.active();if(frost!=null)frost.setBase(bar);appBarScrim.setBackgroundColor((glass?0x99000000:0xf0000000)|(bar&0xffffff));appBarScrim.setElevation(0);}
 void updateScrim(){if(appBarScrim==null||topBar==null)return;if(!(homeCanvas||detailPage)){appBarScrim.setAlpha(0);if(frost!=null)frost.setAlpha(0);if(topGradient!=null)topGradient.setAlpha(255);return;}int heroH=homeCanvas&&hero!=null?hero.getHeight():dp(320);float k=HomeMotionRules.scrimAlpha(scroll.getScrollY(),heroH,topBar.getHeight());appBarScrim.setAlpha(k);if(frost!=null){frost.setAlpha(clay?0:k);if(k>0&&!clay)frost.request();}if(topGradient!=null)topGradient.setAlpha(Math.round(255*Math.max(HomeMotionRules.gradientAlpha(k),.35f)));}
 TextView topAction(int kind,String description,Runnable action){int color=clay&&homeCanvas?ink():0xffffffff;TextView t=text("",13,color);t.setGravity(Gravity.CENTER);t.setCompoundDrawablesWithIntrinsicBounds(new CinemaGlyph(kind,dp(23),color),null,null,null);t.setContentDescription(description);CinemaControls.action(t,description);t.setOnClickListener(v->action.run());return t;}
 void updateInsets(){if(stage==null)return;root.setBackgroundColor(homeCanvas?0:surface());if(homeCanvas){body.setBackgroundColor(0);scroll.setBackgroundColor(0);}if(homeAtmosphere!=null){homeAtmosphere.setVisibility(homeCanvas?View.VISIBLE:View.GONE);if(!homeCanvas)homeAtmosphere.stop();}fillTopBar();topBar.setPadding(safeLeft+dp(16),safeTop+dp(4),safeRight+dp(12),dp(4));topGradient=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,(homeCanvas||detailPage)?(clay?(homeCanvas?new int[]{0x78faf9f5,0x10faf9f5,0x00faf9f5}:new int[]{surface(),surface(),0x00faf9f5}):new int[]{0xb3000000,0x59000000,0x00000000}):new int[]{surface(),surface()});topBar.setBackground(topGradient);CinemaTheme.barIcons(this,clay);styleScrim();updateScrim();root.setPadding(0,(homeCanvas||detailPage)?0:safeTop+dp(56),0,0);nav.setVisibility(View.GONE);boolean rail=useRail()&&!detailPage;int bottom=BottomNavRules.bottomObstacle(safeBottom,imeBottom);boolean keyboard=imeBottom>safeBottom;body.setPadding(safeLeft+dp(BottomNavRules.contentLeftDp(rail)),0,safeRight+dp(16),bottom+dp(BottomNavRules.contentBottomDp(rail,detailPage,keyboard)));if(homeNav!=null)homeNav.layoutChrome(useRail(),light,safeLeft,safeTop,safeRight,bottom,!detailPage);updateFullWidth();insetPosterRows();orientHome();if(hero!=null&&homeCanvas&&heroes!=null&&heroes.length()>0)placeHero(Math.max(heroSceneHeight(),safeTop+dp(210)));getWindow().getDecorView().setSystemUiVisibility(light&&(!homeCanvas||clay)?View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR:0);}
 void updateFullWidth(){boolean rail=useRail()&&!detailPage;int edge=safeLeft+dp(BottomNavRules.railRightDp());for(int i=0;i<body.getChildCount();i++){View child=body.getChildAt(i);if(!"mp-full-width".equals(child.getTag()))continue;LinearLayout.LayoutParams p=(LinearLayout.LayoutParams)child.getLayoutParams();p.width=-1;p.leftMargin=BottomNavRules.fullBleedLeftMargin(body.getPaddingLeft(),edge,rail);p.rightMargin=-body.getPaddingRight();child.setLayoutParams(p);}}
 /** 横滑海报行：静止时第一张在侧轨右边，滚动时可以滑到侧轨底下。没有侧轨时边距和内边距回到手机默认。 */
 void insetPosterRows(){if(body==null)return;insetPosterRows(body);}
 void insetPosterRows(ViewGroup group){for(int i=0;i<group.getChildCount();i++){View child=group.getChildAt(i);if(child instanceof HorizontalScrollView)insetPosterRow((HorizontalScrollView)child);else if(child instanceof ViewGroup)insetPosterRows((ViewGroup)child);}}
 void insetPosterRow(HorizontalScrollView hs){if(hs==null||body==null)return;hs.setClipToPadding(false);hs.setHorizontalScrollBarEnabled(false);boolean rail=useRail()&&!detailPage;int railRight=safeLeft+dp(BottomNavRules.railRightDp());int screenLeft=body.getPaddingLeft();if(hs.getLayoutParams() instanceof LinearLayout.LayoutParams){LinearLayout.LayoutParams lp=(LinearLayout.LayoutParams)hs.getLayoutParams();lp.leftMargin=BottomNavRules.rowLeftMarginFor(rail,body.getPaddingLeft(),screenLeft);hs.setLayoutParams(lp);}int start=BottomNavRules.rowStartPaddingFor(rail,screenLeft,railRight);hs.setPadding(start,hs.getPaddingTop(),rail?Math.max(hs.getPaddingRight(),dp(16)):0,hs.getPaddingBottom());}
 void fillTopBar(){if(topBar==null)return;int topInk=!homeCanvas&&light?ink():0xffffffff;topBar.removeAllViews();topBar.setGravity(Gravity.CENTER_VERTICAL);
  if(detailPage){TextView back=text("‹",34,clay?ink():0xffffffff);back.setGravity(Gravity.CENTER);back.setContentDescription("返回首页");CinemaControls.action(back,"返回首页");back.setOnClickListener(v->home());topBar.addView(back,new LinearLayout.LayoutParams(dp(Ui.TOUCH),dp(Ui.TOUCH)));View spacer=new View(this);topBar.addView(spacer,new LinearLayout.LayoutParams(0,1,1));if(detailChrome!=null){boolean loved=detailChrome.isFavorite();TextView fav=text(loved?"♥":"♡",30,clay?ink():0xffffffff);fav.setGravity(Gravity.CENTER);String favTalk=loved?"取消收藏影片":"收藏影片";fav.setContentDescription(favTalk);CinemaControls.action(fav,favTalk);fav.setOnClickListener(v->{detailChrome.favorite();fillTopBar();});topBar.addView(fav,new LinearLayout.LayoutParams(dp(Ui.TOUCH),dp(Ui.TOUCH)));}}else if(homeCanvas&&homeChrome!=null){TextView src=homeChrome.sourceSwitcher();src.setTextColor(clay?ink():0xffffffff);LinearLayout srcHolder=new LinearLayout(this);srcHolder.setGravity(Gravity.CENTER_VERTICAL);srcHolder.addView(src,new LinearLayout.LayoutParams(-2,dp(Ui.TOUCH)));topBar.addView(srcHolder,new LinearLayout.LayoutParams(0,dp(Ui.TOUCH),1));topBar.addView(topAction(1,"设置",()->preferences()),new LinearLayout.LayoutParams(dp(Ui.TOUCH),dp(Ui.TOUCH)));}
  else{TextView brand=text("随影",17,topInk);if(editorial())CinemaTheme.section(brand,this,19);else brand.setTypeface(null,1);brand.setCompoundDrawablesWithIntrinsicBounds(new NavIcon(9,dp(20),topInk),null,null,null);brand.setCompoundDrawablePadding(dp(7));topBar.addView(brand,new LinearLayout.LayoutParams(0,dp(Ui.TOUCH),1));
   TextView search=topAction(0,"搜索影片",()->browse());search.setCompoundDrawablesWithIntrinsicBounds(new CinemaGlyph(0,dp(23),topInk),null,null,null);topBar.addView(search,new LinearLayout.LayoutParams(dp(Ui.TOUCH),dp(Ui.TOUCH)));
   TextView gear=topAction(1,"设置",()->preferences());gear.setCompoundDrawablesWithIntrinsicBounds(new CinemaGlyph(1,dp(23),topInk),null,null,null);topBar.addView(gear,new LinearLayout.LayoutParams(dp(Ui.TOUCH),dp(Ui.TOUCH)));}}
 void navClick(String tab){if(tab.equals("首页"))home();else if(tab.equals("收藏")){selectNav("收藏");listSaved("favorites");}else if(tab.equals("搜索"))browse();else preferences();}
 @Override void listSaved(String key){super.listSaved(key);if(!"favorites".equals(key)||FollowUp.favorites(this).length()!=0||body==null)return;for(int i=0;i<body.getChildCount();i++){View v=body.getChildAt(i);if(v instanceof TextView&&"这里还没有影片".equals(((TextView)v).getText().toString()))((TextView)v).setText("在影片详情点「收藏」，喜欢的影片就会出现在这里。");}Button explore=button("去首页挑选",this::home);explore.setBackgroundTintList(ColorStateList.valueOf(hi()));explore.setTextColor(onHi());LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(Ui.TOUCH));p.topMargin=dp(Ui.S3);body.addView(explore,p);}
 @Override void browse(){super.browse();polishBrowse();if(body!=null)body.post(()->{if(!isFinishing())EmbySearch.attach(this);});}
 /** Finish the inherited search controls without replacing their source/search callbacks. */
 void polishBrowse(){if(body==null)return;Button submit=null;android.widget.EditText input=EmbySearch.find(body);
  for(int i=body.getChildCount()-1;i>=0;i--){View child=body.getChildAt(i);if(child instanceof Button&&((Button)child).getText().toString().startsWith("TorrentClaw 目录")){body.removeViewAt(i);continue;}
   if(!(child instanceof LinearLayout))continue;LinearLayout row=(LinearLayout)child;for(int j=0;j<row.getChildCount();j++){View v=row.getChildAt(j);if(!(v instanceof Button))continue;Button b=(Button)v;String label=b.getText().toString();if("搜索".equals(label))submit=b;if(!"电影".equals(label)&&!"剧集".equals(label)&&!"搜索".equals(label))continue;boolean selected=("电影".equals(label)&&"movie".equals(mode))||("剧集".equals(label)&&"series".equals(mode));b.setSelected(selected);b.setBackgroundTintList(ColorStateList.valueOf(selected?(clay?CinemaTheme.CLAY_CHIP:gold?CinemaTheme.CHIP:card()):card()));b.setTextColor(selected?accent():ink());CinemaControls.action(b,"搜索".equals(label)?"搜索":SearchBrowseRules.chipTalk(label,selected));if(b.getLayoutParams() instanceof LinearLayout.LayoutParams){LinearLayout.LayoutParams p=(LinearLayout.LayoutParams)b.getLayoutParams();p.rightMargin=j<row.getChildCount()-1?dp(Ui.S2):0;p.height=Math.max(dp(SearchBrowseRules.TOUCH_DP),p.height);b.setLayoutParams(p);}}}
  if(input!=null){input.setTextSize(Ui.BODY);input.setTextColor(ink());input.setHintTextColor(muted());input.setMinimumHeight(dp(SearchBrowseRules.TOUCH_DP));input.setBackgroundTintList(ColorStateList.valueOf(card()));input.setContentDescription(SearchBrowseRules.inputDescription());input.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);final Button search=submit;final android.widget.EditText field=input;
   if(search!=null){CinemaControls.action(search,"搜索");View.OnClickListener base=clickOf(search);if(base!=null)search.setOnClickListener(v->{String q=field.getText()==null?"":field.getText().toString().trim();View idle=body.findViewWithTag("search-idle");if(idle!=null)body.removeView(idle);View miss=body.findViewWithTag("search-miss");if(miss!=null)body.removeView(miss);if(q.isEmpty()){showSearchHint(SearchBrowseRules.emptyQueryMessage(),null,field);return;}base.onClick(v);body.postDelayed(()->polishSearchMiss(q,field),900);});
    input.setOnEditorActionListener((t,action,event)->{if(action==android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH){search.performClick();return true;}return false;});}
   Runnable syncIdle=()->{View old=body.findViewWithTag("search-idle");String typed=field.getText()==null?"":field.getText().toString().trim();if(!typed.isEmpty()){if(old!=null)body.removeView(old);return;}if(old!=null)return;showSearchHint(SearchBrowseRules.idleMessage(),SearchBrowseRules.idleAction(),null);};
   syncIdle.run();input.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int n){}public void onTextChanged(CharSequence s,int st,int b,int c){}public void afterTextChanged(android.text.Editable s){syncIdle.run();View miss=body.findViewWithTag("search-miss");if(miss!=null&&s!=null&&s.toString().trim().length()>0)body.removeView(miss);}});
  }}
 View.OnClickListener clickOf(View v){try{java.lang.reflect.Field li=View.class.getDeclaredField("mListenerInfo");li.setAccessible(true);Object info=li.get(v);if(info==null)return null;java.lang.reflect.Field cl=info.getClass().getDeclaredField("mOnClickListener");cl.setAccessible(true);Object o=cl.get(info);return o instanceof View.OnClickListener?(View.OnClickListener)o:null;}catch(Exception e){return null;}}
 void showSearchHint(String message,String action,android.widget.EditText field){if(body==null)return;View old=body.findViewWithTag("search-miss");if(old!=null)body.removeView(old);View idle=body.findViewWithTag("search-idle");if(idle!=null)body.removeView(idle);LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setTag(action!=null&&SearchBrowseRules.idleAction().equals(action)?"search-idle":"search-miss");box.setPadding(0,dp(Ui.S3),0,dp(Ui.S2));box.addView(text(message,14,muted()));String act=action==null?SearchBrowseRules.noResultAction():action;Button b=button(act,()->{if(SearchBrowseRules.idleAction().equals(act))home();else if(field!=null){field.setText("");field.requestFocus();}View gone=body.findViewWithTag(box.getTag());if(gone!=null)body.removeView(gone);});b.setBackgroundTintList(ColorStateList.valueOf(hi()));b.setTextColor(onHi());CinemaControls.action(b,act);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(SearchBrowseRules.TOUCH_DP));lp.topMargin=dp(Ui.S2);box.addView(b,lp);body.addView(box);}
 void polishSearchMiss(String query,android.widget.EditText field){if(body==null||isFinishing())return;boolean hasPoster=false;for(int i=0;i<body.getChildCount();i++){View c=body.getChildAt(i);if(c==null||"emby-search".equals(c.getTag())||"search-idle".equals(c.getTag())||"search-miss".equals(c.getTag()))continue;if(c instanceof LinearLayout&&((LinearLayout)c).getChildCount()>2){hasPoster=true;break;}if(c instanceof HorizontalScrollView){hasPoster=true;break;}}if(hasPoster){View miss=body.findViewWithTag("search-miss");if(miss!=null)body.removeView(miss);return;}showSearchHint(SearchBrowseRules.noResultMessage(query),SearchBrowseRules.noResultAction(),field);}


 boolean useRail(){Configuration c=getResources().getConfiguration();return BottomNavRules.useRail(c.screenWidthDp,c.screenHeightDp,c.smallestScreenWidthDp);}
 void readInsets(WindowInsets insets){
  safeTop=insets.getSystemWindowInsetTop();safeBottom=insets.getSystemWindowInsetBottom();safeLeft=insets.getSystemWindowInsetLeft();safeRight=insets.getSystemWindowInsetRight();imeBottom=0;
  if(Build.VERSION.SDK_INT>=28){android.view.DisplayCutout cut=insets.getDisplayCutout();if(cut!=null){safeTop=Math.max(safeTop,cut.getSafeInsetTop());safeBottom=Math.max(safeBottom,cut.getSafeInsetBottom());safeLeft=Math.max(safeLeft,cut.getSafeInsetLeft());safeRight=Math.max(safeRight,cut.getSafeInsetRight());}}
  if(Build.VERSION.SDK_INT>=30){android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());android.graphics.Insets ime=insets.getInsets(WindowInsets.Type.ime());safeTop=Math.max(safeTop,bars.top);safeBottom=bars.bottom;imeBottom=ime.bottom;safeLeft=Math.max(safeLeft,bars.left);safeRight=Math.max(safeRight,bars.right);}
 }
 @Override void selectNav(String selected){String alias=HomeRules.navAlias(selected);super.selectNav(alias);if(homeNav!=null)homeNav.select(HomeRules.tabIndex(alias),true);}
 @Override void clear(String title){if(heroSwipe!=null){heroSwipe.dispose();heroSwipe=null;}epoch++;carousel.removeCallbacks(tick);homeCanvas=false;detailPage=false;detailId="";detailChrome=null;super.clear(title);updateInsets();}
 @Override public void onConfigurationChanged(Configuration c){if(homeNav!=null)homeNav.settle();super.onConfigurationChanged(c);updateInsets();if(HomeRotateRules.shouldReflowHome(homeCanvas,detailPage))reflowHomeAfterRotate();}
 /** 0.1.317：横竖屏后重算大图高度/全宽边距/海报横滑起点，并重新装大图（避免黑块）。 */
 void reflowHomeAfterRotate(){if(body==null)return;updateFullWidth();insetPosterRows();JSONObject m=heroes==null?null:heroes.optJSONObject(heroIndex);if(hero!=null){boolean artwork=m!=null&&!HomeHeroRules.backdropOf(m).isEmpty();placeHero(artwork?heroSceneHeight():Math.max(dp(220),safeTop+dp(64)));if(editorial())goldHero();if(m!=null){if(homeChrome==null)homeChrome=new HomeChrome(this);homeChrome.dressHero(heroPage,heroImage,m);homeChrome.bindHeroText(m);syncHeroFade();}}if(homeNav!=null)homeNav.settle();}
 @Override void home(){if(keepHome)return;
  homeProvider=prefs.getString("fusion.homeProvider","stremio");selectNav("首页");clear("");homeCanvas=true;body.removeAllViews();updateInsets();createHero();
  if(homeChrome==null)homeChrome=new HomeChrome(this);
  FollowUp.homeSection(this);
  if("emby".equals(homeProvider)){EmbyHome.show(this);restoreScroll();return;}
  if("fusion".equals(homeProvider)){AggregateHome.show(this);restoreScroll();return;}
  // 影视仓/Stremio：继续观看走本地历史（collapseContinue 去同名重卡）；Emby 续看不再由 supplement 再画一行
  {JSONArray raw=array("history"),history=HomeRules.dedupeHistory(raw);if(history.length()!=raw.length())prefs.edit().putString("history",history.toString()).apply();homeChrome.continueWatching(history);}
  if(!homeProvider.equals("stremio")&&sectionOn("fusion"))fusionHome();
  if(!homeProvider.equals("tvbox")){
  homeChrome.librarySection();
  section("hot-series","热门剧集","series");section("hot-movie","热门电影","movie");
  genreSection("anime-series","动画剧集","series","Animation");genreSection("anime-movie","动画电影","movie","Animation");genreSection("documentary","纪录片","movie","Documentary");
  tcHomeRows(screen);}
  EmbyHome.supplement(this);restoreScroll();
 }
 void restoreScroll(){if(pendingScroll<0||scroll==null)return;final int y=pendingScroll;pendingScroll=-1;scroll.post(()->{if(homeCanvas)scroll.scrollTo(0,y);});scroll.postDelayed(()->{if(homeCanvas)scroll.scrollTo(0,y);},500);}
 void genreBrowse(String type,String genre){selectNav("搜索");clear(genre.isEmpty()?(type.equals("movie")?"电影":"剧集"):genre);mode=type;LinearLayout target=new LinearLayout(this);target.setOrientation(1);body.addView(target);catalog(target,type,genre);}
 View libraryCard(String name,String subtitle,String type){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(dp(14),dp(12),dp(10),dp(8));c.setGravity(Gravity.CENTER_VERTICAL);c.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,type.equals("movie")?new int[]{0xff875e64,0xff3d4a65}:new int[]{0xff425f87,0xff365b64}));((GradientDrawable)c.getBackground()).setCornerRadius(dp(Ui.radius(12)));TextView a=text(name,17,0xffffffff);a.setTypeface(null,1);a.setPadding(0,0,0,dp(6));TextView b=text(subtitle,10,0xffe0edf2);b.setPadding(0,0,0,0);c.addView(a);c.addView(b);c.setOnClickListener(v->{mode=type;browse();});return c;}
 boolean sectionOn(String key){return HomeRules.sectionShown(prefs.getString("home.hiddenSections",""),key);}
 void hideSection(String key,String title){prefs.edit().putString("home.hiddenSections",HomeRules.toggleSection(prefs.getString("home.hiddenSections",""),key)).apply();Toast.makeText(this,"已隐藏「"+title+"」，可在「我的 › 首页与外观」恢复",0).show();home();}
 TextView sectionHead(String key,String label){TextView t=heading(label);t.setOnLongClickListener(v->{String name=label.replace(" ›","").trim();java.util.List<CinemaMenu.Item> rows=new java.util.ArrayList<>();rows.add(CinemaMenu.item("隐藏「"+name+"」",()->hideSection(key,name)));CinemaMenu.show(this,name,rows);return true;});return t;}
 void section(String key,String title,String type){if(!sectionOn(key))return;body.addView(sectionHead(key,title+" ›"));LinearLayout target=new LinearLayout(this);target.setOrientation(1);body.addView(target);loadShelf(target,type,screen);}
 void genreSection(String key,String title,String type,String genre){if(!sectionOn(key))return;body.addView(sectionHead(key,title+" ›"));LinearLayout target=new LinearLayout(this);target.setOrientation(1);body.addView(target);catalog(target,type,genre);}
 @Override void loadShelf(LinearLayout target,String type,int page){catalog(target,type,"");}
 void catalog(LinearLayout target,String type,String genre){
  final int ticket=epoch;final String key="cinema.catalog."+type+"."+genre;
  if(target.getChildCount()==0){target.addView(text("正在读取影片信息…",12,muted()));target.addView(Skeleton.row(this,card(),false,4));}
  job(()->{CacheFiles files=CacheFiles.of(this);JSONArray cache=null;String raw=files.readMigrating(this,key);try{if(raw!=null&&!raw.isEmpty())cache=new JSONArray(raw);}catch(Exception ignored){}boolean fresh=cache!=null&&cache.length()>0&&files.fresh(key,System.currentTimeMillis(),6L*60*60*1000L);
   if(cache!=null&&cache.length()>0){JSONArray shown=cache;runOnUiThread(()->{if(ticket!=epoch||isFinishing())return;target.removeAllViews();shelf(target,shown,type,false);chooseHero(shown,type,genre);});if(fresh)return;}
   try{JSONArray items=CinemaCatalogClient.json("https://v3-cinemeta.strem.io/catalog/"+type+"/top"+(genre.isEmpty()?"":"/genre="+Net.esc(genre))+".json").optJSONArray("metas");if(items==null||items.length()==0)throw new IllegalStateException("empty catalog");files.write(key,items.toString());runOnUiThread(()->{if(ticket!=epoch||isFinishing())return;target.removeAllViews();shelf(target,items,type,false);chooseHero(items,type,genre);});}catch(Exception e){runOnUiThread(()->{if(ticket!=epoch||isFinishing())return;Skeleton.clear(target);if(target.getChildCount()==1&&target.getChildAt(0) instanceof TextView){TextView message=(TextView)target.getChildAt(0);message.setText("目录暂时无法读取 · 点此重试");message.setOnClickListener(v->catalog(target,type,genre));}});}});
 }
 @Override void shelf(LinearLayout target,JSONArray items,String type,boolean recent){
  HorizontalScrollView scroller=new HorizontalScrollView(this);scroller.setHorizontalScrollBarEnabled(false);scroller.setClipToPadding(false);LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.TOP);
  int gap=recent?10:12,available=getResources().getDisplayMetrics().widthPixels-dp(32);int width=HomePosterRules.shelfWidthPx(available,dp(gap),tablet(),recent,getResources().getDisplayMetrics().density);
  for(int i=0;i<Math.min(items.length(),20);i++){JSONObject m=items.optJSONObject(i);if(m==null)continue;LinearLayout card=poster(m,type,width,recent);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(width,-2);lp.setMargins(0,0,dp(gap),0);row.addView(card,lp);}scroller.addView(row);target.addView(scroller);insetPosterRow(scroller);

 }
 @Override LinearLayout poster(JSONObject metadata,String type,int width,boolean recent){
  if(metadata.has("fusion.site"))try{FusionArtwork.fill(metadata,FusionArtwork.cached(this,metadata));}catch(Exception ignored){}JSONObject item=metadata;if(recent){item=AggregateRules.copy(metadata);try{item.put("poster",metadata.optString("background",metadata.optString("poster")));}catch(Exception ignored){}}
  JSONObject blank=AggregateRules.copy(item);try{blank.put("poster","");}catch(Exception ignored){}item=blank;
  LinearLayout c=super.poster(item,type,width,recent);c.setPadding(0,0,0,dp(4));
  if(c.getChildAt(0) instanceof FrameLayout){FrameLayout frame=(FrameLayout)c.getChildAt(0);frame.setBackground(rounded(card(),recent?10:12));frame.setClipToOutline(true);frame.setLayoutParams(new LinearLayout.LayoutParams(width,recent?(int)(width/1.72):(int)(width*1.50)));
   if(homeChrome==null)homeChrome=new HomeChrome(this);homeChrome.decorateBadge(frame,metadata);
  }
  if(c.getChildCount()>1&&c.getChildAt(1) instanceof TextView){TextView title=(TextView)c.getChildAt(1);title.setTextSize(recent?12:11);title.setLines(2);title.setGravity(clay?Gravity.START:Gravity.CENTER);if(editorial()){title.setTextSize(PaperLayoutRules.posterSp(tablet()));title.setTypeface(android.graphics.Typeface.create("sans-serif-medium",android.graphics.Typeface.NORMAL));}title.setPadding(dp(1),dp(clay?6:4),dp(1),0);title.setTextColor(ink());}
  if(!recent){String release=metadata.optString("releaseInfo");if(!release.isEmpty()){TextView year=text(release,8,muted());year.setSingleLine();year.setEllipsize(TextUtils.TruncateAt.END);year.setGravity(clay?Gravity.START:Gravity.CENTER);year.setPadding(dp(1),dp(1),dp(1),0);year.setAlpha(0.72f);c.addView(year);}}
  else if(c.getChildCount()>2&&c.getChildAt(2) instanceof TextView){TextView info=(TextView)c.getChildAt(2);info.setTextSize(Ui.sp(10));info.setPadding(0,dp(3),0,0);info.setGravity(Gravity.CENTER);info.setTextColor(accent());}
  if(metadata.has("fusion.site")||metadata.has("emby.server"))c.setOnClickListener(v->openItem(metadata));
  if(c.getChildAt(0) instanceof FrameLayout){FrameLayout frame=(FrameLayout)c.getChildAt(0);for(int j=0;j<frame.getChildCount();j++)if(frame.getChildAt(j) instanceof ImageView){TvPosterImages.loadPoster(this,(ImageView)frame.getChildAt(j),recent?metadata.optString("background",metadata.optString("poster")):metadata.optString("poster"),width);break;}}
  if(metadata.has("fusion.site")&&metadata.optString("poster").isEmpty()){final int token=epoch;FusionArtwork.resolve(this,metadata,match->runOnUiThread(()->{if(token!=epoch||isFinishing())return;try{FusionArtwork.fill(metadata,match);FrameLayout frame=(FrameLayout)c.getChildAt(0);for(int j=0;j<frame.getChildCount();j++)if(frame.getChildAt(j) instanceof ImageView){TvPosterImages.loadPoster(this,(ImageView)frame.getChildAt(j),metadata.optString("poster"),width);break;}}catch(Exception ignored){}}));}
  return c;
 }
 String heroCacheKey(){return "cinema.hero.v2."+homeProvider+"."+prefs.getString("home.source.v1","current");}
 int heroSceneHeight(){if(editorial()&&tablet()&&wide())return Math.max(dp(180),Math.round(getResources().getDisplayMetrics().heightPixels*PaperLayoutRules.TABLET_LANDSCAPE_HERO));if(wide())return Math.round(getResources().getDisplayMetrics().heightPixels*.66f);if(editorial())return editorialHeroHeight();return Math.min(dp(610),(int)(getResources().getDisplayMetrics().widthPixels*1.40));}
 /**
  * 0.1.133 首屏紧凑：推荐图高度按屏幕高度倒推，保证首屏能完整看到「继续观看」第一张卡片。
  * 扣掉：图下文字区、栏目标题 44dp、继续观看卡片（剧照 + 两行字）、底栏和手势条；图最矮 200dp，最高不超过原来的上限。
  */
 int editorialHeroHeight(){android.util.DisplayMetrics m=getResources().getDisplayMetrics();int w=m.widthPixels;int h=Math.max(m.heightPixels,getWindow()!=null&&getWindow().getDecorView().getHeight()>0?getWindow().getDecorView().getHeight():0);
  int card=HomePosterRules.continueWidthPx(w-dp(32),true,tablet(),m.density),cardBlock=Math.round(card/1.72f)+dp(52);
  int fit=h-dp(PaperLayoutRules.captionReserveDp())-dp(44)-cardBlock-dp(BottomNavRules.contentBottomDp(useRail(),false))-safeBottom;
  int cap=Math.min(dp(clay?370:430),Math.round(w*(clay?.88f:1f)));return Math.max(dp(200),Math.min(cap,fit));}
 boolean wide(){android.util.DisplayMetrics m=getResources().getDisplayMetrics();return m.widthPixels>m.heightPixels;}
 /**
  * 横屏首页：海报约占屏高三分之二，片名靠左。手机横屏仍是底部展开胶囊；平板横屏的侧轨由 HomeNavBar 画，这里只排海报。
  */
 void orientHome(){boolean w=wide();
  if(hero==null||heroInfo==null||heroCaption==null)return;
  heroInfo.setGravity(w?Gravity.START|Gravity.BOTTOM:Gravity.CENTER);heroInfo.setPadding(w?safeLeft+dp(24):dp(24),0,w?Math.round(getResources().getDisplayMetrics().widthPixels*.40f):dp(24),dp(w?4:14));
  if(heroTitle!=null)heroTitle.setGravity(w?Gravity.START:Gravity.CENTER);
  if(heroLogo!=null&&heroLogo.getLayoutParams() instanceof LinearLayout.LayoutParams){LinearLayout.LayoutParams p=(LinearLayout.LayoutParams)heroLogo.getLayoutParams();p.gravity=w?Gravity.START:-1;heroLogo.setLayoutParams(p);heroLogo.setScaleType(w?ImageView.ScaleType.FIT_START:ImageView.ScaleType.FIT_CENTER);}
  if(heroPlay!=null&&heroPlay.getLayoutParams() instanceof LinearLayout.LayoutParams){LinearLayout.LayoutParams p=(LinearLayout.LayoutParams)heroPlay.getLayoutParams();p.gravity=w?Gravity.START:Gravity.CENTER_HORIZONTAL;heroPlay.setLayoutParams(p);}
  if(heroMetaRow!=null){heroMetaRow.setGravity(w?Gravity.START|Gravity.CENTER_VERTICAL:Gravity.CENTER);heroMetaRow.setPadding(w?0:dp(24),dp(2),w?0:dp(24),0);}
  if(heroFacts!=null)heroFacts.setGravity(w?Gravity.START:Gravity.CENTER);
  if(heroDescription!=null){heroDescription.setGravity(w?Gravity.START:Gravity.CENTER);if(heroDescription.getLayoutParams() instanceof LinearLayout.LayoutParams){LinearLayout.LayoutParams p=(LinearLayout.LayoutParams)heroDescription.getLayoutParams();p.width=-1;p.rightMargin=w?Math.round(getResources().getDisplayMetrics().widthPixels*.40f):0;heroDescription.setLayoutParams(p);}}
  if(dots!=null&&dots.getLayoutParams() instanceof LinearLayout.LayoutParams){LinearLayout.LayoutParams p=(LinearLayout.LayoutParams)dots.getLayoutParams();p.width=-1;dots.setLayoutParams(p);}
  heroCaption.setGravity(w?Gravity.START:Gravity.CENTER);heroCaption.setPadding(w?dp(8):dp(24),dp(w?2:10),dp(w?8:24),dp(4));goldHero();
 }
 TextView heroKicker,heroHeart;LinearLayout heroActions;PullRefresh pull;
 @Override public boolean dispatchTouchEvent(MotionEvent e){if(pull!=null)try{pull.track(e);}catch(RuntimeException ignored){}return super.dispatchTouchEvent(e);}
 /** 下拉刷新：清掉 Stremio / 影视仓目录的缓存时间，让每个分区都重新请求；Emby 本来每次都会重新读。 */
 void forceRefresh(){CacheFiles.invalidateFreshness();heroPriority=-1;home();}
 boolean goldBelow(){return editorial()&&PaperLayoutRules.stackCaptionBelow(wide(),tablet())&&heroActions!=null&&heroActions.getParent()==heroCaption;}
 static void detach(View v){if(v!=null&&v.getParent() instanceof ViewGroup)((ViewGroup)v.getParent()).removeView(v);}
 /**
  * 0.1.126 影院暗金竖屏首页（设计稿 A）：大图只放画面，底部渐隐进黑底；
  * 图下靠左依次是小标题、衬线片名、信息行、两行简介、「播放 + 收藏」按钮和轮播点。手机横屏仍叠在图上；平板横屏收在图下。
  */
 void goldHero(){if(!editorial()||hero==null||heroInfo==null||heroCaption==null||heroTitle==null||heroPlay==null)return;boolean tab=tablet(),below=PaperLayoutRules.stackCaptionBelow(wide(),tab);
  if(heroKicker==null){heroKicker=text("",12,accent());heroKicker.setLetterSpacing(0f);heroKicker.setVisibility(View.GONE);/* 0.1.141 花叔Design：片名上方的小标签属模板装饰，不再显示 */heroKicker.setTypeface(null,1);}
  heroKicker.setTextColor(accent());heroKicker.setPadding(0,0,0,dp(PaperLayoutRules.kickerBottomDp(tab)));
  if(heroActions==null){heroActions=new LinearLayout(this);heroActions.setGravity(Gravity.CENTER_VERTICAL);}
  heroActions.setPadding(0,dp(PaperLayoutRules.actionsTopDp(tab)),0,0);
  detach(heroTitle);detach(heroPlay);detach(heroKicker);detach(heroActions);
  android.graphics.Typeface prose=android.graphics.Typeface.create("sans-serif-medium",android.graphics.Typeface.NORMAL);
  if(below){
   heroCaption.addView(heroKicker,0,new LinearLayout.LayoutParams(-1,-2));heroCaption.addView(heroTitle,1,new LinearLayout.LayoutParams(-1,-2));
   heroCaption.addView(heroActions,Math.max(2,heroCaption.indexOfChild(dots)),new LinearLayout.LayoutParams(-1,-2));
   LinearLayout.LayoutParams primary=new LinearLayout.LayoutParams(0,dp(PaperLayoutRules.buttonHeightDp(tab)),1f);
   heroActions.addView(heroPlay,primary);
   int side=dp(tab?8:(clay?24:20));int leftPad=(useRail()&&!detailPage)?0:side;heroCaption.setGravity(Gravity.START);heroCaption.setPadding(leftPad,dp(PaperLayoutRules.captionTopDp(tab)),side,dp(4));
   heroTitle.setGravity(Gravity.START);if(editorial()){heroTitle.setTypeface(CinemaTheme.paperTitle(this));heroTitle.setLetterSpacing(0f);}heroTitle.setTextSize(Ui.sp(30));heroTitle.setLineSpacing(0,1.05f);
   heroMetaRow.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);heroMetaRow.setPadding(0,dp(PaperLayoutRules.metaTopDp(tab)),0,0);heroFacts.setGravity(Gravity.START);heroFacts.setTextSize(PaperLayoutRules.factsSp(tab));heroFacts.setTypeface(prose);
   heroDescription.setGravity(Gravity.START);heroDescription.setTextSize(PaperLayoutRules.synopsisSp(tab));heroDescription.setTypeface(prose);if(heroDescription.getLayoutParams() instanceof LinearLayout.LayoutParams){LinearLayout.LayoutParams p=(LinearLayout.LayoutParams)heroDescription.getLayoutParams();p.width=-1;p.rightMargin=0;p.topMargin=dp(PaperLayoutRules.synopsisTopDp(tab));heroDescription.setLayoutParams(p);}
   heroPlay.setGravity(Gravity.CENTER);heroPlay.setTextSize(Ui.sp(16));heroPlay.setPadding(dp(16),0,dp(16),0);heroPlay.setVisibility(View.VISIBLE);
   dots.setGravity(Gravity.START);
   styleHeroAction(heroes!=null&&heroes.optJSONObject(heroIndex)!=null&&heroes.optJSONObject(heroIndex).has("emby.server"));
   heroInfo.setPadding(0,0,0,0);if(heroLogo!=null)heroLogo.setVisibility(View.GONE);
   if(heroHeart!=null&&heroHeart.getLayoutParams()!=null){heroHeart.getLayoutParams().height=dp(PaperLayoutRules.buttonHeightDp(tab));heroHeart.setLayoutParams(heroHeart.getLayoutParams());}
  }else{
   heroInfo.addView(heroTitle,Math.min(1,heroInfo.getChildCount()));LinearLayout.LayoutParams playLp=new LinearLayout.LayoutParams(-2,-2);playLp.topMargin=dp(8);playLp.gravity=Gravity.START;heroInfo.addView(heroPlay,playLp);
   heroDescription.setLines(2);
   heroTitle.setTextSize(Ui.sp(26));heroFacts.setTypeface(prose);heroDescription.setTypeface(prose);heroPlay.setPadding(dp(28),dp(10),dp(28),dp(10));heroPlay.setBackground(rounded(hi(),clay?12:22));heroPlay.setTextColor(onHi());dots.setGravity(Gravity.START);
  }
 }
 void styleHeroAction(boolean emby){
  boolean detailBar=wide()&&!emby;
  heroDescription.setLines(detailBar?1:2);
  dots.setPadding(0,dp(PaperLayoutRules.dotsTopDp(tablet())+(detailBar?22:0)),0,0);
  if(!detailBar){
   heroPlay.setBackground(rounded(hi(),clay?12:24));heroPlay.setTextColor(onHi());
   return;
  }
  GradientDrawable pill=new GradientDrawable();
  pill.setCornerRadius(dp(28));
  pill.setColor(light?0x73ffffff:0x50171a20);
  pill.setStroke(dp(1),light?0x55332820:0x80ffffff);
  heroPlay.setTextColor(light?0xff221c17:0xffffffff);
  heroPlay.setBackground(new android.graphics.drawable.RippleDrawable(
      android.content.res.ColorStateList.valueOf(light?0x22000000:0x40ffffff),pill,null));
 }
 void bindGoldHero(JSONObject m){
  heroLogo.setVisibility(View.GONE);heroTitle.setVisibility(View.VISIBLE);heroTitle.setTextSize(Ui.sp(30));
  JSONObject shown=m;if(heroes!=null&&heroIndex>=0&&heroIndex<heroes.length()){JSONObject slot=heroes.optJSONObject(heroIndex);if(slot!=null&&(slot.has("agg.source")||slot.has("agg.hero")))shown=slot;}
  boolean emby=m.has("emby.server");String type=m.optString("type",heroType);
  if(shown.has("agg.source")||shown.has("agg.hero"))heroKicker.setText(AggregateRules.heroKicker(shown));
  else heroKicker.setText(emby?"最新入库 · EMBY":"今日推荐"+(type.equals("series")?" · 剧集":type.equals("movie")?" · 电影":""));
  styleHeroAction(emby);
  heroPlay.setText(emby?(m.optLong("emby.resumeMs")>10000?"▶  继续播放":"▶  播放"):"查看详情");heroPlay.setContentDescription(emby?"直接播放":"打开详情");heroPlay.setVisibility(View.VISIBLE);
  heroPlay.setOnClickListener(v->heroAction(m));
  // 0.1.129：收藏按钮只建一次，换页时换绑；文字区高度固定（片名一行、信息一行、简介两行），换页只重绘不重排
  if(heroHeart==null){heroHeart=FollowUp.heart(this,m,ink());heroHeart.setTextSize(Ui.sp(14));GradientDrawable ring=new GradientDrawable();ring.setCornerRadius(dp(clay?12:24));ring.setStroke(dp(1),clay?CinemaTheme.LINE:(light?0xff3d3530:0xff55524b));heroHeart.setBackground(ring);heroHeart.setPadding(dp(18),0,dp(18),0);LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-2,dp(PaperLayoutRules.buttonHeightDp(tablet())));hp.leftMargin=dp(12);heroActions.addView(heroHeart,hp);}else FollowUp.bindHeart(this,heroHeart,m);
  if(light&&heroHeart!=null)heroHeart.setTextColor(0xff3d3530);heroHeart.setVisibility(m.optString("id").isEmpty()?View.INVISIBLE:View.VISIBLE);
  heroTitle.setMaxLines(1);heroTitle.setLines(1);heroFacts.setSingleLine(true);heroFacts.setEllipsize(TextUtils.TruncateAt.END);heroFacts.setVisibility(View.VISIBLE);heroDescription.setVisibility(View.VISIBLE);if(heroCert!=null)heroCert.setVisibility(View.GONE);
 }
 // 图片延伸到独立标题栏底部，用等量负边距维持续看栏的位置。
 void placeHero(int height){
  LinearLayout.LayoutParams lp=(LinearLayout.LayoutParams)hero.getLayoutParams();
  int overlap=goldBelow()?heroCaption.getHeight():0;
  if(lp.height==height+overlap&&lp.bottomMargin==-overlap)return;
  lp.height=height+overlap;lp.bottomMargin=-overlap;hero.setLayoutParams(lp);
 }
 void syncHeroOverlap(){
  if(hero==null||heroCaption==null||hero.getParent()!=body)return;
  LinearLayout.LayoutParams lp=(LinearLayout.LayoutParams)hero.getLayoutParams();
  placeHero(lp.height+lp.bottomMargin);
  syncHeroFade();
 }
 void createHero(){
  heroKicker=null;heroHeart=null;heroActions=null;
  hero=new FrameLayout(this);hero.setTag("mp-full-width");hero.setClipChildren(true);hero.setClipToPadding(true);hero.setBackgroundColor(0);int height=heroSceneHeight();LinearLayout.LayoutParams layout=new LinearLayout.LayoutParams(-1,height);boolean railNow=useRail()&&!detailPage;layout.setMargins(BottomNavRules.fullBleedLeftMargin(body.getPaddingLeft(),safeLeft+dp(BottomNavRules.railRightDp()),railNow),0,-body.getPaddingRight(),0);body.addView(hero,layout);heroPage=new FadeFrame(this);hero.addView(heroPage,new FrameLayout.LayoutParams(-1,-1));
  heroImage=new HeroImage(this);heroPage.addView(heroImage,new FrameLayout.LayoutParams(-1,-1));
  heroInfo=new LinearLayout(this);heroInfo.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->syncHeroFade());heroInfo.setOrientation(1);heroInfo.setGravity(Gravity.CENTER);heroInfo.setPadding(dp(24),0,dp(24),dp(14));hero.addView(heroInfo,new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM));
  heroLogo=new ImageView(this);heroLogo.setScaleType(ImageView.ScaleType.FIT_CENTER);heroLogo.setVisibility(View.GONE);heroInfo.addView(heroLogo,new LinearLayout.LayoutParams(dp(270),dp(76)));
  heroTitle=text("今晚，走进故事",29,0xffffffff);heroTitle.setGravity(Gravity.CENTER);heroTitle.setTypeface(editorial()?CinemaTheme.paperTitle(this):android.graphics.Typeface.DEFAULT_BOLD);heroTitle.setMaxLines(2);heroTitle.setEllipsize(TextUtils.TruncateAt.END);heroInfo.addView(heroTitle);
  heroFacts=text("电影 · 剧集 · 你的片库",11,(gold?CinemaTheme.SOFT:0xffd6e8eb));heroFacts.setGravity(Gravity.CENTER);
  heroCert=text("",10,light?ink():0xffe8f2f5);heroCert.setGravity(Gravity.CENTER);heroCert.setPadding(dp(7),dp(2),dp(7),dp(3));heroCert.setBackground(rounded(light?0x3352757c:0x66e8f2f5,6));heroCert.setVisibility(View.GONE);
  heroDescription=text("",13,light?muted():(gold?CinemaTheme.SOFT:0xffd6e8eb));heroDescription.setGravity(Gravity.CENTER);heroDescription.setLines(2);heroDescription.setEllipsize(TextUtils.TruncateAt.END);heroDescription.setLineSpacing(dp(3),1);
  dots=new LinearLayout(this);dots.setGravity(Gravity.CENTER);dots.setPadding(0,dp(10),0,0);
  boolean ed=editorial();heroPlay=text("▶  播放",15,ed?onHi():0xffffffff);heroPlay.setGravity(Gravity.CENTER);if(ed)heroPlay.setTypeface(null,1);heroPlay.setBackground(rounded(ed?hi():0xcc173b4b,ed?22:18));heroPlay.setPadding(dp(ed?28:18),dp(ed?10:8),dp(ed?28:18),dp(ed?10:8));heroPlay.setVisibility(View.GONE);LinearLayout.LayoutParams playLp=new LinearLayout.LayoutParams(-2,-2);playLp.topMargin=dp(8);playLp.gravity=Gravity.CENTER_HORIZONTAL;heroInfo.addView(heroPlay,playLp);
  hero.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->syncHeroFade());
  heroSwipe=new HeroSwipe(this,hero,heroPage);hero.setOnClickListener(v->{JSONObject m=heroes.optJSONObject(heroIndex);if(m!=null)openDetail(m);});
  heroMetaRow=new LinearLayout(this);heroMetaRow.setGravity(Gravity.CENTER);heroMetaRow.setPadding(dp(24),dp(2),dp(24),0);heroMetaRow.addView(heroFacts);LinearLayout.LayoutParams certLp=new LinearLayout.LayoutParams(-2,-2);certLp.leftMargin=dp(8);heroMetaRow.addView(heroCert,certLp);
  heroCaption=new LinearLayout(this);heroCaption.setOrientation(LinearLayout.VERTICAL);heroCaption.setGravity(Gravity.CENTER);heroCaption.setPadding(dp(24),dp(10),dp(24),dp(4));heroCaption.addView(heroMetaRow);heroCaption.addView(heroDescription);heroCaption.addView(dots);
  heroCaption.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{
   if(v==heroCaption&&b-t!=ob-ot)v.post(()->{if(v==heroCaption)syncHeroOverlap();});
  });
  body.addView(heroCaption,new LinearLayout.LayoutParams(-1,-2));orientHome();
  heroes=new JSONArray();heroIndex=0;heroType="";heroPriority=-1;pendingHeroes=null;placeHero(dp(200));heroTitle.setText("正在加载片库");heroFacts.setText("选择左上角片源，或稍后重试");heroFacts.setVisibility(View.VISIBLE);
  final int ticket=epoch;final String cacheKey=heroCacheKey();job(()->{try{String raw=CacheFiles.of(this).readMigrating(this,cacheKey);if(raw==null||raw.isEmpty())return;JSONObject cached=new JSONObject(raw);JSONArray items=cached.optJSONArray("items");String type=cached.optString("type","series");if(items==null||items.length()==0)return;runOnUiThread(()->{if(ticket!=epoch||!homeCanvas||isFinishing()||heroes.length()>0)return;setHeroes(items,type,false);});}catch(Exception ignored){}});
  hero.postDelayed(()->{if(ticket!=epoch||!homeCanvas||heroes.length()>0)return;heroTitle.setText("片库暂时无法加载");heroFacts.setText("点击重试，或从左上角切换片源");hero.setOnClickListener(v->home());},25000);
 }
 void chooseHero(JSONArray items,String type,String genre){if(!homeCanvas)return;offerHeroes(items,type,genre.isEmpty()?(type.equals("series")?2:1):0);}
 /** 优先级更高才换大图。正在滑动时先记下，松手后再换，并保持当前页码。同一优先级只有前 5 张的 id 变了才换。 */
 void offerHeroes(JSONArray items,String type,int priority){if(items==null||items.length()==0||priority<heroPriority)return;if(priority==heroPriority&&AggregateRules.sameHeroIds(heroes,items))return;if(heroSwipe!=null&&heroSwipe.busy()){if(pendingHeroes==null||priority>=pendingHeroPriority){pendingHeroes=items;pendingHeroType=type;pendingHeroPriority=priority;}return;}heroPriority=priority;setHeroes(items,type,heroes.length()>0);}
 void applyPendingHero(){JSONArray items=pendingHeroes;if(items==null)return;pendingHeroes=null;offerHeroes(items,pendingHeroType,pendingHeroPriority);}
 void setHeroes(JSONArray items,String type){setHeroes(items,type,false);}
 void setHeroes(JSONArray items,String type,boolean keep){if(heroSwipe!=null)heroSwipe.cancel();final String key=heroCacheKey();final String typeFinal=type==null?"":type;int count=Math.min(5,items==null?0:items.length());int index=keep?Math.min(Math.max(0,heroIndex),Math.max(0,count-1)):0;heroes=new JSONArray();heroType=typeFinal;for(int i=0;i<count;i++){JSONObject m=items.optJSONObject(i);if(m!=null)heroes.put(m);}final JSONArray slim=heroes;final int saveGen=++heroSaveGen;job(()->{String payload=null;try{payload=new JSONObject().put("items",slim).put("type",typeFinal).toString();}catch(Exception ignored){}if(payload==null||saveGen!=heroSaveGen||payload.equals(heroCachePayload))return;heroCachePayload=payload;CacheFiles.of(this).write(key,payload);});heroIndex=heroes.length()==0?0:Math.min(index,heroes.length()-1);if(hero!=null)hero.setOnClickListener(v->{JSONObject selected=heroes.optJSONObject(heroIndex);if(selected!=null)openDetail(selected);});showHero();prefetchHeroNeighbors();carousel.removeCallbacks(tick);if(resumed&&heroes.length()>1)carousel.postDelayed(tick,7000);}
 void moveHero(int step){if(heroSwipe!=null&&heroes.length()>1){heroSwipe.advance(step);return;}commitHero(step);}
 void commitHero(int step){if(heroes.length()==0)return;heroIndex=CarouselRules.index(heroIndex,step,heroes.length());showHero();prefetchHeroNeighbors();carousel.removeCallbacks(tick);if(resumed&&heroes.length()>1)carousel.postDelayed(tick,7000);}
 final Runnable tick=()->{if(homeCanvas&&resumed){moveHero(1);}};
 void showHero(){JSONObject m=heroes.optJSONObject(heroIndex);if(m==null||hero==null)return;bindHero(m);dots.removeAllViews();for(int i=0;i<heroes.length();i++){final int index=i;View dot=new View(this);dot.setBackground(rounded(i==heroIndex?(light?(clay?CinemaTheme.CLAY:0xff3d6d86):gold?CinemaTheme.GOLD:0xffc0e1f5):(light?0x6652757c:0x7099b4be),4));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(i==heroIndex?17:5),dp(5));p.setMargins(dp(3),0,dp(3),0);dots.addView(dot,p);dot.setOnClickListener(v->moveHero(index-heroIndex));}
  if(heroSwipe!=null)heroSwipe.refresh();
  if(m.has("fusion.site")||m.has("emby.server"))return;
  String id=m.optString("id"),type=m.optString("type",heroType),key="cinema.meta."+type+"."+id;JSONObject mem=CacheFiles.parsed(key);if(DetailMetadata.useful(mem)){bindHero(mem);return;}
  final int ticket=epoch;job(()->{try{String raw=CacheFiles.of(this).readMigrating(this,key);JSONObject cached=null;try{if(raw!=null&&!raw.isEmpty())cached=new JSONObject(raw);}catch(Exception ignored){}if(DetailMetadata.useful(cached)){JSONObject hit=cached;runOnUiThread(()->{JSONObject active=heroes.optJSONObject(heroIndex);if(ticket==epoch&&homeCanvas&&active!=null&&id.equals(active.optString("id")))bindHero(hit);});return;}JSONObject meta=CinemaCatalogClient.json("https://v3-cinemeta.strem.io/meta/"+type+"/"+Net.esc(id)+".json").getJSONObject("meta");if(!DetailMetadata.useful(meta))return;CacheFiles.of(this).write(key,meta.toString());runOnUiThread(()->{JSONObject active=heroes.optJSONObject(heroIndex);if(ticket==epoch&&homeCanvas&&active!=null&&id.equals(active.optString("id")))bindHero(meta);});}catch(Exception ignored){}});
 }
 void bindHero(JSONObject m){if(heroSwipe!=null&&heroSwipe.busy()){final int token=epoch;final String id=m.optString("id");carousel.postDelayed(()->{JSONObject current=heroes.optJSONObject(heroIndex);if(token==epoch&&homeCanvas&&current!=null&&id.equals(current.optString("id")))bindHero(m);},360);return;}boolean artwork=!HomeHeroRules.backdropOf(m).isEmpty();placeHero(artwork?heroSceneHeight():dp(220));heroScrimStrong=HomeHeroRules.portraitHero(m);String logo=(goldBelow()||clay)?"":m.optString("logo");heroLogo.setImageDrawable(null);heroLogo.setVisibility(logo.isEmpty()?View.GONE:View.VISIBLE);heroTitle.setVisibility(View.VISIBLE);if(!logo.isEmpty())TvPosterImages.load(this,heroLogo,logo,dp(320));if(homeChrome==null)homeChrome=new HomeChrome(this);homeChrome.dressHero(heroPage,heroImage,m);homeChrome.bindHeroText(m);boolean titleOnArt=artwork&&(goldBelow()||wide());heroTitle.setTextColor(titleOnArt?(light?0xff3d3530:0xffffffff):ink());heroFacts.setTextColor(clay?CinemaTheme.STONE:(light?muted():(gold?CinemaTheme.SOFT:0xffe0edf0)));heroDescription.setTextColor(clay?CinemaTheme.PROSE:(light?muted():(gold?CinemaTheme.SOFT:0xffd6e8eb)));android.graphics.Typeface prose=android.graphics.Typeface.create("sans-serif-medium",android.graphics.Typeface.NORMAL);heroFacts.setTypeface(prose);heroDescription.setTypeface(prose);if(light&&goldBelow()&&artwork){heroFacts.setTextColor(0xfff5f5f5);heroDescription.setTextColor(0xffeeeeee);}else if(light&&artwork){heroFacts.setTextColor(0xff5a5049);heroDescription.setTextColor(0xff4a4038);}layoutHeroCaption(artwork);if(homeAtmosphere!=null){homeAtmosphere.sync(heroImage);}bindEmbyPlay(m);}
 void bindEmbyPlay(JSONObject m){if(heroPlay==null)return;if(goldBelow()){bindGoldHero(m);return;}boolean emby=m!=null&&m.has("emby.server");if(emby&&heroLogo.getVisibility()==View.VISIBLE)heroTitle.setVisibility(View.GONE);if(!emby){heroPlay.setVisibility(View.GONE);return;}heroPlay.setVisibility(View.VISIBLE);heroPlay.setText(m.optString("emby.play","播放"));heroPlay.setOnClickListener(v->heroAction(m));}
 /** 图只占画面区；评分与简介挪到了图下的 heroCaption，正文分区自然接在它后面。 */
 void layoutHeroCaption(boolean artwork){
  placeHero(artwork?Math.max(heroSceneHeight(),safeTop+dp(210)):Math.max(dp(220),safeTop+dp(64)));
 }
 /** All preloaded pages fade before the earliest caption, including during a swipe. */
 void syncHeroFade(){
  if(hero==null||heroInfo==null)return;
  int end=goldBelow()?hero.getHeight()-heroCaption.getHeight():heroInfo.getTop();
  for(int i=0;i<hero.getChildCount();i++){View child=hero.getChildAt(i);if(child instanceof LinearLayout&&child.getHeight()>0)end=Math.min(end,child.getTop());}
  int tone=homeAtmosphere!=null?homeAtmosphere.currentTone:surface();int overlay=editorial()?surface():tone;int span=dp(PaperLayoutRules.fadeSpanDp(tablet(),goldBelow()));for(int i=0;i<hero.getChildCount();i++){View child=hero.getChildAt(i);if(child instanceof FadeFrame){FadeFrame frame=(FadeFrame)child;frame.setCaptionTop(end,span);frame.setOverlay(overlay);}}
 }
 void prefetchHeroNeighbors(){if(heroes.length()<2)return;final int ticket=epoch;for(int step:new int[]{-1,1}){JSONObject item=heroes.optJSONObject(CarouselRules.index(heroIndex,step,heroes.length()));if(item==null||item.has("fusion.site"))continue;String id=item.optString("id"),type=item.optString("type",heroType),key="cinema.meta."+type+"."+id;if(!id.matches("tt[0-9]+"))continue;if(DetailMetadata.useful(CacheFiles.parsed(key)))continue;if(!pendingHeroMetadata.add(key))continue;job(()->{try{if(ticket!=epoch)return;String raw=CacheFiles.of(this).readMigrating(this,key);JSONObject meta=null;try{if(raw!=null&&!raw.isEmpty())meta=new JSONObject(raw);}catch(Exception ignored){}if(!DetailMetadata.useful(meta)){meta=CinemaCatalogClient.json("https://v3-cinemeta.strem.io/meta/"+type+"/"+Net.esc(id)+".json").getJSONObject("meta");if(!DetailMetadata.useful(meta))return;CacheFiles.of(this).write(key,meta.toString());}runOnUiThread(()->{if(ticket==epoch&&homeCanvas&&heroSwipe!=null&&!heroSwipe.busy())heroSwipe.refresh();});}catch(Exception ignored){}finally{pendingHeroMetadata.remove(key);}});}}
 /** 0.1.46：Stremio 选源改为按插件分组的弹窗，留在详情页；选中后仍走原 play()（原播放器与换源队列）。 */
 String accelLabel(){return "多线程加速："+(prefs.getBoolean("accelerate.v1",true)?"开（网盘等大文件 4 连接分段下载）":"关");}
 String boostLabel(){return "P2P 加速："+(prefs.getBoolean("torrentBoost.v1",true)?"开（更多 tracker、上传 512KB/s、更快连接）":"关");}
 @Override void streams(String id,String type,JSONObject meta){selectSource(id,type,meta,true);}
 final java.util.HashMap<String,JSONObject> picked=new java.util.HashMap<>();final java.util.HashMap<String,JSONArray> pickedAll=new java.util.HashMap<>();final java.util.HashMap<String,String> detailEpisodes=new java.util.HashMap<>();DetailChrome detailChrome;
 @Override void detail(String id,String type){
  JSONObject seed=openingMeta;openingMeta=null;clear("");detailPage=true;detailId=id;detailType=type;detailError="正在更新影片资料…";String metaKey="cinema.meta."+type+"."+id;
  JSONObject mem=CacheFiles.parsed(metaKey);if(DetailMetadata.useful(mem))try{seed=DetailMetadata.merge(seed,mem);}catch(Exception ignored){}
  if(seed==null)seed=new JSONObject();try{seed.put("id",id);seed.put("type",type);if(seed.optString("name").isEmpty())seed.put("name","影片资料加载中");}catch(Exception ignored){}
  final JSONObject initial=seed;renderDetail(initial,id,type);final int ticket=epoch;final JSONArray sources=addons;final boolean haveMem=DetailMetadata.useful(mem);
  job(()->{JSONObject base=initial;if(!haveMem){try{String raw=CacheFiles.of(this).readMigrating(this,metaKey);JSONObject disk=raw==null||raw.isEmpty()?null:new JSONObject(raw);if(DetailMetadata.useful(disk)){base=DetailMetadata.merge(initial,disk);JSONObject shown=base;runOnUiThread(()->{if(ticket!=epoch||!detailPage||!id.equals(detailId)||isFinishing())return;renderDetail(shown,id,type);});}}catch(Exception ignored){}}final JSONObject start=base;try{JSONObject loaded=DetailMetadata.fetch(sources,id,type);JSONObject merged=DetailMetadata.merge(start,loaded);runOnUiThread(()->{if(ticket!=epoch||!detailPage||!id.equals(detailId)||isFinishing())return;detailError="";renderDetail(merged,id,type);});}
   catch(Exception e){final String reason=LinkProbe.reason(e);runOnUiThread(()->{if(ticket!=epoch||!detailPage||!id.equals(detailId)||isFinishing())return;detailError="影片资料暂时无法更新 · "+reason;renderDetail(initial,id,type);});}});
 }
 @Override void renderDetail(JSONObject meta,String id,String type){
  int restoreY=detailPage&&id.equals(detailId)?scroll.getScrollY():0;homeCanvas=false;detailPage=true;detailId=id;detailType=type;carousel.removeCallbacks(tick);
  if(DetailMetadata.useful(meta)){final String metaKey="cinema.meta."+type+"."+id;job(()->{try{CacheFiles.of(this).write(metaKey,meta.toString());}catch(Exception ignored){}});}
  if(!type.equals("movie"))super.renderDetail(meta,id,type);detailChrome=new DetailChrome(this,meta,id,type);detailChrome.apply();updateInsets();if(restoreY>0)scroll.post(()->scroll.scrollTo(0,restoreY));
 }
 /** 0.1.173：播放页「选集」里选好的片源直接起播；同一集的其余片源一起带上，播放页的「换下一个源」照常可用。 */
 void playPicked(String id,String type,JSONObject meta,JSONObject stream,JSONArray all){JSONArray sources=all==null||all.length()==0?new JSONArray().put(stream):all;picked.put(id,stream);pickedAll.put(id,sources);currentSources=sources;sourceEpisode=id;play(stream,id,type,meta==null?new JSONObject():meta);}
 @Override void play(JSONObject stream,String query,String type,JSONObject meta){if(query.equals(sourceEpisode)&&currentSources!=null)currentSources=TorrentStartupRules.backups(currentSources,PlaybackPrefs.audio(prefs));super.play(stream,query,type,meta);}
 void selectSource(String queryId,String type,JSONObject meta,boolean start){selectSource(queryId,type,meta,start,null);}
 void selectSource(String queryId,String type,JSONObject meta,boolean start,java.util.function.Consumer<JSONObject> selected){
  final int ticket=epoch;final String parent=detailId;final boolean ownerDetail=detailPage;
  if(ownerDetail&&!queryId.equals(parent)&&!EpisodeActions.belongs(meta,parent,queryId)){say("请先选择本剧的具体集数");return;}
  if(ownerDetail&&type.equals("series")&&queryId.equals(parent)){if(detailChrome!=null)detailChrome.chooseEpisode(()->detailChrome.selectForAction(start,selected));return;}
  new StremioSourceDialog(this,addons,queryId,type,meta,(stream,all)->{if(isFinishing()||ticket!=epoch||ownerDetail&&(!detailPage||!parent.equals(detailId)))return;picked.put(queryId,stream);pickedAll.put(queryId,all);if(ownerDetail&&EpisodeActions.belongs(meta,parent,queryId))detailEpisodes.put(EpisodeActions.key(type,parent),queryId);if(detailChrome!=null&&ownerDetail)detailChrome.refresh();if(selected!=null)selected.accept(stream);if(start){currentSources=all;sourceEpisode=queryId;play(stream,queryId,type,meta);}},()->addDialog(""));
 }
 @Override public void onBackPressed(){if(detailPage){home();return;}super.onBackPressed();}
 @Override void preferences(){
  super.preferences();
  for(int i=body.getChildCount()-1;i>=0;i--){View v=body.getChildAt(i);if(v instanceof TextView){String label=((TextView)v).getText().toString();if(label.equals("管理插件")||label.equals("最近观看")||label.startsWith("播放时点击画面")||label.startsWith("Emby 服务器")||label.startsWith("跳过片头片尾"))body.removeViewAt(i);}}
  Button emby=button(HomeRules.embyServersLabel(EmbyStore.list(this)),()->EmbyLibraryActivity.manage(this));
  LinearLayout.LayoutParams embyLp=null;for(int i=0;i<body.getChildCount();i++){View child=body.getChildAt(i);if(!(child instanceof Button))continue;ViewGroup.LayoutParams p=child.getLayoutParams();if(p instanceof LinearLayout.LayoutParams){embyLp=new LinearLayout.LayoutParams((LinearLayout.LayoutParams)p);break;}}
  body.addView(emby,0,embyLp!=null?embyLp:new LinearLayout.LayoutParams(-1,-2));
  Button[] skip=new Button[1];skip[0]=button(embySkipLabel(),()->{String[] labels={"询问","自动","关闭"},values={EmbyCue.ASK,EmbyCue.AUTO,EmbyCue.OFF};int at=0;String cur=EmbyCue.skipMode(prefs.getString("emby.skip",EmbyCue.ASK));for(int i=0;i<values.length;i++)if(values[i].equals(cur))at=i;new AlertDialog.Builder(this).setTitle("跳过片头片尾").setSingleChoiceItems(labels,at,(d,i)->{prefs.edit().putString("emby.skip",values[i]).apply();skip[0].setText(embySkipLabel());d.dismiss();}).show();});
  body.addView(skip[0],Math.min(1,body.getChildCount()),embyLp!=null?new LinearLayout.LayoutParams(embyLp):new LinearLayout.LayoutParams(-1,-2));
  body.addView(button("外观："+InstallDefaults.label(appearance,CinemaTheme.night(this)),()->new AlertDialog.Builder(this).setTitle("影院外观").setSingleChoiceItems(new String[]{"跟随系统（白天暖白陶土 · 夜间影院暗金）","暖白陶土","影院暗金"},appearance.equals(InstallDefaults.SYSTEM)?0:appearance.equals(InstallDefaults.CLAY)?1:2,(d,i)->{prefs.edit().putString("cinemaAppearance",new String[]{InstallDefaults.SYSTEM,InstallDefaults.CLAY,InstallDefaults.GOLD}[i]).apply();d.dismiss();recreate();}).show()));
  body.addView(button("清理封面缓存 · "+(UiImages.diskSize()+TvPosterImages.diskSize(this))/1024/1024+" MB",()->clearPosterCache()));
  Button[] accel=new Button[1];accel[0]=button(accelLabel(),()->{boolean on=!prefs.getBoolean("accelerate.v1",true);prefs.edit().putBoolean("accelerate.v1",on).apply();HeaderRoute.accelerate=on;accel[0].setText(accelLabel());Toast.makeText(this,on?"多线程加速已开启，下次开播生效":"多线程加速已关闭，下次开播生效",Toast.LENGTH_SHORT).show();});body.addView(accel[0]);
  Button[] boost=new Button[1];boost[0]=button(boostLabel(),()->{boolean on=!prefs.getBoolean("torrentBoost.v1",true);prefs.edit().putBoolean("torrentBoost.v1",on).apply();TorrentBoost.enabled=on;boost[0].setText(boostLabel());Toast.makeText(this,on?"P2P 加速已开启，重新打开种子生效":"P2P 加速已关闭，重新打开种子生效",Toast.LENGTH_SHORT).show();});body.addView(boost[0]);
  body.addView(button("故障排查",()->new AlertDialog.Builder(this).setTitle("故障排查").setItems(new String[]{"调试信息（崩溃 / 运行日志，可分享）","封面加载状态","字幕查询记录","影视仓自定义接口","播放地址检查记录"},(d,which)->{if(which==0){DebugLog.show(this);return;}int n=which-1;if(n==3){new AlertDialog.Builder(this).setTitle("播放地址检查").setMessage(PlaybackCheck.report(this)).setPositiveButton("确定",null).show();return;}if(n==0)new AlertDialog.Builder(this).setTitle("封面加载").setMessage(TvPosterImages.diagnostic()).setPositiveButton("确定",null).show();else if(n==1)new AlertDialog.Builder(this).setTitle("字幕查询").setMessage(prefs.getString("subtitleReport","尚无字幕查询记录，请先在播放器里搜索字幕。")).setPositiveButton("确定",null).show();else startActivity(new Intent(this,TvBoxActivity.class));}).show()));
  Button[] auto=new Button[1];auto[0]=button(autoNextLabel(),()->{prefs.edit().putBoolean("pref.autoNext",!PlaybackPrefs.autoNext(prefs)).apply();auto[0].setText(autoNextLabel());});auto[0].setOnLongClickListener(v->{int at=0;for(int i=0;i<AutoNextRules.LEADS.length;i++)if(AutoNextRules.LEADS[i]==PlaybackPrefs.autoNextLead(prefs))at=i;new AlertDialog.Builder(this).setTitle("何时提示下一集").setSingleChoiceItems(AutoNextRules.LEAD_LABELS,at,(d,i)->{prefs.edit().putInt("pref.autoNextLead",AutoNextRules.LEADS[i]).apply();auto[0].setText(autoNextLabel());d.dismiss();}).show();return true;});body.addView(auto[0]);
  body.addView(button("插件管理",()->settings()));
  body.addView(button(PlaybackPrefs.statusTime(prefs)?"状态栏时间：开":"状态栏时间：关",()->{prefs.edit().putBoolean("pref.statusTime",!PlaybackPrefs.statusTime(prefs)).apply();preferences();}));
  body.addView(button(PlaybackPrefs.statusNet(prefs)?"状态栏网速：开":"状态栏网速：关",()->{prefs.edit().putBoolean("pref.statusNet",!PlaybackPrefs.statusNet(prefs)).apply();preferences();}));
  body.addView(button(PlaybackPrefs.statusBattery(prefs)?"状态栏电量：开":"状态栏电量：关",()->{prefs.edit().putBoolean("pref.statusBattery",!PlaybackPrefs.statusBattery(prefs)).apply();preferences();}));
  body.addView(button(PlaybackPrefs.doubleTapCenter(prefs)?"双击中间播放暂停：开":"双击中间播放暂停：关",()->{prefs.edit().putBoolean("pref.doubleTapCenter",!PlaybackPrefs.doubleTapCenter(prefs)).apply();preferences();}));
  PlayerFeatureSettings.add(this);
  body.addView(button("恢复已隐藏的首页分区",()->{String hidden=prefs.getString("home.hiddenResume","[]");prefs.edit().putString("home.hiddenSections","").putString("home.hiddenResume","[]").apply();EmbyPlayback.IO.execute(()->{try{JSONArray ids=new JSONArray(hidden);for(int i=0;i<ids.length();i++){String id=ids.optString(i);if(!EmbyApi.isEmbyId(id))continue;JSONObject server=EmbyStore.get(this,EmbyApi.serverOf(id));if(server!=null)EmbyClient.hideFromResume(this,server,EmbyApi.itemOf(id),false);}}catch(Exception ignored){}});Toast.makeText(this,"已恢复本机隐藏的分区。Emby 上隐藏的条目也已请求重新显示",0).show();}));
  // 0.1.106 新增：备份恢复、离线下载、追剧提醒、系统媒体控制、检查更新
  body.addView(button("继续观看合并下一集："+(prefs.getBoolean("home.mergeNextUp",true)?"开":"关")+"（Emby 首页，下一集排在看了一半的后面）",()->{SettingsLayout.remember(this);prefs.edit().putBoolean("home.mergeNextUp",!prefs.getBoolean("home.mergeNextUp",true)).apply();preferences();}));
  body.addView(button(SubtitleStyle.label(this),()->startActivity(new android.content.Intent(this,SubtitleSettingsActivity.class))));
  body.addView(button("备份与恢复",()->BackupActivity.menu(this)));
  body.addView(button(OfflineDownloads.label(this),()->startActivity(new android.content.Intent(this,DownloadsActivity.class))));
  body.addView(button(FollowUp.label(this),()->{SettingsLayout.remember(this);FollowUp.setEnabled(this,!FollowUp.enabled(this));preferences();}));
  body.addView(button("系统媒体控制："+(prefs.getBoolean("media.controls",true)?"开":"关")+"（耳机线控、通知栏和锁屏控制）",()->{SettingsLayout.remember(this);prefs.edit().putBoolean("media.controls",!prefs.getBoolean("media.controls",true)).apply();preferences();}));
  body.addView(button(DolbyChoice.label(this),()->DolbyChoice.settings(this,()->{SettingsLayout.remember(this);preferences();})));
  body.addView(button("检查更新：当前 "+BackupActivity.version(this),()->UpdateCheck.manual(this)));
  body.addView(button("自动检查更新："+(prefs.getBoolean("update.auto",true)?"开":"关")+"（打开时每 12 小时查一次 GitHub 发布）",()->{SettingsLayout.remember(this);prefs.edit().putBoolean("update.auto",!prefs.getBoolean("update.auto",true)).apply();preferences();}));
  SettingsLayout.apply(this);
 }
 String embySkipLabel(){String m=EmbyCue.skipMode(prefs.getString("emby.skip",EmbyCue.ASK));return "跳过片头片尾："+(EmbyCue.AUTO.equals(m)?"自动":EmbyCue.OFF.equals(m)?"关闭":"询问");}
 String autoNextLabel(){int at=0;for(int i=0;i<AutoNextRules.LEADS.length;i++)if(AutoNextRules.LEADS[i]==PlaybackPrefs.autoNextLead(prefs))at=i;return "自动播放下一集："+(PlaybackPrefs.autoNext(prefs)?"开 · "+AutoNextRules.LEAD_LABELS[at]+"（长按修改）":"关");}
 void clearPosterCache(){new AlertDialog.Builder(this).setTitle("清理封面缓存？").setNegativeButton("取消",null).setPositiveButton("清理",(d,w)->job(()->{UiImages.clearDisk();TvPosterImages.clearDisk(this);runOnUiThread(()->notice("缓存已清理"));})).show();}



 @Override void pinTorrentClaw(){
  if(prefs.getBoolean("claw.removed.v2",false))return;
  JSONArray kept=new JSONArray();for(int i=0;i<addons.length();i++){JSONObject a=addons.optJSONObject(i);if(a==null)continue;JSONObject m=a.optJSONObject("manifest");String id=m==null?"":m.optString("id");String name=m==null?"":m.optString("name");if("com.torrentclaw.addon".equals(id)||"TorrentClaw".equalsIgnoreCase(name))continue;kept.put(a);}addons=kept;prefs.edit().putString("addons",addons.toString()).putBoolean("claw.removed.v2",true).apply();
 }
 @Override void settings(){
  pinTorrentClaw();super.settings();
  for(int i=body.getChildCount()-1;i>=0;i--){View v=body.getChildAt(i);if(v instanceof TextView){String label=((TextView)v).getText().toString();if((v instanceof Button&&label.toLowerCase(java.util.Locale.ROOT).contains("torrentclaw"))||label.equals("内置插件 · 可导入专属地址更新配置"))body.removeViewAt(i);}}
  body.addView(button("恢复私用播放源 · EZTV / 海盗湾",()->{try{addons=PrivateTorrentAddons.sync(this,addons,true);settings();}catch(Exception e){notice("私用源添加失败："+e.getClass().getSimpleName());}}));
  body.addView(button("插件市场 · 浏览与添加",()->startActivity(new Intent(this,AddonMarketActivity.class))),0);
 }

 /** 0.1.133：点首页大图封面一律进详情；只有「播放 / 继续播放」按钮直接开播。 */
 void openDetail(JSONObject m){if(m!=null&&m.has("emby.server")){EmbyLibraryActivity.openChecked(this,m);return;}openItem(m);}
 /** 首页大图主按钮：Emby 直接开播（剧集找下一集），其他来源进详情（文案写「查看详情」）。 */
 void heroAction(JSONObject m){if(m!=null&&m.has("emby.server"))EmbyPlayback.playSmart(this,m);else openItem(m);}
 void openItem(JSONObject m){if(m!=null&&m.has("emby.server")){if(m.optBoolean("emby.directPlay"))EmbyPlayback.play(this,m);else EmbyLibraryActivity.openChecked(this,m);return;}if(m.has("fusion.site")){JSONObject item=m;try{item=new JSONObject(m.toString());if(m.has("fusion.video"))item.put("id",m.optString("fusion.video"));}catch(Exception ignored){}FusionCatalog.open(this,item);}else{openingMeta=m;detail(m.optString("id"),m.optString("type",heroType));}}
 void providerSwitch(){LinearLayout row=new LinearLayout(this);row.setPadding(0,dp(12),0,dp(8));String[] labels={"聚合","影视仓","Stremio"},keys={"fusion","tvbox","stremio"};for(int i=0;i<3;i++){final String key=keys[i];Button b=button(labels[i],()->{prefs.edit().putString("fusion.homeProvider",key).apply();home();});boolean yes=homeProvider.equals(key);b.setBackgroundTintList(ColorStateList.valueOf(yes?(light?(clay?CinemaTheme.CLAY_CHIP:0xffcee4ef):gold?CinemaTheme.CHIP:0xff315c7a):card()));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(Ui.TOUCH),1);lp.rightMargin=i<2?dp(7):0;row.addView(b,lp);}body.addView(row);}
 void openFusion(String category){Intent in=new Intent(this,FusionLibraryActivity.class);if(fusionSession!=null){in.putExtra("config",fusionSession.url);in.putExtra("site",fusionSession.site.optString("key"));}if(!category.isEmpty())in.putExtra("category",category);startActivity(in);}
 void sourceStrip(){
  try{if(HomeSources.list(this).length()==0)return;}catch(Exception ignored){return;}String chosen=prefs.getString("home.source.v1","current");body.addView(heading("影视仓来源"));HorizontalScrollView scroll=new HorizontalScrollView(this);scroll.setHorizontalScrollBarEnabled(false);LinearLayout row=new LinearLayout(this);
  try{JSONArray options=HomeSources.list(this);for(int i=0;i<options.length();i++){JSONObject source=options.getJSONObject(i);String id=source.getString("id");Button chip=button(source.getString("name"),()->{prefs.edit().putString("home.source.v1",id).apply();fusionSession=null;home();});boolean selected=id.equals(chosen);chip.setBackgroundTintList(ColorStateList.valueOf(selected?(light?(clay?CinemaTheme.CLAY_CHIP:0xffcee4ef):gold?CinemaTheme.CHIP:0xff315c7a):card()));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(92),dp(Ui.TOUCH));lp.rightMargin=dp(8);row.addView(chip,lp);}}catch(Exception ignored){}scroll.addView(row);body.addView(scroll);
 }
 void fusionHome(){final int ticket=epoch;final String sourceId=prefs.getString("home.source.v1","fty");LinearLayout target=new LinearLayout(this);target.setOrientation(1);body.addView(target);target.addView(sectionHead("fusion","影视仓片库"));target.addView(text("正在读取影片…",12,muted()));
  FusionCatalog.IO.execute(()->{if(ticket!=epoch)return;try{FusionCatalog.Session session=HomeSources.session(this,sourceId);runOnUiThread(()->{if(ticket==epoch&&!isFinishing())fusionSession=session;});CacheFiles files=CacheFiles.of(this);String homeKey="fusion.home:"+session.url+"|"+session.site.optString("key");String saved=files.readMigrating(this,homeKey);JSONObject response=saved==null||saved.isEmpty()?null:new JSONObject(saved);if(response==null||response.optJSONArray("class")==null||response.optJSONArray("class").length()==0){files.remove(homeKey);response=FusionCatalog.request(this,session,"home","","",1);}JSONArray categories=response.optJSONArray("class");if(categories==null||categories.length()==0){files.remove(homeKey);throw new Exception(session.site.optString("name")+"：站点没有返回分类，请切换站点");}files.write(homeKey,response.toString());runOnUiThread(()->{if(ticket!=epoch||isFinishing())return;fusionSession=session;target.removeAllViews();LinearLayout libraryHead=new LinearLayout(this);libraryHead.setGravity(Gravity.CENTER_VERTICAL);TextView library=heading("媒体库  ›");library.setOnClickListener(v->openFusion(""));libraryHead.addView(library,new LinearLayout.LayoutParams(0,-2,1f));TextView more=text("···",20,muted());more.setPadding(dp(14),dp(4),dp(6),dp(4));more.setContentDescription("片库选项");more.setOnClickListener(v->new CinemaDialog(this).setTitle(session.site.optString("name","影视仓")).setItems(new String[]{"完整片库","切换站点","刷新"},(dialog,which)->{if(which==0)openFusion("");else if(which==1)chooseFusionSite();else refreshFusion();}).show());libraryHead.addView(more);target.addView(libraryHead);
   HorizontalScrollView categoriesScroll=new HorizontalScrollView(this);categoriesScroll.setHorizontalScrollBarEnabled(false);LinearLayout categoryRow=new LinearLayout(this);categoriesScroll.addView(categoryRow);target.addView(categoriesScroll);
   for(int j=0;j<categories.length();j++){JSONObject category=categories.optJSONObject(j);if(category==null)continue;TextView tile=text(category.optString("type_name"),14,ink());tile.setGravity(Gravity.CENTER);tile.setPadding(dp(18),0,dp(18),0);tile.setSingleLine(true);tile.setBackground(rounded(light?0x14000000:0x24ffffff,20));CinemaControls.action(tile,category.optString("type_name"));tile.setOnClickListener(v->openFusion(category.optString("type_id")));LinearLayout.LayoutParams tileLp=new LinearLayout.LayoutParams(-2,dp(Ui.TOUCH));tileLp.rightMargin=dp(8);categoryRow.addView(tile,tileLp);}
   {View gap=new View(this);target.addView(gap,new LinearLayout.LayoutParams(1,dp(6)));}
   JSONArray selected=new JSONArray();for(String wanted:new String[]{"每日更新","电影","电视剧"})for(int i=0;i<categories.length();i++){JSONObject c=categories.optJSONObject(i);if(c!=null&&wanted.equals(c.optString("type_name")))selected.put(c);}if(selected.length()==0)for(int i=0;i<Math.min(3,categories.length());i++)selected.put(categories.optJSONObject(i));
   for(int i=0;i<selected.length();i++){JSONObject c=selected.optJSONObject(i);if(c==null)continue;TextView heading=heading(c.optString("type_name")+" ›");heading.setOnClickListener(v->openFusion(c.optString("type_id")));target.addView(heading);LinearLayout shelf=new LinearLayout(this);shelf.setOrientation(1);target.addView(shelf);fusionShelf(shelf,session,c,ticket,i==0);}
  });}catch(Exception e){runOnUiThread(()->{if(ticket!=epoch||isFinishing())return;target.removeAllViews();target.addView(sectionHead("fusion","影视仓片库"));target.addView(text("读取失败："+(e.getMessage()==null?"站点暂未响应":e.getMessage()),12,muted()));if(fusionSession!=null){target.addView(text("当前站点："+fusionSession.site.optString("name"),12,muted()));target.addView(button("切换站点",()->chooseFusionSite()));}target.addView(button("重新读取目录",()->refreshFusion()));target.addView(button("管理接口",()->startActivity(new Intent(this,TvBoxActivity.class))));});}});
 }
 void fusionShelf(LinearLayout target,FusionCatalog.Session s,JSONObject c,int ticket,boolean lead){String category=c.optString("type_id"),key=FusionCatalog.cacheKey(s,category);target.addView(text("正在读取真实条目…",12,muted()));target.addView(Skeleton.row(this,card(),false,4));
  FusionCatalog.IO.execute(()->{if(ticket!=epoch)return;CacheFiles files=CacheFiles.of(this);JSONArray cached=null;String raw=files.readMigrating(this,key);try{if(raw!=null&&!raw.isEmpty())cached=new JSONArray(raw);}catch(Exception ignored){}boolean fresh=cached!=null&&cached.length()>0&&files.fresh(key,System.currentTimeMillis(),AggregateRules.FRESH_MS);
   if(cached!=null&&cached.length()>0){JSONArray shown=cached;runOnUiThread(()->{if(ticket!=epoch||isFinishing())return;target.removeAllViews();if(lead)offerHeroes(shown,"movie",3);shelf(target,shown,"movie",false);});if(fresh)return;}
   try{JSONObject r=FusionCatalog.request(this,s,"category",category,"",1);JSONArray items=FusionCatalog.normalize(s,r.optJSONArray("list"),category);if(items.length()==0)throw new Exception("此分类暂无条目");files.write(key,items.toString());runOnUiThread(()->{if(ticket!=epoch||isFinishing())return;target.removeAllViews();if(lead)offerHeroes(items,"movie",3);shelf(target,items,"movie",false);});}catch(Exception e){runOnUiThread(()->{if(ticket!=epoch||isFinishing())return;Skeleton.clear(target);if(target.getChildCount()==1&&target.getChildAt(0) instanceof TextView){TextView note=(TextView)target.getChildAt(0);note.setText("目录暂未返回 · 点此重试");note.setOnClickListener(v->fusionShelf(target,s,c,ticket,lead));}});}});
 }
 void chooseFusionSite(){if(fusionSession==null)return;JSONArray sites=fusionSession.config.optJSONArray("sites");java.util.ArrayList<JSONObject> candidates=new java.util.ArrayList<>();java.util.ArrayList<String> names=new java.util.ArrayList<>();for(int i=0;sites!=null&&i<sites.length();i++){JSONObject s=sites.optJSONObject(i);if(s==null||s.optInt("type",3)!=3)continue;candidates.add(s);names.add(s.optString("name")+(s.optString("api").equals("csp_AListSh")?" · 小雅样本已验证":" · 待实播验证"));}new AlertDialog.Builder(this).setTitle("影视仓首页来源").setItems(names.toArray(new String[0]),(d,n)->{prefs.edit().putString("fusion.site:"+fusionSession.url,candidates.get(n).optString("key")).apply();home();}).show();}
 void refreshFusion(){if(fusionSession==null){home();return;}String prefix="fusion.catalog.v3:"+fusionSession.url+"|"+fusionSession.site.optString("key")+"|";String homeKey="fusion.home:"+fusionSession.url+"|"+fusionSession.site.optString("key");job(()->{CacheFiles files=CacheFiles.of(this);files.removePrefix(prefix);files.remove(homeKey);runOnUiThread(()->{if(!isFinishing())home();});});}


 void recolor(View view){if(view instanceof TextView){TextView t=(TextView)view;int c=t.getCurrentTextColor();if(map(c)!=c)t.setTextColor(map(c));}Drawable d=view.getBackground();if(d instanceof ColorDrawable){int c=((ColorDrawable)d).getColor();if(map(c)!=c)((ColorDrawable)d).setColor(map(c));}else if(d instanceof GradientDrawable){ColorStateList c=((GradientDrawable)d).getColor();if(c!=null&&map(c.getDefaultColor())!=c.getDefaultColor())((GradientDrawable)d).setColor(map(c.getDefaultColor()));}if(view instanceof ViewGroup)for(int i=0;i<((ViewGroup)view).getChildCount();i++)recolor(((ViewGroup)view).getChildAt(i));}
 @Override protected void onResume(){FollowUp.resumeDownloadNotify(this);keepHome=HomeRules.keepOnResume(homeCanvas,detailPage,body==null?0:body.getChildCount());PlaybackOrientation.releaseHost(this);super.onResume();keepHome=false;resumed=true;if(body!=null)Skeleton.resume(body);refreshSettingsCounts();if(SubtitleSettings.consumeDirty()&&body!=null&&!detailPage&&settingsSummary!=null&&settingsSummary.getParent()==body){SettingsLayout.remember(this);preferences();}Object[] next=AutoNext.consume();if(next!=null){final Object[] n=next;scroll.post(()->{if(isFinishing())return;if(n.length>3&&n[3] instanceof JSONObject){playPicked((String)n[0],(String)n[1],(JSONObject)n[2],(JSONObject)n[3],(JSONArray)n[4]);return;}if(EmbyPlayback.openNext(this,n))return;selectSource((String)n[0],(String)n[1],(JSONObject)n[2],true);});}if(homeCanvas&&prefs.getString("home.source.v1","fty").equals("current")&&fusionSession!=null&&!fusionSession.url.equals(prefs.getString("tvbox.active",fusionSession.url))){fusionSession=null;home();}carousel.removeCallbacks(tick);if(homeCanvas&&heroes.length()>1)carousel.postDelayed(tick,7000);}
 /** 从服务器管理、收藏或下载返回「我的」页时，服务器 / 收藏 / 离线数量变了就按原滚动位置重建本页。 */
 void refreshSettingsCounts(){if(body==null||detailPage||settingsSummary==null||settingsSummary.getParent()!=body)return;String now=SettingsLayout.counts(this);if(SettingsRules.sameCounts(settingsCounts,now))return;SettingsLayout.remember(this);preferences();}
 @Override protected void onPause(){if(heroSwipe!=null)heroSwipe.cancel();resumed=false;carousel.removeCallbacks(tick);if(body!=null)Skeleton.pause(body);super.onPause();}
 @Override public void onDestroy(){if(heroSwipe!=null)heroSwipe.dispose();carousel.removeCallbacksAndMessages(null);super.onDestroy();}
 @Override public void onSaveInstanceState(Bundle b){b.putBoolean("cinema.settings","我的".equals(HomeRules.navAlias(selectedTab))||"设置".equals(selectedTab));if(scroll!=null)b.putInt("home.scrollY",scroll.getScrollY());super.onSaveInstanceState(b);}
}

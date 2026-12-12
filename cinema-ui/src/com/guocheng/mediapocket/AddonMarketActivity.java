package com.guocheng.mediapocket;
import android.app.*;import android.os.*;import android.content.*;import android.net.Uri;import android.webkit.*;import android.view.*;import android.widget.*;
/** Embedded community catalog. Installation links return to the existing confirmation/import dialog.
 * 0.1.311：失败态可点「刷新 / 回插件页」；进度文案不覆盖错误；非法安装链留在本页。 */
public final class AddonMarketActivity extends Activity {
 static final String HOME="https://stremio-addons.net/";WebView web;TextView status;LinearLayout root,errorActions;boolean light,gold,clay,failed;int surface,ink,muted,card,accent;
 @Override public void onCreate(Bundle b){clay=CinemaTheme.clay(this);gold=CinemaTheme.gold(this);light=CinemaTheme.light(this);getTheme().applyStyle(light?android.R.style.Theme_Material_Light_NoActionBar:android.R.style.Theme_Material_NoActionBar,true);super.onCreate(b);
  surface=clay?CinemaTheme.PAPER:gold?CinemaTheme.BG:0xff1c1b21;ink=clay?CinemaTheme.SLATE:gold?CinemaTheme.INK:0xfff5fafb;muted=clay?CinemaTheme.STONE:gold?CinemaTheme.MUTED:0xffafcbd2;card=clay?CinemaTheme.SHEET:gold?CinemaTheme.CARD:0xff27252e;accent=clay?CinemaTheme.CLAY_DEEP:gold?CinemaTheme.GOLD:0xffd0bfff;
  getWindow().setStatusBarColor(surface);getWindow().setNavigationBarColor(surface);CinemaTheme.barIcons(this,light);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(12),0,dp(12),0);root.setBackgroundColor(surface);
  LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);bar.addView(button("‹ 返回",()->onBackPressed()),new LinearLayout.LayoutParams(-2,dp(Ui.TOUCH)));
  TextView title=new TextView(this);title.setText("插件市场");CinemaTheme.section(title,this,Ui.SECTION);title.setTextColor(ink);title.setSingleLine(true);title.setEllipsize(android.text.TextUtils.TruncateAt.END);bar.addView(title,new LinearLayout.LayoutParams(0,-2,1));
  bar.addView(button("首页",()->{failed=false;hideError();web.loadUrl(HOME);}),new LinearLayout.LayoutParams(-2,dp(Ui.TOUCH)));bar.addView(button("刷新",this::reload),new LinearLayout.LayoutParams(-2,dp(Ui.TOUCH)));root.addView(bar);
  status=new TextView(this);status.setTextSize(Ui.CAPTION);status.setTextColor(muted);status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);status.setPadding(dp(4),dp(6),dp(4),dp(6));status.setText("社区市场 · 点击安装后确认添加；列入市场不代表片源已实播验证");root.addView(status);
  errorActions=new LinearLayout(this);errorActions.setGravity(Gravity.CENTER_VERTICAL);errorActions.setVisibility(View.GONE);errorActions.setPadding(0,0,0,dp(6));
  LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(0,dp(Ui.TOUCH),1);ep.rightMargin=dp(Ui.S2);
  errorActions.addView(button("刷新重试",this::reload),ep);errorActions.addView(button("回插件页",this::backToPlugins),new LinearLayout.LayoutParams(0,dp(Ui.TOUCH),1));root.addView(errorActions);
  web=new WebView(this);web.setBackgroundColor(surface);root.addView(web,new LinearLayout.LayoutParams(-1,0,1));setContentView(root);
  WebSettings settings=web.getSettings();settings.setJavaScriptEnabled(true);settings.setDomStorageEnabled(true);settings.setAllowFileAccess(false);settings.setAllowContentAccess(false);settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);settings.setSupportMultipleWindows(false);settings.setUseWideViewPort(true);settings.setLoadWithOverviewMode(true);CookieManager.getInstance().setAcceptThirdPartyCookies(web,false);
  web.setWebViewClient(new WebViewClient(){
   @Override public void onPageStarted(WebView view,String url,android.graphics.Bitmap favicon){failed=false;hideError();status.setTextColor(muted);status.setText("正在读取插件市场…");}
   @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest request){return navigate(request.getUrl().toString());}
   @Override public boolean shouldOverrideUrlLoading(WebView view,String url){return navigate(url);}
   @Override public void onReceivedError(WebView view,WebResourceRequest request,WebResourceError error){if(request!=null&&request.isForMainFrame())fail("市场暂时无法连接 · 可刷新重试，或回插件页手动添加地址");}
   @Override public void onReceivedSslError(WebView view,android.webkit.SslErrorHandler handler,android.net.http.SslError error){handler.cancel();fail("当前页面 TLS 连接失败 · 可刷新重试，或回插件页手动添加地址");}
  });
  web.setWebChromeClient(new WebChromeClient(){@Override public void onProgressChanged(WebView view,int progress){if(failed)return;if(progress<100)status.setText("正在读取插件市场 · "+progress+"%");else status.setText("社区市场 · 选择插件后点安装，回到随影确认添加");}});
  if(b==null||web.restoreState(b)==null)web.loadUrl(HOME);
 }
 void reload(){failed=false;hideError();status.setTextColor(muted);if(web!=null)web.reload();}
 void backToPlugins(){finish();}
 void fail(String message){failed=true;status.setTextColor(accent);status.setText(message);errorActions.setVisibility(View.VISIBLE);}
 void hideError(){if(errorActions!=null)errorActions.setVisibility(View.GONE);}
 int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 Button button(String s,Runnable task){CinemaButton b=new CinemaButton(this,light);b.setText(s);b.setTextColor(ink);b.setMinHeight(dp(Ui.TOUCH));b.setMinimumHeight(dp(Ui.TOUCH));b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(card));b.setPadding(dp(Ui.S2),0,dp(Ui.S2),0);CinemaControls.action(b,s);b.setOnClickListener(v->task.run());return b;}
 boolean navigate(String raw){String url=raw;if(raw!=null&&raw.startsWith("intent:"))try{Intent parsed=Intent.parseUri(raw,Intent.URI_INTENT_SCHEME);if(parsed.getData()!=null)url=parsed.getData().toString();else url=parsed.getStringExtra("browser_fallback_url");}catch(Exception e){fail("无法解析安装链接 · 请改用插件提供的 manifest 地址");return true;}
  String install=MarketInstallRules.manifest(url);if(install!=null){try{Intent in=new Intent(Intent.ACTION_VIEW,Uri.parse(install));in.setClassName(getPackageName(),"com.guocheng.mediapocket.MainActivity");in.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);startActivity(in);finish();return true;}catch(Exception e){fail("无法打开安装确认 · 请回插件页手动添加 manifest 地址");return true;}}
  try{String scheme=Uri.parse(url).getScheme();if("https".equalsIgnoreCase(scheme)||"http".equalsIgnoreCase(scheme))return false;}catch(Exception ignored){}
  fail("此链接不是可安装的插件地址 · 请使用带 manifest.json 的安装链接，或回插件页手动添加");return true;
 }
 @Override public void onBackPressed(){if(web!=null&&web.canGoBack())web.goBack();else super.onBackPressed();}
 @Override public void onSaveInstanceState(Bundle b){web.saveState(b);super.onSaveInstanceState(b);}
 @Override public void onDestroy(){if(web!=null){root.removeView(web);web.stopLoading();web.destroy();}super.onDestroy();}
}

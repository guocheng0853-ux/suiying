package com.guocheng.mediapocket;
import android.app.Activity;import android.content.Intent;import android.os.*;import android.view.*;import android.widget.*;import org.json.*;
/** 0.1.106「离线下载」页：列出下载记录和进度，点已下载的直接播放，长按删除。
 * 0.1.310：主题色进度条、失败态字色、空态回首页、空列表放慢刷新、读屏含动作。 */
public final class DownloadsActivity extends Activity {
 LinearLayout list;TextView empty;Button home;boolean light,gold,clay;final Handler tick=new Handler(Looper.getMainLooper());
 final Runnable refresh=new Runnable(){public void run(){int n=render();tick.postDelayed(this,n==0?3000:1000);}};
 int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 int ink(){return light?(clay?CinemaTheme.SLATE:0xff173740):gold?CinemaTheme.INK:0xfff5fafb;}int muted(){return light?(clay?CinemaTheme.STONE:0xff52757c):gold?CinemaTheme.MUTED:0xffafcbd2;}int surface(){return light?(clay?CinemaTheme.PAPER:0xffedf5f5):gold?CinemaTheme.BG:0xff10343e;}int card(){return light?(clay?CinemaTheme.SHEET:0xffffffff):gold?CinemaTheme.CARD:0xff19434e;}
 int accent(){return gold?CinemaTheme.GOLD:clay?CinemaTheme.CLAY:light?0xff67549c:0xffd0bfff;}
 int fail(){return clay?CinemaTheme.CLAY_DEEP:gold?0xffd9896a:0xffe07070;}
 @Override protected void onCreate(Bundle saved){light=CinemaTheme.light(this);gold=!light&&CinemaTheme.gold(this);clay=light&&CinemaTheme.clay(this);getTheme().applyStyle(light?android.R.style.Theme_Material_Light_NoActionBar:android.R.style.Theme_Material_NoActionBar,true);super.onCreate(saved);
  getWindow().setStatusBarColor(surface());getWindow().setNavigationBarColor(surface());CinemaTheme.barIcons(this,light);
  LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(surface());root.setPadding(dp(16),dp(8),dp(16),0);setContentView(root);
  LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);Button back=new CinemaButton(this,light);back.setText("‹ 返回");back.setTextColor(ink());back.setMinHeight(dp(Ui.TOUCH));back.setMinimumHeight(dp(Ui.TOUCH));back.setBackgroundTintList(android.content.res.ColorStateList.valueOf(card()));CinemaControls.action(back,"返回");back.setOnClickListener(v->finish());header.addView(back,new LinearLayout.LayoutParams(-2,dp(Ui.TOUCH)));TextView title=text("离线下载",18,ink());if(clay||gold)CinemaTheme.section(title,this,20);else title.setTypeface(null,1);title.setPadding(dp(12),0,0,0);header.addView(title,new LinearLayout.LayoutParams(0,-2,1));root.addView(header);
  TextView hint=text("点已下载的直接播放（不用联网），下载中点一下暂停、再点继续，失败的点一下重试，长按删除。文件存在本应用目录里，卸载随影时会一起删除。",12,muted());hint.setPadding(0,dp(6),0,dp(10));root.addView(hint);
  ScrollView scroll=new ScrollView(this);list=new LinearLayout(this);list.setOrientation(1);scroll.addView(list);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  empty=text("还没有下载。\n\n在 Emby 电影或单集详情页点「下载」，或在选集上长按某一集即可下载。磁力和 m3u8 分段流暂不支持。",14,muted());empty.setPadding(0,dp(24),0,0);
  home=new CinemaButton(this,light);home.setText("回首页");home.setAllCaps(false);home.setTextColor(Ui.onFill(accent()));home.setMinHeight(dp(Ui.TOUCH));home.setMinimumHeight(dp(Ui.TOUCH));home.setBackgroundTintList(android.content.res.ColorStateList.valueOf(accent()));CinemaControls.action(home,"回首页");home.setOnClickListener(v->{Intent in=new Intent(this,ScrapedMainActivity.class);in.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);startActivity(in);finish();});LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,dp(Ui.TOUCH));hp.topMargin=dp(Ui.S3);home.setLayoutParams(hp);
}
 @Override protected void onResume(){FollowUp.resumeDownloadNotify(this);super.onResume();OfflineDownloads.resumeStale(this);tick.post(refresh);}
 @Override protected void onPause(){super.onPause();tick.removeCallbacks(refresh);}
 TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(Ui.sp(size));t.setTextColor(color);return t;}
 /** @return 当前下载条数，用于空列表放慢刷新。 */
 int render(){JSONArray all=OfflineDownloads.list(this);
  if(all.length()==0){if(empty.getParent()==null||home.getParent()==null){list.removeAllViews();list.addView(empty);list.addView(home);}return 0;}
  if(list.getChildCount()!=all.length()||empty.getParent()!=null||home.getParent()!=null){list.removeAllViews();for(int i=0;i<all.length();i++)list.addView(row(all.optJSONObject(i)));}
  for(int i=0;i<all.length()&&i<list.getChildCount();i++){JSONObject rec=all.optJSONObject(i);View v=list.getChildAt(i);if(rec==null||!(v instanceof LinearLayout))continue;paint((LinearLayout)v,rec);}
  return all.length();}
 void paint(LinearLayout r,JSONObject rec){Object[] st=OfflineDownloads.describe(this,rec);String status=rec.optString("status");String label=(String)st[0];boolean ready=Boolean.TRUE.equals(st[1]);
  TextView line=(TextView)r.getChildAt(1);line.setText(label);line.setTextColor("failed".equals(status)?fail():muted());
  FrameLayout barHost=(FrameLayout)r.getChildAt(2);View fill=barHost.getChildAt(0);float frac=frac(rec);boolean showBar="running".equals(status)||"queued".equals(status)||"paused".equals(status);if(showBar&&frac<=0)frac=0.02f;
  barHost.setVisibility(showBar?View.VISIBLE:View.GONE);
  if(showBar){fill.setBackgroundColor("paused".equals(status)?muted():accent());final float f=frac;barHost.post(()->{int w=barHost.getWidth();if(w<=0)return;FrameLayout.LayoutParams fp=(FrameLayout.LayoutParams)fill.getLayoutParams();fp.width=Math.max(dp(2),Math.round(w*f));fill.setLayoutParams(fp);});}
  // OfflineRules.state 已含「点一下… / 长按删除」，这里只补片名，避免 TalkBack 重复。
  String talk=rec.optString("name","离线影片")+"，"+label;if(ready)talk+="，点按播放";CinemaControls.group(r,talk);r.setTag(OfflineDownloads.key(rec));}
 float frac(JSONObject rec){long done=rec.optLong("done"),total=rec.optLong("total");long[] live=OfflineDownloads.live(this,OfflineDownloads.key(rec));if(live!=null){done=live[0];if(live[1]>0)total=live[1];}if(total<=0)return 0f;return Math.max(0f,Math.min(1f,done/(float)total));}
 View row(JSONObject rec){LinearLayout r=new LinearLayout(this);r.setOrientation(1);r.setPadding(dp(14),dp(12),dp(14),dp(12));android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();bg.setColor(card());bg.setCornerRadius(dp(Ui.radius(12)));r.setBackground(bg);r.setFocusable(true);r.setClickable(true);
  TextView name=text(rec==null?"":rec.optString("name","离线影片"),15,ink());name.setMaxLines(2);r.addView(name);TextView line=text("",12,muted());line.setPadding(0,dp(4),0,dp(6));r.addView(line);
  FrameLayout barHost=new FrameLayout(this);barHost.setBackgroundColor(0x33000000);View fill=new View(this);fill.setBackgroundColor(accent());barHost.addView(fill,new FrameLayout.LayoutParams(dp(2),-1,Gravity.LEFT|Gravity.FILL_VERTICAL));r.addView(barHost,new LinearLayout.LayoutParams(-1,dp(3)));
  r.setOnClickListener(v->{JSONObject now=rec==null?null:OfflineDownloads.find(this,OfflineDownloads.key(rec));if(now==null)return;Object[] st=OfflineDownloads.describe(this,now);String status=now.optString("status");if(Boolean.TRUE.equals(st[1]))OfflineDownloads.play(this,now);else if("running".equals(status)||"queued".equals(status)){OfflineDownloads.pause(this,now);render();}else if("paused".equals(status)||"failed".equals(status)){OfflineDownloads.resume(this,now);render();}else Toast.makeText(this,"还没下载完",Toast.LENGTH_SHORT).show();});
  r.setOnLongClickListener(v->{JSONObject cur=rec==null?null:OfflineDownloads.find(this,OfflineDownloads.key(rec));if(cur==null)return true;final JSONObject rec2=cur;new CinemaDialog(this).setTitle("删除下载？").setMessage(rec2.optString("name")+"\n\n正在下载的会取消，已下载的文件会删除；观看进度保留。").setPositiveButton("删除",(d,w)->{OfflineDownloads.remove(this,rec2);list.removeAllViews();render();}).setNegativeButton("取消",null).show();return true;});
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(8);r.setLayoutParams(p);if(rec!=null)paint(r,rec);return r;}
}

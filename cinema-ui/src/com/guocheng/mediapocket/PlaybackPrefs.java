package com.guocheng.mediapocket;
import android.app.*;import android.content.*;import android.os.*;import java.util.*;
/** 详情页设置的音轨/字幕偏好。音轨在开播后匹配；字幕偏好交给 TrackSelection（简体优先于繁体，关闭则不自动加载）。 */
public final class PlaybackPrefs {
 static final String[] AUDIO={"auto","zh","yue","en"},AUDIO_LABELS={"自动（片源默认）","国语 / 普通话","粤语","英语"};
 static final String[] SUBS={"zho","hant","eng","off"},SUB_LABELS={"简体优先","繁体优先","英文优先","关闭（不自动加载）"};
 static String audio(SharedPreferences p){return p.getString("pref.audio","auto");}
 static String subtitle(SharedPreferences p){return SubtitlePrefs.language(p.getBoolean("pref.subtitleOff",false),p.getString("subtitleLanguage","zho"));}
 static void setSubtitle(SharedPreferences p,String v){SharedPreferences.Editor e=p.edit().putBoolean("pref.subtitleOff",v.equals("off"));if(!v.equals("off"))e.putString("subtitleLanguage",v);e.apply();}
 static boolean subtitlesOff(SharedPreferences p){return p.getBoolean("pref.subtitleOff",false);}
 static int index(String[] values,String v){return com.guocheng.mediapocket.playbackpick.PlaybackPickRules.index(values,v);}
 /** 纯规则：按偏好挑选音轨 id；无偏好、无匹配或已在匹配轨上时返回 -1。 */
 static int pick(String[] names,int[] ids,int current,String pref){return com.guocheng.mediapocket.playbackpick.PlaybackPickRules.pick(names,ids,current,pref);}
 static boolean matches(String n,String pref){return com.guocheng.mediapocket.playbackmatch.PlaybackMatchRules.matches(n,pref);}
 static boolean has(String n,String code){return com.guocheng.mediapocket.playbackmatch.PlaybackMatchRules.has(n,code);}
 /** 由 PlayerSession.start 钩子调用：每秒检查一次，最多 40 秒，拿到音轨后按偏好切换一次。 */
 public static boolean skipSavedSubtitle(Object session){Object owner=OnlineSubtitleSearch.field(session,"a");if(!(owner instanceof Activity))return false;Activity a=(Activity)owner;SharedPreferences p=a.getSharedPreferences("data",0);Object id=OnlineSubtitleSearch.field(a,"id");String watch=id==null?"":id.toString();return subtitlesOff(p)||p.getBoolean("subtitleDisabled:"+watch,false)||TrackSelection.hasSubtitle(TrackSelection.stream(a));}
 static void attach(Activity a){String pref=audio(a.getSharedPreferences("data",0));if(pref.equals("auto")||TrackSelection.hasAudio(TrackSelection.stream(a)))return;Handler h=new Handler(Looper.getMainLooper());Object first=OnlineSubtitleSearch.field(a,"video");h.postDelayed(new Runnable(){int tries;public void run(){if(a.isFinishing()||tries++>40)return;try{Object video=OnlineSubtitleSearch.field(a,"video");if(video!=null&&video!=first)return;Object t=video==null?null:OnlineSubtitleSearch.call(video,"audioTracks",new Class<?>[0]);if(t instanceof Object[]&&((Object[])t).length>1){Object[] tracks=(Object[])t;String[] names=new String[tracks.length];int[] ids=new int[tracks.length];for(int i=0;i<tracks.length;i++){Object id=OnlineSubtitleSearch.field(tracks[i],"id"),name=OnlineSubtitleSearch.field(tracks[i],"name");ids[i]=id instanceof Integer?(Integer)id:-1;names[i]=name==null?"":name.toString();}Object cur=null;try{Object player=OnlineSubtitleSearch.field(video,"player");cur=player==null?null:OnlineSubtitleSearch.call(player,"getAudioTrack",new Class<?>[0]);}catch(Exception ignored){}int target=pick(names,ids,cur instanceof Integer?(Integer)cur:-2,pref);if(target>=0){OnlineSubtitleSearch.call(video,"audio",new Class<?>[]{int.class},target);try{OnlineSubtitleSearch.call(a,"showHud",new Class<?>[]{String.class},"已按偏好切换音轨");}catch(Exception ignored){}}return;}}catch(Exception e){return;}h.postDelayed(this,1000);}},1500);}
 /** 倍速：与原播放器速度菜单共用 playbackSpeed 键（开播时由 PlayerSession 自动套用）。 */
 static final float[] SPEEDS={0.5f,0.75f,1f,1.25f,1.5f,2f};
 static float normalizeSpeed(float v){return com.guocheng.mediapocket.playbackspeed.PlaybackSpeedRules.normalizeSpeed(v);}
 static float nextSpeed(float v){return com.guocheng.mediapocket.playbackspeed.PlaybackSpeedRules.nextSpeed(v);}
 /** 右侧竖条：最上最快、最下最慢。y 从条顶算起，落在哪一格就是哪一档。无效坐标返回 -1。 */
 static int indexFromTrack(float y,float height){return com.guocheng.mediapocket.playbackspeed.PlaybackSpeedRules.indexFromTrack(y,height);}
 static float speedFromTrack(float y,float height){return com.guocheng.mediapocket.playbackspeed.PlaybackSpeedRules.speedFromTrack(y,height);}
 static String speedLabel(float v){return com.guocheng.mediapocket.playbackspeed.PlaybackSpeedRules.speedLabel(v);}
 /** 记住的倍速按 0.1–8.0 原样保存，不再吸回旧的六档。非法值回到 1。 */
 static float clampRate(float v){return com.guocheng.mediapocket.playbackspeed.PlaybackSpeedRules.clampRate(v);}
 static float speed(SharedPreferences p){return clampRate(p.getFloat("playbackSpeed",1f));}
 static void setSpeed(SharedPreferences p,float v){p.edit().putFloat("playbackSpeed",clampRate(v)).apply();}
 /** 长按加速的基准倍率。默认 2，可选 1.5 / 2 / 2.5 / 3，不写入 playbackSpeed。 */
 static final float[] HOLD_RATES={1.5f,2f,2.5f,3f};
 static float holdRate(SharedPreferences p){return clampRate(p.getFloat("pref.holdRate",2f));}
 static void setHoldRate(SharedPreferences p,float v){p.edit().putFloat("pref.holdRate",clampRate(v)).apply();}
 static String holdLabel(float v){return com.guocheng.mediapocket.playbackpick.PlaybackPickRules.holdLabel(v);}
 /** 双击中间播放/暂停。默认关，左右快进快退不受这个开关影响。 */
 static boolean doubleTapCenter(SharedPreferences p){return p.getBoolean("pref.doubleTapCenter",false);}
 static boolean statusTime(SharedPreferences p){return p.getBoolean("pref.statusTime",true);}
 static boolean statusNet(SharedPreferences p){return p.getBoolean("pref.statusNet",true);}
 static boolean statusBattery(SharedPreferences p){return p.getBoolean("pref.statusBattery",true);}
 static boolean autoNext(SharedPreferences p){return p.getBoolean("pref.autoNext",true);}
 static int autoNextLead(SharedPreferences p){return AutoNextRules.lead(p.getInt("pref.autoNextLead",AutoNextRules.DEFAULT_LEAD));}
 static boolean rememberAspect(SharedPreferences p){return p.getBoolean("pref.rememberAspect",true);}
 static boolean rememberBrightness(SharedPreferences p){return p.getBoolean("pref.rememberBrightness",false);}
 static boolean forceHighRefresh(SharedPreferences p){return p.getBoolean("pref.forceHighRefresh",false);}
 static boolean showBufferSpeed(SharedPreferences p){return p.getBoolean("pref.showBufferSpeed",false);}
 static int seekSeconds(SharedPreferences p){return PlayerSwitchRules.seekSeconds(p.getInt("pref.seekSeconds",15));}
 static int seekMs(SharedPreferences p){return PlayerSwitchRules.seekMs(seekSeconds(p));}
}

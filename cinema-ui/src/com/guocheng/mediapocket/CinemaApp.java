package com.guocheng.mediapocket;
import android.app.Application;
/** Starts the title font on a background thread before the first activity draws. */
public final class CinemaApp extends Application {
 @Override public void onCreate(){super.onCreate();
  // 0.1.319k：首页/详情页 Emby 同域请求 319b 起改 keep-alive 复用连接，但 JVM 默认每个 host 连接池
  // 上限是 5，并发超过 5 个的请求会新建 TCP/TLS 连接。调到 8 让同域 Emby 请求尽量复用池内连接，省握手。
  System.setProperty("http.maxConnections","8");
  SubtitleVlc.app=getApplicationContext();CinemaTheme.warm(this);
  // 0.1.319：解码会话的一次性清理挪到后台。原先在主线程首次 getSharedPreferences("data") 会同步
  // 解析整份 XML（含 pos:/dur: 续播记录），挡在首个 Activity 首帧之前；这里只是升级后的兜底回退，
  // 写回用 apply() 本身也是异步的，改到后台不影响播放链路读取 decodeMode。
  Thread init=new Thread(()->{
   // 0.1.155：以前手动切的「软解」会一直沿用到之后每次播放；升级后回到自动（硬解优先），之后手动切换只对当次有效
   try{android.content.SharedPreferences p=getSharedPreferences("data",0);String[] unwind=PlaybackEndRules.unwindDecodeSession(p.getBoolean("decodeSession.open",false),p.getString("decodeSession.prevMode",""),p.getString("decodeSession.prevTier",""));String mode=unwind!=null?(unwind[0].isEmpty()?"auto":unwind[0]):p.getString("decodeMode","auto");android.content.SharedPreferences.Editor e=p.edit();boolean dirty=false;if(unwind!=null){if(unwind[0].isEmpty())e.remove("decodeMode");else e.putString("decodeMode",unwind[0]);if(unwind[1].isEmpty())e.remove("decodeTier");else e.putString("decodeTier",unwind[1]);e.remove("decodeSession.open").remove("decodeSession.prevMode").remove("decodeSession.prevTier");dirty=true;}if(PlaybackEndRules.resetLegacyDecode(mode,p.getBoolean("decodeSession.v1",false))){e.putString("decodeMode","auto").remove("decodeTier");dirty=true;}if(!p.getBoolean("decodeSession.v1",false)){e.putBoolean("decodeSession.v1",true);dirty=true;}if(dirty)e.apply();}catch(RuntimeException ignored){}
  },"cinema-app-init");
  init.setDaemon(true);init.setPriority(Thread.NORM_PRIORITY-1);init.start();
 }
}

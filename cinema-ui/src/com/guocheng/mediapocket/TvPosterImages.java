package com.guocheng.mediapocket;
import android.content.Context;import android.widget.ImageView;import android.graphics.*;import android.os.*;import android.util.*;
import java.io.*;import java.net.*;import java.security.*;import java.lang.ref.WeakReference;import java.util.*;import java.util.concurrent.*;
final class TvPosterImages {
 /**
  * 0.1.317：聚合首页货架会瞬间丢进大量任务。有界队列 + Abort → 继续观看被拒一直灰；
  * DiscardOldest → 还在排队的继续观看又被货架挤掉。无界队列 + 6 线程，封面按提交顺序消化。
  * 继续观看另走 CONTINUE 池，不被货架任务堵在队列尾。
  */
 static final ExecutorService IO=new ThreadPoolExecutor(6,6,30L,TimeUnit.SECONDS,new LinkedBlockingQueue<Runnable>());
 static final ExecutorService CONTINUE=new ThreadPoolExecutor(3,3,30L,TimeUnit.SECONDS,new LinkedBlockingQueue<Runnable>());
 static final int TAG_CONTINUE_ARTS=0x20eb4171,TAG_CONTINUE_W=0x20eb4172;
 static final Handler MAIN=new Handler(Looper.getMainLooper());
 static final LruCache<String,Bitmap> MEMORY=new LruCache<String,Bitmap>(PosterSample.cacheBytes(Runtime.getRuntime().maxMemory())){protected int sizeOf(String k,Bitmap v){return v.getByteCount();}};
 static final Map<String,List<WeakReference<ImageView>>> PENDING=new HashMap<>();
 static final ConcurrentLinkedDeque<String> REPORT=new ConcurrentLinkedDeque<>();
 static volatile String lastStatus="尚未加载封面图片";
 /** v5：清掉历史错 item 海报缓存。 */
 static File directory(Context c){return new File(c.getCacheDir(),"tv-posters-v5");}
 static boolean valid(byte[] b){BitmapFactory.Options p=new BitmapFactory.Options();p.inJustDecodeBounds=true;BitmapFactory.decodeByteArray(b,0,b.length,p);return p.outWidth>0&&p.outHeight>0;}
/** 校验 Emby 图片是否为占位图（过小尺寸通常为占位/错图）。 */
static boolean validEmby(byte[] b, String url){
  if(!PosterAuthRules.embyImage(url)) return valid(b);
  BitmapFactory.Options p=new BitmapFactory.Options();p.inJustDecodeBounds=true;BitmapFactory.decodeByteArray(b,0,b.length,p);
  // Emby 占位图通常很小（如 100x100、200x300），真实海报至少 300px 宽。
  // 0.1.319：原来末尾又调 valid(b) 把整段字节重新解析一遍，这里已经拿到尺寸，直接判即可。
  // 0.1.319h：门槛从 300 降到 200——继续观看 / 媒体库小卡片场景下，服务器端裁剪
  // 后 <300px 的合法海报会被误判为占位图丢弃，整卡回灰；降到 200 仍能有效拦截
  // 100x100 默认占位，同时放过 200x300 级别的真实小海报。
  return p.outWidth>=200 && p.outHeight>=200;
}
 static final java.util.Map<ImageView,String[][]> FALLBACK=new java.util.WeakHashMap<>();
 /** 海报：按目标宽抽样，RGB_565。大图和带透明通道的标志仍走 {@link #load}。 */
 static void loadPoster(Context c,ImageView view,String raw,int width){load(c,view,raw,width,true);}
 static void loadPoster(Context c,ImageView view,String raw,String fallback,int width){load(c,view,raw,fallback,width,true);}
 /** 先加载 raw，失败时按顺序换 fallbacks 里的备用图。raw 为空时直接从第一个非空备用开始。 */
 static void loadPoster(Context c,ImageView view,String raw,String[] fallbacks,int width){load(c,view,raw,fallbacks,width,true);}
 /** 继续观看：独立线程池，避免被聚合货架堵在队列尾。 */
 static void loadContinuePoster(Context c,ImageView view,String raw,String[] fallbacks,int width){
  if(fallbacks!=null&&fallbacks.length>0)view.setTag(TAG_CONTINUE_ARTS,prepend(raw,fallbacks));else if(raw!=null&&!raw.isEmpty())view.setTag(TAG_CONTINUE_ARTS,new String[]{raw});
  view.setTag(TAG_CONTINUE_W,Integer.valueOf(Math.max(1,width)));
  chain(c,view,raw,fallbacks,width,true,CONTINUE);}
 static void reloadContinueIfBlank(ImageView view){
  if(view==null||view.getDrawable()!=null)return;Object arts=view.getTag(TAG_CONTINUE_ARTS),w=view.getTag(TAG_CONTINUE_W);
  if(!(arts instanceof String[])||((String[])arts).length==0)return;int width=w instanceof Integer?(Integer)w:320;String[] all=(String[])arts;
  if(all.length>1){String[] rest=new String[all.length-1];System.arraycopy(all,1,rest,0,rest.length);chain(view.getContext(),view,all[0],rest,width,true,CONTINUE);}
  else chain(view.getContext(),view,all[0],null,width,true,CONTINUE);}
 static String[] prepend(String raw,String[] fallbacks){java.util.ArrayList<String> out=new java.util.ArrayList<>();if(raw!=null&&!raw.trim().isEmpty())out.add(raw.trim());for(String f:fallbacks){if(f==null||f.trim().isEmpty()||out.contains(f.trim()))continue;out.add(f.trim());}return out.toArray(new String[0]);}
 /** 先加载 raw，失败时自动换 fallback。raw 为空时直接加载 fallback，并清掉上一条目留下的备用图。 */
 static void load(Context c,ImageView view,String raw,String fallback,int width){load(c,view,raw,fallback,width,false);}
 static void load(Context c,ImageView view,String raw,String fallback,int width,boolean poster){chain(c,view,raw,fallback==null||fallback.trim().isEmpty()||fallback.equals(raw)?null:new String[]{fallback},width,poster,IO);}
 static void load(Context c,ImageView view,String raw,String[] fallbacks,int width){load(c,view,raw,fallbacks,width,false);}
 static void load(Context c,ImageView view,String raw,String[] fallbacks,int width,boolean poster){chain(c,view,raw,fallbacks,width,poster,IO);}
 static void load(Context c,ImageView view,String raw,int width){chain(c,view,raw,null,width,false,IO);}
 static void load(Context c,ImageView view,String raw,int width,boolean poster){chain(c,view,raw,null,width,poster,IO);}
 private static void chain(Context c,ImageView view,String raw,String[] fallbacks,int width,boolean poster){chain(c,view,raw,fallbacks,width,poster,IO);}
 private static void chain(Context c,ImageView view,String raw,String[] fallbacks,int width,boolean poster,ExecutorService pool){
  synchronized(FALLBACK){FALLBACK.remove(view);}
  String first=raw;
  if(first==null||first.trim().isEmpty()){first=null;for(String f:fallbacks==null?new String[0]:fallbacks){if(f!=null&&!f.trim().isEmpty()){first=f.trim();break;}}if(first==null){view.setTag(null);record("","封面地址为空");return;}}
  String[] rest=null;
  if(fallbacks!=null&&fallbacks.length>0){java.util.ArrayList<String> keep=new java.util.ArrayList<>();for(String f:fallbacks){if(f==null||f.trim().isEmpty()||f.trim().equals(first==null?"":first.trim()))continue;keep.add(f.trim());}if(!keep.isEmpty())rest=keep.toArray(new String[0]);}
  if(rest!=null&&rest.length>0)synchronized(FALLBACK){FALLBACK.put(view,new String[][]{{first==null?"":first,String.valueOf(width),poster?"1":"0"},rest});}
  start(c,view,first==null?"":first,width,poster,pool);}
 static void start(Context c,ImageView view,String raw,int width,boolean poster){start(c,view,raw,width,poster,IO);}
 static void start(Context c,ImageView view,String raw,int width,boolean poster,ExecutorService pool){
  if(raw==null||raw.trim().isEmpty()){view.setTag(null);record("","封面地址为空");return;}
  final boolean hero=view.getParent() instanceof FadeFrame;
  final Context app=c.getApplicationContext();final int target=Math.max(1,width);final String tag="tvposter:"+hash(raw)+":"+target+":"+(poster?"565":"8888")+(hero?":hero":"");
  view.setTag(tag);Bitmap memory=MEMORY.get(tag);if(memory!=null&&!memory.isRecycled()){view.setImageBitmap(memory);return;}
  synchronized(PENDING){List<WeakReference<ImageView>> group=PENDING.get(tag);if(group!=null){group.add(new WeakReference<>(view));return;}group=new ArrayList<>();group.add(new WeakReference<>(view));PENDING.put(tag,group);}
  final ExecutorService exec=pool==null?IO:pool;
  try{exec.execute(()->{
   Bitmap result=null;String status="加载失败";
   try{
    byte[] bytes=CoverFiles.obtain(new File(directory(app),hash(raw)+".img"),()->fetch(app,raw),TvPosterImages::valid);
    BitmapFactory.Options bounds=new BitmapFactory.Options();bounds.inJustDecodeBounds=true;BitmapFactory.decodeByteArray(bytes,0,bytes.length,bounds);
    BitmapFactory.Options options=new BitmapFactory.Options();options.inSampleSize=PosterSample.sampleSize(bounds.outWidth,target);options.inPreferredConfig=poster?Bitmap.Config.RGB_565:Bitmap.Config.ARGB_8888;
    if(bounds.outWidth>target&&options.inSampleSize>0){options.inScaled=true;options.inDensity=bounds.outWidth;options.inTargetDensity=target*options.inSampleSize;}
    result=BitmapFactory.decodeByteArray(bytes,0,bytes.length,options);if(result==null)throw new IOException("图片解码失败");
    if(result.getWidth()>target+1){int h=Math.max(1,Math.round(result.getHeight()*(target/(float)result.getWidth())));Bitmap scaled=Bitmap.createScaledBitmap(result,target,h,true);if(scaled!=result){result.recycle();result=scaled;}}
    if(hero)result=HeroPromo.trim(result);
    MEMORY.put(tag,result);status="加载成功";trimSoon(directory(app));
   }catch(Exception e){status=reason(e);}
   record(raw,status);complete(tag,result,status);
  });}catch(RejectedExecutionException e){record(raw,"图片队列已满，稍后重试");synchronized(PENDING){PENDING.remove(tag);}MAIN.postDelayed(()->{if(tag.equals(view.getTag()))start(c,view,raw,width,poster,exec);},400);}
 }
 static byte[] fetch(Context app,String raw)throws Exception{
  TvPosterRules.Picture p=TvPosterRules.parse(raw);
  if(p.url.startsWith("data:image/")){int comma=p.url.indexOf(',');if(comma<0||p.url.length()>3*1024*1024)throw new IOException("内嵌图片格式不支持");return android.util.Base64.decode(p.url.substring(comma+1),android.util.Base64.DEFAULT);}
  // 0.1.319j：整体预算从 16s 降到 10s。首页弱网下 16s 内不出图，用户早该看到占位；
  // TvPosterHttp.download 内部单次 connect/read 已被压到 min(8000,budget)，10s 预算仍给单请求留足 8s。
  long until=System.nanoTime()+10000000000L;Exception failure=null;boolean reauthed=false;
  for(TvPosterRules.Picture candidate:TvPosterRules.candidates(p)){
   int remaining=(int)((until-System.nanoTime())/1000000L);if(remaining<=0)break;
   // 无 api_key 的 Emby 图会 200 错剧；先补已存 token，绝不匿名下载
   if(PosterAuthRules.needsToken(candidate.url)&&app!=null){
    String keyed=EmbyPosterAuth.ensureKey(app,candidate.url);
    if(keyed.isEmpty()){failure=new IOException("Emby 封面缺少登录令牌");record(candidate.url,"缺令牌");continue;}
    candidate=new TvPosterRules.Picture(keyed,candidate.headers);
   }
  TvPosterRules.Picture req=withEmbyTokenHeader(candidate);
  try{byte[] bytes=TvPosterHttp.download(req,remaining);if(!validEmby(bytes,candidate.url))throw new IOException("返回内容不是图片");record(candidate.url,"下载成功");return bytes;}
  catch(Exception e){failure=e;record(candidate.url,reason(e));
   // 坏 api_key → 401；重新登录换 key（绝不能匿名去 key）
   if(!reauthed&&PosterAuthRules.unauthorized(e.getMessage())&&PosterAuthRules.embyImage(candidate.url)&&app!=null){
    reauthed=true;String next=EmbyPosterAuth.rekey(app,candidate.url);
    if(!next.isEmpty()&&!next.equals(candidate.url)){
     remaining=(int)((until-System.nanoTime())/1000000L);if(remaining<=0)break;
     try{TvPosterRules.Picture renewed=withEmbyTokenHeader(new TvPosterRules.Picture(next,candidate.headers));byte[] bytes=TvPosterHttp.download(renewed,remaining);if(!validEmby(bytes,next))throw new IOException("返回内容不是图片");record(next,"换令牌下载成功");return bytes;}
     catch(Exception e2){failure=e2;record(next,reason(e2));}
    }
   }
  }
  }
  throw failure==null?new SocketTimeoutException("封面读取超时"):failure;
 }
 static TvPosterRules.Picture withEmbyTokenHeader(TvPosterRules.Picture p){
  if(p==null)return p;String key=PosterAuthRules.apiKey(p.url);if(key.isEmpty()||!PosterAuthRules.embyImage(p.url))return p;
  java.util.LinkedHashMap<String,String> h=new java.util.LinkedHashMap<>(p.headers);if(!h.containsKey("X-Emby-Token"))h.put("X-Emby-Token",key);return new TvPosterRules.Picture(p.url,h);
 }
 static void complete(String tag,Bitmap bitmap,String status){
  final List<WeakReference<ImageView>> targets;synchronized(PENDING){targets=PENDING.remove(tag);}
  if(targets==null)return;MAIN.post(()->{for(WeakReference<ImageView> ref:targets){ImageView v=ref.get();if(v!=null&&tag.equals(v.getTag())){
    // 0.1.123：第一次出图时淡入；加载失败且登记了备用图时改加载备用图（例如剧集截图失败 → 剧集海报）
    if(bitmap!=null){boolean fade=v.getDrawable()==null;v.setImageBitmap(bitmap);if(fade){v.setAlpha(0f);v.animate().alpha(1f).setDuration(220).start();}}
    else{String[][] fb;synchronized(FALLBACK){fb=FALLBACK.remove(v);}
     if(fb!=null&&fb.length>1&&fb[1].length>0&&!fb[1][0].isEmpty()){String next=fb[1][0];String[] remain=new String[fb[1].length-1];System.arraycopy(fb[1],1,remain,0,remain.length);
      try{chain(v.getContext(),v,next,remain,Integer.parseInt(fb[0][1]),"1".equals(fb[0][2]),
            v.getTag(TAG_CONTINUE_W)!=null?CONTINUE:IO);}catch(Exception ignored){v.setContentDescription(status);}}
     else v.setContentDescription(status);}}}});
 }
 static String reason(Exception e){String kind=e instanceof SocketTimeoutException?"timeout":e instanceof UnknownHostException?"dns":e instanceof javax.net.ssl.SSLException?"ssl":"other";return com.guocheng.mediapocket.posterreason.PosterReasonRules.reason(kind,e.getMessage(),e.getClass().getSimpleName());}
 static void record(String raw,String result){String host=raw.isEmpty()?"目录数据":"内嵌图片";try{String url=TvPosterRules.parse(raw).url;if(!url.isEmpty()&&!url.startsWith("data:"))host=new URI(url).getHost();}catch(Exception ignored){}lastStatus=String.valueOf(host)+"："+result;REPORT.remove(lastStatus);REPORT.addFirst(lastStatus);while(REPORT.size()>20)REPORT.pollLast();}
 static String diagnostic(){StringBuilder text=new StringBuilder();for(String line:REPORT)text.append(line).append('\n');return text.length()==0?lastStatus:text.toString();}
 static void clearDisk(Context c){MEMORY.evictAll();File[] files=directory(c).listFiles((d,n)->n.endsWith(".img"));if(files!=null)for(File f:files)f.delete();}
 static long diskSize(Context c){long size=0;File[] files=directory(c).listFiles((d,n)->n.endsWith(".img"));if(files!=null)for(File f:files)size+=f.length();return size;}
 static byte[] read(InputStream stream,int limit)throws Exception{return CoverFiles.read(stream,limit);}
 static String hash(String s){return com.guocheng.mediapocket.sha256hex.Sha256HexRules.hex(s);}
 /**
  * 0.1.182：清理磁盘缓存最多每 {@link PosterSample#TRIM_GAP_MS} 做一次。原来每加载一张图（包括命中磁盘缓存的）都要把缓存目录
  * 列一遍、对最多 800 个文件逐个取大小；首页一屏几十张海报就是几万次文件状态查询，全压在 4 个图片线程上，拖慢后面的海报。
  */
 static final long LOADED_AT=System.nanoTime();static final java.util.concurrent.atomic.AtomicLong NEXT_TRIM=new java.util.concurrent.atomic.AtomicLong(0);
 static void trimSoon(File dir){long now=(System.nanoTime()-LOADED_AT)/1000000L,next=NEXT_TRIM.get();if(!PosterSample.trimDue(now,next)||!NEXT_TRIM.compareAndSet(next,now+PosterSample.TRIM_GAP_MS))return;trim(dir);}
 static void trim(File dir){File[] files=dir.listFiles((d,n)->n.endsWith(".img"));if(files==null)return;long total=0;for(File f:files)total+=f.length();if(total<=128L*1024*1024&&files.length<=800)return;Arrays.sort(files,Comparator.comparingLong(File::lastModified));for(File f:files){long size=f.length();if(f.delete())total-=size;if(total<=96L*1024*1024)break;}}
}

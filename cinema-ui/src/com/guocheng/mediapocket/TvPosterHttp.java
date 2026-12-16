package com.guocheng.mediapocket;
import java.io.*;import java.net.*;import java.util.*;
final class TvPosterHttp {
 static byte[] download(TvPosterRules.Picture p)throws Exception{return download(p,12000);}
 static byte[] download(TvPosterRules.Picture p,int budget)throws Exception{
  long until=System.nanoTime()+Math.max(1,budget)*1000000L;
  HttpURLConnection c=(HttpURLConnection)new URL(p.url).openConnection();
  // 自动重定向可能把自定义鉴权头转发给其他站点。
  if(!PosterAuthRules.apiKey(p.url).isEmpty())c.setInstanceFollowRedirects(false);
  for(String name:p.headers.keySet())if("X-Emby-Token".equalsIgnoreCase(name))c.setInstanceFollowRedirects(false);
  c.setConnectTimeout(Math.max(1,Math.min(8000,budget)));c.setReadTimeout(Math.max(1,Math.min(8000,budget)));
  for(Map.Entry<String,String> h:p.headers.entrySet())c.setRequestProperty(h.getKey(),h.getValue());
  // 0.1.319：正文读完就把连接还给 keep-alive 池。首页几十张海报同域，原来每张都 disconnect()，
  // 等于每张重做一次 TCP/TLS 握手；只有失败 / 超时 / 图片过大时才主动断开坏连接。
  boolean ok=false;
  try{int code=c.getResponseCode();if(code!=200)throw new IOException("HTTP "+code);
   try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){
    byte[] b=new byte[16384];int n;
    while(true){long remaining=(until-System.nanoTime())/1000000L;if(remaining<=0)throw new SocketTimeoutException("封面读取超时");c.setReadTimeout((int)Math.max(1,Math.min(4000,remaining)));n=in.read(b);if(n==-1)break;if(out.size()+n>16*1024*1024)throw new IOException("图片过大");out.write(b,0,n);}
    ok=true;return out.toByteArray();
   }
  }finally{if(!ok)c.disconnect();}
 }
}

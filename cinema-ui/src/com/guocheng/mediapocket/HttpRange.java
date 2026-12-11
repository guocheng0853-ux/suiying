package com.guocheng.mediapocket;
/**
 * 服务器没按 Range 回答时，要跳过多少、还能读多少。不依赖 Android，便于测试。
 * requested / contentLength / documentSize 未知时用 UNSET（-1）。
 * 可移植子集在 {@link com.guocheng.mediapocket.httprange.HttpRangeRules}。
 */
final class HttpRange {
 static final long UNSET=com.guocheng.mediapocket.httprange.HttpRangeRules.UNSET;
 static final long MAX_SKIP=com.guocheng.mediapocket.httprange.HttpRangeRules.MAX_SKIP;
 static boolean rejectIgnoredRange(long skip,boolean userSeek){return com.guocheng.mediapocket.httprange.HttpRangeRules.rejectIgnoredRange(skip,userSeek);}
 static final int SKIP_ERROR=com.guocheng.mediapocket.httprange.HttpRangeRules.SKIP_ERROR;
 static final String SKIP_MESSAGE=com.guocheng.mediapocket.httprange.HttpRangeRules.SKIP_MESSAGE;
 static final class SeekCap {
  static final int REASON_SEEK=com.guocheng.mediapocket.httprange.HttpRangeRules.REASON_SEEK,REASON_SEEK_ADJUSTMENT=com.guocheng.mediapocket.httprange.HttpRangeRules.REASON_SEEK_ADJUSTMENT;
  static final long TIMEOUT_MS=com.guocheng.mediapocket.httprange.HttpRangeRules.TIMEOUT_MS;
  static final long PROBE_SKIP=com.guocheng.mediapocket.httprange.HttpRangeRules.PROBE_SKIP;
  long[] state=com.guocheng.mediapocket.httprange.HttpRangeRules.emptySeek();
  void arm(long targetMs){arm(targetMs,System.currentTimeMillis());}
  void arm(long targetMs,long nowMs){state=com.guocheng.mediapocket.httprange.HttpRangeRules.seekArm(state,targetMs,nowMs);}
  void disarm(){state=com.guocheng.mediapocket.httprange.HttpRangeRules.seekDisarm(state);}
  void landed(long positionMs){state=com.guocheng.mediapocket.httprange.HttpRangeRules.seekLanded(state,positionMs);}
  void discontinuity(int reason,long positionMs,boolean ready){state=com.guocheng.mediapocket.httprange.HttpRangeRules.seekDiscontinuity(state,reason,positionMs,ready);}
  void opened(long position,long skip){state=com.guocheng.mediapocket.httprange.HttpRangeRules.seekOpened(state,position,skip);}
  void expire(long nowMs){state=com.guocheng.mediapocket.httprange.HttpRangeRules.seekExpire(state,nowMs);}
  boolean rejects(long requestPosition,long skip){return rejects(requestPosition,skip,System.currentTimeMillis());}
  boolean rejects(long requestPosition,long skip,long nowMs){
   long[] flat=com.guocheng.mediapocket.httprange.HttpRangeRules.seekRejects(state,requestPosition,skip,nowMs);
   state=new long[flat.length-1];System.arraycopy(flat,1,state,0,state.length);return flat[0]!=0;
  }
 }
 static final Object GATE=new Object();
 static final SeekCap gate=new SeekCap();
 static void armSeek(long targetMs){synchronized(GATE){gate.arm(targetMs);}}
 static void disarmSeek(){synchronized(GATE){gate.disarm();}}
 static void landedSeek(long positionMs){synchronized(GATE){gate.landed(positionMs);}}
 static void discontinuitySeek(int reason,long positionMs,boolean ready){synchronized(GATE){gate.discontinuity(reason,positionMs,ready);}}
 static void openedSeek(long position,long skip){synchronized(GATE){gate.opened(position,skip);}}
 static void expireSeek(){expireSeek(System.currentTimeMillis());}
 static void expireSeek(long nowMs){synchronized(GATE){gate.expire(nowMs);}}
 static boolean rejectSeek(long requestPosition,long skip){synchronized(GATE){return gate.rejects(requestPosition,skip);}}
 static final class Plan {
  final long skip,read;final boolean empty,reject;
  Plan(long skip,long read,boolean empty,boolean reject){this.skip=skip;this.read=read;this.empty=empty;this.reject=reject;}
 }
 private HttpRange(){}
 static Plan plan(int code,long position,long requested,long contentLength,long documentSize){
  long[] f=com.guocheng.mediapocket.httprange.HttpRangeRules.plan(code,position,requested,contentLength,documentSize);
  return new Plan(f[0],f[1],f[2]!=0,f[3]!=0);
 }
}

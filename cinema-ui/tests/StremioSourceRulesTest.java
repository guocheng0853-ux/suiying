package com.guocheng.mediapocket;
public class StremioSourceRulesTest {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] x){
  check(StremioSourceRules.emptyKind(false,true,0,0)==0,"querying: hide empty");
  check(StremioSourceRules.emptyKind(true,false,0,0)==0,"no groups: hide panel empty (use inline add)");
  check(StremioSourceRules.emptyKind(true,true,0,0)==1,"finished none");
  check(StremioSourceRules.emptyKind(true,true,5,0)==2,"filtered out");
  check(StremioSourceRules.emptyKind(true,true,5,2)==0,"has matches");
  check(StremioSourceRules.emptyMessage(1).contains("暂无"),"none copy");
  check(StremioSourceRules.emptyMessage(1).contains("重试")||StremioSourceRules.emptyAction(1).equals("全部重试"),"none points to retry");
  check(StremioSourceRules.emptyAction(1).equals("全部重试"),"none action");
  check(StremioSourceRules.emptyAction(2).equals("清除筛选"),"filtered action");
  check(StremioSourceRules.emptyMessage(2).contains("筛选"),"filtered copy");
  check(StremioSourceRules.noAddonMessage().contains("插件"),"no-addon copy");
  check(StremioSourceRules.streamTalk("4K WEB","直链 · HDR",true).contains("可播放"),"playable talk");
  check(StremioSourceRules.streamTalk("mirror","外链",false).contains("不可播放"),"unplayable talk");
  check(StremioSourceRules.filtersTalk("画质 · 4K","HDR · 全部","帧率 · 全部","类型 · 直链").contains("4K"),"filter talk keeps active");
  check(StremioSourceRules.filtersTalk("画质 · 4K","HDR · 全部","帧率 · 全部","类型 · 直链").contains("直链"),"filter talk keeps kind");
  check(StremioSourceRules.failed("查询失败 · 超时"),"failed status");
  check(!StremioSourceRules.failed("3 个条目"),"ok status");
  check(StremioSourceRules.ROW_MIN_DP>=48,"row touch");
  System.out.println("PASS: stremio source empty kinds, talk labels, failed header.");
 }
}

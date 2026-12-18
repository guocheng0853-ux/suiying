package com.guocheng.mediapocket;
public class SearchBrowseRulesTest {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] x){
  check(SearchBrowseRules.idleMessage().contains("片名"),"idle copy");
  check(SearchBrowseRules.emptyQueryMessage().contains("输入"),"empty query");
  check(SearchBrowseRules.noResultMessage("流浪地球").contains("流浪地球"),"no result keeps query");
  check(SearchBrowseRules.noResultAction().equals("清空关键词"),"no result action");
  check(SearchBrowseRules.idleAction().equals("回首页"),"idle action");
  check(SearchBrowseRules.embyNoneMessage("").contains("Emby"),"emby none");
  check(SearchBrowseRules.embyNoneMessage("超时").contains("超时"),"emby failure reason");
  check(SearchBrowseRules.embyRetryAction().equals("重试"),"emby retry");
  check(SearchBrowseRules.inputDescription().equals("搜索影片"),"input a11y");
  check(SearchBrowseRules.chipTalk("电影",true).contains("已选"),"selected chip");
  check(SearchBrowseRules.chipTalk("剧集",false).contains("可切换"),"unselected chip");
  check(SearchBrowseRules.TOUCH_DP>=48,"touch");
  System.out.println("PASS: search browse empty copy and a11y labels.");
 }
}

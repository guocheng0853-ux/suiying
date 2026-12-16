package com.guocheng.mediapocket;
public class DecodePolicyRulesTest {
 static void check(boolean value,String why){if(!value)throw new AssertionError(why);}
 public static void main(String[] args){
  // 4K + HDR/DV 片源走软解，避开硬解卡死
  check(DecodePolicyRules.software("auto","Rick.and.Morty.2160p.HDR.10bit.DV.EAC3"),"auto now soft-decodes 4K HDR or DV names to avoid hardware stall");
  check(DecodePolicyRules.software("auto","Fjord.2026.2160p.AMZN.WEB-DL.DDP5.1.DV.HDR.H.265"),"auto soft-decodes 4K Dolby Vision HDR HEVC");
  // 非 4K 或非 HDR 仍走硬解
  check(!DecodePolicyRules.software("auto","plain.1080p.AAC"),"auto is hardware for SDR non-4K");
  check(!DecodePolicyRules.software("auto","some.2160p.SDR.H.264"),"auto is hardware for 4K SDR (no HDR)");
  check(!DecodePolicyRules.software("auto","some.1080p.HDR10.HEVC"),"auto is hardware for 1080p HDR (not 4K)");
  // 显式档位不变
  check(!DecodePolicyRules.software("hardware","hdr10"),"explicit hardware stays hardware");
  check(DecodePolicyRules.software("software","anything"),"explicit software is still the black-screen choice");
  // 缺 mode 走 hints 判断
  check(DecodePolicyRules.software(null,"2160p.HDR.DV"),"null mode falls back to hints: 4K HDR -> software");
  check(!DecodePolicyRules.software("","dolby vision"),"empty mode: non-4K dolby vision name stays hardware");
  System.out.println("PASS: auto decode soft-decodes 4K HDR/DV, hardware otherwise");
 }
}

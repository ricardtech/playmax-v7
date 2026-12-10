package com.studio.gpcpro.iptv.utils;

/* JADX INFO: loaded from: classes3.dex */
public final class ChannelQualityMatcher {
    public static String cleanChannelName(String str) {
        if (str == null) {
            return "";
        }
        return str.toLowerCase().replaceAll("\\[(4k|uhd|fhd|1080p|hd|720p|sd|480p|h265|hevc)\\]", "").replaceAll("\\((4k|uhd|fhd|1080p|hd|720p|sd|480p|h265|hevc)\\)", "").replaceAll("\\b(4k|uhd|fhd|1080p|hd|720p|sd|480p|h265|hevc)\\b", "").replaceAll("\\s+", " ").trim();
    }

    public static boolean isHdChannel(String str) {
        if (str == null) {
            return false;
        }
        String lowerCase = str.toLowerCase();
        return lowerCase.matches("(?i).*(hd|720p|\\[hd\\]|\\(hd\\)|\\[720p\\]|\\(720p\\)).*") && !lowerCase.matches("(?i).*(fhd|1080p|\\[fhd\\]|\\(fhd\\)).*");
    }

    public static boolean isSdChannel(String str) {
        if (str == null) {
            return false;
        }
        return str.toLowerCase().matches("(?i).*(sd|480p|\\[sd\\]|\\(sd\\)|\\[480p\\]|\\(480p\\)).*");
    }
}

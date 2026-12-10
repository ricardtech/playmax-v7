package com.studio.gpcpro.iptv.utils;

import android.util.Log;
import com.studio.gpcpro.iptv.model.LiveStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes3.dex */
public final class LiveChannelCatalog {
    private static final Map<Integer, ChannelEntry> ALL_CHANNELS_BY_ID = new ConcurrentHashMap();
    private static final Map<String, List<ChannelEntry>> CHANNELS_BY_BASE_NAME = new ConcurrentHashMap();
    private static final Map<String, List<ChannelEntry>> CHANNELS_BY_EPG = new ConcurrentHashMap();
    private static final Pattern QUALITY_SUFFIX_PATTERN = Pattern.compile("(?i)\\b(fhd|hd|sd|4k|uhd|h265|hevc|h\\.265|h\\.264|1080p|720p|480p|2160p|60fps|plus|\\+|\\*)\\b|[²³⁴⁵]|\\s*[\\[\\(][^\\]\\)]*[\\]\\)]");
    private static final String TAG = "LiveChannelCatalog";

    public static class ChannelEntry {
        public final String baseNormalizedName;
        public final String categoryId;
        public final String epgId;
        public final String name;
        public final String qualityLabel;
        public final int qualityRank;
        public final String streamIcon;
        public final int streamId;

        public ChannelEntry(int i, String str, String str2, String str3, String str4) {
            this.streamId = i;
            this.name = str != null ? str.trim() : "";
            this.epgId = str2 != null ? str2.trim() : "";
            this.categoryId = str3 != null ? str3.trim() : "";
            this.streamIcon = str4 != null ? str4.trim() : "";
            this.baseNormalizedName = LiveChannelCatalog.normalizeChannelName(this.name);
            this.qualityRank = LiveChannelCatalog.calculateQualityRank(this.name);
            this.qualityLabel = LiveChannelCatalog.extractQualityLabel(this.name);
        }
    }

    public static String extractQualityLabel(String str) {
        if (str == null || str.trim().isEmpty()) {
            return "HD";
        }
        String upperCase = str.toUpperCase(Locale.ROOT);
        if (upperCase.contains("4K") || upperCase.contains("2160P") || upperCase.contains("UHD")) {
            return "4K";
        }
        if (upperCase.contains("H.265") || upperCase.contains("H265") || upperCase.contains("HEVC")) {
            return (upperCase.contains("FHD") || upperCase.contains("1080P")) ? "FHD · H265" : "H265";
        }
        if (upperCase.contains("FHD") || upperCase.contains("1080P")) {
            return "FHD";
        }
        if (upperCase.contains("HD") || upperCase.contains("720P")) {
            return "HD";
        }
        if (!upperCase.contains("SD") && !upperCase.contains("480P") && !upperCase.contains("576P")) {
            return "HD";
        }
        return "SD";
    }

    public static String cleanChannelTitle(String str) {
        if (str == null || str.trim().isEmpty()) {
            return "";
        }
        String strTrim = QUALITY_SUFFIX_PATTERN.matcher(str).replaceAll(" ").replaceAll("\\s+", " ").trim();
        return strTrim.isEmpty() ? str.trim() : strTrim;
    }

    public static String normalizeChannelName(String str) {
        if (str == null || str.trim().isEmpty()) {
            return "";
        }
        return cleanChannelTitle(str).replaceAll("[^a-zA-Z0-9\\s]", " ").replaceAll("\\s+", " ").trim().toLowerCase(Locale.ROOT);
    }

    public static int calculateQualityRank(String str) {
        if (str == null) {
            return 50;
        }
        String upperCase = str.toUpperCase(Locale.ROOT);
        if (upperCase.contains("4K") || upperCase.contains("2160P") || upperCase.contains("UHD")) {
            return 60;
        }
        if (upperCase.contains("FHD") || upperCase.contains("1080P")) {
            return 100;
        }
        if (upperCase.contains("H.265") || upperCase.contains("H265") || upperCase.contains("HEVC")) {
            return 90;
        }
        if (upperCase.contains("HD") || upperCase.contains("720P")) {
            return 80;
        }
        if (!upperCase.contains("SD") && !upperCase.contains("480P") && !upperCase.contains("576P")) {
            return 50;
        }
        return 20;
    }

    public static void registerChannel(int i, String str, String str2, String str3, String str4) {
        if (i <= 0) {
            return;
        }
        ChannelEntry channelEntry = new ChannelEntry(i, str, str2, str3, str4);
        ALL_CHANNELS_BY_ID.put(Integer.valueOf(i), channelEntry);
        if (!channelEntry.baseNormalizedName.isEmpty()) {
            List<ChannelEntry> listSynchronizedList = CHANNELS_BY_BASE_NAME.get(channelEntry.baseNormalizedName);
            if (listSynchronizedList == null) {
                listSynchronizedList = Collections.synchronizedList(new ArrayList());
                CHANNELS_BY_BASE_NAME.put(channelEntry.baseNormalizedName, listSynchronizedList);
            }
            synchronized (listSynchronizedList) {
                removeExisting(listSynchronizedList, i);
                listSynchronizedList.add(channelEntry);
            }
        }
        if (!channelEntry.epgId.isEmpty()) {
            List<ChannelEntry> listSynchronizedList2 = CHANNELS_BY_EPG.get(channelEntry.epgId);
            if (listSynchronizedList2 == null) {
                listSynchronizedList2 = Collections.synchronizedList(new ArrayList());
                CHANNELS_BY_EPG.put(channelEntry.epgId, listSynchronizedList2);
            }
            synchronized (listSynchronizedList2) {
                removeExisting(listSynchronizedList2, i);
                listSynchronizedList2.add(channelEntry);
            }
        }
    }

    public static void registerChannels(List<?> list) {
        if (list == null) {
            return;
        }
        try {
            for (Object obj : list) {
                if (obj instanceof LiveStream) {
                    LiveStream liveStream = (LiveStream) obj;
                    registerChannel(liveStream.getStreamId() != null ? liveStream.getStreamId().intValue() : 0, liveStream.getName(), liveStream.getEpgChannelId(), liveStream.getCategoryId(), liveStream.getStreamIcon());
                }
            }
        } catch (Throwable th) {
            Log.w(TAG, "Falha ao registrar streams no catalogo", th);
        }
    }

    private static void removeExisting(List<ChannelEntry> list, int i) {
        for (int size = list.size() - 1; size >= 0; size--) {
            if (list.get(size).streamId == i) {
                list.remove(size);
            }
        }
    }

    public static List<ChannelEntry> getQualityVariants(int i) {
        List<ChannelEntry> list;
        List<ChannelEntry> list2;
        ChannelEntry channelEntry = ALL_CHANNELS_BY_ID.get(Integer.valueOf(i));
        if (channelEntry == null) {
            return Collections.emptyList();
        }
        ArrayList arrayList = new ArrayList();
        if (!channelEntry.baseNormalizedName.isEmpty() && (list2 = CHANNELS_BY_BASE_NAME.get(channelEntry.baseNormalizedName)) != null) {
            synchronized (list2) {
                arrayList.addAll(list2);
            }
        }
        if (arrayList.isEmpty() && !channelEntry.epgId.isEmpty() && (list = CHANNELS_BY_EPG.get(channelEntry.epgId)) != null) {
            synchronized (list) {
                arrayList.addAll(list);
            }
        }
        Collections.sort(arrayList, new Comparator<ChannelEntry>() { // from class: com.studio.gpcpro.iptv.utils.LiveChannelCatalog.1
            @Override // java.util.Comparator
            public int compare(ChannelEntry channelEntry2, ChannelEntry channelEntry3) {
                return LiveChannelCatalog$1$$ExternalSyntheticBackport0.m(channelEntry3.qualityRank, channelEntry2.qualityRank);
            }
        });
        return arrayList;
    }

    private static class ChannelGroup {
        String bestQuality;
        int bestRank;
        LiveStream bestStream;
        String cleanTitle;
        int count;
        String epgFallback;

        ChannelGroup(String str, LiveStream liveStream, int i, String str2) {
            this.bestRank = -1;
            this.count = 0;
            this.bestQuality = "HD";
            this.cleanTitle = str;
            this.bestStream = liveStream;
            this.bestRank = i;
            this.bestQuality = str2;
            this.count = 1;
            String epgChannelId = liveStream.getEpgChannelId();
            if (epgChannelId == null || epgChannelId.isEmpty()) {
                return;
            }
            this.epgFallback = epgChannelId;
        }

        void add(LiveStream liveStream, int i, String str) {
            String epgChannelId;
            this.count++;
            if (i > this.bestRank) {
                this.bestRank = i;
                this.bestStream = liveStream;
                this.bestQuality = str;
            }
            if ((this.bestStream.getStreamIcon() == null || this.bestStream.getStreamIcon().isEmpty()) && liveStream.getStreamIcon() != null && !liveStream.getStreamIcon().isEmpty()) {
                this.bestStream = liveStream;
            }
            String str2 = this.epgFallback;
            if ((str2 != null && !str2.isEmpty()) || (epgChannelId = liveStream.getEpgChannelId()) == null || epgChannelId.isEmpty()) {
                return;
            }
            this.epgFallback = epgChannelId;
        }
    }

    public static List<LiveStream> groupChannels(List<LiveStream> list) {
        String str;
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        registerChannels(list);
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        for (LiveStream liveStream : list) {
            if (liveStream != null && liveStream.getName() != null) {
                String name = liveStream.getName();
                String strCleanChannelTitle = cleanChannelTitle(name);
                String str2 = (liveStream.getCategoryId() != null ? liveStream.getCategoryId() : "") + "_" + strCleanChannelTitle.toLowerCase(Locale.ROOT);
                int iCalculateQualityRank = calculateQualityRank(name);
                String strExtractQualityLabel = extractQualityLabel(name);
                ChannelGroup channelGroup = (ChannelGroup) linkedHashMap.get(str2);
                if (channelGroup == null) {
                    linkedHashMap.put(str2, new ChannelGroup(strCleanChannelTitle, liveStream, iCalculateQualityRank, strExtractQualityLabel));
                } else {
                    channelGroup.add(liveStream, iCalculateQualityRank, strExtractQualityLabel);
                }
            }
        }
        ArrayList arrayList = new ArrayList(linkedHashMap.size());
        for (ChannelGroup channelGroup2 : (java.util.Collection<ChannelGroup>) linkedHashMap.values()) {
            LiveStream liveStream2 = channelGroup2.bestStream;
            String str3 = channelGroup2.cleanTitle;
            String str4 = channelGroup2.epgFallback;
            if (channelGroup2.count > 1) {
                str = channelGroup2.cleanTitle + " [" + channelGroup2.bestQuality + " • " + channelGroup2.count + "Q]";
            } else if (channelGroup2.bestQuality.equals("HD")) {
                str = str3;
            } else {
                str = channelGroup2.cleanTitle + " [" + channelGroup2.bestQuality + "]";
            }
            Integer num = liveStream2.getNum();
            String streamType = liveStream2.getStreamType();
            Integer streamId = liveStream2.getStreamId();
            String streamIcon = liveStream2.getStreamIcon();
            String epgChannelId = liveStream2.getEpgChannelId();
            if ((epgChannelId == null || epgChannelId.isEmpty()) && str4 != null) {
                epgChannelId = str4;
            }
            arrayList.add(liveStream2.copy(num, str, streamType, streamId, streamIcon, epgChannelId, liveStream2.getAdded(), liveStream2.getCategoryId(), liveStream2.getCustomSid(), liveStream2.getTvArchive(), liveStream2.getDirectSource(), liveStream2.getTvArchiveDuration()));
        }
        return arrayList;
    }

    public static List<ChannelEntry> findSiblingChannels(int i, String str, String str2) {
        List<ChannelEntry> list;
        List<ChannelEntry> qualityVariants;
        ArrayList arrayList = new ArrayList();
        if (i > 0 && (qualityVariants = getQualityVariants(i)) != null && !qualityVariants.isEmpty()) {
            arrayList.addAll(qualityVariants);
        }
        if (arrayList.size() <= 1 && str != null && !str.trim().isEmpty()) {
            String strNormalizeChannelName = normalizeChannelName(str);
            if (!strNormalizeChannelName.isEmpty()) {
                List<ChannelEntry> list2 = CHANNELS_BY_BASE_NAME.get(strNormalizeChannelName);
                if (list2 != null) {
                    synchronized (list2) {
                        for (ChannelEntry channelEntry : list2) {
                            if (!containsStreamId(arrayList, channelEntry.streamId)) {
                                arrayList.add(channelEntry);
                            }
                        }
                    }
                }
                if (arrayList.size() <= 1) {
                    for (Map.Entry<String, List<ChannelEntry>> entry : CHANNELS_BY_BASE_NAME.entrySet()) {
                        String key = entry.getKey();
                        if (key.equals(strNormalizeChannelName) || ((key.contains(strNormalizeChannelName) && Math.abs(key.length() - strNormalizeChannelName.length()) <= 5) || (strNormalizeChannelName.contains(key) && Math.abs(strNormalizeChannelName.length() - key.length()) <= 5))) {
                            List<ChannelEntry> value = entry.getValue();
                            if (value != null) {
                                synchronized (value) {
                                    for (ChannelEntry channelEntry2 : value) {
                                        if (!containsStreamId(arrayList, channelEntry2.streamId)) {
                                            arrayList.add(channelEntry2);
                                        }
                                    }
                                }
                            } else {
                                continue;
                            }
                        }
                    }
                }
            }
        }
        if (arrayList.size() <= 1 && str2 != null && !str2.trim().isEmpty() && (list = CHANNELS_BY_EPG.get(str2.trim())) != null) {
            synchronized (list) {
                for (ChannelEntry channelEntry3 : list) {
                    if (!containsStreamId(arrayList, channelEntry3.streamId)) {
                        arrayList.add(channelEntry3);
                    }
                }
            }
        }
        if (arrayList.isEmpty() && i > 0) {
            ChannelEntry channelEntry4 = ALL_CHANNELS_BY_ID.get(Integer.valueOf(i));
            if (channelEntry4 != null) {
                arrayList.add(channelEntry4);
            } else if (str != null) {
                arrayList.add(new ChannelEntry(i, str, str2, "", ""));
            }
        }
        Collections.sort(arrayList, new Comparator<ChannelEntry>() { // from class: com.studio.gpcpro.iptv.utils.LiveChannelCatalog.2
            @Override // java.util.Comparator
            public int compare(ChannelEntry channelEntry5, ChannelEntry channelEntry6) {
                return LiveChannelCatalog$1$$ExternalSyntheticBackport0.m(channelEntry6.qualityRank, channelEntry5.qualityRank);
            }
        });
        return arrayList;
    }

    private static boolean containsStreamId(List<ChannelEntry> list, int i) {
        Iterator<ChannelEntry> it = list.iterator();
        while (it.hasNext()) {
            if (it.next().streamId == i) {
                return true;
            }
        }
        return false;
    }

    public static String buildSiblingUrl(String str, int i, int i2) {
        if (str == null || str.isEmpty() || i <= 0 || i2 <= 0 || i == i2) {
            return str;
        }
        String strValueOf = String.valueOf(i);
        String strValueOf2 = String.valueOf(i2);
        if (str.contains("/" + strValueOf + ".")) {
            return str.replace("/" + strValueOf + ".", "/" + strValueOf2 + ".");
        }
        if (str.contains("/" + strValueOf + "/")) {
            return str.replace("/" + strValueOf + "/", "/" + strValueOf2 + "/");
        }
        if (str.endsWith("/" + strValueOf)) {
            return str.substring(0, str.length() - strValueOf.length()) + strValueOf2;
        }
        if (str.contains("=" + strValueOf)) {
            return str.replace("=" + strValueOf, "=" + strValueOf2);
        }
        try {
            return str.replaceAll("(?<=/|\\b)" + Pattern.quote(strValueOf) + "(?=\\.|/|$|&)", strValueOf2);
        } catch (Throwable th) {
            return str;
        }
    }
}

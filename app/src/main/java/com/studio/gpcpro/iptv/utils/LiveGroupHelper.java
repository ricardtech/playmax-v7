package com.studio.gpcpro.iptv.utils;

import android.content.Context;
import com.studio.gpcpro.iptv.data.FavoritesManager;
import com.studio.gpcpro.iptv.model.LiveStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/* JADX INFO: loaded from: classes3.dex */
public final class LiveGroupHelper {
    public static List filterFavorites(Context context, List list, Set set) {
        boolean z;
        if (list == null || set == null) {
            return Collections.emptyList();
        }
        LiveChannelCatalog.registerChannels(list);
        boolean zIsGroupingEnabled = ChannelGroupPrefs.isGroupingEnabled(context);
        ArrayList arrayList = new ArrayList();
        if (!zIsGroupingEnabled) {
            Iterator it = list.iterator();
            while (it.hasNext()) {
                LiveStream liveStream = (LiveStream) it.next();
                Object streamId = liveStream.getStreamId();
                if (streamId != null && set.contains(streamId)) {
                    arrayList.add(liveStream);
                }
            }
            return arrayList;
        }
        for (LiveStream liveStream2 : (java.util.List<LiveStream>) LiveChannelCatalog.groupChannels(list)) {
            Integer streamId2 = liveStream2.getStreamId();
            if (streamId2 != null) {
                if (!set.contains(streamId2)) {
                    Iterator<LiveChannelCatalog.ChannelEntry> it2 = LiveChannelCatalog.getQualityVariants(streamId2.intValue()).iterator();
                    z = false;
                    while (it2.hasNext()) {
                        if (set.contains(Integer.valueOf(it2.next().streamId))) {
                            z = true;
                            break;
                        }
                    }
                } else {
                    z = true;
                }
                if (z) {
                    arrayList.add(liveStream2);
                }
            }
        }
        return arrayList;
    }

    public static List filterHistory(Context context, List list, List list2) {
        Integer streamId;
        if (list == null || list2 == null) {
            return Collections.emptyList();
        }
        LiveChannelCatalog.registerChannels(list);
        HashMap map = new HashMap();
        Iterator it = list.iterator();
        while (it.hasNext()) {
            LiveStream liveStream = (LiveStream) it.next();
            Integer streamId2 = liveStream.getStreamId();
            if (streamId2 != null) {
                map.put(streamId2, liveStream);
            }
        }
        ArrayList arrayList = new ArrayList();
        if (!ChannelGroupPrefs.isGroupingEnabled(context)) {
            Iterator it2 = list2.iterator();
            while (it2.hasNext()) {
                LiveStream liveStream2 = (LiveStream) map.get((Integer) it2.next());
                if (liveStream2 != null) {
                    arrayList.add(liveStream2);
                }
            }
            return arrayList;
        }
        HashMap map2 = new HashMap();
        for (LiveStream liveStream3 : (java.util.List<LiveStream>) LiveChannelCatalog.groupChannels(list)) {
            Integer streamId3 = liveStream3.getStreamId();
            if (streamId3 != null) {
                map2.put(streamId3, liveStream3);
                Iterator<LiveChannelCatalog.ChannelEntry> it3 = LiveChannelCatalog.getQualityVariants(streamId3.intValue()).iterator();
                while (it3.hasNext()) {
                    map2.put(Integer.valueOf(it3.next().streamId), liveStream3);
                }
            }
        }
        HashSet hashSet = new HashSet();
        Iterator it4 = list2.iterator();
        while (it4.hasNext()) {
            Integer num = (Integer) it4.next();
            LiveStream liveStream4 = (LiveStream) map2.get(num);
            if (liveStream4 == null) {
                liveStream4 = (LiveStream) map.get(num);
            }
            if (liveStream4 != null && (streamId = liveStream4.getStreamId()) != null && hashSet.add(streamId)) {
                arrayList.add(liveStream4);
            }
        }
        return arrayList;
    }

    public static boolean isFavorite(Context context, FavoritesManager favoritesManager, int i) {
        if (favoritesManager == null) {
            return false;
        }
        if (favoritesManager.isLiveFavorite(i)) {
            return true;
        }
        if (!ChannelGroupPrefs.isGroupingEnabled(context)) {
            return false;
        }
        Iterator<LiveChannelCatalog.ChannelEntry> it = LiveChannelCatalog.getQualityVariants(i).iterator();
        while (it.hasNext()) {
            if (favoritesManager.isLiveFavorite(it.next().streamId)) {
                return true;
            }
        }
        return false;
    }

    public static List processChannels(Context context, List list) {
        List<LiveStream> listGroupChannels;
        if (list == null) {
            return list;
        }
        LiveChannelCatalog.registerChannels(list);
        return (!ChannelGroupPrefs.isGroupingEnabled(context) || (listGroupChannels = LiveChannelCatalog.groupChannels(list)) == null || listGroupChannels.isEmpty()) ? list : listGroupChannels;
    }

    public static LiveStream resolvePlayableStream(Context context, LiveStream liveStream) {
        Integer streamId;
        List<LiveChannelCatalog.ChannelEntry> qualityVariants;
        int i;
        LiveQualityFallbackHelper.resetSession();
        if (liveStream != null && ChannelGroupPrefs.isGroupingEnabled(context) && (streamId = liveStream.getStreamId()) != null && (qualityVariants = LiveChannelCatalog.getQualityVariants(streamId.intValue())) != null && !qualityVariants.isEmpty()) {
            String preferredQuality = ChannelGroupPrefs.getPreferredQuality(context);
            LiveChannelCatalog.ChannelEntry channelEntry = null;
            for (LiveChannelCatalog.ChannelEntry channelEntry2 : qualityVariants) {
                if (preferredQuality.equalsIgnoreCase(channelEntry2.qualityLabel)) {
                    channelEntry = channelEntry2;
                    break;
                }
            }
            if (channelEntry == null) {
                channelEntry = qualityVariants.get(0);
            }
            if (channelEntry != null && (i = channelEntry.streamId) > 0) {
                String str = channelEntry.name;
                Integer numValueOf = Integer.valueOf(i);
                String str2 = channelEntry.epgId;
                String epgChannelId = (str2 == null || str2.isEmpty()) ? liveStream.getEpgChannelId() : str2;
                String str3 = channelEntry.streamIcon;
                return liveStream.copy(liveStream.getNum(), str, liveStream.getStreamType(), numValueOf, (str3 == null || str3.isEmpty()) ? liveStream.getStreamIcon() : str3, epgChannelId, liveStream.getAdded(), liveStream.getCategoryId(), liveStream.getCustomSid(), liveStream.getTvArchive(), liveStream.getDirectSource(), liveStream.getTvArchiveDuration());
            }
        }
        return liveStream;
    }

    public static boolean toggleFavorite(Context context, FavoritesManager favoritesManager, int i) {
        if (favoritesManager == null) {
            return false;
        }
        if (!isFavorite(context, favoritesManager, i)) {
            return favoritesManager.toggleLiveFavorite(i);
        }
        if (ChannelGroupPrefs.isGroupingEnabled(context)) {
            Iterator<LiveChannelCatalog.ChannelEntry> it = LiveChannelCatalog.getQualityVariants(i).iterator();
            while (it.hasNext()) {
                int i2 = it.next().streamId;
                if (favoritesManager.isLiveFavorite(i2)) {
                    favoritesManager.toggleLiveFavorite(i2);
                }
            }
        }
        if (favoritesManager.isLiveFavorite(i)) {
            favoritesManager.toggleLiveFavorite(i);
        }
        return false;
    }
}

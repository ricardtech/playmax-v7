package com.studio.gpcpro.iptv.util;

import com.studio.gpcpro.iptv.model.LiveStream;
import com.studio.gpcpro.iptv.model.SeriesItem;
import com.studio.gpcpro.iptv.model.VodStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes3.dex */
public final class SafeContentFilter {
    private SafeContentFilter() {
    }

    private static boolean containsAdultKeyword(String str) {
        if (str == null || str.length() == 0) {
            return false;
        }
        String str2 = " " + str.toLowerCase() + " ";
        for (String str3 : new String[]{"xxx", "adulto", "adult", "+18", "18+", "18 anos", "porn", "porno", "pornô", "sexo", "sexy", "erotic", "erotico", "erótico", "xvideos", "redtube", "brazzers", "onlyfans", "playboy", "hentai", "hardcore", "nude", "nudes", " anal ", "milf", "camgirl", "webcam", "privê", "prive", "cine prive", "sexy hot", "adult channel", "canal adulto", "para adultos", "crazzycollegegfs", "crazycollegegfs", "redtraffic", " for man ", " big ass ", " ass ", " dick ", " tits ", " blowjob ", " pussy ", "sextreme", "sexprive", "penthouse", "dorcel", "vivid", "babes", "private tv", "hotgo"}) {
            if (str2.contains(str3)) {
                return true;
            }
        }
        return false;
    }

    public static List filterChannels(List list) {
        ArrayList arrayList = new ArrayList(list != null ? list.size() : 0);
        if (list != null) {
            Iterator it = list.iterator();
            while (it.hasNext()) {
                LiveStream liveStream = (LiveStream) it.next();
                if (isSafeChannel(liveStream)) {
                    arrayList.add(liveStream);
                }
            }
        }
        return arrayList;
    }

    public static List filterMovies(List list) {
        ArrayList arrayList = new ArrayList(list != null ? list.size() : 0);
        if (list != null) {
            Iterator it = list.iterator();
            while (it.hasNext()) {
                VodStream vodStream = (VodStream) it.next();
                if (isSafeMovie(vodStream)) {
                    arrayList.add(vodStream);
                }
            }
        }
        return arrayList;
    }

    public static List filterSeries(List list) {
        ArrayList arrayList = new ArrayList(list != null ? list.size() : 0);
        if (list != null) {
            Iterator it = list.iterator();
            while (it.hasNext()) {
                SeriesItem seriesItem = (SeriesItem) it.next();
                if (isSafeSeries(seriesItem)) {
                    arrayList.add(seriesItem);
                }
            }
        }
        return arrayList;
    }

    public static boolean isSafeChannel(LiveStream liveStream) {
        return (liveStream == null || containsAdultKeyword(liveStream.getName()) || containsAdultKeyword(liveStream.getCategoryId())) ? false : true;
    }

    public static boolean isSafeMovie(VodStream vodStream) {
        return (vodStream == null || containsAdultKeyword(vodStream.getName()) || containsAdultKeyword(vodStream.getCategoryId())) ? false : true;
    }

    public static boolean isSafeSeries(SeriesItem seriesItem) {
        return (seriesItem == null || containsAdultKeyword(seriesItem.getName()) || containsAdultKeyword(seriesItem.getCategoryId())) ? false : true;
    }
}

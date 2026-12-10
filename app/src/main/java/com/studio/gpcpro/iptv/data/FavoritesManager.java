package com.studio.gpcpro.iptv.data;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.constraintlayout.widget.ConstraintLayout;
import com.studio.gpcpro.iptv.utils.CloudSyncManager;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: FavoritesManager.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class FavoritesManager {
    private static final String KEY_FAVORITE_LIVE_IDS = "favorite_live_ids";
    private static final String KEY_WATCHED_LIVE_IDS = "watched_live_ids";
    private static final int MAX_WATCHED_LIVE_IDS = 100;
    private final Context context;
    private final SharedPreferences livePrefs;
    private final SharedPreferences prefs;
    private final SharedPreferences progressPrefs;

    public FavoritesManager(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.prefs = context.getSharedPreferences("vod_favorites", 0);
        this.progressPrefs = context.getSharedPreferences("vod_progress", 0);
        this.livePrefs = context.getSharedPreferences("live_channel_state", 0);
        this.context = context;
        CloudSyncManager.syncAll(context);
    }

    public final boolean isFavorite(int streamId) {
        Set<String> stringSet = this.prefs.getStringSet("favorite_ids", SetsKt.emptySet());
        return stringSet != null && stringSet.contains(String.valueOf(streamId));
    }

    public final boolean toggleFavorite(int streamId) {
        java.util.Set<String> linkedHashSet;
        boolean z;
        Set<String> stringSet = this.prefs.getStringSet("favorite_ids", SetsKt.emptySet());
        if (stringSet == null || (linkedHashSet = CollectionsKt.toMutableSet(stringSet)) == null) {
            linkedHashSet = new LinkedHashSet();
        }
        String strValueOf = String.valueOf(streamId);
        if (linkedHashSet.contains(strValueOf)) {
            linkedHashSet.remove(strValueOf);
            z = false;
        } else {
            linkedHashSet.add(strValueOf);
            z = true;
        }
        this.prefs.edit().putStringSet("favorite_ids", linkedHashSet).apply();
        CloudSyncManager.toggleFavoriteCloud(this.context, streamId, "movie", z);
        return z;
    }

    public final Set<Integer> getFavoriteIds() {
        Set<String> stringSet = this.prefs.getStringSet("favorite_ids", SetsKt.emptySet());
        if (stringSet != null) {
            ArrayList arrayList = new ArrayList();
            for (String str : stringSet) {
                Intrinsics.checkNotNull(str);
                Integer intOrNull = StringsKt.toIntOrNull(str);
                if (intOrNull != null) {
                    arrayList.add(intOrNull);
                }
            }
            Set<Integer> set = CollectionsKt.toSet(arrayList);
            if (set != null) {
                return set;
            }
        }
        return SetsKt.emptySet();
    }

    public final boolean isSeriesFavorite(int seriesId) {
        Set<String> stringSet = this.prefs.getStringSet("favorite_series_ids", SetsKt.emptySet());
        return stringSet != null && stringSet.contains(String.valueOf(seriesId));
    }

    public final boolean toggleSeriesFavorite(int seriesId) {
        java.util.Set<String> linkedHashSet;
        boolean z;
        Set<String> stringSet = this.prefs.getStringSet("favorite_series_ids", SetsKt.emptySet());
        if (stringSet == null || (linkedHashSet = CollectionsKt.toMutableSet(stringSet)) == null) {
            linkedHashSet = new LinkedHashSet();
        }
        String strValueOf = String.valueOf(seriesId);
        if (linkedHashSet.contains(strValueOf)) {
            linkedHashSet.remove(strValueOf);
            z = false;
        } else {
            linkedHashSet.add(strValueOf);
            z = true;
        }
        this.prefs.edit().putStringSet("favorite_series_ids", linkedHashSet).apply();
        CloudSyncManager.toggleFavoriteCloud(this.context, seriesId, "series", z);
        return z;
    }

    public final Set<Integer> getFavoriteSeriesIds() {
        Set<String> stringSet = this.prefs.getStringSet("favorite_series_ids", SetsKt.emptySet());
        if (stringSet != null) {
            ArrayList arrayList = new ArrayList();
            for (String str : stringSet) {
                Intrinsics.checkNotNull(str);
                Integer intOrNull = StringsKt.toIntOrNull(str);
                if (intOrNull != null) {
                    arrayList.add(intOrNull);
                }
            }
            Set<Integer> set = CollectionsKt.toSet(arrayList);
            if (set != null) {
                return set;
            }
        }
        return SetsKt.emptySet();
    }

    public final Set<Integer> getWatchedMovieIds() {
        Set<String> setKeySet = this.progressPrefs.getAll().keySet();
        ArrayList arrayList = new ArrayList();
        for (String str : setKeySet) {
            Intrinsics.checkNotNull(str);
            Integer intOrNull = StringsKt.toIntOrNull(str);
            if (intOrNull != null) {
                arrayList.add(intOrNull);
            }
        }
        return CollectionsKt.toSet(arrayList);
    }

    public final Set<Integer> getWatchedSeriesIds() {
        List<String> groupValues;
        String str;
        Regex regex = new Regex("^(?:series_)?(\\d+)(?:_s\\d+_e\\d+|_last_key)$");
        Set<String> setKeySet = this.progressPrefs.getAll().keySet();
        ArrayList arrayList = new ArrayList();
        for (String str2 : setKeySet) {
            Intrinsics.checkNotNull(str2);
            MatchResult matchResultMatchEntire = regex.matchEntire(str2);
            Integer intOrNull = (matchResultMatchEntire == null || (groupValues = matchResultMatchEntire.getGroupValues()) == null || (str = groupValues.get(1)) == null) ? null : StringsKt.toIntOrNull(str);
            if (intOrNull != null) {
                arrayList.add(intOrNull);
            }
        }
        return CollectionsKt.toSet(arrayList);
    }

    public final boolean isLiveFavorite(int streamId) {
        Set<String> stringSet = this.livePrefs.getStringSet(KEY_FAVORITE_LIVE_IDS, SetsKt.emptySet());
        return stringSet != null && stringSet.contains(String.valueOf(streamId));
    }

    public final boolean toggleLiveFavorite(int streamId) {
        java.util.Set<String> linkedHashSet;
        boolean z;
        Set<String> stringSet = this.livePrefs.getStringSet(KEY_FAVORITE_LIVE_IDS, SetsKt.emptySet());
        if (stringSet == null || (linkedHashSet = CollectionsKt.toMutableSet(stringSet)) == null) {
            linkedHashSet = new LinkedHashSet();
        }
        String strValueOf = String.valueOf(streamId);
        if (linkedHashSet.contains(strValueOf)) {
            linkedHashSet.remove(strValueOf);
            z = false;
        } else {
            linkedHashSet.add(strValueOf);
            z = true;
        }
        this.livePrefs.edit().putStringSet(KEY_FAVORITE_LIVE_IDS, linkedHashSet).apply();
        CloudSyncManager.toggleFavoriteCloud(this.context, streamId, "live", z);
        return z;
    }

    public final Set<Integer> getFavoriteLiveIds() {
        Set<String> stringSet = this.livePrefs.getStringSet(KEY_FAVORITE_LIVE_IDS, SetsKt.emptySet());
        if (stringSet != null) {
            ArrayList arrayList = new ArrayList();
            for (String str : stringSet) {
                Intrinsics.checkNotNull(str);
                Integer intOrNull = StringsKt.toIntOrNull(str);
                if (intOrNull != null) {
                    arrayList.add(intOrNull);
                }
            }
            Set<Integer> set = CollectionsKt.toSet(arrayList);
            if (set != null) {
                return set;
            }
        }
        return SetsKt.emptySet();
    }

    public final void addWatchedLiveChannel(int streamId) {
        List mutableList = CollectionsKt.toMutableList((Collection) getWatchedLiveIds());
        mutableList.remove(Integer.valueOf(streamId));
        mutableList.add(0, Integer.valueOf(streamId));
        this.livePrefs.edit().putString(KEY_WATCHED_LIVE_IDS, android.text.TextUtils.join(",", CollectionsKt.take(mutableList, 100))).apply();
        CloudSyncManager.saveLiveWatchedCloud(this.context, streamId);
    }

    public final List<Integer> getWatchedLiveIds() {
        String string = this.livePrefs.getString(KEY_WATCHED_LIVE_IDS, "");
        List listSplit$default = java.util.Arrays.asList((string != null ? string : "").split(","));
        ArrayList arrayList = new ArrayList();
        Iterator it = listSplit$default.iterator();
        while (it.hasNext()) {
            Integer intOrNull = StringsKt.toIntOrNull((String) it.next());
            if (intOrNull != null) {
                arrayList.add(intOrNull);
            }
        }
        return arrayList;
    }
}

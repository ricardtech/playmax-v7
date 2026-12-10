package com.studio.gpcpro.iptv.model;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.gson.annotations.SerializedName;
import java.util.List;
import java.util.Map;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SeriesInfo.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class SeriesInfo {

    @SerializedName("episodes")
    private final Map<String, List<SeriesEpisodeInfo>> episodes;

    @SerializedName("info")
    private final SeriesInfoData info;

    @SerializedName("seasons")
    private final List<SeriesSeasonInfo> seasons;

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ SeriesInfo copy$default(SeriesInfo seriesInfo, List list, SeriesInfoData seriesInfoData, Map map, int i, Object obj) {
        if ((i & 1) != 0) {
            list = seriesInfo.seasons;
        }
        if ((i & 2) != 0) {
            seriesInfoData = seriesInfo.info;
        }
        if ((i & 4) != 0) {
            map = seriesInfo.episodes;
        }
        return seriesInfo.copy(list, seriesInfoData, map);
    }

    public final List<SeriesSeasonInfo> component1() {
        return this.seasons;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final SeriesInfoData getInfo() {
        return this.info;
    }

    public final Map<String, List<SeriesEpisodeInfo>> component3() {
        return this.episodes;
    }

    public final SeriesInfo copy(List<SeriesSeasonInfo> seasons, SeriesInfoData info, Map<String, ? extends List<SeriesEpisodeInfo>> episodes) {
        return new SeriesInfo(seasons, info, episodes);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SeriesInfo)) {
            return false;
        }
        SeriesInfo seriesInfo = (SeriesInfo) other;
        return Intrinsics.areEqual(this.seasons, seriesInfo.seasons) && Intrinsics.areEqual(this.info, seriesInfo.info) && Intrinsics.areEqual(this.episodes, seriesInfo.episodes);
    }

    public int hashCode() {
        List<SeriesSeasonInfo> list = this.seasons;
        int iHashCode = (list == null ? 0 : list.hashCode()) * 31;
        SeriesInfoData seriesInfoData = this.info;
        int iHashCode2 = (iHashCode + (seriesInfoData == null ? 0 : seriesInfoData.hashCode())) * 31;
        Map<String, List<SeriesEpisodeInfo>> map = this.episodes;
        return iHashCode2 + (map != null ? map.hashCode() : 0);
    }

    public String toString() {
        return "SeriesInfo(seasons=" + this.seasons + ", info=" + this.info + ", episodes=" + this.episodes + ")";
    }

    /* JADX WARN: Multi-variable type inference failed */
    public SeriesInfo(List<SeriesSeasonInfo> list, SeriesInfoData seriesInfoData, Map<String, ? extends List<SeriesEpisodeInfo>> map) {
        this.seasons = list;
        this.info = seriesInfoData;
        this.episodes = (Map<String, List<SeriesEpisodeInfo>>) map;
    }

    public final List<SeriesSeasonInfo> getSeasons() {
        return this.seasons;
    }


    public final Map<String, List<SeriesEpisodeInfo>> getEpisodes() {
        return this.episodes;
    }
}

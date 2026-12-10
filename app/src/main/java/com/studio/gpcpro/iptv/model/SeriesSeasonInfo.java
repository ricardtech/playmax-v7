package com.studio.gpcpro.iptv.model;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.gson.annotations.SerializedName;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SeriesInfo.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class SeriesSeasonInfo {

    @SerializedName("air_date")
    private final String airDate;

    @SerializedName("cover")
    private final String cover;

    @SerializedName("cover_big")
    private final String coverBig;

    @SerializedName("episode_count")
    private final Integer episodeCount;

    @SerializedName("name")
    private final String name;

    @SerializedName("season_number")
    private final Integer seasonNumber;

    public static /* synthetic */ SeriesSeasonInfo copy$default(SeriesSeasonInfo seriesSeasonInfo, Integer num, String str, Integer num2, String str2, String str3, String str4, int i, Object obj) {
        if ((i & 1) != 0) {
            num = seriesSeasonInfo.seasonNumber;
        }
        if ((i & 2) != 0) {
            str = seriesSeasonInfo.name;
        }
        String str5 = str;
        if ((i & 4) != 0) {
            num2 = seriesSeasonInfo.episodeCount;
        }
        Integer num3 = num2;
        if ((i & 8) != 0) {
            str2 = seriesSeasonInfo.airDate;
        }
        String str6 = str2;
        if ((i & 16) != 0) {
            str3 = seriesSeasonInfo.cover;
        }
        String str7 = str3;
        if ((i & 32) != 0) {
            str4 = seriesSeasonInfo.coverBig;
        }
        return seriesSeasonInfo.copy(num, str5, num3, str6, str7, str4);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final Integer getSeasonNumber() {
        return this.seasonNumber;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final String getName() {
        return this.name;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final Integer getEpisodeCount() {
        return this.episodeCount;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final String getAirDate() {
        return this.airDate;
    }

    /* JADX INFO: renamed from: component5, reason: from getter */
    public final String getCover() {
        return this.cover;
    }

    /* JADX INFO: renamed from: component6, reason: from getter */
    public final String getCoverBig() {
        return this.coverBig;
    }

    public final SeriesSeasonInfo copy(Integer seasonNumber, String name, Integer episodeCount, String airDate, String cover, String coverBig) {
        return new SeriesSeasonInfo(seasonNumber, name, episodeCount, airDate, cover, coverBig);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SeriesSeasonInfo)) {
            return false;
        }
        SeriesSeasonInfo seriesSeasonInfo = (SeriesSeasonInfo) other;
        return Intrinsics.areEqual(this.seasonNumber, seriesSeasonInfo.seasonNumber) && Intrinsics.areEqual(this.name, seriesSeasonInfo.name) && Intrinsics.areEqual(this.episodeCount, seriesSeasonInfo.episodeCount) && Intrinsics.areEqual(this.airDate, seriesSeasonInfo.airDate) && Intrinsics.areEqual(this.cover, seriesSeasonInfo.cover) && Intrinsics.areEqual(this.coverBig, seriesSeasonInfo.coverBig);
    }

    public int hashCode() {
        Integer num = this.seasonNumber;
        int iHashCode = (num == null ? 0 : num.hashCode()) * 31;
        String str = this.name;
        int iHashCode2 = (iHashCode + (str == null ? 0 : str.hashCode())) * 31;
        Integer num2 = this.episodeCount;
        int iHashCode3 = (iHashCode2 + (num2 == null ? 0 : num2.hashCode())) * 31;
        String str2 = this.airDate;
        int iHashCode4 = (iHashCode3 + (str2 == null ? 0 : str2.hashCode())) * 31;
        String str3 = this.cover;
        int iHashCode5 = (iHashCode4 + (str3 == null ? 0 : str3.hashCode())) * 31;
        String str4 = this.coverBig;
        return iHashCode5 + (str4 != null ? str4.hashCode() : 0);
    }

    public String toString() {
        return "SeriesSeasonInfo(seasonNumber=" + this.seasonNumber + ", name=" + this.name + ", episodeCount=" + this.episodeCount + ", airDate=" + this.airDate + ", cover=" + this.cover + ", coverBig=" + this.coverBig + ")";
    }

    public SeriesSeasonInfo(Integer num, String str, Integer num2, String str2, String str3, String str4) {
        this.seasonNumber = num;
        this.name = str;
        this.episodeCount = num2;
        this.airDate = str2;
        this.cover = str3;
        this.coverBig = str4;
    }






}

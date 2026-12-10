package com.studio.gpcpro.iptv.model;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.gson.annotations.SerializedName;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SeriesInfo.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class SeriesEpisodeExtraInfo {

    @SerializedName("cover_big")
    private final String coverBig;

    @SerializedName("duration")
    private final String duration;

    @SerializedName("duration_secs")
    private final Integer durationSecs;

    @SerializedName("movie_image")
    private final String movieImage;

    @SerializedName("name")
    private final String name;

    @SerializedName("plot")
    private final String plot;

    @SerializedName("rating")
    private final Double rating;

    public static /* synthetic */ SeriesEpisodeExtraInfo copy$default(SeriesEpisodeExtraInfo seriesEpisodeExtraInfo, String str, String str2, Integer num, String str3, Double d, String str4, String str5, int i, Object obj) {
        if ((i & 1) != 0) {
            str = seriesEpisodeExtraInfo.movieImage;
        }
        if ((i & 2) != 0) {
            str2 = seriesEpisodeExtraInfo.plot;
        }
        String str6 = str2;
        if ((i & 4) != 0) {
            num = seriesEpisodeExtraInfo.durationSecs;
        }
        Integer num2 = num;
        if ((i & 8) != 0) {
            str3 = seriesEpisodeExtraInfo.duration;
        }
        String str7 = str3;
        if ((i & 16) != 0) {
            d = seriesEpisodeExtraInfo.rating;
        }
        Double d2 = d;
        if ((i & 32) != 0) {
            str4 = seriesEpisodeExtraInfo.name;
        }
        String str8 = str4;
        if ((i & 64) != 0) {
            str5 = seriesEpisodeExtraInfo.coverBig;
        }
        return seriesEpisodeExtraInfo.copy(str, str6, num2, str7, d2, str8, str5);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final String getMovieImage() {
        return this.movieImage;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final String getPlot() {
        return this.plot;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final Integer getDurationSecs() {
        return this.durationSecs;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final String getDuration() {
        return this.duration;
    }

    /* JADX INFO: renamed from: component5, reason: from getter */
    public final Double getRating() {
        return this.rating;
    }

    /* JADX INFO: renamed from: component6, reason: from getter */
    public final String getName() {
        return this.name;
    }

    /* JADX INFO: renamed from: component7, reason: from getter */
    public final String getCoverBig() {
        return this.coverBig;
    }

    public final SeriesEpisodeExtraInfo copy(String movieImage, String plot, Integer durationSecs, String duration, Double rating, String name, String coverBig) {
        return new SeriesEpisodeExtraInfo(movieImage, plot, durationSecs, duration, rating, name, coverBig);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SeriesEpisodeExtraInfo)) {
            return false;
        }
        SeriesEpisodeExtraInfo seriesEpisodeExtraInfo = (SeriesEpisodeExtraInfo) other;
        return Intrinsics.areEqual(this.movieImage, seriesEpisodeExtraInfo.movieImage) && Intrinsics.areEqual(this.plot, seriesEpisodeExtraInfo.plot) && Intrinsics.areEqual(this.durationSecs, seriesEpisodeExtraInfo.durationSecs) && Intrinsics.areEqual(this.duration, seriesEpisodeExtraInfo.duration) && Intrinsics.areEqual((Object) this.rating, (Object) seriesEpisodeExtraInfo.rating) && Intrinsics.areEqual(this.name, seriesEpisodeExtraInfo.name) && Intrinsics.areEqual(this.coverBig, seriesEpisodeExtraInfo.coverBig);
    }

    public int hashCode() {
        String str = this.movieImage;
        int iHashCode = (str == null ? 0 : str.hashCode()) * 31;
        String str2 = this.plot;
        int iHashCode2 = (iHashCode + (str2 == null ? 0 : str2.hashCode())) * 31;
        Integer num = this.durationSecs;
        int iHashCode3 = (iHashCode2 + (num == null ? 0 : num.hashCode())) * 31;
        String str3 = this.duration;
        int iHashCode4 = (iHashCode3 + (str3 == null ? 0 : str3.hashCode())) * 31;
        Double d = this.rating;
        int iHashCode5 = (iHashCode4 + (d == null ? 0 : d.hashCode())) * 31;
        String str4 = this.name;
        int iHashCode6 = (iHashCode5 + (str4 == null ? 0 : str4.hashCode())) * 31;
        String str5 = this.coverBig;
        return iHashCode6 + (str5 != null ? str5.hashCode() : 0);
    }

    public String toString() {
        return "SeriesEpisodeExtraInfo(movieImage=" + this.movieImage + ", plot=" + this.plot + ", durationSecs=" + this.durationSecs + ", duration=" + this.duration + ", rating=" + this.rating + ", name=" + this.name + ", coverBig=" + this.coverBig + ")";
    }

    public SeriesEpisodeExtraInfo(String str, String str2, Integer num, String str3, Double d, String str4, String str5) {
        this.movieImage = str;
        this.plot = str2;
        this.durationSecs = num;
        this.duration = str3;
        this.rating = d;
        this.name = str4;
        this.coverBig = str5;
    }







}

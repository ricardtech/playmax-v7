package com.studio.gpcpro.iptv.model;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.gson.annotations.SerializedName;
import com.studio.gpcpro.iptv.ui.vod.EpisodeActivity;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SeriesItem.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class SeriesItem {

    @SerializedName("backdrop_path")
    private final List<String> backdropPath;

    @SerializedName("cast")
    private final String cast;

    @SerializedName("category_id")
    private final String categoryId;

    @SerializedName("cover")
    private final String cover;

    @SerializedName("director")
    private final String director;

    @SerializedName("episode_run_time")
    private final String episodeRunTime;

    @SerializedName("genre")
    private final String genre;

    @SerializedName("last_modified")
    private final String lastModified;

    @SerializedName("name")
    private final String name;

    @SerializedName("num")
    private final Integer num;

    @SerializedName("plot")
    private final String plot;

    @SerializedName("rating")
    private final String rating;

    @SerializedName("rating_5based")
    private final Double rating5based;

    @SerializedName("releaseDate")
    private final String releaseDate;

    @SerializedName(EpisodeActivity.EXTRA_SERIES_ID)
    private final Integer seriesId;

    @SerializedName("youtube_trailer")
    private final String youtubeTrailer;

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final Integer getNum() {
        return this.num;
    }

    /* JADX INFO: renamed from: component10, reason: from getter */
    public final String getLastModified() {
        return this.lastModified;
    }

    /* JADX INFO: renamed from: component11, reason: from getter */
    public final String getRating() {
        return this.rating;
    }

    /* JADX INFO: renamed from: component12, reason: from getter */
    public final Double getRating5based() {
        return this.rating5based;
    }

    public final List<String> component13() {
        return this.backdropPath;
    }

    /* JADX INFO: renamed from: component14, reason: from getter */
    public final String getYoutubeTrailer() {
        return this.youtubeTrailer;
    }

    /* JADX INFO: renamed from: component15, reason: from getter */
    public final String getEpisodeRunTime() {
        return this.episodeRunTime;
    }

    /* JADX INFO: renamed from: component16, reason: from getter */
    public final String getCategoryId() {
        return this.categoryId;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final String getName() {
        return this.name;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final Integer getSeriesId() {
        return this.seriesId;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final String getCover() {
        return this.cover;
    }

    /* JADX INFO: renamed from: component5, reason: from getter */
    public final String getPlot() {
        return this.plot;
    }

    /* JADX INFO: renamed from: component6, reason: from getter */
    public final String getCast() {
        return this.cast;
    }

    /* JADX INFO: renamed from: component7, reason: from getter */
    public final String getDirector() {
        return this.director;
    }

    /* JADX INFO: renamed from: component8, reason: from getter */
    public final String getGenre() {
        return this.genre;
    }

    /* JADX INFO: renamed from: component9, reason: from getter */
    public final String getReleaseDate() {
        return this.releaseDate;
    }

    public final SeriesItem copy(Integer num, String name, Integer seriesId, String cover, String plot, String cast, String director, String genre, String releaseDate, String lastModified, String rating, Double rating5based, List<String> backdropPath, String youtubeTrailer, String episodeRunTime, String categoryId) {
        return new SeriesItem(num, name, seriesId, cover, plot, cast, director, genre, releaseDate, lastModified, rating, rating5based, backdropPath, youtubeTrailer, episodeRunTime, categoryId);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SeriesItem)) {
            return false;
        }
        SeriesItem seriesItem = (SeriesItem) other;
        return Intrinsics.areEqual(this.num, seriesItem.num) && Intrinsics.areEqual(this.name, seriesItem.name) && Intrinsics.areEqual(this.seriesId, seriesItem.seriesId) && Intrinsics.areEqual(this.cover, seriesItem.cover) && Intrinsics.areEqual(this.plot, seriesItem.plot) && Intrinsics.areEqual(this.cast, seriesItem.cast) && Intrinsics.areEqual(this.director, seriesItem.director) && Intrinsics.areEqual(this.genre, seriesItem.genre) && Intrinsics.areEqual(this.releaseDate, seriesItem.releaseDate) && Intrinsics.areEqual(this.lastModified, seriesItem.lastModified) && Intrinsics.areEqual(this.rating, seriesItem.rating) && Intrinsics.areEqual((Object) this.rating5based, (Object) seriesItem.rating5based) && Intrinsics.areEqual(this.backdropPath, seriesItem.backdropPath) && Intrinsics.areEqual(this.youtubeTrailer, seriesItem.youtubeTrailer) && Intrinsics.areEqual(this.episodeRunTime, seriesItem.episodeRunTime) && Intrinsics.areEqual(this.categoryId, seriesItem.categoryId);
    }

    public int hashCode() {
        Integer num = this.num;
        int iHashCode = (num == null ? 0 : num.hashCode()) * 31;
        String str = this.name;
        int iHashCode2 = (iHashCode + (str == null ? 0 : str.hashCode())) * 31;
        Integer num2 = this.seriesId;
        int iHashCode3 = (iHashCode2 + (num2 == null ? 0 : num2.hashCode())) * 31;
        String str2 = this.cover;
        int iHashCode4 = (iHashCode3 + (str2 == null ? 0 : str2.hashCode())) * 31;
        String str3 = this.plot;
        int iHashCode5 = (iHashCode4 + (str3 == null ? 0 : str3.hashCode())) * 31;
        String str4 = this.cast;
        int iHashCode6 = (iHashCode5 + (str4 == null ? 0 : str4.hashCode())) * 31;
        String str5 = this.director;
        int iHashCode7 = (iHashCode6 + (str5 == null ? 0 : str5.hashCode())) * 31;
        String str6 = this.genre;
        int iHashCode8 = (iHashCode7 + (str6 == null ? 0 : str6.hashCode())) * 31;
        String str7 = this.releaseDate;
        int iHashCode9 = (iHashCode8 + (str7 == null ? 0 : str7.hashCode())) * 31;
        String str8 = this.lastModified;
        int iHashCode10 = (iHashCode9 + (str8 == null ? 0 : str8.hashCode())) * 31;
        String str9 = this.rating;
        int iHashCode11 = (iHashCode10 + (str9 == null ? 0 : str9.hashCode())) * 31;
        Double d = this.rating5based;
        int iHashCode12 = (iHashCode11 + (d == null ? 0 : d.hashCode())) * 31;
        List<String> list = this.backdropPath;
        int iHashCode13 = (iHashCode12 + (list == null ? 0 : list.hashCode())) * 31;
        String str10 = this.youtubeTrailer;
        int iHashCode14 = (iHashCode13 + (str10 == null ? 0 : str10.hashCode())) * 31;
        String str11 = this.episodeRunTime;
        int iHashCode15 = (iHashCode14 + (str11 == null ? 0 : str11.hashCode())) * 31;
        String str12 = this.categoryId;
        return iHashCode15 + (str12 != null ? str12.hashCode() : 0);
    }

    public String toString() {
        return "SeriesItem(num=" + this.num + ", name=" + this.name + ", seriesId=" + this.seriesId + ", cover=" + this.cover + ", plot=" + this.plot + ", cast=" + this.cast + ", director=" + this.director + ", genre=" + this.genre + ", releaseDate=" + this.releaseDate + ", lastModified=" + this.lastModified + ", rating=" + this.rating + ", rating5based=" + this.rating5based + ", backdropPath=" + this.backdropPath + ", youtubeTrailer=" + this.youtubeTrailer + ", episodeRunTime=" + this.episodeRunTime + ", categoryId=" + this.categoryId + ")";
    }

    public SeriesItem(Integer num, String str, Integer num2, String str2, String str3, String str4, String str5, String str6, String str7, String str8, String str9, Double d, List<String> list, String str10, String str11, String str12) {
        this.num = num;
        this.name = str;
        this.seriesId = num2;
        this.cover = str2;
        this.plot = str3;
        this.cast = str4;
        this.director = str5;
        this.genre = str6;
        this.releaseDate = str7;
        this.lastModified = str8;
        this.rating = str9;
        this.rating5based = d;
        this.backdropPath = list;
        this.youtubeTrailer = str10;
        this.episodeRunTime = str11;
        this.categoryId = str12;
    }













    public final List<String> getBackdropPath() {
        return this.backdropPath;
    }



}

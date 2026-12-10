package com.studio.gpcpro.iptv.model;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.gson.annotations.SerializedName;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SeriesInfo.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class SeriesInfoData {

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

    @SerializedName("name")
    private final String name;

    @SerializedName("plot")
    private final String plot;

    @SerializedName("rating")
    private final String rating;

    @SerializedName("rating_5based")
    private final Double rating5based;

    @SerializedName("releaseDate")
    private final String releaseDate;

    @SerializedName("tmdb_id")
    private final String tmdbId;

    @SerializedName("youtube_trailer")
    private final String youtubeTrailer;

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final String getName() {
        return this.name;
    }

    public final List<String> component10() {
        return this.backdropPath;
    }

    /* JADX INFO: renamed from: component11, reason: from getter */
    public final String getYoutubeTrailer() {
        return this.youtubeTrailer;
    }

    /* JADX INFO: renamed from: component12, reason: from getter */
    public final String getEpisodeRunTime() {
        return this.episodeRunTime;
    }

    /* JADX INFO: renamed from: component13, reason: from getter */
    public final String getCategoryId() {
        return this.categoryId;
    }

    /* JADX INFO: renamed from: component14, reason: from getter */
    public final String getTmdbId() {
        return this.tmdbId;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final String getCover() {
        return this.cover;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final String getPlot() {
        return this.plot;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final String getCast() {
        return this.cast;
    }

    /* JADX INFO: renamed from: component5, reason: from getter */
    public final String getDirector() {
        return this.director;
    }

    /* JADX INFO: renamed from: component6, reason: from getter */
    public final String getGenre() {
        return this.genre;
    }

    /* JADX INFO: renamed from: component7, reason: from getter */
    public final String getReleaseDate() {
        return this.releaseDate;
    }

    /* JADX INFO: renamed from: component8, reason: from getter */
    public final String getRating() {
        return this.rating;
    }

    /* JADX INFO: renamed from: component9, reason: from getter */
    public final Double getRating5based() {
        return this.rating5based;
    }

    public final SeriesInfoData copy(String name, String cover, String plot, String cast, String director, String genre, String releaseDate, String rating, Double rating5based, List<String> backdropPath, String youtubeTrailer, String episodeRunTime, String categoryId, String tmdbId) {
        return new SeriesInfoData(name, cover, plot, cast, director, genre, releaseDate, rating, rating5based, backdropPath, youtubeTrailer, episodeRunTime, categoryId, tmdbId);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SeriesInfoData)) {
            return false;
        }
        SeriesInfoData seriesInfoData = (SeriesInfoData) other;
        return Intrinsics.areEqual(this.name, seriesInfoData.name) && Intrinsics.areEqual(this.cover, seriesInfoData.cover) && Intrinsics.areEqual(this.plot, seriesInfoData.plot) && Intrinsics.areEqual(this.cast, seriesInfoData.cast) && Intrinsics.areEqual(this.director, seriesInfoData.director) && Intrinsics.areEqual(this.genre, seriesInfoData.genre) && Intrinsics.areEqual(this.releaseDate, seriesInfoData.releaseDate) && Intrinsics.areEqual(this.rating, seriesInfoData.rating) && Intrinsics.areEqual((Object) this.rating5based, (Object) seriesInfoData.rating5based) && Intrinsics.areEqual(this.backdropPath, seriesInfoData.backdropPath) && Intrinsics.areEqual(this.youtubeTrailer, seriesInfoData.youtubeTrailer) && Intrinsics.areEqual(this.episodeRunTime, seriesInfoData.episodeRunTime) && Intrinsics.areEqual(this.categoryId, seriesInfoData.categoryId) && Intrinsics.areEqual(this.tmdbId, seriesInfoData.tmdbId);
    }

    public int hashCode() {
        String str = this.name;
        int iHashCode = (str == null ? 0 : str.hashCode()) * 31;
        String str2 = this.cover;
        int iHashCode2 = (iHashCode + (str2 == null ? 0 : str2.hashCode())) * 31;
        String str3 = this.plot;
        int iHashCode3 = (iHashCode2 + (str3 == null ? 0 : str3.hashCode())) * 31;
        String str4 = this.cast;
        int iHashCode4 = (iHashCode3 + (str4 == null ? 0 : str4.hashCode())) * 31;
        String str5 = this.director;
        int iHashCode5 = (iHashCode4 + (str5 == null ? 0 : str5.hashCode())) * 31;
        String str6 = this.genre;
        int iHashCode6 = (iHashCode5 + (str6 == null ? 0 : str6.hashCode())) * 31;
        String str7 = this.releaseDate;
        int iHashCode7 = (iHashCode6 + (str7 == null ? 0 : str7.hashCode())) * 31;
        String str8 = this.rating;
        int iHashCode8 = (iHashCode7 + (str8 == null ? 0 : str8.hashCode())) * 31;
        Double d = this.rating5based;
        int iHashCode9 = (iHashCode8 + (d == null ? 0 : d.hashCode())) * 31;
        List<String> list = this.backdropPath;
        int iHashCode10 = (iHashCode9 + (list == null ? 0 : list.hashCode())) * 31;
        String str9 = this.youtubeTrailer;
        int iHashCode11 = (iHashCode10 + (str9 == null ? 0 : str9.hashCode())) * 31;
        String str10 = this.episodeRunTime;
        int iHashCode12 = (iHashCode11 + (str10 == null ? 0 : str10.hashCode())) * 31;
        String str11 = this.categoryId;
        int iHashCode13 = (iHashCode12 + (str11 == null ? 0 : str11.hashCode())) * 31;
        String str12 = this.tmdbId;
        return iHashCode13 + (str12 != null ? str12.hashCode() : 0);
    }

    public String toString() {
        return "SeriesInfoData(name=" + this.name + ", cover=" + this.cover + ", plot=" + this.plot + ", cast=" + this.cast + ", director=" + this.director + ", genre=" + this.genre + ", releaseDate=" + this.releaseDate + ", rating=" + this.rating + ", rating5based=" + this.rating5based + ", backdropPath=" + this.backdropPath + ", youtubeTrailer=" + this.youtubeTrailer + ", episodeRunTime=" + this.episodeRunTime + ", categoryId=" + this.categoryId + ", tmdbId=" + this.tmdbId + ")";
    }

    public SeriesInfoData(String str, String str2, String str3, String str4, String str5, String str6, String str7, String str8, Double d, List<String> list, String str9, String str10, String str11, String str12) {
        this.name = str;
        this.cover = str2;
        this.plot = str3;
        this.cast = str4;
        this.director = str5;
        this.genre = str6;
        this.releaseDate = str7;
        this.rating = str8;
        this.rating5based = d;
        this.backdropPath = list;
        this.youtubeTrailer = str9;
        this.episodeRunTime = str10;
        this.categoryId = str11;
        this.tmdbId = str12;
    }










    public final List<String> getBackdropPath() {
        return this.backdropPath;
    }




}

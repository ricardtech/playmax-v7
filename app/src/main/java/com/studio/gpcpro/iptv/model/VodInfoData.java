package com.studio.gpcpro.iptv.model;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.gson.annotations.SerializedName;
import com.studio.gpcpro.iptv.ui.vod.VodDetailsActivity;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: VodInfo.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class VodInfoData {

    @SerializedName("backdrop_path")
    private final List<String> backdropPath;

    @SerializedName("cast")
    private final String cast;

    @SerializedName(VodDetailsActivity.EXTRA_CONTAINER_EXT)
    private final String containerExtension;

    @SerializedName("cover_big")
    private final String coverBig;

    @SerializedName("director")
    private final String director;

    @SerializedName("duration")
    private final String duration;

    @SerializedName("duration_secs")
    private final Integer durationSecs;

    @SerializedName("genre")
    private final String genre;

    @SerializedName("movie_image")
    private final String movieImage;

    @SerializedName("name")
    private final String name;

    @SerializedName("plot")
    private final String plot;

    @SerializedName("rating")
    private final String rating;

    @SerializedName("releasedate")
    private final String releaseDate;

    @SerializedName("title")
    private final String title;

    @SerializedName("tmdb_id")
    private final String tmdbId;

    @SerializedName("youtube_trailer")
    private final String youtubeTrailer;

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final String getName() {
        return this.name;
    }

    /* JADX INFO: renamed from: component10, reason: from getter */
    public final String getRating() {
        return this.rating;
    }

    /* JADX INFO: renamed from: component11, reason: from getter */
    public final String getDuration() {
        return this.duration;
    }

    /* JADX INFO: renamed from: component12, reason: from getter */
    public final Integer getDurationSecs() {
        return this.durationSecs;
    }

    public final List<String> component13() {
        return this.backdropPath;
    }

    /* JADX INFO: renamed from: component14, reason: from getter */
    public final String getYoutubeTrailer() {
        return this.youtubeTrailer;
    }

    /* JADX INFO: renamed from: component15, reason: from getter */
    public final String getTmdbId() {
        return this.tmdbId;
    }

    /* JADX INFO: renamed from: component16, reason: from getter */
    public final String getContainerExtension() {
        return this.containerExtension;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final String getTitle() {
        return this.title;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final String getMovieImage() {
        return this.movieImage;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final String getCoverBig() {
        return this.coverBig;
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

    public final VodInfoData copy(String name, String title, String movieImage, String coverBig, String plot, String cast, String director, String genre, String releaseDate, String rating, String duration, Integer durationSecs, List<String> backdropPath, String youtubeTrailer, String tmdbId, String containerExtension) {
        return new VodInfoData(name, title, movieImage, coverBig, plot, cast, director, genre, releaseDate, rating, duration, durationSecs, backdropPath, youtubeTrailer, tmdbId, containerExtension);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof VodInfoData)) {
            return false;
        }
        VodInfoData vodInfoData = (VodInfoData) other;
        return Intrinsics.areEqual(this.name, vodInfoData.name) && Intrinsics.areEqual(this.title, vodInfoData.title) && Intrinsics.areEqual(this.movieImage, vodInfoData.movieImage) && Intrinsics.areEqual(this.coverBig, vodInfoData.coverBig) && Intrinsics.areEqual(this.plot, vodInfoData.plot) && Intrinsics.areEqual(this.cast, vodInfoData.cast) && Intrinsics.areEqual(this.director, vodInfoData.director) && Intrinsics.areEqual(this.genre, vodInfoData.genre) && Intrinsics.areEqual(this.releaseDate, vodInfoData.releaseDate) && Intrinsics.areEqual(this.rating, vodInfoData.rating) && Intrinsics.areEqual(this.duration, vodInfoData.duration) && Intrinsics.areEqual(this.durationSecs, vodInfoData.durationSecs) && Intrinsics.areEqual(this.backdropPath, vodInfoData.backdropPath) && Intrinsics.areEqual(this.youtubeTrailer, vodInfoData.youtubeTrailer) && Intrinsics.areEqual(this.tmdbId, vodInfoData.tmdbId) && Intrinsics.areEqual(this.containerExtension, vodInfoData.containerExtension);
    }

    public int hashCode() {
        String str = this.name;
        int iHashCode = (str == null ? 0 : str.hashCode()) * 31;
        String str2 = this.title;
        int iHashCode2 = (iHashCode + (str2 == null ? 0 : str2.hashCode())) * 31;
        String str3 = this.movieImage;
        int iHashCode3 = (iHashCode2 + (str3 == null ? 0 : str3.hashCode())) * 31;
        String str4 = this.coverBig;
        int iHashCode4 = (iHashCode3 + (str4 == null ? 0 : str4.hashCode())) * 31;
        String str5 = this.plot;
        int iHashCode5 = (iHashCode4 + (str5 == null ? 0 : str5.hashCode())) * 31;
        String str6 = this.cast;
        int iHashCode6 = (iHashCode5 + (str6 == null ? 0 : str6.hashCode())) * 31;
        String str7 = this.director;
        int iHashCode7 = (iHashCode6 + (str7 == null ? 0 : str7.hashCode())) * 31;
        String str8 = this.genre;
        int iHashCode8 = (iHashCode7 + (str8 == null ? 0 : str8.hashCode())) * 31;
        String str9 = this.releaseDate;
        int iHashCode9 = (iHashCode8 + (str9 == null ? 0 : str9.hashCode())) * 31;
        String str10 = this.rating;
        int iHashCode10 = (iHashCode9 + (str10 == null ? 0 : str10.hashCode())) * 31;
        String str11 = this.duration;
        int iHashCode11 = (iHashCode10 + (str11 == null ? 0 : str11.hashCode())) * 31;
        Integer num = this.durationSecs;
        int iHashCode12 = (iHashCode11 + (num == null ? 0 : num.hashCode())) * 31;
        List<String> list = this.backdropPath;
        int iHashCode13 = (iHashCode12 + (list == null ? 0 : list.hashCode())) * 31;
        String str12 = this.youtubeTrailer;
        int iHashCode14 = (iHashCode13 + (str12 == null ? 0 : str12.hashCode())) * 31;
        String str13 = this.tmdbId;
        int iHashCode15 = (iHashCode14 + (str13 == null ? 0 : str13.hashCode())) * 31;
        String str14 = this.containerExtension;
        return iHashCode15 + (str14 != null ? str14.hashCode() : 0);
    }

    public String toString() {
        return "VodInfoData(name=" + this.name + ", title=" + this.title + ", movieImage=" + this.movieImage + ", coverBig=" + this.coverBig + ", plot=" + this.plot + ", cast=" + this.cast + ", director=" + this.director + ", genre=" + this.genre + ", releaseDate=" + this.releaseDate + ", rating=" + this.rating + ", duration=" + this.duration + ", durationSecs=" + this.durationSecs + ", backdropPath=" + this.backdropPath + ", youtubeTrailer=" + this.youtubeTrailer + ", tmdbId=" + this.tmdbId + ", containerExtension=" + this.containerExtension + ")";
    }

    public VodInfoData(String str, String str2, String str3, String str4, String str5, String str6, String str7, String str8, String str9, String str10, String str11, Integer num, List<String> list, String str12, String str13, String str14) {
        this.name = str;
        this.title = str2;
        this.movieImage = str3;
        this.coverBig = str4;
        this.plot = str5;
        this.cast = str6;
        this.director = str7;
        this.genre = str8;
        this.releaseDate = str9;
        this.rating = str10;
        this.duration = str11;
        this.durationSecs = num;
        this.backdropPath = list;
        this.youtubeTrailer = str12;
        this.tmdbId = str13;
        this.containerExtension = str14;
    }













    public final List<String> getBackdropPath() {
        return this.backdropPath;
    }



}

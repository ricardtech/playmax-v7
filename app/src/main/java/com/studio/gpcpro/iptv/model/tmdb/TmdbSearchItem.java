package com.studio.gpcpro.iptv.model.tmdb;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.gson.annotations.SerializedName;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TmdbModels.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class TmdbSearchItem {

    @SerializedName("backdrop_path")
    private final String backdropPath;

    @SerializedName("first_air_date")
    private final String firstAirDate;

    @SerializedName("id")
    private final int id;

    @SerializedName("name")
    private final String name;

    @SerializedName("overview")
    private final String overview;

    @SerializedName("poster_path")
    private final String posterPath;

    @SerializedName("release_date")
    private final String releaseDate;

    @SerializedName("title")
    private final String title;

    @SerializedName("vote_average")
    private final Double voteAverage;

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final int getId() {
        return this.id;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final String getTitle() {
        return this.title;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final String getName() {
        return this.name;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final String getPosterPath() {
        return this.posterPath;
    }

    /* JADX INFO: renamed from: component5, reason: from getter */
    public final String getBackdropPath() {
        return this.backdropPath;
    }

    /* JADX INFO: renamed from: component6, reason: from getter */
    public final String getOverview() {
        return this.overview;
    }

    /* JADX INFO: renamed from: component7, reason: from getter */
    public final Double getVoteAverage() {
        return this.voteAverage;
    }

    /* JADX INFO: renamed from: component8, reason: from getter */
    public final String getReleaseDate() {
        return this.releaseDate;
    }

    /* JADX INFO: renamed from: component9, reason: from getter */
    public final String getFirstAirDate() {
        return this.firstAirDate;
    }

    public final TmdbSearchItem copy(int id, String title, String name, String posterPath, String backdropPath, String overview, Double voteAverage, String releaseDate, String firstAirDate) {
        return new TmdbSearchItem(id, title, name, posterPath, backdropPath, overview, voteAverage, releaseDate, firstAirDate);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TmdbSearchItem)) {
            return false;
        }
        TmdbSearchItem tmdbSearchItem = (TmdbSearchItem) other;
        return this.id == tmdbSearchItem.id && Intrinsics.areEqual(this.title, tmdbSearchItem.title) && Intrinsics.areEqual(this.name, tmdbSearchItem.name) && Intrinsics.areEqual(this.posterPath, tmdbSearchItem.posterPath) && Intrinsics.areEqual(this.backdropPath, tmdbSearchItem.backdropPath) && Intrinsics.areEqual(this.overview, tmdbSearchItem.overview) && Intrinsics.areEqual((Object) this.voteAverage, (Object) tmdbSearchItem.voteAverage) && Intrinsics.areEqual(this.releaseDate, tmdbSearchItem.releaseDate) && Intrinsics.areEqual(this.firstAirDate, tmdbSearchItem.firstAirDate);
    }

    public int hashCode() {
        int i = this.id * 31;
        String str = this.title;
        int iHashCode = (i + (str == null ? 0 : str.hashCode())) * 31;
        String str2 = this.name;
        int iHashCode2 = (iHashCode + (str2 == null ? 0 : str2.hashCode())) * 31;
        String str3 = this.posterPath;
        int iHashCode3 = (iHashCode2 + (str3 == null ? 0 : str3.hashCode())) * 31;
        String str4 = this.backdropPath;
        int iHashCode4 = (iHashCode3 + (str4 == null ? 0 : str4.hashCode())) * 31;
        String str5 = this.overview;
        int iHashCode5 = (iHashCode4 + (str5 == null ? 0 : str5.hashCode())) * 31;
        Double d = this.voteAverage;
        int iHashCode6 = (iHashCode5 + (d == null ? 0 : d.hashCode())) * 31;
        String str6 = this.releaseDate;
        int iHashCode7 = (iHashCode6 + (str6 == null ? 0 : str6.hashCode())) * 31;
        String str7 = this.firstAirDate;
        return iHashCode7 + (str7 != null ? str7.hashCode() : 0);
    }

    public String toString() {
        return "TmdbSearchItem(id=" + this.id + ", title=" + this.title + ", name=" + this.name + ", posterPath=" + this.posterPath + ", backdropPath=" + this.backdropPath + ", overview=" + this.overview + ", voteAverage=" + this.voteAverage + ", releaseDate=" + this.releaseDate + ", firstAirDate=" + this.firstAirDate + ")";
    }

    public TmdbSearchItem(int i, String str, String str2, String str3, String str4, String str5, Double d, String str6, String str7) {
        this.id = i;
        this.title = str;
        this.name = str2;
        this.posterPath = str3;
        this.backdropPath = str4;
        this.overview = str5;
        this.voteAverage = d;
        this.releaseDate = str6;
        this.firstAirDate = str7;
    }










    public final String getDisplayTitle() {
        String str = this.title;
        if (str != null) {
            return str;
        }
        String str2 = this.name;
        return str2 == null ? "" : str2;
    }
}

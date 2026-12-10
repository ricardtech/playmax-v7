package com.studio.gpcpro.iptv.model.tmdb;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.gson.annotations.SerializedName;
import java.util.Arrays;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: TmdbModels.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class TmdbPersonCastItem {

    @SerializedName("character")
    private final String character;

    @SerializedName("first_air_date")
    private final String firstAirDate;

    @SerializedName("id")
    private final int id;

    @SerializedName("media_type")
    private final String mediaType;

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

    /* JADX INFO: renamed from: component10, reason: from getter */
    public final String getOverview() {
        return this.overview;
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
    public final String getMediaType() {
        return this.mediaType;
    }

    /* JADX INFO: renamed from: component5, reason: from getter */
    public final String getCharacter() {
        return this.character;
    }

    /* JADX INFO: renamed from: component6, reason: from getter */
    public final String getPosterPath() {
        return this.posterPath;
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

    public final TmdbPersonCastItem copy(int id, String title, String name, String mediaType, String character, String posterPath, Double voteAverage, String releaseDate, String firstAirDate, String overview) {
        return new TmdbPersonCastItem(id, title, name, mediaType, character, posterPath, voteAverage, releaseDate, firstAirDate, overview);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TmdbPersonCastItem)) {
            return false;
        }
        TmdbPersonCastItem tmdbPersonCastItem = (TmdbPersonCastItem) other;
        return this.id == tmdbPersonCastItem.id && Intrinsics.areEqual(this.title, tmdbPersonCastItem.title) && Intrinsics.areEqual(this.name, tmdbPersonCastItem.name) && Intrinsics.areEqual(this.mediaType, tmdbPersonCastItem.mediaType) && Intrinsics.areEqual(this.character, tmdbPersonCastItem.character) && Intrinsics.areEqual(this.posterPath, tmdbPersonCastItem.posterPath) && Intrinsics.areEqual((Object) this.voteAverage, (Object) tmdbPersonCastItem.voteAverage) && Intrinsics.areEqual(this.releaseDate, tmdbPersonCastItem.releaseDate) && Intrinsics.areEqual(this.firstAirDate, tmdbPersonCastItem.firstAirDate) && Intrinsics.areEqual(this.overview, tmdbPersonCastItem.overview);
    }

    public int hashCode() {
        int i = this.id * 31;
        String str = this.title;
        int iHashCode = (i + (str == null ? 0 : str.hashCode())) * 31;
        String str2 = this.name;
        int iHashCode2 = (iHashCode + (str2 == null ? 0 : str2.hashCode())) * 31;
        String str3 = this.mediaType;
        int iHashCode3 = (iHashCode2 + (str3 == null ? 0 : str3.hashCode())) * 31;
        String str4 = this.character;
        int iHashCode4 = (iHashCode3 + (str4 == null ? 0 : str4.hashCode())) * 31;
        String str5 = this.posterPath;
        int iHashCode5 = (iHashCode4 + (str5 == null ? 0 : str5.hashCode())) * 31;
        Double d = this.voteAverage;
        int iHashCode6 = (iHashCode5 + (d == null ? 0 : d.hashCode())) * 31;
        String str6 = this.releaseDate;
        int iHashCode7 = (iHashCode6 + (str6 == null ? 0 : str6.hashCode())) * 31;
        String str7 = this.firstAirDate;
        int iHashCode8 = (iHashCode7 + (str7 == null ? 0 : str7.hashCode())) * 31;
        String str8 = this.overview;
        return iHashCode8 + (str8 != null ? str8.hashCode() : 0);
    }

    public String toString() {
        return "TmdbPersonCastItem(id=" + this.id + ", title=" + this.title + ", name=" + this.name + ", mediaType=" + this.mediaType + ", character=" + this.character + ", posterPath=" + this.posterPath + ", voteAverage=" + this.voteAverage + ", releaseDate=" + this.releaseDate + ", firstAirDate=" + this.firstAirDate + ", overview=" + this.overview + ")";
    }

    public TmdbPersonCastItem(int i, String str, String str2, String str3, String str4, String str5, Double d, String str6, String str7, String str8) {
        this.id = i;
        this.title = str;
        this.name = str2;
        this.mediaType = str3;
        this.character = str4;
        this.posterPath = str5;
        this.voteAverage = d;
        this.releaseDate = str6;
        this.firstAirDate = str7;
        this.overview = str8;
    }











    public final String getDisplayTitle() {
        String str = this.title;
        if (str != null) {
            return str;
        }
        String str2 = this.name;
        return str2 == null ? "" : str2;
    }

    public final boolean isMovie() {
        return Intrinsics.areEqual(this.mediaType, "movie");
    }

    public final String getMediaTypeLabel() {
        return isMovie() ? "FILME" : "SÉRIE";
    }

    public final String getYear() {
        String str = this.releaseDate;
        if (str == null && (str = this.firstAirDate) == null) {
            str = "";
        }
        return str.length() >= 4 ? StringsKt.take(str, 4) : "";
    }

    public final String getRatingFormatted() {
        Double d = this.voteAverage;
        double dDoubleValue = d != null ? d.doubleValue() : 0.0d;
        if (dDoubleValue <= 0.0d) {
            return "";
        }
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        String str = String.format("%.1f", Arrays.copyOf(new Object[]{Double.valueOf(dDoubleValue)}, 1));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        return str;
    }
}

package com.studio.gpcpro.iptv.model.tmdb;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.gson.annotations.SerializedName;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TmdbModels.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class TmdbMovieDetails {

    @SerializedName("credits")
    private final TmdbCredits credits;

    @SerializedName("id")
    private final int id;

    @SerializedName("overview")
    private final String overview;

    @SerializedName("title")
    private final String title;

    public static /* synthetic */ TmdbMovieDetails copy$default(TmdbMovieDetails tmdbMovieDetails, int i, String str, String str2, TmdbCredits tmdbCredits, int i2, Object obj) {
        if ((i2 & 1) != 0) {
            i = tmdbMovieDetails.id;
        }
        if ((i2 & 2) != 0) {
            str = tmdbMovieDetails.title;
        }
        if ((i2 & 4) != 0) {
            str2 = tmdbMovieDetails.overview;
        }
        if ((i2 & 8) != 0) {
            tmdbCredits = tmdbMovieDetails.credits;
        }
        return tmdbMovieDetails.copy(i, str, str2, tmdbCredits);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final int getId() {
        return this.id;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final String getTitle() {
        return this.title;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final String getOverview() {
        return this.overview;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final TmdbCredits getCredits() {
        return this.credits;
    }

    public final TmdbMovieDetails copy(int id, String title, String overview, TmdbCredits credits) {
        return new TmdbMovieDetails(id, title, overview, credits);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TmdbMovieDetails)) {
            return false;
        }
        TmdbMovieDetails tmdbMovieDetails = (TmdbMovieDetails) other;
        return this.id == tmdbMovieDetails.id && Intrinsics.areEqual(this.title, tmdbMovieDetails.title) && Intrinsics.areEqual(this.overview, tmdbMovieDetails.overview) && Intrinsics.areEqual(this.credits, tmdbMovieDetails.credits);
    }

    public int hashCode() {
        int i = this.id * 31;
        String str = this.title;
        int iHashCode = (i + (str == null ? 0 : str.hashCode())) * 31;
        String str2 = this.overview;
        int iHashCode2 = (iHashCode + (str2 == null ? 0 : str2.hashCode())) * 31;
        TmdbCredits tmdbCredits = this.credits;
        return iHashCode2 + (tmdbCredits != null ? tmdbCredits.hashCode() : 0);
    }

    public String toString() {
        return "TmdbMovieDetails(id=" + this.id + ", title=" + this.title + ", overview=" + this.overview + ", credits=" + this.credits + ")";
    }

    public TmdbMovieDetails(int i, String str, String str2, TmdbCredits tmdbCredits) {
        this.id = i;
        this.title = str;
        this.overview = str2;
        this.credits = tmdbCredits;
    }




}

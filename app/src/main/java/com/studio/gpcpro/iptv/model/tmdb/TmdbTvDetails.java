package com.studio.gpcpro.iptv.model.tmdb;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.gson.annotations.SerializedName;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TmdbModels.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class TmdbTvDetails {

    @SerializedName("credits")
    private final TmdbCredits credits;

    @SerializedName("id")
    private final int id;

    @SerializedName("name")
    private final String name;

    @SerializedName("overview")
    private final String overview;

    public static /* synthetic */ TmdbTvDetails copy$default(TmdbTvDetails tmdbTvDetails, int i, String str, String str2, TmdbCredits tmdbCredits, int i2, Object obj) {
        if ((i2 & 1) != 0) {
            i = tmdbTvDetails.id;
        }
        if ((i2 & 2) != 0) {
            str = tmdbTvDetails.name;
        }
        if ((i2 & 4) != 0) {
            str2 = tmdbTvDetails.overview;
        }
        if ((i2 & 8) != 0) {
            tmdbCredits = tmdbTvDetails.credits;
        }
        return tmdbTvDetails.copy(i, str, str2, tmdbCredits);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final int getId() {
        return this.id;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final String getName() {
        return this.name;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final String getOverview() {
        return this.overview;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final TmdbCredits getCredits() {
        return this.credits;
    }

    public final TmdbTvDetails copy(int id, String name, String overview, TmdbCredits credits) {
        return new TmdbTvDetails(id, name, overview, credits);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TmdbTvDetails)) {
            return false;
        }
        TmdbTvDetails tmdbTvDetails = (TmdbTvDetails) other;
        return this.id == tmdbTvDetails.id && Intrinsics.areEqual(this.name, tmdbTvDetails.name) && Intrinsics.areEqual(this.overview, tmdbTvDetails.overview) && Intrinsics.areEqual(this.credits, tmdbTvDetails.credits);
    }

    public int hashCode() {
        int i = this.id * 31;
        String str = this.name;
        int iHashCode = (i + (str == null ? 0 : str.hashCode())) * 31;
        String str2 = this.overview;
        int iHashCode2 = (iHashCode + (str2 == null ? 0 : str2.hashCode())) * 31;
        TmdbCredits tmdbCredits = this.credits;
        return iHashCode2 + (tmdbCredits != null ? tmdbCredits.hashCode() : 0);
    }

    public String toString() {
        return "TmdbTvDetails(id=" + this.id + ", name=" + this.name + ", overview=" + this.overview + ", credits=" + this.credits + ")";
    }

    public TmdbTvDetails(int i, String str, String str2, TmdbCredits tmdbCredits) {
        this.id = i;
        this.name = str;
        this.overview = str2;
        this.credits = tmdbCredits;
    }




}

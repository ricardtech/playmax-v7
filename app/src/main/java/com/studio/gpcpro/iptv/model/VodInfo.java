package com.studio.gpcpro.iptv.model;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.gson.annotations.SerializedName;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: VodInfo.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class VodInfo {

    @SerializedName("info")
    private final VodInfoData info;

    @SerializedName("movie_data")
    private final VodMovieData movieData;

    public static /* synthetic */ VodInfo copy$default(VodInfo vodInfo, VodInfoData vodInfoData, VodMovieData vodMovieData, int i, Object obj) {
        if ((i & 1) != 0) {
            vodInfoData = vodInfo.info;
        }
        if ((i & 2) != 0) {
            vodMovieData = vodInfo.movieData;
        }
        return vodInfo.copy(vodInfoData, vodMovieData);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final VodInfoData getInfo() {
        return this.info;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final VodMovieData getMovieData() {
        return this.movieData;
    }

    public final VodInfo copy(VodInfoData info, VodMovieData movieData) {
        return new VodInfo(info, movieData);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof VodInfo)) {
            return false;
        }
        VodInfo vodInfo = (VodInfo) other;
        return Intrinsics.areEqual(this.info, vodInfo.info) && Intrinsics.areEqual(this.movieData, vodInfo.movieData);
    }

    public int hashCode() {
        VodInfoData vodInfoData = this.info;
        int iHashCode = (vodInfoData == null ? 0 : vodInfoData.hashCode()) * 31;
        VodMovieData vodMovieData = this.movieData;
        return iHashCode + (vodMovieData != null ? vodMovieData.hashCode() : 0);
    }

    public String toString() {
        return "VodInfo(info=" + this.info + ", movieData=" + this.movieData + ")";
    }

    public VodInfo(VodInfoData vodInfoData, VodMovieData vodMovieData) {
        this.info = vodInfoData;
        this.movieData = vodMovieData;
    }


}

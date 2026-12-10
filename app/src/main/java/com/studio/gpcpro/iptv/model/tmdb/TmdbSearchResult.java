package com.studio.gpcpro.iptv.model.tmdb;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.gson.annotations.SerializedName;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TmdbModels.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class TmdbSearchResult {

    @SerializedName("results")
    private final List<TmdbSearchItem> results;

    @SerializedName("total_results")
    private final Integer totalResults;

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ TmdbSearchResult copy$default(TmdbSearchResult tmdbSearchResult, List list, Integer num, int i, Object obj) {
        if ((i & 1) != 0) {
            list = tmdbSearchResult.results;
        }
        if ((i & 2) != 0) {
            num = tmdbSearchResult.totalResults;
        }
        return tmdbSearchResult.copy(list, num);
    }

    public final List<TmdbSearchItem> component1() {
        return this.results;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final Integer getTotalResults() {
        return this.totalResults;
    }

    public final TmdbSearchResult copy(List<TmdbSearchItem> results, Integer totalResults) {
        return new TmdbSearchResult(results, totalResults);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TmdbSearchResult)) {
            return false;
        }
        TmdbSearchResult tmdbSearchResult = (TmdbSearchResult) other;
        return Intrinsics.areEqual(this.results, tmdbSearchResult.results) && Intrinsics.areEqual(this.totalResults, tmdbSearchResult.totalResults);
    }

    public int hashCode() {
        List<TmdbSearchItem> list = this.results;
        int iHashCode = (list == null ? 0 : list.hashCode()) * 31;
        Integer num = this.totalResults;
        return iHashCode + (num != null ? num.hashCode() : 0);
    }

    public String toString() {
        return "TmdbSearchResult(results=" + this.results + ", totalResults=" + this.totalResults + ")";
    }

    public TmdbSearchResult(List<TmdbSearchItem> list, Integer num) {
        this.results = list;
        this.totalResults = num;
    }

    public final List<TmdbSearchItem> getResults() {
        return this.results;
    }

}

package com.studio.gpcpro.iptv.model.tmdb;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.gson.annotations.SerializedName;
import java.util.Comparator;
import java.util.List;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TmdbModels.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class TmdbPersonCredits {

    @SerializedName("cast")
    private final List<TmdbPersonCastItem> cast;

    @SerializedName("id")
    private final Integer personId;

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ TmdbPersonCredits copy$default(TmdbPersonCredits tmdbPersonCredits, List list, Integer num, int i, Object obj) {
        if ((i & 1) != 0) {
            list = tmdbPersonCredits.cast;
        }
        if ((i & 2) != 0) {
            num = tmdbPersonCredits.personId;
        }
        return tmdbPersonCredits.copy(list, num);
    }

    public final List<TmdbPersonCastItem> component1() {
        return this.cast;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final Integer getPersonId() {
        return this.personId;
    }

    public final TmdbPersonCredits copy(List<TmdbPersonCastItem> cast, Integer personId) {
        return new TmdbPersonCredits(cast, personId);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TmdbPersonCredits)) {
            return false;
        }
        TmdbPersonCredits tmdbPersonCredits = (TmdbPersonCredits) other;
        return Intrinsics.areEqual(this.cast, tmdbPersonCredits.cast) && Intrinsics.areEqual(this.personId, tmdbPersonCredits.personId);
    }

    public int hashCode() {
        List<TmdbPersonCastItem> list = this.cast;
        int iHashCode = (list == null ? 0 : list.hashCode()) * 31;
        Integer num = this.personId;
        return iHashCode + (num != null ? num.hashCode() : 0);
    }

    public String toString() {
        return "TmdbPersonCredits(cast=" + this.cast + ", personId=" + this.personId + ")";
    }

    public TmdbPersonCredits(List<TmdbPersonCastItem> list, Integer num) {
        this.cast = list;
        this.personId = num;
    }

    public final List<TmdbPersonCastItem> getCast() {
        return this.cast;
    }


    public final List<TmdbPersonCastItem> getSortedItems() {
        List<TmdbPersonCastItem> listSortedWith;
        List<TmdbPersonCastItem> list = this.cast;
        return (list == null || (listSortedWith = CollectionsKt.sortedWith(list, new Comparator() { // from class: com.studio.gpcpro.iptv.model.tmdb.TmdbPersonCredits$getSortedItems$$inlined$sortedByDescending$1
            /* JADX WARN: Multi-variable type inference failed */
            @Override // java.util.Comparator
            public final int compare(Object t, Object t2) {
                Double voteAverage = ((TmdbPersonCastItem) t2).getVoteAverage();
                Double dValueOf = Double.valueOf(voteAverage != null ? voteAverage.doubleValue() : 0.0d);
                Double voteAverage2 = ((TmdbPersonCastItem) t).getVoteAverage();
                return ComparisonsKt.compareValues(dValueOf, Double.valueOf(voteAverage2 != null ? voteAverage2.doubleValue() : 0.0d));
            }
        })) == null) ? CollectionsKt.emptyList() : listSortedWith;
    }
}

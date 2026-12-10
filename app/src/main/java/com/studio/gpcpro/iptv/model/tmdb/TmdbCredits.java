package com.studio.gpcpro.iptv.model.tmdb;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.gson.annotations.SerializedName;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TmdbModels.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class TmdbCredits {

    @SerializedName("cast")
    private final List<TmdbCastMember> cast;

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ TmdbCredits copy$default(TmdbCredits tmdbCredits, List list, int i, Object obj) {
        if ((i & 1) != 0) {
            list = tmdbCredits.cast;
        }
        return tmdbCredits.copy(list);
    }

    public final List<TmdbCastMember> component1() {
        return this.cast;
    }

    public final TmdbCredits copy(List<TmdbCastMember> cast) {
        return new TmdbCredits(cast);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        return (other instanceof TmdbCredits) && Intrinsics.areEqual(this.cast, ((TmdbCredits) other).cast);
    }

    public int hashCode() {
        List<TmdbCastMember> list = this.cast;
        if (list == null) {
            return 0;
        }
        return list.hashCode();
    }

    public String toString() {
        return "TmdbCredits(cast=" + this.cast + ")";
    }

    public TmdbCredits(List<TmdbCastMember> list) {
        this.cast = list;
    }

    public final List<TmdbCastMember> getCast() {
        return this.cast;
    }
}

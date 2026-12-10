package com.studio.gpcpro.iptv.model;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.gson.annotations.SerializedName;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: EpgProgram.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class EpgListings {

    @SerializedName("epg_listings")
    private final List<EpgProgram> epgListings;

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ EpgListings copy$default(EpgListings epgListings, List list, int i, Object obj) {
        if ((i & 1) != 0) {
            list = epgListings.epgListings;
        }
        return epgListings.copy(list);
    }

    public final List<EpgProgram> component1() {
        return this.epgListings;
    }

    public final EpgListings copy(List<EpgProgram> epgListings) {
        return new EpgListings(epgListings);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        return (other instanceof EpgListings) && Intrinsics.areEqual(this.epgListings, ((EpgListings) other).epgListings);
    }

    public int hashCode() {
        List<EpgProgram> list = this.epgListings;
        if (list == null) {
            return 0;
        }
        return list.hashCode();
    }

    public String toString() {
        return "EpgListings(epgListings=" + this.epgListings + ")";
    }

    public EpgListings(List<EpgProgram> list) {
        this.epgListings = list;
    }

    public final List<EpgProgram> getEpgListings() {
        return this.epgListings;
    }
}

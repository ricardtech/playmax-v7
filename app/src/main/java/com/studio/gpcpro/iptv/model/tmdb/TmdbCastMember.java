package com.studio.gpcpro.iptv.model.tmdb;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.gson.annotations.SerializedName;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TmdbModels.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class TmdbCastMember {

    @SerializedName("character")
    private final String character;

    @SerializedName("id")
    private final int id;

    @SerializedName("name")
    private final String name;

    @SerializedName("order")
    private final Integer order;

    @SerializedName("profile_path")
    private final String profilePath;

    public static /* synthetic */ TmdbCastMember copy$default(TmdbCastMember tmdbCastMember, int i, String str, String str2, String str3, Integer num, int i2, Object obj) {
        if ((i2 & 1) != 0) {
            i = tmdbCastMember.id;
        }
        if ((i2 & 2) != 0) {
            str = tmdbCastMember.name;
        }
        String str4 = str;
        if ((i2 & 4) != 0) {
            str2 = tmdbCastMember.character;
        }
        String str5 = str2;
        if ((i2 & 8) != 0) {
            str3 = tmdbCastMember.profilePath;
        }
        String str6 = str3;
        if ((i2 & 16) != 0) {
            num = tmdbCastMember.order;
        }
        return tmdbCastMember.copy(i, str4, str5, str6, num);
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
    public final String getCharacter() {
        return this.character;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final String getProfilePath() {
        return this.profilePath;
    }

    /* JADX INFO: renamed from: component5, reason: from getter */
    public final Integer getOrder() {
        return this.order;
    }

    public final TmdbCastMember copy(int id, String name, String character, String profilePath, Integer order) {
        return new TmdbCastMember(id, name, character, profilePath, order);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TmdbCastMember)) {
            return false;
        }
        TmdbCastMember tmdbCastMember = (TmdbCastMember) other;
        return this.id == tmdbCastMember.id && Intrinsics.areEqual(this.name, tmdbCastMember.name) && Intrinsics.areEqual(this.character, tmdbCastMember.character) && Intrinsics.areEqual(this.profilePath, tmdbCastMember.profilePath) && Intrinsics.areEqual(this.order, tmdbCastMember.order);
    }

    public int hashCode() {
        int i = this.id * 31;
        String str = this.name;
        int iHashCode = (i + (str == null ? 0 : str.hashCode())) * 31;
        String str2 = this.character;
        int iHashCode2 = (iHashCode + (str2 == null ? 0 : str2.hashCode())) * 31;
        String str3 = this.profilePath;
        int iHashCode3 = (iHashCode2 + (str3 == null ? 0 : str3.hashCode())) * 31;
        Integer num = this.order;
        return iHashCode3 + (num != null ? num.hashCode() : 0);
    }

    public String toString() {
        return "TmdbCastMember(id=" + this.id + ", name=" + this.name + ", character=" + this.character + ", profilePath=" + this.profilePath + ", order=" + this.order + ")";
    }

    public TmdbCastMember(int i, String str, String str2, String str3, Integer num) {
        this.id = i;
        this.name = str;
        this.character = str2;
        this.profilePath = str3;
        this.order = num;
    }





}

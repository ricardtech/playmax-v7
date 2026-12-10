package com.studio.gpcpro.iptv.model;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.gson.annotations.SerializedName;
import com.studio.gpcpro.iptv.ui.vod.VodDetailsActivity;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: VodInfo.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class VodMovieData {

    @SerializedName("added")
    private final String added;

    @SerializedName("category_id")
    private final String categoryId;

    @SerializedName(VodDetailsActivity.EXTRA_CONTAINER_EXT)
    private final String containerExtension;

    @SerializedName("custom_sid")
    private final String customSid;

    @SerializedName("direct_source")
    private final String directSource;

    @SerializedName("name")
    private final String name;

    @SerializedName("stream_id")
    private final Integer streamId;

    public static /* synthetic */ VodMovieData copy$default(VodMovieData vodMovieData, Integer num, String str, String str2, String str3, String str4, String str5, String str6, int i, Object obj) {
        if ((i & 1) != 0) {
            num = vodMovieData.streamId;
        }
        if ((i & 2) != 0) {
            str = vodMovieData.name;
        }
        String str7 = str;
        if ((i & 4) != 0) {
            str2 = vodMovieData.added;
        }
        String str8 = str2;
        if ((i & 8) != 0) {
            str3 = vodMovieData.categoryId;
        }
        String str9 = str3;
        if ((i & 16) != 0) {
            str4 = vodMovieData.containerExtension;
        }
        String str10 = str4;
        if ((i & 32) != 0) {
            str5 = vodMovieData.customSid;
        }
        String str11 = str5;
        if ((i & 64) != 0) {
            str6 = vodMovieData.directSource;
        }
        return vodMovieData.copy(num, str7, str8, str9, str10, str11, str6);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final Integer getStreamId() {
        return this.streamId;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final String getName() {
        return this.name;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final String getAdded() {
        return this.added;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final String getCategoryId() {
        return this.categoryId;
    }

    /* JADX INFO: renamed from: component5, reason: from getter */
    public final String getContainerExtension() {
        return this.containerExtension;
    }

    /* JADX INFO: renamed from: component6, reason: from getter */
    public final String getCustomSid() {
        return this.customSid;
    }

    /* JADX INFO: renamed from: component7, reason: from getter */
    public final String getDirectSource() {
        return this.directSource;
    }

    public final VodMovieData copy(Integer streamId, String name, String added, String categoryId, String containerExtension, String customSid, String directSource) {
        return new VodMovieData(streamId, name, added, categoryId, containerExtension, customSid, directSource);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof VodMovieData)) {
            return false;
        }
        VodMovieData vodMovieData = (VodMovieData) other;
        return Intrinsics.areEqual(this.streamId, vodMovieData.streamId) && Intrinsics.areEqual(this.name, vodMovieData.name) && Intrinsics.areEqual(this.added, vodMovieData.added) && Intrinsics.areEqual(this.categoryId, vodMovieData.categoryId) && Intrinsics.areEqual(this.containerExtension, vodMovieData.containerExtension) && Intrinsics.areEqual(this.customSid, vodMovieData.customSid) && Intrinsics.areEqual(this.directSource, vodMovieData.directSource);
    }

    public int hashCode() {
        Integer num = this.streamId;
        int iHashCode = (num == null ? 0 : num.hashCode()) * 31;
        String str = this.name;
        int iHashCode2 = (iHashCode + (str == null ? 0 : str.hashCode())) * 31;
        String str2 = this.added;
        int iHashCode3 = (iHashCode2 + (str2 == null ? 0 : str2.hashCode())) * 31;
        String str3 = this.categoryId;
        int iHashCode4 = (iHashCode3 + (str3 == null ? 0 : str3.hashCode())) * 31;
        String str4 = this.containerExtension;
        int iHashCode5 = (iHashCode4 + (str4 == null ? 0 : str4.hashCode())) * 31;
        String str5 = this.customSid;
        int iHashCode6 = (iHashCode5 + (str5 == null ? 0 : str5.hashCode())) * 31;
        String str6 = this.directSource;
        return iHashCode6 + (str6 != null ? str6.hashCode() : 0);
    }

    public String toString() {
        return "VodMovieData(streamId=" + this.streamId + ", name=" + this.name + ", added=" + this.added + ", categoryId=" + this.categoryId + ", containerExtension=" + this.containerExtension + ", customSid=" + this.customSid + ", directSource=" + this.directSource + ")";
    }

    public VodMovieData(Integer num, String str, String str2, String str3, String str4, String str5, String str6) {
        this.streamId = num;
        this.name = str;
        this.added = str2;
        this.categoryId = str3;
        this.containerExtension = str4;
        this.customSid = str5;
        this.directSource = str6;
    }







}

package com.studio.gpcpro.iptv.model;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.gson.annotations.SerializedName;
import com.studio.gpcpro.iptv.ui.vod.VodDetailsActivity;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: VodStream.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class VodStream {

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

    @SerializedName("num")
    private final Integer num;

    @SerializedName("rating")
    private final String rating;

    @SerializedName("rating_5based")
    private final Double rating5based;

    @SerializedName("stream_icon")
    private final String streamIcon;

    @SerializedName("stream_id")
    private final Integer streamId;

    @SerializedName("stream_type")
    private final String streamType;

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final Integer getNum() {
        return this.num;
    }

    /* JADX INFO: renamed from: component10, reason: from getter */
    public final String getContainerExtension() {
        return this.containerExtension;
    }

    /* JADX INFO: renamed from: component11, reason: from getter */
    public final String getCustomSid() {
        return this.customSid;
    }

    /* JADX INFO: renamed from: component12, reason: from getter */
    public final String getDirectSource() {
        return this.directSource;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final String getName() {
        return this.name;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final String getStreamType() {
        return this.streamType;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final Integer getStreamId() {
        return this.streamId;
    }

    /* JADX INFO: renamed from: component5, reason: from getter */
    public final String getStreamIcon() {
        return this.streamIcon;
    }

    /* JADX INFO: renamed from: component6, reason: from getter */
    public final String getRating() {
        return this.rating;
    }

    /* JADX INFO: renamed from: component7, reason: from getter */
    public final Double getRating5based() {
        return this.rating5based;
    }

    /* JADX INFO: renamed from: component8, reason: from getter */
    public final String getAdded() {
        return this.added;
    }

    /* JADX INFO: renamed from: component9, reason: from getter */
    public final String getCategoryId() {
        return this.categoryId;
    }

    public final VodStream copy(Integer num, String name, String streamType, Integer streamId, String streamIcon, String rating, Double rating5based, String added, String categoryId, String containerExtension, String customSid, String directSource) {
        return new VodStream(num, name, streamType, streamId, streamIcon, rating, rating5based, added, categoryId, containerExtension, customSid, directSource);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof VodStream)) {
            return false;
        }
        VodStream vodStream = (VodStream) other;
        return Intrinsics.areEqual(this.num, vodStream.num) && Intrinsics.areEqual(this.name, vodStream.name) && Intrinsics.areEqual(this.streamType, vodStream.streamType) && Intrinsics.areEqual(this.streamId, vodStream.streamId) && Intrinsics.areEqual(this.streamIcon, vodStream.streamIcon) && Intrinsics.areEqual(this.rating, vodStream.rating) && Intrinsics.areEqual((Object) this.rating5based, (Object) vodStream.rating5based) && Intrinsics.areEqual(this.added, vodStream.added) && Intrinsics.areEqual(this.categoryId, vodStream.categoryId) && Intrinsics.areEqual(this.containerExtension, vodStream.containerExtension) && Intrinsics.areEqual(this.customSid, vodStream.customSid) && Intrinsics.areEqual(this.directSource, vodStream.directSource);
    }

    public int hashCode() {
        Integer num = this.num;
        int iHashCode = (num == null ? 0 : num.hashCode()) * 31;
        String str = this.name;
        int iHashCode2 = (iHashCode + (str == null ? 0 : str.hashCode())) * 31;
        String str2 = this.streamType;
        int iHashCode3 = (iHashCode2 + (str2 == null ? 0 : str2.hashCode())) * 31;
        Integer num2 = this.streamId;
        int iHashCode4 = (iHashCode3 + (num2 == null ? 0 : num2.hashCode())) * 31;
        String str3 = this.streamIcon;
        int iHashCode5 = (iHashCode4 + (str3 == null ? 0 : str3.hashCode())) * 31;
        String str4 = this.rating;
        int iHashCode6 = (iHashCode5 + (str4 == null ? 0 : str4.hashCode())) * 31;
        Double d = this.rating5based;
        int iHashCode7 = (iHashCode6 + (d == null ? 0 : d.hashCode())) * 31;
        String str5 = this.added;
        int iHashCode8 = (iHashCode7 + (str5 == null ? 0 : str5.hashCode())) * 31;
        String str6 = this.categoryId;
        int iHashCode9 = (iHashCode8 + (str6 == null ? 0 : str6.hashCode())) * 31;
        String str7 = this.containerExtension;
        int iHashCode10 = (iHashCode9 + (str7 == null ? 0 : str7.hashCode())) * 31;
        String str8 = this.customSid;
        int iHashCode11 = (iHashCode10 + (str8 == null ? 0 : str8.hashCode())) * 31;
        String str9 = this.directSource;
        return iHashCode11 + (str9 != null ? str9.hashCode() : 0);
    }

    public String toString() {
        return "VodStream(num=" + this.num + ", name=" + this.name + ", streamType=" + this.streamType + ", streamId=" + this.streamId + ", streamIcon=" + this.streamIcon + ", rating=" + this.rating + ", rating5based=" + this.rating5based + ", added=" + this.added + ", categoryId=" + this.categoryId + ", containerExtension=" + this.containerExtension + ", customSid=" + this.customSid + ", directSource=" + this.directSource + ")";
    }

    public VodStream(Integer num, String str, String str2, Integer num2, String str3, String str4, Double d, String str5, String str6, String str7, String str8, String str9) {
        this.num = num;
        this.name = str;
        this.streamType = str2;
        this.streamId = num2;
        this.streamIcon = str3;
        this.rating = str4;
        this.rating5based = d;
        this.added = str5;
        this.categoryId = str6;
        this.containerExtension = str7;
        this.customSid = str8;
        this.directSource = str9;
    }












}

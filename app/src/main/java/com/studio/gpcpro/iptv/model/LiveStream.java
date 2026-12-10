package com.studio.gpcpro.iptv.model;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.gson.annotations.SerializedName;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: LiveStream.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class LiveStream {

    @SerializedName("added")
    private final String added;

    @SerializedName("category_id")
    private final String categoryId;

    @SerializedName("custom_sid")
    private final String customSid;

    @SerializedName("direct_source")
    private final String directSource;

    @SerializedName("epg_channel_id")
    private final String epgChannelId;

    @SerializedName("name")
    private final String name;

    @SerializedName("num")
    private final Integer num;

    @SerializedName("stream_icon")
    private final String streamIcon;

    @SerializedName("stream_id")
    private final Integer streamId;

    @SerializedName("stream_type")
    private final String streamType;

    @SerializedName("tv_archive")
    private final Integer tvArchive;

    @SerializedName("tv_archive_duration")
    private final Integer tvArchiveDuration;

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final Integer getNum() {
        return this.num;
    }

    /* JADX INFO: renamed from: component10, reason: from getter */
    public final Integer getTvArchive() {
        return this.tvArchive;
    }

    /* JADX INFO: renamed from: component11, reason: from getter */
    public final String getDirectSource() {
        return this.directSource;
    }

    /* JADX INFO: renamed from: component12, reason: from getter */
    public final Integer getTvArchiveDuration() {
        return this.tvArchiveDuration;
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
    public final String getEpgChannelId() {
        return this.epgChannelId;
    }

    /* JADX INFO: renamed from: component7, reason: from getter */
    public final String getAdded() {
        return this.added;
    }

    /* JADX INFO: renamed from: component8, reason: from getter */
    public final String getCategoryId() {
        return this.categoryId;
    }

    /* JADX INFO: renamed from: component9, reason: from getter */
    public final String getCustomSid() {
        return this.customSid;
    }

    public final LiveStream copy(Integer num, String name, String streamType, Integer streamId, String streamIcon, String epgChannelId, String added, String categoryId, String customSid, Integer tvArchive, String directSource, Integer tvArchiveDuration) {
        return new LiveStream(num, name, streamType, streamId, streamIcon, epgChannelId, added, categoryId, customSid, tvArchive, directSource, tvArchiveDuration);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof LiveStream)) {
            return false;
        }
        LiveStream liveStream = (LiveStream) other;
        return Intrinsics.areEqual(this.num, liveStream.num) && Intrinsics.areEqual(this.name, liveStream.name) && Intrinsics.areEqual(this.streamType, liveStream.streamType) && Intrinsics.areEqual(this.streamId, liveStream.streamId) && Intrinsics.areEqual(this.streamIcon, liveStream.streamIcon) && Intrinsics.areEqual(this.epgChannelId, liveStream.epgChannelId) && Intrinsics.areEqual(this.added, liveStream.added) && Intrinsics.areEqual(this.categoryId, liveStream.categoryId) && Intrinsics.areEqual(this.customSid, liveStream.customSid) && Intrinsics.areEqual(this.tvArchive, liveStream.tvArchive) && Intrinsics.areEqual(this.directSource, liveStream.directSource) && Intrinsics.areEqual(this.tvArchiveDuration, liveStream.tvArchiveDuration);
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
        String str4 = this.epgChannelId;
        int iHashCode6 = (iHashCode5 + (str4 == null ? 0 : str4.hashCode())) * 31;
        String str5 = this.added;
        int iHashCode7 = (iHashCode6 + (str5 == null ? 0 : str5.hashCode())) * 31;
        String str6 = this.categoryId;
        int iHashCode8 = (iHashCode7 + (str6 == null ? 0 : str6.hashCode())) * 31;
        String str7 = this.customSid;
        int iHashCode9 = (iHashCode8 + (str7 == null ? 0 : str7.hashCode())) * 31;
        Integer num3 = this.tvArchive;
        int iHashCode10 = (iHashCode9 + (num3 == null ? 0 : num3.hashCode())) * 31;
        String str8 = this.directSource;
        int iHashCode11 = (iHashCode10 + (str8 == null ? 0 : str8.hashCode())) * 31;
        Integer num4 = this.tvArchiveDuration;
        return iHashCode11 + (num4 != null ? num4.hashCode() : 0);
    }

    public String toString() {
        return "LiveStream(num=" + this.num + ", name=" + this.name + ", streamType=" + this.streamType + ", streamId=" + this.streamId + ", streamIcon=" + this.streamIcon + ", epgChannelId=" + this.epgChannelId + ", added=" + this.added + ", categoryId=" + this.categoryId + ", customSid=" + this.customSid + ", tvArchive=" + this.tvArchive + ", directSource=" + this.directSource + ", tvArchiveDuration=" + this.tvArchiveDuration + ")";
    }

    public LiveStream(Integer num, String str, String str2, Integer num2, String str3, String str4, String str5, String str6, String str7, Integer num3, String str8, Integer num4) {
        this.num = num;
        this.name = str;
        this.streamType = str2;
        this.streamId = num2;
        this.streamIcon = str3;
        this.epgChannelId = str4;
        this.added = str5;
        this.categoryId = str6;
        this.customSid = str7;
        this.tvArchive = num3;
        this.directSource = str8;
        this.tvArchiveDuration = num4;
    }












}

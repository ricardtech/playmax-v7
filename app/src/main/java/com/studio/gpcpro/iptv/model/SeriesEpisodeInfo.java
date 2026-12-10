package com.studio.gpcpro.iptv.model;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.gson.annotations.SerializedName;
import com.studio.gpcpro.iptv.ui.vod.VodDetailsActivity;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SeriesInfo.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class SeriesEpisodeInfo {

    @SerializedName("added")
    private final String added;

    @SerializedName(VodDetailsActivity.EXTRA_CONTAINER_EXT)
    private final String containerExtension;

    @SerializedName("custom_sid")
    private final String customSid;

    @SerializedName("direct_source")
    private final String directSource;

    @SerializedName("episode_num")
    private final Integer episodeNum;

    @SerializedName("id")
    private final String id;

    @SerializedName("info")
    private final SeriesEpisodeExtraInfo info;

    @SerializedName("season")
    private final Integer season;

    @SerializedName("title")
    private final String title;

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final String getId() {
        return this.id;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final Integer getEpisodeNum() {
        return this.episodeNum;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final String getTitle() {
        return this.title;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final String getContainerExtension() {
        return this.containerExtension;
    }

    /* JADX INFO: renamed from: component5, reason: from getter */
    public final SeriesEpisodeExtraInfo getInfo() {
        return this.info;
    }

    /* JADX INFO: renamed from: component6, reason: from getter */
    public final String getCustomSid() {
        return this.customSid;
    }

    /* JADX INFO: renamed from: component7, reason: from getter */
    public final String getAdded() {
        return this.added;
    }

    /* JADX INFO: renamed from: component8, reason: from getter */
    public final Integer getSeason() {
        return this.season;
    }

    /* JADX INFO: renamed from: component9, reason: from getter */
    public final String getDirectSource() {
        return this.directSource;
    }

    public final SeriesEpisodeInfo copy(String id, Integer episodeNum, String title, String containerExtension, SeriesEpisodeExtraInfo info, String customSid, String added, Integer season, String directSource) {
        return new SeriesEpisodeInfo(id, episodeNum, title, containerExtension, info, customSid, added, season, directSource);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SeriesEpisodeInfo)) {
            return false;
        }
        SeriesEpisodeInfo seriesEpisodeInfo = (SeriesEpisodeInfo) other;
        return Intrinsics.areEqual(this.id, seriesEpisodeInfo.id) && Intrinsics.areEqual(this.episodeNum, seriesEpisodeInfo.episodeNum) && Intrinsics.areEqual(this.title, seriesEpisodeInfo.title) && Intrinsics.areEqual(this.containerExtension, seriesEpisodeInfo.containerExtension) && Intrinsics.areEqual(this.info, seriesEpisodeInfo.info) && Intrinsics.areEqual(this.customSid, seriesEpisodeInfo.customSid) && Intrinsics.areEqual(this.added, seriesEpisodeInfo.added) && Intrinsics.areEqual(this.season, seriesEpisodeInfo.season) && Intrinsics.areEqual(this.directSource, seriesEpisodeInfo.directSource);
    }

    public int hashCode() {
        String str = this.id;
        int iHashCode = (str == null ? 0 : str.hashCode()) * 31;
        Integer num = this.episodeNum;
        int iHashCode2 = (iHashCode + (num == null ? 0 : num.hashCode())) * 31;
        String str2 = this.title;
        int iHashCode3 = (iHashCode2 + (str2 == null ? 0 : str2.hashCode())) * 31;
        String str3 = this.containerExtension;
        int iHashCode4 = (iHashCode3 + (str3 == null ? 0 : str3.hashCode())) * 31;
        SeriesEpisodeExtraInfo seriesEpisodeExtraInfo = this.info;
        int iHashCode5 = (iHashCode4 + (seriesEpisodeExtraInfo == null ? 0 : seriesEpisodeExtraInfo.hashCode())) * 31;
        String str4 = this.customSid;
        int iHashCode6 = (iHashCode5 + (str4 == null ? 0 : str4.hashCode())) * 31;
        String str5 = this.added;
        int iHashCode7 = (iHashCode6 + (str5 == null ? 0 : str5.hashCode())) * 31;
        Integer num2 = this.season;
        int iHashCode8 = (iHashCode7 + (num2 == null ? 0 : num2.hashCode())) * 31;
        String str6 = this.directSource;
        return iHashCode8 + (str6 != null ? str6.hashCode() : 0);
    }

    public String toString() {
        return "SeriesEpisodeInfo(id=" + this.id + ", episodeNum=" + this.episodeNum + ", title=" + this.title + ", containerExtension=" + this.containerExtension + ", info=" + this.info + ", customSid=" + this.customSid + ", added=" + this.added + ", season=" + this.season + ", directSource=" + this.directSource + ")";
    }

    public SeriesEpisodeInfo(String str, Integer num, String str2, String str3, SeriesEpisodeExtraInfo seriesEpisodeExtraInfo, String str4, String str5, Integer num2, String str6) {
        this.id = str;
        this.episodeNum = num;
        this.title = str2;
        this.containerExtension = str3;
        this.info = seriesEpisodeExtraInfo;
        this.customSid = str4;
        this.added = str5;
        this.season = num2;
        this.directSource = str6;
    }









}

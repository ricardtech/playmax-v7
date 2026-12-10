package com.studio.gpcpro.iptv.model;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.gson.annotations.SerializedName;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: EpgProgram.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class EpgProgram {

    @SerializedName("channel_id")
    public final String channelId;

    @SerializedName("description")
    public final String description;

    @SerializedName("end")
    public final String end;

    @SerializedName("epg_id")
    public final String epgId;

    @SerializedName("has_archive")
    public final Integer hasArchive;

    @SerializedName("id")
    public final String id;

    @SerializedName("lang")
    public final String lang;

    @SerializedName("now_playing")
    public final Integer nowPlaying;

    @SerializedName("start")
    public final String start;

    @SerializedName("start_timestamp")
    public final Long startTimestamp;

    @SerializedName("stop_timestamp")
    public final Long stopTimestamp;

    @SerializedName("title")
    public final String title;

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final String getId() {
        return this.id;
    }

    /* JADX INFO: renamed from: component10, reason: from getter */
    public final Long getStopTimestamp() {
        return this.stopTimestamp;
    }

    /* JADX INFO: renamed from: component11, reason: from getter */
    public final Integer getNowPlaying() {
        return this.nowPlaying;
    }

    /* JADX INFO: renamed from: component12, reason: from getter */
    public final Integer getHasArchive() {
        return this.hasArchive;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final String getEpgId() {
        return this.epgId;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final String getTitle() {
        return this.title;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final String getLang() {
        return this.lang;
    }

    /* JADX INFO: renamed from: component5, reason: from getter */
    public final String getStart() {
        return this.start;
    }

    /* JADX INFO: renamed from: component6, reason: from getter */
    public final String getEnd() {
        return this.end;
    }

    /* JADX INFO: renamed from: component7, reason: from getter */
    public final String getDescription() {
        return this.description;
    }

    /* JADX INFO: renamed from: component8, reason: from getter */
    public final String getChannelId() {
        return this.channelId;
    }

    /* JADX INFO: renamed from: component9, reason: from getter */
    public final Long getStartTimestamp() {
        return this.startTimestamp;
    }

    public final EpgProgram copy(String id, String epgId, String title, String lang, String start, String end, String description, String channelId, Long startTimestamp, Long stopTimestamp, Integer nowPlaying, Integer hasArchive) {
        return new EpgProgram(id, epgId, title, lang, start, end, description, channelId, startTimestamp, stopTimestamp, nowPlaying, hasArchive);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof EpgProgram)) {
            return false;
        }
        EpgProgram epgProgram = (EpgProgram) other;
        return Intrinsics.areEqual(this.id, epgProgram.id) && Intrinsics.areEqual(this.epgId, epgProgram.epgId) && Intrinsics.areEqual(this.title, epgProgram.title) && Intrinsics.areEqual(this.lang, epgProgram.lang) && Intrinsics.areEqual(this.start, epgProgram.start) && Intrinsics.areEqual(this.end, epgProgram.end) && Intrinsics.areEqual(this.description, epgProgram.description) && Intrinsics.areEqual(this.channelId, epgProgram.channelId) && Intrinsics.areEqual(this.startTimestamp, epgProgram.startTimestamp) && Intrinsics.areEqual(this.stopTimestamp, epgProgram.stopTimestamp) && Intrinsics.areEqual(this.nowPlaying, epgProgram.nowPlaying) && Intrinsics.areEqual(this.hasArchive, epgProgram.hasArchive);
    }

    public int hashCode() {
        String str = this.id;
        int iHashCode = (str == null ? 0 : str.hashCode()) * 31;
        String str2 = this.epgId;
        int iHashCode2 = (iHashCode + (str2 == null ? 0 : str2.hashCode())) * 31;
        String str3 = this.title;
        int iHashCode3 = (iHashCode2 + (str3 == null ? 0 : str3.hashCode())) * 31;
        String str4 = this.lang;
        int iHashCode4 = (iHashCode3 + (str4 == null ? 0 : str4.hashCode())) * 31;
        String str5 = this.start;
        int iHashCode5 = (iHashCode4 + (str5 == null ? 0 : str5.hashCode())) * 31;
        String str6 = this.end;
        int iHashCode6 = (iHashCode5 + (str6 == null ? 0 : str6.hashCode())) * 31;
        String str7 = this.description;
        int iHashCode7 = (iHashCode6 + (str7 == null ? 0 : str7.hashCode())) * 31;
        String str8 = this.channelId;
        int iHashCode8 = (iHashCode7 + (str8 == null ? 0 : str8.hashCode())) * 31;
        Long l = this.startTimestamp;
        int iHashCode9 = (iHashCode8 + (l == null ? 0 : l.hashCode())) * 31;
        Long l2 = this.stopTimestamp;
        int iHashCode10 = (iHashCode9 + (l2 == null ? 0 : l2.hashCode())) * 31;
        Integer num = this.nowPlaying;
        int iHashCode11 = (iHashCode10 + (num == null ? 0 : num.hashCode())) * 31;
        Integer num2 = this.hasArchive;
        return iHashCode11 + (num2 != null ? num2.hashCode() : 0);
    }

    public String toString() {
        return "EpgProgram(id=" + this.id + ", epgId=" + this.epgId + ", title=" + this.title + ", lang=" + this.lang + ", start=" + this.start + ", end=" + this.end + ", description=" + this.description + ", channelId=" + this.channelId + ", startTimestamp=" + this.startTimestamp + ", stopTimestamp=" + this.stopTimestamp + ", nowPlaying=" + this.nowPlaying + ", hasArchive=" + this.hasArchive + ")";
    }

    public EpgProgram(String str, String str2, String str3, String str4, String str5, String str6, String str7, String str8, Long l, Long l2, Integer num, Integer num2) {
        this.id = str;
        this.epgId = str2;
        this.title = str3;
        this.lang = str4;
        this.start = str5;
        this.end = str6;
        this.description = str7;
        this.channelId = str8;
        this.startTimestamp = l;
        this.stopTimestamp = l2;
        this.nowPlaying = num;
        this.hasArchive = num2;
    }












}

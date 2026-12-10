package com.studio.gpcpro.iptv.model;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.gson.annotations.SerializedName;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: XtreamResponse.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class XtreamServerInfo {

    @SerializedName("https_port")
    private final String httpsPort;

    @SerializedName("port")
    private final String port;

    @SerializedName("rtmp_port")
    private final String rtmpPort;

    @SerializedName("server_protocol")
    private final String serverProtocol;

    @SerializedName("time_now")
    private final String timeNow;

    @SerializedName("timestamp_now")
    private final Long timestampNow;

    @SerializedName("timezone")
    private final String timezone;

    @SerializedName("url")
    private final String url;

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final String getUrl() {
        return this.url;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final String getPort() {
        return this.port;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final String getHttpsPort() {
        return this.httpsPort;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final String getServerProtocol() {
        return this.serverProtocol;
    }

    /* JADX INFO: renamed from: component5, reason: from getter */
    public final String getRtmpPort() {
        return this.rtmpPort;
    }

    /* JADX INFO: renamed from: component6, reason: from getter */
    public final String getTimezone() {
        return this.timezone;
    }

    /* JADX INFO: renamed from: component7, reason: from getter */
    public final Long getTimestampNow() {
        return this.timestampNow;
    }

    /* JADX INFO: renamed from: component8, reason: from getter */
    public final String getTimeNow() {
        return this.timeNow;
    }

    public final XtreamServerInfo copy(String url, String port, String httpsPort, String serverProtocol, String rtmpPort, String timezone, Long timestampNow, String timeNow) {
        return new XtreamServerInfo(url, port, httpsPort, serverProtocol, rtmpPort, timezone, timestampNow, timeNow);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof XtreamServerInfo)) {
            return false;
        }
        XtreamServerInfo xtreamServerInfo = (XtreamServerInfo) other;
        return Intrinsics.areEqual(this.url, xtreamServerInfo.url) && Intrinsics.areEqual(this.port, xtreamServerInfo.port) && Intrinsics.areEqual(this.httpsPort, xtreamServerInfo.httpsPort) && Intrinsics.areEqual(this.serverProtocol, xtreamServerInfo.serverProtocol) && Intrinsics.areEqual(this.rtmpPort, xtreamServerInfo.rtmpPort) && Intrinsics.areEqual(this.timezone, xtreamServerInfo.timezone) && Intrinsics.areEqual(this.timestampNow, xtreamServerInfo.timestampNow) && Intrinsics.areEqual(this.timeNow, xtreamServerInfo.timeNow);
    }

    public int hashCode() {
        String str = this.url;
        int iHashCode = (str == null ? 0 : str.hashCode()) * 31;
        String str2 = this.port;
        int iHashCode2 = (iHashCode + (str2 == null ? 0 : str2.hashCode())) * 31;
        String str3 = this.httpsPort;
        int iHashCode3 = (iHashCode2 + (str3 == null ? 0 : str3.hashCode())) * 31;
        String str4 = this.serverProtocol;
        int iHashCode4 = (iHashCode3 + (str4 == null ? 0 : str4.hashCode())) * 31;
        String str5 = this.rtmpPort;
        int iHashCode5 = (iHashCode4 + (str5 == null ? 0 : str5.hashCode())) * 31;
        String str6 = this.timezone;
        int iHashCode6 = (iHashCode5 + (str6 == null ? 0 : str6.hashCode())) * 31;
        Long l = this.timestampNow;
        int iHashCode7 = (iHashCode6 + (l == null ? 0 : l.hashCode())) * 31;
        String str7 = this.timeNow;
        return iHashCode7 + (str7 != null ? str7.hashCode() : 0);
    }

    public String toString() {
        return "XtreamServerInfo(url=" + this.url + ", port=" + this.port + ", httpsPort=" + this.httpsPort + ", serverProtocol=" + this.serverProtocol + ", rtmpPort=" + this.rtmpPort + ", timezone=" + this.timezone + ", timestampNow=" + this.timestampNow + ", timeNow=" + this.timeNow + ")";
    }

    public XtreamServerInfo(String str, String str2, String str3, String str4, String str5, String str6, Long l, String str7) {
        this.url = str;
        this.port = str2;
        this.httpsPort = str3;
        this.serverProtocol = str4;
        this.rtmpPort = str5;
        this.timezone = str6;
        this.timestampNow = l;
        this.timeNow = str7;
    }








}

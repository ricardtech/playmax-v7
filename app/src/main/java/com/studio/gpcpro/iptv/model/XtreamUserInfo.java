package com.studio.gpcpro.iptv.model;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.NotificationCompat;
import com.google.gson.annotations.SerializedName;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: XtreamResponse.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class XtreamUserInfo {

    @SerializedName("active_cons")
    private final String activeCons;

    @SerializedName("allowed_output_formats")
    private final List<String> allowedOutputFormats;

    @SerializedName("created_at")
    private final String createdAt;

    @SerializedName("exp_date")
    private final String expDate;

    @SerializedName("is_trial")
    private final String isTrial;

    @SerializedName("max_connections")
    private final String maxConnections;

    @SerializedName("message")
    private final String message;

    @SerializedName("password")
    private final String password;

    @SerializedName(NotificationCompat.CATEGORY_STATUS)
    private final String status;

    @SerializedName("username")
    private final String username;

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final String getUsername() {
        return this.username;
    }

    public final List<String> component10() {
        return this.allowedOutputFormats;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final String getPassword() {
        return this.password;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final String getStatus() {
        return this.status;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final String getExpDate() {
        return this.expDate;
    }

    /* JADX INFO: renamed from: component5, reason: from getter */
    public final String getIsTrial() {
        return this.isTrial;
    }

    /* JADX INFO: renamed from: component6, reason: from getter */
    public final String getActiveCons() {
        return this.activeCons;
    }

    /* JADX INFO: renamed from: component7, reason: from getter */
    public final String getCreatedAt() {
        return this.createdAt;
    }

    /* JADX INFO: renamed from: component8, reason: from getter */
    public final String getMaxConnections() {
        return this.maxConnections;
    }

    /* JADX INFO: renamed from: component9, reason: from getter */
    public final String getMessage() {
        return this.message;
    }

    public final XtreamUserInfo copy(String username, String password, String status, String expDate, String isTrial, String activeCons, String createdAt, String maxConnections, String message, List<String> allowedOutputFormats) {
        return new XtreamUserInfo(username, password, status, expDate, isTrial, activeCons, createdAt, maxConnections, message, allowedOutputFormats);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof XtreamUserInfo)) {
            return false;
        }
        XtreamUserInfo xtreamUserInfo = (XtreamUserInfo) other;
        return Intrinsics.areEqual(this.username, xtreamUserInfo.username) && Intrinsics.areEqual(this.password, xtreamUserInfo.password) && Intrinsics.areEqual(this.status, xtreamUserInfo.status) && Intrinsics.areEqual(this.expDate, xtreamUserInfo.expDate) && Intrinsics.areEqual(this.isTrial, xtreamUserInfo.isTrial) && Intrinsics.areEqual(this.activeCons, xtreamUserInfo.activeCons) && Intrinsics.areEqual(this.createdAt, xtreamUserInfo.createdAt) && Intrinsics.areEqual(this.maxConnections, xtreamUserInfo.maxConnections) && Intrinsics.areEqual(this.message, xtreamUserInfo.message) && Intrinsics.areEqual(this.allowedOutputFormats, xtreamUserInfo.allowedOutputFormats);
    }

    public int hashCode() {
        String str = this.username;
        int iHashCode = (str == null ? 0 : str.hashCode()) * 31;
        String str2 = this.password;
        int iHashCode2 = (iHashCode + (str2 == null ? 0 : str2.hashCode())) * 31;
        String str3 = this.status;
        int iHashCode3 = (iHashCode2 + (str3 == null ? 0 : str3.hashCode())) * 31;
        String str4 = this.expDate;
        int iHashCode4 = (iHashCode3 + (str4 == null ? 0 : str4.hashCode())) * 31;
        String str5 = this.isTrial;
        int iHashCode5 = (iHashCode4 + (str5 == null ? 0 : str5.hashCode())) * 31;
        String str6 = this.activeCons;
        int iHashCode6 = (iHashCode5 + (str6 == null ? 0 : str6.hashCode())) * 31;
        String str7 = this.createdAt;
        int iHashCode7 = (iHashCode6 + (str7 == null ? 0 : str7.hashCode())) * 31;
        String str8 = this.maxConnections;
        int iHashCode8 = (iHashCode7 + (str8 == null ? 0 : str8.hashCode())) * 31;
        String str9 = this.message;
        int iHashCode9 = (iHashCode8 + (str9 == null ? 0 : str9.hashCode())) * 31;
        List<String> list = this.allowedOutputFormats;
        return iHashCode9 + (list != null ? list.hashCode() : 0);
    }

    public String toString() {
        return "XtreamUserInfo(username=" + this.username + ", password=" + this.password + ", status=" + this.status + ", expDate=" + this.expDate + ", isTrial=" + this.isTrial + ", activeCons=" + this.activeCons + ", createdAt=" + this.createdAt + ", maxConnections=" + this.maxConnections + ", message=" + this.message + ", allowedOutputFormats=" + this.allowedOutputFormats + ")";
    }

    public XtreamUserInfo(String str, String str2, String str3, String str4, String str5, String str6, String str7, String str8, String str9, List<String> list) {
        this.username = str;
        this.password = str2;
        this.status = str3;
        this.expDate = str4;
        this.isTrial = str5;
        this.activeCons = str6;
        this.createdAt = str7;
        this.maxConnections = str8;
        this.message = str9;
        this.allowedOutputFormats = list;
    }





    public final String isTrial() {
        return this.isTrial;
    }





    public final List<String> getAllowedOutputFormats() {
        return this.allowedOutputFormats;
    }
}

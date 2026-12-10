package com.studio.gpcpro.iptv.model;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.gson.annotations.SerializedName;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: XtreamResponse.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class XtreamAuthResponse {

    @SerializedName("server_info")
    private final XtreamServerInfo serverInfo;

    @SerializedName("user_info")
    private final XtreamUserInfo userInfo;

    public static /* synthetic */ XtreamAuthResponse copy$default(XtreamAuthResponse xtreamAuthResponse, XtreamUserInfo xtreamUserInfo, XtreamServerInfo xtreamServerInfo, int i, Object obj) {
        if ((i & 1) != 0) {
            xtreamUserInfo = xtreamAuthResponse.userInfo;
        }
        if ((i & 2) != 0) {
            xtreamServerInfo = xtreamAuthResponse.serverInfo;
        }
        return xtreamAuthResponse.copy(xtreamUserInfo, xtreamServerInfo);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final XtreamUserInfo getUserInfo() {
        return this.userInfo;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final XtreamServerInfo getServerInfo() {
        return this.serverInfo;
    }

    public final XtreamAuthResponse copy(XtreamUserInfo userInfo, XtreamServerInfo serverInfo) {
        return new XtreamAuthResponse(userInfo, serverInfo);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof XtreamAuthResponse)) {
            return false;
        }
        XtreamAuthResponse xtreamAuthResponse = (XtreamAuthResponse) other;
        return Intrinsics.areEqual(this.userInfo, xtreamAuthResponse.userInfo) && Intrinsics.areEqual(this.serverInfo, xtreamAuthResponse.serverInfo);
    }

    public int hashCode() {
        XtreamUserInfo xtreamUserInfo = this.userInfo;
        int iHashCode = (xtreamUserInfo == null ? 0 : xtreamUserInfo.hashCode()) * 31;
        XtreamServerInfo xtreamServerInfo = this.serverInfo;
        return iHashCode + (xtreamServerInfo != null ? xtreamServerInfo.hashCode() : 0);
    }

    public String toString() {
        return "XtreamAuthResponse(userInfo=" + this.userInfo + ", serverInfo=" + this.serverInfo + ")";
    }

    public XtreamAuthResponse(XtreamUserInfo xtreamUserInfo, XtreamServerInfo xtreamServerInfo) {
        this.userInfo = xtreamUserInfo;
        this.serverInfo = xtreamServerInfo;
    }


}

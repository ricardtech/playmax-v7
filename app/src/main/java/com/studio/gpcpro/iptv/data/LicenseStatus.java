package com.studio.gpcpro.iptv.data;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.media3.exoplayer.analytics.AnalyticsListener;
import com.studio.gpcpro.iptv.model.UserProfile$$ExternalSyntheticBackport0;
import java.util.List;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GerenciaAppRepository.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class LicenseStatus {
    private final String deviceKey;
    private final String expireDate;
    private final boolean isActive;
    private final boolean isExpired;
    private final boolean isGooglePaid;
    private final boolean isPaid;
    private final boolean macRegistered;
    private final String notification;
    private final String returnedMacAddress;
    private final List<GuimPlaylistUrl> urls;

    public LicenseStatus() {
        this(false, false, false, false, null, false, null, null, null, null, AnalyticsListener.EVENT_DRM_KEYS_LOADED, null);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final boolean getIsActive() {
        return this.isActive;
    }

    public final List<GuimPlaylistUrl> component10() {
        return this.urls;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final boolean getIsGooglePaid() {
        return this.isGooglePaid;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final boolean getIsPaid() {
        return this.isPaid;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final boolean getMacRegistered() {
        return this.macRegistered;
    }

    /* JADX INFO: renamed from: component5, reason: from getter */
    public final String getExpireDate() {
        return this.expireDate;
    }

    /* JADX INFO: renamed from: component6, reason: from getter */
    public final boolean getIsExpired() {
        return this.isExpired;
    }

    /* JADX INFO: renamed from: component7, reason: from getter */
    public final String getDeviceKey() {
        return this.deviceKey;
    }

    /* JADX INFO: renamed from: component8, reason: from getter */
    public final String getNotification() {
        return this.notification;
    }

    /* JADX INFO: renamed from: component9, reason: from getter */
    public final String getReturnedMacAddress() {
        return this.returnedMacAddress;
    }

    public final LicenseStatus copy(boolean isActive, boolean isGooglePaid, boolean isPaid, boolean macRegistered, String expireDate, boolean isExpired, String deviceKey, String notification, String returnedMacAddress, List<GuimPlaylistUrl> urls) {
        Intrinsics.checkNotNullParameter(urls, "urls");
        return new LicenseStatus(isActive, isGooglePaid, isPaid, macRegistered, expireDate, isExpired, deviceKey, notification, returnedMacAddress, urls);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof LicenseStatus)) {
            return false;
        }
        LicenseStatus licenseStatus = (LicenseStatus) other;
        return this.isActive == licenseStatus.isActive && this.isGooglePaid == licenseStatus.isGooglePaid && this.isPaid == licenseStatus.isPaid && this.macRegistered == licenseStatus.macRegistered && Intrinsics.areEqual(this.expireDate, licenseStatus.expireDate) && this.isExpired == licenseStatus.isExpired && Intrinsics.areEqual(this.deviceKey, licenseStatus.deviceKey) && Intrinsics.areEqual(this.notification, licenseStatus.notification) && Intrinsics.areEqual(this.returnedMacAddress, licenseStatus.returnedMacAddress) && Intrinsics.areEqual(this.urls, licenseStatus.urls);
    }

    public int hashCode() {
        int iM = ((((((UserProfile$$ExternalSyntheticBackport0.m(this.isActive) * 31) + UserProfile$$ExternalSyntheticBackport0.m(this.isGooglePaid)) * 31) + UserProfile$$ExternalSyntheticBackport0.m(this.isPaid)) * 31) + UserProfile$$ExternalSyntheticBackport0.m(this.macRegistered)) * 31;
        String str = this.expireDate;
        int iHashCode = (((iM + (str == null ? 0 : str.hashCode())) * 31) + UserProfile$$ExternalSyntheticBackport0.m(this.isExpired)) * 31;
        String str2 = this.deviceKey;
        int iHashCode2 = (iHashCode + (str2 == null ? 0 : str2.hashCode())) * 31;
        String str3 = this.notification;
        int iHashCode3 = (iHashCode2 + (str3 == null ? 0 : str3.hashCode())) * 31;
        String str4 = this.returnedMacAddress;
        return ((iHashCode3 + (str4 != null ? str4.hashCode() : 0)) * 31) + this.urls.hashCode();
    }

    public String toString() {
        return "LicenseStatus(isActive=" + this.isActive + ", isGooglePaid=" + this.isGooglePaid + ", isPaid=" + this.isPaid + ", macRegistered=" + this.macRegistered + ", expireDate=" + this.expireDate + ", isExpired=" + this.isExpired + ", deviceKey=" + this.deviceKey + ", notification=" + this.notification + ", returnedMacAddress=" + this.returnedMacAddress + ", urls=" + this.urls + ")";
    }

    public LicenseStatus(boolean z, boolean z2, boolean z3, boolean z4, String str, boolean z5, String str2, String str3, String str4, List<GuimPlaylistUrl> urls) {
        Intrinsics.checkNotNullParameter(urls, "urls");
        this.isActive = z;
        this.isGooglePaid = z2;
        this.isPaid = z3;
        this.macRegistered = z4;
        this.expireDate = str;
        this.isExpired = z5;
        this.deviceKey = str2;
        this.notification = str3;
        this.returnedMacAddress = str4;
        this.urls = urls;
    }

    public final boolean isActive() {
        return this.isActive;
    }

    public final boolean isGooglePaid() {
        return this.isGooglePaid;
    }

    public final boolean isPaid() {
        return this.isPaid;
    }



    public final boolean isExpired() {
        return this.isExpired;
    }




    public /* synthetic */ LicenseStatus(boolean z, boolean z2, boolean z3, boolean z4, String str, boolean z5, String str2, String str3, String str4, List list, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this((i & 1) != 0 ? false : z, (i & 2) != 0 ? false : z2, (i & 4) != 0 ? false : z3, (i & 8) != 0 ? false : z4, (i & 16) != 0 ? null : str, (i & 32) == 0 ? z5 : false, (i & 64) != 0 ? null : str2, (i & 128) != 0 ? null : str3, (i & 256) == 0 ? str4 : null, (i & 512) != 0 ? CollectionsKt.emptyList() : list);
    }

    public final List<GuimPlaylistUrl> getUrls() {
        return this.urls;
    }
}

package com.studio.gpcpro.iptv.model;

import androidx.constraintlayout.widget.ConstraintLayout;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: UserProfile.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class UserProfile {
    public final String authResponseJson;
    public int avatarIndex;
    public final long createdAt;
    public final String id;
    public String name;
    public final String password;
    public final String resellerCode;
    public final String serverUrl;
    public final String username;

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final String getId() {
        return this.id;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final String getName() {
        return this.name;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final int getAvatarIndex() {
        return this.avatarIndex;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final String getUsername() {
        return this.username;
    }

    /* JADX INFO: renamed from: component5, reason: from getter */
    public final String getPassword() {
        return this.password;
    }

    /* JADX INFO: renamed from: component6, reason: from getter */
    public final String getResellerCode() {
        return this.resellerCode;
    }

    /* JADX INFO: renamed from: component7, reason: from getter */
    public final String getServerUrl() {
        return this.serverUrl;
    }

    /* JADX INFO: renamed from: component8, reason: from getter */
    public final String getAuthResponseJson() {
        return this.authResponseJson;
    }

    /* JADX INFO: renamed from: component9, reason: from getter */
    public final long getCreatedAt() {
        return this.createdAt;
    }

    public final UserProfile copy(String id, String name, int avatarIndex, String username, String password, String resellerCode, String serverUrl, String authResponseJson, long createdAt) {
        Intrinsics.checkNotNullParameter(id, "id");
        Intrinsics.checkNotNullParameter(name, "name");
        Intrinsics.checkNotNullParameter(username, "username");
        Intrinsics.checkNotNullParameter(password, "password");
        Intrinsics.checkNotNullParameter(resellerCode, "resellerCode");
        Intrinsics.checkNotNullParameter(serverUrl, "serverUrl");
        Intrinsics.checkNotNullParameter(authResponseJson, "authResponseJson");
        return new UserProfile(id, name, avatarIndex, username, password, resellerCode, serverUrl, authResponseJson, createdAt);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof UserProfile)) {
            return false;
        }
        UserProfile userProfile = (UserProfile) other;
        return Intrinsics.areEqual(this.id, userProfile.id) && Intrinsics.areEqual(this.name, userProfile.name) && this.avatarIndex == userProfile.avatarIndex && Intrinsics.areEqual(this.username, userProfile.username) && Intrinsics.areEqual(this.password, userProfile.password) && Intrinsics.areEqual(this.resellerCode, userProfile.resellerCode) && Intrinsics.areEqual(this.serverUrl, userProfile.serverUrl) && Intrinsics.areEqual(this.authResponseJson, userProfile.authResponseJson) && this.createdAt == userProfile.createdAt;
    }

    public int hashCode() {
        return (((((((((((((((this.id.hashCode() * 31) + this.name.hashCode()) * 31) + this.avatarIndex) * 31) + this.username.hashCode()) * 31) + this.password.hashCode()) * 31) + this.resellerCode.hashCode()) * 31) + this.serverUrl.hashCode()) * 31) + this.authResponseJson.hashCode()) * 31) + UserProfile$$ExternalSyntheticBackport0.m(this.createdAt);
    }

    public String toString() {
        return "UserProfile(id=" + this.id + ", name=" + this.name + ", avatarIndex=" + this.avatarIndex + ", username=" + this.username + ", password=" + this.password + ", resellerCode=" + this.resellerCode + ", serverUrl=" + this.serverUrl + ", authResponseJson=" + this.authResponseJson + ", createdAt=" + this.createdAt + ")";
    }

    public UserProfile(String id, String name, int i, String username, String password, String resellerCode, String serverUrl, String authResponseJson, long j) {
        Intrinsics.checkNotNullParameter(id, "id");
        Intrinsics.checkNotNullParameter(name, "name");
        Intrinsics.checkNotNullParameter(username, "username");
        Intrinsics.checkNotNullParameter(password, "password");
        Intrinsics.checkNotNullParameter(resellerCode, "resellerCode");
        Intrinsics.checkNotNullParameter(serverUrl, "serverUrl");
        Intrinsics.checkNotNullParameter(authResponseJson, "authResponseJson");
        this.id = id;
        this.name = name;
        this.avatarIndex = i;
        this.username = username;
        this.password = password;
        this.resellerCode = resellerCode;
        this.serverUrl = serverUrl;
        this.authResponseJson = authResponseJson;
        this.createdAt = j;
    }

    /* JADX WARN: Illegal instructions before constructor call */
    public /* synthetic */ UserProfile(String str, String str2, int i, String str3, String str4, String str5, String str6, String str7, long j, int i2, DefaultConstructorMarker defaultConstructorMarker) {
        this((i2 & 1) != 0 ? UUID.randomUUID().toString() : str, str2, (i2 & 4) != 0 ? 0 : i, str3, str4, (i2 & 32) != 0 ? "" : str5, (i2 & 64) != 0 ? "" : str6, (i2 & 128) != 0 ? "" : str7, (i2 & 256) != 0 ? System.currentTimeMillis() : j);
    }



    public final void setName(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        this.name = str;
    }


    public final void setAvatarIndex(int i) {
        this.avatarIndex = i;
    }






}

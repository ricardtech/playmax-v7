package com.studio.gpcpro.iptv.data;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.gson.annotations.SerializedName;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GerenciaAppRepository.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class GuimPlaylistUrl {

    @SerializedName("backup_url")
    private String backupUrl;
    private final String id;
    private final String isProtected;
    private final String name;
    private final String url;

    public GuimPlaylistUrl() {
        this(null, null, null, null, 15, null);
    }

    public static /* synthetic */ GuimPlaylistUrl copy$default(GuimPlaylistUrl guimPlaylistUrl, String str, String str2, String str3, String str4, int i, Object obj) {
        if ((i & 1) != 0) {
            str = guimPlaylistUrl.id;
        }
        if ((i & 2) != 0) {
            str2 = guimPlaylistUrl.name;
        }
        if ((i & 4) != 0) {
            str3 = guimPlaylistUrl.url;
        }
        if ((i & 8) != 0) {
            str4 = guimPlaylistUrl.isProtected;
        }
        return guimPlaylistUrl.copy(str, str2, str3, str4);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final String getId() {
        return this.id;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final String getName() {
        return this.name;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final String getUrl() {
        return this.url;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final String getIsProtected() {
        return this.isProtected;
    }

    public final GuimPlaylistUrl copy(String id, String name, String url, String isProtected) {
        Intrinsics.checkNotNullParameter(id, "id");
        Intrinsics.checkNotNullParameter(name, "name");
        Intrinsics.checkNotNullParameter(url, "url");
        Intrinsics.checkNotNullParameter(isProtected, "isProtected");
        return new GuimPlaylistUrl(id, name, url, isProtected);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof GuimPlaylistUrl)) {
            return false;
        }
        GuimPlaylistUrl guimPlaylistUrl = (GuimPlaylistUrl) other;
        return Intrinsics.areEqual(this.id, guimPlaylistUrl.id) && Intrinsics.areEqual(this.name, guimPlaylistUrl.name) && Intrinsics.areEqual(this.url, guimPlaylistUrl.url) && Intrinsics.areEqual(this.isProtected, guimPlaylistUrl.isProtected);
    }

    public final String getBackupUrl() {
        String str = this.backupUrl;
        return str == null ? "" : str;
    }

    public int hashCode() {
        return (((((this.id.hashCode() * 31) + this.name.hashCode()) * 31) + this.url.hashCode()) * 31) + this.isProtected.hashCode();
    }

    public String toString() {
        return "GuimPlaylistUrl(id=" + this.id + ", name=" + this.name + ", url=" + this.url + ", isProtected=" + this.isProtected + ")";
    }

    public GuimPlaylistUrl(String id, String name, String url, String isProtected) {
        Intrinsics.checkNotNullParameter(id, "id");
        Intrinsics.checkNotNullParameter(name, "name");
        Intrinsics.checkNotNullParameter(url, "url");
        Intrinsics.checkNotNullParameter(isProtected, "isProtected");
        this.id = id;
        this.name = name;
        this.url = url;
        this.isProtected = isProtected;
    }

    public /* synthetic */ GuimPlaylistUrl(String str, String str2, String str3, String str4, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this((i & 1) != 0 ? "" : str, (i & 2) != 0 ? "" : str2, (i & 4) != 0 ? "" : str3, (i & 8) != 0 ? "" : str4);
    }




    public final String isProtected() {
        return this.isProtected;
    }
}

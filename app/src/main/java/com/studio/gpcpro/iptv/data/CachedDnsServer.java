package com.studio.gpcpro.iptv.data;

import androidx.constraintlayout.widget.ConstraintLayout;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SessionManager.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class CachedDnsServer {
    private final String dns;
    private final int id;
    private final String name;

    public CachedDnsServer(int i, String str, String name) {
        Intrinsics.checkNotNullParameter(str, "dns");
        Intrinsics.checkNotNullParameter(name, "name");
        this.id = i;
        this.dns = str;
        this.name = name;
    }

    public static /* synthetic */ CachedDnsServer copy$default(CachedDnsServer cachedDnsServer, int i, String str, int i2, Object obj) {
        if ((i2 & 1) != 0) {
            i = cachedDnsServer.id;
        }
        if ((i2 & 2) != 0) {
            str = cachedDnsServer.dns;
        }
        return cachedDnsServer.copy(i, str);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final int getId() {
        return this.id;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final String getDns() {
        return this.dns;
    }

    public final CachedDnsServer copy(int id, String dns) {
        Intrinsics.checkNotNullParameter(dns, "dns");
        return new CachedDnsServer(id, dns);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof CachedDnsServer)) {
            return false;
        }
        CachedDnsServer cachedDnsServer = (CachedDnsServer) other;
        return this.id == cachedDnsServer.id && Intrinsics.areEqual(this.dns, cachedDnsServer.dns);
    }

    public final String getName() {
        String str = this.name;
        return (str == null || str.length() <= 0) ? this.dns : str;
    }

    public int hashCode() {
        return (this.id * 31) + this.dns.hashCode();
    }

    public String toString() {
        return "CachedDnsServer(id=" + this.id + ", dns=" + this.dns + ")";
    }

    public CachedDnsServer(int i, String dns) {
        this(i, dns, dns);
    }


}

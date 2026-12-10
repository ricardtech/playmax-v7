package com.studio.gpcpro.iptv.data;

import androidx.constraintlayout.widget.ConstraintLayout;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GerenciaAppRepository.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class DnsServer {
    private final String dns;
    private final int id;
    private final String name;

    public DnsServer(int i, String str, String name) {
        Intrinsics.checkNotNullParameter(str, "dns");
        Intrinsics.checkNotNullParameter(name, "name");
        this.id = i;
        this.dns = str;
        this.name = name;
    }

    public static /* synthetic */ DnsServer copy$default(DnsServer dnsServer, int i, String str, int i2, Object obj) {
        if ((i2 & 1) != 0) {
            i = dnsServer.id;
        }
        if ((i2 & 2) != 0) {
            str = dnsServer.dns;
        }
        return dnsServer.copy(i, str);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final int getId() {
        return this.id;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final String getDns() {
        return this.dns;
    }

    public final DnsServer copy(int id, String dns) {
        Intrinsics.checkNotNullParameter(dns, "dns");
        return new DnsServer(id, dns);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof DnsServer)) {
            return false;
        }
        DnsServer dnsServer = (DnsServer) other;
        return this.id == dnsServer.id && Intrinsics.areEqual(this.dns, dnsServer.dns);
    }

    public final String getName() {
        return this.name;
    }

    public int hashCode() {
        return (this.id * 31) + this.dns.hashCode();
    }

    public String toString() {
        return "DnsServer(id=" + this.id + ", dns=" + this.dns + ")";
    }

    public DnsServer(int i, String dns) {
        this(i, dns, dns);
    }


}

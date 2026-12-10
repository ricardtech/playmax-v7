package com.studio.gpcpro.iptv.utils;

import android.content.Context;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Collections;
import java.util.List;
import okhttp3.Dns;

/* JADX INFO: loaded from: classes3.dex */
public class CustomOkHttpDns implements Dns {
    private final Context context;

    public CustomOkHttpDns(Context context) {
        this.context = context;
    }

    @Override // okhttp3.Dns
    public List<InetAddress> lookup(String str) throws UnknownHostException {
        List<InetAddress> resolved = CustomDnsResolver.resolveAll(this.context, str);
        if (resolved != null && !resolved.isEmpty()) {
            return resolved;
        }
        List<InetAddress> sys = Dns.SYSTEM.lookup(str);
        if (sys != null && sys.size() > 1 && CustomDnsResolver.hasGlobalIpv6()) {
            return CustomDnsResolver.prioritizeIpv6(sys.toArray(new InetAddress[0]), true);
        }
        return sys;
    }
}

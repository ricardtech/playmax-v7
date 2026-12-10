package com.ricardtech.core;

import android.util.Log;

/* JADX INFO: loaded from: classes3.dex */
public class RicardCore {
    private static boolean isLoaded;
    private static int proxyPort;

    static {
        isLoaded = false;
        proxyPort = 0;
        try {
            System.loadLibrary("ricard_core");
            isLoaded = true;
            proxyPort = initCore();
            Log.i("RicardCore", "[RicardCore] Engine Rust iniciada: " + isLoaded + " | Porta Proxy: " + proxyPort);
        } catch (Throwable th) {
            Log.e("RicardCore", "[RicardCore] Falha ao carregar libricard_core.so", th);
        }
    }

    public static native String getChannelSlice(int i, int i2);

    public static native String getLocalStreamUrl(String str);

    public static int getProxyPort() {
        return proxyPort;
    }

    private static native int initCore();

    public static boolean isAvailable() {
        return isLoaded;
    }

    public static native int parseM3uBytes(byte[] bArr);

    public static native String searchChannels(String str, int i);
}

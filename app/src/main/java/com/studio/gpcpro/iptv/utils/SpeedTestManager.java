package com.studio.gpcpro.iptv.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Handler;
import android.os.Looper;
import androidx.vectordrawable.graphics.drawable.PathInterpolatorCompat;
import com.google.common.net.HttpHeaders;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URL;
import java.util.Collections;
import java.util.Iterator;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/* JADX INFO: loaded from: classes3.dex */
public class SpeedTestManager {
    private final Context context;
    private final AtomicBoolean cancelled = new AtomicBoolean();
    private final UploadSpeedProbe uploadProbe = new UploadSpeedProbe();
    private final Set<HttpURLConnection> activeConnections = Collections.newSetFromMap(new ConcurrentHashMap());
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface Callback {
        void onProgress(String str);

        void onResult(boolean z, String str, String str2, double d, boolean z2, String str3);
    }

    public interface DetailedCallback extends Callback {
        void onUploadResult(UploadSpeedProbe.Result result);
    }

    public SpeedTestManager(Context context) {
        this.context = context.getApplicationContext();
    }

    public void cancel() {
        this.cancelled.set(true);
        this.uploadProbe.cancel();
        Iterator<HttpURLConnection> it = this.activeConnections.iterator();
        while (it.hasNext()) {
            try {
                it.next().disconnect();
            } catch (Exception e) {
            }
        }
        this.executor.shutdownNow();
    }

    public void runDiagnostic(final String str, final Callback callback) {
        this.executor.execute(new Runnable() { // from class: com.studio.gpcpro.iptv.utils.SpeedTestManager.1
            /* JADX WARN: Code duplicated, block: B:128:0x02da  */
            /* JADX WARN: Code duplicated, block: B:130:0x02e4  */
            /* JADX WARN: Code duplicated, block: B:131:0x02e7 A[DONT_INVERT] */
            /* JADX WARN: Code duplicated, block: B:132:0x02e9  */
            /* JADX WARN: Code duplicated, block: B:133:0x02ec  */
            /* JADX WARN: Code duplicated, block: B:138:0x02f9  */
            /* JADX WARN: Code duplicated, block: B:140:0x02fd  */
            /* JADX WARN: Code duplicated, block: B:141:0x0300  */
            @Override // java.lang.Runnable
            public void run() {
                                    Throwable caughtErr = null;
                String str2;
                long jCurrentTimeMillis;
                boolean z;
                boolean z2;
                boolean z3;
                double d;
                double d2 = 0.0d;
                double d3;
                AtomicBoolean atomicBoolean;
                UploadSpeedProbe.Result resultUnavailable;
                boolean z4;
                String str3;
                String str4;
                SpeedTestManager.this.postProgress(callback, "Verificando conexão...");
                try {
                    ConnectivityManager connectivityManager = (ConnectivityManager) SpeedTestManager.this.context.getSystemService("connectivity");
                    NetworkInfo activeNetworkInfo = connectivityManager != null ? connectivityManager.getActiveNetworkInfo() : null;
                    if (activeNetworkInfo != null && activeNetworkInfo.isConnected()) {
                        if (activeNetworkInfo.getType() != 9) {
                            if (activeNetworkInfo.getType() == 1) {
                                str4 = "Wi-Fi";
                            } else {
                                str4 = "Rede Móvel";
                            }
                        } else {
                            str4 = "Cabo (Ethernet)";
                        }
                    } else {
                        str4 = "Desconectado";
                    }
                    str2 = str4;
                } catch (Exception e) {
                    str2 = "Cabo / Wi-Fi";
                }
                try {
                    long jCurrentTimeMillis2 = System.currentTimeMillis();
                    Socket socket = new Socket();
                    socket.connect(new InetSocketAddress("1.1.1.1", 53), 2000);
                    socket.close();
                    jCurrentTimeMillis = System.currentTimeMillis() - jCurrentTimeMillis2;
                    z = true;
                } catch (Exception e2) {
                    try {
                        long jCurrentTimeMillis3 = System.currentTimeMillis();
                        Socket socket2 = new Socket();
                        socket2.connect(new InetSocketAddress("8.8.8.8", 53), 2000);
                        socket2.close();
                        jCurrentTimeMillis = System.currentTimeMillis() - jCurrentTimeMillis3;
                        z = true;
                    } catch (Exception e3) {
                        jCurrentTimeMillis = 0;
                        z = false;
                    }
                }
                final String str5 = z ? jCurrentTimeMillis + " ms" : "Falha";
                SpeedTestManager.this.postProgress(callback, "Conectando servidor...");
                String strTrim = (str == null || str.trim().isEmpty()) ? "https://telemetry.ricardtech.top" : str.trim();
                try {
                    if (!strTrim.startsWith("http://") && !strTrim.startsWith("https://")) {
                        strTrim = "http://" + strTrim;
                    }
                    HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(strTrim).openConnection();
                    httpURLConnection.setConnectTimeout(4000);
                    httpURLConnection.setReadTimeout(4000);
                    httpURLConnection.setRequestMethod("GET");
                    httpURLConnection.setRequestProperty(HttpHeaders.USER_AGENT, "Mozilla/5.0 (PlayMax Android TV)");
                    int responseCode = httpURLConnection.getResponseCode();
                    boolean z5 = responseCode > 0 && responseCode < 500;
                    httpURLConnection.disconnect();
                    z2 = z5;
                } catch (Exception e4) {
                    z2 = false;
                }
                SpeedTestManager.this.postProgress(callback, "Medindo velocidade real...");
                if (!z) {
                    z2 = z2;
                    z3 = z;
                    d = 0.0d;
                    d2 = 0.0d;
                } else {
                    try {
                        final AtomicLong atomicLong = new AtomicLong(0L);
                        final AtomicLong atomicLong2 = new AtomicLong(0L);
                        final AtomicBoolean atomicBoolean2 = new AtomicBoolean(true);
                        final AtomicBoolean atomicBoolean3 = new AtomicBoolean(false);
                        String[] strArr = {"https://speed.cloudflare.com/__down?bytes=50000000", "https://speed.cloudflare.com/__down?bytes=50000000", "https://speed.cloudflare.com/__down?bytes=50000000", "https://speed.cloudflare.com/__down?bytes=50000000"};
                        ExecutorService executorServiceNewFixedThreadPool = Executors.newFixedThreadPool(4);
                        long jCurrentTimeMillis4 = System.currentTimeMillis();
                        int i = 0;
                        for (int i2 = 4; i < i2; i2 = 4) {
                            final String str6 = strArr[i % 4];
                            executorServiceNewFixedThreadPool.execute(new Runnable() { // from class: com.studio.gpcpro.iptv.utils.SpeedTestManager.1.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    Throwable caughtErr = null;
                                    HttpURLConnection httpURLConnection2;
                                    int i3;
                                    InputStream inputStream = null;
                                    try {
                                        try {
                                            httpURLConnection2 = (HttpURLConnection) new URL(str6).openConnection();
                                            try {
                                                SpeedTestManager.this.activeConnections.add(httpURLConnection2);
                                                httpURLConnection2.setConnectTimeout(PathInterpolatorCompat.MAX_NUM_POINTS);
                                                httpURLConnection2.setReadTimeout(4000);
                                                httpURLConnection2.setRequestProperty(HttpHeaders.USER_AGENT, "Mozilla/5.0 (Linux; Android 10; Mobile)");
                                                httpURLConnection2.setRequestProperty(HttpHeaders.ACCEPT_ENCODING, "identity");
                                                inputStream = httpURLConnection2.getInputStream();
                                                byte[] bArr = new byte[65536];
                                                while (atomicBoolean2.get() && !SpeedTestManager.this.cancelled.get() && (i3 = inputStream.read(bArr)) != -1) {
                                                    long j = i3;
                                                    atomicLong.addAndGet(j);
                                                    if (atomicBoolean3.get()) {
                                                        atomicLong2.addAndGet(j);
                                                    }
                                                }
                                                if (inputStream != null) {
                                                    try {
                                                        inputStream.close();
                                                    } catch (Exception e5) {
                                                    }
                                                }
                                                if (httpURLConnection2 != null) {
                                                    SpeedTestManager.this.activeConnections.remove(httpURLConnection2);
                                                    httpURLConnection2.disconnect();
                                                }
                                            } catch (Exception e6) {
                                                if (inputStream != null) {
                                                    try {
                                                        inputStream.close();
                                                    } catch (Exception e7) {
                                                    }
                                                }
                                                if (httpURLConnection2 == null) {
                                                    return;
                                                }
                                                SpeedTestManager.this.activeConnections.remove(httpURLConnection2);
                                                httpURLConnection2.disconnect();
                                            } catch (Throwable th) {
                                                th = th;
                                                if (inputStream != null) {
                                                    try {
                                                        inputStream.close();
                                                    } catch (Exception e8) {
                                                    }
                                                }
                                                if (httpURLConnection2 == null) {
                                                    if (caughtErr != null) throw new RuntimeException(caughtErr);
                                                }
                                                SpeedTestManager.this.activeConnections.remove(httpURLConnection2);
                                                try {
                                                    httpURLConnection2.disconnect();
                                                    if (caughtErr != null) throw new RuntimeException(caughtErr);
                                                } catch (Exception e9) {
                                                    if (caughtErr != null) throw new RuntimeException(caughtErr);
                                                }
                                            }
                                        } catch (Exception e10) {
                                        }
                                    } catch (Exception e11) {
                                        httpURLConnection2 = null;
                                    } catch (Throwable th2) {
                                        caughtErr = th2;
                                        httpURLConnection2 = null;
                                    }
                                }
                            });
                            i++;
                            strArr = strArr;
                        }
                        Thread.sleep(800L);
                        atomicBoolean3.set(true);
                        long jCurrentTimeMillis5 = System.currentTimeMillis();
                        long j = atomicLong.get();
                        long j2 = jCurrentTimeMillis5;
                        long j3 = j;
                        double d4 = 0.0d;
                        while (System.currentTimeMillis() - jCurrentTimeMillis4 < 5000) {
                            try {
                                if (SpeedTestManager.this.cancelled.get()) {
                                    break;
                                }
                                try {
                                    Thread.sleep(200L);
                                    long jCurrentTimeMillis6 = System.currentTimeMillis();
                                    long j4 = atomicLong.get();
                                    z3 = z;
                                    long j5 = jCurrentTimeMillis6 - j2;
                                    if (j5 < 150) {
                                        atomicBoolean = atomicBoolean2;
                                    } else {
                                        atomicBoolean = atomicBoolean2;
                                        long j6 = j4 - j3;
                                        if (j6 > 0) {
                                            double d5 = j6;
                                            Double.isNaN(d5);
                                            double d6 = j5;
                                            Double.isNaN(d6);
                                            double d7 = ((d5 * 8.0d) / (d6 / 1000.0d)) / 1000000.0d;
                                            if (d7 > d4) {
                                                d4 = d7;
                                            }
                                            if (d7 > 0.1d) {
                                                try {
                                                    SpeedTestManager.this.postProgress(callback, String.format(Locale.US, "%.1f Mbps", Double.valueOf(d7)));
                                                } catch (Exception e6) {
                                                }
                                            }
                                        }
                                        j2 = jCurrentTimeMillis6;
                                        j3 = j4;
                                    }
                                } catch (InterruptedException e9) {
                                    atomicBoolean = atomicBoolean2;
                                    z3 = z;
                                }
                                z = z3;
                            } catch (Exception e10) {
                                z3 = z;
                            }
                        }
                        z3 = z;
                        d = 0.0d;
                        atomicBoolean2.set(false);
                        executorServiceNewFixedThreadPool.shutdownNow();
                        long jCurrentTimeMillis7 = System.currentTimeMillis();
                        long j7 = atomicLong.get();
                        long j8 = jCurrentTimeMillis7 - jCurrentTimeMillis5;
                        z2 = z2;
                        long j9 = j7 - j;
                        if (j8 > 500 && j9 > 0) {
                            double d8 = j9;
                            Double.isNaN(d8);
                            double d9 = j8;
                            Double.isNaN(d9);
                            d3 = ((d8 * 8.0d) / (d9 / 1000.0d)) / 1000000.0d;
                        } else if (j7 <= 0) {
                            d3 = 0.0d;
                        } else {
                            double d10 = j7;
                            Double.isNaN(d10);
                            double d11 = jCurrentTimeMillis7 - jCurrentTimeMillis4;
                            Double.isNaN(d11);
                            d3 = ((d10 * 8.0d) / (d11 / 1000.0d)) / 1000000.0d;
                        }
                        if (d3 >= 0.1d || d4 <= 0.0d) {
                            d4 = d3;
                        }
                        d2 = d4;
                    } catch (Exception e11) {
                        z3 = z;
                        d = 0.0d;
                        d2 = 0.0d;
                    }
                }
                if (SpeedTestManager.this.cancelled.get() && (callback instanceof DetailedCallback)) {
                    SpeedTestManager.this.postProgress(callback, "Medindo upload...");
                    UploadSpeedProbe.Result resultMeasure = SpeedTestManager.this.uploadProbe.measure();
                    if (resultMeasure.measured) {
                        resultUnavailable = resultMeasure;
                        z4 = true;
                    } else {
                        resultUnavailable = resultMeasure;
                        z4 = z3;
                    }
                } else {
                    resultUnavailable = UploadSpeedProbe.Result.unavailable("não_executado");
                    z4 = z3;
                }
                if (!z4) {
                    str3 = "❌ Sem conexão com a internet.";
                } else if (!z2) {
                    str3 = "⚠️ Sua internet está funcionando, mas o servidor IPTV está inacessível.";
                } else if (d2 <= d && d2 < 15.0d) {
                    str3 = "⚠️ Conexão abaixo do recomendado para canais 4K.";
                } else if (d2 <= d) {
                    str3 = "⚠️ Não foi possível medir o download com precisão.";
                } else {
                    str3 = "✅ Conexão excelente para reprodução em 4K e Full HD.";
                }
                final boolean z7 = z2;
                final String str9 = str3;
                final String str10 = str2;
                final UploadSpeedProbe.Result finalResultUnavailable = resultUnavailable;
                final boolean finalZ4 = z4;
                final double finalD2 = d2;
                SpeedTestManager.this.mainHandler.post(new Runnable() { // from class: com.studio.gpcpro.iptv.utils.SpeedTestManager.1.2
                    @Override // java.lang.Runnable
                    public void run() {
                        if (SpeedTestManager.this.cancelled.get()) {
                            return;
                        }
                        if (callback instanceof DetailedCallback) {
                            ((DetailedCallback) callback).onUploadResult(finalResultUnavailable);
                        }
                        callback.onResult(finalZ4, str10, str5, finalD2, z7, str9);
                    }
                });
            }
        });
        this.executor.shutdown();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void postProgress(final Callback callback, final String str) {
        this.mainHandler.post(new Runnable() { // from class: com.studio.gpcpro.iptv.utils.SpeedTestManager.2
            @Override // java.lang.Runnable
            public void run() {
                                    Throwable caughtErr = null;
                if (!SpeedTestManager.this.cancelled.get()) {
                    callback.onProgress(str);
                }
            }
        });
    }
}

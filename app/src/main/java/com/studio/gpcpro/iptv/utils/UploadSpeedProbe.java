package com.studio.gpcpro.iptv.utils;

import android.support.v4.media.session.PlaybackStateCompat;
import androidx.media3.exoplayer.DefaultLoadControl;
import androidx.vectordrawable.graphics.drawable.PathInterpolatorCompat;
import com.google.common.net.HttpHeaders;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/* JADX INFO: loaded from: classes3.dex */
public final class UploadSpeedProbe {
    static final String ENDPOINT = "https://speed.cloudflare.com/__up";
    private final AtomicReference<HttpURLConnection> active;
    private final long byteLimit;
    private final AtomicBoolean cancelled;
    private final long durationMs;
    private final String endpoint;

    public static final class Result {
        public final long bytes;
        public final long durationMs;
        public final double mbps;
        public final boolean measured;
        public final String status;

        Result(long j, long j2, String str) {
            double d;
            this.measured = j > 0 && j2 > 0 && !"cancelado".equals(str);
            this.bytes = j;
            this.durationMs = TimeUnit.NANOSECONDS.toMillis(j2);
            if (this.measured) {
                double d2 = j;
                Double.isNaN(d2);
                double d3 = j2;
                Double.isNaN(d3);
                d = ((d2 * 8.0d) * 1000.0d) / d3;
            } else {
                d = 0.0d;
            }
            this.mbps = d;
            this.status = str;
        }

        public static Result unavailable(String str) {
            return new Result(0L, 0L, str);
        }
    }

    public UploadSpeedProbe() {
        this(ENDPOINT, 6000L, 67108864L);
    }

    UploadSpeedProbe(String str, long j, long j2) {
        this.cancelled = new AtomicBoolean();
        this.active = new AtomicReference<>();
        this.endpoint = str;
        this.durationMs = j;
        this.byteLimit = j2;
    }

    public void cancel() {
        this.cancelled.set(true);
        disconnectActive();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void disconnectActive() {
        HttpURLConnection andSet = this.active.getAndSet(null);
        if (andSet != null) {
            andSet.disconnect();
        }
    }

    public Result measure() {
        long j;
        String str;
        String str2;
        HttpURLConnection httpURLConnection;
        String str3 = "cancelado";
        if (this.cancelled.get()) {
            return Result.unavailable("cancelado");
        }
        final AtomicBoolean atomicBoolean = new AtomicBoolean();
        ScheduledExecutorService scheduledExecutorServiceNewSingleThreadScheduledExecutor = Executors.newSingleThreadScheduledExecutor(new ThreadFactory() { // from class: com.studio.gpcpro.iptv.utils.UploadSpeedProbe.1
            @Override // java.util.concurrent.ThreadFactory
            public Thread newThread(Runnable runnable) {
                Thread thread = new Thread(runnable, "playmax-upload-deadline");
                thread.setDaemon(true);
                return thread;
            }
        });
        long jNanoTime = System.nanoTime();
        byte[] bArr = new byte[65536];
        new Random().nextBytes(bArr);
        scheduledExecutorServiceNewSingleThreadScheduledExecutor.schedule(new Runnable() { // from class: com.studio.gpcpro.iptv.utils.UploadSpeedProbe.2
            @Override // java.lang.Runnable
            public void run() {
                atomicBoolean.set(true);
                UploadSpeedProbe.this.disconnectActive();
            }
        }, this.durationMs, TimeUnit.MILLISECONDS);
        long j2 = PlaybackStateCompat.ACTION_PREPARE_FROM_URI;
        Throwable caughtErr = null;
        long j3 = 0;
        while (true) {
            try {
                if (this.cancelled.get() || atomicBoolean.get() || j3 >= this.byteLimit) {
                    j = 0;
                    str = "ok";
                } else {
                    long jNanoTime2 = System.nanoTime();
                    j = 0;
                    int iMin = (int) Math.min(j2, this.byteLimit - j3);
                    try {
                        httpURLConnection = (HttpURLConnection) new URL(this.endpoint).openConnection();
                        try {
                            try {
                                httpURLConnection.setInstanceFollowRedirects(false);
                                httpURLConnection.setUseCaches(false);
                                httpURLConnection.setConnectTimeout(DefaultLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_MS);
                                httpURLConnection.setReadTimeout(PathInterpolatorCompat.MAX_NUM_POINTS);
                                httpURLConnection.setRequestMethod("POST");
                                httpURLConnection.setRequestProperty(HttpHeaders.CONTENT_TYPE, "application/octet-stream");
                                httpURLConnection.setRequestProperty(HttpHeaders.CACHE_CONTROL, "no-store");
                                httpURLConnection.setRequestProperty(HttpHeaders.ACCEPT_ENCODING, "identity");
                                httpURLConnection.setDoOutput(true);
                                httpURLConnection.setFixedLengthStreamingMode(iMin);
                                this.active.set(httpURLConnection);
                                if (!atomicBoolean.get() && !this.cancelled.get()) {
                                    OutputStream outputStream = httpURLConnection.getOutputStream();
                                    int i = iMin;
                                    while (i > 0) {
                                        try {
                                            if (this.cancelled.get() || atomicBoolean.get()) {
                                                break;
                                            }
                                            String str4 = str3;
                                            try {
                                                int iMin2 = Math.min(i, 65536);
                                                outputStream.write(bArr, 0, iMin2);
                                                i -= iMin2;
                                                str3 = str4;
                                            } catch (Throwable th) {
                                                th = th;
                                                Throwable th2 = th;
                                                if (outputStream == null) {
                                                    throw th2;
                                                }
                                                try {
                                                    outputStream.close();
                                                    throw th2;
                                                } catch (Throwable th3) {
                                                    Throwable.class.getDeclaredMethod("addSuppressed", Throwable.class).invoke(th2, th3);
                                                    throw th2;
                                                }
                                            }
                                        } catch (Throwable th4) {
                                            caughtErr = th4;
                                        }
                                    }
                                    str3 = str3;
                                    if (i != 0) {
                                        if (outputStream != null) {
                                            outputStream.close();
                                        }
                                        if (httpURLConnection != null) {
                                            UploadSpeedProbe$$ExternalSyntheticBackportWithForwarding1.m(this.active, httpURLConnection, null);
                                            httpURLConnection.disconnect();
                                        }
                                                                            } else {
                                        if (outputStream != null) {
                                            try {
                                                outputStream.close();
                                            } catch (Exception e) {
                                                                                            }
                                        }
                                        int responseCode = httpURLConnection.getResponseCode();
                                        if (responseCode < 200 || responseCode >= 300) {
                                            str = "http_" + responseCode;
                                            if (httpURLConnection != null) {
                                                UploadSpeedProbe$$ExternalSyntheticBackportWithForwarding1.m(this.active, httpURLConnection, null);
                                                httpURLConnection.disconnect();
                                            }
                                        } else {
                                                                                        j3 += (long) iMin;
                                            try {
                                                long jMax = Math.max(1L, System.nanoTime() - jNanoTime2);
                                                double d = iMin;
                                                Double.isNaN(d);
                                                double d2 = jMax;
                                                Double.isNaN(d2);
                                                long jMax2 = Math.max(PlaybackStateCompat.ACTION_PREPARE_FROM_SEARCH, Math.min(8388608L, (long) ((d * 7.5E8d) / d2)));
                                                if (httpURLConnection != null) {
                                                    UploadSpeedProbe$$ExternalSyntheticBackportWithForwarding1.m(this.active, httpURLConnection, null);
                                                    httpURLConnection.disconnect();
                                                }
                                                j2 = jMax2;
                                                                                                str3 = str3;
                                            } catch (Exception e2) {
                                            }
                                        }
                                        str = "falha_upload";
                                        if (httpURLConnection != null) {
                                            UploadSpeedProbe$$ExternalSyntheticBackportWithForwarding1.m(this.active, httpURLConnection, null);
                                            httpURLConnection.disconnect();
                                        }
                                    }
                                } else if (httpURLConnection != null) {
                                    UploadSpeedProbe$$ExternalSyntheticBackportWithForwarding1.m(this.active, httpURLConnection, null);
                                    httpURLConnection.disconnect();
                                }
                                str = "ok";
                            } catch (Throwable th5) {
                                caughtErr = th5;
                                if (httpURLConnection != null) {
                                    UploadSpeedProbe$$ExternalSyntheticBackportWithForwarding1.m(this.active, httpURLConnection, null);
                                    httpURLConnection.disconnect();
                                }
                                if (caughtErr != null) throw new RuntimeException(caughtErr);
                            }
                        } catch (Exception e3) {
                            str3 = str3;
                        }
                    } catch (Exception e4) {
                        str3 = str3;
                                                httpURLConnection = null;
                    } catch (Throwable th6) {
                        caughtErr = th6;
                        httpURLConnection = null;
                    }
                }
                long j4 = j3;
                if (this.cancelled.get()) {
                    str2 = str3;
                } else if (atomicBoolean.get()) {
                    str2 = j4 > j ? "parcial" : "timeout";
                } else {
                    str2 = j4 >= this.byteLimit ? "limite_dados" : "ok";
                }
                Result result = new Result(j4, System.nanoTime() - jNanoTime, str2);
                disconnectActive();
                scheduledExecutorServiceNewSingleThreadScheduledExecutor.shutdownNow();
                return result;
            } catch (Throwable th7) {
                disconnectActive();
                scheduledExecutorServiceNewSingleThreadScheduledExecutor.shutdownNow();
                throw th7;
            }
        }
    }
}

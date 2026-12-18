package com.studio.gpcpro.iptv.utils;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Build;
import android.util.Log;
import androidx.media3.common.MediaItem;
import androidx.media3.common.PlaybackException;
import androidx.media3.datasource.HttpDataSource;
import androidx.media3.datasource.okhttp.OkHttpDataSource;
import androidx.media3.exoplayer.DefaultLoadControl;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import androidx.media3.exoplayer.upstream.DefaultLoadErrorHandlingPolicy;
import androidx.media3.exoplayer.upstream.LoadErrorHandlingPolicy;
import androidx.media3.extractor.DefaultExtractorsFactory;
import com.studio.gpcpro.BuildConfig;
import com.studio.gpcpro.telemetry.AptabaseClient;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import okhttp3.ConnectionPool;
import okhttp3.OkHttpClient;

/* JADX INFO: loaded from: classes3.dex */
public class LivePlayerConfigHelper {
    private static volatile OkHttpClient sharedStreamingClient;

    private static OkHttpClient getSharedStreamingClient(Context context) {
        if (sharedStreamingClient == null) {
            synchronized (LivePlayerConfigHelper.class) {
                if (sharedStreamingClient == null) {
                    Context appContext = context != null ? context.getApplicationContext() : null;
                    OkHttpClient.Builder builder = new OkHttpClient.Builder()
                            .connectionPool(new ConnectionPool(5, 5, TimeUnit.MINUTES))
                            .retryOnConnectionFailure(true)
                            .followRedirects(true)
                            .followSslRedirects(true)
                            .connectTimeout(15, TimeUnit.SECONDS)
                            .readTimeout(30, TimeUnit.SECONDS);
                    if (appContext != null) {
                        builder.dns(new CustomOkHttpDns(appContext));
                    }
                    sharedStreamingClient = builder.build();
                }
            }
        }
        return sharedStreamingClient;
    }

    public static HttpDataSource.Factory createStreamingDataSourceFactory(Context context, int connectTimeoutMs, int readTimeoutMs) {
        OkHttpClient client = getSharedStreamingClient(context)
                .newBuilder()
                .connectTimeout(connectTimeoutMs, TimeUnit.MILLISECONDS)
                .readTimeout(readTimeoutMs, TimeUnit.MILLISECONDS)
                .build();
        return new OkHttpDataSource.Factory(client).setUserAgent(getUserAgent(context));
    }

    public static ExoPlayer buildLivePlayer(Context context) {
        int i;
        int i2;
        int i3;
        int i4;
        int i5;
        DefaultMediaSourceFactory loadErrorHandlingPolicy = new DefaultMediaSourceFactory(context, new DefaultExtractorsFactory().setTsExtractorFlags(1).setTsExtractorTimestampSearchBytes(449984)).setDataSourceFactory(createStreamingDataSourceFactory(context, 15000, 30000)).setLoadErrorHandlingPolicy((LoadErrorHandlingPolicy) new DefaultLoadErrorHandlingPolicy(6));
        DefaultLoadControl.Builder builder = new DefaultLoadControl.Builder();
        if (isLowRam(context)) {
            i = 5000;
            i2 = 12000;
            i3 = 1500;
            i4 = 4000;
            i5 = 10485760;
        } else {
            i = 15000;
            i2 = 40000;
            i3 = 2000;
            i4 = 6000;
            i5 = 25165824;
        }
        return new ExoPlayer.Builder(context).setMediaSourceFactory(loadErrorHandlingPolicy).setLoadControl(builder.setBufferDurationsMs(i, i2, i3, i4).setTargetBufferBytes(i5).setPrioritizeTimeOverSizeThresholds(false).setBackBuffer(0, false).build()).build();
    }

    public static String getUserAgent() {
        return getUserAgent(null);
    }

    /* JADX WARN: Code duplicated, block: B:12:0x0043 A[PHI: r2
      0x0043: PHI (r2v3 java.lang.String) = (r2v2 java.lang.String), (r2v2 java.lang.String), (r2v5 java.lang.String), (r2v5 java.lang.String) binds: [B:17:0x0053, B:19:0x0059, B:6:0x0016, B:8:0x001c] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:13:0x0045  */
    /* JADX WARN: Code duplicated, block: B:15:0x0049  */
    public static String getUserAgent(Context context) {
        String deviceName = AptabaseClient.getDeviceName();
        String oSName = AptabaseClient.getOSName(context);
        String model = Build.MODEL != null ? Build.MODEL.trim() : "";
        if (deviceName == null || deviceName.trim().isEmpty()) {
            deviceName = !model.isEmpty() ? model : (Build.DEVICE != null ? Build.DEVICE.trim() : "Android");
        } else if (!model.isEmpty() && !deviceName.toUpperCase(Locale.ROOT).contains(model.toUpperCase(Locale.ROOT))) {
            deviceName = deviceName + "/" + model;
        }
        String prefix = BuildConfig.IS_TV ? "PlayMax-SmartTV" : "PlayMax-Mobile";
        return prefix + " (Linux; " + oSName + "; " + deviceName + ")";
    }

    public static boolean handleLiveError(ExoPlayer exoPlayer, PlaybackException playbackException) {
        if (exoPlayer != null && playbackException != null) {
            try {
                boolean zTryFailoverPlayer = DnsFallbackManager.tryFailoverPlayer(exoPlayer, playbackException);
                if (zTryFailoverPlayer) {
                    return zTryFailoverPlayer;
                }
                Log.w("LivePlayer", "Live error detectado (" + playbackException.errorCode + "), reconectando canal ao vivo...");
                MediaItem currentMediaItem = exoPlayer.getCurrentMediaItem();
                if (currentMediaItem != null) {
                    exoPlayer.setMediaItem(currentMediaItem);
                }
                exoPlayer.seekToDefaultPosition();
                exoPlayer.prepare();
                exoPlayer.setPlayWhenReady(true);
                return true;
            } catch (Throwable th) {
                Log.e("LivePlayer", "Falha na recuperacao automatica: ", th);
            }
        }
        return false;
    }

    private static boolean isLowRam(Context context) {
        if (context == null) {
            return false;
        }
        try {
            ActivityManager activityManager = (ActivityManager) context.getSystemService("activity");
            if (activityManager != null) {
                if (activityManager.isLowRamDevice()) {
                    return true;
                }
                ActivityManager.MemoryInfo memoryInfo = new ActivityManager.MemoryInfo();
                activityManager.getMemoryInfo(memoryInfo);
                long j = memoryInfo.totalMem;
                if (j > 0 && j <= 1207959552) {
                    return true;
                }
            }
        } catch (Exception unused) {
        }
        return false;
    }
}

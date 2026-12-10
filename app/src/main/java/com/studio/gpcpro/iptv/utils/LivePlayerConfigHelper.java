package com.studio.gpcpro.iptv.utils;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Build;
import android.util.Log;
import androidx.media3.common.MediaItem;
import androidx.media3.common.PlaybackException;
import androidx.media3.datasource.DefaultHttpDataSource;
import androidx.media3.exoplayer.DefaultLoadControl;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import androidx.media3.exoplayer.upstream.DefaultLoadErrorHandlingPolicy;
import androidx.media3.exoplayer.upstream.LoadErrorHandlingPolicy;
import androidx.media3.extractor.DefaultExtractorsFactory;
import androidx.vectordrawable.graphics.drawable.PathInterpolatorCompat;
import com.studio.gpcpro.telemetry.AptabaseClient;
import java.util.Locale;

/* JADX INFO: loaded from: classes3.dex */
public class LivePlayerConfigHelper {
    public static ExoPlayer buildLivePlayer(Context context) {
        int i;
        int i2;
        int i3;
        int i4;
        int i5;
        DefaultMediaSourceFactory loadErrorHandlingPolicy = new DefaultMediaSourceFactory(context, new DefaultExtractorsFactory().setTsExtractorFlags(1).setTsExtractorTimestampSearchBytes(449984)).setDataSourceFactory(new DefaultHttpDataSource.Factory().setConnectTimeoutMs(15000).setReadTimeoutMs(30000).setAllowCrossProtocolRedirects(true).setUserAgent(getUserAgent(context))).setLoadErrorHandlingPolicy((LoadErrorHandlingPolicy) new DefaultLoadErrorHandlingPolicy(6));
        DefaultLoadControl.Builder builder = new DefaultLoadControl.Builder();
        if (isLowRam(context)) {
            i = 5000;
            i2 = 12000;
            i3 = 1500;
            i4 = PathInterpolatorCompat.MAX_NUM_POINTS;
            i5 = 10485760;
        } else {
            i = 10000;
            i2 = 30000;
            i3 = 1500;
            i4 = 4000;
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
    /* JADX WARN: Code duplicated, block: B:17:0x0053  */
    /* JADX WARN: Code duplicated, block: B:18:0x0055  */
    public static String getUserAgent(Context context) {
        String str;
        String strTrim;
        String deviceName = AptabaseClient.getDeviceName();
        String oSName = AptabaseClient.getOSName(context);
        String str2 = Build.MODEL;
        if (str2 != null) {
            strTrim = str2.trim();
            if (strTrim.isEmpty()) {
                str = Build.DEVICE;
                if (str != null) {
                    strTrim = str.trim();
                    if (!strTrim.isEmpty()) {
                        if (deviceName != null || deviceName.isEmpty()) {
                            deviceName = strTrim;
                        } else {
                            Locale locale = Locale.ROOT;
                            if (!deviceName.toUpperCase(locale).contains(strTrim.toUpperCase(locale))) {
                                deviceName = deviceName + "/" + strTrim;
                            }
                        }
                    }
                }
            } else if (deviceName == null || deviceName.isEmpty()) {
                deviceName = strTrim;
            } else {
                Locale locale2 = Locale.ROOT;
                if (deviceName.toUpperCase(locale2).contains(strTrim.toUpperCase(locale2))) {
                    str = Build.DEVICE;
                    if (str != null) {
                        strTrim = str.trim();
                        if (!strTrim.isEmpty()) {
                            if (deviceName != null) {
                                deviceName = strTrim;
                            } else {
                                deviceName = strTrim;
                            }
                        }
                    }
                } else {
                    deviceName = deviceName + "/" + strTrim;
                }
            }
        } else {
            str = Build.DEVICE;
            if (str != null) {
                strTrim = str.trim();
                if (!strTrim.isEmpty()) {
                    if (deviceName != null) {
                        deviceName = strTrim;
                    } else {
                        deviceName = strTrim;
                    }
                }
            }
        }
        return "PlayMax-Mobile (Linux; " + oSName + "; " + deviceName + ")";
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

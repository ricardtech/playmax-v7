package com.studio.gpcpro.iptv.utils;

import android.app.ActivityManager;
import android.app.UiModeManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.net.TrafficStats;
import android.os.Build;
import androidx.media3.common.PlaybackException;
import androidx.vectordrawable.graphics.drawable.PathInterpolatorCompat;
import java.util.Locale;

/* JADX INFO: loaded from: classes3.dex */
public class AdaptiveBufferPolicy {
    private long lastTime;
    private long lastTs;
    private boolean lowRamDevice;
    private float measuredMbps = 0.0f;

    public AdaptiveBufferPolicy(Context context) {
        this.lowRamDevice = ((ActivityManager) context.getSystemService("activity")).isLowRamDevice();
    }

    public static boolean isTvDevice(Context context) {
        if (context == null) {
            return false;
        }
        try {
            UiModeManager uiModeManager = (UiModeManager) context.getSystemService("uimode");
            if (uiModeManager != null && uiModeManager.getCurrentModeType() == 4) {
                return true;
            }
            PackageManager packageManager = context.getPackageManager();
            if (packageManager != null && (packageManager.hasSystemFeature("android.software.leanback") || packageManager.hasSystemFeature("android.hardware.type.television") || !packageManager.hasSystemFeature("android.hardware.touchscreen"))) {
                return true;
            }
        } catch (Exception e) {
        }
        String str = Build.MODEL;
        String upperCase = str != null ? str.toUpperCase(Locale.ROOT) : "";
        String str2 = Build.MANUFACTURER;
        return (str2 != null ? str2.toUpperCase(Locale.ROOT) : "").contains("AMAZON") || upperCase.startsWith("AFT") || upperCase.contains("TV") || upperCase.contains("BOX") || upperCase.contains("MIBOX") || upperCase.contains("MISTICK");
    }

    private float measureMbps() {
        long totalRxBytes = TrafficStats.getTotalRxBytes();
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (this.lastTime != 0) {
            this.measuredMbps = ((totalRxBytes - this.lastTs) / ((jCurrentTimeMillis - this.lastTime) / 1000.0f)) / 1.6777216E8f;
        }
        this.lastTs = totalRxBytes;
        this.lastTime = jCurrentTimeMillis;
        return this.measuredMbps;
    }

    public int getMaxBufferMs() {
        if (this.lowRamDevice) {
            return PlaybackException.ERROR_CODE_DRM_UNSPECIFIED;
        }
        return 12000;
    }

    public int getMinBufferMs() {
        if (this.lowRamDevice) {
            return 2000;
        }
        return PathInterpolatorCompat.MAX_NUM_POINTS;
    }

    public int getPlaybackBufferMs() {
        return this.lowRamDevice ? 800 : 1000;
    }

    public int getRebufferBufferMs() {
        return this.lowRamDevice ? 1500 : 2000;
    }
}

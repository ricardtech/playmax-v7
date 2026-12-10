package com.studio.gpcpro.iptv.utils;

import android.app.Activity;
import android.content.Context;
import android.os.Build;
import android.os.PowerManager;
import android.util.Log;
import androidx.constraintlayout.widget.ConstraintLayout;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ScreenKeepAliveManager.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class ScreenKeepAliveManager {
    public static final ScreenKeepAliveManager INSTANCE = new ScreenKeepAliveManager();
    private static final String TAG = "KeepAlive";
    private static final String WAKELOCK_TAG = "com.studio.gpcpro:playback";
    private static int activeCount;
    private static PowerManager.WakeLock globalWakeLock;

    public final void requestBatteryOptimizationExemption(Activity activity) {
        Intrinsics.checkNotNullParameter(activity, "activity");
    }

    private ScreenKeepAliveManager() {
    }

    public final synchronized void activate(Activity activity) {
        Intrinsics.checkNotNullParameter(activity, "activity");
        try {
            activity.getWindow().addFlags(128);
        } catch (Exception e) {
            Log.w(TAG, "Erro ao adicionar FLAG_KEEP_SCREEN_ON: " + e.getMessage());
        }
        activeCount++;
        PowerManager.WakeLock wakeLock = globalWakeLock;
        if (wakeLock == null || wakeLock == null || !wakeLock.isHeld()) {
            acquireWakeLock(activity);
        }
        Log.d(TAG, "KeepAlive ativado. Activities ativas: " + activeCount);
    }

    public final synchronized void deactivate(Activity activity) {
        Intrinsics.checkNotNullParameter(activity, "activity");
        try {
            activity.getWindow().clearFlags(128);
        } catch (Exception e) {
            Log.w(TAG, "Erro ao remover FLAG_KEEP_SCREEN_ON: " + e.getMessage());
        }
        int i = activeCount - 1;
        activeCount = i;
        if (i <= 0) {
            activeCount = 0;
            releaseWakeLock();
        }
        Log.d(TAG, "KeepAlive desativado. Activities ativas: " + activeCount);
    }

    private final void acquireWakeLock(Context context) {
        try {
            Object systemService = context.getSystemService("power");
            PowerManager powerManager = systemService instanceof PowerManager ? (PowerManager) systemService : null;
            if (powerManager == null) {
                return;
            }
            releaseWakeLock();
            PowerManager.WakeLock wakeLockNewWakeLock = powerManager.newWakeLock(1, WAKELOCK_TAG);
            wakeLockNewWakeLock.setReferenceCounted(false);
            wakeLockNewWakeLock.acquire(43200000L);
            globalWakeLock = wakeLockNewWakeLock;
            Log.i(TAG, "WakeLock global adquirido (12h timeout)");
        } catch (Exception e) {
            Log.e(TAG, "Erro ao adquirir WakeLock: " + e.getMessage());
        }
    }

    private final void releaseWakeLock() {
        try {
            PowerManager.WakeLock wakeLock = globalWakeLock;
            if (wakeLock != null && wakeLock.isHeld()) {
                wakeLock.release();
                Log.i(TAG, "WakeLock global liberado");
            }
            globalWakeLock = null;
        } catch (Exception e) {
            Log.w(TAG, "Erro ao liberar WakeLock: " + e.getMessage());
        }
    }

    public final boolean isIgnoringBatteryOptimizations(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        if (Build.VERSION.SDK_INT < 23) {
            return true;
        }
        try {
            Object systemService = context.getSystemService("power");
            PowerManager powerManager = systemService instanceof PowerManager ? (PowerManager) systemService : null;
            return powerManager != null && powerManager.isIgnoringBatteryOptimizations(context.getPackageName());
        } catch (Exception unused) {
            return false;
        }
    }
}

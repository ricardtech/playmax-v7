package com.studio.gpcpro.iptv.receiver;

import android.app.ActivityManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import androidx.constraintlayout.widget.ConstraintLayout;
import com.studio.gpcpro.iptv.ui.splash.SplashActivity;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: BootReceiver.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class BootReceiver extends BroadcastReceiver {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final String KEY_AUTO_START = "auto_start_enabled";
    private static final String PREFS_NAME = "boot_prefs";
    private static final String TAG = "BootReceiver";

    /* JADX INFO: compiled from: BootReceiver.kt */
        public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final boolean isAutoStartEnabled(Context context) {
            Intrinsics.checkNotNullParameter(context, "context");
            return context.getSharedPreferences(BootReceiver.PREFS_NAME, 0).getBoolean(BootReceiver.KEY_AUTO_START, true);
        }

        public final void setAutoStartEnabled(Context context, boolean enabled) {
            Intrinsics.checkNotNullParameter(context, "context");
            context.getSharedPreferences(BootReceiver.PREFS_NAME, 0).edit().putBoolean(BootReceiver.KEY_AUTO_START, enabled).apply();
            context.getPackageManager().setComponentEnabledSetting(new ComponentName(context, (Class<?>) BootReceiver.class), enabled ? 1 : 2, 1);
            Log.d(BootReceiver.TAG, "Auto-start configurado para: " + enabled);
        }
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(intent, "intent");
        Log.d(TAG, "BOOT RECEIVER - Ação: " + intent.getAction());
        String action = intent.getAction();
        if (Intrinsics.areEqual(action, "android.intent.action.BOOT_COMPLETED") || Intrinsics.areEqual(action, "android.intent.action.QUICKBOOT_POWERON")) {
            if (!INSTANCE.isAutoStartEnabled(context)) {
                Log.d(TAG, "Auto-start desabilitado");
                return;
            }
            if (isAppInForeground(context)) {
                Log.d(TAG, "App já está em foreground");
                return;
            }
            Intent intent2 = new Intent(context, (Class<?>) SplashActivity.class);
            intent2.addFlags(268435456);
            context.startActivity(intent2);
            Log.d(TAG, "App iniciado após boot");
        }
    }

    private final boolean isAppInForeground(Context context) {
        Object systemService = context.getSystemService("activity");
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.app.ActivityManager");
        List<ActivityManager.RunningAppProcessInfo> runningAppProcesses = ((ActivityManager) systemService).getRunningAppProcesses();
        if (runningAppProcesses == null) {
            return false;
        }
        for (ActivityManager.RunningAppProcessInfo runningAppProcessInfo : runningAppProcesses) {
            if (Intrinsics.areEqual(runningAppProcessInfo.processName, context.getPackageName()) && runningAppProcessInfo.importance == 100) {
                return true;
            }
        }
        return false;
    }
}

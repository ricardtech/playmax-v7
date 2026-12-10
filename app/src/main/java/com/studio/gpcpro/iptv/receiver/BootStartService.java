package com.studio.gpcpro.iptv.receiver;

import android.app.ActivityManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.NotificationCompat;
import androidx.core.app.ServiceCompat;
import androidx.media3.common.C;
import com.studio.gpcpro.R;
import com.studio.gpcpro.WebPlayerApplication$$ExternalSyntheticApiModelOutline0;
import com.studio.gpcpro.iptv.ui.splash.SplashActivity;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: BootStartService.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class BootStartService extends Service {
    private static final String CHANNEL_ID = "boot_start_channel";
    private static final int NOTIFICATION_ID = 9999;
    private static final String TAG = "BootStartService";

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "BootStartService onStartCommand");
        createNotificationChannel();
        BootStartService bootStartService = this;
        Notification notificationBuild = new NotificationCompat.Builder(bootStartService, CHANNEL_ID).setContentTitle(getString(R.string.app_name)).setContentText("Iniciando aplicativo...").setSmallIcon(R.drawable.ic_play).setContentIntent(PendingIntent.getActivity(bootStartService, 0, new Intent(bootStartService, (Class<?>) SplashActivity.class), Build.VERSION.SDK_INT >= 23 ? 201326592 : C.BUFFER_FLAG_FIRST_SAMPLE)).setPriority(1).setAutoCancel(true).build();
        Intrinsics.checkNotNullExpressionValue(notificationBuild, "build(...)");
        if (Build.VERSION.SDK_INT >= 34) {
            ServiceCompat.startForeground(this, NOTIFICATION_ID, notificationBuild, 1073741824);
        } else {
            startForeground(NOTIFICATION_ID, notificationBuild);
        }
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.studio.gpcpro.iptv.receiver.BootStartService$$ExternalSyntheticLambda6
            @Override // java.lang.Runnable
            public final void run() {
                BootStartService.onStartCommand$lambda$0(BootStartService.this);
            }
        }, 1000L);
        return 2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onStartCommand$lambda$0(BootStartService this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if (!this$0.isAppInForeground()) {
            this$0.launchApp();
        } else {
            this$0.stopSelfAndForeground();
        }
    }

    private final void launchApp() {
        try {
            Intent intent = new Intent(this, (Class<?>) SplashActivity.class);
            intent.addFlags(268435456);
            startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "Falhou ao iniciar SplashActivity: " + e.getMessage());
            try {
                Intent launchIntentForPackage = getPackageManager().getLaunchIntentForPackage(getPackageName());
                if (launchIntentForPackage != null) {
                    launchIntentForPackage.addFlags(268435456);
                    startActivity(launchIntentForPackage);
                }
            } catch (Exception e2) {
                Log.e(TAG, "Fallback também falhou: " + e2.getMessage());
            }
        }
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.studio.gpcpro.iptv.receiver.BootStartService$$ExternalSyntheticLambda7
            @Override // java.lang.Runnable
            public final void run() {
                BootStartService.launchApp$lambda$2(BootStartService.this);
            }
        }, C.DEFAULT_MAX_SEEK_TO_PREVIOUS_POSITION_MS);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void launchApp$lambda$2(BootStartService this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.stopSelfAndForeground();
    }

    private final boolean isAppInForeground() {
        Object systemService = getSystemService("activity");
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.app.ActivityManager");
        List<ActivityManager.RunningAppProcessInfo> runningAppProcesses = ((ActivityManager) systemService).getRunningAppProcesses();
        if (runningAppProcesses == null) {
            return false;
        }
        for (ActivityManager.RunningAppProcessInfo runningAppProcessInfo : runningAppProcesses) {
            if (Intrinsics.areEqual(runningAppProcessInfo.processName, getPackageName()) && runningAppProcessInfo.importance == 100) {
                return true;
            }
        }
        return false;
    }

    private final void stopSelfAndForeground() {
        try {
            if (Build.VERSION.SDK_INT >= 24) {
                stopForeground(1);
            } else {
                stopForeground(true);
            }
            stopSelf();
        } catch (Exception unused) {
        }
    }

    private final void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            WebPlayerApplication$$ExternalSyntheticApiModelOutline0.m457m();
            NotificationChannel notificationChannelM = WebPlayerApplication$$ExternalSyntheticApiModelOutline0.m(CHANNEL_ID, "Inicialização automática", 2);
            notificationChannelM.setDescription("Canal para inicialização automática do app");
            ((NotificationManager) getSystemService(NotificationManager.class)).createNotificationChannel(notificationChannelM);
        }
    }
}

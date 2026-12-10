package com.studio.gpcpro.iptv.receiver;

import android.app.ActivityManager;
import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.media3.exoplayer.upstream.CmcdData;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: BootJobService.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class BootJobService extends JobService {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final int JOB_ID = 1001;
    private static final long MAX_UPTIME_FOR_BOOT = 300000;
    private static final String TAG = "BootJobService";

    @Override // android.app.job.JobService
    public boolean onStopJob(JobParameters params) {
        return true;
    }

    /* JADX INFO: compiled from: BootJobService.kt */
        public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final void schedule(Context context) {
            Intrinsics.checkNotNullParameter(context, "context");
            Object systemService = context.getSystemService("jobscheduler");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.app.job.JobScheduler");
            ((JobScheduler) systemService).schedule(new JobInfo.Builder(1001, new ComponentName(context, (Class<?>) BootJobService.class)).setPersisted(true).setRequiredNetworkType(0).setRequiresCharging(false).setRequiresDeviceIdle(false).build());
            Log.d(BootJobService.TAG, "Boot job agendado");
        }

        public final void cancel(Context context) {
            Intrinsics.checkNotNullParameter(context, "context");
            Object systemService = context.getSystemService("jobscheduler");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.app.job.JobScheduler");
            ((JobScheduler) systemService).cancel(1001);
            Log.d(BootJobService.TAG, "Boot job cancelado");
        }
    }

    @Override // android.app.job.JobService
    public boolean onStartJob(JobParameters params) {
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        Log.d(TAG, "BOOT JOB SERVICE - Uptime: " + (jElapsedRealtime / ((long) 1000)) + CmcdData.Factory.STREAMING_FORMAT_SS);
        if (jElapsedRealtime > 300000) {
            return false;
        }
        BootJobService bootJobService = this;
        if (!BootReceiver.INSTANCE.isAutoStartEnabled(bootJobService) || isAppInForeground()) {
            return false;
        }
        try {
            Intent intent = new Intent(this, (Class<?>) BootStartService.class);
            if (Build.VERSION.SDK_INT >= 26) {
                startForegroundService(intent);
            } else {
                startService(intent);
            }
        } catch (Exception e) {
            Log.e(TAG, "Erro ao iniciar BootStartService: " + e.getMessage());
        }
        INSTANCE.schedule(bootJobService);
        return false;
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
}

package com.studio.gpcpro.iptv.utils;

import android.net.TrafficStats;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.widget.TextView;
import java.util.Locale;

/* JADX INFO: loaded from: classes3.dex */
public class PlayerStatsHelper {
    private static Handler handler;
    private static long lastRxBytes = 0;
    private static long lastTimeMs = 0;
    private static double lastValidSpeedMbps = 0.0d;
    private static Runnable monitorRunnable;
    private static TextView targetTv;

    public static void inferResolutionFromName(final TextView textView, String str) {
        final String str2;
        if (textView == null) {
            return;
        }
        if (str == null || str.trim().isEmpty()) {
            textView.post(new Runnable() { // from class: com.studio.gpcpro.iptv.utils.PlayerStatsHelper$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    PlayerStatsHelper.lambda$inferResolutionFromName$0(textView);
                }
            });
            return;
        }
        String lowerCase = str.toLowerCase(Locale.ROOT);
        if (lowerCase.contains("4k") || lowerCase.contains("uhd") || lowerCase.contains("2160p")) {
            str2 = "4K (2160p)";
        } else if (lowerCase.contains("fhd") || lowerCase.contains("1080p")) {
            str2 = "FHD (1080p)";
        } else if (lowerCase.contains("hd") || lowerCase.contains("720p")) {
            str2 = "HD (720p)";
        } else if (lowerCase.contains("sd") || lowerCase.contains("480p")) {
            str2 = "SD (480p)";
        } else {
            str2 = "FHD";
        }
        textView.post(new Runnable() { // from class: com.studio.gpcpro.iptv.utils.PlayerStatsHelper$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                PlayerStatsHelper.lambda$inferResolutionFromName$1(textView, str2);
            }
        });
    }

    static /* synthetic */ void lambda$inferResolutionFromName$0(TextView textView) {
        textView.setText("HD (720p)");
        textView.setVisibility(0);
    }

    static /* synthetic */ void lambda$inferResolutionFromName$1(TextView textView, String str) {
        textView.setText(str);
        textView.setVisibility(0);
    }

    public static void updateResolution(final TextView textView, int i, int i2) {
        final String str;
        if (textView == null || i <= 0 || i2 <= 0) {
            return;
        }
        if (i >= 3840 || i2 >= 2160) {
            str = "4K UHD";
        } else if (i >= 1920 || i2 >= 1080) {
            str = "FHD (1080p)";
        } else if (i >= 1280 || i2 >= 720) {
            str = "HD (720p)";
        } else {
            str = "SD (" + i2 + "p)";
        }
        textView.post(new Runnable() { // from class: com.studio.gpcpro.iptv.utils.PlayerStatsHelper$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                PlayerStatsHelper.lambda$updateResolution$2(textView, str);
            }
        });
    }

    static /* synthetic */ void lambda$updateResolution$2(TextView textView, String str) {
        textView.setText(str);
        textView.setVisibility(0);
    }

    public static synchronized void startBitrateMonitor(final TextView textView) {
        targetTv = textView;
        if (textView == null) {
            return;
        }
        if (handler == null) {
            handler = new Handler(Looper.getMainLooper());
        }
        stopBitrateMonitor();
        textView.post(new Runnable() { // from class: com.studio.gpcpro.iptv.utils.PlayerStatsHelper$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                PlayerStatsHelper.lambda$startBitrateMonitor$3(textView);
            }
        });
        long networkRxBytes = getNetworkRxBytes();
        if (networkRxBytes <= 0) {
            networkRxBytes = 0;
        }
        lastRxBytes = networkRxBytes;
        lastTimeMs = SystemClock.elapsedRealtime();
        monitorRunnable = new AnonymousClass1();
        handler.postDelayed(monitorRunnable, 1000L);
    }

    static /* synthetic */ void lambda$startBitrateMonitor$3(TextView textView) {
        if (lastValidSpeedMbps > 0.1d) {
            textView.setText(String.format(Locale.US, "⚡ %.1f Mbps", Double.valueOf(lastValidSpeedMbps)));
        } else {
            textView.setText("⚡ 0.0 Mbps");
        }
        textView.setVisibility(0);
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.utils.PlayerStatsHelper$1, reason: invalid class name */
    static class AnonymousClass1 implements Runnable {
        AnonymousClass1() {
        }

        @Override // java.lang.Runnable
        public void run() {
            final String str;
            long networkRxBytes = PlayerStatsHelper.getNetworkRxBytes();
            long jElapsedRealtime = SystemClock.elapsedRealtime();
            long j = jElapsedRealtime - PlayerStatsHelper.lastTimeMs;
            if (j >= 800 && PlayerStatsHelper.lastRxBytes > 0 && networkRxBytes >= PlayerStatsHelper.lastRxBytes) {
                double d = networkRxBytes - PlayerStatsHelper.lastRxBytes;
                Double.isNaN(d);
                double d2 = j;
                Double.isNaN(d2);
                double d3 = ((d * 8.0d) * 1000.0d) / d2;
                double d4 = d3 / 1000000.0d;
                if (d4 > 0.05d) {
                    double unused = PlayerStatsHelper.lastValidSpeedMbps = d4;
                }
                if (d4 >= 1.0d) {
                    str = String.format(Locale.US, "⚡ %.1f Mbps", Double.valueOf(d4));
                } else if (d4 > 0.05d) {
                    str = String.format(Locale.US, "⚡ %.0f kbps", Double.valueOf(d3 / 1000.0d));
                } else if (PlayerStatsHelper.lastValidSpeedMbps > 0.1d) {
                    str = String.format(Locale.US, "⚡ %.1f Mbps", Double.valueOf(PlayerStatsHelper.lastValidSpeedMbps));
                } else {
                    str = "⚡ 0.0 Mbps";
                }
                if (PlayerStatsHelper.targetTv != null) {
                    PlayerStatsHelper.targetTv.post(new Runnable() { // from class: com.studio.gpcpro.iptv.utils.PlayerStatsHelper$1$$ExternalSyntheticLambda0
                        @Override // java.lang.Runnable
                        public final void run() {
                            PlayerStatsHelper.AnonymousClass1.lambda$run$0(str);
                        }
                    });
                }
            }
            long unused2 = PlayerStatsHelper.lastRxBytes = networkRxBytes;
            long unused3 = PlayerStatsHelper.lastTimeMs = jElapsedRealtime;
            if (PlayerStatsHelper.handler != null && PlayerStatsHelper.monitorRunnable != null) {
                PlayerStatsHelper.handler.postDelayed(PlayerStatsHelper.monitorRunnable, 1000L);
            }
        }

        static /* synthetic */ void lambda$run$0(String str) {
            if (PlayerStatsHelper.targetTv != null) {
                PlayerStatsHelper.targetTv.setText(str);
                PlayerStatsHelper.targetTv.setVisibility(0);
            }
        }
    }

    public static synchronized void stopBitrateMonitor() {
        if (handler != null && monitorRunnable != null) {
            handler.removeCallbacks(monitorRunnable);
            monitorRunnable = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static long getNetworkRxBytes() {
        try {
            long uidRxBytes = TrafficStats.getUidRxBytes(Process.myUid());
            if (uidRxBytes > 0 && uidRxBytes != -1) {
                return uidRxBytes;
            }
        } catch (Throwable th) {
        }
        try {
            long totalRxBytes = TrafficStats.getTotalRxBytes();
            if (totalRxBytes <= 0 || totalRxBytes == -1) {
                return 0L;
            }
            return totalRxBytes;
        } catch (Throwable th2) {
        }
        return 0L;
    }
}

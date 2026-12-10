package com.studio.gpcpro;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import androidx.constraintlayout.widget.ConstraintLayout;
import com.ricardtech.core.RicardCore;
import com.studio.gpcpro.iptv.data.SessionManager;
import com.studio.gpcpro.iptv.utils.HeartbeatManager;
import com.studio.gpcpro.telemetry.AptabaseClient;
import kotlin.Metadata;

/* JADX INFO: compiled from: WebPlayerApplication.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class WebPlayerApplication extends Application {
    public static Context appContext;
    private int startedActivityCount = 0;

    @Override // android.app.Application
    public void onCreate() {
        super.onCreate();
        appContext = this;
        try {
            AptabaseClient.init(this, "A-SH-3993755009", "https://telemetry.ricardtech.top");
            AptabaseClient.track("Abertura do Aplicativo");
        } catch (Throwable unused) {
        }
        try {
            RicardCore.isAvailable();
        } catch (Throwable unused2) {
        }
        registerActivityLifecycleCallbacks(new ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {}

            @Override
            public void onActivityStarted(Activity activity) {
                if (startedActivityCount == 0) {
                    try {
                        if (new SessionManager(WebPlayerApplication.this).isLoggedIn()) {
                            HeartbeatManager.start(WebPlayerApplication.this);
                        }
                    } catch (Throwable unused) {
                    }
                }
                startedActivityCount++;
            }

            @Override
            public void onActivityResumed(Activity activity) {}

            @Override
            public void onActivityPaused(Activity activity) {}

            @Override
            public void onActivityStopped(Activity activity) {
                if (activity != null && activity.isChangingConfigurations()) {
                    return;
                }
                startedActivityCount = Math.max(0, startedActivityCount - 1);
                if (startedActivityCount == 0) {
                    try {
                        HeartbeatManager.setNowPlaying("", WebPlayerApplication.this);
                        HeartbeatManager.stop();
                    } catch (Throwable unused) {
                    }
                }
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}

            @Override
            public void onActivityDestroyed(Activity activity) {}
        });
    }
}

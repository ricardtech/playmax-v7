package com.studio.gpcpro.iptv.utils;

import android.app.UiModeManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import com.bumptech.glide.load.Key;
import com.studio.gpcpro.BuildConfig;
import com.studio.gpcpro.iptv.data.GerenciaAppRepository;
import com.studio.gpcpro.iptv.data.SessionManager;
import com.studio.gpcpro.iptv.ui.splash.SplashActivity;
import java.net.NetworkInterface;
import java.net.URLEncoder;
import java.util.Collections;
import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/* JADX INFO: loaded from: classes3.dex */
public class HeartbeatManager {
    private static final long INTERVAL_MS = 15000;
    private static final String TAG = "HeartbeatManager";
    private static Handler handler;
    private static volatile OkHttpClient httpClient;
    private static Runnable runnable;
    private static boolean running = false;
    private static volatile String currentNowPlaying = "";

    public static int sendGetWithCustomDns(Context context, String str) throws Exception {
        ResponseBody responseBodyBody;
        OkHttpClient okHttpClientBuild = httpClient;
        if (okHttpClientBuild == null) {
            OkHttpClient.Builder builder = new OkHttpClient.Builder();
            TimeUnit timeUnit = TimeUnit.SECONDS;
            okHttpClientBuild = CustomDnsResolver.applyDnsToOkHttp(builder.connectTimeout(8L, timeUnit).readTimeout(8L, timeUnit)).build();
            httpClient = okHttpClientBuild;
        }
        Response responseExecute = okHttpClientBuild.newCall(new Request.Builder().url(str).get().build()).execute();
        int iCode = responseExecute.code();
        if (iCode == 200 && context != null && (responseBodyBody = responseExecute.body()) != null) {
            DnsFallbackManager.syncFromHeartbeat(context, responseBodyBody.string());
        }
        responseExecute.close();
        if ((iCode == 401 || iCode == 403 || iCode == 426) && context != null) {
            stop();
            if (iCode != 426) {
                new SessionManager(context).clearSession();
            }
            Intent intent = new Intent(context, (Class<?>) SplashActivity.class);
            intent.addFlags(268468224);
            context.startActivity(intent);
        }
        return iCode;
    }

    public static void setNowPlaying(String str, Context context) {
        currentNowPlaying = str != null ? str.trim() : "";
        if (context != null) {
            sendHeartbeat(context);
        }
    }

    public static void setNowPlaying(String str) {
        currentNowPlaying = str != null ? str.trim() : "";
    }

    public static String getNowPlaying() {
        return currentNowPlaying;
    }

    public static synchronized void start(final Context context) {
        if (running) {
            return;
        }
        running = true;
        if (handler == null) {
            handler = new Handler(Looper.getMainLooper());
        }
        runnable = new Runnable() { // from class: com.studio.gpcpro.iptv.utils.HeartbeatManager.1
            @Override // java.lang.Runnable
            public void run() {
                if (HeartbeatManager.running) {
                    HeartbeatManager.sendHeartbeat(context);
                    if (HeartbeatManager.handler != null) {
                        HeartbeatManager.handler.postDelayed(this, 15000L);
                    }
                }
            }
        };
        sendHeartbeat(context);
        handler.postDelayed(runnable, 30000L);
    }

    public static synchronized void stop() {
        running = false;
        if (handler != null && runnable != null) {
            handler.removeCallbacks(runnable);
        }
    }

    public static void sendHeartbeat(final Context context) {
        if (context == null) {
            return;
        }
        new Thread(new Runnable() { // from class: com.studio.gpcpro.iptv.utils.HeartbeatManager.2
            @Override // java.lang.Runnable
            public void run() {
                try {
                    boolean z = false;
                    SharedPreferences sharedPreferences = context.getSharedPreferences("iptv_session", 0);
                    String string = sharedPreferences.getString("username", "");
                    String string2 = sharedPreferences.getString("device_id", "");
                    if (string2 == null || string2.trim().isEmpty()) {
                        string2 = new GerenciaAppRepository(context).getCurrentMac();
                    }
                    if (string2 == null) {
                        string2 = "";
                    }
                    String string3 = sharedPreferences.getString("mac_address", "");
                    if (string3 == null || string3.isEmpty()) {
                        string3 = string2;
                    }
                    try {
                        UiModeManager uiModeManager = (UiModeManager) context.getSystemService("uimode");
                        if ((uiModeManager != null && uiModeManager.getCurrentModeType() == 4) || context.getPackageManager().hasSystemFeature("android.software.leanback")) {
                            z = true;
                        }
                    } catch (Exception e) {
                    }
                    String str = z ? "tv" : "phone";
                    String strTrim = (Build.MANUFACTURER + " " + Build.MODEL).trim();
                    StringBuilder sb = new StringBuilder("https://painel.ricardtv.top/api.php?action=heartbeat");
                    sb.append("&device_id=").append(URLEncoder.encode(string2, Key.STRING_CHARSET_NAME));
                    sb.append("&device_code=").append(URLEncoder.encode(string2, Key.STRING_CHARSET_NAME));
                    if (!string3.isEmpty()) {
                        sb.append("&mac=").append(URLEncoder.encode(string3, Key.STRING_CHARSET_NAME));
                    }
                    sb.append("&username=").append(URLEncoder.encode(string, Key.STRING_CHARSET_NAME));
                    sb.append("&device_type=").append(URLEncoder.encode(str, Key.STRING_CHARSET_NAME));
                    sb.append("&device_model=").append(URLEncoder.encode(strTrim, Key.STRING_CHARSET_NAME));
                    sb.append("&app_name=Play+Max&version_code=").append(BuildConfig.VERSION_CODE);
                    if (!HeartbeatManager.currentNowPlaying.isEmpty()) {
                        sb.append("&now_playing=").append(URLEncoder.encode(HeartbeatManager.currentNowPlaying, Key.STRING_CHARSET_NAME));
                    }
                    try {
                        HeartbeatManager.sendGetWithCustomDns(context, sb.toString().replace("api.php?action=heartbeat", "api/v2/heartbeat?action=heartbeat"));
                    } catch (Throwable unused) {
                    }
                    Log.d(HeartbeatManager.TAG, "Heartbeat sent (now_playing: '" + HeartbeatManager.currentNowPlaying + "') -> code: " + HeartbeatManager.sendGetWithCustomDns(context, sb.toString()));
                } catch (Exception e2) {
                    Log.w(HeartbeatManager.TAG, "Heartbeat error: " + e2.getMessage());
                }
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String getMacAddress() {
        try {
            for (NetworkInterface networkInterface : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (networkInterface.getName().equalsIgnoreCase("wlan0") || networkInterface.getName().equalsIgnoreCase("eth0")) {
                    byte[] hardwareAddress = networkInterface.getHardwareAddress();
                    if (hardwareAddress == null) {
                        return "";
                    }
                    StringBuilder sb = new StringBuilder();
                    for (byte b : hardwareAddress) {
                        sb.append(String.format("%02X:", Byte.valueOf(b)));
                    }
                    if (sb.length() > 0) {
                        sb.deleteCharAt(sb.length() - 1);
                    }
                    return sb.toString();
                }
            }
        } catch (Exception e) {
        }
        return "";
    }
}

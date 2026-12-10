package com.studio.gpcpro.iptv.utils;

import android.content.Context;

/* JADX INFO: loaded from: classes3.dex */
public class PlayerHeartbeatHelper {
    public static void setLivePlaying(Context context, String str) {
        if (context == null) {
            return;
        }
        String strTrim = "";
        if (str != null) {
            try {
                strTrim = str.trim();
            } catch (Throwable unused) {
                return;
            }
        }
        HeartbeatManager.setNowPlaying(strTrim, context.getApplicationContext());
    }

    public static void setVodPlaying(Context context, String str, String str2) {
        if (context == null) {
            return;
        }
        String strTrim = "";
        if (str != null) {
            try {
                strTrim = str.trim();
            } catch (Throwable unused) {
                return;
            }
        }
        if (str2 != null) {
            String strTrim2 = str2.trim();
            if (!strTrim2.isEmpty()) {
                if (strTrim.isEmpty()) {
                    strTrim = strTrim2;
                } else {
                    strTrim = strTrim2 + " - " + strTrim;
                }
            }
        }
        HeartbeatManager.setNowPlaying(strTrim, context.getApplicationContext());
    }

    public static void stopPlaying(Context context) {
        if (context == null) {
            return;
        }
        try {
            HeartbeatManager.setNowPlaying("", context.getApplicationContext());
        } catch (Throwable unused) {
        }
    }
}

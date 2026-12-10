package com.studio.gpcpro.iptv.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.studio.gpcpro.WebPlayerApplication;

/* JADX INFO: loaded from: classes3.dex */
public class StreamFormatHelper {
    public static final String FORMAT_HLS = "m3u8";
    public static final String FORMAT_TS = "ts";
    private static final String KEY_STREAM_FORMAT = "stream_format";
    private static final String PREF_NAME = "app_settings";

    public static String getCurrentProfileKey(Context context) {
        if (context == null && (context = WebPlayerApplication.appContext) == null) {
            return "default";
        }
        try {
            String string = context.getSharedPreferences("webplayer_profiles", 0).getString("active_profile_id", null);
            if (string != null) {
                String strTrim = string.trim();
                if (strTrim.length() > 0) {
                    return strTrim;
                }
            }
        } catch (Exception unused) {
        }
        try {
            String string2 = context.getSharedPreferences("iptv_session", 0).getString("username", null);
            if (string2 != null) {
                String strTrim2 = string2.trim();
                if (strTrim2.length() > 0) {
                    return strTrim2;
                }
            }
        } catch (Exception unused2) {
        }
        return "default";
    }

    public static String getLiveStreamExtension() {
        return getLiveStreamExtension((Context) null);
    }

    public static String getLiveStreamExtension(Context context) {
        return FORMAT_TS.equalsIgnoreCase(getStreamFormat(context)) ? ".ts" : ".m3u8";
    }

    public static String getLiveStreamExtension(String str) {
        Context context;
        if (str != null && str.trim().length() > 0 && (context = WebPlayerApplication.appContext) != null) {
            try {
                String string = context.getSharedPreferences(PREF_NAME, 0).getString("stream_format_" + str.trim(), null);
                if (string != null) {
                    return FORMAT_TS.equalsIgnoreCase(string) ? ".ts" : ".m3u8";
                }
            } catch (Exception unused) {
            }
        }
        return getLiveStreamExtension((Context) null);
    }

    public static String getStreamFormat(Context context) {
        if (context == null && (context = WebPlayerApplication.appContext) == null) {
            return FORMAT_HLS;
        }
        try {
            String currentProfileKey = getCurrentProfileKey(context);
            SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_NAME, 0);
            if (!sharedPreferences.getBoolean("hls_default_migrated_v610", false)) {
                sharedPreferences.edit().putBoolean("hls_default_migrated_v610", true).putString(KEY_STREAM_FORMAT, FORMAT_HLS).putString("stream_format_" + currentProfileKey, FORMAT_HLS).commit();
            }
            String string = sharedPreferences.getString("stream_format_" + currentProfileKey, null);
            return string != null ? string : sharedPreferences.getString(KEY_STREAM_FORMAT, FORMAT_HLS);
        } catch (Exception unused) {
            return FORMAT_HLS;
        }
    }

    public static void setStreamFormat(Context context, String str) {
        if (context == null && (context = WebPlayerApplication.appContext) == null) {
            return;
        }
        try {
            String currentProfileKey = getCurrentProfileKey(context);
            SharedPreferences.Editor editorEdit = context.getSharedPreferences(PREF_NAME, 0).edit();
            editorEdit.putString("stream_format_" + currentProfileKey, str);
            editorEdit.putString(KEY_STREAM_FORMAT, str);
            editorEdit.apply();
        } catch (Exception unused) {
        }
    }
}

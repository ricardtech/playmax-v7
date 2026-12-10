package com.studio.gpcpro.iptv.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.studio.gpcpro.BuildConfig;

/* JADX INFO: loaded from: classes3.dex */
public final class ChannelGroupPrefs {
    private static final String KEY_AUTO_FALLBACK = "auto_fallback";
    private static final String KEY_EPG_ENABLED = "epg_enabled";
    private static final String KEY_GROUP_CHANNELS = "group_channels";
    private static final String KEY_PREFERRED_QUALITY = "preferred_quality";
    private static final String PREFS_NAME = "playmax_quality_prefs";

    public static String cyclePreferredQuality(Context context) {
        String str = "HD";
        if (context == null) {
            return "HD";
        }
        String preferredQuality = getPreferredQuality(context);
        if ("HD".equalsIgnoreCase(preferredQuality)) {
            str = "FHD";
        } else if ("FHD".equalsIgnoreCase(preferredQuality)) {
            str = "SD";
        }
        SharedPreferences sharedPreferencesPrefs = prefs(context);
        if (sharedPreferencesPrefs != null) {
            sharedPreferencesPrefs.edit().putString(KEY_PREFERRED_QUALITY, str).apply();
        }
        return str;
    }

    public static String getPreferredQuality(Context context) {
        String defaultQuality = "FHD";
        String string;
        SharedPreferences sharedPreferencesPrefs = prefs(context);
        return (sharedPreferencesPrefs == null || (string = sharedPreferencesPrefs.getString(KEY_PREFERRED_QUALITY, defaultQuality)) == null || string.isEmpty()) ? defaultQuality : string;
    }

    public static boolean isAutoFallbackEnabled(Context context) {
        SharedPreferences sharedPreferencesPrefs = prefs(context);
        if (sharedPreferencesPrefs == null) {
            return true;
        }
        return sharedPreferencesPrefs.getBoolean(KEY_AUTO_FALLBACK, true);
    }

    public static boolean isEpgEnabled(Context context) {
        SharedPreferences sharedPreferencesPrefs = prefs(context);
        if (sharedPreferencesPrefs == null) {
            return false;
        }
        return sharedPreferencesPrefs.getBoolean(KEY_EPG_ENABLED, false);
    }

    public static void setEpgEnabled(Context context, boolean enabled) {
        SharedPreferences sharedPreferencesPrefs = prefs(context);
        if (sharedPreferencesPrefs != null) {
            sharedPreferencesPrefs.edit().putBoolean(KEY_EPG_ENABLED, enabled).apply();
        }
    }

    public static boolean isGroupingEnabled(Context context) {
        SharedPreferences sharedPreferencesPrefs = prefs(context);
        if (sharedPreferencesPrefs == null) {
            return true;
        }
        return sharedPreferencesPrefs.getBoolean(KEY_GROUP_CHANNELS, true);
    }

    private static SharedPreferences prefs(Context context) {
        if (context == null) {
            return null;
        }
        return context.getSharedPreferences(PREFS_NAME, 0);
    }

    public static void setAutoFallbackEnabled(Context context, boolean z) {
        SharedPreferences sharedPreferencesPrefs = prefs(context);
        if (sharedPreferencesPrefs != null) {
            sharedPreferencesPrefs.edit().putBoolean(KEY_AUTO_FALLBACK, z).apply();
        }
    }

    public static void setGroupingEnabled(Context context, boolean z) {
        SharedPreferences sharedPreferencesPrefs = prefs(context);
        if (sharedPreferencesPrefs != null) {
            sharedPreferencesPrefs.edit().putBoolean(KEY_GROUP_CHANNELS, z).apply();
        }
    }

    public static void setPreferredQuality(Context context, String str) {
        SharedPreferences sharedPreferencesPrefs;
        if (str == null || str.isEmpty() || (sharedPreferencesPrefs = prefs(context)) == null) {
            return;
        }
        sharedPreferencesPrefs.edit().putString(KEY_PREFERRED_QUALITY, str).apply();
    }

    public static boolean toggleAutoFallbackEnabled(Context context) {
        boolean z = !isAutoFallbackEnabled(context);
        SharedPreferences sharedPreferencesPrefs = prefs(context);
        if (sharedPreferencesPrefs != null) {
            sharedPreferencesPrefs.edit().putBoolean(KEY_AUTO_FALLBACK, z).apply();
        }
        return z;
    }

    public static boolean toggleGroupingEnabled(Context context) {
        boolean z = !isGroupingEnabled(context);
        SharedPreferences sharedPreferencesPrefs = prefs(context);
        if (sharedPreferencesPrefs != null) {
            sharedPreferencesPrefs.edit().putBoolean(KEY_GROUP_CHANNELS, z).apply();
        }
        return z;
    }
}

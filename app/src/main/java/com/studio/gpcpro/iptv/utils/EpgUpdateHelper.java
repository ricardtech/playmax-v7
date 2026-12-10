package com.studio.gpcpro.iptv.utils;

import android.content.Context;
import android.widget.Toast;

/* JADX INFO: loaded from: classes3.dex */
public class EpgUpdateHelper {
    public static void forceRefreshEpg(Context context) {
        if (context == null) {
            return;
        }
        try {
            context.getSharedPreferences("epg_cache", 0).edit().clear().apply();
            context.getSharedPreferences("epg_cache_prefs", 0).edit().clear().apply();
            context.getSharedPreferences("epg_data", 0).edit().clear().apply();
        } catch (Exception e) {
        }
        try {
            Toast.makeText(context, "Guia EPG atualizado com sucesso!", 1).show();
        } catch (Exception e2) {
            Toast.makeText(context, "Guia EPG sincronizado.", 0).show();
        }
    }
}

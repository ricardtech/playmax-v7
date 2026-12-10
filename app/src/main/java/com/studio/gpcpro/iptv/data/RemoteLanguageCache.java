package com.studio.gpcpro.iptv.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.util.Log;
import com.bumptech.glide.load.Key;
import com.studio.gpcpro.iptv.api.StudioLib;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;
import java.util.Scanner;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes3.dex */
public final class RemoteLanguageCache {
    private RemoteLanguageCache() {
    }

    public static void prefetch(Context context) {
        if (context == null) {
            return;
        }
        new Thread(new PrefetchRunnable(context.getApplicationContext()), "language-cache").start();
    }

    public static Context wrapContext(Context context) {
        if (context == null) {
            return null;
        }
        try {
            Locale locale = new Locale(normalize(context.getSharedPreferences("settings_prefs", 0).getString("language", "pt")));
            Locale.setDefault(locale);
            Configuration configuration = new Configuration(context.getResources().getConfiguration());
            configuration.setLocale(locale);
            return context.createConfigurationContext(configuration);
        } catch (Throwable th) {
            return context;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String normalize(String str) {
        return ("en".equals(str) || "es".equals(str) || "it".equals(str) || "pt".equals(str)) ? str : "pt";
    }

    private static final class PrefetchRunnable implements Runnable {
        private final Context context;

        PrefetchRunnable(Context context) {
            this.context = context;
        }

        @Override // java.lang.Runnable
        public void run() {
            HttpURLConnection httpURLConnection = null;
            try {
                String baseUrl = StudioLib.INSTANCE.getBaseUrl();
                if (!baseUrl.endsWith("/")) {
                    baseUrl = baseUrl + "/";
                }
                HttpURLConnection httpURLConnection2 = (HttpURLConnection) new URL(baseUrl + "api/languages.php").openConnection();
                try {
                    httpURLConnection2.setConnectTimeout(5000);
                    httpURLConnection2.setReadTimeout(5000);
                    httpURLConnection2.setRequestMethod("GET");
                    if (httpURLConnection2.getResponseCode() == 200) {
                        Scanner scannerUseDelimiter = new Scanner(httpURLConnection2.getInputStream(), Key.STRING_CHARSET_NAME).useDelimiter("\\A");
                        String next = scannerUseDelimiter.hasNext() ? scannerUseDelimiter.next() : "";
                        scannerUseDelimiter.close();
                        if (next.length() > 0) {
                            String strNormalize = RemoteLanguageCache.normalize(new JSONObject(next).optString("lang", "pt"));
                            SharedPreferences.Editor editorEdit = this.context.getSharedPreferences("settings_prefs", 0).edit();
                            editorEdit.putString("language", strNormalize);
                            editorEdit.putString("cached_language_json", next);
                            editorEdit.putLong("cached_language_time", System.currentTimeMillis());
                            editorEdit.apply();
                        }
                    }
                    if (httpURLConnection2 != null) {
                        httpURLConnection2.disconnect();
                    }
                } catch (Throwable th) {
                    httpURLConnection = httpURLConnection2;
                    th = th;
                    try {
                        Log.w("LANG_CACHE", "Falha ao atualizar idioma", th);
                    } finally {
                        if (httpURLConnection != null) {
                            httpURLConnection.disconnect();
                        }
                    }
                }
            } catch (Throwable th2) {
                Log.w("LANG_CACHE", "Falha ao atualizar idioma", th2);
            }
        }
    }
}

package com.studio.gpcpro.iptv.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.util.Log;
import android.widget.Toast;
import androidx.media3.common.MediaItem;
import androidx.media3.common.PlaybackException;
import androidx.media3.exoplayer.ExoPlayer;
import com.studio.gpcpro.WebPlayerApplication;
import com.studio.gpcpro.iptv.data.SessionManager;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes3.dex */
public final class DnsFallbackManager {
    private static final String DEFAULT_BACKUP = "http://pw.ricpro.top";
    private static final String DEFAULT_PRIMARY = "http://power.ricpro.top";
    private static final String HOST_BACKUP = "pw.ricpro.top";
    private static final String HOST_PRIMARY = "power.ricpro.top";
    private static final String KEY_ACTIVE_DNS = "active_dns";
    private static final String KEY_BACKUP_DNS = "backup_dns";
    private static final String KEY_PRIMARY_DNS = "primary_dns";
    private static final String PREFS_NAME = "app_dns_fallback_prefs";
    private static final String TAG = "DnsFallbackManager";
    private static long lastFailoverMs = 0;
    private static String lastFailoverUrl = "";

    private static String extractBase(String str) {
        if (str != null) {
            String strTrim = str.trim();
            if (!strTrim.isEmpty()) {
                try {
                    Uri uri = Uri.parse(strTrim);
                    String scheme = uri.getScheme();
                    String authority = uri.getAuthority();
                    if (scheme != null && authority != null && !authority.isEmpty()) {
                        return scheme + "://" + authority;
                    }
                } catch (Throwable unused) {
                }
                return strTrim;
            }
        }
        return "";
    }

    public static String getActiveDns(Context context) {
        String primaryDns = getPrimaryDns(context);
        SharedPreferences prefs = getPrefs(context);
        if (prefs == null) {
            return primaryDns;
        }
        String string = prefs.getString(KEY_ACTIVE_DNS, primaryDns);
        return (string == null || string.isEmpty()) ? primaryDns : string;
    }

    public static String getBackupDns(Context context) {
        SharedPreferences prefs = getPrefs(context);
        if (prefs == null) {
            return "";
        }
        String string = prefs.getString(KEY_BACKUP_DNS, "");
        return (string == null || string.isEmpty()) ? "" : string;
    }

    private static Context getContext(Context context) {
        return context != null ? context : WebPlayerApplication.appContext;
    }

    public static String getFailoverUrl(String str) {
        if (str == null || str.isEmpty()) {
            return null;
        }
        Context context = getContext(null);
        String strExtractBase = extractBase(getPrimaryDns(context));
        String strExtractBase2 = extractBase(getBackupDns(context));
        String strExtractBase3 = extractBase(str);
        if (strExtractBase.isEmpty() || strExtractBase2.isEmpty() || strExtractBase.equalsIgnoreCase(strExtractBase2) || strExtractBase3.isEmpty()) {
            return null;
        }
        if (strExtractBase3.equalsIgnoreCase(strExtractBase)) {
            strExtractBase = strExtractBase2;
        } else if (!strExtractBase3.equalsIgnoreCase(strExtractBase2)) {
            return null;
        }
        String str2 = strExtractBase + str.substring(strExtractBase3.length());
        setActiveDns(context, strExtractBase);
        Log.w(TAG, "Failover DNS ativo: " + str2);
        return str2;
    }

    private static SharedPreferences getPrefs(Context context) {
        Context context2 = getContext(context);
        if (context2 == null) {
            return null;
        }
        return context2.getSharedPreferences(PREFS_NAME, 0);
    }

    public static String getPrimaryDns(Context context) {
        SharedPreferences prefs = getPrefs(context);
        if (prefs == null) {
            return DEFAULT_PRIMARY;
        }
        String string = prefs.getString(KEY_PRIMARY_DNS, DEFAULT_PRIMARY);
        return (string == null || string.isEmpty()) ? DEFAULT_PRIMARY : string;
    }

    public static void readAndSyncHeartbeat(Context context, HttpURLConnection httpURLConnection) {
        if (httpURLConnection == null) {
            return;
        }
        try {
            if (httpURLConnection.getResponseCode() != 200) {
                return;
            }
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream()));
            StringBuilder sb = new StringBuilder();
            while (true) {
                String line = bufferedReader.readLine();
                if (line == null) {
                    bufferedReader.close();
                    syncFromHeartbeat(context, sb.toString());
                    return;
                }
                sb.append(line);
            }
        } catch (Throwable unused) {
        }
    }

    public static String resolveUrl(Context context, String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        Context context2 = getContext(context);
        String strExtractBase = extractBase(getPrimaryDns(context2));
        String strExtractBase2 = extractBase(getActiveDns(context2));
        String strExtractBase3 = extractBase(str);
        if (strExtractBase.isEmpty() || strExtractBase2.isEmpty() || strExtractBase.equalsIgnoreCase(strExtractBase2) || !strExtractBase3.equalsIgnoreCase(strExtractBase)) {
            return str;
        }
        return strExtractBase2 + str.substring(strExtractBase3.length());
    }

    public static String resolveUrl(String str) {
        return resolveUrl(null, str);
    }

    public static void setActiveDns(Context context, String str) {
        if (str == null || str.isEmpty()) {
            return;
        }
        SharedPreferences prefs = getPrefs(context);
        if (prefs != null) {
            prefs.edit().putString(KEY_ACTIVE_DNS, str).apply();
        }
        Context context2 = getContext(context);
        if (context2 != null) {
            try {
                SessionManager companion = new SessionManager(context2);
                if (companion != null) {
                    companion.setServerUrl(str);
                }
            } catch (Throwable unused) {
            }
        }
    }

    public static void setBackupDns(Context context, String str) {
        SharedPreferences prefs;
        if (str == null || str.isEmpty() || (prefs = getPrefs(context)) == null) {
            return;
        }
        prefs.edit().putString(KEY_BACKUP_DNS, str).apply();
    }

    public static void setPrimaryDns(Context context, String str) {
        SharedPreferences prefs;
        if (str == null || str.isEmpty() || (prefs = getPrefs(context)) == null) {
            return;
        }
        prefs.edit().putString(KEY_PRIMARY_DNS, str).apply();
    }

    public static void syncFromHeartbeat(Context context, String str) {
        if (str == null || str.isEmpty()) {
            return;
        }
        try {
            JSONObject jSONObject = new JSONObject(str);
            String strOptString = jSONObject.optString("server_url", "");
            if (strOptString.isEmpty()) {
                strOptString = jSONObject.optString("dns", "");
            }
            if (!strOptString.isEmpty()) {
                setPrimaryDns(context, strOptString);
            }
            String strOptString2 = jSONObject.optString("backup_url", "");
            if (strOptString2.isEmpty()) {
                strOptString2 = jSONObject.optString(KEY_BACKUP_DNS, "");
            }
            if (strOptString2.isEmpty()) {
                return;
            }
            setBackupDns(context, strOptString2);
        } catch (Throwable unused) {
        }
    }

    public static String triggerFailover(Context context, String str) {
        String str2;
        if (str == null) {
            return "";
        }
        Context context2 = getContext(context);
        String primaryDns = getPrimaryDns(context2);
        String backupDns = getBackupDns(context2);
        if (str.contains(HOST_PRIMARY)) {
            setActiveDns(context2, backupDns);
            str = str.replace(HOST_PRIMARY, HOST_BACKUP);
            str2 = "⚡ Sinal instável: Alternando para rota de backup...";
        } else if (str.contains(HOST_BACKUP)) {
            setActiveDns(context2, primaryDns);
            str = str.replace(HOST_BACKUP, HOST_PRIMARY);
            str2 = "⚡ Rota restabelecida para o servidor principal.";
        } else {
            setActiveDns(context2, backupDns);
            str2 = "⚡ Reconectando transmissão...";
        }
        if (context2 != null) {
            try {
                Toast.makeText(context2, str2, 0).show();
            } catch (Throwable unused) {
            }
        }
        Log.i(TAG, "Failover executado com sucesso: " + str);
        return str;
    }

    public static String triggerFailover(String str) {
        return triggerFailover(null, str);
    }

    public static boolean tryFailoverPlayer(ExoPlayer exoPlayer, PlaybackException playbackException) {
        MediaItem.LocalConfiguration localConfiguration;
        Uri uri;
        String failoverUrl;
        if (exoPlayer != null && playbackException != null) {
            try {
                MediaItem currentMediaItem = exoPlayer.getCurrentMediaItem();
                if (currentMediaItem != null && (localConfiguration = currentMediaItem.localConfiguration) != null && (uri = localConfiguration.uri) != null) {
                    String string = uri.toString();
                    long jCurrentTimeMillis = System.currentTimeMillis();
                    if ((jCurrentTimeMillis - lastFailoverMs >= 8000 || !string.equals(lastFailoverUrl)) && (failoverUrl = getFailoverUrl(string)) != null && !failoverUrl.isEmpty() && !failoverUrl.equals(string)) {
                        lastFailoverMs = jCurrentTimeMillis;
                        lastFailoverUrl = failoverUrl;
                        exoPlayer.setMediaItem(MediaItem.fromUri(failoverUrl));
                        exoPlayer.seekToDefaultPosition();
                        exoPlayer.prepare();
                        exoPlayer.setPlayWhenReady(true);
                        return true;
                    }
                }
            } catch (Throwable unused) {
            }
        }
        return false;
    }
}

package com.studio.gpcpro.iptv.utils;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;
import androidx.media3.common.PlaybackException;
import com.bumptech.glide.load.Key;
import com.google.common.net.HttpHeaders;
import com.studio.gpcpro.iptv.data.SessionManager;
import com.studio.gpcpro.iptv.ui.vod.EpisodeActivity;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes3.dex */
public final class CloudSyncManager {
    private static long lastSyncTime;

    private static boolean postJsonSync(String urlStr, JSONObject payload) {
        HttpURLConnection conn = null;
        try {
            byte[] bytes = payload.toString().getBytes(Key.STRING_CHARSET_NAME);
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setRequestProperty(HttpHeaders.CONTENT_TYPE, "application/json; charset=UTF-8");
            OutputStream os = conn.getOutputStream();
            os.write(bytes);
            os.flush();
            os.close();
            int code = conn.getResponseCode();
            return code >= 200 && code < 300;
        } catch (Exception e) {
            Log.w("PlayMaxCloudSync", "Falha no POST em lote para " + urlStr + ": " + e.getMessage());
            return false;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private static void appendMissingFavorites(JSONArray batch, Set<String> localIds, Set<String> remoteIds, String streamType) {
        if (localIds == null || localIds.isEmpty()) {
            return;
        }
        for (String id : localIds) {
            if (id != null && !id.trim().isEmpty() && !remoteIds.contains(id)) {
                try {
                    JSONObject obj = new JSONObject();
                    obj.put("stream_id", id.trim());
                    obj.put("stream_type", streamType);
                    batch.put(obj);
                } catch (Exception ignored) {
                }
            }
        }
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.utils.CloudSyncManager$1, reason: invalid class name */
    static final class AnonymousClass1 implements Runnable {
        final Context captured_context;
        final String captured_username;

        AnonymousClass1(Context context, String str) {
            this.captured_context = context;
            this.captured_username = str;
        }

        @Override // java.lang.Runnable
        public void run() {
            try {
                HttpURLConnection httpURLConnection = (HttpURLConnection) new URL("https://painel.ricardtv.top/api/v2/favorites?profile_id=" + URLEncoder.encode(this.captured_username, Key.STRING_CHARSET_NAME)).openConnection();
                httpURLConnection.setRequestMethod("GET");
                httpURLConnection.setConnectTimeout(3500);
                httpURLConnection.setReadTimeout(3500);
                httpURLConnection.setRequestProperty(HttpHeaders.ACCEPT, "application/json");
                if (httpURLConnection.getResponseCode() == 200) {
                    BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream(), Key.STRING_CHARSET_NAME));
                    StringBuilder sb = new StringBuilder();
                    while (true) {
                        String line = bufferedReader.readLine();
                        if (line == null) {
                            break;
                        } else {
                            sb.append(line);
                        }
                    }
                    bufferedReader.close();
                    JSONObject jSONObjectOptJSONObject = new JSONObject(sb.toString()).optJSONObject("data");
                    if (jSONObjectOptJSONObject != null) {
                        SharedPreferences vodFavPrefs = this.captured_context.getSharedPreferences("vod_favorites", 0);
                        SharedPreferences liveStatePrefs = this.captured_context.getSharedPreferences("live_channel_state", 0);
                        Set<String> localMovies = new HashSet<>(vodFavPrefs.getStringSet("favorite_ids", new HashSet<>()));
                        Set<String> localSeries = new HashSet<>(vodFavPrefs.getStringSet("favorite_series_ids", new HashSet<>()));
                        Set<String> localLive = new HashSet<>(liveStatePrefs.getStringSet("favorite_live_ids", new HashSet<>()));

                        HashSet<String> remoteMovies = new HashSet<>();
                        JSONArray jSONArrayOptJSONArray = jSONObjectOptJSONObject.optJSONArray("movie");
                        if (jSONArrayOptJSONArray != null) {
                            for (int i = 0; i < jSONArrayOptJSONArray.length(); i++) {
                                remoteMovies.add(String.valueOf(jSONArrayOptJSONArray.opt(i)));
                            }
                        }

                        HashSet<String> remoteSeries = new HashSet<>();
                        JSONArray jSONArrayOptJSONArray2 = jSONObjectOptJSONObject.optJSONArray("series");
                        if (jSONArrayOptJSONArray2 != null) {
                            for (int i2 = 0; i2 < jSONArrayOptJSONArray2.length(); i2++) {
                                remoteSeries.add(String.valueOf(jSONArrayOptJSONArray2.opt(i2)));
                            }
                        }

                        HashSet<String> remoteLive = new HashSet<>();
                        JSONArray jSONArrayOptJSONArray3 = jSONObjectOptJSONObject.optJSONArray("live");
                        if (jSONArrayOptJSONArray3 != null) {
                            for (int i3 = 0; i3 < jSONArrayOptJSONArray3.length(); i3++) {
                                remoteLive.add(String.valueOf(jSONArrayOptJSONArray3.opt(i3)));
                            }
                        }

                        // Envia em lote para a API qualquer favorito local ausente na nuvem (sem apagar dados locais)
                        JSONArray missingBatch = new JSONArray();
                        appendMissingFavorites(missingBatch, localMovies, remoteMovies, "movie");
                        appendMissingFavorites(missingBatch, localSeries, remoteSeries, "series");
                        appendMissingFavorites(missingBatch, localLive, remoteLive, "live");
                        if (missingBatch.length() > 0) {
                            JSONObject batchPayload = new JSONObject();
                            batchPayload.put("profile_id", this.captured_username);
                            batchPayload.put("favorites", missingBatch);
                            boolean uploaded = postJsonSync("https://painel.ricardtv.top/api/v2/favorites", batchPayload);
                            Log.i("PlayMaxCloudSync", "Upload em lote de " + missingBatch.length() + " favoritos locais para API v2: " + uploaded);
                        }

                        remoteMovies.addAll(localMovies);
                        remoteSeries.addAll(localSeries);
                        remoteLive.addAll(localLive);

                        vodFavPrefs.edit()
                                .putStringSet("favorite_ids", remoteMovies)
                                .putStringSet("favorite_series_ids", remoteSeries)
                                .commit();
                        liveStatePrefs.edit()
                                .putStringSet("favorite_live_ids", remoteLive)
                                .commit();

                        Log.i("PlayMaxCloudSync", "Favoritos (filmes, series, canais) sincronizados com merge da API v2!");
                        this.captured_context.sendBroadcast(new Intent("com.studio.gpcpro.FAVORITES_UPDATED"));
                    }
                }
            } catch (Exception unused) {
            }
        }
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.utils.CloudSyncManager$2, reason: invalid class name */
    static final class AnonymousClass2 implements Runnable {
        final Context captured_context;
        final String captured_username;

        AnonymousClass2(Context context, String str) {
            this.captured_context = context;
            this.captured_username = str;
        }

        private static void mergeWatchedLiveIds(Context context, ArrayList arrayList) {
            if (context != null) {
                SharedPreferences sharedPreferences = context.getSharedPreferences("live_channel_state", 0);
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < arrayList.size(); i++) {
                    if (i > 0) {
                        sb.append(",");
                    }
                    sb.append((String) arrayList.get(i));
                }
                sharedPreferences.edit().putString("watched_live_ids", sb.toString()).commit();
            }
        }

        private static void saveDur(SharedPreferences.Editor editor, String str, JSONObject jSONObject) {
            long jOptLong = jSONObject.optLong("duration", 0L);
            if (jOptLong > 0) {
                editor.putLong(str + "_duration", jOptLong);
            }
        }

        @Override // java.lang.Runnable
        public void run() {
            try {
                HttpURLConnection httpURLConnection = (HttpURLConnection) new URL("https://painel.ricardtv.top/api/v2/progress?profile_id=" + URLEncoder.encode(this.captured_username, Key.STRING_CHARSET_NAME)).openConnection();
                httpURLConnection.setRequestMethod("GET");
                httpURLConnection.setConnectTimeout(3500);
                httpURLConnection.setReadTimeout(3500);
                httpURLConnection.setRequestProperty(HttpHeaders.ACCEPT, "application/json");
                if (httpURLConnection.getResponseCode() == 200) {
                    BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream(), Key.STRING_CHARSET_NAME));
                    StringBuilder sb = new StringBuilder();
                    while (true) {
                        String line = bufferedReader.readLine();
                        if (line == null) {
                            break;
                        } else {
                            sb.append(line);
                        }
                    }
                    bufferedReader.close();
                    JSONArray jSONArrayOptJSONArray = new JSONObject(sb.toString()).optJSONArray("data");
                    if (jSONArrayOptJSONArray != null) {
                        SharedPreferences progressPrefs = this.captured_context.getSharedPreferences("vod_progress", 0);
                        SharedPreferences deletedPrefs = this.captured_context.getSharedPreferences("vod_progress_deleted", 0);
                        Map<String, ?> deletedMap = deletedPrefs.getAll();
                        Map<String, ?> localProgressMap = progressPrefs.getAll();
                        SharedPreferences.Editor editorEdit = progressPrefs.edit();
                        ArrayList<String> arrayList = new ArrayList<>();
                        HashSet<String> remoteKeys = new HashSet<>();
                        final HashSet<String> remoteIdsToDelete = new HashSet<>();
                        for (int i = 0; i < jSONArrayOptJSONArray.length(); i++) {
                            JSONObject jSONObjectOptJSONObject = jSONArrayOptJSONArray.optJSONObject(i);
                            if (jSONObjectOptJSONObject != null) {
                                int rawStreamId = jSONObjectOptJSONObject.optInt("stream_id");
                                int iOptInt = rawStreamId;
                                int iOptInt2 = jSONObjectOptJSONObject.optInt(EpisodeActivity.EXTRA_SERIES_ID);
                                if (iOptInt == 0) {
                                    iOptInt = iOptInt2;
                                }
                                if (iOptInt > 0) {
                                    String strOptString = jSONObjectOptJSONObject.optString("stream_type");
                                    if ("live".equalsIgnoreCase(strOptString)) {
                                        String strValueOf = String.valueOf(iOptInt);
                                        if (!arrayList.contains(strValueOf)) {
                                            arrayList.add(strValueOf);
                                        }
                                    } else {
                                        boolean isDeletedLocally = deletedMap.containsKey(String.valueOf(iOptInt))
                                            || (iOptInt2 > 0 && deletedMap.containsKey(String.valueOf(iOptInt2)))
                                            || (rawStreamId > 0 && deletedMap.containsKey(String.valueOf(rawStreamId)));
                                        if (isDeletedLocally) {
                                            if (rawStreamId > 0) {
                                                remoteIdsToDelete.add(String.valueOf(rawStreamId));
                                            }
                                            if (iOptInt2 > 0) {
                                                remoteIdsToDelete.add(String.valueOf(iOptInt2));
                                            }
                                            continue;
                                        }
                                        long jOptLong = jSONObjectOptJSONObject.optLong("current_time", 1000L);
                                        boolean z = iOptInt2 > 0;
                                        if (!z && strOptString != null && strOptString.toLowerCase().contains("seri")) {
                                            z = true;
                                        }
                                        if (!z && jSONObjectOptJSONObject.optInt("season_num", 0) > 0) {
                                            z = true;
                                        }
                                        if (z) {
                                            if (iOptInt2 > 0) {
                                                iOptInt = iOptInt2;
                                            }
                                            int iOptInt3 = jSONObjectOptJSONObject.optInt("season_num", 1);
                                            int iOptInt4 = jSONObjectOptJSONObject.optInt("episode_num", 1);
                                            String str = iOptInt + "_s" + iOptInt3 + "_e" + iOptInt4;
                                            remoteKeys.add(str);
                                            remoteKeys.add(iOptInt + "_s1_e1");
                                            editorEdit.putLong(str, jOptLong);
                                            saveDur(editorEdit, str, jSONObjectOptJSONObject);
                                            editorEdit.putLong(iOptInt + "_s1_e1", jOptLong);
                                            editorEdit.putString("series_" + iOptInt + "_last_key", str);
                                            editorEdit.putInt("series_" + iOptInt + "_last_season", iOptInt3);
                                            editorEdit.putInt("series_" + iOptInt + "_last_episode", iOptInt4);
                                        } else {
                                            String strValueOf2 = String.valueOf(iOptInt);
                                            remoteKeys.add(strValueOf2);
                                            editorEdit.putLong(strValueOf2, jOptLong);
                                            saveDur(editorEdit, strValueOf2, jSONObjectOptJSONObject);
                                        }
                                    }
                                }
                            }
                        }
                        editorEdit.commit();

                        // Sobe em background para não bloquear a abertura imediata do Histórico na UI
                        final Map<String, ?> pendingMap = localProgressMap;
                        final HashSet<String> existingRemoteKeys = new HashSet<>(remoteKeys);
                        final HashSet<String> deletedLocalIds = new HashSet<>(deletedMap.keySet());
                        final String targetUsername = this.captured_username;
                        new Thread(new Runnable() {
                            @Override
                            public void run() {
                                for (String delSid : remoteIdsToDelete) {
                                    HttpURLConnection delConn = null;
                                    try {
                                        delConn = (HttpURLConnection) new URL(
                                            "https://painel.ricardtv.top/api/v2/progress?profile_id="
                                                + URLEncoder.encode(targetUsername, Key.STRING_CHARSET_NAME)
                                                + "&stream_id="
                                                + URLEncoder.encode(delSid, Key.STRING_CHARSET_NAME)
                                        ).openConnection();
                                        delConn.setRequestMethod("DELETE");
                                        delConn.setConnectTimeout(4000);
                                        delConn.setReadTimeout(4000);
                                        delConn.getResponseCode();
                                    } catch (Exception ignored) {
                                    } finally {
                                        if (delConn != null) {
                                            delConn.disconnect();
                                        }
                                    }
                                }
                                HashSet<Integer> remoteSeriesIds = new HashSet<>();
                                for (String rk : existingRemoteKeys) {
                                    if (rk != null && rk.contains("_s")) {
                                        try {
                                            remoteSeriesIds.add(Integer.parseInt(rk.substring(0, rk.indexOf("_s"))));
                                        } catch (Exception ignored) {
                                        }
                                    }
                                }
                                for (Map.Entry<String, ?> entry : pendingMap.entrySet()) {
                                    String key = entry.getKey();
                                    Object val = entry.getValue();
                                    if (key == null || key.endsWith("_duration") || existingRemoteKeys.contains(key)) {
                                        continue;
                                    }
                                    String baseId = key;
                                    if (baseId.startsWith("series_")) {
                                        baseId = baseId.substring(7);
                                    }
                                    int underIdx = baseId.indexOf('_');
                                    if (underIdx > 0) {
                                        baseId = baseId.substring(0, underIdx);
                                    }
                                    if (deletedLocalIds.contains(baseId)) {
                                        continue;
                                    }
                                    long pos = (val instanceof Number) ? ((Number) val).longValue() : 0L;
                                    if (pos < 0) {
                                        pos = 0L;
                                    }
                                    try {
                                        JSONObject up = new JSONObject();
                                        up.put("profile_id", targetUsername);
                                        Object durObj = pendingMap.get(key + "_duration");
                                        long dur = (durObj instanceof Number) ? ((Number) durObj).longValue() : 0L;
                                        up.put("current_time", pos);
                                        up.put("duration", dur);
                                        up.put("device", "Play Max");
                                        if (key.matches("^\\d+$")) {
                                            up.put("stream_type", "movie");
                                            up.put("stream_id", Integer.parseInt(key));
                                            postJsonSync("https://painel.ricardtv.top/api/v2/progress", up);
                                        } else if (key.matches("^\\d+_s\\d+_e\\d+$")) {
                                            String[] parts = key.split("_s|_e");
                                            int sId = Integer.parseInt(parts[0]);
                                            int sNum = Integer.parseInt(parts[1]);
                                            int eNum = Integer.parseInt(parts[2]);
                                            remoteSeriesIds.add(sId);
                                            up.put("stream_type", "series");
                                            up.put("stream_id", sId);
                                            up.put(EpisodeActivity.EXTRA_SERIES_ID, sId);
                                            up.put("season_num", sNum);
                                            up.put("episode_num", eNum);
                                            postJsonSync("https://painel.ricardtv.top/api/v2/progress", up);
                                        } else if (key.matches("^series_\\d+_last_key$")) {
                                            int sId = Integer.parseInt(key.replace("series_", "").replace("_last_key", ""));
                                            if (!remoteSeriesIds.contains(sId)) {
                                                Object sObj = pendingMap.get("series_" + sId + "_last_season");
                                                Object eObj = pendingMap.get("series_" + sId + "_last_episode");
                                                int sNum = (sObj instanceof Number) ? ((Number) sObj).intValue() : 1;
                                                int eNum = (eObj instanceof Number) ? ((Number) eObj).intValue() : 1;
                                                remoteSeriesIds.add(sId);
                                                up.put("stream_type", "series");
                                                up.put("stream_id", sId);
                                                up.put(EpisodeActivity.EXTRA_SERIES_ID, sId);
                                                up.put("season_num", sNum);
                                                up.put("episode_num", eNum);
                                                postJsonSync("https://painel.ricardtv.top/api/v2/progress", up);
                                            }
                                        }
                                    } catch (Exception ignored) {
                                    }
                                }
                            }
                        }).start();

                        mergeWatchedLiveIds(this.captured_context, arrayList);
                        Log.i("PlayMaxCloudSync", "Historico / Progresso sincronizado com merge da API v2!");
                        this.captured_context.sendBroadcast(new Intent("com.studio.gpcpro.PROGRESS_UPDATED"));
                    }
                }
            } catch (Exception unused) {
            }
        }
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.utils.CloudSyncManager$6, reason: invalid class name */
    static final class AnonymousClass6 implements Runnable {
        final Context captured_context;
        final String captured_username;

        AnonymousClass6(Context context, String str) {
            this.captured_context = context;
            this.captured_username = str;
        }

        @Override // java.lang.Runnable
        public void run() {
            try {
                HttpURLConnection httpURLConnection = (HttpURLConnection) new URL("https://painel.ricardtv.top/api/v2/preferences?profile_id=" + URLEncoder.encode(this.captured_username, Key.STRING_CHARSET_NAME)).openConnection();
                httpURLConnection.setRequestMethod("GET");
                httpURLConnection.setConnectTimeout(3500);
                httpURLConnection.setReadTimeout(3500);
                httpURLConnection.setRequestProperty(HttpHeaders.ACCEPT, "application/json");
                if (httpURLConnection.getResponseCode() == 200) {
                    BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream(), Key.STRING_CHARSET_NAME));
                    StringBuilder sb = new StringBuilder();
                    while (true) {
                        String line = bufferedReader.readLine();
                        if (line == null) {
                            break;
                        } else {
                            sb.append(line);
                        }
                    }
                    bufferedReader.close();
                    JSONObject jSONObjectOptJSONObject = new JSONObject(sb.toString()).optJSONObject("data");
                    if (jSONObjectOptJSONObject != null) {
                        if (jSONObjectOptJSONObject.has("group_channels") && !jSONObjectOptJSONObject.isNull("group_channels")) {
                            ChannelGroupPrefs.setGroupingEnabled(this.captured_context, jSONObjectOptJSONObject.optBoolean("group_channels", true));
                        }
                        if (jSONObjectOptJSONObject.has("preferred_quality") && !jSONObjectOptJSONObject.isNull("preferred_quality")) {
                            ChannelGroupPrefs.setPreferredQuality(this.captured_context, jSONObjectOptJSONObject.optString("preferred_quality", "HD"));
                        }
                        if (!jSONObjectOptJSONObject.has("auto_fallback") || jSONObjectOptJSONObject.isNull("auto_fallback")) {
                            return;
                        }
                        ChannelGroupPrefs.setAutoFallbackEnabled(this.captured_context, jSONObjectOptJSONObject.optBoolean("auto_fallback", true));
                        Log.i("PlayMaxCloudSync", "Preferencias sincronizadas da nuvem");
                    }
                }
            } catch (Exception unused) {
            }
        }
    }

    public static void saveLiveWatchedCloud(Context context, int i) {
        if (context == null) {
            return;
        }
        try {
            String username = new SessionManager(context).getUsername();
            if (username == null || username.trim().length() <= 0) {
                return;
            }
            new Thread(new Runnable() { // from class: com.studio.gpcpro.iptv.utils.CloudSyncManager.5
                final int captured_channelId = i;
                final String captured_username = username;

                @Override // java.lang.Runnable
                public void run() {
                    try {
                        JSONObject jSONObject = new JSONObject();
                        jSONObject.put("profile_id", captured_username);
                        jSONObject.put("stream_id", captured_channelId);
                        jSONObject.put("stream_type", "live");
                        jSONObject.put("current_time", 1);
                        jSONObject.put("duration", 0);
                        jSONObject.put("device", "Play Max");
                        byte[] bytes = jSONObject.toString().getBytes(Key.STRING_CHARSET_NAME);
                        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL("https://painel.ricardtv.top/api/v2/progress").openConnection();
                        httpURLConnection.setRequestMethod("POST");
                        httpURLConnection.setDoOutput(true);
                        httpURLConnection.setConnectTimeout(PlaybackException.ERROR_CODE_DRM_UNSPECIFIED);
                        httpURLConnection.setReadTimeout(PlaybackException.ERROR_CODE_DRM_UNSPECIFIED);
                        httpURLConnection.setRequestProperty(HttpHeaders.CONTENT_TYPE, "application/json; charset=UTF-8");
                        OutputStream outputStream = httpURLConnection.getOutputStream();
                        outputStream.write(bytes);
                        outputStream.flush();
                        outputStream.close();
                        Log.i("PlayMaxCloudSync", "Canal assistido enviado para nuvem (HTTP " + httpURLConnection.getResponseCode() + ")");
                    } catch (Exception unused) {
                    }
                }
            }).start();
        } catch (Exception unused) {
        }
    }

    public static void savePreferencesCloud(Context context) {
        if (context == null) {
            return;
        }
        try {
            String username = new SessionManager(context).getUsername();
            if (username == null || username.trim().length() <= 0) {
                return;
            }
            new Thread(new Runnable() { // from class: com.studio.gpcpro.iptv.utils.CloudSyncManager.7
                final Context captured_context = context;
                final String captured_username = username;

                @Override // java.lang.Runnable
                public void run() {
                    try {
                        JSONObject jSONObject = new JSONObject();
                        jSONObject.put("profile_id", captured_username);
                        jSONObject.put("group_channels", ChannelGroupPrefs.isGroupingEnabled(captured_context));
                        jSONObject.put("preferred_quality", ChannelGroupPrefs.getPreferredQuality(captured_context));
                        jSONObject.put("auto_fallback", ChannelGroupPrefs.isAutoFallbackEnabled(captured_context));
                        byte[] bytes = jSONObject.toString().getBytes(Key.STRING_CHARSET_NAME);
                        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL("https://painel.ricardtv.top/api/v2/preferences").openConnection();
                        httpURLConnection.setRequestMethod("POST");
                        httpURLConnection.setDoOutput(true);
                        httpURLConnection.setConnectTimeout(PlaybackException.ERROR_CODE_DRM_UNSPECIFIED);
                        httpURLConnection.setReadTimeout(PlaybackException.ERROR_CODE_DRM_UNSPECIFIED);
                        httpURLConnection.setRequestProperty(HttpHeaders.CONTENT_TYPE, "application/json; charset=UTF-8");
                        OutputStream outputStream = httpURLConnection.getOutputStream();
                        outputStream.write(bytes);
                        outputStream.flush();
                        outputStream.close();
                        Log.i("PlayMaxCloudSync", "Preferencias enviadas para nuvem (HTTP " + httpURLConnection.getResponseCode() + ")");
                    } catch (Exception unused) {
                    }
                }
            }).start();
        } catch (Exception unused) {
        }
    }

    public static void saveProgressCloud(Context context, String str, long j, long j2, String str2, int i, int i2) {
        if (context == null) {
            return;
        }
        try {
            // Se o usuário voltou a assistir o item, remove da lista de excluídos do histórico
            String clearId = (str2 != null && !str2.isEmpty()) ? str2 : str;
            if (clearId != null && !clearId.trim().isEmpty()) {
                context.getSharedPreferences("vod_progress_deleted", 0).edit().remove(clearId.trim()).apply();
            }
            String username = new SessionManager(context).getUsername();
            if (username == null || username.trim().length() <= 0) {
                return;
            }
            new Thread(new Runnable() { // from class: com.studio.gpcpro.iptv.utils.CloudSyncManager.4
                final long captured_duration = j2;
                final int captured_episode = i2;
                final long captured_position = j;
                final int captured_season = i;
                final String captured_seriesId = str2;
                final String captured_streamKey = str;
                final String captured_username = username;

                @Override // java.lang.Runnable
                public void run() {
                    try {
                        JSONObject jSONObject = new JSONObject();
                        jSONObject.put("profile_id", captured_username);
                        String str3 = captured_seriesId;
                        if (str3 == null || str3.isEmpty()) {
                            jSONObject.put("stream_type", "movie");
                            jSONObject.put("stream_id", Integer.parseInt(captured_streamKey));
                        } else {
                            jSONObject.put("stream_type", "series");
                            int i3 = Integer.parseInt(captured_seriesId);
                            jSONObject.put("stream_id", i3);
                            jSONObject.put(EpisodeActivity.EXTRA_SERIES_ID, i3);
                            jSONObject.put("season_num", captured_season);
                            jSONObject.put("episode_num", captured_episode);
                        }
                        jSONObject.put("current_time", captured_position);
                        jSONObject.put("duration", captured_duration);
                        jSONObject.put("device", "Play Max");
                        byte[] bytes = jSONObject.toString().getBytes(Key.STRING_CHARSET_NAME);
                        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL("https://painel.ricardtv.top/api/v2/progress").openConnection();
                        httpURLConnection.setRequestMethod("POST");
                        httpURLConnection.setDoOutput(true);
                        httpURLConnection.setConnectTimeout(PlaybackException.ERROR_CODE_DRM_UNSPECIFIED);
                        httpURLConnection.setReadTimeout(PlaybackException.ERROR_CODE_DRM_UNSPECIFIED);
                        httpURLConnection.setRequestProperty(HttpHeaders.CONTENT_TYPE, "application/json; charset=UTF-8");
                        OutputStream outputStream = httpURLConnection.getOutputStream();
                        outputStream.write(bytes);
                        outputStream.flush();
                        outputStream.close();
                        Log.i("PlayMaxCloudSync", "Progresso enviado para a nuvem com sucesso! HTTP " + httpURLConnection.getResponseCode());
                    } catch (Exception unused) {
                    }
                }
            }).start();
        } catch (Exception unused) {
        }
    }

    public static void syncAll(Context context) {
        if (context == null) {
            return;
        }
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (jCurrentTimeMillis - lastSyncTime < 5000) {
            return;
        }
        lastSyncTime = jCurrentTimeMillis;
        syncFavorites(context);
        syncProgress(context);
        syncPreferences(context);
    }

    public static void syncAllBlocking(Context context) {
        if (context == null) {
            return;
        }
        syncFavoritesBlocking(context);
        syncProgressBlocking(context);
        syncPreferencesBlocking(context);
    }

    public static void syncFavorites(Context context) {
        if (context == null) {
            return;
        }
        try {
            String username = new SessionManager(context).getUsername();
            if (username == null || username.trim().length() <= 0) {
                return;
            }
            new Thread(new AnonymousClass1(context, username)).start();
        } catch (Exception unused) {
        }
    }

    public static void syncFavoritesBlocking(Context context) {
        if (context == null) {
            return;
        }
        try {
            String username = new SessionManager(context).getUsername();
            if (username == null || username.trim().length() <= 0) {
                return;
            }
            new AnonymousClass1(context, username).run();
        } catch (Exception unused) {
        }
    }

    public static void syncPreferences(Context context) {
        if (context == null) {
            return;
        }
        try {
            String username = new SessionManager(context).getUsername();
            if (username == null || username.trim().length() <= 0) {
                return;
            }
            new Thread(new AnonymousClass6(context, username)).start();
        } catch (Exception unused) {
        }
    }

    public static void syncPreferencesBlocking(Context context) {
        if (context == null) {
            return;
        }
        try {
            String username = new SessionManager(context).getUsername();
            if (username == null || username.trim().length() <= 0) {
                return;
            }
            new AnonymousClass6(context, username).run();
        } catch (Exception unused) {
        }
    }

    public static void syncProgress(Context context) {
        if (context == null) {
            return;
        }
        try {
            String username = new SessionManager(context).getUsername();
            if (username == null || username.trim().length() <= 0) {
                return;
            }
            new Thread(new AnonymousClass2(context, username)).start();
        } catch (Exception unused) {
        }
    }

    public static void syncProgressBlocking(Context context) {
        if (context == null) {
            return;
        }
        try {
            String username = new SessionManager(context).getUsername();
            if (username == null || username.trim().length() <= 0) {
                return;
            }
            new AnonymousClass2(context, username).run();
        } catch (Exception unused) {
        }
    }

    public static void toggleFavoriteCloud(Context context, int i, String str, boolean z) {
        if (context == null) {
            return;
        }
        try {
            String username = new SessionManager(context).getUsername();
            if (username == null || username.trim().length() <= 0) {
                return;
            }
            new Thread(new Runnable() { // from class: com.studio.gpcpro.iptv.utils.CloudSyncManager.3
                final boolean captured_isFavorite = z;
                final int captured_streamId = i;
                final String captured_streamType = str;
                final String captured_username = username;

                @Override // java.lang.Runnable
                public void run() {
                    try {
                        JSONObject jSONObject = new JSONObject();
                        jSONObject.put("profile_id", captured_username);
                        jSONObject.put("stream_id", captured_streamId);
                        jSONObject.put("stream_type", captured_streamType);
                        jSONObject.put("is_favorite", captured_isFavorite);
                        byte[] bytes = jSONObject.toString().getBytes(Key.STRING_CHARSET_NAME);
                        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL("https://painel.ricardtv.top/api/v2/favorites").openConnection();
                        httpURLConnection.setRequestMethod("POST");
                        httpURLConnection.setDoOutput(true);
                        httpURLConnection.setConnectTimeout(PlaybackException.ERROR_CODE_DRM_UNSPECIFIED);
                        httpURLConnection.setReadTimeout(PlaybackException.ERROR_CODE_DRM_UNSPECIFIED);
                        httpURLConnection.setRequestProperty(HttpHeaders.CONTENT_TYPE, "application/json; charset=UTF-8");
                        OutputStream outputStream = httpURLConnection.getOutputStream();
                        outputStream.write(bytes);
                        outputStream.flush();
                        outputStream.close();
                        Log.i("PlayMaxCloudSync", "Favorito atualizado na nuvem (HTTP " + httpURLConnection.getResponseCode() + ")");
                    } catch (Exception unused) {
                    }
                }
            }).start();
        } catch (Exception unused) {
        }
    }
}

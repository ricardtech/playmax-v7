package com.studio.gpcpro.iptv.utils;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.Toast;
import androidx.media3.common.PlaybackException;
import com.bumptech.glide.load.Key;
import com.studio.gpcpro.R;
import com.studio.gpcpro.iptv.data.SessionManager;
import com.studio.gpcpro.telemetry.AptabaseClient;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.HashSet;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes3.dex */
public final class DetailActionHelper {
    public static void bind(final Activity activity, final int i, final boolean z) {
        View viewFindViewById;
        if (activity == null) {
            return;
        }
        try {
            View viewFindViewById2 = activity.findViewById(R.id.btn_back);
            if (viewFindViewById2 != null) {
                viewFindViewById2.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.utils.DetailActionHelper.1
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        Activity activity2 = activity;
                        if (activity2 != null) {
                            activity2.finish();
                        }
                    }
                });
            }
            int identifier = activity.getResources().getIdentifier("btn_remove_history", "id", activity.getPackageName());
            if (identifier == 0 || (viewFindViewById = activity.findViewById(identifier)) == null) {
                return;
            }
            viewFindViewById.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.utils.DetailActionHelper.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    DetailActionHelper.removeProgress(activity, i, z);
                    Activity activity2 = activity;
                    if (activity2 != null) {
                        activity2.finish();
                    }
                }
            });
        } catch (Exception unused) {
        }
    }

    private static void sendDeleteProgressRequest(String username, String streamId) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(
                "https://painel.ricardtv.top/api/v2/progress?profile_id="
                    + URLEncoder.encode(username, Key.STRING_CHARSET_NAME)
                    + "&stream_id="
                    + URLEncoder.encode(streamId, Key.STRING_CHARSET_NAME)
            ).openConnection();
            conn.setRequestMethod("DELETE");
            conn.setConnectTimeout(PlaybackException.ERROR_CODE_DRM_UNSPECIFIED);
            conn.setReadTimeout(PlaybackException.ERROR_CODE_DRM_UNSPECIFIED);
            conn.getResponseCode();
        } catch (Exception unused) {
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    public static void removeProgress(Context context, final int i, boolean z) {
        if (context == null) {
            return;
        }
        try {
            SharedPreferences sharedPreferences = context.getSharedPreferences("vod_progress", 0);
            SharedPreferences.Editor editorEdit = sharedPreferences.edit();
            String strValueOf = String.valueOf(i);
            editorEdit.remove(strValueOf);
            String str = strValueOf + "_";
            String str2 = "series_" + strValueOf;
            String str3 = str2 + "_";
            editorEdit.remove(str2);
            for (String str4 : sharedPreferences.getAll().keySet()) {
                if (str4 != null && (str4.equals(strValueOf) || str4.startsWith(str) || str4.equals(str2) || str4.startsWith(str3))) {
                    editorEdit.remove(str4);
                }
            }
            editorEdit.commit();
            context.getSharedPreferences("vod_progress_deleted", 0)
                .edit()
                .putLong(strValueOf, System.currentTimeMillis())
                .commit();
            context.sendBroadcast(new Intent("com.studio.gpcpro.PROGRESS_UPDATED"));
            Toast.makeText(context, "Removido do histórico com sucesso!", 0).show();
            String sessionUser = null;
            try {
                sessionUser = new SessionManager(context).getUsername();
            } catch (Exception unused) {
            }
            if (sessionUser == null || sessionUser.trim().isEmpty()) {
                sessionUser = AptabaseClient.getCurrentUsername();
            }
            final String currentUsername = sessionUser != null ? sessionUser.trim() : "";
            if (currentUsername.isEmpty()) {
                return;
            }
            new Thread(new Runnable() { // from class: com.studio.gpcpro.iptv.utils.DetailActionHelper.3
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        String targetId = String.valueOf(i);
                        sendDeleteProgressRequest(currentUsername, targetId);
                        // Remove também episódios salvos com stream_id do episódio e series_id == i
                        HttpURLConnection getConn = (HttpURLConnection) new URL(
                            "https://painel.ricardtv.top/api/v2/progress?profile_id="
                                + URLEncoder.encode(currentUsername, Key.STRING_CHARSET_NAME)
                        ).openConnection();
                        getConn.setRequestMethod("GET");
                        getConn.setConnectTimeout(4000);
                        getConn.setReadTimeout(4000);
                        if (getConn.getResponseCode() == 200) {
                            BufferedReader br = new BufferedReader(new InputStreamReader(getConn.getInputStream(), Key.STRING_CHARSET_NAME));
                            StringBuilder sb = new StringBuilder();
                            String line;
                            while ((line = br.readLine()) != null) {
                                sb.append(line);
                            }
                            br.close();
                            JSONArray arr = new JSONObject(sb.toString()).optJSONArray("data");
                            if (arr != null) {
                                HashSet<String> extraIds = new HashSet<>();
                                for (int idx = 0; idx < arr.length(); idx++) {
                                    JSONObject item = arr.optJSONObject(idx);
                                    if (item == null) continue;
                                    String sid = item.optString("stream_id", "");
                                    String serId = item.optString("series_id", "");
                                    if ((targetId.equals(serId) || targetId.equals(sid)) && !sid.isEmpty() && !targetId.equals(sid)) {
                                        extraIds.add(sid);
                                    }
                                }
                                for (String extraSid : extraIds) {
                                    sendDeleteProgressRequest(currentUsername, extraSid);
                                }
                            }
                        }
                        getConn.disconnect();
                    } catch (Exception unused) {
                    }
                }
            }).start();
        } catch (Exception unused) {
        }
    }
}

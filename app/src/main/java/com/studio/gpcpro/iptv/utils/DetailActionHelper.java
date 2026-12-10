package com.studio.gpcpro.iptv.utils;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.Toast;
import androidx.media3.common.PlaybackException;
import com.bumptech.glide.load.Key;
import com.studio.gpcpro.R;
import com.studio.gpcpro.telemetry.AptabaseClient;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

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
            editorEdit.apply();
            Toast.makeText(context, "Removido do histórico com sucesso!", 0).show();
            final String currentUsername = AptabaseClient.getCurrentUsername();
            if (currentUsername == null || currentUsername.isEmpty()) {
                return;
            }
            new Thread(new Runnable() { // from class: com.studio.gpcpro.iptv.utils.DetailActionHelper.3
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL("https://painel.ricardtv.top/api/v2/progress?profile_id=" + URLEncoder.encode(currentUsername, Key.STRING_CHARSET_NAME) + "&stream_id=" + i).openConnection();
                        httpURLConnection.setRequestMethod("DELETE");
                        httpURLConnection.setConnectTimeout(PlaybackException.ERROR_CODE_DRM_UNSPECIFIED);
                        httpURLConnection.setReadTimeout(PlaybackException.ERROR_CODE_DRM_UNSPECIFIED);
                        httpURLConnection.getResponseCode();
                    } catch (Exception unused) {
                    }
                }
            }).start();
        } catch (Exception unused) {
        }
    }
}

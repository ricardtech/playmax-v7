package com.studio.gpcpro.iptv.utils;

import android.app.Activity;
import android.view.View;
import android.widget.Toast;
import androidx.media3.ui.PlayerView;

/* JADX INFO: loaded from: classes3.dex */
public final class VodAspectHelper {
    public static void attach(final Activity activity, final PlayerView playerView) {
        View viewFindViewById;
        if (activity == null || playerView == null) {
            return;
        }
        try {
            playerView.setResizeMode(activity.getSharedPreferences("player_prefs", 0).getInt("vod_resize_mode", 0));
            int identifier = activity.getResources().getIdentifier("btnAspectRatio", "id", activity.getPackageName());
            if (identifier == 0 || (viewFindViewById = activity.findViewById(identifier)) == null) {
                return;
            }
            viewFindViewById.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.utils.VodAspectHelper.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    int i;
                    String str;
                    try {
                        PlayerView playerView2 = playerView;
                        int resizeMode = playerView2.getResizeMode();
                        if (resizeMode == 0) {
                            i = 3;
                            str = "Proporção: Preencher Tela";
                        } else if (resizeMode == 3) {
                            i = 4;
                            str = "Proporção: Zoom (Tela Cheia)";
                        } else if (resizeMode == 4) {
                            i = 1;
                            str = "Proporção: Largura Fixa";
                        } else {
                            i = 0;
                            str = "Proporção: Original (Ajustar)";
                        }
                        playerView2.setResizeMode(i);
                        activity.getSharedPreferences("player_prefs", 0).edit().putInt("vod_resize_mode", i).apply();
                        Toast.makeText(activity, str, 0).show();
                    } catch (Exception unused) {
                    }
                }
            });
        } catch (Exception unused) {
        }
    }
}

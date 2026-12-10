package com.ricardtech.pip;

import android.app.PendingIntent;
import android.app.PictureInPictureParams;
import android.app.RemoteAction;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.util.Rational;
import android.view.View;
import androidx.core.content.ContextCompat;
import androidx.core.location.LocationRequestCompat;
import androidx.media3.exoplayer.ExoPlayer;
import com.studio.gpcpro.R;
import com.studio.gpcpro.iptv.ui.vod.VodPlayerActivity;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes3.dex */
public final class PipActionsHelper {
    private static boolean isReceiverRegistered = false;
    private static PipBroadcastReceiver receiver = null;

    public static PictureInPictureParams buildPipParams(VodPlayerActivity vodPlayerActivity) {
        int i;
        String str;
        if (Build.VERSION.SDK_INT < 26) {
            return null;
        }
        PictureInPictureParams.Builder builder = new PictureInPictureParams.Builder();
        builder.setAspectRatio(new Rational(16, 9));
        ArrayList arrayList = new ArrayList();
        String packageName = vodPlayerActivity.getPackageName();
        Intent intent = new Intent("com.ricardtech.playmax.PIP_ACTION");
        intent.setPackage(packageName);
        intent.putExtra("action_type", "rewind");
        arrayList.add(new RemoteAction(Icon.createWithResource(vodPlayerActivity, R.drawable.ic_player_rewind_10), "Recuar 10s", "Recuar 10s", PendingIntent.getBroadcast(vodPlayerActivity, 101, intent, 201326592)));
        ExoPlayer exoPlayer = vodPlayerActivity.exoPlayer;
        boolean z = exoPlayer != null && exoPlayer.isPlaying();
        Intent intent2 = new Intent("com.ricardtech.playmax.PIP_ACTION");
        intent2.setPackage(packageName);
        intent2.putExtra("action_type", "play_pause");
        PendingIntent broadcast = PendingIntent.getBroadcast(vodPlayerActivity, LocationRequestCompat.QUALITY_BALANCED_POWER_ACCURACY, intent2, 201326592);
        if (z) {
            i = R.drawable.ic_player_pause;
            str = "Pausar";
        } else {
            i = R.drawable.ic_player_play;
            str = "Reproduzir";
        }
        arrayList.add(new RemoteAction(Icon.createWithResource(vodPlayerActivity, i), str, str, broadcast));
        String str2 = vodPlayerActivity.seriesId;
        if (str2 == null || str2.isEmpty()) {
            Intent intent3 = new Intent("com.ricardtech.playmax.PIP_ACTION");
            intent3.setPackage(packageName);
            intent3.putExtra("action_type", "forward");
            arrayList.add(new RemoteAction(Icon.createWithResource(vodPlayerActivity, R.drawable.ic_player_forward_10), "Avançar 10s", "Avançar 10s", PendingIntent.getBroadcast(vodPlayerActivity, LocationRequestCompat.QUALITY_LOW_POWER, intent3, 201326592)));
        } else {
            Intent intent4 = new Intent("com.ricardtech.playmax.PIP_ACTION");
            intent4.setPackage(packageName);
            intent4.putExtra("action_type", "next_episode");
            arrayList.add(new RemoteAction(Icon.createWithResource(vodPlayerActivity, R.drawable.ic_skip_next), "Próximo Episódio", "Próximo Episódio", PendingIntent.getBroadcast(vodPlayerActivity, 103, intent4, 201326592)));
        }
        builder.setActions(arrayList);
        return builder.build();
    }

    public static void enterPip(VodPlayerActivity vodPlayerActivity) {
        if (Build.VERSION.SDK_INT >= 26) {
            registerReceiver(vodPlayerActivity);
            PictureInPictureParams pictureInPictureParamsBuildPipParams = buildPipParams(vodPlayerActivity);
            if (pictureInPictureParamsBuildPipParams != null) {
                vodPlayerActivity.enterPictureInPictureMode(pictureInPictureParamsBuildPipParams);
            }
        }
    }

    public static void hideAllPlayerControls(VodPlayerActivity vodPlayerActivity) {
        View viewFindViewById = vodPlayerActivity.findViewById(R.id.seekbar_layout);
        if (viewFindViewById != null) {
            viewFindViewById.setVisibility(8);
        }
        View viewFindViewById2 = vodPlayerActivity.findViewById(R.id.function_layout);
        if (viewFindViewById2 != null) {
            viewFindViewById2.setVisibility(8);
        }
        View viewFindViewById3 = vodPlayerActivity.findViewById(R.id.next_episode_container);
        if (viewFindViewById3 != null) {
            viewFindViewById3.setVisibility(8);
        }
    }

    public static void onPipModeChanged(VodPlayerActivity vodPlayerActivity, boolean z) {
        if (z) {
            registerReceiver(vodPlayerActivity);
            hideAllPlayerControls(vodPlayerActivity);
            updatePipActions(vodPlayerActivity);
        }
    }

    public static void registerReceiver(VodPlayerActivity vodPlayerActivity) {
        if (isReceiverRegistered) {
            return;
        }
        PipBroadcastReceiver pipBroadcastReceiver = new PipBroadcastReceiver(vodPlayerActivity);
        receiver = pipBroadcastReceiver;
        ContextCompat.registerReceiver(vodPlayerActivity, pipBroadcastReceiver, new IntentFilter("com.ricardtech.playmax.PIP_ACTION"), 4);
        isReceiverRegistered = true;
    }

    public static void unregisterReceiver(VodPlayerActivity vodPlayerActivity) {
        if (isReceiverRegistered) {
            PipBroadcastReceiver pipBroadcastReceiver = receiver;
            if (pipBroadcastReceiver != null) {
                try {
                    vodPlayerActivity.unregisterReceiver(pipBroadcastReceiver);
                } catch (Exception unused) {
                }
            }
            receiver = null;
            isReceiverRegistered = false;
        }
    }

    public static void updatePipActions(VodPlayerActivity vodPlayerActivity) {
        PictureInPictureParams pictureInPictureParamsBuildPipParams;
        if (Build.VERSION.SDK_INT < 26 || !vodPlayerActivity.isInPictureInPictureMode() || (pictureInPictureParamsBuildPipParams = buildPipParams(vodPlayerActivity)) == null) {
            return;
        }
        vodPlayerActivity.setPictureInPictureParams(pictureInPictureParamsBuildPipParams);
    }
}

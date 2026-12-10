package com.ricardtech.pip;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.studio.gpcpro.iptv.ui.vod.VodPlayerActivity;

/* JADX INFO: loaded from: classes3.dex */
public final class PipBroadcastReceiver extends BroadcastReceiver {
    private VodPlayerActivity activity;

    public PipBroadcastReceiver(VodPlayerActivity vodPlayerActivity) {
        this.activity = vodPlayerActivity;
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        VodPlayerActivity vodPlayerActivity;
        String stringExtra;
        if (intent == null || (vodPlayerActivity = this.activity) == null || (stringExtra = intent.getStringExtra("action_type")) == null) {
            return;
        }
        if ("rewind".equals(stringExtra)) {
            vodPlayerActivity.seekRelative(-10000L);
            return;
        }
        if ("forward".equals(stringExtra)) {
            vodPlayerActivity.seekRelative(10000L);
            return;
        }
        if ("play_pause".equals(stringExtra)) {
            vodPlayerActivity.togglePlayPause();
            PipActionsHelper.updatePipActions(vodPlayerActivity);
        } else if ("next_episode".equals(stringExtra)) {
            vodPlayerActivity.playNextEpisode();
            PipActionsHelper.updatePipActions(vodPlayerActivity);
        }
    }
}

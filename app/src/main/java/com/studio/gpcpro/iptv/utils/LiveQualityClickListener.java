package com.studio.gpcpro.iptv.utils;

import android.view.View;
import com.studio.gpcpro.iptv.ui.live.LivePlayerActivity;

/* JADX INFO: loaded from: classes3.dex */
public final class LiveQualityClickListener implements View.OnClickListener {
    private final LivePlayerActivity activity;

    public LiveQualityClickListener(LivePlayerActivity livePlayerActivity) {
        this.activity = livePlayerActivity;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        LivePlayerActivity livePlayerActivity = this.activity;
        if (livePlayerActivity != null) {
            LiveQualityDialog.show(livePlayerActivity);
        }
    }
}

package com.ricardtech.pip;

import android.view.View;
import com.studio.gpcpro.iptv.ui.vod.VodPlayerActivity;

/* JADX INFO: loaded from: classes3.dex */
public final class PipClickListener implements View.OnClickListener {
    private final VodPlayerActivity activity;

    public PipClickListener(VodPlayerActivity vodPlayerActivity) {
        this.activity = vodPlayerActivity;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        VodPlayerActivity vodPlayerActivity = this.activity;
        if (vodPlayerActivity != null) {
            PipActionsHelper.enterPip(vodPlayerActivity);
        }
    }
}

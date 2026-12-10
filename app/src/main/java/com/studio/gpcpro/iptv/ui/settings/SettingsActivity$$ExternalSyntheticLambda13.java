package com.studio.gpcpro.iptv.ui.settings;

import android.content.SharedPreferences;
import android.view.View;

/* JADX INFO: compiled from: D8$$SyntheticClass */
/* JADX INFO: loaded from: classes3.dex */
public final /* synthetic */ class SettingsActivity$$ExternalSyntheticLambda13 implements View.OnClickListener {
    public final /* synthetic */ SharedPreferences f$0;
    public final /* synthetic */ SettingsActivity f$1;
    public final /* synthetic */ View f$2;
    public final /* synthetic */ View f$3;
    public final /* synthetic */ View f$4;

    public /* synthetic */ SettingsActivity$$ExternalSyntheticLambda13(SharedPreferences sharedPreferences, SettingsActivity settingsActivity, View view, View view2, View view3) {
        this.f$0 = sharedPreferences;
        this.f$1 = settingsActivity;
        this.f$2 = view;
        this.f$3 = view2;
        this.f$4 = view3;
    }

    @Override // android.view.View.OnClickListener
    public final void onClick(View view) {
        SettingsActivity.setupLanguage$lambda$18(this.f$0, this.f$1, this.f$2, this.f$3, this.f$4, view);
    }
}

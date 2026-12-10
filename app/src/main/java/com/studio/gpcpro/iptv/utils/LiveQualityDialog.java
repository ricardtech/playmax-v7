package com.studio.gpcpro.iptv.utils;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.view.GravityCompat;
import com.studio.gpcpro.iptv.ui.live.LivePlayerActivity;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/* JADX INFO: loaded from: classes3.dex */
public final class LiveQualityDialog {
    private static final String TAG = "LiveQualityDialog";

    public static final class BadgeClickListener implements View.OnClickListener {
        private final LivePlayerActivity activity;

        public BadgeClickListener(LivePlayerActivity livePlayerActivity) {
            this.activity = livePlayerActivity;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            LiveQualityDialog.show(this.activity);
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r0v11 */
    /* JADX WARN: Type inference failed for: r0v12, types: [android.view.View] */
    /* JADX WARN: Type inference failed for: r0v13 */
    /* JADX WARN: Type inference failed for: r0v20, types: [android.view.View, android.widget.LinearLayout] */
    /* JADX WARN: Type inference failed for: r12v0, types: [android.view.View, android.widget.LinearLayout] */
    /* JADX WARN: Type inference failed for: r14v10, types: [android.view.View, android.widget.ScrollView] */
    /* JADX WARN: Type inference failed for: r1v19, types: [android.app.Dialog] */
    /* JADX WARN: Type inference failed for: r1v28 */
    /* JADX WARN: Type inference failed for: r1v29 */
    /* JADX WARN: Type inference failed for: r1v3, types: [android.app.Dialog] */
    /* JADX WARN: Type inference failed for: r21v0 */
    /* JADX WARN: Type inference failed for: r21v1 */
    /* JADX WARN: Type inference failed for: r21v2 */
    /* JADX WARN: Type inference failed for: r21v3 */
    /* JADX WARN: Type inference failed for: r21v4 */
    /* JADX WARN: Type inference failed for: r22v0 */
    /* JADX WARN: Type inference failed for: r22v1 */
    /* JADX WARN: Type inference failed for: r22v2 */
    /* JADX WARN: Type inference failed for: r22v3 */
    /* JADX WARN: Type inference failed for: r22v4 */
    /* JADX WARN: Type inference failed for: r22v5 */
    /* JADX WARN: Type inference failed for: r29v0 */
    /* JADX WARN: Type inference failed for: r2v22 */
    /* JADX WARN: Type inference failed for: r2v29 */
    /* JADX WARN: Type inference failed for: r2v8 */
    /* JADX WARN: Type inference failed for: r8v2, types: [android.view.View] */
    /* JADX WARN: Type inference failed for: r8v9, types: [android.widget.LinearLayout] */
    public static void show(final LivePlayerActivity livePlayerActivity) {
        GradientDrawable gradientDrawable;
        GradientDrawable gradientDrawable2;
        String str = "#1E293B";
        if (livePlayerActivity == null || livePlayerActivity.isFinishing()) {
            return;
        }
        try {
            final int streamId = livePlayerActivity.getStreamId();
            String channelName = livePlayerActivity.getChannelName();
            final String streamUrl = livePlayerActivity.getStreamUrl();
            List<LiveChannelCatalog.ChannelEntry> listFindSiblingChannels = LiveChannelCatalog.findSiblingChannels(streamId, channelName, "");
            ArrayList<LiveChannelCatalog.ChannelEntry> arrayList = new ArrayList();
            HashSet hashSet = new HashSet();
            if (listFindSiblingChannels != null) {
                for (LiveChannelCatalog.ChannelEntry channelEntry : listFindSiblingChannels) {
                    if (channelEntry != null && channelEntry.streamId > 0 && hashSet.add(Integer.valueOf(channelEntry.streamId))) {
                        arrayList.add(channelEntry);
                    }
                }
            }
            if (!hashSet.contains(Integer.valueOf(streamId)) && streamId > 0) {
                arrayList.add(0, new LiveChannelCatalog.ChannelEntry(streamId, channelName, "", "", ""));
            }
            Dialog dialog = new Dialog(livePlayerActivity);
            dialog.requestWindowFeature(1);
            LinearLayout linearLayout = new LinearLayout(livePlayerActivity);
            linearLayout.setOrientation(1);
            linearLayout.setPadding(dp(livePlayerActivity, 16), dp(livePlayerActivity, 16), dp(livePlayerActivity, 16), dp(livePlayerActivity, 16));
            GradientDrawable gradientDrawable3 = new GradientDrawable();
            gradientDrawable3.setColor(Color.parseColor("#F20F172A"));
            gradientDrawable3.setCornerRadius(dp(livePlayerActivity, 16));
            gradientDrawable3.setStroke(dp(livePlayerActivity, 1), Color.parseColor("#334155"));
            linearLayout.setBackground(gradientDrawable3);
            LinearLayout linearLayout2 = new LinearLayout(livePlayerActivity);
            linearLayout2.setOrientation(0);
            linearLayout2.setGravity(16);
            linearLayout2.setPadding(dp(livePlayerActivity, 4), dp(livePlayerActivity, 2), dp(livePlayerActivity, 4), dp(livePlayerActivity, 10));
            TextView textView = new TextView(livePlayerActivity);
            textView.setText("RESOLUÇÃO");
            textView.setTextColor(Color.parseColor("#94A3B8"));
            textView.setTextSize(11.0f);
            textView.setTypeface(null, 1);
            TextView textView2 = new TextView(livePlayerActivity);
            int iMax = Math.max(1, arrayList.size());
            textView2.setText(iMax + (iMax == 1 ? " OPÇÃO" : " OPÇÕES"));
            textView2.setTextColor(Color.parseColor("#FB7185"));
            textView2.setTextSize(11.0f);
            textView2.setTypeface(null, 1);
            textView2.setGravity(GravityCompat.END);
            linearLayout2.addView(textView, new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout2.addView(textView2);
            linearLayout.addView(linearLayout2);
            View view = new View(livePlayerActivity);
            view.setBackgroundColor(Color.parseColor("#1E293B"));
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, dp(livePlayerActivity, 1));
            layoutParams.setMargins(0, 0, 0, dp(livePlayerActivity, 8));
            linearLayout.addView(view, layoutParams);
            ScrollView scrollView = new ScrollView(livePlayerActivity);
            scrollView.setVerticalScrollBarEnabled(false);
            LinearLayout linearLayout3 = new LinearLayout(livePlayerActivity);
            linearLayout3.setOrientation(1);
            LinearLayout r21 = null;
            LinearLayout r22 = null;
            final Dialog r1 = dialog;
            LinearLayout r2 = linearLayout3;
            for (final LiveChannelCatalog.ChannelEntry channelEntry2 : arrayList) {
                final boolean z = channelEntry2.streamId == streamId;
                final String tagFromRank = getTagFromRank(channelEntry2.qualityRank, channelEntry2.name);
                LinearLayout linearLayout4 = new LinearLayout(livePlayerActivity);
                linearLayout4.setOrientation(0);
                linearLayout4.setGravity(16);
                Dialog r29 = r1;
                String str2 = str;
                linearLayout4.setPadding(dp(livePlayerActivity, 14), dp(livePlayerActivity, 10), dp(livePlayerActivity, 14), dp(livePlayerActivity, 10));
                linearLayout4.setFocusable(true);
                linearLayout4.setFocusableInTouchMode(true);
                linearLayout4.setClickable(true);
                LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
                layoutParams2.setMargins(0, dp(livePlayerActivity, 4), 0, dp(livePlayerActivity, 4));
                linearLayout4.setLayoutParams(layoutParams2);
                if (z) {
                    gradientDrawable = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{Color.parseColor("#E11D48"), Color.parseColor("#9333EA")});
                    gradientDrawable.setCornerRadius(dp(livePlayerActivity, 12));
                } else {
                    gradientDrawable = new GradientDrawable();
                    gradientDrawable.setColor(Color.parseColor(str2));
                    gradientDrawable.setCornerRadius(dp(livePlayerActivity, 12));
                    gradientDrawable.setStroke(dp(livePlayerActivity, 1), Color.parseColor("#334155"));
                }
                if (z) {
                    GradientDrawable gradientDrawable4 = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{Color.parseColor("#BE123C"), Color.parseColor("#7E22CE")});
                    gradientDrawable4.setCornerRadius(dp(livePlayerActivity, 12));
                    gradientDrawable4.setStroke(dp(livePlayerActivity, 3), Color.parseColor("#FFE5A00D"));
                    gradientDrawable2 = gradientDrawable4;
                } else {
                    GradientDrawable gradientDrawable5 = new GradientDrawable();
                    gradientDrawable5.setColor(Color.parseColor("#2D3748"));
                    gradientDrawable5.setCornerRadius(dp(livePlayerActivity, 12));
                    gradientDrawable5.setStroke(dp(livePlayerActivity, 3), Color.parseColor("#FFE5A00D"));
                    gradientDrawable2 = gradientDrawable5;
                }
                linearLayout4.setBackground(gradientDrawable);
                LinearLayout linearLayout5 = new LinearLayout(livePlayerActivity);
                linearLayout5.setOrientation(1);
                final TextView textView3 = new TextView(livePlayerActivity);
                textView3.setText(tagFromRank);
                textView3.setTextColor(-1);
                textView3.setTextSize(13.5f);
                textView3.setTypeface(null, 1);
                final TextView textView4 = new TextView(livePlayerActivity);
                textView4.setText(channelEntry2.name);
                textView4.setTextColor(z ? Color.parseColor("#F1F5F9") : Color.parseColor("#94A3B8"));
                textView4.setTextSize(10.5f);
                textView4.setSingleLine(true);
                textView4.setEllipsize(TextUtils.TruncateAt.END);
                textView4.setPadding(0, dp(livePlayerActivity, 2), 0, 0);
                linearLayout5.addView(textView3);
                linearLayout5.addView(textView4);
                final GradientDrawable gradientDrawable6 = gradientDrawable;
                final GradientDrawable focusedDrawable = gradientDrawable2;
                linearLayout4.addView(linearLayout5, new LinearLayout.LayoutParams(0, -2, 1.0f));
                if (z) {
                    TextView textView5 = new TextView(livePlayerActivity);
                    textView5.setText("✔");
                    textView5.setTextColor(-1);
                    textView5.setTextSize(15.0f);
                    textView5.setTypeface(null, 1);
                    textView5.setPadding(dp(livePlayerActivity, 8), 0, 0, 0);
                    linearLayout4.addView(textView5);
                }
                linearLayout4.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.studio.gpcpro.iptv.utils.LiveQualityDialog.1
                    @Override // android.view.View.OnFocusChangeListener
                    public void onFocusChange(View view2, boolean z2) {
                        if (z2) {
                            view2.setBackground(focusedDrawable);
                            view2.setScaleX(1.04f);
                            view2.setScaleY(1.04f);
                            textView3.setTextColor(Color.parseColor("#FFE5A00D"));
                            textView4.setTextColor(-1);
                            return;
                        }
                        view2.setBackground(gradientDrawable6);
                        view2.setScaleX(1.0f);
                        view2.setScaleY(1.0f);
                        textView3.setTextColor(-1);
                        textView4.setTextColor(Color.parseColor(z ? "#F1F5F9" : "#94A3B8"));
                    }
                });
                linearLayout4.setOnKeyListener(new View.OnKeyListener() { // from class: com.studio.gpcpro.iptv.utils.LiveQualityDialog.2
                    @Override // android.view.View.OnKeyListener
                    public boolean onKey(View view2, int i, KeyEvent keyEvent) {
                        if (keyEvent.getAction() == 0) {
                            if (i == 23 || i == 66 || i == 160) {
                                view2.performClick();
                                return true;
                            }
                            return false;
                        }
                        return false;
                    }
                });
                final boolean z2 = z;
                final Dialog r3 = r29;
                LinearLayout r8 = r2;
                linearLayout4.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.utils.LiveQualityDialog.3
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view2) {
                        try {
                            r3.dismiss();
                            if (!z2) {
                                livePlayerActivity.switchLiveStream(LiveChannelCatalog.buildSiblingUrl(streamUrl, streamId, channelEntry2.streamId), channelEntry2.streamId, channelEntry2.name);
                                Toast.makeText(livePlayerActivity, "⚡ Qualidade alterada para " + tagFromRank, 0).show();
                            }
                        } catch (Throwable th) {
                            Log.e(LiveQualityDialog.TAG, "Falha ao trocar qualidade do canal", th);
                        }
                    }
                });
                LinearLayout r23 = r22;
                if (r22 == null) {
                    r23 = linearLayout4;
                }
                if (z && r21 == null) {
                    r21 = linearLayout4;
                }
                r8.addView(linearLayout4);
                r2 = r8;
                str = str2;
                r21 = r21;
                r22 = r23;
            }
            scrollView.addView(r2);
            linearLayout.addView(scrollView, new LinearLayout.LayoutParams(-1, dp(livePlayerActivity, 320)));
            r1.setOnKeyListener(new DialogInterface.OnKeyListener() { // from class: com.studio.gpcpro.iptv.utils.LiveQualityDialog.4
                @Override // android.content.DialogInterface.OnKeyListener
                public boolean onKey(DialogInterface dialogInterface, int i, KeyEvent keyEvent) {
                    if (keyEvent.getAction() != 0) {
                        return false;
                    }
                    if (i == 4 || i == 111) {
                        r1.dismiss();
                        return true;
                    }
                    return false;
                }
            });
            r1.setContentView(linearLayout);
            if (r1.getWindow() != null) {
                r1.getWindow().setBackgroundDrawable(new ColorDrawable(0));
                WindowManager.LayoutParams attributes = r1.getWindow().getAttributes();
                attributes.gravity = 8388629;
                attributes.x = dp(livePlayerActivity, 24);
                attributes.width = dp(livePlayerActivity, 300);
                r1.getWindow().setAttributes(attributes);
            }
            r1.show();
            final LinearLayout r0 = r21 != null ? r21 : r22;
            if (r0 != null) {
                r0.post(new Runnable() { // from class: com.studio.gpcpro.iptv.utils.LiveQualityDialog.5
                    @Override // java.lang.Runnable
                    public void run() {
                        r0.requestFocus();
                    }
                });
            }
        } catch (Throwable th) {
            Log.e(TAG, "Erro ao exibir seletor de resolucao", th);
        }
    }

    private static String getTagFromRank(int i, String str) {
        if (str != null) {
            String lowerCase = str.toLowerCase();
            if (lowerCase.contains("4k") || lowerCase.contains("uhd") || lowerCase.contains("2160")) {
                return "4K";
            }
            if (lowerCase.contains("fhd") || lowerCase.contains("1080")) {
                return "FHD";
            }
            if (lowerCase.contains("hd") || lowerCase.contains("720")) {
                return "HD";
            }
            if (lowerCase.contains("sd") || lowerCase.contains("480")) {
                return "SD";
            }
        }
        if (i >= 100) {
            return "4K";
        }
        if (i >= 75) {
            return "FHD";
        }
        return i >= 50 ? "HD" : "SD";
    }

    private static int dp(Context context, int i) {
        return Math.round(i * context.getResources().getDisplayMetrics().density);
    }
}

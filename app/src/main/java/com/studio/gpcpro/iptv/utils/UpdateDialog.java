package com.studio.gpcpro.iptv.utils;

import android.R;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.view.ViewCompat;

/* JADX INFO: loaded from: classes3.dex */
public class UpdateDialog {
    /* JADX INFO: Access modifiers changed from: private */
    public static Activity findActivity(Context context) {
        if (context == null) {
            return null;
        }
        if (context instanceof Activity) {
            return (Activity) context;
        }
        if (!(context instanceof ContextWrapper)) {
            return null;
        }
        return findActivity(((ContextWrapper) context).getBaseContext());
    }

    public static void showUpdateDialog(final Context context, final String str, final String str2, final String str3, String str4) {
        if (context == null) {
            return;
        }
        new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: com.studio.gpcpro.iptv.utils.UpdateDialog.1
            @Override // java.lang.Runnable
            public void run() {
                try {
                    final Activity activityFindActivity = UpdateDialog.findActivity(context);
                    if (activityFindActivity == null || activityFindActivity.isFinishing() || activityFindActivity.isDestroyed()) {
                        return;
                    }
                    final Dialog dialog = new Dialog(activityFindActivity);
                    dialog.requestWindowFeature(1);
                    if (dialog.getWindow() != null) {
                        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));
                        dialog.getWindow().setLayout(-1, -1);
                        dialog.getWindow().addFlags(Integer.MIN_VALUE);
                    }
                    FrameLayout frameLayout = new FrameLayout(activityFindActivity);
                    frameLayout.setBackgroundColor(Color.parseColor("#D9000000"));
                    frameLayout.setLayoutParams(new ViewGroup.LayoutParams(-1, -1));
                    LinearLayout linearLayout = new LinearLayout(activityFindActivity);
                    linearLayout.setOrientation(1);
                    linearLayout.setGravity(1);
                    linearLayout.setPadding(UpdateDialog.dpToPx(activityFindActivity, 28.0f), UpdateDialog.dpToPx(activityFindActivity, 24.0f), UpdateDialog.dpToPx(activityFindActivity, 28.0f), UpdateDialog.dpToPx(activityFindActivity, 24.0f));
                    GradientDrawable gradientDrawable = new GradientDrawable();
                    gradientDrawable.setColor(Color.parseColor("#0B111E"));
                    gradientDrawable.setCornerRadius(UpdateDialog.dpToPx(activityFindActivity, 20.0f));
                    gradientDrawable.setStroke(UpdateDialog.dpToPx(activityFindActivity, 1.5f), Color.parseColor("#1E293B"));
                    linearLayout.setBackground(gradientDrawable);
                    FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(UpdateDialog.dpToPx(activityFindActivity, 400.0f), -2);
                    layoutParams.gravity = 17;
                    linearLayout.setLayoutParams(layoutParams);
                    FrameLayout frameLayout2 = new FrameLayout(activityFindActivity);
                    int iDpToPx = UpdateDialog.dpToPx(activityFindActivity, 60.0f);
                    LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(iDpToPx, iDpToPx);
                    layoutParams2.bottomMargin = UpdateDialog.dpToPx(activityFindActivity, 16.0f);
                    frameLayout2.setLayoutParams(layoutParams2);
                    GradientDrawable gradientDrawable2 = new GradientDrawable();
                    gradientDrawable2.setShape(1);
                    gradientDrawable2.setColor(Color.parseColor("#141E33"));
                    gradientDrawable2.setStroke(UpdateDialog.dpToPx(activityFindActivity, 2.0f), Color.parseColor("#E5A00D"));
                    frameLayout2.setBackground(gradientDrawable2);
                    TextView textView = new TextView(activityFindActivity);
                    textView.setText("⬆");
                    textView.setTextSize(26.0f);
                    textView.setTextColor(Color.parseColor("#E5A00D"));
                    textView.setGravity(17);
                    frameLayout2.addView(textView, new FrameLayout.LayoutParams(-1, -1));
                    linearLayout.addView(frameLayout2);
                    TextView textView2 = new TextView(activityFindActivity);
                    textView2.setText("Nova atualização disponível");
                    textView2.setTextSize(19.0f);
                    textView2.setTypeface(Typeface.DEFAULT_BOLD);
                    textView2.setTextColor(-1);
                    textView2.setGravity(17);
                    LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-2, -2);
                    layoutParams3.bottomMargin = UpdateDialog.dpToPx(activityFindActivity, 8.0f);
                    linearLayout.addView(textView2, layoutParams3);
                    View view = new View(activityFindActivity);
                    GradientDrawable gradientDrawable3 = new GradientDrawable();
                    gradientDrawable3.setColor(Color.parseColor("#E5A00D"));
                    gradientDrawable3.setCornerRadius(UpdateDialog.dpToPx(activityFindActivity, 2.0f));
                    view.setBackground(gradientDrawable3);
                    LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(UpdateDialog.dpToPx(activityFindActivity, 50.0f), UpdateDialog.dpToPx(activityFindActivity, 3.0f));
                    layoutParams4.bottomMargin = UpdateDialog.dpToPx(activityFindActivity, 16.0f);
                    linearLayout.addView(view, layoutParams4);
                    TextView textView3 = new TextView(activityFindActivity);
                    textView3.setText("Há uma nova versão (" + (str2 != null ? str2 : "Recente") + ") do app.\nVocê está na versão " + (str != null ? str : "Atual") + ".\n\nDeseja atualizar agora?");
                    textView3.setTextSize(14.5f);
                    textView3.setTextColor(Color.parseColor("#CBD5E1"));
                    textView3.setGravity(17);
                    textView3.setLineSpacing(UpdateDialog.dpToPx(activityFindActivity, 3.0f), 1.0f);
                    LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(-1, -2);
                    layoutParams5.bottomMargin = UpdateDialog.dpToPx(activityFindActivity, 24.0f);
                    linearLayout.addView(textView3, layoutParams5);
                    final LinearLayout linearLayout2 = new LinearLayout(activityFindActivity);
                    linearLayout2.setOrientation(1);
                    linearLayout2.setGravity(1);
                    linearLayout2.setVisibility(8);
                    LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(-1, -2);
                    layoutParams6.bottomMargin = UpdateDialog.dpToPx(activityFindActivity, 12.0f);
                    final TextView textView4 = new TextView(activityFindActivity);
                    textView4.setText("Baixando atualização: 0%");
                    textView4.setTextSize(13.5f);
                    textView4.setTypeface(Typeface.DEFAULT_BOLD);
                    textView4.setTextColor(Color.parseColor("#E5A00D"));
                    textView4.setGravity(17);
                    LinearLayout.LayoutParams layoutParams7 = new LinearLayout.LayoutParams(-2, -2);
                    layoutParams7.bottomMargin = UpdateDialog.dpToPx(activityFindActivity, 8.0f);
                    linearLayout2.addView(textView4, layoutParams7);
                    final ProgressBar progressBar = new ProgressBar(activityFindActivity, null, R.attr.progressBarStyleHorizontal);
                    progressBar.setMax(100);
                    progressBar.setProgress(0);
                    progressBar.setIndeterminate(false);
                    linearLayout2.addView(progressBar, new LinearLayout.LayoutParams(-1, UpdateDialog.dpToPx(activityFindActivity, 8.0f)));
                    linearLayout.addView(linearLayout2, layoutParams6);
                    final LinearLayout linearLayout3 = new LinearLayout(activityFindActivity);
                    linearLayout3.setOrientation(0);
                    linearLayout3.setGravity(17);
                    ViewGroup.LayoutParams layoutParams8 = new LinearLayout.LayoutParams(-1, UpdateDialog.dpToPx(activityFindActivity, 46.0f));
                    Button button = new Button(activityFindActivity);
                    button.setText("SAIR DO APP");
                    button.setTextSize(14.0f);
                    button.setTextColor(-1);
                    button.setTypeface(Typeface.DEFAULT_BOLD);
                    button.setFocusable(true);
                    button.setClickable(true);
                    final GradientDrawable gradientDrawable4 = new GradientDrawable();
                    gradientDrawable4.setColor(Color.parseColor("#1E293B"));
                    gradientDrawable4.setCornerRadius(UpdateDialog.dpToPx(activityFindActivity, 10.0f));
                    button.setBackground(gradientDrawable4);
                    LinearLayout.LayoutParams layoutParams9 = new LinearLayout.LayoutParams(0, -1, 1.0f);
                    layoutParams9.rightMargin = UpdateDialog.dpToPx(activityFindActivity, 8.0f);
                    linearLayout3.addView(button, layoutParams9);
                    Button button2 = new Button(activityFindActivity);
                    button2.setText("ATUALIZAR AGORA");
                    button2.setTextSize(14.0f);
                    button2.setTextColor(ViewCompat.MEASURED_STATE_MASK);
                    button2.setTypeface(Typeface.DEFAULT_BOLD);
                    button2.setFocusable(true);
                    button2.setClickable(true);
                    final GradientDrawable gradientDrawable5 = new GradientDrawable();
                    gradientDrawable5.setColor(Color.parseColor("#E5A00D"));
                    gradientDrawable5.setCornerRadius(UpdateDialog.dpToPx(activityFindActivity, 10.0f));
                    button2.setBackground(gradientDrawable5);
                    LinearLayout.LayoutParams layoutParams10 = new LinearLayout.LayoutParams(0, -1, 1.0f);
                    layoutParams10.leftMargin = UpdateDialog.dpToPx(activityFindActivity, 8.0f);
                    linearLayout3.addView(button2, layoutParams10);
                    linearLayout.addView(linearLayout3, layoutParams8);
                    button2.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.studio.gpcpro.iptv.utils.UpdateDialog.1.1
                        @Override // android.view.View.OnFocusChangeListener
                        public void onFocusChange(View view2, boolean z) {
                            if (z) {
                                GradientDrawable gradientDrawable6 = new GradientDrawable();
                                gradientDrawable6.setColor(Color.parseColor("#FFC107"));
                                gradientDrawable6.setCornerRadius(UpdateDialog.dpToPx(view2.getContext(), 10.0f));
                                gradientDrawable6.setStroke(UpdateDialog.dpToPx(view2.getContext(), 2.5f), -1);
                                view2.setBackground(gradientDrawable6);
                                view2.animate().scaleX(1.06f).scaleY(1.06f).setDuration(120L).start();
                                return;
                            }
                            view2.setBackground(gradientDrawable5);
                            view2.animate().scaleX(1.0f).scaleY(1.0f).setDuration(120L).start();
                        }
                    });
                    button.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.studio.gpcpro.iptv.utils.UpdateDialog.1.2
                        @Override // android.view.View.OnFocusChangeListener
                        public void onFocusChange(View view2, boolean z) {
                            if (z) {
                                GradientDrawable gradientDrawable6 = new GradientDrawable();
                                gradientDrawable6.setColor(Color.parseColor("#334155"));
                                gradientDrawable6.setCornerRadius(UpdateDialog.dpToPx(view2.getContext(), 10.0f));
                                gradientDrawable6.setStroke(UpdateDialog.dpToPx(view2.getContext(), 2.5f), Color.parseColor("#E5A00D"));
                                view2.setBackground(gradientDrawable6);
                                view2.animate().scaleX(1.06f).scaleY(1.06f).setDuration(120L).start();
                                return;
                            }
                            view2.setBackground(gradientDrawable4);
                            view2.animate().scaleX(1.0f).scaleY(1.0f).setDuration(120L).start();
                        }
                    });
                    button.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.utils.UpdateDialog.1.3
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view2) {
                            try {
                                dialog.dismiss();
                            } catch (Exception unused) {
                            }
                            try {
                                Activity activityFindActivity2 = UpdateDialog.findActivity(context);
                                if (activityFindActivity2 != null) {
                                    activityFindActivity2.finishAffinity();
                                }
                            } catch (Exception unused2) {
                            }
                            System.exit(0);
                        }
                    });
                    button2.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.utils.UpdateDialog.1.4
                        /* JADX WARN: Code duplicated, block: B:9:0x0017  */
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view2) {
                            String strTrim;
                            try {
                                Dialog dialog2 = dialog;
                                if (dialog2 != null) {
                                    dialog2.dismiss();
                                }
                                String str5 = str3;
                                if (str5 != null) {
                                    strTrim = str5.trim();
                                    if (strTrim.isEmpty()) {
                                        strTrim = "https://painel.ricardtv.top/uploads/playmax.apk";
                                    }
                                } else {
                                    strTrim = "https://painel.ricardtv.top/uploads/playmax.apk";
                                }
                                Intent intent = new Intent("android.intent.action.VIEW", Uri.parse(strTrim));
                                intent.addFlags(268435456);
                                activityFindActivity.startActivity(intent);
                            } catch (Exception e) {
                                e.printStackTrace();
                                Toast.makeText(activityFindActivity, "Não foi possível abrir o navegador para baixar a atualização.", 1).show();
                            }
                        }
                    });
                    frameLayout.addView(linearLayout);
                    dialog.setContentView(frameLayout);
                    dialog.setCancelable(false);
                    dialog.setCanceledOnTouchOutside(false);
                    dialog.show();
                    button2.requestFocus();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int dpToPx(Context context, float f) {
        return (int) ((f * context.getResources().getDisplayMetrics().density) + 0.5f);
    }
}

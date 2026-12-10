package com.studio.gpcpro.iptv.utils;

import android.R;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.studio.gpcpro.telemetry.AptabaseClient;
import java.util.Locale;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes3.dex */
public class SpeedTestDialog {
    private static int activeTab = 0;
    private static int selectedDns = 0;

    public static void show(Activity activity, String str) {
        final Dialog dialog = new Dialog(activity);
        final SpeedTestManager[] speedTestManagerArr = new SpeedTestManager[1];
        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.studio.gpcpro.iptv.utils.SpeedTestDialog.1
            @Override // android.content.DialogInterface.OnDismissListener
            public void onDismiss(DialogInterface dialogInterface) {
                if (speedTestManagerArr[0] != null) {
                    speedTestManagerArr[0].cancel();
                }
            }
        });
        dialog.requestWindowFeature(1);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));
            dialog.getWindow().setLayout(-1, -1);
        }
        DisplayMetrics displayMetrics = activity.getResources().getDisplayMetrics();
        int i = displayMetrics.heightPixels;
        int i2 = displayMetrics.widthPixels;
        boolean z = Math.min(i2, i) >= 2160;
        FrameLayout frameLayout = new FrameLayout(activity);
        frameLayout.setBackgroundColor(Color.parseColor("#E6080D1A"));
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dpToPx(activity, 20), dpToPx(activity, 16), dpToPx(activity, 20), dpToPx(activity, 16));
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(Color.parseColor("#0F172A"));
        gradientDrawable.setCornerRadius(dpToPx(activity, 16));
        gradientDrawable.setStroke(dpToPx(activity, 1), Color.parseColor("#1E293B"));
        linearLayout.setBackground(gradientDrawable);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(Math.min(dpToPx(activity, 680), (int) (i2 * 0.92f)), -2);
        layoutParams.gravity = 17;
        linearLayout.setLayoutParams(layoutParams);
        LinearLayout linearLayout2 = new LinearLayout(activity);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setPadding(0, 0, 0, dpToPx(activity, 12));
        LinearLayout linearLayout3 = new LinearLayout(activity);
        linearLayout3.setOrientation(1);
        linearLayout3.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textView = new TextView(activity);
        textView.setText("Central de Rede & Diagnóstico");
        textView.setTextColor(-1);
        textView.setTextSize(18.0f);
        textView.setTypeface(null, 1);
        linearLayout3.addView(textView);
        Button button = new Button(activity);
        button.setText("✕");
        button.setTextColor(-1);
        button.setTextSize(16.0f);
        button.setTypeface(null, 1);
        button.setGravity(17);
        GradientDrawable gradientDrawable2 = new GradientDrawable();
        gradientDrawable2.setColor(Color.parseColor("#1E293B"));
        gradientDrawable2.setCornerRadius(dpToPx(activity, 8));
        button.setBackground(gradientDrawable2);
        button.setLayoutParams(new LinearLayout.LayoutParams(dpToPx(activity, 36), dpToPx(activity, 36)));
        button.setFocusable(true);
        button.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.utils.SpeedTestDialog.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        linearLayout2.addView(linearLayout3);
        linearLayout2.addView(button);
        linearLayout.addView(linearLayout2);
        LinearLayout linearLayout4 = new LinearLayout(activity);
        linearLayout4.setOrientation(0);
        linearLayout4.setPadding(0, 0, 0, dpToPx(activity, 12));
        final Button buttonCreateTabButton = createTabButton(activity, "⚡ VELOCIDADE", true);
        final Button buttonCreateTabButton2 = createTabButton(activity, "🌐 MUDAR DNS", false);
        final Button buttonCreateTabButton3 = createTabButton(activity, "🛡️ VPN PROTEÇÃO", false);
        int iGenerateViewId = View.generateViewId();
        int iGenerateViewId2 = View.generateViewId();
        int iGenerateViewId3 = View.generateViewId();
        View.generateViewId();
        button.setId(iGenerateViewId);
        buttonCreateTabButton.setId(iGenerateViewId2);
        buttonCreateTabButton2.setId(iGenerateViewId3);
        buttonCreateTabButton.setNextFocusLeftId(iGenerateViewId2);
        buttonCreateTabButton.setNextFocusRightId(iGenerateViewId3);
        buttonCreateTabButton.setNextFocusUpId(iGenerateViewId);
        buttonCreateTabButton2.setNextFocusLeftId(iGenerateViewId2);
        buttonCreateTabButton2.setNextFocusRightId(iGenerateViewId);
        buttonCreateTabButton2.setNextFocusUpId(iGenerateViewId);
        button.setNextFocusLeftId(iGenerateViewId3);
        button.setNextFocusRightId(iGenerateViewId);
        linearLayout4.addView(buttonCreateTabButton);
        linearLayout4.addView(buttonCreateTabButton2);
        linearLayout.addView(linearLayout4);
        ScrollView scrollView = new ScrollView(activity);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(-1, Math.min(dpToPx(activity, 290), (int) (i * 0.58f))));
        LinearLayout linearLayout5 = new LinearLayout(activity);
        linearLayout5.setOrientation(1);
        final LinearLayout linearLayout6 = new LinearLayout(activity);
        linearLayout6.setOrientation(1);
        final LinearLayout linearLayout7 = new LinearLayout(activity);
        linearLayout7.setOrientation(1);
        linearLayout7.setVisibility(8);
        final LinearLayout linearLayout8 = new LinearLayout(activity);
        linearLayout8.setOrientation(1);
        linearLayout8.setVisibility(8);
        TextView textView2 = new TextView(activity);
        textView2.setText("TAXA DE TRANSFERÊNCIA REAL");
        textView2.setTextColor(Color.parseColor("#94A3B8"));
        textView2.setTextSize(11.0f);
        textView2.setTypeface(null, 1);
        textView2.setGravity(17);
        TextView textView3 = new TextView(activity);
        textView3.setText("0.0 Mbps");
        textView3.setTextColor(Color.parseColor("#F59E0B"));
        textView3.setTextSize(32.0f);
        textView3.setTypeface(null, 1);
        textView3.setGravity(17);
        textView3.setPadding(0, dpToPx(activity, 2), 0, dpToPx(activity, 8));
        ProgressBar progressBar = new ProgressBar(activity, null, R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setProgress(0);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, dpToPx(activity, 6));
        layoutParams2.setMargins(0, 0, 0, dpToPx(activity, 12));
        progressBar.setLayoutParams(layoutParams2);
        LinearLayout linearLayout9 = new LinearLayout(activity);
        linearLayout9.setOrientation(0);
        linearLayout9.setPadding(0, 0, 0, dpToPx(activity, 14));
        TextView textViewCreateMetricCard = createMetricCard(activity, linearLayout9, "⬇ DOWNLOAD", "--- Mbps");
        TextView textViewCreateMetricCard2 = createMetricCard(activity, linearLayout9, "⬆ UPLOAD", "--- Mbps");
        TextView textViewCreateMetricCard3 = createMetricCard(activity, linearLayout9, "⏱ LATÊNCIA", "--- ms");
        TextView textViewCreateMetricCard4 = createMetricCard(activity, linearLayout9, "📊 CAPACIDADE", "AGUARDANDO");
        Button button2 = new Button(activity);
        button2.setText("▶ INICIAR TESTE DE VELOCIDADE");
        button2.setTextSize(14.0f);
        button2.setTypeface(null, 1);
        button2.setTextColor(Color.parseColor("#0F172A"));
        GradientDrawable gradientDrawable3 = new GradientDrawable();
        gradientDrawable3.setColor(Color.parseColor("#F59E0B"));
        gradientDrawable3.setCornerRadius(dpToPx(activity, 10));
        button2.setBackground(gradientDrawable3);
        button2.setLayoutParams(new LinearLayout.LayoutParams(-1, dpToPx(activity, 46)));
        button2.setFocusable(true);
        button2.setOnClickListener(new AnonymousClass3(button2, progressBar, textView3, textViewCreateMetricCard2, speedTestManagerArr, activity, str, textViewCreateMetricCard, textViewCreateMetricCard3, z, textViewCreateMetricCard4));
        linearLayout6.addView(textView2);
        linearLayout6.addView(textView3);
        linearLayout6.addView(progressBar);
        linearLayout6.addView(linearLayout9);
        linearLayout6.addView(button2);
        setupDnsTab(activity, linearLayout7, iGenerateViewId3, buttonCreateTabButton2);
        LinearLayout linearLayout10 = new LinearLayout(activity);
        linearLayout10.setOrientation(1);
        linearLayout10.setPadding(dpToPx(activity, 16), dpToPx(activity, 14), dpToPx(activity, 16), dpToPx(activity, 14));
        GradientDrawable gradientDrawable4 = new GradientDrawable();
        gradientDrawable4.setColor(Color.parseColor("#1E293B"));
        gradientDrawable4.setCornerRadius(dpToPx(activity, 10));
        gradientDrawable4.setStroke(dpToPx(activity, 1), Color.parseColor("#334155"));
        linearLayout10.setBackground(gradientDrawable4);
        TextView textView4 = new TextView(activity);
        textView4.setText("🔄 VERIFICANDO STATUS VPN NO PAINEL...");
        textView4.setTextColor(Color.parseColor("#F59E0B"));
        textView4.setTextSize(14.0f);
        textView4.setTypeface(null, 1);
        TextView textView5 = new TextView(activity);
        textView5.setText("Consultando perfil de rede do dispositivo no servidor...");
        textView5.setTextColor(Color.parseColor("#94A3B8"));
        textView5.setTextSize(12.0f);
        textView5.setPadding(0, dpToPx(activity, 4), 0, 0);
        linearLayout10.addView(textView4);
        linearLayout10.addView(textView5);
        linearLayout8.addView(linearLayout10);
        TextView textView6 = new TextView(activity);
        textView6.setText("SERVIDORES DISPONÍVEIS");
        textView6.setTextColor(Color.parseColor("#F59E0B"));
        textView6.setTextSize(12.0f);
        textView6.setTypeface(null, 1);
        textView6.setPadding(0, dpToPx(activity, 16), 0, dpToPx(activity, 8));
        linearLayout8.addView(textView6);
        LinearLayout linearLayout11 = new LinearLayout(activity);
        linearLayout11.setOrientation(1);
        linearLayout8.addView(linearLayout11);
        final int[] iArr = {0};
        final Runnable runnable = new Runnable() { // from class: com.studio.gpcpro.iptv.utils.SpeedTestDialog.5
            @Override // java.lang.Runnable
            public void run() {
                SpeedTestDialog.setTabButtonState(buttonCreateTabButton, iArr[0] == 0, buttonCreateTabButton.hasFocus());
                SpeedTestDialog.setTabButtonState(buttonCreateTabButton2, iArr[0] == 1, buttonCreateTabButton2.hasFocus());
                SpeedTestDialog.setTabButtonState(buttonCreateTabButton3, iArr[0] == 2, buttonCreateTabButton3.hasFocus());
            }
        };
        buttonCreateTabButton.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.studio.gpcpro.iptv.utils.SpeedTestDialog.6
            @Override // android.view.View.OnFocusChangeListener
            public void onFocusChange(View view, boolean z2) {
                SpeedTestDialog.setTabButtonState(buttonCreateTabButton, iArr[0] == 0, z2);
            }
        });
        buttonCreateTabButton2.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.studio.gpcpro.iptv.utils.SpeedTestDialog.7
            @Override // android.view.View.OnFocusChangeListener
            public void onFocusChange(View view, boolean z2) {
                SpeedTestDialog.setTabButtonState(buttonCreateTabButton2, iArr[0] == 1, z2);
            }
        });
        buttonCreateTabButton3.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.studio.gpcpro.iptv.utils.SpeedTestDialog.8
            @Override // android.view.View.OnFocusChangeListener
            public void onFocusChange(View view, boolean z2) {
                SpeedTestDialog.setTabButtonState(buttonCreateTabButton3, iArr[0] == 2, z2);
            }
        });
        buttonCreateTabButton.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.utils.SpeedTestDialog.9
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                iArr[0] = 0;
                runnable.run();
                linearLayout6.setVisibility(0);
                linearLayout7.setVisibility(8);
                linearLayout8.setVisibility(8);
            }
        });
        buttonCreateTabButton2.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.utils.SpeedTestDialog.10
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                iArr[0] = 1;
                runnable.run();
                linearLayout6.setVisibility(8);
                linearLayout7.setVisibility(0);
                linearLayout8.setVisibility(8);
            }
        });
        buttonCreateTabButton3.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.utils.SpeedTestDialog.11
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                iArr[0] = 2;
                runnable.run();
                linearLayout6.setVisibility(8);
                linearLayout7.setVisibility(8);
                linearLayout8.setVisibility(0);
            }
        });
        int iGenerateViewId4 = View.generateViewId();
        button2.setId(iGenerateViewId4);
        button2.setNextFocusUpId(iGenerateViewId2);
        buttonCreateTabButton.setNextFocusDownId(iGenerateViewId4);
        buttonCreateTabButton2.setNextFocusDownId(iGenerateViewId4);
        buttonCreateTabButton3.setNextFocusDownId(iGenerateViewId4);
        linearLayout5.addView(linearLayout6);
        linearLayout5.addView(linearLayout7);
        linearLayout5.addView(linearLayout8);
        scrollView.addView(linearLayout5);
        linearLayout.addView(scrollView);
        frameLayout.addView(linearLayout);
        dialog.setContentView(frameLayout);
        dialog.show();
        buttonCreateTabButton.requestFocus();
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.utils.SpeedTestDialog$3, reason: invalid class name */
    static class AnonymousClass3 implements View.OnClickListener {
        final /* synthetic */ Activity val$activity;
        final /* synthetic */ Button val$btnStartSpeed;
        final /* synthetic */ boolean val$is4kCapable;
        final /* synthetic */ ProgressBar val$pbSpeed;
        final /* synthetic */ SpeedTestManager[] val$runningTest;
        final /* synthetic */ String val$serverUrl;
        final /* synthetic */ TextView val$tvCurrentSpeed;
        final /* synthetic */ TextView val$tvDownload;
        final /* synthetic */ TextView val$tvPing;
        final /* synthetic */ TextView val$tvRating;
        final /* synthetic */ TextView val$tvUpload;

        AnonymousClass3(Button button, ProgressBar progressBar, TextView textView, TextView textView2, SpeedTestManager[] speedTestManagerArr, Activity activity, String str, TextView textView3, TextView textView4, boolean z, TextView textView5) {
            this.val$btnStartSpeed = button;
            this.val$pbSpeed = progressBar;
            this.val$tvCurrentSpeed = textView;
            this.val$tvUpload = textView2;
            this.val$runningTest = speedTestManagerArr;
            this.val$activity = activity;
            this.val$serverUrl = str;
            this.val$tvDownload = textView3;
            this.val$tvPing = textView4;
            this.val$is4kCapable = z;
            this.val$tvRating = textView5;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            this.val$btnStartSpeed.setEnabled(false);
            this.val$btnStartSpeed.setText("TESTANDO CONEXÃO...");
            this.val$pbSpeed.setProgress(20);
            this.val$tvCurrentSpeed.setText("Medindo...");
            this.val$tvUpload.setText("Aguardando…");
            this.val$runningTest[0] = new SpeedTestManager(this.val$activity);
            this.val$runningTest[0].runDiagnostic(this.val$serverUrl, new SpeedTestManager.DetailedCallback() { // from class: com.studio.gpcpro.iptv.utils.SpeedTestDialog.3.1
                private UploadSpeedProbe.Result upload = UploadSpeedProbe.Result.unavailable("não_executado");

                @Override // com.studio.gpcpro.iptv.utils.SpeedTestManager.DetailedCallback
                public void onUploadResult(UploadSpeedProbe.Result result) {
                    this.upload = result;
                }

                @Override // com.studio.gpcpro.iptv.utils.SpeedTestManager.Callback
                public void onProgress(final String str) {
                    AnonymousClass3.this.val$activity.runOnUiThread(new Runnable() { // from class: com.studio.gpcpro.iptv.utils.SpeedTestDialog.3.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            AnonymousClass3.this.val$tvCurrentSpeed.setText(str);
                            AnonymousClass3.this.val$pbSpeed.setProgress(50);
                        }
                    });
                }

                @Override // com.studio.gpcpro.iptv.utils.SpeedTestManager.Callback
                public void onResult(final boolean z, final String str, final String str2, final double d, final boolean z2, final String str3) {
                    final UploadSpeedProbe.Result currentUpload = this.upload;
                    AnonymousClass3.this.val$activity.runOnUiThread(new Runnable() { // from class: com.studio.gpcpro.iptv.utils.SpeedTestDialog.3.1.2
                        @Override // java.lang.Runnable
                        public void run() {
                            String str4;
                            String str5;
                            AnonymousClass3.this.val$pbSpeed.setProgress(100);
                            AnonymousClass3.this.val$tvCurrentSpeed.setText(String.format(Locale.US, "%.1f Mbps", Double.valueOf(d)));
                            AnonymousClass3.this.val$tvDownload.setText(String.format(Locale.US, "%.1f Mbps", Double.valueOf(d)));
                            AnonymousClass3.this.val$tvUpload.setText(currentUpload.measured ? String.format(new Locale("pt", "BR"), "%.1f Mbps", Double.valueOf(currentUpload.mbps)) : "Não medido");
                            TextView textView = AnonymousClass3.this.val$tvUpload;
                            if (currentUpload.measured) {
                                str4 = "Upload medido por transferência real: " + ((Object) AnonymousClass3.this.val$tvUpload.getText()) + ". Estado: " + currentUpload.status;
                            } else {
                                str4 = "Não foi possível medir o upload. Isso não comprova falta de internet.";
                            }
                            textView.setContentDescription(str4);
                            AnonymousClass3.this.val$tvPing.setText(str2);
                            if (d >= 25.0d) {
                                if (AnonymousClass3.this.val$is4kCapable) {
                                    str5 = "EXCELENTE (SUPORTA 4K)";
                                } else {
                                    str5 = "EXCELENTE (SUPORTA FULL HD)";
                                }
                                AnonymousClass3.this.val$tvRating.setTextColor(Color.parseColor("#10B981"));
                            } else if (d >= 12.0d) {
                                AnonymousClass3.this.val$tvRating.setTextColor(Color.parseColor("#F59E0B"));
                                str5 = "MUITO BOM (SUPORTA FULL HD)";
                            } else if (d >= 6.0d) {
                                AnonymousClass3.this.val$tvRating.setTextColor(Color.parseColor("#F59E0B"));
                                str5 = "BOM (SUPORTA HD 720P)";
                            } else if (d > 0.0d) {
                                AnonymousClass3.this.val$tvRating.setTextColor(Color.parseColor("#EF4444"));
                                str5 = "LIMITADO (RECOM. > 10M)";
                            } else {
                                AnonymousClass3.this.val$tvRating.setTextColor(Color.parseColor("#EF4444"));
                                str5 = "DOWNLOAD NÃO MEDIDO";
                            }
                            AnonymousClass3.this.val$tvRating.setText(str5);
                            AnonymousClass3.this.val$btnStartSpeed.setEnabled(true);
                            AnonymousClass3.this.val$btnStartSpeed.setText("▶ REFAZER TESTE DE VELOCIDADE");
                            try {
                                JSONObject jSONObject = new JSONObject();
                                double dRound = Math.round(d * 10.0d);
                                Double.isNaN(dRound);
                                jSONObject.put("velocidade_mbps", dRound / 10.0d);
                                jSONObject.put("upload_medido", currentUpload.measured);
                                jSONObject.put("upload_status", currentUpload.status);
                                jSONObject.put("upload_bytes_confirmados", currentUpload.bytes);
                                jSONObject.put("upload_duracao_ms", currentUpload.durationMs);
                                if (currentUpload.measured) {
                                    double dRound2 = Math.round(currentUpload.mbps * 10.0d);
                                    Double.isNaN(dRound2);
                                    jSONObject.put("upload_mbps", dRound2 / 10.0d);
                                }
                                jSONObject.put("ping", str2);
                                jSONObject.put("tipo_rede", str);
                                jSONObject.put("classificacao", str5);
                                jSONObject.put("dispositivo", Build.MODEL);
                                jSONObject.put("is_4k_capable", AnonymousClass3.this.val$is4kCapable);
                                AptabaseClient.track("Teste de Velocidade", jSONObject);
                                AptabaseClient.trackSpeedTest(z, str, str2, d, z2, str3);
                            } catch (Exception e) {
                            }
                        }
                    });
                }
            });
        }
    }

    private static Button createTabButton(Context context, String str, boolean z) {
        Button button = new Button(context);
        button.setText(str);
        button.setTextSize(12.0f);
        button.setTypeface(null, 1);
        button.setFocusable(true);
        button.setFocusableInTouchMode(false);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, dpToPx(context, 44), 1.0f);
        layoutParams.setMargins(dpToPx(context, 4), 0, dpToPx(context, 4), 0);
        button.setLayoutParams(layoutParams);
        setTabButtonState(button, z, false);
        return button;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void setTabButtonState(Button button, boolean z, boolean z2) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        if (z) {
            gradientDrawable.setColor(Color.parseColor("#F59E0B"));
            if (z2) {
                gradientDrawable.setStroke(dpToPx(button.getContext(), 3), -1);
            }
            button.setTextColor(Color.parseColor("#0F172A"));
        } else if (z2) {
            gradientDrawable.setColor(Color.parseColor("#2A3A52"));
            gradientDrawable.setStroke(dpToPx(button.getContext(), 3), Color.parseColor("#F59E0B"));
            button.setTextColor(Color.parseColor("#F59E0B"));
        } else {
            gradientDrawable.setColor(Color.parseColor("#1E293B"));
            gradientDrawable.setStroke(dpToPx(button.getContext(), 1), Color.parseColor("#334155"));
            button.setTextColor(Color.parseColor("#94A3B8"));
        }
        gradientDrawable.setCornerRadius(dpToPx(button.getContext(), 8));
        button.setBackground(gradientDrawable);
    }

    private static void updateTabVisuals(Button button, Button button2, Button button3, int i) {
        setTabButtonState(button, i == 0, button.hasFocus());
        setTabButtonState(button2, i == 1, button2.hasFocus());
        setTabButtonState(button3, i == 2, button3.hasFocus());
    }

    private static TextView createMetricCard(Context context, LinearLayout linearLayout, String str, String str2) {
        LinearLayout linearLayout2 = new LinearLayout(context);
        linearLayout2.setOrientation(1);
        linearLayout2.setPadding(dpToPx(context, 10), dpToPx(context, 10), dpToPx(context, 10), dpToPx(context, 10));
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(Color.parseColor("#0F172A"));
        gradientDrawable.setCornerRadius(dpToPx(context, 8));
        gradientDrawable.setStroke(dpToPx(context, 1), Color.parseColor("#334155"));
        linearLayout2.setBackground(gradientDrawable);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.setMargins(dpToPx(context, 3), 0, dpToPx(context, 3), 0);
        linearLayout2.setLayoutParams(layoutParams);
        TextView textView = new TextView(context);
        textView.setText(str);
        textView.setTextColor(Color.parseColor("#64748B"));
        textView.setTextSize(10.0f);
        textView.setTypeface(null, 1);
        TextView textView2 = new TextView(context);
        textView2.setText(str2);
        textView2.setTextColor(-1);
        textView2.setTextSize(13.0f);
        textView2.setTypeface(null, 1);
        textView2.setPadding(0, dpToPx(context, 4), 0, 0);
        linearLayout2.addView(textView);
        linearLayout2.addView(textView2);
        linearLayout.addView(linearLayout2);
        return textView2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void setupDnsTab(final Activity activity, final LinearLayout linearLayout, final int i, final Button button) {
        try {
            int i2 = activity.getSharedPreferences("iptv_dns_prefs", 0).getInt("selected_dns_index", 0);
            if (i2 < 0) {
                i2 = activity.getSharedPreferences("iptv_session", 0).getInt("selected_dns_index", 0);
            }
            selectedDns = i2;
        } catch (Exception unused) {
        }
        linearLayout.removeAllViews();
        TextView textView = new TextView(activity);
        textView.setText("Selecione o servidor DNS público para contornar bloqueios e reduzir latência:");
        textView.setTextColor(Color.parseColor("#94A3B8"));
        textView.setTextSize(13.0f);
        textView.setPadding(0, 0, 0, dpToPx(activity, 14));
        linearLayout.addView(textView);
        final LinearLayout linearLayout2 = new LinearLayout(activity);
        linearLayout2.setOrientation(1);
        linearLayout.addView(linearLayout2);
        final String[][] strArr = {new String[]{"Cloudflare DoH (cloudflare-dns.com · 1.1.1.1 · Padrão)", "Criptografia DoH HTTPS (cloudflare-dns.com/dns-query) com bootstrap 1.1.1.1 anti-bloqueio."}, new String[]{"Google DoH (dns.google · 8.8.8.8)", "Criptografia DoH HTTPS (dns.google/resolve) com bootstrap 8.8.8.8 de alta estabilidade."}, new String[]{"OpenDNS Cisco DoH (doh.opendns.com · 208.67.222.222)", "Criptografia DoH HTTPS (doh.opendns.com/dns-query) com redundância Cisco."}, new String[]{"DNS Padrão do Provedor / Roteador (Sem DoH)", "Utiliza a resolução nativa da operadora sem proteção anti-bloqueio."}};
        final int[] iArr = {View.generateViewId(), View.generateViewId(), View.generateViewId(), View.generateViewId()};
        button.setNextFocusDownId(iArr[0]);
        new Runnable() { // from class: com.studio.gpcpro.iptv.utils.SpeedTestDialog.12
            @Override // java.lang.Runnable
            public void run() {
                linearLayout2.removeAllViews();
                int i3 = 0;
                while (i3 < strArr.length) {
                    final int dnsIdx = i3;
                    boolean z = SpeedTestDialog.selectedDns == i3;
                    final LinearLayout linearLayout3 = new LinearLayout(activity);
                    linearLayout3.setId(iArr[i3]);
                    linearLayout3.setOrientation(0);
                    linearLayout3.setGravity(16);
                    linearLayout3.setPadding(SpeedTestDialog.dpToPx(activity, 14), SpeedTestDialog.dpToPx(activity, 12), SpeedTestDialog.dpToPx(activity, 14), SpeedTestDialog.dpToPx(activity, 12));
                    linearLayout3.setFocusable(true);
                    linearLayout3.setClickable(true);
                    linearLayout3.setNextFocusUpId(i3 == 0 ? i : iArr[i3 - 1]);
                    linearLayout3.setNextFocusDownId(i3 == strArr.length - 1 ? iArr[i3] : iArr[i3 + 1]);
                    LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
                    layoutParams.setMargins(0, 0, 0, SpeedTestDialog.dpToPx(activity, 8));
                    linearLayout3.setLayoutParams(layoutParams);
                    final Runnable runnable = new Runnable() { // from class: com.studio.gpcpro.iptv.utils.SpeedTestDialog.12.1
                        @Override // java.lang.Runnable
                        public void run() {
                            boolean zHasFocus = linearLayout3.hasFocus();
                            GradientDrawable gradientDrawable = new GradientDrawable();
                            gradientDrawable.setCornerRadius(SpeedTestDialog.dpToPx(activity, 10));
                            if (!zHasFocus) {
                                if (SpeedTestDialog.selectedDns == dnsIdx) {
                                    gradientDrawable.setColor(Color.parseColor("#1E293B"));
                                    gradientDrawable.setStroke(SpeedTestDialog.dpToPx(activity, 1), Color.parseColor("#10B981"));
                                } else {
                                    gradientDrawable.setColor(Color.parseColor("#0F172A"));
                                    gradientDrawable.setStroke(SpeedTestDialog.dpToPx(activity, 1), Color.parseColor("#334155"));
                                }
                                linearLayout3.animate().scaleX(1.0f).scaleY(1.0f).setDuration(120L).start();
                            } else {
                                gradientDrawable.setColor(Color.parseColor("#2A3A52"));
                                gradientDrawable.setStroke(SpeedTestDialog.dpToPx(activity, 3), Color.parseColor("#F59E0B"));
                                linearLayout3.animate().scaleX(1.02f).scaleY(1.02f).setDuration(120L).start();
                            }
                            linearLayout3.setBackground(gradientDrawable);
                        }
                    };
                    runnable.run();
                    linearLayout3.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.studio.gpcpro.iptv.utils.SpeedTestDialog.12.2
                        @Override // android.view.View.OnFocusChangeListener
                        public void onFocusChange(View view, boolean z2) {
                            runnable.run();
                        }
                    });
                    LinearLayout linearLayout4 = new LinearLayout(activity);
                    linearLayout4.setOrientation(1);
                    linearLayout4.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
                    TextView textView2 = new TextView(activity);
                    textView2.setText(strArr[i3][0]);
                    textView2.setTextColor(-1);
                    textView2.setTextSize(13.0f);
                    textView2.setTypeface(null, 1);
                    TextView textView3 = new TextView(activity);
                    textView3.setText(strArr[i3][1]);
                    textView3.setTextColor(Color.parseColor("#94A3B8"));
                    textView3.setTextSize(11.0f);
                    textView3.setPadding(0, SpeedTestDialog.dpToPx(activity, 2), 0, 0);
                    linearLayout4.addView(textView2);
                    linearLayout4.addView(textView3);
                    linearLayout3.addView(linearLayout4);
                    if (z) {
                        TextView textView4 = new TextView(activity);
                        textView4.setText("ATIVO");
                        textView4.setTextColor(Color.parseColor("#10B981"));
                        textView4.setTextSize(11.0f);
                        textView4.setTypeface(null, 1);
                        textView4.setPadding(SpeedTestDialog.dpToPx(activity, 8), SpeedTestDialog.dpToPx(activity, 4), SpeedTestDialog.dpToPx(activity, 8), SpeedTestDialog.dpToPx(activity, 4));
                        GradientDrawable gradientDrawable = new GradientDrawable();
                        gradientDrawable.setColor(Color.parseColor("#064E3B"));
                        gradientDrawable.setCornerRadius(SpeedTestDialog.dpToPx(activity, 6));
                        textView4.setBackground(gradientDrawable);
                        linearLayout3.addView(textView4);
                    }
                    linearLayout3.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.utils.SpeedTestDialog.12.3
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            int unused2 = SpeedTestDialog.selectedDns = dnsIdx;
                            try {
                                activity.getSharedPreferences("iptv_session", 0).edit().putInt("selected_dns_index", dnsIdx).apply();
                                activity.getSharedPreferences("iptv_dns_prefs", 0).edit().putInt("selected_dns_index", dnsIdx).apply();
                            } catch (Exception e) {
                            }
                            Toast.makeText(activity, "DNS configurado com sucesso!", 0).show();
                            SpeedTestDialog.setupDnsTab(activity, linearLayout, i, button);
                            View viewFindViewById = linearLayout.findViewById(iArr[dnsIdx]);
                            if (viewFindViewById != null) {
                                viewFindViewById.requestFocus();
                            }
                        }
                    });
                    linearLayout2.addView(linearLayout3);
                    i3++;
                }
            }
        }.run();
    }

    private static String getConnectionType(Context context) {
        NetworkInfo activeNetworkInfo;
        try {
            ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService("connectivity");
            if (connectivityManager != null && (activeNetworkInfo = connectivityManager.getActiveNetworkInfo()) != null && activeNetworkInfo.isConnected()) {
                if (activeNetworkInfo.getType() == 9) {
                    return "Conectado via Cabo Ethernet";
                }
                if (activeNetworkInfo.getType() == 1) {
                    return "Conectado via Wi-Fi";
                }
                return "Conexão Ativa";
            }
            return "Conexão Ativa";
        } catch (Exception e) {
            return "Conexão Ativa";
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int dpToPx(Context context, int i) {
        return Math.round(i * context.getResources().getDisplayMetrics().density);
    }
}

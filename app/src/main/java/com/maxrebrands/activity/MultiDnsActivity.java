package com.maxrebrands.activity;

import android.app.Activity;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import com.bumptech.glide.load.Key;
import com.google.common.net.HttpHeaders;
import com.studio.gpcpro.iptv.api.ApiClient;
import com.studio.gpcpro.iptv.data.GerenciaAppRepository;
import com.studio.gpcpro.iptv.ui.splash.SplashActivity;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes3.dex */
public class MultiDnsActivity extends Activity {
    private static final String CHATBOT_URL = "api/teste_multidns.php";
    private static final String TAG = "MultiDnsPHP";
    private String responseString = "";

    private String fetchDeviceId() {
        return new GerenciaAppRepository(this).getMacHeaderDeviceId();
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(17);
        linearLayout.setBackgroundColor(0);
        ProgressBar progressBar = new ProgressBar(this);
        progressBar.setIndeterminate(true);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(150, 150);
        progressBar.setLayoutParams(params);
        linearLayout.addView(progressBar);
        TextView textView = new TextView(this);
        textView.setText("Sincronizando servidores extras, aguarde...");
        textView.setTextSize(16.0f);
        textView.setTextColor(-1);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(-2, -2);
        textParams.topMargin = 20;
        textView.setLayoutParams(textParams);
        linearLayout.addView(textView);
        setContentView(linearLayout);
        String deviceId = fetchDeviceId();
        new CallMultiDnsTask().execute(ApiClient.INSTANCE.getGERENCIA_BASE_URL() + CHATBOT_URL, deviceId);
    }

    /* JADX INFO: Access modifiers changed from: private */
    class CallMultiDnsTask extends AsyncTask<String, Void, Boolean> {
        private CallMultiDnsTask() {
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Boolean doInBackground(String... params) {
            String urlString = params[0];
            String deviceId = params[1];
            try {
                URL url = new URL(urlString);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty(HttpHeaders.CONTENT_TYPE, "application/x-www-form-urlencoded; charset=UTF-8");
                conn.setRequestProperty(HttpHeaders.ACCEPT, "application/json");
                conn.setRequestProperty("device-id", deviceId);
                conn.setConnectTimeout(30000);
                conn.setReadTimeout(30000);
                String postData = "device_id=" + URLEncoder.encode(deviceId, Key.STRING_CHARSET_NAME) + "&app_device_id=" + URLEncoder.encode(deviceId, Key.STRING_CHARSET_NAME) + "&mac_address=" + URLEncoder.encode(deviceId, Key.STRING_CHARSET_NAME);
                OutputStream os = conn.getOutputStream();
                os.write(postData.getBytes());
                os.flush();
                os.close();
                int responseCode = conn.getResponseCode();
                if (responseCode != 200) {
                    Log.e(MultiDnsActivity.TAG, "HTTP Error: " + responseCode);
                    MultiDnsActivity.this.responseString = "{\"error\":\"HTTP Error: " + responseCode + "\"}";
                    return false;
                }
                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                while (true) {
                    String line = reader.readLine();
                    if (line == null) {
                        reader.close();
                        MultiDnsActivity.this.responseString = response.toString();
                        return true;
                    }
                    response.append(line);
                }
            } catch (Exception e) {
                Log.e(MultiDnsActivity.TAG, "Erro na requisição", e);
                MultiDnsActivity.this.responseString = "{\"error\":\"Erro na requisição: " + e.getMessage() + "\"}";
                return false;
            }
        }

        /* JADX INFO: renamed from: lambda$onPostExecute$0$com-maxrebrands-activity-MultiDnsActivity$CallMultiDnsTask, reason: not valid java name */
        /* synthetic */ void m455x76866def() {
            MultiDnsActivity.this.processResponse();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Boolean success) {
            new Handler().postDelayed(new Runnable() { // from class: com.maxrebrands.activity.MultiDnsActivity$CallMultiDnsTask$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    CallMultiDnsTask.this.m455x76866def();
                }
            }, 1500L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void processResponse() {
        try {
            JSONObject json = new JSONObject(this.responseString);
            String message = json.optString("message", "Erro desconhecido");
            boolean isSuccess = json.optBoolean("success", false);
            Toast.makeText(this, message, 1).show();
            if (isSuccess) {
                Intent i = new Intent(this, (Class<?>) SplashActivity.class);
                if (i != null) {
                    i.putExtra("sync_mode", true);
                    i.addFlags(335544320);
                    startActivity(i);
                }
                finish();
                return;
            }
            new Handler().postDelayed(new Runnable() { // from class: com.maxrebrands.activity.MultiDnsActivity$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    MultiDnsActivity.this.finish();
                }
            }, 1500L);
        } catch (Exception e) {
            Toast.makeText(this, "Erro ao processar resposta", 1).show();
            Log.e(TAG, "Erro ao processar JSON", e);
            finish();
        }
    }
}

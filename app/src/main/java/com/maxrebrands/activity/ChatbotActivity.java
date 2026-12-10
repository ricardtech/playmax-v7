package com.maxrebrands.activity;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Resources;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import com.bumptech.glide.load.Key;
import com.google.common.net.HttpHeaders;
import com.studio.gpcpro.iptv.api.ApiClient;
import com.studio.gpcpro.iptv.data.GerenciaAppRepository;
import com.studio.gpcpro.iptv.data.SessionManager;
import com.studio.gpcpro.iptv.ui.splash.SplashActivity;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes3.dex */
public class ChatbotActivity extends Activity {
    private static final String CHATBOT_URL = "api.php?action=login_mac";
    private static final String TAG = "ChatbotPHP";
    private ProgressBar pmProgressBar;
    private Handler pmProgressHandler;
    private Runnable pmProgressRunnable;
    private TextView pmProgressText;
    private int pmProgressValue;
    private String responseString = "";

    public class PlayMaxProgressRunnable implements Runnable {
        private final ChatbotActivity activity;

        public PlayMaxProgressRunnable(ChatbotActivity activity) {
            this.activity = activity;
        }

        @Override // java.lang.Runnable
        public void run() {
            ChatbotActivity chatbotActivity = this.activity;
            if (chatbotActivity != null) {
                chatbotActivity.updatePlayMaxProgress();
            }
        }
    }

    private String fetchDeviceId() {
        return new GerenciaAppRepository(this).getCurrentMac();
    }

    private void initPlayMaxProgressUi() {
        try {
            Resources resources = getResources();
            String packageName = getPackageName();
            int identifier = resources.getIdentifier("pm_progress_bar", "id", packageName);
            if (identifier != 0) {
                this.pmProgressBar = (ProgressBar) findViewById(identifier);
            }
            int identifier2 = resources.getIdentifier("pm_progress_percent", "id", packageName);
            if (identifier2 != 0) {
                this.pmProgressText = (TextView) findViewById(identifier2);
            }
            this.pmProgressValue = 5;
            ProgressBar progressBar = this.pmProgressBar;
            if (progressBar != null) {
                progressBar.setProgress(5);
            }
            TextView textView = this.pmProgressText;
            if (textView != null) {
                textView.setText("5%");
            }
            Handler handler = new Handler();
            this.pmProgressHandler = handler;
            PlayMaxProgressRunnable playMaxProgressRunnable = new PlayMaxProgressRunnable(this);
            this.pmProgressRunnable = playMaxProgressRunnable;
            handler.postDelayed(playMaxProgressRunnable, 350L);
        } catch (Exception e) {
            Log.e(TAG, "Erro ao iniciar progresso Play Max", e);
        }
    }

    private void setPlayMaxProgressValue(int progress) {
        ProgressBar progressBar = this.pmProgressBar;
        if (progressBar != null) {
            progressBar.setProgress(progress);
        }
        TextView textView = this.pmProgressText;
        if (textView != null) {
            textView.setText(progress + "%");
        }
    }

    public void completePlayMaxProgress() {
        Runnable runnable;
        this.pmProgressValue = 100;
        setPlayMaxProgressValue(100);
        Handler handler = this.pmProgressHandler;
        if (handler == null || (runnable = this.pmProgressRunnable) == null) {
            return;
        }
        handler.removeCallbacks(runnable);
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        Runnable runnable;
        Handler handler = this.pmProgressHandler;
        if (handler != null && (runnable = this.pmProgressRunnable) != null) {
            handler.removeCallbacks(runnable);
        }
        super.onDestroy();
    }

    public void updatePlayMaxProgress() {
        Runnable runnable;
        int i;
        int i2 = this.pmProgressValue;
        if (i2 < 100) {
            if (i2 < 30) {
                i = i2 + 12;
            } else {
                i = i2 < 70 ? i2 + 8 : i2 + 4;
            }
            if (i > 100) {
                i = 100;
            }
            this.pmProgressValue = i;
            setPlayMaxProgressValue(i);
        }
        Handler handler = this.pmProgressHandler;
        if (handler == null || (runnable = this.pmProgressRunnable) == null) {
            return;
        }
        handler.postDelayed(runnable, 250L);
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        int identifier = getResources().getIdentifier("activity_chatbot_playmax", "layout", getPackageName());
        if (identifier != 0) {
            setContentView(identifier);
        } else {
            FrameLayout frameLayout = new FrameLayout(this);
            frameLayout.setBackgroundColor(0);
            setContentView(frameLayout);
        }
        initPlayMaxProgressUi();
        String deviceId = fetchDeviceId();
        new CallChatbotTask().execute(ApiClient.INSTANCE.getGERENCIA_BASE_URL() + "api.php?action=login_mac&mac=" + deviceId, deviceId);
    }

    /* JADX INFO: Access modifiers changed from: private */
    class CallChatbotTask extends AsyncTask<String, Void, Boolean> {
        private CallChatbotTask() {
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
                    Log.e(ChatbotActivity.TAG, "HTTP Error: " + responseCode);
                    ChatbotActivity.this.responseString = "{\"error\":\"HTTP Error: " + responseCode + "\"}";
                    return false;
                }
                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                while (true) {
                    String line = reader.readLine();
                    if (line == null) {
                        reader.close();
                        ChatbotActivity.this.responseString = response.toString();
                        return true;
                    }
                    response.append(line);
                }
            } catch (Exception e) {
                Log.e(ChatbotActivity.TAG, "Erro na requisição", e);
                ChatbotActivity.this.responseString = "{\"error\":\"Erro na requisição: " + e.getMessage() + "\"}";
                return false;
            }
        }

        /* JADX INFO: renamed from: lambda$onPostExecute$0$com-maxrebrands-activity-ChatbotActivity$CallChatbotTask, reason: not valid java name */
        /* synthetic */ void m451x890bf4c7() {
            ChatbotActivity.this.processResponse();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Boolean success) {
            new Handler().postDelayed(new Runnable() { // from class: com.maxrebrands.activity.ChatbotActivity$CallChatbotTask$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    CallChatbotTask.this.m451x890bf4c7();
                }
            }, 4500L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Unreachable blocks removed: 1, instructions: 11 */
    public void processResponse() {
        try {
            JSONObject json = new JSONObject(this.responseString);
            String message = json.optString("message", "");
            if (message.isEmpty()) {
                message = json.optString("error", "Dispositivo registrado! Vincule a lista no painel.");
            }
            boolean isSuccess = json.optBoolean("success", false);
            if (isSuccess) {
                completePlayMaxProgress();
            }
            Toast.makeText(this, message, 1).show();
            if (!isSuccess) {
                new Handler().postDelayed(new Runnable() { // from class: com.maxrebrands.activity.ChatbotActivity$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        ChatbotActivity.this.finish();
                    }
                }, 1500L);
                return;
            }
            String strOptString = json.optString("username", "");
            String strOptString2 = json.optString("password", "");
            String strOptString3 = json.optString("reseller_code", "11");
            String strOptString4 = json.optString("server_url", "");
            if (!strOptString.isEmpty()) {
                SessionManager sessionManager = new SessionManager(this);
                sessionManager.setUsername(strOptString);
                sessionManager.setPassword(strOptString2);
                sessionManager.setResellerCode(strOptString3);
                if (!strOptString4.isEmpty()) {
                    sessionManager.setServerUrl(strOptString4);
                }
                sessionManager.setLoggedIn(true);
            }
            Intent intent = new Intent(this, (Class<?>) SplashActivity.class);
            intent.putExtra("sync_mode", true);
            intent.addFlags(335544320);
            startActivity(intent);
            finish();
        } catch (Exception e) {
            Toast.makeText(this, "Erro ao processar resposta", 1).show();
            Log.e(TAG, "Erro ao processar JSON", e);
            finish();
        }
    }
}

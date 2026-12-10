package com.studio.gpcpro.iptv.ui.gamelink;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import com.bumptech.glide.load.Key;
import com.google.common.net.HttpHeaders;
import com.studio.gpcpro.iptv.data.IptvRepository;
import com.studio.gpcpro.iptv.data.SessionManager;
import com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity;
import com.studio.gpcpro.iptv.ui.live.LivePlayerActivity;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.text.Normalizer;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes3.dex */
public class GameLinkActivity extends Activity {
    private WebView webView;

    public class Bridge {
        private final GameLinkActivity activity;

        public Bridge(GameLinkActivity gameLinkActivity) {
            this.activity = gameLinkActivity;
        }

        @JavascriptInterface
        public void openGame(String str) {
            this.activity.openGame(str);
        }
    }

    public class OpenGameRunnable implements Runnable {
        private final GameLinkActivity activity;
        private final String json;

        public OpenGameRunnable(GameLinkActivity gameLinkActivity, String str) {
            this.activity = gameLinkActivity;
            this.json = str;
        }

        @Override // java.lang.Runnable
        public void run() {
            this.activity.processGameJson(this.json);
        }
    }

    public class ToastRunnable implements Runnable {
        private final GameLinkActivity activity;
        private final String message;

        public ToastRunnable(GameLinkActivity gameLinkActivity, String str) {
            this.activity = gameLinkActivity;
            this.message = str;
        }

        @Override // java.lang.Runnable
        public void run() {
            Toast.makeText(this.activity, this.message, 1).show();
        }
    }

    public class UiOpenRunnable implements Runnable {
        private final GameLinkActivity activity;
        private final Intent intent;

        public UiOpenRunnable(GameLinkActivity gameLinkActivity, Intent intent) {
            this.activity = gameLinkActivity;
            this.intent = intent;
        }

        @Override // java.lang.Runnable
        public void run() {
            this.activity.startActivity(this.intent);
        }
    }

    private static String buildApiUrl(String str, String str2, String str3) throws UnsupportedEncodingException {
        return trimTrailingSlash(str) + "/player_api.php?username=" + URLEncoder.encode(str2, Key.STRING_CHARSET_NAME) + "&password=" + URLEncoder.encode(str3, Key.STRING_CHARSET_NAME) + "&action=get_live_streams";
    }

    private static String extractChannelName(String str) {
        JSONObject jSONObjectOptJSONObject;
        try {
            JSONObject jSONObject = new JSONObject(str);
            JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray("canais");
            if (jSONArrayOptJSONArray != null && jSONArrayOptJSONArray.length() > 0 && (jSONObjectOptJSONObject = jSONArrayOptJSONArray.optJSONObject(0)) != null) {
                String strFirstNonEmpty = firstNonEmpty(jSONObjectOptJSONObject.optString("nome", ""), jSONObjectOptJSONObject.optString("name", ""), jSONObjectOptJSONObject.optString("title", ""), jSONObjectOptJSONObject.optString("canal", ""));
                if (!isBlank(strFirstNonEmpty)) {
                    return strFirstNonEmpty;
                }
            }
            return firstNonEmpty(jSONObject.optString("canal", ""), jSONObject.optString("channel", ""), jSONObject.optString("transmissao", ""), jSONObject.optString("tv", ""));
        } catch (Throwable unused) {
            return "";
        }
    }

    private static String firstNonEmpty(String str, String str2, String str3, String str4) {
        if (!isBlank(str)) {
            return str.trim();
        }
        if (!isBlank(str2)) {
            return str2.trim();
        }
        if (isBlank(str3)) {
            return !isBlank(str4) ? str4.trim() : "";
        }
        return str3.trim();
    }

    private static boolean isBlank(String str) {
        if (str != null) {
            String strTrim = str.trim();
            if (strTrim.length() == 0) {
                return true;
            }
            String lowerCase = strTrim.toLowerCase(Locale.ROOT);
            if (!lowerCase.equals("null") && !lowerCase.equals("undefined")) {
                return false;
            }
        }
        return true;
    }

    private static String normalize(String str) {
        return isBlank(str) ? "" : Normalizer.normalize(str.toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{InCombiningDiacriticalMarks}+", "").replace("premium", "premiere").replace("sporv", "sportv").replace("sport tv", "sportv").replace("pfc", "premiere").replaceAll("[^a-z0-9]+", " ").trim();
    }

    private static String readAll(InputStream inputStream) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] bArr = new byte[4096];
        while (true) {
            int i = inputStream.read(bArr);
            if (i == -1) {
                return byteArrayOutputStream.toString(Key.STRING_CHARSET_NAME);
            }
            byteArrayOutputStream.write(bArr, 0, i);
        }
    }

    private static String readUrl(String str) throws IOException {
        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(str).openConnection();
        httpURLConnection.setConnectTimeout(15000);
        httpURLConnection.setReadTimeout(15000);
        httpURLConnection.setUseCaches(false);
        httpURLConnection.setRequestProperty(HttpHeaders.USER_AGENT, "Mozilla/5.0 GameLinkTV");
        InputStream inputStream = httpURLConnection.getInputStream();
        String all = readAll(inputStream);
        inputStream.close();
        httpURLConnection.disconnect();
        return all;
    }

    private static int scoreMatch(String str, String str2) {
        String strNormalize = normalize(str);
        String strNormalize2 = normalize(str2);
        if (isBlank(strNormalize) || isBlank(strNormalize2)) {
            return 0;
        }
        if (strNormalize2.equals(strNormalize)) {
            return 100;
        }
        if (strNormalize2.contains(strNormalize)) {
            return 80;
        }
        if (strNormalize.contains(strNormalize2)) {
            return 70;
        }
        int i = 0;
        for (String str3 : strNormalize.split(" ")) {
            if (!isBlank(str3) && str3.length() >= 3 && strNormalize2.contains(str3)) {
                i += 10;
            }
        }
        return i;
    }

    private static String trimTrailingSlash(String str) {
        int length;
        if (isBlank(str)) {
            return "";
        }
        String strTrim = str.trim();
        while (strTrim.endsWith("/") && (length = strTrim.length()) > 1) {
            strTrim = strTrim.substring(0, length - 1);
        }
        return strTrim;
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        WebView webView = this.webView;
        if (webView == null || !webView.canGoBack()) {
            super.onBackPressed();
        } else {
            this.webView.goBack();
        }
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        getWindow().setFlags(1024, 1024);
        WebView webView = new WebView(this);
        this.webView = webView;
        webView.setFocusable(true);
        webView.setFocusableInTouchMode(true);
        webView.requestFocus();
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setAllowFileAccess(true);
        settings.setAllowFileAccessFromFileURLs(true);
        settings.setAllowUniversalAccessFromFileURLs(true);
        if (Build.VERSION.SDK_INT >= 21) {
            settings.setMixedContentMode(0);
        }
        webView.addJavascriptInterface(new Bridge(this), "Android");
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient());
        setContentView(webView);
        this.webView.loadUrl("file:///android_asset/jogos.html");
    }

    public void openGame(String str) {
        new Thread(new OpenGameRunnable(this, str)).start();
    }

    public void openPlayer(int i, String str, String str2, String str3, String str4) {
        Intent intent = new Intent(this, (Class<?>) LivePlayerActivity.class);
        intent.putExtra("stream_id", i);
        intent.putExtra("stream_name", str);
        intent.putExtra("stream_icon", str2);
        intent.putExtra(LiveChannelsActivity.EXTRA_STREAM_NUM, str3);
        intent.putExtra(LiveChannelsActivity.EXTRA_STREAM_URL, str4);
        runOnUiThread(new UiOpenRunnable(this, intent));
    }

    public void processGameJson(String str) {
        String strOptString;
        int iScoreMatch;
        try {
            String strExtractChannelName = extractChannelName(str);
            if (isBlank(strExtractChannelName)) {
                showToast("Nenhum canal informado para este jogo.");
                return;
            }
            SessionManager sessionManager = new SessionManager(this);
            String serverUrl = sessionManager.getServerUrl();
            String username = sessionManager.getUsername();
            String password = sessionManager.getPassword();
            if (isBlank(serverUrl) || isBlank(username) || isBlank(password)) {
                showToast("Sessao IPTV nao encontrada. Entre novamente no app.");
                return;
            }
            JSONArray jSONArray = new JSONArray(readUrl(buildApiUrl(serverUrl, username, password)));
            int i = 0;
            JSONObject jSONObject = null;
            String str2 = "";
            for (int i2 = 0; i2 < jSONArray.length(); i2++) {
                JSONObject jSONObjectOptJSONObject = jSONArray.optJSONObject(i2);
                if (jSONObjectOptJSONObject != null && (iScoreMatch = scoreMatch(strExtractChannelName, (strOptString = jSONObjectOptJSONObject.optString("name", "")))) > i) {
                    i = iScoreMatch;
                    jSONObject = jSONObjectOptJSONObject;
                    str2 = strOptString;
                }
            }
            if (jSONObject == null || i <= 0) {
                showToast("Canal nao encontrado na lista: " + strExtractChannelName);
                return;
            }
            int iOptInt = jSONObject.optInt("stream_id", 0);
            if (iOptInt <= 0) {
                showToast("Canal encontrado, mas sem stream_id valido.");
            } else {
                openPlayer(iOptInt, str2, jSONObject.optString("stream_icon", ""), jSONObject.optString("num", ""), new IptvRepository(sessionManager).buildStreamUrl(iOptInt));
            }
        } catch (Throwable th) {
            showToast("Erro ao abrir jogo: " + th.getMessage());
        }
    }

    public void showToast(String str) {
        runOnUiThread(new ToastRunnable(this, str));
    }
}

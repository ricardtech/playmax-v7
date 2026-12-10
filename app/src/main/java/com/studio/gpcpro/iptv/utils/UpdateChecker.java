package com.studio.gpcpro.iptv.utils;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.util.Log;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes3.dex */
public class UpdateChecker implements Runnable {
    private static final String TAG = "UpdateChecker";
    private Context context;

    public static void checkUpdate(Context context) {
        if (context == null) {
            return;
        }
        UpdateChecker updateChecker = new UpdateChecker();
        updateChecker.context = context;
        new Thread(updateChecker).start();
    }

    public static void showDialog(Context context, String str) {
        if (context == null) {
            return;
        }
        try {
            UpdateDialog.showUpdateDialog(context, context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName, "Nova versão", str, "");
        } catch (Exception e) {
            Log.e(TAG, "Error in showDialog", e);
        }
    }

    @Override // java.lang.Runnable
    public void run() {
        if (this.context == null) {
            return;
        }
        try {
            HttpURLConnection httpURLConnection = (HttpURLConnection) new URL("https://painel.ricardtv.top/api/v2/version?app=" + this.context.getPackageName()).openConnection();
            httpURLConnection.setRequestMethod("GET");
            httpURLConnection.setConnectTimeout(10000);
            httpURLConnection.setReadTimeout(10000);
            if (httpURLConnection.getResponseCode() != 200) {
                httpURLConnection.disconnect();
                return;
            }
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream()));
            StringBuilder sb = new StringBuilder();
            while (true) {
                String line = bufferedReader.readLine();
                if (line == null) {
                    break;
                } else {
                    sb.append(line);
                }
            }
            bufferedReader.close();
            httpURLConnection.disconnect();
            JSONObject jSONObject = new JSONObject(sb.toString());
            JSONObject jSONObjectOptJSONObject = jSONObject.optJSONObject("maintenance");
            if (jSONObjectOptJSONObject != null && jSONObjectOptJSONObject.optBoolean("active", false)) {
                NoticeDialog.showMaintenance(this.context, jSONObjectOptJSONObject.optString("title", "Modo Manutenção"), jSONObjectOptJSONObject.optString("message", "Estamos realizando melhorias em nossos servidores. Retornaremos em breve!"));
                return;
            }
            JSONObject jSONObjectOptJSONObject2 = jSONObject.optJSONObject("global_notice");
            if (jSONObjectOptJSONObject2 != null && jSONObjectOptJSONObject2.optBoolean("active", false)) {
                String strOptString = jSONObjectOptJSONObject2.optString("message", "");
                if (!strOptString.isEmpty()) {
                    NoticeDialog.showNotice(this.context, jSONObjectOptJSONObject2.optString("title", "Aviso Importante"), strOptString);
                }
            }
            int iOptInt = jSONObject.optInt("versionCode", 0);
            if (iOptInt == 0) {
                iOptInt = jSONObject.optInt("version_code", 0);
            }
            String strOptString2 = jSONObject.optString("versionName", "");
            if (strOptString2.isEmpty()) {
                strOptString2 = jSONObject.optString("version", "");
            }
            String strOptString3 = jSONObject.optString("downloadUrl", "");
            if (strOptString3.isEmpty()) {
                strOptString3 = jSONObject.optString("download_url", "");
            }
            String strOptString4 = jSONObject.optString("description_update", "");
            if (strOptString4.isEmpty()) {
                strOptString4 = jSONObject.optString("changelog", strOptString4);
            }
            PackageInfo packageInfo = this.context.getPackageManager().getPackageInfo(this.context.getPackageName(), 0);
            int i = packageInfo.versionCode;
            String str = packageInfo.versionName;
            Log.d(TAG, "Checking update: current=" + i + " (" + str + "), server=" + iOptInt + " (" + strOptString2 + ")");
            if (iOptInt <= i || iOptInt <= 0) {
                Log.d(TAG, "No update needed");
            } else {
                UpdateDialog.showUpdateDialog(this.context, str, strOptString2, strOptString3, strOptString4);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error checking update", e);
        }
    }
}

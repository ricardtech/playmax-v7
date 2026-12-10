package com.studio.gpcpro.iptv.ui.expired;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.app.NotificationCompat;
import com.bumptech.glide.load.Key;
import com.google.common.net.HttpHeaders;
import com.studio.gpcpro.iptv.data.GerenciaAppRepository;
import com.studio.gpcpro.iptv.data.ProfileManager;
import com.studio.gpcpro.iptv.data.SessionManager;
import com.studio.gpcpro.iptv.ui.login.LoginActivity;
import com.studio.gpcpro.iptv.ui.splash.SplashActivity;
import com.studio.gpcpro.iptv.utils.DeviceMetadataHelper;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes3.dex */
public class ExpiredActivity extends Activity {
    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        Button button;
        Button button2;
        ImageView imageView;
        TextView textView;
        super.onCreate(bundle);
        try {
            int identifier = getResources().getIdentifier("activity_expired", "layout", getPackageName());
            if (identifier > 0) {
                setContentView(identifier);
            }
            String currentMacRaw = new GerenciaAppRepository(this).getCurrentMac();
            final String currentMac = currentMacRaw != null ? currentMacRaw : "PLAYMAX";
            int identifier2 = getResources().getIdentifier("tvExpiredMessage", "id", getPackageName());
            if (identifier2 > 0 && (textView = (TextView) findViewById(identifier2)) != null) {
                textView.setText("Aponte a câmera do seu celular para o QR Code ao lado para renovar o código #" + currentMac + " instantaneamente pelo WhatsApp.");
            }
            int identifier3 = getResources().getIdentifier("ivQrCode", "id", getPackageName());
            if (identifier3 > 0 && (imageView = (ImageView) findViewById(identifier3)) != null) {
                new Thread(new Runnable() { // from class: com.studio.gpcpro.iptv.ui.expired.ExpiredActivity.1
                    final String captured_deviceCode = currentMac;
                    final ImageView captured_imageView = imageView;

                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            URLConnection uRLConnectionOpenConnection = new URL("https://api.qrserver.com/v1/create-qr-code/?size=250x250&data=" + URLEncoder.encode("https://wa.me/558197061943?text=Olá, gostaria de renovar meu código Play Max: " + this.captured_deviceCode, Key.STRING_CHARSET_NAME)).openConnection();
                            uRLConnectionOpenConnection.setConnectTimeout(8000);
                            uRLConnectionOpenConnection.setReadTimeout(8000);
                            final Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(uRLConnectionOpenConnection.getInputStream());
                            if (bitmapDecodeStream != null) {
                                ExpiredActivity.this.runOnUiThread(new Runnable() { // from class: com.studio.gpcpro.iptv.ui.expired.ExpiredActivity.1.1
                                    final Bitmap captured_bitmap = bitmapDecodeStream;
                                    final ImageView captured_imageView2 = captured_imageView;

                                    @Override // java.lang.Runnable
                                    public void run() {
                                        try {
                                            ImageView imageView2 = this.captured_imageView2;
                                            if (imageView2 != null) {
                                                imageView2.setImageBitmap(this.captured_bitmap);
                                            }
                                        } catch (Exception unused) {
                                        }
                                    }
                                });
                            }
                        } catch (Exception unused) {
                        }
                    }
                }).start();
            }
            int identifier4 = getResources().getIdentifier("btnRecheckAccess", "id", getPackageName());
            if (identifier4 > 0 && (button2 = (Button) findViewById(identifier4)) != null) {
                button2.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.expired.ExpiredActivity.2
                    final String captured_deviceCode = currentMac;

                    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.expired.ExpiredActivity$2$1, reason: invalid class name */
                    final class AnonymousClass1 implements Runnable {
                        final String captured_deviceCode;

                        AnonymousClass1(String str) {
                            this.captured_deviceCode = str;
                        }

                        @Override // java.lang.Runnable
                        public void run() {
                            try {
                                JSONObject jSONObject = new JSONObject();
                                jSONObject.put("mac", this.captured_deviceCode);
                                jSONObject.put("mac_address", this.captured_deviceCode);
                                jSONObject.put("device_id", this.captured_deviceCode);
                                jSONObject.put("app_name", "Play Max");
                                DeviceMetadataHelper.enrichAuthJson(ExpiredActivity.this, jSONObject);
                                byte[] bytes = jSONObject.toString().getBytes(Key.STRING_CHARSET_NAME);
                                HttpURLConnection httpURLConnection = (HttpURLConnection) new URL("https://painel.ricardtv.top/api/v2/auth").openConnection();
                                httpURLConnection.setRequestMethod("POST");
                                httpURLConnection.setDoOutput(true);
                                httpURLConnection.setConnectTimeout(8000);
                                httpURLConnection.setReadTimeout(8000);
                                httpURLConnection.setRequestProperty(HttpHeaders.CONTENT_TYPE, "application/json; charset=UTF-8");
                                httpURLConnection.setRequestProperty("device-id", this.captured_deviceCode);
                                OutputStream outputStream = httpURLConnection.getOutputStream();
                                outputStream.write(bytes);
                                outputStream.flush();
                                outputStream.close();
                                if (httpURLConnection.getResponseCode() == 200) {
                                    BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream(), Key.STRING_CHARSET_NAME));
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
                                    JSONObject jSONObject2 = new JSONObject(sb.toString());
                                    String strOptString = jSONObject2.optString(NotificationCompat.CATEGORY_STATUS);
                                    boolean zOptBoolean = jSONObject2.optBoolean("is_active", false);
                                    if (!zOptBoolean && !(zOptBoolean = jSONObject2.optBoolean("is_paid", false))) {
                                        zOptBoolean = jSONObject2.optBoolean("mac_registered", false);
                                    }
                                    boolean zOptBoolean2 = jSONObject2.optBoolean("is_expired", false);
                                    if (((jSONObject2.optBoolean("success", false) || jSONObject2.optBoolean("authenticated", false) || "success".equalsIgnoreCase(strOptString) || "true".equalsIgnoreCase(strOptString)) ? true : "active".equalsIgnoreCase(strOptString)) && !zOptBoolean2 && zOptBoolean) {
                                        ExpiredActivity expiredActivity = ExpiredActivity.this;
                                        Intent intent = new Intent(ExpiredActivity.this, (Class<?>) SplashActivity.class);
                                        intent.addFlags(268468224);
                                        expiredActivity.startActivity(intent);
                                        ExpiredActivity.this.finish();
                                        return;
                                    }
                                }
                                ExpiredActivity.this.runOnUiThread(new Runnable() { // from class: com.studio.gpcpro.iptv.ui.expired.ExpiredActivity.2.1.1
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        Toast.makeText(ExpiredActivity.this, "Plano ainda não renovado. Conclua a renovação pelo WhatsApp e tente novamente.", 1).show();
                                    }
                                });
                            } catch (Exception unused) {
                            }
                        }
                    }

                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        Toast.makeText(ExpiredActivity.this, "Verificando renovação de plano...", 0).show();
                        new Thread(new AnonymousClass1(this.captured_deviceCode)).start();
                    }
                });
            }
            int identifier5 = getResources().getIdentifier("btnLogout", "id", getPackageName());
            if (identifier5 <= 0 || (button = (Button) findViewById(identifier5)) == null) {
                return;
            }
            button.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.expired.ExpiredActivity.3

                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    try {
                        new SessionManager(ExpiredActivity.this).clearSession();
                        new ProfileManager(ExpiredActivity.this).setActiveProfileId(null);
                        Intent intent = new Intent(ExpiredActivity.this, (Class<?>) LoginActivity.class);
                        intent.addFlags(268468224);
                        ExpiredActivity.this.startActivity(intent);
                        ExpiredActivity.this.finish();
                    } catch (Exception unused) {
                    }
                }
            });
        } catch (Exception unused) {
        }
    }
}

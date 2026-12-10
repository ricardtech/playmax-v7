package com.studio.gpcpro.iptv.data;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.studio.gpcpro.iptv.model.XtreamAuthResponse;
import java.util.List;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SessionManager.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class SessionManager {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final String KEY_APP_LOGO = "app_logo";
    private static final String KEY_AUTH_RESPONSE = "auth_response";
    private static final String KEY_DEVICE_ID = "device_id";
    private static final String KEY_DNS_CACHE_JSON = "dns_cache_json";
    private static final String KEY_DNS_CACHE_SIGNATURE = "dns_cache_signature";
    private static final String KEY_DNS_ID = "dns_id";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_RESELLER_CODE = "reseller_code";
    private static final String KEY_SERVER_URL = "server_url";
    private static final String KEY_USERNAME = "username";
    private final Gson gson;
    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        SharedPreferences sharedPreferences = context.getSharedPreferences("iptv_session", 0);
        Intrinsics.checkNotNullExpressionValue(sharedPreferences, "getSharedPreferences(...)");
        this.prefs = sharedPreferences;
        this.gson = new Gson();
    }

    /* JADX INFO: compiled from: SessionManager.kt */
        public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }
    }

    public final boolean isLoggedIn() {
        return this.prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public final void setLoggedIn(boolean z) {
        this.prefs.edit().putBoolean(KEY_IS_LOGGED_IN, z).apply();
    }

    public final String getServerUrl() {
        String string = this.prefs.getString(KEY_SERVER_URL, "");
        return string == null ? "" : string;
    }

    public final void setServerUrl(String value) {
        Intrinsics.checkNotNullParameter(value, "value");
        this.prefs.edit().putString(KEY_SERVER_URL, value).apply();
    }

    public final String getUsername() {
        String string = this.prefs.getString(KEY_USERNAME, "");
        return string == null ? "" : string;
    }

    public final void setUsername(String value) {
        Intrinsics.checkNotNullParameter(value, "value");
        this.prefs.edit().putString(KEY_USERNAME, value).apply();
    }

    public final String getPassword() {
        String string = this.prefs.getString(KEY_PASSWORD, "");
        return string == null ? "" : string;
    }

    public final void setPassword(String value) {
        Intrinsics.checkNotNullParameter(value, "value");
        this.prefs.edit().putString(KEY_PASSWORD, value).apply();
    }

    public final String getResellerCode() {
        String string = this.prefs.getString(KEY_RESELLER_CODE, "");
        return string == null ? "" : string;
    }

    public final void setResellerCode(String value) {
        Intrinsics.checkNotNullParameter(value, "value");
        this.prefs.edit().putString(KEY_RESELLER_CODE, value).apply();
    }

    public final String getAppLogo() {
        String string = this.prefs.getString(KEY_APP_LOGO, "");
        return string == null ? "" : string;
    }

    public final void setAppLogo(String value) {
        Intrinsics.checkNotNullParameter(value, "value");
        this.prefs.edit().putString(KEY_APP_LOGO, value).apply();
    }

    public final String getDeviceId() {
        String string = this.prefs.getString(KEY_DEVICE_ID, "");
        return string == null ? "" : string;
    }

    public final void setDeviceId(String value) {
        Intrinsics.checkNotNullParameter(value, "value");
        this.prefs.edit().putString(KEY_DEVICE_ID, value).apply();
    }

    public final int getDnsId() {
        return this.prefs.getInt(KEY_DNS_ID, -1);
    }

    public final void setDnsId(int i) {
        this.prefs.edit().putInt(KEY_DNS_ID, i).apply();
    }

    public final void saveAuthResponse(XtreamAuthResponse response) {
        Intrinsics.checkNotNullParameter(response, "response");
        this.prefs.edit().putString(KEY_AUTH_RESPONSE, this.gson.toJson(response)).apply();
    }

    public final XtreamAuthResponse getAuthResponse() {
        String string = this.prefs.getString(KEY_AUTH_RESPONSE, null);
        if (string == null) {
            return null;
        }
        try {
            return (XtreamAuthResponse) this.gson.fromJson(string, XtreamAuthResponse.class);
        } catch (Exception unused) {
            return null;
        }
    }

    public static /* synthetic */ void saveSession$default(SessionManager sessionManager, String str, String str2, String str3, String str4, XtreamAuthResponse xtreamAuthResponse, String str5, int i, Object obj) {
        if ((i & 32) != 0) {
            str5 = "";
        }
        sessionManager.saveSession(str, str2, str3, str4, xtreamAuthResponse, str5);
    }

    public final void saveSession(String serverUrl, String username, String password, String resellerCode, XtreamAuthResponse authResponse, String appLogo) {
        Intrinsics.checkNotNullParameter(serverUrl, "serverUrl");
        Intrinsics.checkNotNullParameter(username, "username");
        Intrinsics.checkNotNullParameter(password, "password");
        Intrinsics.checkNotNullParameter(resellerCode, "resellerCode");
        Intrinsics.checkNotNullParameter(authResponse, "authResponse");
        Intrinsics.checkNotNullParameter(appLogo, "appLogo");
        setServerUrl(serverUrl);
        setUsername(username);
        setPassword(password);
        setResellerCode(resellerCode);
        setAppLogo(appLogo);
        saveAuthResponse(authResponse);
        setLoggedIn(true);
    }

    public final void saveDnsCache(String signature, List<CachedDnsServer> servers) {
        Intrinsics.checkNotNullParameter(signature, "signature");
        Intrinsics.checkNotNullParameter(servers, "servers");
        this.prefs.edit().putString(KEY_DNS_CACHE_SIGNATURE, signature).putString(KEY_DNS_CACHE_JSON, this.gson.toJson(servers)).apply();
    }

    public final List<CachedDnsServer> getDnsCache(String signature) {
        String string;
        Intrinsics.checkNotNullParameter(signature, "signature");
        String string2 = this.prefs.getString(KEY_DNS_CACHE_SIGNATURE, null);
        if (string2 != null && Intrinsics.areEqual(string2, signature) && (string = this.prefs.getString(KEY_DNS_CACHE_JSON, null)) != null) {
            try {
                List<CachedDnsServer> list = (List) this.gson.fromJson(string, new TypeToken<List<? extends CachedDnsServer>>() { // from class: com.studio.gpcpro.iptv.data.SessionManager$getDnsCache$type$1
                }.getType());
                return list == null ? CollectionsKt.emptyList() : list;
            } catch (Exception unused) {
                return CollectionsKt.emptyList();
            }
        }
        return CollectionsKt.emptyList();
    }

    public final void clearSession() {
        SharedPreferences sharedPreferences = this.prefs;
        String string = sharedPreferences.getString(KEY_DEVICE_ID, "");
        SharedPreferences.Editor editorClear = sharedPreferences.edit().clear();
        if (string != null && !string.trim().isEmpty()) {
            editorClear = editorClear.putString(KEY_DEVICE_ID, string);
        }
        editorClear.apply();
    }
}

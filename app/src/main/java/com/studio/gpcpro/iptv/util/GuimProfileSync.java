package com.studio.gpcpro.iptv.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import com.bumptech.glide.load.Key;
import com.google.common.net.HttpHeaders;
import com.google.gson.GsonBuilder;
import com.studio.gpcpro.WebPlayerApplication;
import com.studio.gpcpro.iptv.data.GuimPlaylistUrl;
import com.studio.gpcpro.iptv.data.LicenseStatus;
import com.studio.gpcpro.iptv.data.ProfileManager;
import com.studio.gpcpro.iptv.data.SessionManager;
import com.studio.gpcpro.iptv.model.UserProfile;
import com.studio.gpcpro.iptv.model.XtreamAuthResponse;
import com.studio.gpcpro.iptv.model.XtreamUserInfo;
import com.studio.gpcpro.iptv.utils.CustomDnsResolver;
import com.studio.gpcpro.iptv.utils.LivePlayerConfigHelper;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/* JADX INFO: loaded from: classes3.dex */
public final class GuimProfileSync {
    private GuimProfileSync() {
    }

    public static final XtreamAuthResponse authenticateProfileWithFallback(Context context, UserProfile userProfile) throws Exception {
        if (context == null) {
            context = WebPlayerApplication.appContext;
        }
        if (userProfile == null) {
            throw new IllegalArgumentException("Profile null");
        }
        String username = userProfile.getUsername();
        String password = userProfile.getPassword();
        String serverUrl = userProfile.getServerUrl();
        ArrayList<String> arrayList = new ArrayList();
        if (!isBlank(serverUrl)) {
            arrayList.add(serverUrl.trim());
        }
        String backupUrlForProfile = getBackupUrlForProfile(context, userProfile);
        if (!isBlank(backupUrlForProfile)) {
            String strTrim = backupUrlForProfile.trim();
            if (!arrayList.contains(strTrim)) {
                arrayList.add(strTrim);
            }
        }
        if (!isBlank(serverUrl)) {
            if (serverUrl.startsWith("https://")) {
                String strReplaceFirst = serverUrl.replaceFirst("https://", "http://");
                if (!arrayList.contains(strReplaceFirst)) {
                    arrayList.add(strReplaceFirst);
                }
            } else if (serverUrl.startsWith("http://")) {
                String strReplaceFirst2 = serverUrl.replaceFirst("http://", "https://");
                if (!arrayList.contains(strReplaceFirst2)) {
                    arrayList.add(strReplaceFirst2);
                }
            }
        }
        XtreamAuthResponse xtreamAuthResponse = null;
        Exception e = null;
        for (String str : arrayList) {
            try {
                XtreamAuthResponse xtreamAuthResponseFetchXtreamAuthSync = fetchXtreamAuthSync(str, username, password);
                if (xtreamAuthResponseFetchXtreamAuthSync != null) {
                    xtreamAuthResponse = xtreamAuthResponseFetchXtreamAuthSync;
                    XtreamUserInfo userInfo = xtreamAuthResponseFetchXtreamAuthSync.getUserInfo();
                    if (userInfo != null && "Active".equalsIgnoreCase(userInfo.getStatus())) {
                        saveResolvedUrl(context, username, serverUrl, str);
                        return xtreamAuthResponseFetchXtreamAuthSync;
                    }
                } else {
                    continue;
                }
            } catch (Exception e2) {
                e = e2;
            }
        }
        if (xtreamAuthResponse != null) {
            return xtreamAuthResponse;
        }
        if (e != null) {
            throw e;
        }
        throw new IOException("All profile URLs failed");
    }

    private static final String baseUrl(String str) {
        try {
            Uri uri = Uri.parse(str);
            String scheme = uri.getScheme();
            if (isBlank(scheme)) {
                scheme = "http";
            }
            String host = uri.getHost();
            if (isBlank(host)) {
                return "";
            }
            StringBuilder sb = new StringBuilder();
            sb.append(scheme);
            sb.append("://");
            sb.append(host);
            int port = uri.getPort();
            if (port > 0) {
                sb.append(":");
                sb.append(port);
            }
            return sb.toString();
        } catch (Throwable unused) {
            return "";
        }
    }

    private static XtreamAuthResponse fetchXtreamAuthSync(String str, String str2, String str3) throws Exception {
        if (!str.endsWith("/")) {
            str = str + "/";
        }
        String str4 = str + "player_api.php?username=" + URLEncoder.encode(str2, Key.STRING_CHARSET_NAME) + "&password=" + URLEncoder.encode(str3, Key.STRING_CHARSET_NAME);
        OkHttpClient.Builder builder = new OkHttpClient.Builder();
        TimeUnit timeUnit = TimeUnit.SECONDS;
        Response responseExecute = CustomDnsResolver.applyDnsToOkHttp(builder.connectTimeout(12L, timeUnit).readTimeout(12L, timeUnit).followRedirects(true)).build().newCall(new Request.Builder().url(str4).header(HttpHeaders.USER_AGENT, LivePlayerConfigHelper.getUserAgent()).header(HttpHeaders.ACCEPT, "application/json").build()).execute();
        try {
            if (!responseExecute.isSuccessful()) {
                throw new IOException("HTTP " + responseExecute.code());
            }
            ResponseBody responseBodyBody = responseExecute.body();
            if (responseBodyBody == null) {
                throw new IOException("Empty auth response");
            }
            String bodyStr = responseBodyBody.string();
            try {
                XtreamAuthResponse xtreamAuthResponse = (XtreamAuthResponse) new GsonBuilder().setLenient().create().fromJson(bodyStr, XtreamAuthResponse.class);
                responseExecute.close();
                return xtreamAuthResponse;
            } catch (Exception jsonEx) {
                String preview = bodyStr != null && bodyStr.length() > 160 ? bodyStr.substring(0, 160) : String.valueOf(bodyStr);
                throw new IOException("Invalid auth JSON from " + str + " (len=" + (bodyStr != null ? bodyStr.length() : 0) + "): " + preview, jsonEx);
            }
        } catch (Throwable th) {
            responseExecute.close();
            throw th;
        }
    }

    private static String profileKey(String username, String serverUrl) {
        String u = username != null ? username.trim() : "";
        String s = baseUrl(serverUrl);
        return isBlank(s) ? u : (u + "|" + s);
    }

    public static final String getBackupUrlForProfile(Context context, UserProfile userProfile) {
        if (context != null && userProfile != null) {
            try {
                SharedPreferences prefs = context.getSharedPreferences("webplayer_profiles", 0);
                String string = prefs.getString("backup_url_" + profileKey(userProfile.getUsername(), userProfile.getServerUrl()), "");
                if (!isBlank(string)) {
                    return string;
                }
            } catch (Throwable unused) {
            }
        }
        return "";
    }

    public static final String getResolvedServerUrl(Context context, UserProfile userProfile) {
        if (userProfile == null) {
            return "";
        }
        String serverUrl = userProfile.getServerUrl();
        if (context == null) {
            context = WebPlayerApplication.appContext;
        }
        if (context != null) {
            try {
                String string = context.getSharedPreferences("webplayer_profiles", 0).getString("resolved_url_" + profileKey(userProfile.getUsername(), serverUrl), "");
                if (!isBlank(string)) {
                    return string;
                }
            } catch (Throwable unused) {
            }
        }
        return serverUrl;
    }

    private static final boolean isBlank(String str) {
        return str == null || str.trim().length() == 0;
    }

    private static final String queryParam(String str, String str2) {
        try {
            String queryParameter = Uri.parse(str).getQueryParameter(str2);
            return queryParameter == null ? "" : queryParameter;
        } catch (Throwable unused) {
            return "";
        }
    }

    private static void saveBackupUrl(Context context, String username, String serverUrl, String backupUrl) {
        if (context == null || isBlank(username)) {
            return;
        }
        try {
            SharedPreferences.Editor editorEdit = context.getSharedPreferences("webplayer_profiles", 0).edit();
            String strKey = "backup_url_" + profileKey(username, serverUrl);
            if (backupUrl == null) {
                backupUrl = "";
            }
            editorEdit.putString(strKey, backupUrl).apply();
        } catch (Throwable unused) {
        }
    }

    private static void saveResolvedUrl(Context context, String username, String serverUrl, String resolvedUrl) {
        if (context == null || isBlank(username) || isBlank(resolvedUrl)) {
            return;
        }
        try {
            context.getSharedPreferences("webplayer_profiles", 0).edit().putString("resolved_url_" + profileKey(username, serverUrl), resolvedUrl).apply();
        } catch (Throwable unused) {
        }
    }

    public static final GuimPlaylistUrl selectStartupPlaylist(Context context, LicenseStatus licenseStatus) {
        List<GuimPlaylistUrl> urls;
        String strQueryParam;
        if (context == null) {
            context = WebPlayerApplication.appContext;
        }
        if (licenseStatus == null || (urls = licenseStatus.getUrls()) == null || urls.isEmpty()) {
            return null;
        }
        String username = null;
        String activeServer = null;
        if (context != null) {
            try {
                UserProfile activeProfile = new ProfileManager(context).getActiveProfile();
                if (activeProfile != null) {
                    username = activeProfile.getUsername();
                    activeServer = baseUrl(activeProfile.getServerUrl());
                }
                if (isBlank(username)) {
                    SessionManager sm = new SessionManager(context);
                    username = sm.getUsername();
                    activeServer = baseUrl(sm.getServerUrl());
                }
            } catch (Throwable unused) {
                username = null;
                activeServer = null;
            }
        }
        GuimPlaylistUrl guimPlaylistUrl = null;
        GuimPlaylistUrl usernameFallback = null;
        for (GuimPlaylistUrl guimPlaylistUrl2 : urls) {
            if (guimPlaylistUrl2 != null) {
                String url = guimPlaylistUrl2.getUrl();
                if (isBlank(url)) {
                    continue;
                } else {
                    if (guimPlaylistUrl == null) {
                        guimPlaylistUrl = guimPlaylistUrl2;
                    }
                    if (!isBlank(username) && (strQueryParam = queryParam(url, "username")) != null && username.equalsIgnoreCase(strQueryParam)) {
                        String urlServer = baseUrl(url);
                        if (!isBlank(activeServer) && activeServer.equalsIgnoreCase(urlServer)) {
                            return guimPlaylistUrl2;
                        }
                        if (usernameFallback == null) {
                            usernameFallback = guimPlaylistUrl2;
                        }
                    }
                }
            }
        }
        return usernameFallback != null ? usernameFallback : guimPlaylistUrl;
    }

    public static final void sync(Context context, LicenseStatus licenseStatus) {
        String id;
        String string;
        int avatarIndex;
        String resellerCode;
        String authResponseJson;
        long jCurrentTimeMillis;
        String username;
        if (context == null || licenseStatus == null) {
            return;
        }
        try {
            ProfileManager profileManager = new ProfileManager(context);
            List<UserProfile> profiles = profileManager.getProfiles();
            HashMap map = new HashMap();
            if (profiles != null) {
                for (UserProfile userProfile : profiles) {
                    if (userProfile != null && (username = userProfile.getUsername()) != null) {
                        StringBuilder sb = new StringBuilder();
                        sb.append(username);
                        sb.append("|");
                        String serverUrl = userProfile.getServerUrl();
                        if (serverUrl == null) {
                            serverUrl = "";
                        }
                        sb.append(serverUrl);
                        map.put(sb.toString(), userProfile);
                    }
                }
            }
            List<GuimPlaylistUrl> urls = licenseStatus.getUrls();
            if (urls != null) {
                for (GuimPlaylistUrl guimPlaylistUrl : urls) {
                    String url = guimPlaylistUrl.getUrl();
                    if (!isBlank(url)) {
                        String strQueryParam = queryParam(url, "username");
                        String strQueryParam2 = queryParam(url, "password");
                        String strBaseUrl = baseUrl(url);
                        if (!isBlank(strQueryParam) && !isBlank(strQueryParam2) && !isBlank(strBaseUrl)) {
                            saveBackupUrl(context, strQueryParam, strBaseUrl, guimPlaylistUrl.getBackupUrl());
                            String name = guimPlaylistUrl.getName();
                            if (isBlank(name)) {
                                name = strQueryParam;
                            }
                            UserProfile userProfile2 = (UserProfile) map.remove(strQueryParam + "|" + strBaseUrl);
                            if (userProfile2 != null) {
                                string = userProfile2.getId();
                                avatarIndex = userProfile2.getAvatarIndex();
                                resellerCode = userProfile2.getResellerCode();
                                authResponseJson = userProfile2.getAuthResponseJson();
                                jCurrentTimeMillis = userProfile2.getCreatedAt();
                            } else {
                                string = UUID.randomUUID().toString();
                                avatarIndex = 0;
                                resellerCode = "";
                                authResponseJson = "";
                                jCurrentTimeMillis = System.currentTimeMillis();
                            }
                            if (resellerCode == null) {
                                resellerCode = "";
                            }
                            if (authResponseJson == null) {
                                authResponseJson = "";
                            }
                            profileManager.saveProfile(new UserProfile(string, name, avatarIndex, strQueryParam, strQueryParam2, resellerCode, strBaseUrl, authResponseJson, jCurrentTimeMillis));
                        }
                    }
                }
            }
            if (urls == null || urls.isEmpty()) {
                return;
            }
            for (UserProfile userProfile3 : (java.util.Collection<UserProfile>) map.values()) {
                if (userProfile3 != null && (id = userProfile3.getId()) != null) {
                    profileManager.deleteProfile(id);
                }
            }
        } catch (Throwable unused) {
        }
    }
}

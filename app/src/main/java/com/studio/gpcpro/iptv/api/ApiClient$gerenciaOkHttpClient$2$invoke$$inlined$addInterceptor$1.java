package com.studio.gpcpro.iptv.api;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.common.net.HttpHeaders;
import com.studio.gpcpro.iptv.utils.DnsFallbackManager;
import com.studio.gpcpro.iptv.utils.LivePlayerConfigHelper;
import com.studio.gpcpro.telemetry.AptabaseClient;
import java.io.IOException;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/* JADX INFO: renamed from: com.studio.gpcpro.iptv.api.ApiClient$gerenciaOkHttpClient$2$invoke$$inlined$-addInterceptor$1, reason: invalid class name */
/* JADX INFO: compiled from: OkHttpClient.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class ApiClient$gerenciaOkHttpClient$2$invoke$$inlined$addInterceptor$1 implements Interceptor {
    @Override // okhttp3.Interceptor
    public final Response intercept(Interceptor.Chain chain) throws IOException {
        Response responseProceed;
        int iCode;
        String failoverUrl;
        Intrinsics.checkNotNullParameter(chain, "chain");
        Request requestBuild = chain.request().newBuilder().header(HttpHeaders.USER_AGENT, LivePlayerConfigHelper.getUserAgent()).header(HttpHeaders.CONNECTION, HttpHeaders.KEEP_ALIVE).build();
        try {
            responseProceed = chain.proceed(requestBuild);
            iCode = responseProceed.code();
            if (iCode >= 500 && (failoverUrl = DnsFallbackManager.getFailoverUrl(requestBuild.url().toString())) != null) {
                responseProceed.close();
                requestBuild = requestBuild.newBuilder().url(failoverUrl).build();
                responseProceed = chain.proceed(requestBuild);
                iCode = responseProceed.code();
            }
        } catch (IOException e) {
            String failoverUrl2 = DnsFallbackManager.getFailoverUrl(requestBuild.url().toString());
            if (failoverUrl2 == null) {
                throw e;
            }
            requestBuild = requestBuild.newBuilder().url(failoverUrl2).build();
            responseProceed = chain.proceed(requestBuild);
            iCode = responseProceed.code();
        }
        if (iCode == 409) {
            try {
                responseProceed.close();
                Thread.sleep(500L);
            } catch (Throwable unused) {
            }
            responseProceed = chain.proceed(requestBuild);
            iCode = responseProceed.code();
        }
        String url = requestBuild.url().toString();
        if (iCode == 403 && (url.contains("player_api.php") || url.contains("get.php"))) {
            try {
                String peek = responseProceed.peekBody(1024L).string();
                AptabaseClient.trackCdnProxyBlock(url, peek);
            } catch (Throwable ignored) {
            }
            return responseProceed;
        }
        if (iCode != 409 && iCode != 404) {
            return responseProceed;
        }
        if (!url.contains("player_api.php") && !url.contains("get.php")) {
            return responseProceed;
        }
        try {
            responseProceed.close();
            return new Response.Builder().request(requestBuild).protocol(Protocol.HTTP_1_1).code(200).message("OK (Safe Fallback)").body(ResponseBody.create(MediaType.parse("application/json; charset=utf-8"), HttpUrl.PATH_SEGMENT_ENCODE_SET_URI)).build();
        } catch (Throwable th) {
            return responseProceed;
        }
    }
}

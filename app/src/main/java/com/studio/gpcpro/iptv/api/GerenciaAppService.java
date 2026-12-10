package com.studio.gpcpro.iptv.api;

import androidx.constraintlayout.widget.ConstraintLayout;
import kotlin.Metadata;
import kotlin.coroutines.Continuation;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Response;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;

/* JADX INFO: compiled from: GerenciaAppService.kt */
/* JADX INFO: loaded from: classes3.dex */
public interface GerenciaAppService {
    @POST("api/v2/auth")
    Object checkLicense(@Header("device-id") String str, @Body RequestBody requestBody, Continuation<? super Response<ResponseBody>> continuation);

    @GET("api/allads.php")
    Object getAllAdsByMacDeviceId(@Header("device-id") String str, Continuation<? super Response<ResponseBody>> continuation);

    @GET("api/allads.php")
    Object getAllAdsLegacy(@Header("device-id") String str, @Header("mac-address") String str2, Continuation<? super Response<ResponseBody>> continuation);

    @GET("api/bg.php")
    Object getBackground(@Header("device-id") String str, Continuation<? super ResponseBody> continuation);

    @POST("api/v5/getdns_list")
    Object getDnsList(@Header("device-id") String str, @Body RequestBody requestBody, Continuation<? super ResponseBody> continuation);

    @GET("api/logo.php")
    Object getLogo(@Header("device-id") String str, Continuation<? super ResponseBody> continuation);

    @POST("api/v5/register.php")
    Object registerDevice(@Header("device-id") String str, @Body RequestBody requestBody, Continuation<? super ResponseBody> continuation);
}

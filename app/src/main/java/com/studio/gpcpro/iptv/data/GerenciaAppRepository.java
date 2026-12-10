package com.studio.gpcpro.iptv.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.provider.Settings;
import android.util.Base64;
import android.util.Log;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.NotificationCompat;
import androidx.media3.exoplayer.analytics.AnalyticsListener;
import androidx.media3.extractor.metadata.icy.IcyHeaders;
import com.studio.gpcpro.iptv.api.ApiClient;
import com.studio.gpcpro.iptv.api.GerenciaAppService;
import com.studio.gpcpro.iptv.api.MacEncoder;
import com.studio.gpcpro.iptv.utils.DeviceMetadataHelper;
import java.net.NetworkInterface;
import java.net.URI;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import kotlin.Metadata;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.Boxing;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;
import kotlin.text.Charsets;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import retrofit2.Response;

/* JADX INFO: compiled from: GerenciaAppRepository.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class GerenciaAppRepository {
    public static final int APP_ID = 11;
    public static final String APP_KEY_DEV = "69865c6619886";
    public static final String APP_VERSION = "5.0";
    private static final List<String> PREFERRED_INTERFACE_NAMES;
    private static final TimeZone TZ_SAO_PAULO;
    private final Context context;
    private final GerenciaAppService service;

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.data.GerenciaAppRepository$checkLicense$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: GerenciaAppRepository.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    @DebugMetadata(c = "com.studio.gpcpro.iptv.data.GerenciaAppRepository", f = "GerenciaAppRepository.kt", i = {0, 0}, l = {173}, m = "checkLicense", n = {"this", "macAddress"}, s = {"L$0", "L$1"})
    final class C00651 extends ContinuationImpl {
        Object L$0;
        Object L$1;
        int label;
        /* synthetic */ Object result;

        C00651(Continuation<? super C00651> continuation) {
            super((Continuation) continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Integer.MIN_VALUE;
            return GerenciaAppRepository.this.checkLicense(null, null, this);
        }
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.data.GerenciaAppRepository$getBackgroundBytes$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: GerenciaAppRepository.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    @DebugMetadata(c = "com.studio.gpcpro.iptv.data.GerenciaAppRepository", f = "GerenciaAppRepository.kt", i = {}, l = {268}, m = "getBackgroundBytes", n = {}, s = {})
    final class C00661 extends ContinuationImpl {
        int label;
        /* synthetic */ Object result;

        C00661(Continuation<? super C00661> continuation) {
            super((Continuation) continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Integer.MIN_VALUE;
            return GerenciaAppRepository.this.getBackgroundBytes(null, this);
        }
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.data.GerenciaAppRepository$getBannerUrls$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: GerenciaAppRepository.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    @DebugMetadata(c = "com.studio.gpcpro.iptv.data.GerenciaAppRepository", f = "GerenciaAppRepository.kt", i = {0, 0, 0, 1, 1}, l = {358, 366}, m = "getBannerUrls", n = {"this", "deviceIdShort", "mac", "this", "primary"}, s = {"L$0", "L$1", "L$2", "L$0", "L$1"})
    final class C00671 extends ContinuationImpl {
        Object L$0;
        Object L$1;
        Object L$2;
        int label;
        /* synthetic */ Object result;

        C00671(Continuation<? super C00671> continuation) {
            super((Continuation) continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Integer.MIN_VALUE;
            return GerenciaAppRepository.this.getBannerUrls(null, this);
        }
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.data.GerenciaAppRepository$getDnsList$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: GerenciaAppRepository.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    @DebugMetadata(c = "com.studio.gpcpro.iptv.data.GerenciaAppRepository", f = "GerenciaAppRepository.kt", i = {0}, l = {91}, m = "getDnsList", n = {"this"}, s = {"L$0"})
    final class C00681 extends ContinuationImpl {
        Object L$0;
        int label;
        /* synthetic */ Object result;

        C00681(Continuation<? super C00681> continuation) {
            super((Continuation) continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Integer.MIN_VALUE;
            return GerenciaAppRepository.this.getDnsList(null, null, null, null, this);
        }
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.data.GerenciaAppRepository$getLogoBytes$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: GerenciaAppRepository.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    @DebugMetadata(c = "com.studio.gpcpro.iptv.data.GerenciaAppRepository", f = "GerenciaAppRepository.kt", i = {}, l = {279}, m = "getLogoBytes", n = {}, s = {})
    final class C00691 extends ContinuationImpl {
        int label;
        /* synthetic */ Object result;

        C00691(Continuation<? super C00691> continuation) {
            super((Continuation) continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Integer.MIN_VALUE;
            return GerenciaAppRepository.this.getLogoBytes(null, this);
        }
    }

    private final String encodeMacAsAppDeviceId(String macAddress) {
        return Base64.encodeToString(macAddress.getBytes(Charsets.UTF_8), 2);
    }

    private final String normalizeMacForHeader(String macAddress) {
        return macAddress;
    }

    public final String getDeviceIdShort(String deviceId) {
        Intrinsics.checkNotNullParameter(deviceId, "deviceId");
        return deviceId;
    }

    public GerenciaAppRepository(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.context = context;
        this.service = ApiClient.INSTANCE.getGerenciaAppService();
    }

    static {
        TimeZone timeZone = TimeZone.getTimeZone("America/Sao_Paulo");
        Intrinsics.checkNotNullExpressionValue(timeZone, "getTimeZone(...)");
        TZ_SAO_PAULO = timeZone;
        PREFERRED_INTERFACE_NAMES = java.util.Arrays.asList("eth0", "wlan0", "en0", "lan0", "eth1", "wlan1");
    }

    /* JADX WARN: Code duplicated, block: B:9:0x0019 A[RETURN, SYNTHETIC] */
    private final boolean isTruthy(Object value) {
        if (value instanceof Boolean) {
            return ((Boolean) value).booleanValue();
        }
        if (value instanceof Number) {
            if (((Number) value).intValue() == 1) {
                return true;
            }
            return false;
        }
        if (value instanceof String) {
            String lowerCase = StringsKt.trim((CharSequence) value).toString().toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            if (Intrinsics.areEqual(lowerCase, "true") || Intrinsics.areEqual(lowerCase, IcyHeaders.REQUEST_HEADER_ENABLE_METADATA_VALUE) || Intrinsics.areEqual(lowerCase, "active")) {
                return true;
            }
        }
        return false;
    }

    private final boolean isExpireDatePassed(String expireDate) {
        String str = expireDate;
        if (str == null || StringsKt.isBlank(str)) {
            return false;
        }
        try {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
            simpleDateFormat.setLenient(false);
            TimeZone timeZone = TZ_SAO_PAULO;
            simpleDateFormat.setTimeZone(timeZone);
            Date date = simpleDateFormat.parse(expireDate + "T23:59:59");
            if (date == null) {
                return false;
            }
            return date.before(Calendar.getInstance(timeZone).getTime());
        } catch (Exception unused) {
            return false;
        }
    }

    public final String getAppDeviceId(String deviceIdShort) {
        Intrinsics.checkNotNullParameter(deviceIdShort, "deviceIdShort");
        byte[] bytes = deviceIdShort.getBytes(Charsets.UTF_8);
        Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
        String strEncodeToString = Base64.encodeToString(bytes, 2);
        Intrinsics.checkNotNullExpressionValue(strEncodeToString, "encodeToString(...)");
        return strEncodeToString;
    }

    private final RequestBody buildRequestBody(Map<String, ? extends Object> data) {
        try {
            String string = new JSONObject().put("data", MacEncoder.INSTANCE.encode(data)).toString();
            Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
            return RequestBody.create(string, MediaType.parse("application/json; charset=UTF-8"));
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0014  */
    public final Object getDnsList(String str, String str2, String str3, String str4, Continuation<? super List<DnsServer>> continuation) {
        C00681 c00681;
        GerenciaAppRepository gerenciaAppRepository;
        JSONObject jSONObjectDecodeResponse;
        if (continuation instanceof C00681) {
            c00681 = (C00681) continuation;
            if ((c00681.label & Integer.MIN_VALUE) != 0) {
                c00681.label -= Integer.MIN_VALUE;
            } else {
                c00681 = new C00681((Continuation) continuation);
            }
        } else {
            c00681 = new C00681((Continuation) continuation);
        }
        Object dnsList = c00681.result;
        Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i = c00681.label;
        if (i == 0) {
            ResultKt.throwOnFailure(dnsList);
            String deviceIdShort = getDeviceIdShort(str);
            RequestBody requestBodyBuildRequestBody = buildRequestBody(MapsKt.mapOf(TuplesKt.to("app_device_id", getAppDeviceId(deviceIdShort)), TuplesKt.to("app_key_dev", APP_KEY_DEV), TuplesKt.to("codRevenda", str2), TuplesKt.to("app_id", Boxing.boxInt(11)), TuplesKt.to("username", str3), TuplesKt.to("password", str4)));
            GerenciaAppService gerenciaAppService = this.service;
            c00681.L$0 = this;
            c00681.label = 1;
            dnsList = gerenciaAppService.getDnsList(deviceIdShort, requestBodyBuildRequestBody, c00681);
            if (dnsList == coroutine_suspended) {
                return coroutine_suspended;
            }
            gerenciaAppRepository = this;
        } else {
            if (i != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            gerenciaAppRepository = (GerenciaAppRepository) c00681.L$0;
            ResultKt.throwOnFailure(dnsList);
        }
        try {
            JSONObject jSONObject = new JSONObject(((ResponseBody) dnsList).string());
            JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray("data");
            if (jSONArrayOptJSONArray == null) {
                String strOptString = jSONObject.optString("data", "");
                Intrinsics.checkNotNull(strOptString);
                if (strOptString.length() == 0 || (jSONObjectDecodeResponse = MacEncoder.INSTANCE.decodeResponse(strOptString)) == null || (jSONArrayOptJSONArray = jSONObjectDecodeResponse.optJSONArray("data")) == null) {
                    return CollectionsKt.emptyList();
                }
            }
            ArrayList arrayList = new ArrayList();
            int length = jSONArrayOptJSONArray.length();
            for (int i2 = 0; i2 < length; i2++) {
                JSONObject jSONObject2 = jSONArrayOptJSONArray.getJSONObject(i2);
                String strOptString2 = jSONObject2.optString("name", "");
                Intrinsics.checkNotNull(strOptString2);
                String strOptString3 = jSONObject2.optString("dns", "");
                Intrinsics.checkNotNull(strOptString3);
                String strExtractBaseUrl = gerenciaAppRepository.extractBaseUrl(strOptString3);
                if (strExtractBaseUrl.length() > 0) {
                    arrayList.add(new DnsServer(jSONObject2.optInt("id", -1), strExtractBaseUrl, strOptString2));
                }
            }
            return arrayList;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public final Object registerDevice(String str, String str2, String str3, String str4, int i, Continuation<? super Unit> continuation) {
        String deviceIdShort = getDeviceIdShort(str);
        Object objRegisterDevice = this.service.registerDevice(deviceIdShort, buildRequestBody(MapsKt.mapOf(TuplesKt.to("app_device_id", getAppDeviceId(deviceIdShort)), TuplesKt.to("app_key_dev", APP_KEY_DEV), TuplesKt.to("codRevenda", str2), TuplesKt.to("app_id", Boxing.boxInt(11)), TuplesKt.to("username", str3), TuplesKt.to("password", str4), TuplesKt.to("dns_id", Boxing.boxInt(i)))), (Continuation) continuation);
        return objRegisterDevice == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? objRegisterDevice : Unit.INSTANCE;
    }

    public static /* synthetic */ Object checkLicense$default(GerenciaAppRepository gerenciaAppRepository, String str, String str2, Continuation continuation, int i, Object obj) {
        if ((i & 2) != 0) {
            str2 = null;
        }
        return gerenciaAppRepository.checkLicense(str, str2, continuation);
    }

    /* JADX WARN: Code duplicated, block: B:105:0x034e  */
    /* JADX WARN: Code duplicated, block: B:108:0x0363  */
    /* JADX WARN: Code duplicated, block: B:109:0x0366  */
    /* JADX WARN: Code duplicated, block: B:78:0x02c8  */
    /* JADX WARN: Code duplicated, block: B:7:0x0018  */
    /* JADX WARN: Code duplicated, block: B:81:0x02e0  */
    /* JADX WARN: Code duplicated, block: B:82:0x02e3  */
    /* JADX WARN: Code duplicated, block: B:93:0x0307  */
    /* JADX WARN: Code duplicated, block: B:95:0x0319  */
    /* JADX WARN: Code duplicated, block: B:96:0x031c  */
    /* JADX WARN: Code duplicated, block: B:98:0x0320  */
    /* JADX WARN: Code duplicated, block: B:99:0x0323  */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r4v18 */
    /* JADX WARN: Type inference failed for: r4v19, types: [boolean, int] */
    /* JADX WARN: Type inference failed for: r4v25 */
    public final Object checkLicense(String str, String str2, Continuation<? super LicenseStatus> continuation) {
        C00651 c00651;
        String str3;
        GerenciaAppRepository gerenciaAppRepository;
        JSONObject jSONObjectDecodeResponse;
        int r4 = 0;
        boolean z;
        boolean z2;
        boolean z3 = true;
        String strOptString;
        String strOptString2;
        String str4;
        JSONObject jSONObjectOptJSONObject;
        String strOptString3;
        String str5;
        String str6;
        boolean z4;
        String strOptString4;
        String str7;
        String strOptString5;
        if (continuation instanceof C00651) {
            c00651 = (C00651) continuation;
            if ((c00651.label & Integer.MIN_VALUE) != 0) {
                c00651.label -= Integer.MIN_VALUE;
            } else {
                c00651 = new C00651((Continuation) continuation);
            }
        } else {
            c00651 = new C00651((Continuation) continuation);
        }
        Object obj = c00651.result;
        Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i = c00651.label;
        if (i == 0) {
            ResultKt.throwOnFailure(obj);
            String upperCase = (str2 == null ? getCurrentMac() : str2).toUpperCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(upperCase, "toUpperCase(...)");
            String deviceIdShort = getDeviceIdShort(str);
            if (StringsKt.isBlank(deviceIdShort)) {
                deviceIdShort = normalizeMacForHeader(upperCase);
            }
            String str8 = deviceIdShort;
            String strEncodeMacAsAppDeviceId = encodeMacAsAppDeviceId(upperCase);
            String strEncode = MacEncoder.INSTANCE.encode(MapsKt.mapOf(TuplesKt.to("app_device_id", strEncodeMacAsAppDeviceId), TuplesKt.to("app_type", "tv"), TuplesKt.to("version", APP_VERSION), TuplesKt.to("is_paid", Boxing.boxBoolean(false))));
            JSONObject jSONObject = new JSONObject();
            try {
                jSONObject.put("data", strEncode);
                jSONObject.put("app_name", "Play Max");
                jSONObject.put("mac", str8);
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
            JSONObject jSONObjectPut = jSONObject;
            DeviceMetadataHelper.enrichAuthJson(this.context, jSONObjectPut);
            String string = jSONObjectPut.toString();
            Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
            RequestBody requestBodyCreate = RequestBody.create(string, MediaType.parse("application/json; charset=UTF-8"));
            Log.d("GUIM_REQUEST", "url=" + ApiClient.INSTANCE.getGERENCIA_BASE_URL() + "api/v4/guim.php headers={device-id=" + str8 + "} body=" + string);
            Log.d("GUIM_REQUEST_MAC", "headerDeviceId=" + str8 + " macRaw=" + upperCase + " appDeviceId=" + strEncodeMacAsAppDeviceId);
            GerenciaAppService gerenciaAppService = this.service;
            c00651.L$0 = this;
            c00651.L$1 = upperCase;
            c00651.label = 1;
            Object objCheckLicense = gerenciaAppService.checkLicense(str8, requestBodyCreate, c00651);
            if (objCheckLicense == coroutine_suspended) {
                return coroutine_suspended;
            }
            str3 = upperCase;
            obj = objCheckLicense;
            gerenciaAppRepository = this;
        } else {
            if (i != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            str3 = (String) c00651.L$1;
            gerenciaAppRepository = (GerenciaAppRepository) c00651.L$0;
            ResultKt.throwOnFailure(obj);
        }
        Response response = (Response) obj;
        ResponseBody responseBody = (ResponseBody) response.body();
        String strString = null;
        if (responseBody != null) {
            try {
                strString = responseBody.string();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        String str9 = "";
        if (strString == null) {
            strString = "";
        }
        Log.d("GUIM_RESPONSE", "code=" + response.code() + " success=" + response.isSuccessful() + " body=" + strString);
        if (!response.isSuccessful() || strString.length() == 0) {
            return new LicenseStatus(false, false, false, false, null, false, null, null, null, null, AnalyticsListener.EVENT_DRM_KEYS_LOADED, null);
        }
        String strOptString6;
        try {
            strOptString6 = new JSONObject(strString).optString("data", "");
        } catch (JSONException e2) {
            throw new RuntimeException(e2);
        }
        Intrinsics.checkNotNull(strOptString6);
        if (strOptString6.length() != 0 && (jSONObjectDecodeResponse = MacEncoder.INSTANCE.decodeResponse(strOptString6)) != null) {
            boolean zOptBoolean = jSONObjectDecodeResponse.optBoolean("is_google_paid", false);
            boolean zOptBoolean2 = jSONObjectDecodeResponse.optBoolean("mac_registered", false);
            JSONArray jSONArrayOptJSONArray = jSONObjectDecodeResponse.optJSONArray("urls");
            Log.d("GerenciaRepo", "checkLicense decoded paid=" + zOptBoolean + " mac_registered=" + zOptBoolean2 + " urls=" + (jSONArrayOptJSONArray != null ? jSONArrayOptJSONArray.length() : 0));
            ArrayList arrayList = new ArrayList();
            JSONArray jSONArrayOptJSONArray2 = jSONObjectDecodeResponse.optJSONArray("urls");
            if (jSONArrayOptJSONArray2 != null) {
                int i2 = 0;
                for (int length = jSONArrayOptJSONArray2.length(); i2 < length; length = length) {
                    JSONObject jSONObjectOptJSONObject2 = jSONArrayOptJSONArray2.optJSONObject(i2);
                    if (jSONObjectOptJSONObject2 != null) {
                        String strOptString7 = jSONObjectOptJSONObject2.optString("id");
                        Intrinsics.checkNotNullExpressionValue(strOptString7, "optString(...)");
                        String strOptString8 = jSONObjectOptJSONObject2.optString("name");
                        Intrinsics.checkNotNullExpressionValue(strOptString8, "optString(...)");
                        String strOptString9 = jSONObjectOptJSONObject2.optString("url");
                        Intrinsics.checkNotNullExpressionValue(strOptString9, "optString(...)");
                        String strOptString10 = jSONObjectOptJSONObject2.optString("is_protected");
                        Intrinsics.checkNotNullExpressionValue(strOptString10, "optString(...)");
                        arrayList.add(new GuimPlaylistUrl(strOptString7, strOptString8, strOptString9, strOptString10));
                    }
                    i2++;
                    str9 = str9;
                    jSONArrayOptJSONArray2 = jSONArrayOptJSONArray2;
                }
            }
            String str10 = str9;
            boolean zIsTruthy = gerenciaAppRepository.isTruthy(jSONObjectDecodeResponse.opt("is_google_paid"));
            z = zIsTruthy || gerenciaAppRepository.isTruthy(jSONObjectDecodeResponse.opt(NotificationCompat.CATEGORY_STATUS)) || gerenciaAppRepository.isTruthy(jSONObjectDecodeResponse.opt("is_paid"));
            boolean z3Final = jSONObjectDecodeResponse.optBoolean("mac_registered", false) || jSONObjectDecodeResponse.optInt("mac_registered", 0) == 1;
            strOptString = jSONObjectDecodeResponse.optString("expire_date");
            Intrinsics.checkNotNull(strOptString);
            if (StringsKt.isBlank(strOptString)) {
                strOptString = null;
            }
            boolean zIsExpireDatePassed = gerenciaAppRepository.isExpireDatePassed(strOptString);
            strOptString2 = jSONObjectDecodeResponse.optString("mac_address");
            Intrinsics.checkNotNull(strOptString2);
            str4 = !StringsKt.isBlank(strOptString2) ? strOptString2 : null;
            jSONObjectOptJSONObject = jSONObjectDecodeResponse.optJSONObject("notification");
            if (jSONObjectOptJSONObject != null) {
                strOptString5 = jSONObjectOptJSONObject.optString("content");
                if (strOptString5 != null && !StringsKt.isBlank(strOptString5)) {
                    str5 = strOptString5;
                } else {
                    strOptString3 = jSONObjectDecodeResponse.optString("notification");
                    str5 = (strOptString3 != null && !StringsKt.isBlank(strOptString3)) ? strOptString3 : null;
                }
            } else {
                strOptString3 = jSONObjectDecodeResponse.optString("notification");
                str5 = (strOptString3 != null && !StringsKt.isBlank(strOptString3)) ? strOptString3 : null;
            }
            str6 = str4 == null ? str10 : str4;
            Log.d("GUIM_MAC_COMPARE", "sent=" + str3 + " returned=" + str6 + " mac_registered=" + z3Final);
            boolean z4Final = z3Final && z && !zIsExpireDatePassed;
            strOptString4 = jSONObjectDecodeResponse.optString("device_key");
            Intrinsics.checkNotNull(strOptString4);
            str7 = !StringsKt.isBlank(strOptString4) ? strOptString4 : null;
            return new LicenseStatus(z4Final, zIsTruthy, z, z3Final, strOptString, zIsExpireDatePassed, str7, str5, str4, arrayList);
        }
        return new LicenseStatus(false, false, false, false, null, false, null, null, null, null, AnalyticsListener.EVENT_DRM_KEYS_LOADED, null);
    }

    private final String extractBaseUrl(String url) {
        String str;
        try {
            URI uri = new URI(url);
            if (uri.getPort() > 0) {
                str = ":" + uri.getPort();
            } else {
                str = "";
            }
            return uri.getScheme() + "://" + uri.getHost() + str;
        } catch (Exception unused) {
            return url;
        }
    }

    public final String getLogoUrl(String deviceIdShort) {
        Intrinsics.checkNotNullParameter(deviceIdShort, "deviceIdShort");
        return ApiClient.INSTANCE.getGERENCIA_BASE_URL() + "api/logo.php";
    }

    public final String getBackgroundUrl(String deviceIdShort) {
        Intrinsics.checkNotNullParameter(deviceIdShort, "deviceIdShort");
        return ApiClient.INSTANCE.getGERENCIA_BASE_URL() + "api/bg.php";
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0016  */
    public final Object getBackgroundBytes(String str, Continuation<? super byte[]> continuation) {
        C00661 c00661;
        if (continuation instanceof C00661) {
            c00661 = (C00661) continuation;
            if ((c00661.label & Integer.MIN_VALUE) != 0) {
                c00661.label -= Integer.MIN_VALUE;
            } else {
                c00661 = new C00661((Continuation) continuation);
            }
        } else {
            c00661 = new C00661((Continuation) continuation);
        }
        Object background = c00661.result;
        Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i = c00661.label;
        try {
            if (i == 0) {
                ResultKt.throwOnFailure(background);
                GerenciaAppService gerenciaAppService = this.service;
                c00661.label = 1;
                background = gerenciaAppService.getBackground(str, c00661);
                if (background == coroutine_suspended) {
                    return coroutine_suspended;
                }
            } else {
                if (i != 1) {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                ResultKt.throwOnFailure(background);
            }
            ResponseBody responseBody = (ResponseBody) background;
            Log.d("BGLoad", "bg.php content-type=" + responseBody.contentType() + " length=" + responseBody.contentLength());
            return responseBody.bytes();
        } catch (Exception e) {
            Log.e("BGLoad", "bg.php falhou: " + e.getMessage());
            return null;
        }
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0016  */
    public final Object getLogoBytes(String str, Continuation<? super byte[]> continuation) {
        C00691 c00691;
        if (continuation instanceof C00691) {
            c00691 = (C00691) continuation;
            if ((c00691.label & Integer.MIN_VALUE) != 0) {
                c00691.label -= Integer.MIN_VALUE;
            } else {
                c00691 = new C00691((Continuation) continuation);
            }
        } else {
            c00691 = new C00691((Continuation) continuation);
        }
        Object logo = c00691.result;
        Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i = c00691.label;
        try {
            if (i == 0) {
                ResultKt.throwOnFailure(logo);
                GerenciaAppService gerenciaAppService = this.service;
                c00691.label = 1;
                logo = gerenciaAppService.getLogo(str, c00691);
                if (logo == coroutine_suspended) {
                    return coroutine_suspended;
                }
            } else {
                if (i != 1) {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                ResultKt.throwOnFailure(logo);
            }
            ResponseBody responseBody = (ResponseBody) logo;
            Log.d("BGLoad", "logo.php content-type=" + responseBody.contentType() + " length=" + responseBody.contentLength());
            return responseBody.bytes();
        } catch (Exception e) {
            Log.e("BGLoad", "logo.php falhou: " + e.getMessage());
            return null;
        }
    }

    public final String getCurrentMac() {
        Context context = this.context;
        SharedPreferences sharedPreferences = context.getSharedPreferences("playmax_device_identity", 0);
        String string = sharedPreferences.getString("stable_mac", "");
        if (string != null) {
            String strTrim = string.trim();
            if (strTrim.length() >= 12) {
                return strTrim.toUpperCase(Locale.ROOT);
            }
        }
        String string2 = context.getSharedPreferences("iptv_session", 0).getString("device_id", "");
        if (string2 != null) {
            String strTrim2 = string2.trim();
            if (strTrim2.length() >= 12 && strTrim2.contains(":")) {
                String upperCase = strTrim2.toUpperCase(Locale.ROOT);
                sharedPreferences.edit().putString("stable_mac", upperCase).apply();
                return upperCase;
            }
        }
        String hardwareMacAddress = getHardwareMacAddress();
        if (hardwareMacAddress != null) {
            String strTrim3 = hardwareMacAddress.trim();
            if (strTrim3.length() >= 12 && strTrim3.contains(":") && !"02:00:00:00:00:00".equals(strTrim3)) {
                String upperCase2 = strTrim3.toUpperCase(Locale.ROOT);
                sharedPreferences.edit().putString("stable_mac", upperCase2).apply();
                return upperCase2;
            }
        }
        String strBuildFallbackMac = buildFallbackMac();
        if (strBuildFallbackMac == null) {
            return strBuildFallbackMac;
        }
        String strTrim4 = strBuildFallbackMac.trim();
        if (strTrim4.length() < 12) {
            return strTrim4;
        }
        String upperCase3 = strTrim4.toUpperCase(Locale.ROOT);
        sharedPreferences.edit().putString("stable_mac", upperCase3).apply();
        return upperCase3;
    }

    /* JADX WARN: Code duplicated, block: B:35:0x009a  */
    /* JADX WARN: Code duplicated, block: B:36:0x009b A[Catch: Exception -> 0x00e1, TryCatch #0 {Exception -> 0x00e1, blocks: (B:3:0x0001, B:4:0x0022, B:6:0x0028, B:8:0x0034, B:12:0x004d, B:14:0x0053, B:16:0x0059, B:19:0x0061, B:21:0x006a, B:30:0x008c, B:33:0x0094, B:36:0x009b, B:39:0x00a3, B:41:0x00ab, B:43:0x00af, B:44:0x00b2, B:46:0x00b5, B:48:0x00bc, B:49:0x00bf, B:24:0x0074, B:25:0x0078, B:27:0x007e), top: B:56:0x0001 }] */
    /* JADX WARN: Code duplicated, block: B:38:0x00a2  */
    /* JADX WARN: Code duplicated, block: B:39:0x00a3 A[Catch: Exception -> 0x00e1, TryCatch #0 {Exception -> 0x00e1, blocks: (B:3:0x0001, B:4:0x0022, B:6:0x0028, B:8:0x0034, B:12:0x004d, B:14:0x0053, B:16:0x0059, B:19:0x0061, B:21:0x006a, B:30:0x008c, B:33:0x0094, B:36:0x009b, B:39:0x00a3, B:41:0x00ab, B:43:0x00af, B:44:0x00b2, B:46:0x00b5, B:48:0x00bc, B:49:0x00bf, B:24:0x0074, B:25:0x0078, B:27:0x007e), top: B:56:0x0001 }] */
    /* JADX WARN: Code duplicated, block: B:41:0x00ab A[Catch: Exception -> 0x00e1, TryCatch #0 {Exception -> 0x00e1, blocks: (B:3:0x0001, B:4:0x0022, B:6:0x0028, B:8:0x0034, B:12:0x004d, B:14:0x0053, B:16:0x0059, B:19:0x0061, B:21:0x006a, B:30:0x008c, B:33:0x0094, B:36:0x009b, B:39:0x00a3, B:41:0x00ab, B:43:0x00af, B:44:0x00b2, B:46:0x00b5, B:48:0x00bc, B:49:0x00bf, B:24:0x0074, B:25:0x0078, B:27:0x007e), top: B:56:0x0001 }] */
    /* JADX WARN: Code duplicated, block: B:43:0x00af A[Catch: Exception -> 0x00e1, LOOP:1: B:40:0x00a9->B:43:0x00af, LOOP_END, TryCatch #0 {Exception -> 0x00e1, blocks: (B:3:0x0001, B:4:0x0022, B:6:0x0028, B:8:0x0034, B:12:0x004d, B:14:0x0053, B:16:0x0059, B:19:0x0061, B:21:0x006a, B:30:0x008c, B:33:0x0094, B:36:0x009b, B:39:0x00a3, B:41:0x00ab, B:43:0x00af, B:44:0x00b2, B:46:0x00b5, B:48:0x00bc, B:49:0x00bf, B:24:0x0074, B:25:0x0078, B:27:0x007e), top: B:56:0x0001 }] */
    /* JADX WARN: Code duplicated, block: B:46:0x00b5 A[Catch: Exception -> 0x00e1, TryCatch #0 {Exception -> 0x00e1, blocks: (B:3:0x0001, B:4:0x0022, B:6:0x0028, B:8:0x0034, B:12:0x004d, B:14:0x0053, B:16:0x0059, B:19:0x0061, B:21:0x006a, B:30:0x008c, B:33:0x0094, B:36:0x009b, B:39:0x00a3, B:41:0x00ab, B:43:0x00af, B:44:0x00b2, B:46:0x00b5, B:48:0x00bc, B:49:0x00bf, B:24:0x0074, B:25:0x0078, B:27:0x007e), top: B:56:0x0001 }] */
    /* JADX WARN: Code duplicated, block: B:48:0x00bc A[Catch: Exception -> 0x00e1, LOOP:2: B:45:0x00b3->B:48:0x00bc, LOOP_END, TryCatch #0 {Exception -> 0x00e1, blocks: (B:3:0x0001, B:4:0x0022, B:6:0x0028, B:8:0x0034, B:12:0x004d, B:14:0x0053, B:16:0x0059, B:19:0x0061, B:21:0x006a, B:30:0x008c, B:33:0x0094, B:36:0x009b, B:39:0x00a3, B:41:0x00ab, B:43:0x00af, B:44:0x00b2, B:46:0x00b5, B:48:0x00bc, B:49:0x00bf, B:24:0x0074, B:25:0x0078, B:27:0x007e), top: B:56:0x0001 }] */
    /* JADX WARN: Code duplicated, block: B:61:0x00de A[EDGE_INSN: B:61:0x00de->B:52:0x00de BREAK  A[LOOP:1: B:40:0x00a9->B:43:0x00af], SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:63:0x00dd A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:64:0x00b2 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:65:0x00dd A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:66:0x00bf A[SYNTHETIC] */
    private final String getHardwareMacAddress() {
        String lowerCase;
        String strJoinToString$default;
        byte[] hardwareAddress;
        byte[] bArrCopyOfRange;
        int length;
        int i;
        int length2;
        try {
            ArrayList list = Collections.list(NetworkInterface.getNetworkInterfaces());
            Intrinsics.checkNotNullExpressionValue(list, "list(...)");
            List<NetworkInterface> listSortedWith = CollectionsKt.sortedWith(list, new Comparator() { // from class: com.studio.gpcpro.iptv.data.GerenciaAppRepository$getHardwareMacAddress$$inlined$sortedBy$1
                /* JADX WARN: Multi-variable type inference failed */
                @Override // java.util.Comparator
                public final int compare(Object t, Object t2) {
                    List list2 = GerenciaAppRepository.PREFERRED_INTERFACE_NAMES;
                    String name = ((NetworkInterface) t).getName();
                    Intrinsics.checkNotNullExpressionValue(name, "getName(...)");
                    Locale US = Locale.US;
                    Intrinsics.checkNotNullExpressionValue(US, "US");
                    String lowerCase2 = name.toLowerCase(US);
                    Intrinsics.checkNotNullExpressionValue(lowerCase2, "toLowerCase(...)");
                    int iIndexOf = list2.indexOf(lowerCase2);
                    if (iIndexOf < 0) {
                        iIndexOf = Integer.MAX_VALUE;
                    }
                    Integer numValueOf = Integer.valueOf(iIndexOf);
                    List list3 = GerenciaAppRepository.PREFERRED_INTERFACE_NAMES;
                    String name2 = ((NetworkInterface) t2).getName();
                    Intrinsics.checkNotNullExpressionValue(name2, "getName(...)");
                    Locale US2 = Locale.US;
                    Intrinsics.checkNotNullExpressionValue(US2, "US");
                    String lowerCase3 = name2.toLowerCase(US2);
                    Intrinsics.checkNotNullExpressionValue(lowerCase3, "toLowerCase(...)");
                    int iIndexOf2 = list3.indexOf(lowerCase3);
                    return ComparisonsKt.compareValues(numValueOf, Integer.valueOf(iIndexOf2 >= 0 ? iIndexOf2 : Integer.MAX_VALUE));
                }
            });
            for (NetworkInterface networkInterface : listSortedWith) {
                String name = networkInterface.getName();
                if (name != null) {
                    Intrinsics.checkNotNull(name);
                    Locale US = Locale.US;
                    Intrinsics.checkNotNullExpressionValue(US, "US");
                    lowerCase = name.toLowerCase(US);
                    Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
                } else {
                    lowerCase = null;
                }
                if (lowerCase == null) {
                    lowerCase = "";
                }
                if (!networkInterface.isLoopback() && !networkInterface.isVirtual() && networkInterface.isUp()) {
                    List<String> list2 = PREFERRED_INTERFACE_NAMES;
                    int i2 = 0;
                    if (!(list2 instanceof Collection) || !list2.isEmpty()) {
                        Iterator it = list2.iterator();
                        while (true) {
                            if (it.hasNext()) {
                                if (String.valueOf(lowerCase).startsWith(String.valueOf(it.next()))) {
                                }
                            }
                            hardwareAddress = networkInterface.getHardwareAddress();
                            if (hardwareAddress == null) {
                                Intrinsics.checkNotNull(hardwareAddress);
                                if (hardwareAddress.length < 6) {
                                    bArrCopyOfRange = ArraysKt.copyOfRange(hardwareAddress, 0, 6);
                                    length = bArrCopyOfRange.length;
                                    i = 0;
                                    while (true) {
                                        if (i >= length) {
                                            if (bArrCopyOfRange[i] == 0) {
                                                length2 = bArrCopyOfRange.length;
                                                while (true) {
                                                    if (i2 >= length2) {
                                                        if ((bArrCopyOfRange[i2] & 255) == 255) {
                                                            strJoinToString$default = formatMacBytes(bArrCopyOfRange);
                                                            if (Intrinsics.areEqual(strJoinToString$default, "02:00:00:00:00:00")) {
                                                                break;
                                                            }
                                                        } else {
                                                            i2++;
                                                        }
                                                    }
                                                }
                                            } else {
                                                i++;
                                            }
                                        }
                                    }
                                }
                            }
                            strJoinToString$default = null;
                        }
                    }
                    if (listSortedWith.size() <= 1) {
                        hardwareAddress = networkInterface.getHardwareAddress();
                        if (hardwareAddress == null) {
                            Intrinsics.checkNotNull(hardwareAddress);
                            if (hardwareAddress.length < 6) {
                                bArrCopyOfRange = ArraysKt.copyOfRange(hardwareAddress, 0, 6);
                                length = bArrCopyOfRange.length;
                                i = 0;
                                while (true) {
                                    if (i >= length) {
                                        if (bArrCopyOfRange[i] == 0) {
                                            length2 = bArrCopyOfRange.length;
                                            while (true) {
                                                if (i2 >= length2) {
                                                    if ((bArrCopyOfRange[i2] & 255) == 255) {
                                                        strJoinToString$default = formatMacBytes(bArrCopyOfRange);
                                                        if (Intrinsics.areEqual(strJoinToString$default, "02:00:00:00:00:00")) {
                                                            strJoinToString$default = null;
                                                            break;
                                                        }
                                                    } else {
                                                        i2++;
                                                    }
                                                }
                                            }
                                        } else {
                                            i++;
                                        }
                                    }
                                }
                            }
                        }
                    }
                    strJoinToString$default = null;
                } else {
                    strJoinToString$default = null;
                }
                if (strJoinToString$default != null) {
                    return strJoinToString$default;
                }
            }
            return null;
        } catch (Exception unused) {
            return null;
        }
    }

    private final String buildFallbackMac() {
        String string = Settings.Secure.getString(this.context.getContentResolver(), "android_id");
        if (string == null) {
            string = "0000000000000000";
        }
        String packageName = this.context.getPackageName();
        Intrinsics.checkNotNullExpressionValue(packageName, "getPackageName(...)");
        return buildStableMac(string, packageName);
    }

    private final String buildStableMac(String androidId, String packageName) {
        String str = androidId + packageName;
        MessageDigest messageDigest;
        try {
            messageDigest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
        byte[] bytes = str.getBytes(Charsets.UTF_8);
        Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
        byte[] bArrDigest = messageDigest.digest(bytes);
        Intrinsics.checkNotNull(bArrDigest);
        byte[] bArrCopyOfRange = ArraysKt.copyOfRange(bArrDigest, 0, 6);
        byte b = (byte) (bArrCopyOfRange[0] & 254);
        bArrCopyOfRange[0] = b;
        bArrCopyOfRange[0] = (byte) (b | 2);
        return formatMacBytes(bArrCopyOfRange);
    }

    private static String formatMacBytes(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (int idx = 0; idx < bytes.length; idx++) {
            if (idx > 0) sb.append(":");
            sb.append(String.format("%02X", bytes[idx]));
        }
        return sb.toString();
    }

    public final String getMacHeaderDeviceId() {
        return normalizeMacForHeader(getCurrentMac());
    }

    /* JADX WARN: Code duplicated, block: B:27:0x00a8 A[PHI: r5 r6
      0x00a8: PHI (r5v4 com.studio.gpcpro.iptv.data.GerenciaAppRepository) = (r5v2 com.studio.gpcpro.iptv.data.GerenciaAppRepository), (r5v5 com.studio.gpcpro.iptv.data.GerenciaAppRepository) binds: [B:25:0x00a4, B:40:0x0115] A[DONT_GENERATE, DONT_INLINE]
      0x00a8: PHI (r6v3 java.lang.String) = (r6v1 java.lang.String), (r6v4 java.lang.String) binds: [B:25:0x00a4, B:40:0x0115] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:34:0x00e2  */
    /* JADX WARN: Code duplicated, block: B:36:0x0108  */
    /* JADX WARN: Code duplicated, block: B:38:0x0110  */
    /* JADX WARN: Code duplicated, block: B:7:0x0014  */
    /* JADX WARN: Instruction removed from duplicated block: B:34:0x00e2, please report this as an issue */
    public final Object getBannerUrls(String str, Continuation<? super List<String>> continuation) {
        C00671 c00671;
        String upperCase;
        Object allAdsByMacDeviceId;
        GerenciaAppRepository gerenciaAppRepository;
        Response response = null;
        GerenciaAppRepository gerenciaAppRepository2 = this;
        String strString = null;
        Response response2;
        if (continuation instanceof C00671) {
            c00671 = (C00671) continuation;
            if ((c00671.label & Integer.MIN_VALUE) != 0) {
                c00671.label -= Integer.MIN_VALUE;
            } else {
                c00671 = new C00671((Continuation) continuation);
            }
        } else {
            c00671 = new C00671((Continuation) continuation);
        }
        Object allAdsLegacy = c00671.result;
        Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i = c00671.label;
        String str2 = "";
        if (i != 0) {
            if (i == 1) {
                String str3 = (String) c00671.L$2;
                String str4 = (String) c00671.L$1;
                gerenciaAppRepository = (GerenciaAppRepository) c00671.L$0;
                ResultKt.throwOnFailure(allAdsLegacy);
                upperCase = str3;
                str = str4;
                allAdsByMacDeviceId = allAdsLegacy;
            } else {
                if (i != 2) {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                response = (Response) c00671.L$1;
                gerenciaAppRepository2 = (GerenciaAppRepository) c00671.L$0;
                ResultKt.throwOnFailure(allAdsLegacy);
            }
            response2 = (Response) allAdsLegacy;
            if (!response2.isSuccessful()) {
                Log.w("BannerDebug", "allads indisponível: primary=" + response.code() + " fallback=" + response2.code());
                return CollectionsKt.emptyList();
            }
            ResponseBody responseBody = (ResponseBody) response2.body();
            try {
                strString = responseBody != null ? responseBody.string() : null;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            gerenciaAppRepository = gerenciaAppRepository2;
            if (strString != null) {
                str2 = strString;
            }
            Log.d("BannerDebug", "HTML recebido (" + str2.length() + " chars): " + StringsKt.take(str2, 500));
            return gerenciaAppRepository.parseBannerImageUrls(str2);
        }
        ResultKt.throwOnFailure(allAdsLegacy);
        upperCase = getCurrentMac().toUpperCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(upperCase, "toUpperCase(...)");
        String strNormalizeMacForHeader = normalizeMacForHeader(upperCase);
        Log.d("BannerDebug", "Chamando allads.php primary device-id=" + strNormalizeMacForHeader);
        GerenciaAppService gerenciaAppService = this.service;
        c00671.L$0 = this;
        c00671.L$1 = str;
        c00671.L$2 = upperCase;
        c00671.label = 1;
        allAdsByMacDeviceId = gerenciaAppService.getAllAdsByMacDeviceId(strNormalizeMacForHeader, c00671);
        if (allAdsByMacDeviceId == coroutine_suspended) {
            return coroutine_suspended;
        }
        gerenciaAppRepository = this;
        Response response3 = (Response) allAdsByMacDeviceId;
        if (response3.isSuccessful()) {
            ResponseBody responseBody2 = (ResponseBody) response3.body();
            try {
                strString = responseBody2 != null ? responseBody2.string() : null;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            if (strString != null) {
                str2 = strString;
            }
        } else {
            Log.w("BannerDebug", "Primary allads falhou code=" + response3.code() + "; tentando fallback legado com deviceId=" + str);
            GerenciaAppService gerenciaAppService2 = gerenciaAppRepository.service;
            c00671.L$0 = gerenciaAppRepository;
            c00671.L$1 = response3;
            c00671.L$2 = null;
            c00671.label = 2;
            allAdsLegacy = gerenciaAppService2.getAllAdsLegacy(str, upperCase, c00671);
            if (allAdsLegacy == coroutine_suspended) {
                return coroutine_suspended;
            }
            response = response3;
            gerenciaAppRepository2 = gerenciaAppRepository;
            response2 = (Response) allAdsLegacy;
            if (!response2.isSuccessful()) {
                Log.w("BannerDebug", "allads indisponível: primary=" + response.code() + " fallback=" + response2.code());
                return CollectionsKt.emptyList();
            }
            ResponseBody responseBody3 = (ResponseBody) response2.body();
            try {
                strString = responseBody3 != null ? responseBody3.string() : null;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            gerenciaAppRepository = gerenciaAppRepository2;
            if (strString != null) {
                str2 = strString;
            }
        }
        Log.d("BannerDebug", "HTML recebido (" + str2.length() + " chars): " + StringsKt.take(str2, 500));
        return gerenciaAppRepository.parseBannerImageUrls(str2);
    }

    private final List<String> parseBannerImageUrls(String html) {
        ArrayList arrayList = new ArrayList();
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("<img[^>]+src=[\"']([^\"']+)[\"']", java.util.regex.Pattern.CASE_INSENSITIVE).matcher(html);
        while (matcher.find()) {
            String str = matcher.group(1);
            if (str == null) continue;
            Log.d("BannerDebug", "Img encontrada: " + str);
            if (str.startsWith("/")) {
                str = ApiClient.INSTANCE.getGERENCIA_BASE_URL() + str.substring(1);
            }
            arrayList.add(str);
        }
        Log.d("BannerDebug", "Total URLs extraídas: " + arrayList.size());
        return arrayList;
    }
}

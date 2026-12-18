package com.studio.gpcpro.iptv.api;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.TypeAdapter;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import com.studio.gpcpro.BuildConfig;
import com.studio.gpcpro.iptv.model.SeriesEpisodeInfo;
import com.studio.gpcpro.iptv.model.SeriesInfo;
import com.studio.gpcpro.iptv.model.SeriesInfoData;
import com.studio.gpcpro.iptv.model.SeriesSeasonInfo;
import com.studio.gpcpro.iptv.utils.CustomDnsResolver;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Metadata;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/* JADX INFO: compiled from: ApiClient.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class ApiClient {

    /* JADX INFO: renamed from: GERENCIA_BASE_URL$delegate, reason: from kotlin metadata */
    private static final Lazy GERENCIA_BASE_URL;
    public static final ApiClient INSTANCE = new ApiClient();
    public static final String USER_AGENT = BuildConfig.IS_TV ? "PlayMax-SmartTV" : "PlayMax-Mobile";

    /* JADX INFO: renamed from: gerenciaAppService$delegate, reason: from kotlin metadata */
    private static final Lazy gerenciaAppService;

    /* JADX INFO: renamed from: gerenciaOkHttpClient$delegate, reason: from kotlin metadata */
    private static final Lazy gerenciaOkHttpClient;
    private static final TypeAdapter<Double> lenientDoubleAdapter;

    /* JADX INFO: renamed from: lenientGson$delegate, reason: from kotlin metadata */
    private static final Lazy lenientGson;
    private static final TypeAdapter<Integer> lenientIntAdapter;
    private static final TypeAdapter<Long> lenientLongAdapter;
    private static final TypeAdapter<List<String>> lenientStringListAdapter;

    /* JADX INFO: renamed from: okHttpClient$delegate, reason: from kotlin metadata */
    private static final Lazy okHttpClient;
    private static final JsonDeserializer<SeriesInfo> seriesInfoDeserializer;

    private ApiClient() {
    }

    /* JADX WARN: Type inference failed for: r0v14, types: [com.studio.gpcpro.iptv.api.ApiClient$lenientIntAdapter$1] */
    /* JADX WARN: Type inference failed for: r0v15, types: [com.studio.gpcpro.iptv.api.ApiClient$lenientDoubleAdapter$1] */
    /* JADX WARN: Type inference failed for: r0v16, types: [com.studio.gpcpro.iptv.api.ApiClient$lenientLongAdapter$1] */
    /* JADX WARN: Type inference failed for: r0v17, types: [com.studio.gpcpro.iptv.api.ApiClient$lenientStringListAdapter$1] */
    static {
        StudioLib.INSTANCE.checkIntegrity();
        GERENCIA_BASE_URL = LazyKt.lazy(new Function0<String>() { // from class: com.studio.gpcpro.iptv.api.ApiClient$GERENCIA_BASE_URL$2
            @Override // kotlin.jvm.functions.Function0
            public final String invoke() {
                return StudioLib.INSTANCE.getBaseUrl();
            }
        });
        okHttpClient = LazyKt.lazy(new Function0<OkHttpClient>() { // from class: com.studio.gpcpro.iptv.api.ApiClient$okHttpClient$2
            /* JADX WARN: Multi-variable type inference failed */
            @Override // kotlin.jvm.functions.Function0
            public final OkHttpClient invoke() {
                HttpLoggingInterceptor httpLoggingInterceptor = new HttpLoggingInterceptor();
                httpLoggingInterceptor.level(HttpLoggingInterceptor.Level.BASIC);
                return CustomDnsResolver.applyDnsToOkHttp(new OkHttpClient.Builder().addInterceptor(httpLoggingInterceptor).connectTimeout(15L, TimeUnit.SECONDS).readTimeout(30L, TimeUnit.SECONDS).writeTimeout(15L, TimeUnit.SECONDS)).addInterceptor(new ApiClient$gerenciaOkHttpClient$2$invoke$$inlined$addInterceptor$1()).build();
            }
        });
        gerenciaOkHttpClient = LazyKt.lazy(new Function0<OkHttpClient>() { // from class: com.studio.gpcpro.iptv.api.ApiClient$gerenciaOkHttpClient$2
            /* JADX WARN: Multi-variable type inference failed */
            @Override // kotlin.jvm.functions.Function0
            public final OkHttpClient invoke() {
                OkHttpClient.Builder builderAddInterceptor = new OkHttpClient.Builder().addInterceptor(new ApiClient$gerenciaOkHttpClient$2$invoke$$inlined$addInterceptor$1());
                HttpLoggingInterceptor httpLoggingInterceptor = new HttpLoggingInterceptor();
                httpLoggingInterceptor.level(HttpLoggingInterceptor.Level.BASIC);
                return CustomDnsResolver.applyDnsToOkHttp(builderAddInterceptor.addInterceptor(httpLoggingInterceptor).connectTimeout(15L, TimeUnit.SECONDS).readTimeout(30L, TimeUnit.SECONDS).writeTimeout(15L, TimeUnit.SECONDS).followRedirects(true)).build();
            }
        });
        gerenciaAppService = LazyKt.lazy(new Function0<GerenciaAppService>() { // from class: com.studio.gpcpro.iptv.api.ApiClient$gerenciaAppService$2
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // kotlin.jvm.functions.Function0
            public final GerenciaAppService invoke() {
                return (GerenciaAppService) new Retrofit.Builder().baseUrl(ApiClient.INSTANCE.getGERENCIA_BASE_URL()).client(ApiClient.INSTANCE.getGerenciaOkHttpClient()).addConverterFactory(GsonConverterFactory.create()).build().create(GerenciaAppService.class);
            }
        });
        lenientIntAdapter = new TypeAdapter<Integer>() { // from class: com.studio.gpcpro.iptv.api.ApiClient$lenientIntAdapter$1

            /* JADX INFO: compiled from: ApiClient.kt */
            @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
            public /* synthetic */ class WhenMappings {
                public static final /* synthetic */ int[] $EnumSwitchMapping$0;

                static {
                    int[] iArr = new int[JsonToken.values().length];
                    try {
                        iArr[JsonToken.NULL.ordinal()] = 1;
                    } catch (NoSuchFieldError unused) {
                    }
                    try {
                        iArr[JsonToken.STRING.ordinal()] = 2;
                    } catch (NoSuchFieldError unused2) {
                    }
                    try {
                        iArr[JsonToken.NUMBER.ordinal()] = 3;
                    } catch (NoSuchFieldError unused3) {
                    }
                    try {
                        iArr[JsonToken.BOOLEAN.ordinal()] = 4;
                    } catch (NoSuchFieldError unused4) {
                    }
                    $EnumSwitchMapping$0 = iArr;
                }
            }

            @Override // com.google.gson.TypeAdapter
            public void write(JsonWriter out, Integer value) throws IOException {
                Intrinsics.checkNotNullParameter(out, "out");
                if (value == null) {
                    out.nullValue();
                } else {
                    out.value(value);
                }
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // com.google.gson.TypeAdapter
            /* JADX INFO: renamed from: read */
            public Integer read(JsonReader in) throws IOException {
                Intrinsics.checkNotNullParameter(in, "in");
                JsonToken jsonTokenPeek = in.peek();
                int i = jsonTokenPeek == null ? -1 : WhenMappings.$EnumSwitchMapping$0[jsonTokenPeek.ordinal()];
                if (i == 1) {
                    in.nextNull();
                    return null;
                }
                if (i != 2 && i != 3) {
                    if (i == 4) {
                        in.nextBoolean();
                        return null;
                    }
                    in.skipValue();
                    return null;
                }
                String strNextString = in.nextString();
                Intrinsics.checkNotNull(strNextString);
                Integer intOrNull = StringsKt.toIntOrNull(strNextString);
                if (intOrNull != null) {
                    return intOrNull;
                }
                Double doubleOrNull = StringsKt.toDoubleOrNull(strNextString);
                if (doubleOrNull != null) {
                    return Integer.valueOf((int) doubleOrNull.doubleValue());
                }
                return null;
            }
        };
        lenientDoubleAdapter = new TypeAdapter<Double>() { // from class: com.studio.gpcpro.iptv.api.ApiClient$lenientDoubleAdapter$1

            /* JADX INFO: compiled from: ApiClient.kt */
            @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
            public /* synthetic */ class WhenMappings {
                public static final /* synthetic */ int[] $EnumSwitchMapping$0;

                static {
                    int[] iArr = new int[JsonToken.values().length];
                    try {
                        iArr[JsonToken.NULL.ordinal()] = 1;
                    } catch (NoSuchFieldError unused) {
                    }
                    try {
                        iArr[JsonToken.STRING.ordinal()] = 2;
                    } catch (NoSuchFieldError unused2) {
                    }
                    try {
                        iArr[JsonToken.NUMBER.ordinal()] = 3;
                    } catch (NoSuchFieldError unused3) {
                    }
                    try {
                        iArr[JsonToken.BOOLEAN.ordinal()] = 4;
                    } catch (NoSuchFieldError unused4) {
                    }
                    $EnumSwitchMapping$0 = iArr;
                }
            }

            @Override // com.google.gson.TypeAdapter
            public void write(JsonWriter out, Double value) throws IOException {
                Intrinsics.checkNotNullParameter(out, "out");
                if (value == null) {
                    out.nullValue();
                } else {
                    out.value(value.doubleValue());
                }
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // com.google.gson.TypeAdapter
            /* JADX INFO: renamed from: read */
            public Double read(JsonReader in) throws IOException {
                Intrinsics.checkNotNullParameter(in, "in");
                JsonToken jsonTokenPeek = in.peek();
                int i = jsonTokenPeek == null ? -1 : WhenMappings.$EnumSwitchMapping$0[jsonTokenPeek.ordinal()];
                if (i == 1) {
                    in.nextNull();
                    return null;
                }
                if (i == 2 || i == 3) {
                    String strNextString = in.nextString();
                    Intrinsics.checkNotNullExpressionValue(strNextString, "nextString(...)");
                    return StringsKt.toDoubleOrNull(strNextString);
                }
                if (i == 4) {
                    in.nextBoolean();
                    return null;
                }
                in.skipValue();
                return null;
            }
        };
        lenientLongAdapter = new TypeAdapter<Long>() { // from class: com.studio.gpcpro.iptv.api.ApiClient$lenientLongAdapter$1

            /* JADX INFO: compiled from: ApiClient.kt */
            @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
            public /* synthetic */ class WhenMappings {
                public static final /* synthetic */ int[] $EnumSwitchMapping$0;

                static {
                    int[] iArr = new int[JsonToken.values().length];
                    try {
                        iArr[JsonToken.NULL.ordinal()] = 1;
                    } catch (NoSuchFieldError unused) {
                    }
                    try {
                        iArr[JsonToken.STRING.ordinal()] = 2;
                    } catch (NoSuchFieldError unused2) {
                    }
                    try {
                        iArr[JsonToken.NUMBER.ordinal()] = 3;
                    } catch (NoSuchFieldError unused3) {
                    }
                    try {
                        iArr[JsonToken.BOOLEAN.ordinal()] = 4;
                    } catch (NoSuchFieldError unused4) {
                    }
                    $EnumSwitchMapping$0 = iArr;
                }
            }

            @Override // com.google.gson.TypeAdapter
            public void write(JsonWriter out, Long value) throws IOException {
                Intrinsics.checkNotNullParameter(out, "out");
                if (value == null) {
                    out.nullValue();
                } else {
                    out.value(value.longValue());
                }
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // com.google.gson.TypeAdapter
            /* JADX INFO: renamed from: read */
            public Long read(JsonReader in) throws IOException {
                Intrinsics.checkNotNullParameter(in, "in");
                JsonToken jsonTokenPeek = in.peek();
                int i = jsonTokenPeek == null ? -1 : WhenMappings.$EnumSwitchMapping$0[jsonTokenPeek.ordinal()];
                if (i == 1) {
                    in.nextNull();
                    return null;
                }
                if (i != 2 && i != 3) {
                    if (i == 4) {
                        in.nextBoolean();
                        return null;
                    }
                    in.skipValue();
                    return null;
                }
                String strNextString = in.nextString();
                Intrinsics.checkNotNull(strNextString);
                Long longOrNull = StringsKt.toLongOrNull(strNextString);
                if (longOrNull != null) {
                    return longOrNull;
                }
                Double doubleOrNull = StringsKt.toDoubleOrNull(strNextString);
                if (doubleOrNull != null) {
                    return Long.valueOf((long) doubleOrNull.doubleValue());
                }
                return null;
            }
        };
        lenientStringListAdapter = new TypeAdapter<List<String>>() { // from class: com.studio.gpcpro.iptv.api.ApiClient$lenientStringListAdapter$1
            @Override // com.google.gson.TypeAdapter
            /* JADX INFO: renamed from: read, reason: avoid collision after fix types in other method */
            public List<String> read(JsonReader jsonReader) throws IOException {
                JsonToken jsonTokenPeek = jsonReader.peek();
                if (jsonTokenPeek == JsonToken.NULL) {
                    jsonReader.nextNull();
                    return null;
                }
                if (jsonTokenPeek == JsonToken.STRING) {
                    return Arrays.asList(jsonReader.nextString());
                }
                if (jsonTokenPeek != JsonToken.BEGIN_ARRAY) {
                    jsonReader.skipValue();
                    return null;
                }
                ArrayList arrayList = new ArrayList();
                jsonReader.beginArray();
                while (jsonReader.hasNext()) {
                    if (jsonReader.peek() == JsonToken.STRING) {
                        arrayList.add(jsonReader.nextString());
                    } else {
                        jsonReader.skipValue();
                    }
                }
                jsonReader.endArray();
                return arrayList;
            }

            @Override // com.google.gson.TypeAdapter
            public void write(JsonWriter jsonWriter, List<String> list) throws IOException {
                if (list == null) {
                    jsonWriter.nullValue();
                    return;
                }
                jsonWriter.beginArray();
                Iterator<String> it = list.iterator();
                while (it.hasNext()) {
                    jsonWriter.value(it.next());
                }
                jsonWriter.endArray();
            }
        };
        seriesInfoDeserializer = new JsonDeserializer() { // from class: com.studio.gpcpro.iptv.api.ApiClient$$ExternalSyntheticLambda0
            @Override // com.google.gson.JsonDeserializer
            public final Object deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) {
                return ApiClient.seriesInfoDeserializer$lambda$3(jsonElement, type, jsonDeserializationContext);
            }
        };
        lenientGson = LazyKt.lazy(new Function0<Gson>() { // from class: com.studio.gpcpro.iptv.api.ApiClient$lenientGson$2
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // kotlin.jvm.functions.Function0
            public final Gson invoke() {
                return new GsonBuilder().registerTypeAdapter(Integer.TYPE, ApiClient.lenientIntAdapter).registerTypeAdapter(Integer.class, ApiClient.lenientIntAdapter).registerTypeAdapter(Double.TYPE, ApiClient.lenientDoubleAdapter).registerTypeAdapter(Double.class, ApiClient.lenientDoubleAdapter).registerTypeAdapter(Long.TYPE, ApiClient.lenientLongAdapter).registerTypeAdapter(Long.class, ApiClient.lenientLongAdapter).registerTypeAdapter(SeriesInfo.class, ApiClient.seriesInfoDeserializer).registerTypeAdapter(TypeToken.getParameterized(List.class, String.class).getType(), ApiClient.lenientStringListAdapter).create();
            }
        });
    }

    public final String getGERENCIA_BASE_URL() {
        return (String) GERENCIA_BASE_URL.getValue();
    }

    private final OkHttpClient getOkHttpClient() {
        return (OkHttpClient) okHttpClient.getValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final OkHttpClient getGerenciaOkHttpClient() {
        return (OkHttpClient) gerenciaOkHttpClient.getValue();
    }

    public final GerenciaAppService getGerenciaAppService() {
        Object value = gerenciaAppService.getValue();
        Intrinsics.checkNotNullExpressionValue(value, "getValue(...)");
        return (GerenciaAppService) value;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final SeriesInfo seriesInfoDeserializer$lambda$3(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) {
        JsonObject asJsonObject = jsonElement.getAsJsonObject();
        JsonElement jsonElement2 = asJsonObject.get("info");
        Map map = null;
        SeriesInfoData seriesInfoData = (jsonElement2 == null || !jsonElement2.isJsonObject()) ? null : (SeriesInfoData) jsonDeserializationContext.deserialize(jsonElement2, SeriesInfoData.class);
        JsonElement jsonElement3 = asJsonObject.get("seasons");
        List list = (jsonElement3 == null || !jsonElement3.isJsonArray()) ? null : (List) jsonDeserializationContext.deserialize(jsonElement3, new TypeToken<List<? extends SeriesSeasonInfo>>() { // from class: com.studio.gpcpro.iptv.api.ApiClient$seriesInfoDeserializer$1$seasons$1$type$1
        }.getType());
        JsonElement jsonElement4 = asJsonObject.get("episodes");
        if (jsonElement4 != null && jsonElement4.isJsonObject()) {
            map = (Map) jsonDeserializationContext.deserialize(jsonElement4, new TypeToken<Map<String, ? extends List<? extends SeriesEpisodeInfo>>>() { // from class: com.studio.gpcpro.iptv.api.ApiClient$seriesInfoDeserializer$1$episodes$1$type$1
            }.getType());
        }
        return new SeriesInfo(list, seriesInfoData, map);
    }

    private final Gson getLenientGson() {
        return (Gson) lenientGson.getValue();
    }

    public final XtreamService createXtreamService(String serverUrl) {
        Intrinsics.checkNotNullParameter(serverUrl, "serverUrl");
        if (!serverUrl.endsWith("/")) {
            serverUrl = serverUrl + "/";
        }
        Object objCreate = new Retrofit.Builder().baseUrl(serverUrl).client(getOkHttpClient()).addConverterFactory(GsonConverterFactory.create(getLenientGson())).build().create(XtreamService.class);
        Intrinsics.checkNotNullExpressionValue(objCreate, "create(...)");
        return (XtreamService) objCreate;
    }
}

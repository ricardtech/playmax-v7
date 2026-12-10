package com.studio.gpcpro.iptv.api;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.NotificationCompat;
import java.util.concurrent.TimeUnit;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Metadata;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/* JADX INFO: compiled from: TmdbClient.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class TmdbClient {
    private static final String API_KEY = "6b8e3eaa1a03ebb45642e9531d8a76d2";
    public static final String BACKDROP_SIZE = "w780";
    private static final String BASE_URL = "https://api.themoviedb.org/3/";
    private static final String IMAGE_BASE_URL = "https://image.tmdb.org/t/p/";
    public static final String POSTER_SIZE = "w342";
    public static final String PROFILE_SIZE = "w185";
    public static final TmdbClient INSTANCE = new TmdbClient();

    /* JADX INFO: renamed from: okHttpClient$delegate, reason: from kotlin metadata */
    private static final Lazy okHttpClient = LazyKt.lazy(new Function0<OkHttpClient>() { // from class: com.studio.gpcpro.iptv.api.TmdbClient$okHttpClient$2
        @Override // kotlin.jvm.functions.Function0
        public final OkHttpClient invoke() {
            return new OkHttpClient.Builder().addInterceptor(new Interceptor() { // from class: com.studio.gpcpro.iptv.api.TmdbClient$okHttpClient$2$invoke$$inlined$-addInterceptor$1
                @Override // okhttp3.Interceptor
                public final Response intercept(Interceptor.Chain chain) throws java.io.IOException {
                    Intrinsics.checkNotNullParameter(chain, "chain");
                    Request request = chain.request();
                    return chain.proceed(request.newBuilder().url(request.url().newBuilder().addQueryParameter("api_key", "6b8e3eaa1a03ebb45642e9531d8a76d2").addQueryParameter("language", "pt-BR").build()).build());
                }
            }).connectTimeout(15L, TimeUnit.SECONDS).readTimeout(15L, TimeUnit.SECONDS).build();
        }
    });

    /* JADX INFO: renamed from: service$delegate, reason: from kotlin metadata */
    private static final Lazy service = LazyKt.lazy(new Function0<TmdbService>() { // from class: com.studio.gpcpro.iptv.api.TmdbClient$service$2
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // kotlin.jvm.functions.Function0
        public final TmdbService invoke() {
            return (TmdbService) new Retrofit.Builder().baseUrl("https://api.themoviedb.org/3/").client(TmdbClient.INSTANCE.getOkHttpClient()).addConverterFactory(GsonConverterFactory.create()).build().create(TmdbService.class);
        }
    });

    private TmdbClient() {
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final OkHttpClient getOkHttpClient() {
        return (OkHttpClient) okHttpClient.getValue();
    }

    public final TmdbService getService() {
        Object value = service.getValue();
        Intrinsics.checkNotNullExpressionValue(value, "getValue(...)");
        return (TmdbService) value;
    }

    public final String getProfileUrl(String profilePath) {
        String str = profilePath;
        if (str == null || str.length() == 0) {
            return null;
        }
        return "https://image.tmdb.org/t/p/w185" + profilePath;
    }

    public final String getPosterUrl(String posterPath) {
        String str = posterPath;
        if (str == null || str.length() == 0) {
            return null;
        }
        return "https://image.tmdb.org/t/p/w342" + posterPath;
    }
}

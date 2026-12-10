package com.studio.gpcpro.iptv.api;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.studio.gpcpro.iptv.model.tmdb.TmdbMovieDetails;
import com.studio.gpcpro.iptv.model.tmdb.TmdbPersonCredits;
import com.studio.gpcpro.iptv.model.tmdb.TmdbSearchResult;
import com.studio.gpcpro.iptv.model.tmdb.TmdbTvDetails;
import kotlin.Metadata;
import kotlin.coroutines.Continuation;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

/* JADX INFO: compiled from: TmdbService.kt */
/* JADX INFO: loaded from: classes3.dex */
public interface TmdbService {
    @GET("movie/{id}")
    Object getMovieDetails(@Path("id") int i, @Query("append_to_response") String str, Continuation<? super TmdbMovieDetails> continuation);

    @GET("person/{person_id}/combined_credits")
    Object getPersonCombinedCredits(@Path("person_id") int i, Continuation<? super TmdbPersonCredits> continuation);

    @GET("tv/{id}")
    Object getTvShowDetails(@Path("id") int i, @Query("append_to_response") String str, Continuation<? super TmdbTvDetails> continuation);

    @GET("search/movie")
    Object searchMovie(@Query("query") String str, @Query("page") int i, Continuation<? super TmdbSearchResult> continuation);

    @GET("search/tv")
    Object searchTv(@Query("query") String str, @Query("page") int i, Continuation<? super TmdbSearchResult> continuation);

    /* JADX INFO: compiled from: TmdbService.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public static final class DefaultImpls {
        public static /* synthetic */ Object searchMovie$default(TmdbService tmdbService, String str, int i, Continuation continuation, int i2, Object obj) {
            if (obj != null) {
                throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: searchMovie");
            }
            if ((i2 & 2) != 0) {
                i = 1;
            }
            return tmdbService.searchMovie(str, i, continuation);
        }

        public static /* synthetic */ Object searchTv$default(TmdbService tmdbService, String str, int i, Continuation continuation, int i2, Object obj) {
            if (obj != null) {
                throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: searchTv");
            }
            if ((i2 & 2) != 0) {
                i = 1;
            }
            return tmdbService.searchTv(str, i, continuation);
        }

        public static /* synthetic */ Object getMovieDetails$default(TmdbService tmdbService, int i, String str, Continuation continuation, int i2, Object obj) {
            if (obj != null) {
                throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: getMovieDetails");
            }
            if ((i2 & 2) != 0) {
                str = "credits";
            }
            return tmdbService.getMovieDetails(i, str, continuation);
        }

        public static /* synthetic */ Object getTvShowDetails$default(TmdbService tmdbService, int i, String str, Continuation continuation, int i2, Object obj) {
            if (obj != null) {
                throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: getTvShowDetails");
            }
            if ((i2 & 2) != 0) {
                str = "credits";
            }
            return tmdbService.getTvShowDetails(i, str, continuation);
        }
    }
}

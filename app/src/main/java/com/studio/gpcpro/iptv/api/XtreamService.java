package com.studio.gpcpro.iptv.api;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.studio.gpcpro.iptv.model.Category;
import com.studio.gpcpro.iptv.model.EpgListings;
import com.studio.gpcpro.iptv.model.LiveStream;
import com.studio.gpcpro.iptv.model.SeriesInfo;
import com.studio.gpcpro.iptv.model.SeriesItem;
import com.studio.gpcpro.iptv.model.VodInfo;
import com.studio.gpcpro.iptv.model.VodStream;
import com.studio.gpcpro.iptv.model.XtreamAuthResponse;
import com.studio.gpcpro.iptv.ui.vod.EpisodeActivity;
import java.util.List;
import kotlin.Metadata;
import kotlin.coroutines.Continuation;
import retrofit2.http.GET;
import retrofit2.http.Query;

/* JADX INFO: compiled from: XtreamService.kt */
/* JADX INFO: loaded from: classes3.dex */
public interface XtreamService {
    @GET("player_api.php")
    Object authenticate(@Query("username") String str, @Query("password") String str2, Continuation<? super XtreamAuthResponse> continuation);

    @GET("player_api.php")
    Object getFullEpg(@Query("username") String str, @Query("password") String str2, @Query("action") String str3, @Query("stream_id") int i, Continuation<? super EpgListings> continuation);

    @GET("player_api.php")
    Object getLiveCategories(@Query("username") String str, @Query("password") String str2, @Query("action") String str3, Continuation<? super List<Category>> continuation);

    @GET("player_api.php")
    Object getLiveStreams(@Query("username") String str, @Query("password") String str2, @Query("action") String str3, Continuation<? super List<LiveStream>> continuation);

    @GET("player_api.php")
    Object getLiveStreamsByCategory(@Query("username") String str, @Query("password") String str2, @Query("action") String str3, @Query("category_id") String str4, Continuation<? super List<LiveStream>> continuation);

    @GET("player_api.php")
    Object getSeries(@Query("username") String str, @Query("password") String str2, @Query("action") String str3, Continuation<? super List<SeriesItem>> continuation);

    @GET("player_api.php")
    Object getSeriesByCategory(@Query("username") String str, @Query("password") String str2, @Query("action") String str3, @Query("category_id") String str4, Continuation<? super List<SeriesItem>> continuation);

    @GET("player_api.php")
    Object getSeriesCategories(@Query("username") String str, @Query("password") String str2, @Query("action") String str3, Continuation<? super List<Category>> continuation);

    @GET("player_api.php")
    Object getSeriesInfo(@Query("username") String str, @Query("password") String str2, @Query("action") String str3, @Query(EpisodeActivity.EXTRA_SERIES_ID) int i, Continuation<? super SeriesInfo> continuation);

    @GET("player_api.php")
    Object getShortEpg(@Query("username") String str, @Query("password") String str2, @Query("action") String str3, @Query("stream_id") int i, @Query("limit") int i2, Continuation<? super EpgListings> continuation);

    @GET("player_api.php")
    Object getVodCategories(@Query("username") String str, @Query("password") String str2, @Query("action") String str3, Continuation<? super List<Category>> continuation);

    @GET("player_api.php")
    Object getVodInfo(@Query("username") String str, @Query("password") String str2, @Query("action") String str3, @Query("vod_id") int i, Continuation<? super VodInfo> continuation);

    @GET("player_api.php")
    Object getVodStreams(@Query("username") String str, @Query("password") String str2, @Query("action") String str3, Continuation<? super List<VodStream>> continuation);

    @GET("player_api.php")
    Object getVodStreamsByCategory(@Query("username") String str, @Query("password") String str2, @Query("action") String str3, @Query("category_id") String str4, Continuation<? super List<VodStream>> continuation);

    /* JADX INFO: compiled from: XtreamService.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public static final class DefaultImpls {
        public static /* synthetic */ Object getLiveCategories$default(XtreamService xtreamService, String str, String str2, String str3, Continuation continuation, int i, Object obj) {
            if (obj != null) {
                throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: getLiveCategories");
            }
            if ((i & 4) != 0) {
                str3 = "get_live_categories";
            }
            return xtreamService.getLiveCategories(str, str2, str3, continuation);
        }

        public static /* synthetic */ Object getLiveStreams$default(XtreamService xtreamService, String str, String str2, String str3, Continuation continuation, int i, Object obj) {
            if (obj != null) {
                throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: getLiveStreams");
            }
            if ((i & 4) != 0) {
                str3 = "get_live_streams";
            }
            return xtreamService.getLiveStreams(str, str2, str3, continuation);
        }

        public static /* synthetic */ Object getLiveStreamsByCategory$default(XtreamService xtreamService, String str, String str2, String str3, String str4, Continuation continuation, int i, Object obj) {
            if (obj != null) {
                throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: getLiveStreamsByCategory");
            }
            if ((i & 4) != 0) {
                str3 = "get_live_streams";
            }
            return xtreamService.getLiveStreamsByCategory(str, str2, str3, str4, continuation);
        }

        public static /* synthetic */ Object getVodCategories$default(XtreamService xtreamService, String str, String str2, String str3, Continuation continuation, int i, Object obj) {
            if (obj != null) {
                throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: getVodCategories");
            }
            if ((i & 4) != 0) {
                str3 = "get_vod_categories";
            }
            return xtreamService.getVodCategories(str, str2, str3, continuation);
        }

        public static /* synthetic */ Object getVodStreams$default(XtreamService xtreamService, String str, String str2, String str3, Continuation continuation, int i, Object obj) {
            if (obj != null) {
                throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: getVodStreams");
            }
            if ((i & 4) != 0) {
                str3 = "get_vod_streams";
            }
            return xtreamService.getVodStreams(str, str2, str3, continuation);
        }

        public static /* synthetic */ Object getVodStreamsByCategory$default(XtreamService xtreamService, String str, String str2, String str3, String str4, Continuation continuation, int i, Object obj) {
            if (obj != null) {
                throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: getVodStreamsByCategory");
            }
            if ((i & 4) != 0) {
                str3 = "get_vod_streams";
            }
            return xtreamService.getVodStreamsByCategory(str, str2, str3, str4, continuation);
        }

        public static /* synthetic */ Object getSeriesCategories$default(XtreamService xtreamService, String str, String str2, String str3, Continuation continuation, int i, Object obj) {
            if (obj != null) {
                throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: getSeriesCategories");
            }
            if ((i & 4) != 0) {
                str3 = "get_series_categories";
            }
            return xtreamService.getSeriesCategories(str, str2, str3, continuation);
        }

        public static /* synthetic */ Object getSeries$default(XtreamService xtreamService, String str, String str2, String str3, Continuation continuation, int i, Object obj) {
            if (obj != null) {
                throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: getSeries");
            }
            if ((i & 4) != 0) {
                str3 = "get_series";
            }
            return xtreamService.getSeries(str, str2, str3, continuation);
        }

        public static /* synthetic */ Object getSeriesByCategory$default(XtreamService xtreamService, String str, String str2, String str3, String str4, Continuation continuation, int i, Object obj) {
            if (obj != null) {
                throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: getSeriesByCategory");
            }
            if ((i & 4) != 0) {
                str3 = "get_series";
            }
            return xtreamService.getSeriesByCategory(str, str2, str3, str4, continuation);
        }

        public static /* synthetic */ Object getVodInfo$default(XtreamService xtreamService, String str, String str2, String str3, int i, Continuation continuation, int i2, Object obj) {
            if (obj != null) {
                throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: getVodInfo");
            }
            if ((i2 & 4) != 0) {
                str3 = "get_vod_info";
            }
            return xtreamService.getVodInfo(str, str2, str3, i, continuation);
        }

        public static /* synthetic */ Object getSeriesInfo$default(XtreamService xtreamService, String str, String str2, String str3, int i, Continuation continuation, int i2, Object obj) {
            if (obj != null) {
                throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: getSeriesInfo");
            }
            if ((i2 & 4) != 0) {
                str3 = "get_series_info";
            }
            return xtreamService.getSeriesInfo(str, str2, str3, i, continuation);
        }

        public static /* synthetic */ Object getShortEpg$default(XtreamService xtreamService, String str, String str2, String str3, int i, int i2, Continuation continuation, int i3, Object obj) {
            if (obj != null) {
                throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: getShortEpg");
            }
            if ((i3 & 4) != 0) {
                str3 = "get_short_epg";
            }
            return xtreamService.getShortEpg(str, str2, str3, i, (i3 & 16) != 0 ? 10 : i2, continuation);
        }

        public static /* synthetic */ Object getFullEpg$default(XtreamService xtreamService, String str, String str2, String str3, int i, Continuation continuation, int i2, Object obj) {
            if (obj != null) {
                throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: getFullEpg");
            }
            if ((i2 & 4) != 0) {
                str3 = "get_simple_data_table";
            }
            return xtreamService.getFullEpg(str, str2, str3, i, continuation);
        }
    }
}

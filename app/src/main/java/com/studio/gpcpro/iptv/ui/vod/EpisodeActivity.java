package com.studio.gpcpro.iptv.ui.vod;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.ActionBar;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.NotificationCompat;
import androidx.exifinterface.media.ExifInterface;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.LifecycleOwnerKt;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestBuilder;
import com.studio.gpcpro.R;
import com.studio.gpcpro.iptv.api.TmdbClient;
import com.studio.gpcpro.iptv.api.TmdbService;
import com.studio.gpcpro.iptv.data.FavoritesManager;
import com.studio.gpcpro.iptv.data.IptvRepository;
import com.studio.gpcpro.iptv.data.SessionManager;
import com.studio.gpcpro.iptv.model.SeriesEpisodeExtraInfo;
import com.studio.gpcpro.iptv.model.SeriesEpisodeInfo;
import com.studio.gpcpro.iptv.model.SeriesInfo;
import com.studio.gpcpro.iptv.model.SeriesInfoData;
import com.studio.gpcpro.iptv.model.tmdb.TmdbCastMember;
import com.studio.gpcpro.iptv.model.tmdb.TmdbCredits;
import com.studio.gpcpro.iptv.model.tmdb.TmdbPersonCredits;
import com.studio.gpcpro.iptv.model.tmdb.TmdbSearchItem;
import com.studio.gpcpro.iptv.model.tmdb.TmdbSearchResult;
import com.studio.gpcpro.iptv.model.tmdb.TmdbTvDetails;
import com.studio.gpcpro.iptv.ui.BaseActivity;
import com.studio.gpcpro.iptv.ui.vod.adapter.ActorMovieAdapter;
import com.studio.gpcpro.iptv.ui.vod.adapter.CastAdapter;
import com.studio.gpcpro.iptv.ui.vod.adapter.EpisodeDetailAdapter;
import com.studio.gpcpro.iptv.ui.vod.adapter.SeasonDetailAdapter;
import com.studio.gpcpro.iptv.ui.vod.model.VodEpisode;
import com.studio.gpcpro.iptv.utils.DetailActionHelper;
import com.studio.gpcpro.iptv.utils.WatchProgressHelper;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import kotlin.Metadata;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CoroutineScope;
import org.json.JSONArray;

/* JADX INFO: compiled from: EpisodeActivity.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class EpisodeActivity extends BaseActivity {
    public static final String EXTRA_SERIES_CAST = "series_cast";
    public static final String EXTRA_SERIES_COVER = "series_cover";
    public static final String EXTRA_SERIES_GENRE = "series_genre";
    public static final String EXTRA_SERIES_ID = "series_id";
    public static final String EXTRA_SERIES_NAME = "series_name";
    public static final String EXTRA_SERIES_PLOT = "series_plot";
    public static final String EXTRA_SERIES_RATING = "series_rating";
    private static final String TAG = "EpisodeActivity";
    private TextView btnFavorite;
    private TextView btnWatch;
    private CastAdapter castAdapter;
    private int currentSeasonIndex;
    private EpisodeDetailAdapter episodeAdapter;
    private FavoritesManager favoritesManager;
    private ActorMovieAdapter filmographyAdapter;
    private ImageView ivBackgroundPoster;
    private ImageView ivSeriesPoster;
    private LinearLayout llFilmographySection;
    private View loadingOverlay;
    private IptvRepository repository;
    private RecyclerView rvCast;
    private RecyclerView rvEpisodes;
    private RecyclerView rvFilmography;
    private RecyclerView rvSeasons;
    private SeasonDetailAdapter seasonAdapter;
    private int seriesId;
    private SeriesInfo seriesInfo;
    private SessionManager session;
    private TextView tvCastLabel;
    private TextView tvCastSectionTitle;
    private TextView tvFilmographyTitle;
    private TextView tvSeriesInfo;
    private TextView tvSeriesSynopsis;
    private TextView tvSeriesTitle;
    private String seriesName = "";
    private List<String> sortedSeasonKeys = CollectionsKt.emptyList();

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        TextView textView = this.btnWatch;
        if (textView != null) {
            WatchProgressHelper.applySeriesContinueButton(textView, this, this.seriesId);
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setupFullscreen();
        setContentView(R.layout.activity_vod_episodio);
        initViews();
        initData();
        loadSeriesInfo();
        DetailActionHelper.bind(this, this.seriesId, true);
    }

    private final void setupFullscreen() {
        ActionBar supportActionBar = getSupportActionBar();
        if (supportActionBar != null) {
            supportActionBar.hide();
        }
        getWindow().setFlags(1152, 1152);
        getWindow().getDecorView().setSystemUiVisibility(4102);
    }

    private final void initViews() {
        View viewFindViewById = findViewById(R.id.iv_background_poster);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById, "findViewById(...)");
        this.ivBackgroundPoster = (ImageView) viewFindViewById;
        View viewFindViewById2 = findViewById(R.id.iv_series_poster);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById2, "findViewById(...)");
        this.ivSeriesPoster = (ImageView) viewFindViewById2;
        View viewFindViewById3 = findViewById(R.id.tv_series_title);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById3, "findViewById(...)");
        this.tvSeriesTitle = (TextView) viewFindViewById3;
        View viewFindViewById4 = findViewById(R.id.tv_series_info);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById4, "findViewById(...)");
        this.tvSeriesInfo = (TextView) viewFindViewById4;
        View viewFindViewById5 = findViewById(R.id.tv_series_synopsis);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById5, "findViewById(...)");
        this.tvSeriesSynopsis = (TextView) viewFindViewById5;
        View viewFindViewById6 = findViewById(R.id.tv_cast_label);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById6, "findViewById(...)");
        this.tvCastLabel = (TextView) viewFindViewById6;
        View viewFindViewById7 = findViewById(R.id.btn_watch);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById7, "findViewById(...)");
        this.btnWatch = (TextView) viewFindViewById7;
        View viewFindViewById8 = findViewById(R.id.btn_favorite);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById8, "findViewById(...)");
        this.btnFavorite = (TextView) viewFindViewById8;
        View viewFindViewById9 = findViewById(R.id.rv_seasons);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById9, "findViewById(...)");
        this.rvSeasons = (RecyclerView) viewFindViewById9;
        View viewFindViewById10 = findViewById(R.id.rv_episodes);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById10, "findViewById(...)");
        this.rvEpisodes = (RecyclerView) viewFindViewById10;
        View viewFindViewById11 = findViewById(R.id.loading_overlay);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById11, "findViewById(...)");
        this.loadingOverlay = viewFindViewById11;
        EpisodeActivity episodeActivity = this;
        this.seasonAdapter = new SeasonDetailAdapter(episodeActivity, new Function1<Integer, Unit>() { // from class: com.studio.gpcpro.iptv.ui.vod.EpisodeActivity.initViews.1
            

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(Integer num) {
                invoke(num.intValue());
                return Unit.INSTANCE;
            }

            public final void invoke(int i) {
                EpisodeActivity.this.onSeasonSelected(i);
            }
        });
        RecyclerView recyclerView = this.rvSeasons;
        ActorMovieAdapter actorMovieAdapter = null;
        if (recyclerView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rvSeasons");
            recyclerView = null;
        }
        recyclerView.setLayoutManager(new LinearLayoutManager(this, 0, false) { // from class: com.studio.gpcpro.iptv.ui.vod.EpisodeActivity.initViews.2
            

            @Override // androidx.recyclerview.widget.RecyclerView.LayoutManager
            public View onInterceptFocusSearch(View focused, int direction) {
                Intrinsics.checkNotNullParameter(focused, "focused");
                int position = getPosition(focused);
                int itemCount = getItemCount() - 1;
                if (direction == 66 && position == itemCount) {
                    return focused;
                }
                return (direction == 17 && position == 0) ? focused : super.onInterceptFocusSearch(focused, direction);
            }
        });
        RecyclerView recyclerView2 = this.rvSeasons;
        if (recyclerView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rvSeasons");
            recyclerView2 = null;
        }
        SeasonDetailAdapter seasonDetailAdapter = this.seasonAdapter;
        if (seasonDetailAdapter == null) {
            Intrinsics.throwUninitializedPropertyAccessException("seasonAdapter");
            seasonDetailAdapter = null;
        }
        recyclerView2.setAdapter(seasonDetailAdapter);
        this.episodeAdapter = new EpisodeDetailAdapter(episodeActivity, new Function2<SeriesEpisodeInfo, Integer, Unit>() { // from class: com.studio.gpcpro.iptv.ui.vod.EpisodeActivity.initViews.3
            

            @Override // kotlin.jvm.functions.Function2
            public /* bridge */ /* synthetic */ Unit invoke(SeriesEpisodeInfo seriesEpisodeInfo, Integer num) {
                invoke(seriesEpisodeInfo, num.intValue());
                return Unit.INSTANCE;
            }

            public final void invoke(SeriesEpisodeInfo episode, int i) {
                Intrinsics.checkNotNullParameter(episode, "episode");
                EpisodeActivity.this.playEpisode(episode, i);
            }
        });
        RecyclerView recyclerView3 = this.rvEpisodes;
        if (recyclerView3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rvEpisodes");
            recyclerView3 = null;
        }
        recyclerView3.setLayoutManager(new LinearLayoutManager(this, 0, false) { // from class: com.studio.gpcpro.iptv.ui.vod.EpisodeActivity.initViews.4
            

            @Override // androidx.recyclerview.widget.RecyclerView.LayoutManager
            public View onInterceptFocusSearch(View focused, int direction) {
                Intrinsics.checkNotNullParameter(focused, "focused");
                int position = getPosition(focused);
                int itemCount = getItemCount() - 1;
                if (direction == 66 && position == itemCount) {
                    return focused;
                }
                return (direction == 17 && position == 0) ? focused : super.onInterceptFocusSearch(focused, direction);
            }
        });
        RecyclerView recyclerView4 = this.rvEpisodes;
        if (recyclerView4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rvEpisodes");
            recyclerView4 = null;
        }
        EpisodeDetailAdapter episodeDetailAdapter = this.episodeAdapter;
        if (episodeDetailAdapter == null) {
            Intrinsics.throwUninitializedPropertyAccessException("episodeAdapter");
            episodeDetailAdapter = null;
        }
        recyclerView4.setAdapter(episodeDetailAdapter);
        View viewFindViewById12 = findViewById(R.id.tv_cast_section_title);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById12, "findViewById(...)");
        this.tvCastSectionTitle = (TextView) viewFindViewById12;
        View viewFindViewById13 = findViewById(R.id.rv_cast);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById13, "findViewById(...)");
        this.rvCast = (RecyclerView) viewFindViewById13;
        View viewFindViewById14 = findViewById(R.id.ll_filmography_section);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById14, "findViewById(...)");
        this.llFilmographySection = (LinearLayout) viewFindViewById14;
        View viewFindViewById15 = findViewById(R.id.tv_filmography_title);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById15, "findViewById(...)");
        this.tvFilmographyTitle = (TextView) viewFindViewById15;
        View viewFindViewById16 = findViewById(R.id.rv_filmography);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById16, "findViewById(...)");
        this.rvFilmography = (RecyclerView) viewFindViewById16;
        this.castAdapter = new CastAdapter(new Function1<TmdbCastMember, Unit>() { // from class: com.studio.gpcpro.iptv.ui.vod.EpisodeActivity.initViews.5
            

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(TmdbCastMember tmdbCastMember) {
                invoke2(tmdbCastMember);
                return Unit.INSTANCE;
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2(TmdbCastMember actor) {
                Intrinsics.checkNotNullParameter(actor, "actor");
                EpisodeActivity.this.onActorClicked(actor);
            }
        });
        RecyclerView recyclerView5 = this.rvCast;
        if (recyclerView5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rvCast");
            recyclerView5 = null;
        }
        recyclerView5.setLayoutManager(new LinearLayoutManager(episodeActivity, 0, false));
        RecyclerView recyclerView6 = this.rvCast;
        if (recyclerView6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rvCast");
            recyclerView6 = null;
        }
        CastAdapter castAdapter = this.castAdapter;
        if (castAdapter == null) {
            Intrinsics.throwUninitializedPropertyAccessException("castAdapter");
            castAdapter = null;
        }
        recyclerView6.setAdapter(castAdapter);
        this.filmographyAdapter = new ActorMovieAdapter(new Function1<com.studio.gpcpro.iptv.model.tmdb.TmdbPersonCastItem, Unit>() {
            @Override
            public Unit invoke(com.studio.gpcpro.iptv.model.tmdb.TmdbPersonCastItem item) {
                com.studio.gpcpro.iptv.util.CatalogCrossSearchHelper.openCatalogMatch(EpisodeActivity.this, item);
                return Unit.INSTANCE;
            }
        });
        RecyclerView recyclerView7 = this.rvFilmography;
        if (recyclerView7 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rvFilmography");
            recyclerView7 = null;
        }
        recyclerView7.setLayoutManager(new LinearLayoutManager(episodeActivity, 0, false));
        RecyclerView recyclerView8 = this.rvFilmography;
        if (recyclerView8 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rvFilmography");
            recyclerView8 = null;
        }
        ActorMovieAdapter actorMovieAdapter2 = this.filmographyAdapter;
        if (actorMovieAdapter2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("filmographyAdapter");
        } else {
            actorMovieAdapter = actorMovieAdapter2;
        }
        recyclerView8.setAdapter(actorMovieAdapter);
    }

    private final void initData() {
        EpisodeActivity episodeActivity = this;
        this.session = new SessionManager(episodeActivity);
        SessionManager sessionManager = this.session;
        TextView textView = null;
        if (sessionManager == null) {
            Intrinsics.throwUninitializedPropertyAccessException("session");
            sessionManager = null;
        }
        this.repository = new IptvRepository(sessionManager);
        this.favoritesManager = new FavoritesManager(episodeActivity);
        this.seriesId = getIntent().getIntExtra(EXTRA_SERIES_ID, 0);
        String stringExtra = getIntent().getStringExtra(EXTRA_SERIES_NAME);
        String str = "";
        if (stringExtra == null) {
            stringExtra = "";
        }
        this.seriesName = stringExtra;
        String stringExtra2 = getIntent().getStringExtra(EXTRA_SERIES_COVER);
        String stringExtra3 = getIntent().getStringExtra(EXTRA_SERIES_PLOT);
        String stringExtra4 = getIntent().getStringExtra(EXTRA_SERIES_CAST);
        getIntent().getStringExtra(EXTRA_SERIES_GENRE);
        getIntent().getStringExtra(EXTRA_SERIES_RATING);
        TextView textView2 = this.tvSeriesTitle;
        if (textView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("tvSeriesTitle");
            textView2 = null;
        }
        textView2.setText(this.seriesName);
        TextView textView3 = this.tvSeriesInfo;
        if (textView3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("tvSeriesInfo");
            textView3 = null;
        }
        textView3.setText(getString(com.studio.gpcpro.R.string.splash_loading));
        TextView textView4 = this.tvSeriesSynopsis;
        if (textView4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("tvSeriesSynopsis");
            textView4 = null;
        }
        textView4.setText(stringExtra3 != null ? stringExtra3 : "");
        TextView textView5 = this.tvCastLabel;
        if (textView5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("tvCastLabel");
            textView5 = null;
        }
        String str2 = stringExtra4;
        if (str2 != null && str2.length() != 0) {
            str = "Elenco: " + stringExtra4;
        }
        textView5.setText(str);
        String str3 = stringExtra2;
        if (str3 != null && str3.length() != 0) {
            EpisodeActivity episodeActivity2 = this;
            RequestBuilder requestBuilderCenterCrop = Glide.with((FragmentActivity) episodeActivity2).load(stringExtra2).centerCrop();
            ImageView imageView = this.ivSeriesPoster;
            if (imageView == null) {
                Intrinsics.throwUninitializedPropertyAccessException("ivSeriesPoster");
                imageView = null;
            }
            requestBuilderCenterCrop.into(imageView);
            RequestBuilder requestBuilderCenterCrop2 = Glide.with((FragmentActivity) episodeActivity2).load(stringExtra2).centerCrop();
            ImageView imageView2 = this.ivBackgroundPoster;
            if (imageView2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("ivBackgroundPoster");
                imageView2 = null;
            }
            requestBuilderCenterCrop2.into(imageView2);
        }
        TextView textView6 = this.btnWatch;
        if (textView6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnWatch");
            textView6 = null;
        }
        textView6.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.vod.EpisodeActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                EpisodeActivity.initData$lambda$0(EpisodeActivity.this, view);
            }
        });
        TextView textView7 = this.btnFavorite;
        if (textView7 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnFavorite");
            textView7 = null;
        }
        textView7.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.vod.EpisodeActivity$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                EpisodeActivity.initData$lambda$1(EpisodeActivity.this, view);
            }
        });
        updateFavoriteButton();
        TextView textView8 = this.btnWatch;
        if (textView8 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnWatch");
            textView8 = null;
        }
        WatchProgressHelper.applySeriesContinueButton(textView8, episodeActivity, this.seriesId);
        TextView textView9 = this.btnWatch;
        if (textView9 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnWatch");
        } else {
            textView = textView9;
        }
        textView.requestFocus();
        if (this.seriesId == 0) {
            Toast.makeText(episodeActivity, "Erro: ID da série não encontrado", 0).show();
            finish();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initData$lambda$0(EpisodeActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.playFirstEpisode();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initData$lambda$1(EpisodeActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.toggleFavorite();
    }

    private final void loadSeriesInfo() {
        View view = this.loadingOverlay;
        if (view == null) {
            Intrinsics.throwUninitializedPropertyAccessException("loadingOverlay");
            view = null;
        }
        view.setVisibility(0);
        BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), kotlin.coroutines.EmptyCoroutineContext.INSTANCE, kotlinx.coroutines.CoroutineStart.DEFAULT, new C00991(null));
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.vod.EpisodeActivity$loadSeriesInfo$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: EpisodeActivity.kt */
        @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.vod.EpisodeActivity$loadSeriesInfo$1", f = "EpisodeActivity.kt", i = {}, l = {201}, m = "invokeSuspend", n = {}, s = {})
    final class C00991 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        int label;

        C00991(Continuation<? super C00991> continuation) {
            super(2, (Continuation) continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation) EpisodeActivity.this.new C00991((Continuation) continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((C00991) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            try {
                if (i == 0) {
                    ResultKt.throwOnFailure(obj);
                    IptvRepository iptvRepository = EpisodeActivity.this.repository;
                    if (iptvRepository == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("repository");
                        iptvRepository = null;
                    }
                    this.label = 1;
                    obj = iptvRepository.getSeriesInfo(EpisodeActivity.this.seriesId, this);
                    if (obj == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                } else {
                    if (i != 1) {
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    ResultKt.throwOnFailure(obj);
                }
                final SeriesInfo seriesInfo = (SeriesInfo) obj;
                EpisodeActivity.this.seriesInfo = seriesInfo;
                final EpisodeActivity episodeActivity = EpisodeActivity.this;
                episodeActivity.runOnUiThread(new Runnable() { // from class: com.studio.gpcpro.iptv.ui.vod.EpisodeActivity$loadSeriesInfo$1$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        EpisodeActivity.C00991.invokeSuspend$lambda$0(episodeActivity, seriesInfo);
                    }
                });
            } catch (Exception e) {
                Log.e(EpisodeActivity.TAG, "Erro ao carregar série: " + e.getMessage());
                final EpisodeActivity episodeActivity2 = EpisodeActivity.this;
                episodeActivity2.runOnUiThread(new Runnable() { // from class: com.studio.gpcpro.iptv.ui.vod.EpisodeActivity$loadSeriesInfo$1$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        EpisodeActivity.C00991.invokeSuspend$lambda$1(episodeActivity2);
                    }
                });
            }
            return Unit.INSTANCE;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void invokeSuspend$lambda$0(EpisodeActivity episodeActivity, SeriesInfo seriesInfo) {
            if (episodeActivity.isDestroyed()) {
                return;
            }
            episodeActivity.populateSeriesInfo(seriesInfo);
            View view = episodeActivity.loadingOverlay;
            if (view == null) {
                Intrinsics.throwUninitializedPropertyAccessException("loadingOverlay");
                view = null;
            }
            view.setVisibility(8);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void invokeSuspend$lambda$1(EpisodeActivity episodeActivity) {
            if (episodeActivity.isDestroyed()) {
                return;
            }
            View view = episodeActivity.loadingOverlay;
            TextView textView = null;
            if (view == null) {
                Intrinsics.throwUninitializedPropertyAccessException("loadingOverlay");
                view = null;
            }
            view.setVisibility(8);
            TextView textView2 = episodeActivity.tvSeriesInfo;
            if (textView2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("tvSeriesInfo");
            } else {
                textView = textView2;
            }
            textView.setText("Erro ao carregar episódios");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void populateSeriesInfo(SeriesInfo info) {
        String name;
        String text;
        String str;
        SeriesInfoData info2 = info.getInfo();
        TextView textView = null;
        SeasonDetailAdapter seasonDetailAdapter = null;
        if (info2 != null) {
            TextView textView2 = this.tvSeriesTitle;
            if (textView2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("tvSeriesTitle");
                textView2 = null;
            }
            String name2 = info2.getName();
            if (name2 == null) {
                name2 = this.seriesName;
            }
            textView2.setText(name2);
            TextView textView3 = this.tvSeriesSynopsis;
            if (textView3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("tvSeriesSynopsis");
                textView3 = null;
            }
            String plot = info2.getPlot();
            if (plot != null) {
                text = plot;
            } else {
                TextView textView4 = this.tvSeriesSynopsis;
                if (textView4 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("tvSeriesSynopsis");
                    textView4 = null;
                }
                text = String.valueOf(textView4.getText());
            }
            textView3.setText(text);
            String cast = info2.getCast();
            if (cast != null && cast.length() != 0) {
                TextView textView5 = this.tvCastLabel;
                if (textView5 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("tvCastLabel");
                    textView5 = null;
                }
                textView5.setText("Elenco: " + info2.getCast());
            }
            List<String> backdropPath = info2.getBackdropPath();
            if (backdropPath == null || (str = (String) CollectionsKt.firstOrNull((List) backdropPath)) == null || !(!Intrinsics.areEqual(str, "None"))) {
                str = null;
            }
            String str2 = str;
            if (str2 != null && str2.length() != 0) {
                RequestBuilder requestBuilderCenterCrop = Glide.with((FragmentActivity) this).load("https://image.tmdb.org/t/p/w780" + str).centerCrop();
                ImageView imageView = this.ivBackgroundPoster;
                if (imageView == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("ivBackgroundPoster");
                    imageView = null;
                }
                requestBuilderCenterCrop.into(imageView);
            }
            String cover = info2.getCover();
            String str3 = cover;
            if (str3 != null && str3.length() != 0) {
                RequestBuilder requestBuilderCenterCrop2 = Glide.with((FragmentActivity) this).load(cover).centerCrop();
                ImageView imageView2 = this.ivSeriesPoster;
                if (imageView2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("ivSeriesPoster");
                    imageView2 = null;
                }
                requestBuilderCenterCrop2.into(imageView2);
            }
        }
        Map<String, List<SeriesEpisodeInfo>> episodes = info.getEpisodes();
        if (episodes == null || episodes.isEmpty()) {
            TextView textView6 = this.tvSeriesInfo;
            if (textView6 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("tvSeriesInfo");
            } else {
                textView = textView6;
            }
            textView.setText("Nenhum episódio disponível");
            return;
        }
        List<String> listSortedWith = CollectionsKt.sortedWith(episodes.keySet(), new Comparator() { // from class: com.studio.gpcpro.iptv.ui.vod.EpisodeActivity$populateSeriesInfo$$inlined$sortedBy$1
            /* JADX WARN: Multi-variable type inference failed */
            @Override // java.util.Comparator
            public final int compare(Object t, Object t2) {
                Integer intOrNull = StringsKt.toIntOrNull((String) t);
                Integer numValueOf = Integer.valueOf(intOrNull != null ? intOrNull.intValue() : 0);
                Integer intOrNull2 = StringsKt.toIntOrNull((String) t2);
                return ComparisonsKt.compareValues(numValueOf, Integer.valueOf(intOrNull2 != null ? intOrNull2.intValue() : 0));
            }
        });
        this.sortedSeasonKeys = listSortedWith;
        List<String> list = listSortedWith;
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
        Iterator it = list.iterator();
        while (it.hasNext()) {
            arrayList.add("Temporada " + ((String) it.next()));
        }
        ArrayList arrayList2 = arrayList;
        Iterator<?> it2 = episodes.values().iterator();
        int size = 0;
        while (it2.hasNext()) {
            size += ((List) it2.next()).size();
        }
        TextView textView7 = this.tvSeriesInfo;
        if (textView7 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("tvSeriesInfo");
            textView7 = null;
        }
        textView7.setText(this.sortedSeasonKeys.size() + " temporadas • " + size + " episódios");
        SeasonDetailAdapter seasonDetailAdapter2 = this.seasonAdapter;
        if (seasonDetailAdapter2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("seasonAdapter");
        } else {
            seasonDetailAdapter = seasonDetailAdapter2;
        }
        seasonDetailAdapter.setSeasons(arrayList2);
        onSeasonSelected(0);
        if (info2 == null || (name = info2.getName()) == null) {
            name = this.seriesName;
        }
        loadCastFromTmdb(name);
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.vod.EpisodeActivity$loadCastFromTmdb$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: EpisodeActivity.kt */
        @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.vod.EpisodeActivity$loadCastFromTmdb$1", f = "EpisodeActivity.kt", i = {0}, l = {272, 280}, m = "invokeSuspend", n = {"cleanTitle"}, s = {"L$0"})
    final class C00981 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        final /* synthetic */ String $seriesTitle;
        Object L$0;
        int label;
        final /* synthetic */ EpisodeActivity this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        C00981(String str, EpisodeActivity episodeActivity, Continuation<? super C00981> continuation) {
            super(2, (Continuation) continuation);
            this.this$0 = episodeActivity;
            this.$seriesTitle = str;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation) new C00981(this.$seriesTitle, EpisodeActivity.this, (Continuation) continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((C00981) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        /* JADX WARN: Code duplicated, block: B:31:0x00f4 A[Catch: Exception -> 0x0024, TryCatch #0 {Exception -> 0x0024, blocks: (B:6:0x001d, B:29:0x00ec, B:31:0x00f4, B:33:0x00fa, B:35:0x0100, B:37:0x0114, B:40:0x011b, B:13:0x0033, B:19:0x0084, B:21:0x008c, B:24:0x0096, B:26:0x00ab, B:16:0x003d), top: B:45:0x0017 }] */
        /* JADX WARN: Code duplicated, block: B:33:0x00fa A[Catch: Exception -> 0x0024, TryCatch #0 {Exception -> 0x0024, blocks: (B:6:0x001d, B:29:0x00ec, B:31:0x00f4, B:33:0x00fa, B:35:0x0100, B:37:0x0114, B:40:0x011b, B:13:0x0033, B:19:0x0084, B:21:0x008c, B:24:0x0096, B:26:0x00ab, B:16:0x003d), top: B:45:0x0017 }] */
        /* JADX WARN: Code duplicated, block: B:34:0x00ff  */
        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            String string = "";
            Object objSearchTv$default = null;
            Object tvShowDetails$default = null;
            List<TmdbCastMember> cast;
            int size;
            List<TmdbCastMember> list;
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            try {
                if (i == 0) {
                    ResultKt.throwOnFailure(obj);
                    string = StringsKt.trim((CharSequence) new Regex("\\(\\d{4}\\)").replace(this.$seriesTitle, "")).toString();
                    Log.d(EpisodeActivity.TAG, "TMDB buscando série: '" + string + "'");
                    this.L$0 = string;
                    this.label = 1;
                    objSearchTv$default = TmdbService.DefaultImpls.searchTv$default(TmdbClient.INSTANCE.getService(), string, 0, this, 2, null);
                    if (objSearchTv$default == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                } else if (i == 1) {
                    String str = (String) this.L$0;
                    ResultKt.throwOnFailure(obj);
                    string = str;
                    objSearchTv$default = obj;
                } else if (i == 2) {
                    ResultKt.throwOnFailure(obj);
                    tvShowDetails$default = obj;
                } else {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                if (i <= 1) {
                    List<TmdbSearchItem> results = ((TmdbSearchResult) objSearchTv$default).getResults();
                    TmdbSearchItem tmdbSearchItem = results != null ? (TmdbSearchItem) CollectionsKt.firstOrNull((List) results) : null;
                    if (tmdbSearchItem == null) {
                        Log.w(EpisodeActivity.TAG, "TMDB: Nenhuma série encontrada para '" + string + "'");
                        return Unit.INSTANCE;
                    }
                    Log.d(EpisodeActivity.TAG, "TMDB série encontrada: " + tmdbSearchItem.getName() + " (ID: " + tmdbSearchItem.getId() + ")");
                    this.L$0 = null;
                    this.label = 2;
                    tvShowDetails$default = TmdbService.DefaultImpls.getTvShowDetails$default(TmdbClient.INSTANCE.getService(), tmdbSearchItem.getId(), null, this, 2, null);
                    if (tvShowDetails$default == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                }
                TmdbCredits credits2 = ((TmdbTvDetails) tvShowDetails$default).getCredits();
                cast = credits2 != null ? credits2.getCast() : null;
                if (cast != null) {
                    size = cast.size();
                } else {
                    size = 0;
                }
                Log.d(EpisodeActivity.TAG, "TMDB cast count: " + size);
                list = cast;
                if (list != null && !list.isEmpty()) {
                    final EpisodeActivity episodeActivity2 = EpisodeActivity.this;
                    final List<TmdbCastMember> finalCast2 = cast;
                    episodeActivity2.runOnUiThread(new Runnable() { // from class: com.studio.gpcpro.iptv.ui.vod.EpisodeActivity$loadCastFromTmdb$1$$ExternalSyntheticLambda0
                        @Override // java.lang.Runnable
                        public final void run() {
                            EpisodeActivity.C00981.invokeSuspend$lambda$1(episodeActivity2, finalCast2);
                        }
                    });
                }
                return Unit.INSTANCE;
            } catch (Exception e) {
                Log.e(EpisodeActivity.TAG, "Erro ao buscar elenco TMDB: " + e.getMessage(), e);
            }
            return Unit.INSTANCE;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void invokeSuspend$lambda$1(EpisodeActivity episodeActivity, List list) {
            if (episodeActivity.isDestroyed()) {
                return;
            }
            TextView textView = episodeActivity.tvCastSectionTitle;
            CastAdapter castAdapter = null;
            if (textView == null) {
                Intrinsics.throwUninitializedPropertyAccessException("tvCastSectionTitle");
                textView = null;
            }
            textView.setVisibility(0);
            RecyclerView recyclerView = episodeActivity.rvCast;
            if (recyclerView == null) {
                Intrinsics.throwUninitializedPropertyAccessException("rvCast");
                recyclerView = null;
            }
            recyclerView.setVisibility(0);
            CastAdapter castAdapter2 = episodeActivity.castAdapter;
            if (castAdapter2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("castAdapter");
            } else {
                castAdapter = castAdapter2;
            }
            List list2 = list;
            castAdapter.setCastList(CollectionsKt.take(list2, 10));
            List listTake = CollectionsKt.take(list2, 10);
            ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(listTake, 10));
            Iterator it = listTake.iterator();
            while (it.hasNext()) {
                arrayList.add(((TmdbCastMember) it.next()).getName());
            }
            Log.d(EpisodeActivity.TAG, "TMDB elenco exibido: " + arrayList);
        }
    }

    private final void loadCastFromTmdb(String seriesTitle) {
        Log.d(TAG, "loadCastFromTmdb chamado: '" + seriesTitle + "'");
        BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), kotlin.coroutines.EmptyCoroutineContext.INSTANCE, kotlinx.coroutines.CoroutineStart.DEFAULT, new C00981(seriesTitle, this, null));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void onActorClicked(TmdbCastMember actor) {
        LinearLayout linearLayout = this.llFilmographySection;
        if (linearLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("llFilmographySection");
            linearLayout = null;
        }
        linearLayout.setVisibility(0);
        TextView textView = this.tvFilmographyTitle;
        if (textView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("tvFilmographyTitle");
            textView = null;
        }
        textView.setText("Filmografia de " + actor.getName());
        ActorMovieAdapter actorMovieAdapter = this.filmographyAdapter;
        if (actorMovieAdapter == null) {
            Intrinsics.throwUninitializedPropertyAccessException("filmographyAdapter");
            actorMovieAdapter = null;
        }
        actorMovieAdapter.setItems(CollectionsKt.emptyList());
        BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), kotlin.coroutines.EmptyCoroutineContext.INSTANCE, kotlinx.coroutines.CoroutineStart.DEFAULT, new C01001(actor, this, null));
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.vod.EpisodeActivity$onActorClicked$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: EpisodeActivity.kt */
        @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.vod.EpisodeActivity$onActorClicked$1", f = "EpisodeActivity.kt", i = {}, l = {306}, m = "invokeSuspend", n = {}, s = {})
    final class C01001 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        final /* synthetic */ TmdbCastMember $actor;
        int label;
        final /* synthetic */ EpisodeActivity this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        C01001(TmdbCastMember tmdbCastMember, EpisodeActivity episodeActivity, Continuation<? super C01001> continuation) {
            super(2, (Continuation) continuation);
            this.this$0 = episodeActivity;
            this.$actor = tmdbCastMember;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation) new C01001(this.$actor, EpisodeActivity.this, (Continuation) continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((C01001) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            try {
                if (i == 0) {
                    ResultKt.throwOnFailure(obj);
                    this.label = 1;
                    obj = TmdbClient.INSTANCE.getService().getPersonCombinedCredits(this.$actor.getId(), this);
                    if (obj == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                } else {
                    if (i != 1) {
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    ResultKt.throwOnFailure(obj);
                }
                final List listTake = com.studio.gpcpro.iptv.util.CatalogCrossSearchHelper.filterAvailableCredits(((TmdbPersonCredits) obj).getSortedItems(), com.studio.gpcpro.BuildConfig.IS_TV ? 10 : 15);
                final String actorName = this.$actor.getName();
                final EpisodeActivity episodeActivity = EpisodeActivity.this;
                episodeActivity.runOnUiThread(new Runnable() { // from class: com.studio.gpcpro.iptv.ui.vod.EpisodeActivity$onActorClicked$1$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        EpisodeActivity.C01001.invokeSuspend$lambda$0(episodeActivity, listTake, actorName);
                    }
                });
            } catch (Exception e) {
                Log.e(EpisodeActivity.TAG, "Erro ao buscar filmografia: " + e.getMessage());
            }
            return Unit.INSTANCE;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void invokeSuspend$lambda$0(EpisodeActivity episodeActivity, List list, String actorName) {
            if (episodeActivity.isDestroyed()) {
                return;
            }
            TextView tvTitle = episodeActivity.tvFilmographyTitle;
            if (tvTitle != null) {
                tvTitle.setText(list.isEmpty() ? "Nenhum título de " + actorName + " no catálogo" : "Disponível no catálogo (" + list.size() + ") — " + actorName);
            }
            ActorMovieAdapter actorMovieAdapter = episodeActivity.filmographyAdapter;
            if (actorMovieAdapter == null) {
                Intrinsics.throwUninitializedPropertyAccessException("filmographyAdapter");
                actorMovieAdapter = null;
            }
            actorMovieAdapter.setItems(list);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void onSeasonSelected(int seasonIndex) {
        Map<String, List<SeriesEpisodeInfo>> episodes;
        this.currentSeasonIndex = seasonIndex;
        SeasonDetailAdapter seasonDetailAdapter = this.seasonAdapter;
        EpisodeDetailAdapter episodeDetailAdapter = null;
        if (seasonDetailAdapter == null) {
            Intrinsics.throwUninitializedPropertyAccessException("seasonAdapter");
            seasonDetailAdapter = null;
        }
        seasonDetailAdapter.setSelectedSeason(seasonIndex);
        SeriesInfo seriesInfo = this.seriesInfo;
        if (seriesInfo == null || (episodes = seriesInfo.getEpisodes()) == null || seasonIndex >= this.sortedSeasonKeys.size()) {
            return;
        }
        List<SeriesEpisodeInfo> listEmptyList = episodes.get(this.sortedSeasonKeys.get(seasonIndex));
        if (listEmptyList == null) {
            listEmptyList = CollectionsKt.emptyList();
        }
        List<SeriesEpisodeInfo> listSortedWith = CollectionsKt.sortedWith(listEmptyList, new Comparator() { // from class: com.studio.gpcpro.iptv.ui.vod.EpisodeActivity$onSeasonSelected$$inlined$sortedBy$1
            /* JADX WARN: Multi-variable type inference failed */
            @Override // java.util.Comparator
            public final int compare(Object t, Object t2) {
                Integer episodeNum = ((SeriesEpisodeInfo) t).getEpisodeNum();
                Integer numValueOf = Integer.valueOf(episodeNum != null ? episodeNum.intValue() : 0);
                Integer episodeNum2 = ((SeriesEpisodeInfo) t2).getEpisodeNum();
                return ComparisonsKt.compareValues(numValueOf, Integer.valueOf(episodeNum2 != null ? episodeNum2.intValue() : 0));
            }
        });
        SeriesEpisodeInfo seriesEpisodeInfo = (SeriesEpisodeInfo) CollectionsKt.firstOrNull((List) listSortedWith);
        if (seriesEpisodeInfo != null) {
            String title = seriesEpisodeInfo.getTitle();
            SeriesEpisodeExtraInfo info = seriesEpisodeInfo.getInfo();
            SeriesEpisodeExtraInfo info2 = seriesEpisodeInfo.getInfo();
            String movieImage = info2 != null ? info2.getMovieImage() : null;
            SeriesEpisodeExtraInfo info3 = seriesEpisodeInfo.getInfo();
            Log.d(TAG, "Episode: title=" + title + ", info=" + info + ", movieImage=" + movieImage + ", coverBig=" + (info3 != null ? info3.getCoverBig() : null));
        }
        EpisodeDetailAdapter episodeDetailAdapter2 = this.episodeAdapter;
        if (episodeDetailAdapter2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("episodeAdapter");
        } else {
            episodeDetailAdapter = episodeDetailAdapter2;
        }
        episodeDetailAdapter.setEpisodes(listSortedWith);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void playEpisode(SeriesEpisodeInfo episode, int position) {
        int i;
        Integer durationSecs;
        SeriesInfoData info;
        List listSortedWith;
        String movieImage;
        String cover;
        Integer durationSecs2;
        String containerExtension = episode.getContainerExtension();
        String str = "mp4";
        if (containerExtension == null) {
            containerExtension = "mp4";
        }
        String id = episode.getId();
        if (id == null) {
            return;
        }
        IptvRepository iptvRepository = this.repository;
        if (iptvRepository == null) {
            Intrinsics.throwUninitializedPropertyAccessException("repository");
            iptvRepository = null;
        }
        String strBuildSeriesStreamUrl = iptvRepository.buildSeriesStreamUrl(id, containerExtension);
        Integer season = episode.getSeason();
        int i2 = 1;
        int iIntValue = season != null ? season.intValue() : 1;
        Integer episodeNum = episode.getEpisodeNum();
        int iIntValue2 = episodeNum != null ? episodeNum.intValue() : position + 1;
        episode.getTitle();
        Log.d(TAG, "Playing: S" + iIntValue + ExifInterface.LONGITUDE_EAST + iIntValue2 + " - " + strBuildSeriesStreamUrl);
        ArrayList arrayList = new ArrayList();
        SeriesInfo seriesInfo = this.seriesInfo;
        if ((seriesInfo != null ? seriesInfo.getEpisodes() : null) != null) {
            Iterator<String> it = this.sortedSeasonKeys.iterator();
            i = 0;
            int i3 = 0;
            while (it.hasNext()) {
                String next = it.next();
                Integer intOrNull = StringsKt.toIntOrNull(next);
                int iIntValue3 = intOrNull != null ? intOrNull.intValue() : 1;
                List<SeriesEpisodeInfo> list = seriesInfo.getEpisodes().get(next);
                if (list == null || (listSortedWith = CollectionsKt.sortedWith(list, new Comparator() { // from class: com.studio.gpcpro.iptv.ui.vod.EpisodeActivity$playEpisode$$inlined$sortedBy$1
                    /* JADX WARN: Multi-variable type inference failed */
                    @Override // java.util.Comparator
                    public final int compare(Object t, Object t2) {
                        Integer episodeNum2 = ((SeriesEpisodeInfo) t).getEpisodeNum();
                        Integer numValueOf = Integer.valueOf(episodeNum2 != null ? episodeNum2.intValue() : 0);
                        Integer episodeNum3 = ((SeriesEpisodeInfo) t2).getEpisodeNum();
                        return ComparisonsKt.compareValues(numValueOf, Integer.valueOf(episodeNum3 != null ? episodeNum3.intValue() : 0));
                    }
                })) == null) {
                    str = str;
                    it = it;
                    i2 = 1;
                } else {
                    Iterator it2 = listSortedWith.iterator();
                    int i4 = 0;
                    while (it2.hasNext()) {
                        i4 += i2;
                        SeriesEpisodeInfo seriesEpisodeInfo = (SeriesEpisodeInfo) it2.next();
                        Integer episodeNum2 = seriesEpisodeInfo.getEpisodeNum();
                        int iIntValue4 = episodeNum2 != null ? episodeNum2.intValue() : i4;
                        String id2 = seriesEpisodeInfo.getId();
                        if (id2 != null) {
                            String containerExtension2 = seriesEpisodeInfo.getContainerExtension();
                            Iterator<String> it3 = it;
                            Iterator it4 = it2;
                            String str2 = containerExtension2 == null ? str : containerExtension2;
                            IptvRepository iptvRepository2 = this.repository;
                            if (iptvRepository2 == null) {
                                Intrinsics.throwUninitializedPropertyAccessException("repository");
                                iptvRepository2 = null;
                            }
                            String strBuildSeriesStreamUrl2 = iptvRepository2.buildSeriesStreamUrl(id2, str2);
                            String str3 = this.seriesId + "_s" + iIntValue3 + "e" + iIntValue4;
                            String title = seriesEpisodeInfo.getTitle();
                            if (title == null) {
                                title = "Episódio " + iIntValue4;
                            }
                            String str4 = title;
                            SeriesEpisodeExtraInfo info2 = seriesEpisodeInfo.getInfo();
                            long jIntValue = (info2 == null || (durationSecs2 = info2.getDurationSecs()) == null) ? 0 : durationSecs2.intValue();
                            SeriesInfoData info3 = seriesInfo.getInfo();
                            String str5 = (info3 == null || (cover = info3.getCover()) == null) ? "" : cover;
                            SeriesEpisodeExtraInfo info4 = seriesEpisodeInfo.getInfo();
                            arrayList.add(new VodEpisode(str3, iIntValue3, iIntValue4, str4, strBuildSeriesStreamUrl2, jIntValue, str5, (info4 == null || (movieImage = info4.getMovieImage()) == null) ? "" : movieImage));
                            if (iIntValue3 == iIntValue && iIntValue4 == iIntValue2) {
                                i = i3;
                            }
                            i3++;
                            it = it3;
                            it2 = it4;
                        }
                        i2 = 1;
                    }
                }
            }
        } else {
            i = 0;
        }
        JSONArray jSONArray = new JSONArray();
        Iterator it5 = arrayList.iterator();
        try {
            while (it5.hasNext()) {
                jSONArray.put(((VodEpisode) it5.next()).toJson());
            }
        } catch (org.json.JSONException e) {
            throw new RuntimeException(e);
        }
        String string = jSONArray.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        JSONArray jSONArray2 = new JSONArray();
        Iterator<?> it6 = this.sortedSeasonKeys.iterator();
        while (it6.hasNext()) {
            Integer intOrNull2 = StringsKt.toIntOrNull((String) it6.next());
            jSONArray2.put(intOrNull2 != null ? intOrNull2.intValue() : 1);
        }
        String string2 = jSONArray2.toString();
        Intrinsics.checkNotNullExpressionValue(string2, "toString(...)");
        Intent intent = new Intent(this, (Class<?>) VodPlayerActivity.class);
        intent.putExtra(VodPlayerActivity.EXTRA_VOD_URL, strBuildSeriesStreamUrl);
        intent.putExtra(VodPlayerActivity.EXTRA_VOD_TITLE, this.seriesName + " - S" + iIntValue + ExifInterface.LONGITUDE_EAST + iIntValue2);
        intent.putExtra(VodPlayerActivity.EXTRA_VOD_POSTER, (seriesInfo == null || (info = seriesInfo.getInfo()) == null) ? null : info.getCover());
        SeriesEpisodeExtraInfo info5 = episode.getInfo();
        intent.putExtra(VodPlayerActivity.EXTRA_VOD_DURATION, (info5 == null || (durationSecs = info5.getDurationSecs()) == null) ? 0 : durationSecs.intValue());
        intent.putExtra(VodPlayerActivity.EXTRA_EPISODES, string);
        intent.putExtra(VodPlayerActivity.EXTRA_SEASONS, string2);
        intent.putExtra(VodPlayerActivity.EXTRA_CURRENT_EPISODE_INDEX, i);
        intent.putExtra(EXTRA_SERIES_ID, String.valueOf(this.seriesId));
        intent.putExtra(EXTRA_SERIES_NAME, this.seriesName);
        intent.putExtra("season_number", iIntValue);
        intent.putExtra("episode_number", iIntValue2);
        startActivity(intent);
    }

    private final void toggleFavorite() {
        FavoritesManager favoritesManager = this.favoritesManager;
        if (favoritesManager == null) {
            Intrinsics.throwUninitializedPropertyAccessException("favoritesManager");
            favoritesManager = null;
        }
        boolean z = favoritesManager.toggleSeriesFavorite(this.seriesId);
        updateFavoriteButton();
        Toast.makeText(this, z ? "Adicionado aos favoritos" : "Removido dos favoritos", 0).show();
    }

    private final void updateFavoriteButton() {
        FavoritesManager favoritesManager = this.favoritesManager;
        TextView textView = null;
        if (favoritesManager == null) {
            Intrinsics.throwUninitializedPropertyAccessException("favoritesManager");
            favoritesManager = null;
        }
        if (favoritesManager.isSeriesFavorite(this.seriesId)) {
            TextView textView2 = this.btnFavorite;
            if (textView2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("btnFavorite");
            } else {
                textView = textView2;
            }
            textView.setText("★  FAVORITO");
            return;
        }
        TextView textView3 = this.btnFavorite;
        if (textView3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnFavorite");
        } else {
            textView = textView3;
        }
        textView.setText("☆  FAVORITAR");
    }

    private final void playFirstEpisode() {
        Map<String, List<SeriesEpisodeInfo>> episodes;
        SeriesInfo seriesInfo = this.seriesInfo;
        if (seriesInfo == null || (episodes = seriesInfo.getEpisodes()) == null || this.sortedSeasonKeys.isEmpty()) {
            return;
        }
        SeriesEpisodeInfo seriesEpisodeInfoFindLastSeriesEpisode = WatchProgressHelper.findLastSeriesEpisode(this, this.seriesId, episodes);
        if (seriesEpisodeInfoFindLastSeriesEpisode != null) {
            playEpisode(seriesEpisodeInfoFindLastSeriesEpisode, 0);
            return;
        }
        List<SeriesEpisodeInfo> list = episodes.get(this.sortedSeasonKeys.get(0));
        List listSortedWith = list != null ? CollectionsKt.sortedWith(list, new Comparator() { // from class: com.studio.gpcpro.iptv.ui.vod.EpisodeActivity$playFirstEpisode$$inlined$sortedBy$1
            /* JADX WARN: Multi-variable type inference failed */
            @Override // java.util.Comparator
            public final int compare(Object t, Object t2) {
                Integer episodeNum = ((SeriesEpisodeInfo) t).getEpisodeNum();
                Integer numValueOf = Integer.valueOf(episodeNum != null ? episodeNum.intValue() : 0);
                Integer episodeNum2 = ((SeriesEpisodeInfo) t2).getEpisodeNum();
                return ComparisonsKt.compareValues(numValueOf, Integer.valueOf(episodeNum2 != null ? episodeNum2.intValue() : 0));
            }
        }) : null;
        List list2 = listSortedWith;
        if (list2 == null || list2.isEmpty()) {
            return;
        }
        playEpisode((SeriesEpisodeInfo) listSortedWith.get(0), 0);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == 4) {
            finish();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }
}

package com.studio.gpcpro.iptv.ui.vod;

import android.content.Context;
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
import com.studio.gpcpro.iptv.model.VodInfo;
import com.studio.gpcpro.iptv.model.VodInfoData;
import com.studio.gpcpro.iptv.model.tmdb.TmdbCastMember;
import com.studio.gpcpro.iptv.model.tmdb.TmdbCredits;
import com.studio.gpcpro.iptv.model.tmdb.TmdbMovieDetails;
import com.studio.gpcpro.iptv.model.tmdb.TmdbPersonCredits;
import com.studio.gpcpro.iptv.model.tmdb.TmdbSearchItem;
import com.studio.gpcpro.iptv.model.tmdb.TmdbSearchResult;
import com.studio.gpcpro.iptv.ui.BaseActivity;
import com.studio.gpcpro.iptv.ui.vod.adapter.ActorMovieAdapter;
import com.studio.gpcpro.iptv.ui.vod.adapter.CastAdapter;
import com.studio.gpcpro.iptv.utils.DetailActionHelper;
import com.studio.gpcpro.iptv.utils.WatchProgressHelper;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import kotlin.Metadata;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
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

/* JADX INFO: compiled from: VodDetailsActivity.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class VodDetailsActivity extends BaseActivity {
    public static final String EXTRA_CONTAINER_EXT = "container_extension";
    public static final String EXTRA_STREAM_ICON = "stream_icon";
    public static final String EXTRA_STREAM_ID = "stream_id";
    public static final String EXTRA_STREAM_NAME = "stream_name";
    public static final String EXTRA_STREAM_RATING = "stream_rating";
    private static final String TAG = "VodDetailsActivity";
    private TextView btnFavorite;
    private TextView btnPlay;
    private CastAdapter castAdapter;
    private FavoritesManager favoritesManager;
    private ActorMovieAdapter filmographyAdapter;
    private ImageView ivBackdrop;
    private LinearLayout llFilmographySection;
    private View loadingOverlay;
    private IptvRepository repository;
    private RecyclerView rvCast;
    private RecyclerView rvFilmography;
    private SessionManager session;
    private int streamId;
    private TextView tvCastLabel;
    private TextView tvCastSectionTitle;
    private TextView tvCategory;
    private TextView tvDuration;
    private TextView tvFilmographyTitle;
    private TextView tvRating;
    private TextView tvSynopsis;
    private TextView tvTitle;
    private TextView tvYear;
    private VodInfo vodInfo;
    private String streamName = "";
    private String containerExtension = "mp4";

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        TextView textView = this.btnPlay;
        if (textView != null) {
            WatchProgressHelper.applyMovieContinueButton(textView, this, this.streamId);
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setupFullscreen();
        setContentView(R.layout.activity_vod_details);
        initViews();
        initData();
        loadDetails();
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
        View viewFindViewById = findViewById(R.id.iv_movie_backdrop);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById, "findViewById(...)");
        this.ivBackdrop = (ImageView) viewFindViewById;
        View viewFindViewById2 = findViewById(R.id.tv_title);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById2, "findViewById(...)");
        this.tvTitle = (TextView) viewFindViewById2;
        View viewFindViewById3 = findViewById(R.id.tv_year);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById3, "findViewById(...)");
        this.tvYear = (TextView) viewFindViewById3;
        View viewFindViewById4 = findViewById(R.id.tv_category);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById4, "findViewById(...)");
        this.tvCategory = (TextView) viewFindViewById4;
        View viewFindViewById5 = findViewById(R.id.tv_rating);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById5, "findViewById(...)");
        this.tvRating = (TextView) viewFindViewById5;
        View viewFindViewById6 = findViewById(R.id.tv_duration);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById6, "findViewById(...)");
        this.tvDuration = (TextView) viewFindViewById6;
        View viewFindViewById7 = findViewById(R.id.tv_synopsis);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById7, "findViewById(...)");
        this.tvSynopsis = (TextView) viewFindViewById7;
        View viewFindViewById8 = findViewById(R.id.tv_cast_label);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById8, "findViewById(...)");
        this.tvCastLabel = (TextView) viewFindViewById8;
        View viewFindViewById9 = findViewById(R.id.btn_play);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById9, "findViewById(...)");
        this.btnPlay = (TextView) viewFindViewById9;
        View viewFindViewById10 = findViewById(R.id.btn_favorite);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById10, "findViewById(...)");
        this.btnFavorite = (TextView) viewFindViewById10;
        View viewFindViewById11 = findViewById(R.id.loading_overlay);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById11, "findViewById(...)");
        this.loadingOverlay = viewFindViewById11;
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
        this.castAdapter = new CastAdapter(new Function1<TmdbCastMember, Unit>() { // from class: com.studio.gpcpro.iptv.ui.vod.VodDetailsActivity.initViews.1
            

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(TmdbCastMember tmdbCastMember) {
                invoke2(tmdbCastMember);
                return Unit.INSTANCE;
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2(TmdbCastMember actor) {
                Intrinsics.checkNotNullParameter(actor, "actor");
                VodDetailsActivity.this.onActorClicked(actor);
            }
        });
        RecyclerView recyclerView = this.rvCast;
        ActorMovieAdapter actorMovieAdapter = null;
        if (recyclerView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rvCast");
            recyclerView = null;
        }
        VodDetailsActivity vodDetailsActivity = this;
        recyclerView.setLayoutManager(new LinearLayoutManager(vodDetailsActivity, 0, false));
        RecyclerView recyclerView2 = this.rvCast;
        if (recyclerView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rvCast");
            recyclerView2 = null;
        }
        CastAdapter castAdapter = this.castAdapter;
        if (castAdapter == null) {
            Intrinsics.throwUninitializedPropertyAccessException("castAdapter");
            castAdapter = null;
        }
        recyclerView2.setAdapter(castAdapter);
        this.filmographyAdapter = new ActorMovieAdapter(new Function1<com.studio.gpcpro.iptv.model.tmdb.TmdbPersonCastItem, Unit>() {
            @Override
            public Unit invoke(com.studio.gpcpro.iptv.model.tmdb.TmdbPersonCastItem item) {
                com.studio.gpcpro.iptv.util.CatalogCrossSearchHelper.openCatalogMatch(VodDetailsActivity.this, item);
                return Unit.INSTANCE;
            }
        });
        RecyclerView recyclerView3 = this.rvFilmography;
        if (recyclerView3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rvFilmography");
            recyclerView3 = null;
        }
        recyclerView3.setLayoutManager(new LinearLayoutManager(vodDetailsActivity, 0, false));
        RecyclerView recyclerView4 = this.rvFilmography;
        if (recyclerView4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rvFilmography");
            recyclerView4 = null;
        }
        ActorMovieAdapter actorMovieAdapter2 = this.filmographyAdapter;
        if (actorMovieAdapter2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("filmographyAdapter");
        } else {
            actorMovieAdapter = actorMovieAdapter2;
        }
        recyclerView4.setAdapter(actorMovieAdapter);
    }

    private final void initData() {
        String str;
        VodDetailsActivity vodDetailsActivity = this;
        this.session = new SessionManager(vodDetailsActivity);
        SessionManager sessionManager = this.session;
        TextView textView = null;
        if (sessionManager == null) {
            Intrinsics.throwUninitializedPropertyAccessException("session");
            sessionManager = null;
        }
        this.repository = new IptvRepository(sessionManager);
        this.favoritesManager = new FavoritesManager(vodDetailsActivity);
        this.streamId = getIntent().getIntExtra("stream_id", 0);
        String stringExtra = getIntent().getStringExtra("stream_name");
        if (stringExtra == null) {
            stringExtra = "";
        }
        this.streamName = stringExtra;
        String stringExtra2 = getIntent().getStringExtra(EXTRA_CONTAINER_EXT);
        if (stringExtra2 == null) {
            stringExtra2 = "mp4";
        }
        this.containerExtension = stringExtra2;
        String stringExtra3 = getIntent().getStringExtra("stream_icon");
        String stringExtra4 = getIntent().getStringExtra(EXTRA_STREAM_RATING);
        TextView textView2 = this.tvTitle;
        if (textView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("tvTitle");
            textView2 = null;
        }
        textView2.setText(this.streamName);
        TextView textView3 = this.tvYear;
        if (textView3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("tvYear");
            textView3 = null;
        }
        textView3.setText("");
        TextView textView4 = this.tvCategory;
        if (textView4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("tvCategory");
            textView4 = null;
        }
        textView4.setText("");
        TextView textView5 = this.tvRating;
        if (textView5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("tvRating");
            textView5 = null;
        }
        str = "";
        String str2 = stringExtra4;
        if (str2 != null && str2.length() != 0) {
            str = "⭐ " + stringExtra4;
        }
        textView5.setText(str);
        TextView textView6 = this.tvDuration;
        if (textView6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("tvDuration");
            textView6 = null;
        }
        textView6.setText("");
        TextView textView7 = this.tvSynopsis;
        if (textView7 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("tvSynopsis");
            textView7 = null;
        }
        textView7.setText(getString(com.studio.gpcpro.R.string.splash_loading));
        TextView textView8 = this.tvCastLabel;
        if (textView8 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("tvCastLabel");
            textView8 = null;
        }
        textView8.setText("");
        String str3 = stringExtra3;
        if (str3 != null && str3.length() != 0) {
            RequestBuilder requestBuilderCenterCrop = Glide.with((FragmentActivity) this).load(stringExtra3).centerCrop();
            ImageView imageView = this.ivBackdrop;
            if (imageView == null) {
                Intrinsics.throwUninitializedPropertyAccessException("ivBackdrop");
                imageView = null;
            }
            requestBuilderCenterCrop.into(imageView);
        }
        TextView textView9 = this.btnPlay;
        if (textView9 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnPlay");
            textView9 = null;
        }
        textView9.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.vod.VodDetailsActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                VodDetailsActivity.initData$lambda$0(VodDetailsActivity.this, view);
            }
        });
        TextView textView10 = this.btnFavorite;
        if (textView10 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnFavorite");
            textView10 = null;
        }
        textView10.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.vod.VodDetailsActivity$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                VodDetailsActivity.initData$lambda$1(VodDetailsActivity.this, view);
            }
        });
        updateFavoriteButton();
        TextView textView11 = this.btnPlay;
        if (textView11 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnPlay");
            textView11 = null;
        }
        WatchProgressHelper.applyMovieContinueButton(textView11, vodDetailsActivity, this.streamId);
        TextView textView12 = this.btnPlay;
        if (textView12 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnPlay");
        } else {
            textView = textView12;
        }
        textView.requestFocus();
        DetailActionHelper.bind(this, this.streamId, false);
        if (this.streamId == 0) {
            Toast.makeText((Context) null, "Erro: ID do filme não encontrado", 0).show();
            finish();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initData$lambda$0(VodDetailsActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.playMovie();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initData$lambda$1(VodDetailsActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.toggleFavorite();
    }

    private final void loadDetails() {
        View view = this.loadingOverlay;
        if (view == null) {
            Intrinsics.throwUninitializedPropertyAccessException("loadingOverlay");
            view = null;
        }
        view.setVisibility(0);
        BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), kotlin.coroutines.EmptyCoroutineContext.INSTANCE, kotlinx.coroutines.CoroutineStart.DEFAULT, new C01181(null));
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.vod.VodDetailsActivity$loadDetails$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: VodDetailsActivity.kt */
        @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.vod.VodDetailsActivity$loadDetails$1", f = "VodDetailsActivity.kt", i = {}, l = {165}, m = "invokeSuspend", n = {}, s = {})
    final class C01181 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        int label;

        C01181(Continuation<? super C01181> continuation) {
            super(2, (Continuation) continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation) VodDetailsActivity.this.new C01181((Continuation) continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((C01181) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            try {
                if (i == 0) {
                    ResultKt.throwOnFailure(obj);
                    IptvRepository iptvRepository = VodDetailsActivity.this.repository;
                    if (iptvRepository == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("repository");
                        iptvRepository = null;
                    }
                    this.label = 1;
                    obj = iptvRepository.getVodInfo(VodDetailsActivity.this.streamId, this);
                    if (obj == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                } else {
                    if (i != 1) {
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    ResultKt.throwOnFailure(obj);
                }
                final VodInfo vodInfo = (VodInfo) obj;
                VodDetailsActivity.this.vodInfo = vodInfo;
                final VodDetailsActivity vodDetailsActivity = VodDetailsActivity.this;
                vodDetailsActivity.runOnUiThread(new Runnable() { // from class: com.studio.gpcpro.iptv.ui.vod.VodDetailsActivity$loadDetails$1$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        VodDetailsActivity.C01181.invokeSuspend$lambda$0(vodDetailsActivity, vodInfo);
                    }
                });
            } catch (Exception e) {
                Log.e(VodDetailsActivity.TAG, "Erro ao carregar detalhes: " + e.getMessage());
                final VodDetailsActivity vodDetailsActivity2 = VodDetailsActivity.this;
                vodDetailsActivity2.runOnUiThread(new Runnable() { // from class: com.studio.gpcpro.iptv.ui.vod.VodDetailsActivity$loadDetails$1$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        VodDetailsActivity.C01181.invokeSuspend$lambda$1(vodDetailsActivity2);
                    }
                });
            }
            return Unit.INSTANCE;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void invokeSuspend$lambda$0(VodDetailsActivity vodDetailsActivity, VodInfo vodInfo) {
            if (vodDetailsActivity.isDestroyed()) {
                return;
            }
            vodDetailsActivity.populateDetails(vodInfo);
            View view = vodDetailsActivity.loadingOverlay;
            if (view == null) {
                Intrinsics.throwUninitializedPropertyAccessException("loadingOverlay");
                view = null;
            }
            view.setVisibility(8);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void invokeSuspend$lambda$1(VodDetailsActivity vodDetailsActivity) {
            if (vodDetailsActivity.isDestroyed()) {
                return;
            }
            View view = vodDetailsActivity.loadingOverlay;
            TextView textView = null;
            if (view == null) {
                Intrinsics.throwUninitializedPropertyAccessException("loadingOverlay");
                view = null;
            }
            view.setVisibility(8);
            TextView textView2 = vodDetailsActivity.tvSynopsis;
            if (textView2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("tvSynopsis");
            } else {
                textView = textView2;
            }
            textView.setText("Não foi possível carregar detalhes");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void populateDetails(VodInfo info) {
        String str;
        VodInfoData info2 = info.getInfo();
        if (info2 != null) {
            TextView textView = this.tvTitle;
            ImageView imageView = null;
            if (textView == null) {
                Intrinsics.throwUninitializedPropertyAccessException("tvTitle");
                textView = null;
            }
            String name = info2.getName();
            if (name == null && (name = info2.getTitle()) == null) {
                name = this.streamName;
            }
            textView.setText(name);
            TextView textView2 = this.tvSynopsis;
            if (textView2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("tvSynopsis");
                textView2 = null;
            }
            String plot = info2.getPlot();
            if (plot == null) {
                plot = "Sinopse não disponível";
            }
            textView2.setText(plot);
            TextView textView3 = this.tvCategory;
            if (textView3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("tvCategory");
                textView3 = null;
            }
            String genre = info2.getGenre();
            textView3.setText(genre != null ? genre : "");
            TextView textView4 = this.tvDuration;
            if (textView4 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("tvDuration");
                textView4 = null;
            }
            String duration = info2.getDuration();
            textView4.setText(duration != null ? duration : "");
            String rating = info2.getRating();
            String str2 = rating;
            if (str2 != null && str2.length() != 0 && !Intrinsics.areEqual(rating, "0")) {
                TextView textView5 = this.tvRating;
                if (textView5 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("tvRating");
                    textView5 = null;
                }
                textView5.setText("⭐ " + rating);
            }
            String releaseDate = info2.getReleaseDate();
            String str3 = releaseDate;
            if (str3 != null && str3.length() != 0) {
                TextView textView6 = this.tvYear;
                if (textView6 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("tvYear");
                    textView6 = null;
                }
                textView6.setText(StringsKt.take(releaseDate, 4));
            }
            String cast = info2.getCast();
            String str4 = cast;
            if (str4 != null && str4.length() != 0) {
                TextView textView7 = this.tvCastLabel;
                if (textView7 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("tvCastLabel");
                    textView7 = null;
                }
                textView7.setText("Elenco: " + cast);
            }
            List<String> backdropPath = info2.getBackdropPath();
            if (backdropPath == null || (str = (String) CollectionsKt.firstOrNull((List) backdropPath)) == null || !(!Intrinsics.areEqual(str, "None"))) {
                str = null;
            }
            String movieImage = info2.getMovieImage();
            if (movieImage == null) {
                movieImage = info2.getCoverBig();
            }
            String str5 = str;
            if (str5 == null || str5.length() == 0) {
                String str6 = movieImage;
                if (str6 == null || str6.length() == 0) {
                    movieImage = null;
                }
            } else {
                movieImage = "https://image.tmdb.org/t/p/w780" + str;
            }
            if (movieImage != null) {
                RequestBuilder requestBuilderCenterCrop = Glide.with((FragmentActivity) this).load(movieImage).centerCrop();
                ImageView imageView2 = this.ivBackdrop;
                if (imageView2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("ivBackdrop");
                } else {
                    imageView = imageView2;
                }
                requestBuilderCenterCrop.into(imageView);
            }
            String name2 = info2.getName();
            if (name2 == null && (name2 = info2.getTitle()) == null) {
                name2 = this.streamName;
            }
            loadCastFromTmdb(name2);
        }
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.vod.VodDetailsActivity$loadCastFromTmdb$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: VodDetailsActivity.kt */
        @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.vod.VodDetailsActivity$loadCastFromTmdb$1", f = "VodDetailsActivity.kt", i = {0}, l = {234, 242}, m = "invokeSuspend", n = {"cleanTitle"}, s = {"L$0"})
    final class C01171 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        final /* synthetic */ String $movieTitle;
        Object L$0;
        int label;
        final /* synthetic */ VodDetailsActivity this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        C01171(String str, VodDetailsActivity vodDetailsActivity, Continuation<? super C01171> continuation) {
            super(2, (Continuation) continuation);
            this.this$0 = vodDetailsActivity;
            this.$movieTitle = str;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation) new C01171(this.$movieTitle, VodDetailsActivity.this, (Continuation) continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((C01171) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        /* JADX WARN: Code duplicated, block: B:31:0x00f4 A[Catch: Exception -> 0x0024, TryCatch #0 {Exception -> 0x0024, blocks: (B:6:0x001d, B:29:0x00ec, B:31:0x00f4, B:33:0x00fa, B:35:0x0100, B:37:0x0114, B:40:0x011b, B:13:0x0033, B:19:0x0084, B:21:0x008c, B:24:0x0096, B:26:0x00ab, B:16:0x003d), top: B:45:0x0017 }] */
        /* JADX WARN: Code duplicated, block: B:33:0x00fa A[Catch: Exception -> 0x0024, TryCatch #0 {Exception -> 0x0024, blocks: (B:6:0x001d, B:29:0x00ec, B:31:0x00f4, B:33:0x00fa, B:35:0x0100, B:37:0x0114, B:40:0x011b, B:13:0x0033, B:19:0x0084, B:21:0x008c, B:24:0x0096, B:26:0x00ab, B:16:0x003d), top: B:45:0x0017 }] */
        /* JADX WARN: Code duplicated, block: B:34:0x00ff  */
        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            String string = "";
            Object objSearchMovie$default = null;
            Object movieDetails$default = null;
            List<TmdbCastMember> cast;
            int size;
            List<TmdbCastMember> list;
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            try {
                if (i == 0) {
                    ResultKt.throwOnFailure(obj);
                    string = StringsKt.trim((CharSequence) new Regex("\\[[^\\]]*\\]|\\(\\d{4}\\)").replace(this.$movieTitle, "")).toString();
                    Log.d(VodDetailsActivity.TAG, "TMDB buscando filme: '" + string + "'");
                    this.L$0 = string;
                    this.label = 1;
                    objSearchMovie$default = TmdbService.DefaultImpls.searchMovie$default(TmdbClient.INSTANCE.getService(), string, 0, this, 2, null);
                    if (objSearchMovie$default == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                } else if (i == 1) {
                    String str = (String) this.L$0;
                    ResultKt.throwOnFailure(obj);
                    string = str;
                    objSearchMovie$default = obj;
                } else if (i == 2) {
                    ResultKt.throwOnFailure(obj);
                    movieDetails$default = obj;
                } else {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                if (i <= 1) {
                    List<TmdbSearchItem> results = ((TmdbSearchResult) objSearchMovie$default).getResults();
                    TmdbSearchItem tmdbSearchItem = results != null ? (TmdbSearchItem) CollectionsKt.firstOrNull((List) results) : null;
                    if (tmdbSearchItem == null) {
                        Log.w(VodDetailsActivity.TAG, "TMDB: Nenhum filme encontrado para '" + string + "'");
                        return Unit.INSTANCE;
                    }
                    Log.d(VodDetailsActivity.TAG, "TMDB filme encontrado: " + tmdbSearchItem.getTitle() + " (ID: " + tmdbSearchItem.getId() + ")");
                    this.L$0 = null;
                    this.label = 2;
                    movieDetails$default = TmdbService.DefaultImpls.getMovieDetails$default(TmdbClient.INSTANCE.getService(), tmdbSearchItem.getId(), null, this, 2, null);
                    if (movieDetails$default == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                }
                TmdbCredits credits2 = ((TmdbMovieDetails) movieDetails$default).getCredits();
                cast = credits2 != null ? credits2.getCast() : null;
                if (cast != null) {
                    size = cast.size();
                } else {
                    size = 0;
                }
                Log.d(VodDetailsActivity.TAG, "TMDB cast count: " + size);
                list = cast;
                if (list != null && !list.isEmpty()) {
                    final VodDetailsActivity vodDetailsActivity2 = VodDetailsActivity.this;
                    final List<TmdbCastMember> finalCast2 = cast;
                    vodDetailsActivity2.runOnUiThread(new Runnable() { // from class: com.studio.gpcpro.iptv.ui.vod.VodDetailsActivity$loadCastFromTmdb$1$$ExternalSyntheticLambda0
                        @Override // java.lang.Runnable
                        public final void run() {
                            VodDetailsActivity.C01171.invokeSuspend$lambda$1(vodDetailsActivity2, finalCast2);
                        }
                    });
                }
                return Unit.INSTANCE;
            } catch (Exception e) {
                Log.e(VodDetailsActivity.TAG, "Erro ao buscar elenco TMDB: " + e.getMessage(), e);
            }
            return Unit.INSTANCE;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void invokeSuspend$lambda$1(VodDetailsActivity vodDetailsActivity, List list) {
            if (vodDetailsActivity.isDestroyed()) {
                return;
            }
            TextView textView = vodDetailsActivity.tvCastSectionTitle;
            CastAdapter castAdapter = null;
            if (textView == null) {
                Intrinsics.throwUninitializedPropertyAccessException("tvCastSectionTitle");
                textView = null;
            }
            textView.setVisibility(0);
            RecyclerView recyclerView = vodDetailsActivity.rvCast;
            if (recyclerView == null) {
                Intrinsics.throwUninitializedPropertyAccessException("rvCast");
                recyclerView = null;
            }
            recyclerView.setVisibility(0);
            CastAdapter castAdapter2 = vodDetailsActivity.castAdapter;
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
            Log.d(VodDetailsActivity.TAG, "TMDB elenco exibido: " + arrayList);
        }
    }

    private final void loadCastFromTmdb(String movieTitle) {
        Log.d(TAG, "loadCastFromTmdb chamado: '" + movieTitle + "'");
        BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), kotlin.coroutines.EmptyCoroutineContext.INSTANCE, kotlinx.coroutines.CoroutineStart.DEFAULT, new C01171(movieTitle, this, null));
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
        BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), kotlin.coroutines.EmptyCoroutineContext.INSTANCE, kotlinx.coroutines.CoroutineStart.DEFAULT, new C01191(actor, this, null));
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.vod.VodDetailsActivity$onActorClicked$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: VodDetailsActivity.kt */
        @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.vod.VodDetailsActivity$onActorClicked$1", f = "VodDetailsActivity.kt", i = {}, l = {268}, m = "invokeSuspend", n = {}, s = {})
    final class C01191 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        final /* synthetic */ TmdbCastMember $actor;
        int label;
        final /* synthetic */ VodDetailsActivity this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        C01191(TmdbCastMember tmdbCastMember, VodDetailsActivity vodDetailsActivity, Continuation<? super C01191> continuation) {
            super(2, (Continuation) continuation);
            this.this$0 = vodDetailsActivity;
            this.$actor = tmdbCastMember;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation) new C01191(this.$actor, VodDetailsActivity.this, (Continuation) continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((C01191) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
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
                final VodDetailsActivity vodDetailsActivity = VodDetailsActivity.this;
                vodDetailsActivity.runOnUiThread(new Runnable() { // from class: com.studio.gpcpro.iptv.ui.vod.VodDetailsActivity$onActorClicked$1$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        VodDetailsActivity.C01191.invokeSuspend$lambda$0(vodDetailsActivity, listTake, actorName);
                    }
                });
            } catch (Exception e) {
                Log.e(VodDetailsActivity.TAG, "Erro ao buscar filmografia: " + e.getMessage());
            }
            return Unit.INSTANCE;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void invokeSuspend$lambda$0(VodDetailsActivity vodDetailsActivity, List list, String actorName) {
            if (vodDetailsActivity.isDestroyed()) {
                return;
            }
            TextView tvTitle = vodDetailsActivity.tvFilmographyTitle;
            if (tvTitle != null) {
                tvTitle.setText(list.isEmpty() ? "Nenhum título de " + actorName + " no catálogo" : "Disponível no catálogo (" + list.size() + ") — " + actorName);
            }
            ActorMovieAdapter actorMovieAdapter = vodDetailsActivity.filmographyAdapter;
            if (actorMovieAdapter == null) {
                Intrinsics.throwUninitializedPropertyAccessException("filmographyAdapter");
                actorMovieAdapter = null;
            }
            actorMovieAdapter.setItems(list);
        }
    }

    private final void toggleFavorite() {
        FavoritesManager favoritesManager = this.favoritesManager;
        if (favoritesManager == null) {
            Intrinsics.throwUninitializedPropertyAccessException("favoritesManager");
            favoritesManager = null;
        }
        boolean z = favoritesManager.toggleFavorite(this.streamId);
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
        if (favoritesManager.isFavorite(this.streamId)) {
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

    private final void playMovie() {
        String name;
        Integer durationSecs;
        String movieImage;
        IptvRepository iptvRepository = this.repository;
        String coverBig = null;
        if (iptvRepository == null) {
            Intrinsics.throwUninitializedPropertyAccessException("repository");
            iptvRepository = null;
        }
        String strBuildVodStreamUrl = iptvRepository.buildVodStreamUrl(this.streamId, this.containerExtension);
        Log.d(TAG, "Playing movie: " + strBuildVodStreamUrl);
        VodInfo vodInfo = this.vodInfo;
        VodInfoData info = vodInfo != null ? vodInfo.getInfo() : null;
        Intent intent = new Intent(this, (Class<?>) VodPlayerActivity.class);
        intent.putExtra(VodPlayerActivity.EXTRA_VOD_URL, strBuildVodStreamUrl);
        if (info == null || (name = info.getName()) == null) {
            name = this.streamName;
        }
        intent.putExtra(VodPlayerActivity.EXTRA_VOD_TITLE, name);
        if (info != null && (movieImage = info.getMovieImage()) != null) {
            coverBig = movieImage;
        } else if (info != null) {
            coverBig = info.getCoverBig();
        }
        intent.putExtra(VodPlayerActivity.EXTRA_VOD_POSTER, coverBig);
        intent.putExtra(VodPlayerActivity.EXTRA_VOD_DURATION, (info == null || (durationSecs = info.getDurationSecs()) == null) ? 0 : durationSecs.intValue());
        intent.putExtra("movie_id", String.valueOf(this.streamId));
        startActivity(intent);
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

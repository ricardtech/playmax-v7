package com.studio.gpcpro.iptv.ui.search;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.lifecycle.LifecycleOwnerKt;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.studio.gpcpro.databinding.ActivitySearchBinding;
import com.studio.gpcpro.iptv.data.IptvRepository;
import com.studio.gpcpro.iptv.data.SessionManager;
import com.studio.gpcpro.iptv.model.LiveStream;
import com.studio.gpcpro.iptv.model.SeriesItem;
import com.studio.gpcpro.iptv.model.VodStream;
import com.studio.gpcpro.iptv.ui.BaseActivity;
import com.studio.gpcpro.iptv.ui.home.adapter.ChannelAdapter;
import com.studio.gpcpro.iptv.ui.home.adapter.ContentAdapter;
import com.studio.gpcpro.iptv.ui.home.adapter.SeriesAdapter;
import com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity;
import com.studio.gpcpro.iptv.ui.live.LivePlayerActivity;
import com.studio.gpcpro.iptv.ui.vod.EpisodeActivity;
import com.studio.gpcpro.iptv.ui.vod.VodDetailsActivity;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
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
import kotlin.text.StringsKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Dispatchers;

/* JADX INFO: compiled from: SearchActivity.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class SearchActivity extends BaseActivity {
    public List<LiveStream> allChannels = CollectionsKt.emptyList();
    public List<VodStream> allMovies = CollectionsKt.emptyList();
    public List<SeriesItem> allSeries = CollectionsKt.emptyList();
    public ActivitySearchBinding binding;
    public IptvRepository repository;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivitySearchBinding activitySearchBindingInflate = ActivitySearchBinding.inflate(getLayoutInflater());
        Intrinsics.checkNotNullExpressionValue(activitySearchBindingInflate, "inflate(...)");
        this.binding = activitySearchBindingInflate;
        ActivitySearchBinding activitySearchBinding = null;
        if (activitySearchBindingInflate == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activitySearchBindingInflate = null;
        }
        setContentView(activitySearchBindingInflate.getRoot());
        this.repository = new IptvRepository(new SessionManager(this));
        setupRecyclerViews();
        setupSearch();
        ActivitySearchBinding activitySearchBinding2 = this.binding;
        if (activitySearchBinding2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            activitySearchBinding = activitySearchBinding2;
        }
        activitySearchBinding.btnBack.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.search.SearchActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                SearchActivity.onCreate$lambda$0(SearchActivity.this, view);
            }
        });
        loadData();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreate$lambda$0(SearchActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.finish();
    }

    public final void setupRecyclerViews() {
        ActivitySearchBinding activitySearchBinding = this.binding;
        ActivitySearchBinding activitySearchBinding2 = null;
        if (activitySearchBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activitySearchBinding = null;
        }
        SearchActivity searchActivity = this;
        activitySearchBinding.rvChannels.setLayoutManager(new LinearLayoutManager(searchActivity, 0, false));
        ActivitySearchBinding activitySearchBinding3 = this.binding;
        if (activitySearchBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activitySearchBinding3 = null;
        }
        activitySearchBinding3.rvMovies.setLayoutManager(new LinearLayoutManager(searchActivity, 0, false));
        ActivitySearchBinding activitySearchBinding4 = this.binding;
        if (activitySearchBinding4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            activitySearchBinding2 = activitySearchBinding4;
        }
        activitySearchBinding2.rvSeries.setLayoutManager(new LinearLayoutManager(searchActivity, 0, false));
    }

    public final void setupSearch() {
        ActivitySearchBinding activitySearchBinding = this.binding;
        ActivitySearchBinding activitySearchBinding2 = null;
        if (activitySearchBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activitySearchBinding = null;
        }
        activitySearchBinding.etSearch.addTextChangedListener(new TextWatcher() { // from class: com.studio.gpcpro.iptv.ui.search.SearchActivity.setupSearch.1
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable s) {
                String string;
                String string2;
                if (s == null || (string2 = s.toString()) == null || (string = StringsKt.trim((CharSequence) string2).toString()) == null) {
                    string = "";
                }
                if (string.length() >= 2) {
                    SearchActivity.this.filterResults(string);
                    return;
                }
                ActivitySearchBinding activitySearchBinding3 = SearchActivity.this.binding;
                if (activitySearchBinding3 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    activitySearchBinding3 = null;
                }
                activitySearchBinding3.resultsContainer.setVisibility(8);
            }
        });
        ActivitySearchBinding activitySearchBinding3 = this.binding;
        if (activitySearchBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            activitySearchBinding2 = activitySearchBinding3;
        }
        activitySearchBinding2.etSearch.requestFocus();
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.search.SearchActivity$loadData$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: SearchActivity.kt */
        @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.search.SearchActivity$loadData$1", f = "SearchActivity.kt", i = {1, 2, 2}, l = {81, 82, 83}, m = "invokeSuspend", n = {"channels", "channels", "movies"}, s = {"L$0", "L$0", "L$1"})
    final class C00941 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        Object L$0;
        Object L$1;
        int label;

        C00941(Continuation<? super C00941> continuation) {
            super(2, (Continuation) continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation) SearchActivity.this.new C00941((Continuation) continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((C00941) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        /* JADX WARN: Code duplicated, block: B:26:0x0093 A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:27:0x0094  */
        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            List list = null;
            List list2;
            Object objWithContext;
            List list3 = null;
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            try {
                if (i == 0) {
                    ResultKt.throwOnFailure(obj);
                    this.label = 1;
                    obj = BuildersKt.withContext(Dispatchers.getIO(), new SearchActivity$loadData$1$channels$1(SearchActivity.this, null), this);
                    if (obj == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                } else if (i == 1) {
                    ResultKt.throwOnFailure(obj);
                } else if (i == 2) {
                    list = (List) this.L$0;
                    ResultKt.throwOnFailure(obj);
                } else if (i == 3) {
                    list3 = (List) this.L$1;
                    list = (List) this.L$0;
                    ResultKt.throwOnFailure(obj);
                } else {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                if (i <= 1) {
                    list = (List) obj;
                    this.L$0 = list;
                    this.label = 2;
                    obj = BuildersKt.withContext(Dispatchers.getIO(), new SearchActivity$loadData$1$movies$1(SearchActivity.this, null), this);
                    if (obj == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                }
                if (i <= 2) {
                    list3 = (List) obj;
                    this.L$0 = list;
                    this.L$1 = list3;
                    this.label = 3;
                    obj = BuildersKt.withContext(Dispatchers.getIO(), new SearchActivity$loadData$1$series$1(SearchActivity.this, null), this);
                    if (obj == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                }
                SearchActivity.this.allChannels = list;
                SearchActivity.this.allMovies = list3;
                SearchActivity.this.allSeries = (List) obj;
                return Unit.INSTANCE;
            } catch (Exception unused) {
            }
            return Unit.INSTANCE;
        }
    }

    public final void loadData() {
        BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), kotlin.coroutines.EmptyCoroutineContext.INSTANCE, kotlinx.coroutines.CoroutineStart.DEFAULT, new C00941(null));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void filterResults(String query) {
        boolean z;
        ActivitySearchBinding activitySearchBinding;
        String lowerCase = query.toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        List<LiveStream> list = this.allChannels;
        ArrayList arrayList = new ArrayList();
        Iterator it = list.iterator();
        while (true) {
            z = true;
            activitySearchBinding = null;
            if (!it.hasNext()) {
                break;
            }
            Object next = it.next();
            String name = ((LiveStream) next).getName();
            if (name != null) {
                String lowerCase2 = name.toLowerCase(Locale.ROOT);
                Intrinsics.checkNotNullExpressionValue(lowerCase2, "toLowerCase(...)");
                if (lowerCase2 != null && String.valueOf(lowerCase2).contains(String.valueOf(lowerCase))) {
                    arrayList.add(next);
                }
            }
        }
        List listTake = CollectionsKt.take(arrayList, 20);
        List<VodStream> list2 = this.allMovies;
        ArrayList arrayList2 = new ArrayList();
        for (Object obj : list2) {
            String name2 = ((VodStream) obj).getName();
            if (name2 != null) {
                String lowerCase3 = name2.toLowerCase(Locale.ROOT);
                Intrinsics.checkNotNullExpressionValue(lowerCase3, "toLowerCase(...)");
                if (lowerCase3 != null && String.valueOf(lowerCase3).contains(String.valueOf(lowerCase))) {
                    arrayList2.add(obj);
                }
            }
        }
        List listTake2 = CollectionsKt.take(arrayList2, 20);
        List<SeriesItem> list3 = this.allSeries;
        ArrayList arrayList3 = new ArrayList();
        for (Object obj2 : list3) {
            String name3 = ((SeriesItem) obj2).getName();
            if (name3 != null) {
                String lowerCase4 = name3.toLowerCase(Locale.ROOT);
                Intrinsics.checkNotNullExpressionValue(lowerCase4, "toLowerCase(...)");
                if (lowerCase4 != null && String.valueOf(lowerCase4).contains(String.valueOf(lowerCase))) {
                    arrayList3.add(obj2);
                }
            }
        }
        List listTake3 = CollectionsKt.take(arrayList3, 20);
        List list4 = listTake;
        if (!list4.isEmpty()) {
            ActivitySearchBinding activitySearchBinding2 = this.binding;
            if (activitySearchBinding2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                activitySearchBinding2 = null;
            }
            activitySearchBinding2.sectionChannels.setVisibility(0);
            ActivitySearchBinding activitySearchBinding3 = this.binding;
            if (activitySearchBinding3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                activitySearchBinding3 = null;
            }
            activitySearchBinding3.tvChannelsCount.setText(listTake.size() + " resultados");
            ActivitySearchBinding activitySearchBinding4 = this.binding;
            if (activitySearchBinding4 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                activitySearchBinding4 = null;
            }
            activitySearchBinding4.rvChannels.setAdapter(new ChannelAdapter(listTake, new Function1<LiveStream, Unit>() { // from class: com.studio.gpcpro.iptv.ui.search.SearchActivity.filterResults.1
                

                @Override // kotlin.jvm.functions.Function1
                public /* bridge */ /* synthetic */ Unit invoke(LiveStream liveStream) {
                    invoke2(liveStream);
                    return Unit.INSTANCE;
                }

                /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
                public final void invoke2(LiveStream channel) {
                    Intrinsics.checkNotNullParameter(channel, "channel");
                    SearchActivity.this.openChannel(channel);
                }
            }));
        } else {
            ActivitySearchBinding activitySearchBinding5 = this.binding;
            if (activitySearchBinding5 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                activitySearchBinding5 = null;
            }
            activitySearchBinding5.sectionChannels.setVisibility(8);
        }
        List list5 = listTake2;
        if (!list5.isEmpty()) {
            ActivitySearchBinding activitySearchBinding6 = this.binding;
            if (activitySearchBinding6 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                activitySearchBinding6 = null;
            }
            activitySearchBinding6.sectionMovies.setVisibility(0);
            ActivitySearchBinding activitySearchBinding7 = this.binding;
            if (activitySearchBinding7 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                activitySearchBinding7 = null;
            }
            activitySearchBinding7.tvMoviesCount.setText(listTake2.size() + " resultados");
            ActivitySearchBinding activitySearchBinding8 = this.binding;
            if (activitySearchBinding8 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                activitySearchBinding8 = null;
            }
            activitySearchBinding8.rvMovies.setAdapter(new ContentAdapter(listTake2, new Function1<VodStream, Unit>() { // from class: com.studio.gpcpro.iptv.ui.search.SearchActivity.filterResults.2
                

                @Override // kotlin.jvm.functions.Function1
                public /* bridge */ /* synthetic */ Unit invoke(VodStream vodStream) {
                    invoke2(vodStream);
                    return Unit.INSTANCE;
                }

                /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
                public final void invoke2(VodStream movie) {
                    Intrinsics.checkNotNullParameter(movie, "movie");
                    SearchActivity.this.openMovieDetails(movie);
                }
            }));
        } else {
            ActivitySearchBinding activitySearchBinding9 = this.binding;
            if (activitySearchBinding9 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                activitySearchBinding9 = null;
            }
            activitySearchBinding9.sectionMovies.setVisibility(8);
        }
        List list6 = listTake3;
        if (!list6.isEmpty()) {
            ActivitySearchBinding activitySearchBinding10 = this.binding;
            if (activitySearchBinding10 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                activitySearchBinding10 = null;
            }
            activitySearchBinding10.sectionSeries.setVisibility(0);
            ActivitySearchBinding activitySearchBinding11 = this.binding;
            if (activitySearchBinding11 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                activitySearchBinding11 = null;
            }
            activitySearchBinding11.tvSeriesCount.setText(listTake3.size() + " resultados");
            ActivitySearchBinding activitySearchBinding12 = this.binding;
            if (activitySearchBinding12 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                activitySearchBinding12 = null;
            }
            activitySearchBinding12.rvSeries.setAdapter(new SeriesAdapter(listTake3, new Function1<SeriesItem, Unit>() { // from class: com.studio.gpcpro.iptv.ui.search.SearchActivity.filterResults.3
                

                @Override // kotlin.jvm.functions.Function1
                public /* bridge */ /* synthetic */ Unit invoke(SeriesItem seriesItem) {
                    invoke2(seriesItem);
                    return Unit.INSTANCE;
                }

                /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
                public final void invoke2(SeriesItem series) {
                    Intrinsics.checkNotNullParameter(series, "series");
                    SearchActivity.this.openSeriesDetails(series);
                }
            }));
        } else {
            ActivitySearchBinding activitySearchBinding13 = this.binding;
            if (activitySearchBinding13 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                activitySearchBinding13 = null;
            }
            activitySearchBinding13.sectionSeries.setVisibility(8);
        }
        if (!(!list4.isEmpty()) && !(!list5.isEmpty()) && !(!list6.isEmpty())) {
            z = false;
        }
        ActivitySearchBinding activitySearchBinding14 = this.binding;
        if (activitySearchBinding14 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            activitySearchBinding = activitySearchBinding14;
        }
        activitySearchBinding.resultsContainer.setVisibility(z ? 0 : 8);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void openChannel(LiveStream channel) {
        String string;
        IptvRepository iptvRepository = this.repository;
        if (iptvRepository == null) {
            Intrinsics.throwUninitializedPropertyAccessException("repository");
            iptvRepository = null;
        }
        Integer streamId = channel.getStreamId();
        if (streamId != null) {
            String strBuildStreamUrl = iptvRepository.buildStreamUrl(streamId.intValue());
            Intent intent = new Intent(this, (Class<?>) LivePlayerActivity.class);
            intent.putExtra("stream_id", channel.getStreamId().intValue());
            intent.putExtra("stream_name", channel.getName());
            intent.putExtra("stream_icon", channel.getStreamIcon());
            Integer num = channel.getNum();
            if (num == null || (string = num.toString()) == null) {
                string = "";
            }
            intent.putExtra(LiveChannelsActivity.EXTRA_STREAM_NUM, string);
            intent.putExtra(LiveChannelsActivity.EXTRA_STREAM_URL, strBuildStreamUrl);
            startActivity(intent);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void openMovieDetails(VodStream movie) {
        Intent intent = new Intent(this, (Class<?>) VodDetailsActivity.class);
        Integer streamId = movie.getStreamId();
        intent.putExtra("stream_id", streamId != null ? streamId.intValue() : 0);
        String name = movie.getName();
        if (name == null) {
            name = "";
        }
        intent.putExtra("stream_name", name);
        String streamIcon = movie.getStreamIcon();
        if (streamIcon == null) {
            streamIcon = "";
        }
        intent.putExtra("stream_icon", streamIcon);
        String rating = movie.getRating();
        intent.putExtra(VodDetailsActivity.EXTRA_STREAM_RATING, rating != null ? rating : "");
        String containerExtension = movie.getContainerExtension();
        if (containerExtension == null) {
            containerExtension = "mp4";
        }
        intent.putExtra(VodDetailsActivity.EXTRA_CONTAINER_EXT, containerExtension);
        startActivity(intent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void openSeriesDetails(SeriesItem series) {
        Intent intent = new Intent(this, (Class<?>) EpisodeActivity.class);
        Integer seriesId = series.getSeriesId();
        intent.putExtra(EpisodeActivity.EXTRA_SERIES_ID, seriesId != null ? seriesId.intValue() : 0);
        String name = series.getName();
        if (name == null) {
            name = "";
        }
        intent.putExtra(EpisodeActivity.EXTRA_SERIES_NAME, name);
        String cover = series.getCover();
        if (cover == null) {
            cover = "";
        }
        intent.putExtra(EpisodeActivity.EXTRA_SERIES_COVER, cover);
        String plot = series.getPlot();
        if (plot == null) {
            plot = "";
        }
        intent.putExtra(EpisodeActivity.EXTRA_SERIES_PLOT, plot);
        String cast = series.getCast();
        if (cast == null) {
            cast = "";
        }
        intent.putExtra(EpisodeActivity.EXTRA_SERIES_CAST, cast);
        String genre = series.getGenre();
        if (genre == null) {
            genre = "";
        }
        intent.putExtra(EpisodeActivity.EXTRA_SERIES_GENRE, genre);
        String rating = series.getRating();
        intent.putExtra(EpisodeActivity.EXTRA_SERIES_RATING, rating != null ? rating : "");
        startActivity(intent);
    }
}

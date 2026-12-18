package com.studio.gpcpro.iptv.ui.live;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Toast;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.LifecycleOwnerKt;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestBuilder;
import com.studio.gpcpro.R;
import com.studio.gpcpro.databinding.ActivityLiveChannelsBinding;
import com.studio.gpcpro.iptv.data.FavoritesManager;
import com.studio.gpcpro.iptv.data.IptvRepository;
import com.studio.gpcpro.iptv.data.ParentalManager;
import com.studio.gpcpro.iptv.data.SessionManager;
import com.studio.gpcpro.iptv.model.Category;
import com.studio.gpcpro.iptv.model.EpgProgram;
import com.studio.gpcpro.iptv.model.LiveStream;
import com.studio.gpcpro.iptv.ui.BaseActivity;
import com.studio.gpcpro.iptv.ui.live.adapter.EpgAdapter;
import com.studio.gpcpro.iptv.ui.live.adapter.LiveCategoryAdapter;
import com.studio.gpcpro.iptv.ui.live.adapter.LiveChannelAdapter;
import com.studio.gpcpro.iptv.ui.passwords.ParentalControlDialog;
import com.studio.gpcpro.iptv.utils.CategoryCountHelper;
import com.studio.gpcpro.iptv.utils.CloudSyncManager;
import com.studio.gpcpro.iptv.utils.LiveChannelCatalog;
import com.studio.gpcpro.iptv.utils.LiveGroupHelper;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CancellationException;
import kotlin.Metadata;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CoroutineDispatcher;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Dispatchers;
import kotlinx.coroutines.Job;

/* JADX INFO: compiled from: LiveChannelsActivity.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class LiveChannelsActivity extends BaseActivity {
    private static final long EPG_DEBOUNCE_MS = 900;
    public static final String EXTRA_STREAM_ICON = "stream_icon";
    public static final String EXTRA_STREAM_ID = "stream_id";
    public static final String EXTRA_STREAM_NAME = "stream_name";
    public static final String EXTRA_STREAM_NUM = "stream_num";
    public static final String EXTRA_STREAM_URL = "stream_url";
    private static final String FAVORITES_CATEGORY_ID = "__favorites_live__";
    private static final long FAVORITE_TOGGLE_DEBOUNCE_MS = 1200;
    private static final String HISTORY_CATEGORY_ID = "__history_live__";
    private static final String KEY_LAST_CATEGORY_ID = "last_category_id";
    private static final String KEY_LAST_STREAM_ICON = "last_stream_icon";
    private static final String KEY_LAST_STREAM_ID = "last_stream_id";
    private static final String KEY_LAST_STREAM_NAME = "last_stream_name";
    private static final String KEY_LAST_STREAM_NUM = "last_stream_num";
    private static final String KEY_LAST_STREAM_URL = "last_stream_url";
    private static final String PREFS_LAST_CHANNEL = "last_channel";
    public List<LiveStream> allChannels = CollectionsKt.emptyList();
    public List<LiveStream> allLiveCatalog = CollectionsKt.emptyList();
    public ActivityLiveChannelsBinding binding;
    public LiveCategoryAdapter categoryAdapter;
    public LiveChannelAdapter channelAdapter;
    public String currentStreamUrl;
    public EpgAdapter epgAdapter;
    public Job epgJob;
    public ExoPlayer exoPlayer;
    public FavoritesManager favoritesManager;
    public String lastCategoryId;
    public long lastEpgRequestAtMs;
    public Integer lastEpgStreamId;
    public long lastFavoriteToggleAtMs;
    public Integer lastFavoriteToggleStreamId;
    public int lastStreamId;
    public ParentalManager parentalManager;
    public String pendingBgUrl;
    public IptvRepository repository;
    public Category selectedCategory;

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity$ensureAllLiveCatalogLoaded$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: LiveChannelsActivity.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity", f = "LiveChannelsActivity.kt", i = {0}, l = {335}, m = "ensureAllLiveCatalogLoaded", n = {"this"}, s = {"L$0"})
    final class C00791 extends ContinuationImpl {
        Object L$0;
        int label;
        /* synthetic */ Object result;

        C00791(Continuation<? super C00791> continuation) {
            super((Continuation) continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Integer.MIN_VALUE;
            return LiveChannelsActivity.this.ensureAllLiveCatalogLoaded(this);
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityLiveChannelsBinding activityLiveChannelsBindingInflate = ActivityLiveChannelsBinding.inflate(getLayoutInflater());
        Intrinsics.checkNotNullExpressionValue(activityLiveChannelsBindingInflate, "inflate(...)");
        this.binding = activityLiveChannelsBindingInflate;
        if (activityLiveChannelsBindingInflate == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLiveChannelsBindingInflate = null;
        }
        setContentView(activityLiveChannelsBindingInflate.getRoot());
        LiveChannelsActivity liveChannelsActivity = this;
        this.repository = new IptvRepository(new SessionManager(liveChannelsActivity));
        this.parentalManager = new ParentalManager(liveChannelsActivity);
        this.favoritesManager = new FavoritesManager(liveChannelsActivity);
        setupAdapters();
        setupSearch();
        setupListeners();
        setupBackgroundPlayer();
        restoreLastChannel();
        loadCategories();
    }

    public final void setupAdapters() {
        this.categoryAdapter = new LiveCategoryAdapter(new Function1<Category, Unit>() { // from class: com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity.setupAdapters.1
            

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(Category category) {
                invoke2(category);
                return Unit.INSTANCE;
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2(Category category) {
                Intrinsics.checkNotNullParameter(category, "category");
                LiveChannelsActivity.this.loadChannelsByCategory(category);
            }
        });
        this.channelAdapter = new LiveChannelAdapter(new Function1<LiveStream, Unit>() { // from class: com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity.setupAdapters.2
            

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(LiveStream liveStream) {
                invoke2(liveStream);
                return Unit.INSTANCE;
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2(LiveStream channel) {
                Intrinsics.checkNotNullParameter(channel, "channel");
                LiveChannelsActivity.this.openPlayer(channel);
            }
        }, new Function1<LiveStream, Unit>() { // from class: com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity.setupAdapters.3
            

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(LiveStream liveStream) {
                invoke2(liveStream);
                return Unit.INSTANCE;
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2(LiveStream channel) {
                Intrinsics.checkNotNullParameter(channel, "channel");
                LiveChannelsActivity.this.loadEpg(channel);
            }
        }, new Function1<LiveStream, Unit>() { // from class: com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity.setupAdapters.4
            

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(LiveStream liveStream) {
                invoke2(liveStream);
                return Unit.INSTANCE;
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2(LiveStream channel) {
                Intrinsics.checkNotNullParameter(channel, "channel");
                LiveChannelsActivity.this.toggleFavoriteChannel(channel);
            }
        }, new Function1<LiveStream, Boolean>() { // from class: com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity.setupAdapters.5
            

            /* JADX WARN: Code duplicated, block: B:10:0x0027  */
            @Override // kotlin.jvm.functions.Function1
            public final Boolean invoke(LiveStream channel) {
                boolean z;
                Intrinsics.checkNotNullParameter(channel, "channel");
                Integer streamId = channel.getStreamId();
                if (streamId == null) {
                    z = false;
                } else {
                    FavoritesManager favoritesManager = LiveChannelsActivity.this.favoritesManager;
                    if (favoritesManager == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("favoritesManager");
                        favoritesManager = null;
                    }
                    if (LiveGroupHelper.isFavorite(LiveChannelsActivity.this, favoritesManager, streamId.intValue())) {
                        z = true;
                    } else {
                        z = false;
                    }
                }
                return Boolean.valueOf(z);
            }
        });
        this.epgAdapter = new EpgAdapter();
        ActivityLiveChannelsBinding activityLiveChannelsBinding = this.binding;
        EpgAdapter epgAdapter = null;
        if (activityLiveChannelsBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLiveChannelsBinding = null;
        }
        RecyclerView recyclerView = activityLiveChannelsBinding.rvCategories;
        recyclerView.setLayoutManager(new LinearLayoutManager(this) { // from class: com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity$setupAdapters$6$1

            @Override // androidx.recyclerview.widget.RecyclerView.LayoutManager
            public View onInterceptFocusSearch(View focused, int direction) {
                Intrinsics.checkNotNullParameter(focused, "focused");
                return (direction == 130 && getPosition(focused) == getItemCount() + (-1)) ? focused : super.onInterceptFocusSearch(focused, direction);
            }
        });
        LiveCategoryAdapter liveCategoryAdapter = this.categoryAdapter;
        if (liveCategoryAdapter == null) {
            Intrinsics.throwUninitializedPropertyAccessException("categoryAdapter");
            liveCategoryAdapter = null;
        }
        recyclerView.setAdapter(liveCategoryAdapter);
        ActivityLiveChannelsBinding activityLiveChannelsBinding2 = this.binding;
        if (activityLiveChannelsBinding2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLiveChannelsBinding2 = null;
        }
        RecyclerView recyclerView2 = activityLiveChannelsBinding2.rvChannels;
        recyclerView2.setLayoutManager(new LinearLayoutManager(this) { // from class: com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity$setupAdapters$7$1
            

            @Override // androidx.recyclerview.widget.RecyclerView.LayoutManager
            public View onInterceptFocusSearch(View focused, int direction) {
                Intrinsics.checkNotNullParameter(focused, "focused");
                return (direction == 130 && getPosition(focused) == getItemCount() + (-1)) ? focused : super.onInterceptFocusSearch(focused, direction);
            }
        });
        LiveChannelAdapter liveChannelAdapter = this.channelAdapter;
        if (liveChannelAdapter == null) {
            Intrinsics.throwUninitializedPropertyAccessException("channelAdapter");
            liveChannelAdapter = null;
        }
        recyclerView2.setAdapter(liveChannelAdapter);
        ActivityLiveChannelsBinding activityLiveChannelsBinding3 = this.binding;
        if (activityLiveChannelsBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLiveChannelsBinding3 = null;
        }
        RecyclerView recyclerView3 = activityLiveChannelsBinding3.rvEpg;
        recyclerView3.setLayoutManager(new LinearLayoutManager(this) { // from class: com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity$setupAdapters$8$1
            

            @Override // androidx.recyclerview.widget.RecyclerView.LayoutManager
            public View onInterceptFocusSearch(View focused, int direction) {
                Intrinsics.checkNotNullParameter(focused, "focused");
                return (direction == 130 && getPosition(focused) == getItemCount() + (-1)) ? focused : super.onInterceptFocusSearch(focused, direction);
            }
        });
        EpgAdapter epgAdapter2 = this.epgAdapter;
        if (epgAdapter2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("epgAdapter");
        } else {
            epgAdapter = epgAdapter2;
        }
        recyclerView3.setAdapter(epgAdapter);
    }

    public final void setupSearch() {
        ActivityLiveChannelsBinding activityLiveChannelsBinding = this.binding;
        ActivityLiveChannelsBinding activityLiveChannelsBinding2 = null;
        if (activityLiveChannelsBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLiveChannelsBinding = null;
        }
        activityLiveChannelsBinding.etSearch.addTextChangedListener(new TextWatcher() { // from class: com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity.setupSearch.1
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable s) {
                LiveChannelsActivity liveChannelsActivity = LiveChannelsActivity.this;
                String string = s != null ? s.toString() : null;
                if (string == null) {
                    string = "";
                }
                liveChannelsActivity.filterChannels(string);
            }
        });
        ActivityLiveChannelsBinding activityLiveChannelsBinding3 = this.binding;
        if (activityLiveChannelsBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            activityLiveChannelsBinding2 = activityLiveChannelsBinding3;
        }
        activityLiveChannelsBinding2.etSearch.setShowSoftInputOnFocus(false);
        activityLiveChannelsBinding2.etSearch.clearFocus();
        getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        activityLiveChannelsBinding2.rvChannels.requestFocus();
        activityLiveChannelsBinding2.etSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                LiveChannelsActivity.setupSearch$lambda$4$lambda$3(LiveChannelsActivity.this, view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupSearch$lambda$4(final LiveChannelsActivity this$0, final View view, boolean z) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if (z) {
            view.postDelayed(new Runnable() { // from class: com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    LiveChannelsActivity.setupSearch$lambda$4$lambda$3(this$0, view);
                }
            }, 200L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupSearch$lambda$4$lambda$3(LiveChannelsActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Object systemService = this$0.getSystemService("input_method");
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.view.inputmethod.InputMethodManager");
        ((InputMethodManager) systemService).showSoftInput(view, 1);
    }

    public final void setupListeners() {
        ActivityLiveChannelsBinding activityLiveChannelsBinding = this.binding;
        if (activityLiveChannelsBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLiveChannelsBinding = null;
        }
        activityLiveChannelsBinding.btnBack.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                LiveChannelsActivity.setupListeners$lambda$5(LiveChannelsActivity.this, view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupListeners$lambda$5(LiveChannelsActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.finish();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void filterChannels(String query) {
        String str = query;
        LiveChannelAdapter liveChannelAdapter = null;
        if (StringsKt.isBlank(str)) {
            LiveChannelAdapter liveChannelAdapter2 = this.channelAdapter;
            if (liveChannelAdapter2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("channelAdapter");
            } else {
                liveChannelAdapter = liveChannelAdapter2;
            }
            List<LiveStream> list = this.allChannels;
            liveChannelAdapter.submitList(list);
            CategoryCountHelper.updateLiveCountBadge(this, list);
            return;
        }
        List<LiveStream> list2 = this.allChannels;
        ArrayList arrayList = new ArrayList();
        for (Object obj : list2) {
            String name = ((LiveStream) obj).getName();
            if (name != null && StringsKt.contains((CharSequence) name, (CharSequence) str, true)) {
                arrayList.add(obj);
            }
        }
        ArrayList arrayList2 = arrayList;
        LiveChannelAdapter liveChannelAdapter3 = this.channelAdapter;
        if (liveChannelAdapter3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("channelAdapter");
        } else {
            liveChannelAdapter = liveChannelAdapter3;
        }
        liveChannelAdapter.submitList(arrayList2);
        CategoryCountHelper.updateLiveCountBadge(this, arrayList2);
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity$loadCategories$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: LiveChannelsActivity.kt */
        @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity$loadCategories$1", f = "LiveChannelsActivity.kt", i = {2}, l = {195, 214, 233}, m = "invokeSuspend", n = {"allCategory"}, s = {"L$0"})
    final class C00801 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        Object L$0;
        int label;

        C00801(Continuation<? super C00801> continuation) {
            super(2, (Continuation) continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation) LiveChannelsActivity.this.new C00801((Continuation) continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((C00801) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        /* JADX WARN: Code duplicated, block: B:50:0x0136 A[Catch: Exception -> 0x0030, TryCatch #0 {Exception -> 0x0030, blocks: (B:8:0x001a, B:75:0x01a3, B:77:0x01b5, B:78:0x01b8, B:80:0x01c7, B:82:0x01cc, B:12:0x0027, B:48:0x0123, B:50:0x0136, B:52:0x013b, B:54:0x014e, B:55:0x0151, B:57:0x0159, B:58:0x015d, B:60:0x0163, B:66:0x0178, B:63:0x0170, B:68:0x017d, B:69:0x0182, B:13:0x002c, B:21:0x0051, B:24:0x009f, B:25:0x00a3, B:27:0x00b1, B:30:0x00b9, B:31:0x00be, B:33:0x00c4, B:39:0x00db, B:41:0x00ee, B:42:0x00f2, B:44:0x00fd, B:45:0x0103, B:36:0x00d5, B:71:0x0185, B:18:0x0036), top: B:87:0x000e }] */
        /* JADX WARN: Code duplicated, block: B:51:0x013a  */
        /* JADX WARN: Code duplicated, block: B:54:0x014e A[Catch: Exception -> 0x0030, TryCatch #0 {Exception -> 0x0030, blocks: (B:8:0x001a, B:75:0x01a3, B:77:0x01b5, B:78:0x01b8, B:80:0x01c7, B:82:0x01cc, B:12:0x0027, B:48:0x0123, B:50:0x0136, B:52:0x013b, B:54:0x014e, B:55:0x0151, B:57:0x0159, B:58:0x015d, B:60:0x0163, B:66:0x0178, B:63:0x0170, B:68:0x017d, B:69:0x0182, B:13:0x002c, B:21:0x0051, B:24:0x009f, B:25:0x00a3, B:27:0x00b1, B:30:0x00b9, B:31:0x00be, B:33:0x00c4, B:39:0x00db, B:41:0x00ee, B:42:0x00f2, B:44:0x00fd, B:45:0x0103, B:36:0x00d5, B:71:0x0185, B:18:0x0036), top: B:87:0x000e }] */
        /* JADX WARN: Code duplicated, block: B:57:0x0159 A[Catch: Exception -> 0x0030, TryCatch #0 {Exception -> 0x0030, blocks: (B:8:0x001a, B:75:0x01a3, B:77:0x01b5, B:78:0x01b8, B:80:0x01c7, B:82:0x01cc, B:12:0x0027, B:48:0x0123, B:50:0x0136, B:52:0x013b, B:54:0x014e, B:55:0x0151, B:57:0x0159, B:58:0x015d, B:60:0x0163, B:66:0x0178, B:63:0x0170, B:68:0x017d, B:69:0x0182, B:13:0x002c, B:21:0x0051, B:24:0x009f, B:25:0x00a3, B:27:0x00b1, B:30:0x00b9, B:31:0x00be, B:33:0x00c4, B:39:0x00db, B:41:0x00ee, B:42:0x00f2, B:44:0x00fd, B:45:0x0103, B:36:0x00d5, B:71:0x0185, B:18:0x0036), top: B:87:0x000e }] */
        /* JADX WARN: Code duplicated, block: B:60:0x0163 A[Catch: Exception -> 0x0030, TryCatch #0 {Exception -> 0x0030, blocks: (B:8:0x001a, B:75:0x01a3, B:77:0x01b5, B:78:0x01b8, B:80:0x01c7, B:82:0x01cc, B:12:0x0027, B:48:0x0123, B:50:0x0136, B:52:0x013b, B:54:0x014e, B:55:0x0151, B:57:0x0159, B:58:0x015d, B:60:0x0163, B:66:0x0178, B:63:0x0170, B:68:0x017d, B:69:0x0182, B:13:0x002c, B:21:0x0051, B:24:0x009f, B:25:0x00a3, B:27:0x00b1, B:30:0x00b9, B:31:0x00be, B:33:0x00c4, B:39:0x00db, B:41:0x00ee, B:42:0x00f2, B:44:0x00fd, B:45:0x0103, B:36:0x00d5, B:71:0x0185, B:18:0x0036), top: B:87:0x000e }] */
        /* JADX WARN: Code duplicated, block: B:68:0x017d A[Catch: Exception -> 0x0030, TryCatch #0 {Exception -> 0x0030, blocks: (B:8:0x001a, B:75:0x01a3, B:77:0x01b5, B:78:0x01b8, B:80:0x01c7, B:82:0x01cc, B:12:0x0027, B:48:0x0123, B:50:0x0136, B:52:0x013b, B:54:0x014e, B:55:0x0151, B:57:0x0159, B:58:0x015d, B:60:0x0163, B:66:0x0178, B:63:0x0170, B:68:0x017d, B:69:0x0182, B:13:0x002c, B:21:0x0051, B:24:0x009f, B:25:0x00a3, B:27:0x00b1, B:30:0x00b9, B:31:0x00be, B:33:0x00c4, B:39:0x00db, B:41:0x00ee, B:42:0x00f2, B:44:0x00fd, B:45:0x0103, B:36:0x00d5, B:71:0x0185, B:18:0x0036), top: B:87:0x000e }] */
        /* JADX WARN: Code duplicated, block: B:77:0x01b5 A[Catch: Exception -> 0x0030, TryCatch #0 {Exception -> 0x0030, blocks: (B:8:0x001a, B:75:0x01a3, B:77:0x01b5, B:78:0x01b8, B:80:0x01c7, B:82:0x01cc, B:12:0x0027, B:48:0x0123, B:50:0x0136, B:52:0x013b, B:54:0x014e, B:55:0x0151, B:57:0x0159, B:58:0x015d, B:60:0x0163, B:66:0x0178, B:63:0x0170, B:68:0x017d, B:69:0x0182, B:13:0x002c, B:21:0x0051, B:24:0x009f, B:25:0x00a3, B:27:0x00b1, B:30:0x00b9, B:31:0x00be, B:33:0x00c4, B:39:0x00db, B:41:0x00ee, B:42:0x00f2, B:44:0x00fd, B:45:0x0103, B:36:0x00d5, B:71:0x0185, B:18:0x0036), top: B:87:0x000e }] */
        /* JADX WARN: Code duplicated, block: B:80:0x01c7 A[Catch: Exception -> 0x0030, TryCatch #0 {Exception -> 0x0030, blocks: (B:8:0x001a, B:75:0x01a3, B:77:0x01b5, B:78:0x01b8, B:80:0x01c7, B:82:0x01cc, B:12:0x0027, B:48:0x0123, B:50:0x0136, B:52:0x013b, B:54:0x014e, B:55:0x0151, B:57:0x0159, B:58:0x015d, B:60:0x0163, B:66:0x0178, B:63:0x0170, B:68:0x017d, B:69:0x0182, B:13:0x002c, B:21:0x0051, B:24:0x009f, B:25:0x00a3, B:27:0x00b1, B:30:0x00b9, B:31:0x00be, B:33:0x00c4, B:39:0x00db, B:41:0x00ee, B:42:0x00f2, B:44:0x00fd, B:45:0x0103, B:36:0x00d5, B:71:0x0185, B:18:0x0036), top: B:87:0x000e }] */
        /* JADX WARN: Code duplicated, block: B:81:0x01cb  */
        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            Category category;
            List<LiveStream> listProcessChannels;
            LiveChannelAdapter liveChannelAdapter;
            LiveChannelsActivity liveChannelsActivity;
            LiveCategoryAdapter liveCategoryAdapter;
            int i;
            Iterator<LiveStream> it;
            Integer streamId;
            List list;
            LiveChannelsActivity liveChannelsActivity2;
            LiveCategoryAdapter liveCategoryAdapter2;
            LiveChannelAdapter liveChannelAdapter2;
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i2 = this.label;
            int i3 = -1;
            int i4 = 0;
            LiveChannelAdapter liveChannelAdapter3 = null;
            try {
                if (i2 == 0) {
                    ResultKt.throwOnFailure(obj);
                    this.label = 1;
                    obj = BuildersKt.withContext(Dispatchers.getIO(), new LiveChannelsActivity$loadCategories$1$categories$1(LiveChannelsActivity.this, null), this);
                    if (obj == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                } else {
                    if (i2 != 1) {
                        if (i2 != 2) {
                            if (i2 != 3) {
                                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                            }
                            category = (Category) this.L$0;
                            ResultKt.throwOnFailure(obj);
                            list = (List) obj;
                            LiveChannelsActivity.this.selectedCategory = category;
                            liveChannelsActivity2 = LiveChannelsActivity.this;
                            liveChannelsActivity2.allLiveCatalog = list;
                            liveCategoryAdapter2 = liveChannelsActivity2.categoryAdapter;
                            if (liveCategoryAdapter2 != null) {
                                CategoryCountHelper.applyLiveCounts(liveChannelsActivity2, liveCategoryAdapter2, list);
                            }
                            List<LiveStream> listProcessChannels2 = LiveGroupHelper.processChannels(liveChannelsActivity2, list);
                            liveChannelsActivity2.allChannels = listProcessChannels2;
                            liveChannelAdapter2 = LiveChannelsActivity.this.channelAdapter;
                            if (liveChannelAdapter2 == null) {
                                Intrinsics.throwUninitializedPropertyAccessException("channelAdapter");
                            } else {
                                liveChannelAdapter3 = liveChannelAdapter2;
                            }
                            liveChannelAdapter3.submitList(listProcessChannels2);
                            CategoryCountHelper.updateLiveCountBadge(LiveChannelsActivity.this, listProcessChannels2);
                            CategoryCountHelper.restoreInitialCategory(LiveChannelsActivity.this);
                            LiveChannelsActivity.this.focusLastOrFirstChannel(listProcessChannels2);
                            return Unit.INSTANCE;
                        }
                        ResultKt.throwOnFailure(obj);
                        LiveChannelsActivity liveChannelsActivity3 = LiveChannelsActivity.this;
                        listProcessChannels = LiveGroupHelper.processChannels(liveChannelsActivity3, (List) obj);
                        liveChannelsActivity3.allChannels = listProcessChannels;
                        liveChannelAdapter = LiveChannelsActivity.this.channelAdapter;
                        if (liveChannelAdapter == null) {
                            Intrinsics.throwUninitializedPropertyAccessException("channelAdapter");
                        } else {
                            liveChannelAdapter3 = liveChannelAdapter;
                        }
                        liveChannelAdapter3.submitList(listProcessChannels);
                        CategoryCountHelper.updateLiveCountBadge(LiveChannelsActivity.this, listProcessChannels);
                        liveChannelsActivity = LiveChannelsActivity.this;
                        CategoryCountHelper.restoreInitialCategory(liveChannelsActivity);
                        liveCategoryAdapter = liveChannelsActivity.categoryAdapter;
                        if (liveCategoryAdapter != null) {
                            CategoryCountHelper.applyLiveQuickCountsFallback(liveChannelsActivity, liveCategoryAdapter);
                        }
                        LiveChannelsActivity.this.focusLastOrFirstChannel(listProcessChannels);
                        return Unit.INSTANCE;
                    }
                    ResultKt.throwOnFailure(obj);
                }
                Category category2 = new Category(LiveChannelsActivity.FAVORITES_CATEGORY_ID, LiveChannelsActivity.this.getString(R.string.category_favorites), null);
                Category category3 = new Category(LiveChannelsActivity.HISTORY_CATEGORY_ID, LiveChannelsActivity.this.getString(R.string.category_history_live), null);
                Category category4 = new Category(null, LiveChannelsActivity.this.getString(R.string.nav_channels), null);
                List<Category> listPlus = CollectionsKt.plus((Collection) java.util.Arrays.asList(category2, category3, category4), (Iterable) obj);
                LiveCategoryAdapter liveCategoryAdapter3 = LiveChannelsActivity.this.categoryAdapter;
                if (liveCategoryAdapter3 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("categoryAdapter");
                    liveCategoryAdapter3 = null;
                }
                liveCategoryAdapter3.submitList(listPlus);
                String str = LiveChannelsActivity.this.lastCategoryId;
                String str2 = str;
                if (str2 != null && !StringsKt.isBlank(str2)) {
                    Iterator<Category> it2 = listPlus.iterator();
                    int i5 = 0;
                    while (true) {
                        if (!it2.hasNext()) {
                            i5 = -1;
                            break;
                        }
                        if (Intrinsics.areEqual(it2.next().getCategoryId(), str)) {
                            break;
                        }
                        i5++;
                    }
                    if (i5 >= 0) {
                        LiveChannelsActivity.this.selectedCategory = listPlus.get(i5);
                        LiveCategoryAdapter liveCategoryAdapter4 = LiveChannelsActivity.this.categoryAdapter;
                        if (liveCategoryAdapter4 == null) {
                            Intrinsics.throwUninitializedPropertyAccessException("categoryAdapter");
                            liveCategoryAdapter4 = null;
                        }
                        liveCategoryAdapter4.selectPosition(i5);
                        ActivityLiveChannelsBinding activityLiveChannelsBinding = LiveChannelsActivity.this.binding;
                        if (activityLiveChannelsBinding == null) {
                            Intrinsics.throwUninitializedPropertyAccessException("binding");
                            activityLiveChannelsBinding = null;
                        }
                        activityLiveChannelsBinding.rvCategories.scrollToPosition(i5);
                        this.label = 2;
                        obj = BuildersKt.withContext(Dispatchers.getIO(), new LiveChannelsActivity$loadCategories$1$channels$1(LiveChannelsActivity.this, str, null), this);
                        if (obj == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        LiveChannelsActivity liveChannelsActivity4 = LiveChannelsActivity.this;
                        listProcessChannels = LiveGroupHelper.processChannels(liveChannelsActivity4, (List) obj);
                        liveChannelsActivity4.allChannels = listProcessChannels;
                        liveChannelAdapter = LiveChannelsActivity.this.channelAdapter;
                        if (liveChannelAdapter == null) {
                            Intrinsics.throwUninitializedPropertyAccessException("channelAdapter");
                        } else {
                            liveChannelAdapter3 = liveChannelAdapter;
                        }
                        liveChannelAdapter3.submitList(listProcessChannels);
                        CategoryCountHelper.updateLiveCountBadge(LiveChannelsActivity.this, listProcessChannels);
                        liveChannelsActivity = LiveChannelsActivity.this;
                        CategoryCountHelper.restoreInitialCategory(liveChannelsActivity);
                        liveCategoryAdapter = liveChannelsActivity.categoryAdapter;
                        if (liveCategoryAdapter != null) {
                            CategoryCountHelper.applyLiveQuickCountsFallback(liveChannelsActivity, liveCategoryAdapter);
                        }
                        LiveChannelsActivity.this.focusLastOrFirstChannel(listProcessChannels);
                        return Unit.INSTANCE;
                    }
                }
                this.L$0 = category4;
                this.label = 3;
                obj = BuildersKt.withContext(Dispatchers.getIO(), new LiveChannelsActivity$loadCategories$1$channels$2(LiveChannelsActivity.this, null), this);
                if (obj == coroutine_suspended) {
                    return coroutine_suspended;
                }
                category = category4;
                list = (List) obj;
                LiveChannelsActivity.this.selectedCategory = category;
                liveChannelsActivity2 = LiveChannelsActivity.this;
                liveChannelsActivity2.allLiveCatalog = list;
                liveCategoryAdapter2 = liveChannelsActivity2.categoryAdapter;
                if (liveCategoryAdapter2 != null) {
                    CategoryCountHelper.applyLiveCounts(liveChannelsActivity2, liveCategoryAdapter2, list);
                }
                List<LiveStream> listProcessChannels3 = LiveGroupHelper.processChannels(liveChannelsActivity2, list);
                liveChannelsActivity2.allChannels = listProcessChannels3;
                liveChannelAdapter2 = LiveChannelsActivity.this.channelAdapter;
                if (liveChannelAdapter2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("channelAdapter");
                } else {
                    liveChannelAdapter3 = liveChannelAdapter2;
                }
                liveChannelAdapter3.submitList(listProcessChannels3);
                CategoryCountHelper.updateLiveCountBadge(LiveChannelsActivity.this, listProcessChannels3);
                CategoryCountHelper.restoreInitialCategory(LiveChannelsActivity.this);
                LiveChannelsActivity.this.focusLastOrFirstChannel(listProcessChannels3);
                return Unit.INSTANCE;
            } catch (Exception e) {
                e.printStackTrace();
            }
            return Unit.INSTANCE;
        }
    }

    public final void loadCategories() {
        BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), kotlin.coroutines.EmptyCoroutineContext.INSTANCE, kotlinx.coroutines.CoroutineStart.DEFAULT, new C00801(null));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void loadChannelsByCategory(final Category category) {
        this.selectedCategory = category;
        if (Intrinsics.areEqual(category.getCategoryId(), FAVORITES_CATEGORY_ID)) {
            loadFavoriteChannels();
            return;
        }
        if (Intrinsics.areEqual(category.getCategoryId(), HISTORY_CATEGORY_ID)) {
            loadHistoryChannels();
            return;
        }
        ParentalManager parentalManager = this.parentalManager;
        if (parentalManager == null) {
            Intrinsics.throwUninitializedPropertyAccessException("parentalManager");
            parentalManager = null;
        }
        if (parentalManager.isAdultCategory(category.getCategoryName())) {
            showPinCheck(new Function0<Unit>() { // from class: com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity.loadChannelsByCategory.1
                /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
                

                @Override // kotlin.jvm.functions.Function0
                public /* bridge */ /* synthetic */ Unit invoke() {
                    invoke2();
                    return Unit.INSTANCE;
                }

                /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
                public final void invoke2() {
                    LiveChannelsActivity.this.doLoadChannelsByCategory(category);
                }
            });
        } else {
            doLoadChannelsByCategory(category);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void doLoadChannelsByCategory(Category category) {
        Log.d("LiveChannels", "doLoadChannelsByCategory: " + category.getCategoryName() + " id=" + category.getCategoryId());
        List<LiveStream> cachedCatalog = this.allLiveCatalog;
        if (cachedCatalog != null && !cachedCatalog.isEmpty()) {
            List<LiveStream> filtered;
            String catId = category.getCategoryId();
            if (catId == null) {
                filtered = cachedCatalog;
            } else {
                filtered = new java.util.ArrayList<>();
                for (LiveStream item : cachedCatalog) {
                    if (catId.equals(item.getCategoryId())) {
                        filtered.add(item);
                    }
                }
            }
            if (!filtered.isEmpty()) {
                applyLoadedChannels(category, filtered);
                return;
            }
        }
        Toast.makeText(this, getString(R.string.loading_category_prefix) + category.getCategoryName() + "...", 0).show();
        BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), kotlin.coroutines.EmptyCoroutineContext.INSTANCE, kotlinx.coroutines.CoroutineStart.DEFAULT, new AnonymousClass1(category, this, null));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void applyLoadedChannels(Category category, List<LiveStream> list) {
        Log.d("LiveChannels", "Canais carregados: " + list.size());
        List<LiveStream> listProcessChannels = LiveGroupHelper.processChannels(this, list);
        this.allChannels = listProcessChannels;
        LiveChannelAdapter liveChannelAdapter = this.channelAdapter;
        if (liveChannelAdapter == null) {
            Intrinsics.throwUninitializedPropertyAccessException("channelAdapter");
            liveChannelAdapter = null;
        }
        liveChannelAdapter.submitList(listProcessChannels);
        CategoryCountHelper.updateLiveCountBadge(this, listProcessChannels);
        CategoryCountHelper.onLiveCategoryLoaded(this, category, listProcessChannels);
        focusLastOrFirstChannel(listProcessChannels);
        ActivityLiveChannelsBinding activityLiveChannelsBinding2 = this.binding;
        if (activityLiveChannelsBinding2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLiveChannelsBinding2 = null;
        }
        if (activityLiveChannelsBinding2 != null) {
            Editable text = activityLiveChannelsBinding2.etSearch.getText();
            if (text != null) {
                text.clear();
            }
        }
        if (listProcessChannels.isEmpty()) {
            Toast.makeText(this, "Nenhum canal encontrado", 0).show();
        }
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity$doLoadChannelsByCategory$1, reason: invalid class name */
    /* JADX INFO: compiled from: LiveChannelsActivity.kt */
        @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity$doLoadChannelsByCategory$1", f = "LiveChannelsActivity.kt", i = {}, l = {269, 271}, m = "invokeSuspend", n = {}, s = {})
    final class AnonymousClass1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        final /* synthetic */ Category $category;
        int label;
        final /* synthetic */ LiveChannelsActivity this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        AnonymousClass1(Category category, LiveChannelsActivity liveChannelsActivity, Continuation<? super AnonymousClass1> continuation) {
            super(2, (Continuation) continuation);
            this.this$0 = liveChannelsActivity;
            this.$category = category;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation) new AnonymousClass1(this.$category, LiveChannelsActivity.this, (Continuation) continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((AnonymousClass1) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            List list;
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            ActivityLiveChannelsBinding activityLiveChannelsBinding = null;
            try {
                if (i == 0) {
                    ResultKt.throwOnFailure(obj);
                    if (this.$category.getCategoryId() == null) {
                        this.label = 1;
                        obj = LiveChannelsActivity.this.ensureAllLiveCatalogLoaded(this);
                        if (obj == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        list = (List) obj;
                    } else {
                        this.label = 2;
                        obj = BuildersKt.withContext(Dispatchers.getIO(), new LiveChannelsActivity$doLoadChannelsByCategory$1$channels$1(LiveChannelsActivity.this, this.$category, null), this);
                        if (obj == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        list = (List) obj;
                    }
                } else if (i == 1) {
                    ResultKt.throwOnFailure(obj);
                    list = (List) obj;
                } else {
                    if (i != 2) {
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    ResultKt.throwOnFailure(obj);
                    list = (List) obj;
                }
                LiveChannelsActivity.this.applyLoadedChannels(this.$category, list);
            } catch (Exception e) {
                Log.e("LiveChannels", "Erro ao carregar canais", e);
                Toast.makeText(LiveChannelsActivity.this, "Erro: " + e.getMessage(), 0).show();
                e.printStackTrace();
            }
            return Unit.INSTANCE;
        }
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity$loadFavoriteChannels$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: LiveChannelsActivity.kt */
        @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity$loadFavoriteChannels$1", f = "LiveChannelsActivity.kt", i = {0}, l = {294}, m = "invokeSuspend", n = {"favoriteIds"}, s = {"L$0"})
    final class C00831 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        Object L$0;
        int label;

        C00831(Continuation<? super C00831> continuation) {
            super(2, (Continuation) continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation) LiveChannelsActivity.this.new C00831((Continuation) continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((C00831) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            Set<Integer> favoriteLiveIds;
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            ActivityLiveChannelsBinding activityLiveChannelsBinding = null;
            try {
                if (i == 0) {
                    ResultKt.throwOnFailure(obj);
                    FavoritesManager favoritesManager = LiveChannelsActivity.this.favoritesManager;
                    if (favoritesManager == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("favoritesManager");
                        favoritesManager = null;
                    }
                    Set<Integer> favoriteLiveIds2 = favoritesManager.getFavoriteLiveIds();
                    this.L$0 = favoriteLiveIds2;
                    this.label = 1;
                    Object objEnsureAllLiveCatalogLoaded = LiveChannelsActivity.this.ensureAllLiveCatalogLoaded(this);
                    if (objEnsureAllLiveCatalogLoaded == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    favoriteLiveIds = favoriteLiveIds2;
                    obj = objEnsureAllLiveCatalogLoaded;
                } else {
                    if (i != 1) {
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    favoriteLiveIds = (Set) this.L$0;
                    ResultKt.throwOnFailure(obj);
                }
                List list = (List) obj;
                FavoritesManager favoritesManager2 = LiveChannelsActivity.this.favoritesManager;
                if (favoritesManager2 != null) {
                    favoriteLiveIds = favoritesManager2.getFavoriteLiveIds();
                }
                List<LiveStream> listFilterFavorites = LiveGroupHelper.filterFavorites(LiveChannelsActivity.this, list, favoriteLiveIds);
                LiveChannelsActivity.this.allChannels = listFilterFavorites;
                ActivityLiveChannelsBinding activityLiveChannelsBinding2 = LiveChannelsActivity.this.binding;
                if (activityLiveChannelsBinding2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    activityLiveChannelsBinding2 = null;
                }
                Editable text = activityLiveChannelsBinding2.etSearch.getText();
                if (text != null) {
                    text.clear();
                }
                LiveChannelAdapter liveChannelAdapter = LiveChannelsActivity.this.channelAdapter;
                if (liveChannelAdapter == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("channelAdapter");
                    liveChannelAdapter = null;
                }
                liveChannelAdapter.submitList(listFilterFavorites);
                CategoryCountHelper.onLiveFavoritesLoaded(LiveChannelsActivity.this, listFilterFavorites);
                ActivityLiveChannelsBinding activityLiveChannelsBinding3 = LiveChannelsActivity.this.binding;
                if (activityLiveChannelsBinding3 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                } else {
                    activityLiveChannelsBinding = activityLiveChannelsBinding3;
                }
                activityLiveChannelsBinding.rvChannels.scrollToPosition(0);
                if (listFilterFavorites.isEmpty()) {
                    Toast.makeText(LiveChannelsActivity.this, "Nenhum canal favorito", 0).show();
                }
            } catch (Exception e) {
                Log.e("LiveChannels", "Erro ao carregar favoritos", e);
                Toast.makeText(LiveChannelsActivity.this, "Erro: " + e.getMessage(), 0).show();
            }
            return Unit.INSTANCE;
        }
    }

    public final void loadFavoriteChannels() {
        BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), kotlin.coroutines.EmptyCoroutineContext.INSTANCE, kotlinx.coroutines.CoroutineStart.DEFAULT, new C00831(null));
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity$loadHistoryChannels$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: LiveChannelsActivity.kt */
        @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity$loadHistoryChannels$1", f = "LiveChannelsActivity.kt", i = {0}, l = {314}, m = "invokeSuspend", n = {"watchedIds"}, s = {"L$0"})
    final class C00841 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        Object L$0;
        int label;

        C00841(Continuation<? super C00841> continuation) {
            super(2, (Continuation) continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation) LiveChannelsActivity.this.new C00841((Continuation) continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((C00841) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            List<Integer> watchedLiveIds;
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            ActivityLiveChannelsBinding activityLiveChannelsBinding = null;
            try {
                if (i == 0) {
                    ResultKt.throwOnFailure(obj);
                    FavoritesManager favoritesManager = LiveChannelsActivity.this.favoritesManager;
                    if (favoritesManager == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("favoritesManager");
                        favoritesManager = null;
                    }
                    List<Integer> watchedLiveIds2 = favoritesManager.getWatchedLiveIds();
                    this.L$0 = watchedLiveIds2;
                    this.label = 1;
                    Object objEnsureAllLiveCatalogLoaded = LiveChannelsActivity.this.ensureAllLiveCatalogLoaded(this);
                    if (objEnsureAllLiveCatalogLoaded == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    watchedLiveIds = watchedLiveIds2;
                    obj = objEnsureAllLiveCatalogLoaded;
                } else {
                    if (i != 1) {
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    watchedLiveIds = (List) this.L$0;
                    ResultKt.throwOnFailure(obj);
                }
                List list = (List) obj;
                FavoritesManager favoritesManager2 = LiveChannelsActivity.this.favoritesManager;
                if (favoritesManager2 != null) {
                    watchedLiveIds = favoritesManager2.getWatchedLiveIds();
                }
                List<LiveStream> listFilterHistory = LiveGroupHelper.filterHistory(LiveChannelsActivity.this, list, watchedLiveIds);
                LiveChannelsActivity.this.allChannels = listFilterHistory;
                ActivityLiveChannelsBinding activityLiveChannelsBinding2 = LiveChannelsActivity.this.binding;
                if (activityLiveChannelsBinding2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    activityLiveChannelsBinding2 = null;
                }
                Editable text = activityLiveChannelsBinding2.etSearch.getText();
                if (text != null) {
                    text.clear();
                }
                LiveChannelAdapter liveChannelAdapter = LiveChannelsActivity.this.channelAdapter;
                if (liveChannelAdapter == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("channelAdapter");
                    liveChannelAdapter = null;
                }
                liveChannelAdapter.submitList(listFilterHistory);
                CategoryCountHelper.onLiveHistoryLoaded(LiveChannelsActivity.this, listFilterHistory);
                ActivityLiveChannelsBinding activityLiveChannelsBinding3 = LiveChannelsActivity.this.binding;
                if (activityLiveChannelsBinding3 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                } else {
                    activityLiveChannelsBinding = activityLiveChannelsBinding3;
                }
                activityLiveChannelsBinding.rvChannels.scrollToPosition(0);
                if (listFilterHistory.isEmpty()) {
                    Toast.makeText(LiveChannelsActivity.this, "Nenhum canal no histórico", 0).show();
                }
            } catch (Exception e) {
                Log.e("LiveChannels", "Erro ao carregar histórico", e);
                Toast.makeText(LiveChannelsActivity.this, "Erro: " + e.getMessage(), 0).show();
            }
            return Unit.INSTANCE;
        }
    }

    public final void loadHistoryChannels() {
        BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), kotlin.coroutines.EmptyCoroutineContext.INSTANCE, kotlinx.coroutines.CoroutineStart.DEFAULT, new C00841(null));
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:7:0x0014  */
    public final Object ensureAllLiveCatalogLoaded(Continuation<? super List<LiveStream>> continuation) {
        C00791 c00791;
        LiveChannelsActivity liveChannelsActivity;
        if (continuation instanceof C00791) {
            c00791 = (C00791) continuation;
            if ((c00791.label & Integer.MIN_VALUE) != 0) {
                c00791.label -= Integer.MIN_VALUE;
            } else {
                c00791 = new C00791((Continuation) continuation);
            }
        } else {
            c00791 = new C00791((Continuation) continuation);
        }
        Object objWithContext = c00791.result;
        Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i = c00791.label;
        if (i == 0) {
            ResultKt.throwOnFailure(objWithContext);
            CoroutineDispatcher io = Dispatchers.getIO();
            LiveChannelsActivity$ensureAllLiveCatalogLoaded$liveChannels$1 liveChannelsActivity$ensureAllLiveCatalogLoaded$liveChannels$1 = new LiveChannelsActivity$ensureAllLiveCatalogLoaded$liveChannels$1(this, null);
            c00791.L$0 = this;
            c00791.label = 1;
            objWithContext = BuildersKt.withContext(io, liveChannelsActivity$ensureAllLiveCatalogLoaded$liveChannels$1, c00791);
            if (objWithContext == coroutine_suspended) {
                return coroutine_suspended;
            }
            liveChannelsActivity = this;
        } else {
            if (i != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            liveChannelsActivity = (LiveChannelsActivity) c00791.L$0;
            ResultKt.throwOnFailure(objWithContext);
        }
        List<LiveStream> list = (List) objWithContext;
        LiveChannelCatalog.registerChannels(list);
        liveChannelsActivity.allLiveCatalog = list;
        LiveCategoryAdapter liveCategoryAdapter = liveChannelsActivity.categoryAdapter;
        if (liveCategoryAdapter != null) {
            CategoryCountHelper.applyLiveCounts(liveChannelsActivity, liveCategoryAdapter, list);
        }
        return list;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void toggleFavoriteChannel(LiveStream channel) {
        Integer streamId = channel.getStreamId();
        if (streamId != null) {
            int iIntValue = streamId.intValue();
            long jCurrentTimeMillis = System.currentTimeMillis();
            Integer num = this.lastFavoriteToggleStreamId;
            if (num != null && num.intValue() == iIntValue && jCurrentTimeMillis - this.lastFavoriteToggleAtMs < FAVORITE_TOGGLE_DEBOUNCE_MS) {
                return;
            }
            this.lastFavoriteToggleStreamId = streamId;
            this.lastFavoriteToggleAtMs = jCurrentTimeMillis;
            FavoritesManager favoritesManager = this.favoritesManager;
            if (favoritesManager == null) {
                Intrinsics.throwUninitializedPropertyAccessException("favoritesManager");
                favoritesManager = null;
            }
            boolean z = LiveGroupHelper.toggleFavorite(this, favoritesManager, iIntValue);
            LiveChannelAdapter liveChannelAdapter = this.channelAdapter;
            if (liveChannelAdapter == null) {
                Intrinsics.throwUninitializedPropertyAccessException("channelAdapter");
                liveChannelAdapter = null;
            }
            liveChannelAdapter.refreshChannelFavoriteState(channel);
            Toast.makeText(this, z ? "Canal adicionado aos favoritos" : "Canal removido dos favoritos", 0).show();
            Category category = this.selectedCategory;
            if (Intrinsics.areEqual(category != null ? category.getCategoryId() : null, FAVORITES_CATEGORY_ID)) {
                loadFavoriteChannels();
            }
        }
    }

    public final void showPinCheck(Function0<Unit> onSuccess) {
        LiveChannelsActivity liveChannelsActivity = this;
        ParentalManager parentalManager = this.parentalManager;
        if (parentalManager == null) {
            Intrinsics.throwUninitializedPropertyAccessException("parentalManager");
            parentalManager = null;
        }
        new ParentalControlDialog(liveChannelsActivity, parentalManager).showVerifyDialog(onSuccess, new Function0<Unit>() { // from class: com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity.showPinCheck.1
            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2() {
            }

            @Override // kotlin.jvm.functions.Function0
            public /* bridge */ /* synthetic */ Unit invoke() {
                invoke2();
                return Unit.INSTANCE;
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void loadEpg(LiveStream channel) {
        Integer streamId = channel.getStreamId();
        if (streamId != null) {
            int iIntValue = streamId.intValue();
            long jCurrentTimeMillis = System.currentTimeMillis();
            Integer num = this.lastEpgStreamId;
            if (num != null && num.intValue() == iIntValue && jCurrentTimeMillis - this.lastEpgRequestAtMs < EPG_DEBOUNCE_MS) {
                return;
            }
            this.lastEpgStreamId = streamId;
            this.lastEpgRequestAtMs = jCurrentTimeMillis;
            ActivityLiveChannelsBinding activityLiveChannelsBinding = this.binding;
            if (activityLiveChannelsBinding == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                activityLiveChannelsBinding = null;
            }
            activityLiveChannelsBinding.tvEpgChannelName.setText(channel.getName());
            RequestBuilder requestBuilderPlaceholder = Glide.with((FragmentActivity) this).load(channel.getStreamIcon()).placeholder(com.studio.gpcpro.R.drawable.ic_channels);
            ActivityLiveChannelsBinding activityLiveChannelsBinding2 = this.binding;
            if (activityLiveChannelsBinding2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                activityLiveChannelsBinding2 = null;
            }
            requestBuilderPlaceholder.into(activityLiveChannelsBinding2.imgEpgChannelIcon);
            Job job = this.epgJob;
            if (job != null) {
                job.cancel((CancellationException) null);
            }
            if (!com.studio.gpcpro.iptv.utils.ChannelGroupPrefs.isEpgEnabled(this)) {
                ActivityLiveChannelsBinding epgOffBinding = this.binding;
                if (epgOffBinding != null) {
                    epgOffBinding.rvEpg.setVisibility(8);
                    epgOffBinding.tvEpgEmpty.setText("Guia de programação (EPG) desativado.\nAtive em Configurações → Player.");
                    epgOffBinding.tvEpgEmpty.setVisibility(0);
                }
                return;
            }
            this.epgJob = BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), kotlin.coroutines.EmptyCoroutineContext.INSTANCE, kotlinx.coroutines.CoroutineStart.DEFAULT, new C00821(iIntValue, null));
        }
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity$loadEpg$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: LiveChannelsActivity.kt */
        @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity$loadEpg$1", f = "LiveChannelsActivity.kt", i = {}, l = {397}, m = "invokeSuspend", n = {}, s = {})
    final class C00821 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        final /* synthetic */ int $streamId;
        int label;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        C00821(int i, Continuation<? super C00821> continuation) {
            super(2, (Continuation) continuation);
            this.$streamId = i;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation) LiveChannelsActivity.this.new C00821(this.$streamId, (Continuation) continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((C00821) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        /* JADX WARN: Code duplicated, block: B:58:0x0121  */
        /* JADX WARN: Undo finally extract visitor
        java.lang.NullPointerException: Cannot invoke "Object.hashCode()" because "this.second" is null
        	at jadx.core.utils.Pair.hashCode(Pair.java:35)
        	at java.base/java.util.HashMap.hash(HashMap.java:338)
        	at java.base/java.util.HashMap.getNode(HashMap.java:568)
        	at java.base/java.util.HashMap.containsKey(HashMap.java:594)
        	at jadx.core.dex.visitors.finaly.traverser.state.TraverserGlobalCommonState.hasBlocksBeenCached(TraverserGlobalCommonState.java:35)
        	at jadx.core.dex.visitors.finaly.traverser.handlers.MergePathActivePathTraverserHandler.handle(MergePathActivePathTraverserHandler.java:174)
        	at jadx.core.dex.visitors.finaly.traverser.handlers.AbstractActivePathTraverserHandler.process(AbstractActivePathTraverserHandler.java:19)
        	at jadx.core.dex.visitors.finaly.traverser.TraverserController.processHandlerImplementations(TraverserController.java:43)
        	at jadx.core.dex.visitors.finaly.traverser.TraverserController.advance(TraverserController.java:156)
        	at jadx.core.dex.visitors.finaly.traverser.TraverserController.process(TraverserController.java:79)
        	at jadx.core.dex.visitors.finaly.MarkFinallyVisitor.findCommonInsns(MarkFinallyVisitor.java:404)
        	at jadx.core.dex.visitors.finaly.MarkFinallyVisitor.extractFinally(MarkFinallyVisitor.java:284)
        	at jadx.core.dex.visitors.finaly.MarkFinallyVisitor.processTryBlock(MarkFinallyVisitor.java:202)
        	at jadx.core.dex.visitors.finaly.MarkFinallyVisitor.visit(MarkFinallyVisitor.java:135)
         */
        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            ActivityLiveChannelsBinding activityLiveChannelsBinding;
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            ActivityLiveChannelsBinding activityLiveChannelsBinding2 = null;
            try {
                try {
                    if (i == 0) {
                        ResultKt.throwOnFailure(obj);
                        ActivityLiveChannelsBinding activityLiveChannelsBinding3 = LiveChannelsActivity.this.binding;
                        if (activityLiveChannelsBinding3 == null) {
                            Intrinsics.throwUninitializedPropertyAccessException("binding");
                            activityLiveChannelsBinding3 = null;
                        }
                        activityLiveChannelsBinding3.progressEpg.setVisibility(0);
                        ActivityLiveChannelsBinding activityLiveChannelsBinding4 = LiveChannelsActivity.this.binding;
                        if (activityLiveChannelsBinding4 == null) {
                            Intrinsics.throwUninitializedPropertyAccessException("binding");
                            activityLiveChannelsBinding4 = null;
                        }
                        activityLiveChannelsBinding4.rvEpg.setVisibility(8);
                        ActivityLiveChannelsBinding activityLiveChannelsBinding5 = LiveChannelsActivity.this.binding;
                        if (activityLiveChannelsBinding5 == null) {
                            Intrinsics.throwUninitializedPropertyAccessException("binding");
                            activityLiveChannelsBinding5 = null;
                        }
                        activityLiveChannelsBinding5.tvEpgEmpty.setVisibility(8);
                        this.label = 1;
                        obj = BuildersKt.withContext(Dispatchers.getIO(), new LiveChannelsActivity$loadEpg$1$programs$1(LiveChannelsActivity.this, this.$streamId, null), this);
                        if (obj == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                    } else {
                        if (i != 1) {
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                        }
                        ResultKt.throwOnFailure(obj);
                    }
                    List<EpgProgram> list = (List) obj;
                    if (!list.isEmpty()) {
                        EpgAdapter epgAdapter = LiveChannelsActivity.this.epgAdapter;
                        if (epgAdapter == null) {
                            Intrinsics.throwUninitializedPropertyAccessException("epgAdapter");
                            epgAdapter = null;
                        }
                        epgAdapter.submitList(list);
                        ActivityLiveChannelsBinding activityLiveChannelsBinding6 = LiveChannelsActivity.this.binding;
                        if (activityLiveChannelsBinding6 == null) {
                            Intrinsics.throwUninitializedPropertyAccessException("binding");
                            activityLiveChannelsBinding6 = null;
                        }
                        activityLiveChannelsBinding6.rvEpg.setVisibility(0);
                        ActivityLiveChannelsBinding activityLiveChannelsBinding7 = LiveChannelsActivity.this.binding;
                        if (activityLiveChannelsBinding7 == null) {
                            Intrinsics.throwUninitializedPropertyAccessException("binding");
                            activityLiveChannelsBinding7 = null;
                        }
                        activityLiveChannelsBinding7.tvEpgEmpty.setVisibility(8);
                    } else {
                        ActivityLiveChannelsBinding activityLiveChannelsBinding8 = LiveChannelsActivity.this.binding;
                        if (activityLiveChannelsBinding8 == null) {
                            Intrinsics.throwUninitializedPropertyAccessException("binding");
                            activityLiveChannelsBinding8 = null;
                        }
                        activityLiveChannelsBinding8.rvEpg.setVisibility(8);
                        ActivityLiveChannelsBinding activityLiveChannelsBinding9 = LiveChannelsActivity.this.binding;
                        if (activityLiveChannelsBinding9 == null) {
                            Intrinsics.throwUninitializedPropertyAccessException("binding");
                            activityLiveChannelsBinding9 = null;
                        }
                        activityLiveChannelsBinding9.tvEpgEmpty.setText("Este servidor não disponibiliza guia de programação (EPG).");
                        ActivityLiveChannelsBinding activityLiveChannelsBinding10 = LiveChannelsActivity.this.binding;
                        if (activityLiveChannelsBinding10 == null) {
                            Intrinsics.throwUninitializedPropertyAccessException("binding");
                            activityLiveChannelsBinding10 = null;
                        }
                        activityLiveChannelsBinding10.tvEpgEmpty.setVisibility(0);
                    }
                    activityLiveChannelsBinding = LiveChannelsActivity.this.binding;
                    if (activityLiveChannelsBinding == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                    } else {
                        activityLiveChannelsBinding2 = activityLiveChannelsBinding;
                    }
                } catch (Exception unused) {
                    ActivityLiveChannelsBinding activityLiveChannelsBinding11 = LiveChannelsActivity.this.binding;
                    if (activityLiveChannelsBinding11 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        activityLiveChannelsBinding11 = null;
                    }
                    activityLiveChannelsBinding11.tvEpgEmpty.setText("Erro ao carregar EPG");
                    ActivityLiveChannelsBinding activityLiveChannelsBinding12 = LiveChannelsActivity.this.binding;
                    if (activityLiveChannelsBinding12 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        activityLiveChannelsBinding12 = null;
                    }
                    activityLiveChannelsBinding12.tvEpgEmpty.setVisibility(0);
                    activityLiveChannelsBinding = LiveChannelsActivity.this.binding;
                    if (activityLiveChannelsBinding == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                    }
                }
                activityLiveChannelsBinding2.progressEpg.setVisibility(8);
                return Unit.INSTANCE;
            } catch (Throwable th) {
                ActivityLiveChannelsBinding activityLiveChannelsBinding13 = LiveChannelsActivity.this.binding;
                if (activityLiveChannelsBinding13 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                } else {
                    activityLiveChannelsBinding2 = activityLiveChannelsBinding13;
                }
                activityLiveChannelsBinding2.progressEpg.setVisibility(8);
                throw th;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void openPlayer(LiveStream channel) {
        String string;
        LiveStream liveStreamResolvePlayableStream = LiveGroupHelper.resolvePlayableStream(this, channel);
        IptvRepository iptvRepository = this.repository;
        FavoritesManager favoritesManager = null;
        if (iptvRepository == null) {
            Intrinsics.throwUninitializedPropertyAccessException("repository");
            iptvRepository = null;
        }
        Integer streamId = liveStreamResolvePlayableStream.getStreamId();
        if (streamId != null) {
            String strBuildStreamUrl = iptvRepository.buildStreamUrl(streamId.intValue());
            FavoritesManager favoritesManager2 = this.favoritesManager;
            if (favoritesManager2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("favoritesManager");
            } else {
                favoritesManager = favoritesManager2;
            }
            favoritesManager.addWatchedLiveChannel(liveStreamResolvePlayableStream.getStreamId().intValue());
            saveLastChannel(channel, strBuildStreamUrl);
            stopBgPlayback();
            this.pendingBgUrl = null;
            Intent intent = new Intent(this, (Class<?>) LivePlayerActivity.class);
            intent.putExtra("stream_id", liveStreamResolvePlayableStream.getStreamId().intValue());
            intent.putExtra("stream_name", liveStreamResolvePlayableStream.getName());
            intent.putExtra("stream_icon", liveStreamResolvePlayableStream.getStreamIcon());
            Integer num = liveStreamResolvePlayableStream.getNum();
            if (num == null || (string = num.toString()) == null) {
                string = "";
            }
            intent.putExtra(EXTRA_STREAM_NUM, string);
            intent.putExtra(EXTRA_STREAM_URL, strBuildStreamUrl);
            startActivity(intent);
        }
    }

    public final void saveLastChannel(LiveStream channel, String streamUrl) {
        String string;
        SharedPreferences.Editor editorEdit = getSharedPreferences(PREFS_LAST_CHANNEL, 0).edit();
        Integer streamId = channel.getStreamId();
        SharedPreferences.Editor editorPutInt = editorEdit.putInt(KEY_LAST_STREAM_ID, streamId != null ? streamId.intValue() : 0);
        String name = channel.getName();
        if (name == null) {
            name = "";
        }
        SharedPreferences.Editor editorPutString = editorPutInt.putString(KEY_LAST_STREAM_NAME, name);
        String streamIcon = channel.getStreamIcon();
        if (streamIcon == null) {
            streamIcon = "";
        }
        SharedPreferences.Editor editorPutString2 = editorPutString.putString(KEY_LAST_STREAM_ICON, streamIcon);
        Integer num = channel.getNum();
        if (num == null || (string = num.toString()) == null) {
            string = "";
        }
        SharedPreferences.Editor editorPutString3 = editorPutString2.putString(KEY_LAST_STREAM_NUM, string).putString(KEY_LAST_STREAM_URL, streamUrl);
        String categoryId = channel.getCategoryId();
        editorPutString3.putString(KEY_LAST_CATEGORY_ID, categoryId != null ? categoryId : "").apply();
    }

    public final void restoreLastChannel() {
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_LAST_CHANNEL, 0);
        String string = sharedPreferences.getString(KEY_LAST_STREAM_URL, null);
        String str = string;
        if (str == null || StringsKt.isBlank(str)) {
            return;
        }
        this.pendingBgUrl = string;
        this.lastCategoryId = sharedPreferences.getString(KEY_LAST_CATEGORY_ID, null);
        this.lastStreamId = sharedPreferences.getInt(KEY_LAST_STREAM_ID, 0);
    }

    public final void focusLastOrFirstChannel(List<LiveStream> channels) {
        if (channels == null || channels.isEmpty()) {
            return;
        }
        int targetIndex = 0;
        boolean foundLast = false;
        if (this.lastStreamId != 0) {
            for (int idx = 0; idx < channels.size(); idx++) {
                Integer sid = channels.get(idx).getStreamId();
                if (sid != null && sid.intValue() == this.lastStreamId) {
                    targetIndex = idx;
                    foundLast = true;
                    break;
                }
            }
        }
        if (foundLast && this.channelAdapter != null) {
            this.channelAdapter.selectPosition(targetIndex);
        }
        focusChannelAt(targetIndex);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void focusChannelAt(final int index) {
        ActivityLiveChannelsBinding activityLiveChannelsBinding = this.binding;
        if (activityLiveChannelsBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLiveChannelsBinding = null;
        }
        activityLiveChannelsBinding.rvChannels.post(new Runnable() { // from class: com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity$$ExternalSyntheticLambda5
            @Override // java.lang.Runnable
            public final void run() {
                LiveChannelsActivity.focusChannelAt$lambda$10(LiveChannelsActivity.this, index);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void focusChannelAt$lambda$10(final LiveChannelsActivity this$0, final int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        ActivityLiveChannelsBinding activityLiveChannelsBinding = this$0.binding;
        ActivityLiveChannelsBinding activityLiveChannelsBinding2 = null;
        if (activityLiveChannelsBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLiveChannelsBinding = null;
        }
        RecyclerView.LayoutManager layoutManager = activityLiveChannelsBinding.rvChannels.getLayoutManager();
        LinearLayoutManager linearLayoutManager = layoutManager instanceof LinearLayoutManager ? (LinearLayoutManager) layoutManager : null;
        if (linearLayoutManager != null) {
            linearLayoutManager.scrollToPositionWithOffset(i, 0);
        }
        ActivityLiveChannelsBinding activityLiveChannelsBinding3 = this$0.binding;
        if (activityLiveChannelsBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            activityLiveChannelsBinding2 = activityLiveChannelsBinding3;
        }
        activityLiveChannelsBinding2.rvChannels.postDelayed(new Runnable() { // from class: com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                LiveChannelsActivity.focusChannelAt$lambda$10$lambda$9(this$0, i);
            }
        }, 200L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void focusChannelAt$lambda$10$lambda$9(final LiveChannelsActivity this$0, final int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        ActivityLiveChannelsBinding activityLiveChannelsBinding = this$0.binding;
        ActivityLiveChannelsBinding activityLiveChannelsBinding2 = null;
        if (activityLiveChannelsBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLiveChannelsBinding = null;
        }
        RecyclerView.ViewHolder viewHolderFindViewHolderForAdapterPosition = activityLiveChannelsBinding.rvChannels.findViewHolderForAdapterPosition(i);
        if (viewHolderFindViewHolderForAdapterPosition != null) {
            viewHolderFindViewHolderForAdapterPosition.itemView.requestFocus();
            return;
        }
        ActivityLiveChannelsBinding activityLiveChannelsBinding3 = this$0.binding;
        if (activityLiveChannelsBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            activityLiveChannelsBinding2 = activityLiveChannelsBinding3;
        }
        activityLiveChannelsBinding2.rvChannels.postDelayed(new Runnable() { // from class: com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                LiveChannelsActivity.focusChannelAt$lambda$10$lambda$9$lambda$8(this$0, i);
            }
        }, 300L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void focusChannelAt$lambda$10$lambda$9$lambda$8(LiveChannelsActivity this$0, int i) {
        View view;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        ActivityLiveChannelsBinding activityLiveChannelsBinding = this$0.binding;
        if (activityLiveChannelsBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLiveChannelsBinding = null;
        }
        RecyclerView.ViewHolder viewHolderFindViewHolderForAdapterPosition = activityLiveChannelsBinding.rvChannels.findViewHolderForAdapterPosition(i);
        if (viewHolderFindViewHolderForAdapterPosition == null || (view = viewHolderFindViewHolderForAdapterPosition.itemView) == null) {
            return;
        }
        view.requestFocus();
    }

    public final void setupBackgroundPlayer() {
        ActivityLiveChannelsBinding activityLiveChannelsBinding = this.binding;
        if (activityLiveChannelsBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLiveChannelsBinding = null;
        }
        activityLiveChannelsBinding.playerViewBg.setUseController(false);
        activityLiveChannelsBinding.playerViewBg.setVisibility(8);
        activityLiveChannelsBinding.progressPlayer.setVisibility(8);
    }

    public final void playInBackground(String streamUrl) {
        stopBgPlayback();
    }

    public final void startBgPlayback(String url) {
        stopBgPlayback();
    }

    public final void stopBgPlayback() {
        ExoPlayer exoPlayer = this.exoPlayer;
        if (exoPlayer != null) {
            exoPlayer.release();
        }
        ActivityLiveChannelsBinding activityLiveChannelsBinding = null;
        this.exoPlayer = null;
        this.currentStreamUrl = null;
        ActivityLiveChannelsBinding activityLiveChannelsBinding2 = this.binding;
        if (activityLiveChannelsBinding2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLiveChannelsBinding2 = null;
        }
        activityLiveChannelsBinding2.playerViewBg.setVisibility(8);
        ActivityLiveChannelsBinding activityLiveChannelsBinding3 = this.binding;
        if (activityLiveChannelsBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            activityLiveChannelsBinding = activityLiveChannelsBinding3;
        }
        activityLiveChannelsBinding.progressPlayer.setVisibility(8);
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onPause() {
        super.onPause();
        stopBgPlayback();
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        Category category;
        super.onResume();
        restoreLastChannel();
        CloudSyncManager.syncAll(this);
        String str = this.pendingBgUrl;
        if (str != null && !Intrinsics.areEqual(this.currentStreamUrl, str)) {
            this.pendingBgUrl = null;
            playInBackground(str);
        } else {
            this.pendingBgUrl = null;
            ExoPlayer exoPlayer = this.exoPlayer;
            if (exoPlayer != null) {
                exoPlayer.play();
            }
        }
        boolean zConsumeGroupingChanged = CategoryCountHelper.consumeGroupingChanged(this);
        LiveCategoryAdapter liveCategoryAdapter = this.categoryAdapter;
        if (liveCategoryAdapter != null) {
            List<LiveStream> list = this.allLiveCatalog;
            if (list != null) {
                CategoryCountHelper.applyLiveCounts(this, liveCategoryAdapter, list);
            } else {
                CategoryCountHelper.applyLiveQuickCountsFallback(this, liveCategoryAdapter);
            }
        }
        Category category2 = this.selectedCategory;
        String categoryId = category2 != null ? category2.getCategoryId() : null;
        if (Intrinsics.areEqual(categoryId, FAVORITES_CATEGORY_ID)) {
            loadFavoriteChannels();
            return;
        }
        if (Intrinsics.areEqual(categoryId, HISTORY_CATEGORY_ID)) {
            loadHistoryChannels();
        } else if (!zConsumeGroupingChanged || (category = this.selectedCategory) == null) {
            CategoryCountHelper.updateLiveCountBadge(this, this.allChannels);
            focusLastOrFirstChannel(this.allChannels);
        } else {
            loadChannelsByCategory(category);
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        ExoPlayer exoPlayer = this.exoPlayer;
        if (exoPlayer != null) {
            exoPlayer.release();
        }
        this.exoPlayer = null;
    }
}

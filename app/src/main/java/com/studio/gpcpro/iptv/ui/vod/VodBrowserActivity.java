package com.studio.gpcpro.iptv.ui.vod;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.LifecycleOwnerKt;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestBuilder;
import com.studio.gpcpro.R;
import com.studio.gpcpro.databinding.ActivityVodBrowserBinding;
import com.studio.gpcpro.iptv.data.FavoritesManager;
import com.studio.gpcpro.iptv.data.GerenciaAppRepository;
import com.studio.gpcpro.iptv.data.IptvRepository;
import com.studio.gpcpro.iptv.data.ParentalManager;
import com.studio.gpcpro.iptv.data.SessionManager;
import com.studio.gpcpro.iptv.model.Category;
import com.studio.gpcpro.iptv.model.VodStream;
import com.studio.gpcpro.iptv.ui.BaseActivity;
import com.studio.gpcpro.iptv.ui.live.adapter.LiveCategoryAdapter;
import com.studio.gpcpro.iptv.ui.passwords.ParentalControlDialog;
import com.studio.gpcpro.iptv.ui.vod.adapter.VodGridAdapter;
import com.studio.gpcpro.iptv.utils.CategoryCountHelper;
import com.studio.gpcpro.iptv.utils.CloudSyncManager;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import kotlin.Metadata;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Deferred;
import kotlinx.coroutines.Dispatchers;
import kotlinx.coroutines.Job;

/* JADX INFO: compiled from: VodBrowserActivity.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class VodBrowserActivity extends BaseActivity {
    public ActivityVodBrowserBinding binding;
    public LiveCategoryAdapter categoryAdapter;
    public FavoritesManager favoritesManager;
    public GerenciaAppRepository gerenciaRepo;
    public ParentalManager parentalManager;
    public IptvRepository repository;
    public Category selectedCategory;
    public VodGridAdapter vodAdapter;
    public List<VodStream> allItems = CollectionsKt.emptyList();
    private final String FAVORITES_CATEGORY_ID = "__favorites__";
    private final String HISTORY_CATEGORY_ID = "__history__";
    private Job currentContentJob;

    private void cancelCurrentContentJob() {
        if (this.currentContentJob != null) {
            this.currentContentJob.cancel(null);
            this.currentContentJob = null;
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityVodBrowserBinding activityVodBrowserBindingInflate = ActivityVodBrowserBinding.inflate(getLayoutInflater());
        Intrinsics.checkNotNullExpressionValue(activityVodBrowserBindingInflate, "inflate(...)");
        this.binding = activityVodBrowserBindingInflate;
        ActivityVodBrowserBinding activityVodBrowserBinding = null;
        if (activityVodBrowserBindingInflate == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityVodBrowserBindingInflate = null;
        }
        setContentView(activityVodBrowserBindingInflate.getRoot());
        VodBrowserActivity vodBrowserActivity = this;
        this.repository = new IptvRepository(new SessionManager(vodBrowserActivity));
        this.parentalManager = new ParentalManager(vodBrowserActivity);
        this.favoritesManager = new FavoritesManager(vodBrowserActivity);
        this.gerenciaRepo = new GerenciaAppRepository(vodBrowserActivity);
        loadBackground();
        ActivityVodBrowserBinding activityVodBrowserBinding2 = this.binding;
        if (activityVodBrowserBinding2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            activityVodBrowserBinding = activityVodBrowserBinding2;
        }
        activityVodBrowserBinding.tvTitle.setText(getString(R.string.nav_movies));
        setupAdapters();
        setupSearch();
        setupListeners();
        loadCategories();
    }

    public final void setupAdapters() {
        this.categoryAdapter = new LiveCategoryAdapter(new Function1<Category, Unit>() { // from class: com.studio.gpcpro.iptv.ui.vod.VodBrowserActivity.setupAdapters.1
            

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(Category category) {
                invoke2(category);
                return Unit.INSTANCE;
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2(Category category) {
                Intrinsics.checkNotNullParameter(category, "category");
                VodBrowserActivity.this.loadByCategory(category);
            }
        });
        this.vodAdapter = new VodGridAdapter(new Function1<VodStream, Unit>() { // from class: com.studio.gpcpro.iptv.ui.vod.VodBrowserActivity.setupAdapters.2
            

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(VodStream vodStream) {
                invoke2(vodStream);
                return Unit.INSTANCE;
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2(VodStream item) {
                Intrinsics.checkNotNullParameter(item, "item");
                Intent intent = new Intent(VodBrowserActivity.this, (Class<?>) VodDetailsActivity.class);
                Integer streamId = item.getStreamId();
                intent.putExtra("stream_id", streamId != null ? streamId.intValue() : 0);
                String name = item.getName();
                if (name == null) {
                    name = "";
                }
                intent.putExtra("stream_name", name);
                String streamIcon = item.getStreamIcon();
                if (streamIcon == null) {
                    streamIcon = "";
                }
                intent.putExtra("stream_icon", streamIcon);
                String rating = item.getRating();
                intent.putExtra(VodDetailsActivity.EXTRA_STREAM_RATING, rating != null ? rating : "");
                String containerExtension = item.getContainerExtension();
                if (containerExtension == null) {
                    containerExtension = "mp4";
                }
                intent.putExtra(VodDetailsActivity.EXTRA_CONTAINER_EXT, containerExtension);
                VodBrowserActivity.this.startActivity(intent);
            }
        });
        ActivityVodBrowserBinding activityVodBrowserBinding = this.binding;
        VodGridAdapter vodGridAdapter = null;
        if (activityVodBrowserBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityVodBrowserBinding = null;
        }
        RecyclerView recyclerView = activityVodBrowserBinding.rvCategories;
        recyclerView.setLayoutManager(new LinearLayoutManager(this) { // from class: com.studio.gpcpro.iptv.ui.vod.VodBrowserActivity$setupAdapters$3$1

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
        ActivityVodBrowserBinding activityVodBrowserBinding2 = this.binding;
        if (activityVodBrowserBinding2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityVodBrowserBinding2 = null;
        }
        RecyclerView recyclerView2 = activityVodBrowserBinding2.rvContent;
        final int iCalculateSpanCount = calculateSpanCount();
        recyclerView2.setLayoutManager(new GridLayoutManager(this, iCalculateSpanCount) { // from class: com.studio.gpcpro.iptv.ui.vod.VodBrowserActivity$setupAdapters$4$1
            {
                VodBrowserActivity vodBrowserActivity = VodBrowserActivity.this;
            }

            @Override // androidx.recyclerview.widget.RecyclerView.LayoutManager
            public View onInterceptFocusSearch(View focused, int direction) {
                Intrinsics.checkNotNullParameter(focused, "focused");
                int position = getPosition(focused);
                if (direction == 33 && position < getSpanCount()) {
                    return focused;
                }
                return (direction == 130 && position / getSpanCount() == (getItemCount() + (-1)) / getSpanCount()) ? focused : super.onInterceptFocusSearch(focused, direction);
            }
        });
        VodGridAdapter vodGridAdapter2 = this.vodAdapter;
        if (vodGridAdapter2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("vodAdapter");
        } else {
            vodGridAdapter = vodGridAdapter2;
        }
        recyclerView2.setAdapter(vodGridAdapter);
        recyclerView2.setHasFixedSize(true);
        recyclerView2.setItemViewCacheSize(20);
    }

    private final int calculateSpanCount() {
        DisplayMetrics displayMetrics = getResources().getDisplayMetrics();
        return RangesKt.coerceAtLeast((int) (((displayMetrics.widthPixels / displayMetrics.density) - 210) / 128), 3);
    }

    public final void setupSearch() {
        ActivityVodBrowserBinding activityVodBrowserBinding = this.binding;
        if (activityVodBrowserBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityVodBrowserBinding = null;
        }
        activityVodBrowserBinding.etSearch.addTextChangedListener(new TextWatcher() { // from class: com.studio.gpcpro.iptv.ui.vod.VodBrowserActivity.setupSearch.1
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable s) {
                VodBrowserActivity vodBrowserActivity = VodBrowserActivity.this;
                String string = s != null ? s.toString() : null;
                if (string == null) {
                    string = "";
                }
                vodBrowserActivity.filterItems(string);
            }
        });
    }

    public final void setupListeners() {
        ActivityVodBrowserBinding activityVodBrowserBinding = this.binding;
        if (activityVodBrowserBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityVodBrowserBinding = null;
        }
        activityVodBrowserBinding.btnBack.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.vod.VodBrowserActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                VodBrowserActivity.setupListeners$lambda$2(VodBrowserActivity.this, view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupListeners$lambda$2(VodBrowserActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.finish();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void filterItems(String query) {
        String str = query;
        VodGridAdapter vodGridAdapter = null;
        if (StringsKt.isBlank(str)) {
            VodGridAdapter vodGridAdapter2 = this.vodAdapter;
            if (vodGridAdapter2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("vodAdapter");
            } else {
                vodGridAdapter = vodGridAdapter2;
            }
            vodGridAdapter.submitList(this.allItems);
            updateCount(this.allItems.size());
            return;
        }
        List<VodStream> list = this.allItems;
        ArrayList arrayList = new ArrayList();
        for (Object obj : list) {
            String name = ((VodStream) obj).getName();
            if (name != null && StringsKt.contains((CharSequence) name, (CharSequence) str, true)) {
                arrayList.add(obj);
            }
        }
        ArrayList arrayList2 = arrayList;
        VodGridAdapter vodGridAdapter3 = this.vodAdapter;
        if (vodGridAdapter3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("vodAdapter");
        } else {
            vodGridAdapter = vodGridAdapter3;
        }
        vodGridAdapter.submitList(arrayList2);
        updateCount(arrayList2.size());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void updateCount(int count) {
        ActivityVodBrowserBinding activityVodBrowserBinding = this.binding;
        if (activityVodBrowserBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityVodBrowserBinding = null;
        }
        activityVodBrowserBinding.tvCount.setText(count + " Itens");
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.vod.VodBrowserActivity$loadBackground$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: VodBrowserActivity.kt */
        @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.vod.VodBrowserActivity$loadBackground$1", f = "VodBrowserActivity.kt", i = {}, l = {153}, m = "invokeSuspend", n = {}, s = {})
    final class C01091 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        int label;

        C01091(Continuation<? super C01091> continuation) {
            super(2, (Continuation) continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation) VodBrowserActivity.this.new C01091((Continuation) continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((C01091) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            ActivityVodBrowserBinding activityVodBrowserBinding = null;
            try {
                if (i == 0) {
                    ResultKt.throwOnFailure(obj);
                    GerenciaAppRepository gerenciaAppRepository = VodBrowserActivity.this.gerenciaRepo;
                    if (gerenciaAppRepository == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("gerenciaRepo");
                        gerenciaAppRepository = null;
                    }
                    String macHeaderDeviceId = gerenciaAppRepository.getMacHeaderDeviceId();
                    this.label = 1;
                    obj = BuildersKt.withContext(Dispatchers.getIO(), new VodBrowserActivity$loadBackground$1$bytes$1(VodBrowserActivity.this, macHeaderDeviceId, null), this);
                    if (obj == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                } else {
                    if (i != 1) {
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    ResultKt.throwOnFailure(obj);
                }
                byte[] bArr = (byte[]) obj;
                if (bArr == null) {
                    return Unit.INSTANCE;
                }
                RequestBuilder requestBuilderCenterCrop = Glide.with((FragmentActivity) VodBrowserActivity.this).load(bArr).centerCrop();
                ActivityVodBrowserBinding activityVodBrowserBinding2 = VodBrowserActivity.this.binding;
                if (activityVodBrowserBinding2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                } else {
                    activityVodBrowserBinding = activityVodBrowserBinding2;
                }
                requestBuilderCenterCrop.into(activityVodBrowserBinding.ivBackground);
                return Unit.INSTANCE;
            } catch (Exception e) {
                Log.e("BGLoad", "VodBrowser loadBackground: " + e.getMessage());
            }
            return Unit.INSTANCE;
        }
    }

    public final void loadBackground() {
        BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), kotlin.coroutines.EmptyCoroutineContext.INSTANCE, kotlinx.coroutines.CoroutineStart.DEFAULT, new C01091(null));
    }

    public final void loadCategories() {
        ActivityVodBrowserBinding activityVodBrowserBinding = this.binding;
        if (activityVodBrowserBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityVodBrowserBinding = null;
        }
        activityVodBrowserBinding.progressLoading.setVisibility(8);
        BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), kotlin.coroutines.EmptyCoroutineContext.INSTANCE, kotlinx.coroutines.CoroutineStart.DEFAULT, new C01111(null));
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.vod.VodBrowserActivity$loadCategories$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: VodBrowserActivity.kt */
        @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.vod.VodBrowserActivity$loadCategories$1", f = "VodBrowserActivity.kt", i = {0, 1}, l = {179, 180}, m = "invokeSuspend", n = {"itemsDeferred", "categories"}, s = {"L$0", "L$0"})
    final class C01111 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        private /* synthetic */ Object L$0;
        int label;

        C01111(Continuation<? super C01111> continuation) {
            super(2, (Continuation) continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            C01111 c01111 = VodBrowserActivity.this.new C01111((Continuation) continuation);
            c01111.L$0 = obj;
            return (Continuation) c01111;
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((C01111) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        /* JADX WARN: Code duplicated, block: B:25:0x00de A[Catch: Exception -> 0x011f, TryCatch #0 {Exception -> 0x011f, blocks: (B:7:0x0017, B:23:0x0088, B:25:0x00de, B:26:0x00e4, B:28:0x00f9, B:29:0x00ff, B:31:0x0113, B:32:0x0119, B:12:0x0028, B:19:0x0076, B:15:0x0033), top: B:42:0x000d }] */
        /* JADX WARN: Code duplicated, block: B:28:0x00f9 A[Catch: Exception -> 0x011f, TryCatch #0 {Exception -> 0x011f, blocks: (B:7:0x0017, B:23:0x0088, B:25:0x00de, B:26:0x00e4, B:28:0x00f9, B:29:0x00ff, B:31:0x0113, B:32:0x0119, B:12:0x0028, B:19:0x0076, B:15:0x0033), top: B:42:0x000d }] */
        /* JADX WARN: Code duplicated, block: B:31:0x0113 A[Catch: Exception -> 0x011f, TryCatch #0 {Exception -> 0x011f, blocks: (B:7:0x0017, B:23:0x0088, B:25:0x00de, B:26:0x00e4, B:28:0x00f9, B:29:0x00ff, B:31:0x0113, B:32:0x0119, B:12:0x0028, B:19:0x0076, B:15:0x0033), top: B:42:0x000d }] */
        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            Deferred deferred = null;
            List list = null;
            LiveCategoryAdapter liveCategoryAdapter;
            VodGridAdapter vodGridAdapter;
            ActivityVodBrowserBinding activityVodBrowserBinding;
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            ActivityVodBrowserBinding activityVodBrowserBinding2 = null;
            try {
                if (i == 0) {
                    ResultKt.throwOnFailure(obj);
                    CoroutineScope coroutineScope = (CoroutineScope) this.L$0;
                    Deferred deferredAsync$default = BuildersKt.async(coroutineScope, Dispatchers.getIO(), kotlinx.coroutines.CoroutineStart.DEFAULT, new VodBrowserActivity$loadCategories$1$categoriesDeferred$1(VodBrowserActivity.this, null));
                    deferred = BuildersKt.async(coroutineScope, Dispatchers.getIO(), kotlinx.coroutines.CoroutineStart.DEFAULT, new VodBrowserActivity$loadCategories$1$itemsDeferred$1(VodBrowserActivity.this, null));
                    this.L$0 = deferred;
                    this.label = 1;
                    obj = deferredAsync$default.await(this);
                    if (obj == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                } else if (i == 1) {
                    deferred = (Deferred) this.L$0;
                    ResultKt.throwOnFailure(obj);
                } else if (i == 2) {
                    list = (List) this.L$0;
                    ResultKt.throwOnFailure(obj);
                } else {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                if (i <= 1) {
                    list = (List) obj;
                    this.L$0 = list;
                    this.label = 2;
                    obj = deferred.await(this);
                    if (obj == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                }
                List<VodStream> list2 = (List) obj;
                    List<Category> listPlus = CollectionsKt.plus((Collection) java.util.Arrays.asList(new Category(VodBrowserActivity.this.FAVORITES_CATEGORY_ID, VodBrowserActivity.this.getString(R.string.category_favorites), null), new Category(VodBrowserActivity.this.HISTORY_CATEGORY_ID, VodBrowserActivity.this.getString(R.string.category_history_vod), null), new Category(null, VodBrowserActivity.this.getString(R.string.nav_movies), null)), (Iterable) list);
                    liveCategoryAdapter = VodBrowserActivity.this.categoryAdapter;
                    if (liveCategoryAdapter == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("categoryAdapter");
                        liveCategoryAdapter = null;
                    }
                    liveCategoryAdapter.submitList(listPlus);
                    CategoryCountHelper.applyVodCounts(VodBrowserActivity.this, liveCategoryAdapter, list2);
                    VodBrowserActivity.this.allItems = list2;
                    vodGridAdapter = VodBrowserActivity.this.vodAdapter;
                    if (vodGridAdapter == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("vodAdapter");
                        vodGridAdapter = null;
                    }
                    vodGridAdapter.submitList(list2);
                    VodBrowserActivity.this.updateCount(list2.size());
                    activityVodBrowserBinding = VodBrowserActivity.this.binding;
                    if (activityVodBrowserBinding == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        activityVodBrowserBinding = null;
                    }
                    activityVodBrowserBinding.progressLoading.setVisibility(8);
                    return Unit.INSTANCE;
            } catch (Exception e) {
                ActivityVodBrowserBinding activityVodBrowserBinding3 = VodBrowserActivity.this.binding;
                if (activityVodBrowserBinding3 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                } else {
                    activityVodBrowserBinding2 = activityVodBrowserBinding3;
                }
                activityVodBrowserBinding2.progressLoading.setVisibility(8);
                e.printStackTrace();
            }
            return Unit.INSTANCE;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void loadByCategory(final Category category) {
        this.selectedCategory = category;
        if (Intrinsics.areEqual(category.getCategoryId(), this.FAVORITES_CATEGORY_ID)) {
            loadFavorites();
            return;
        }
        if (Intrinsics.areEqual(category.getCategoryId(), this.HISTORY_CATEGORY_ID)) {
            loadHistory();
            return;
        }
        ParentalManager parentalManager = this.parentalManager;
        if (parentalManager == null) {
            Intrinsics.throwUninitializedPropertyAccessException("parentalManager");
            parentalManager = null;
        }
        if (parentalManager.isAdultCategory(category.getCategoryName())) {
            showPinCheck(new Function0<Unit>() { // from class: com.studio.gpcpro.iptv.ui.vod.VodBrowserActivity.loadByCategory.1
                /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
                

                @Override // kotlin.jvm.functions.Function0
                public /* bridge */ /* synthetic */ Unit invoke() {
                    invoke2();
                    return Unit.INSTANCE;
                }

                /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
                public final void invoke2() {
                    VodBrowserActivity.this.doLoadByCategory(category);
                }
            });
        } else {
            doLoadByCategory(category);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void doLoadByCategory(Category category) {
        ActivityVodBrowserBinding activityVodBrowserBinding = this.binding;
        if (activityVodBrowserBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityVodBrowserBinding = null;
        }
        cancelCurrentContentJob();
        activityVodBrowserBinding.progressLoading.setVisibility(0);
        this.currentContentJob = BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), kotlin.coroutines.EmptyCoroutineContext.INSTANCE, kotlinx.coroutines.CoroutineStart.DEFAULT, new AnonymousClass1(category, null));
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.vod.VodBrowserActivity$doLoadByCategory$1, reason: invalid class name */
    /* JADX INFO: compiled from: VodBrowserActivity.kt */
        @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.vod.VodBrowserActivity$doLoadByCategory$1", f = "VodBrowserActivity.kt", i = {}, l = {222}, m = "invokeSuspend", n = {}, s = {})
    final class AnonymousClass1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        final /* synthetic */ Category $category;
        int label;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        AnonymousClass1(Category category, Continuation<? super AnonymousClass1> continuation) {
            super(2, (Continuation) continuation);
            this.$category = category;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation) VodBrowserActivity.this.new AnonymousClass1(this.$category, (Continuation) continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((AnonymousClass1) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            ActivityVodBrowserBinding activityVodBrowserBinding = null;
            try {
                if (i == 0) {
                    ResultKt.throwOnFailure(obj);
                    this.label = 1;
                    obj = BuildersKt.withContext(Dispatchers.getIO(), new VodBrowserActivity$doLoadByCategory$1$items$1(this.$category, VodBrowserActivity.this, null), this);
                    if (obj == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                } else {
                    if (i != 1) {
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    ResultKt.throwOnFailure(obj);
                }
                List<VodStream> list = (List) obj;
                VodBrowserActivity.this.allItems = list;
                ActivityVodBrowserBinding activityVodBrowserBinding2 = VodBrowserActivity.this.binding;
                if (activityVodBrowserBinding2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    activityVodBrowserBinding2 = null;
                }
                Editable text = activityVodBrowserBinding2.etSearch.getText();
                if (text != null) {
                    text.clear();
                }
                VodGridAdapter vodGridAdapter = VodBrowserActivity.this.vodAdapter;
                if (vodGridAdapter == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("vodAdapter");
                    vodGridAdapter = null;
                }
                vodGridAdapter.submitList(list);
                VodBrowserActivity.this.updateCount(list.size());
                ActivityVodBrowserBinding activityVodBrowserBinding3 = VodBrowserActivity.this.binding;
                if (activityVodBrowserBinding3 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    activityVodBrowserBinding3 = null;
                }
                activityVodBrowserBinding3.progressLoading.setVisibility(8);
                ActivityVodBrowserBinding activityVodBrowserBinding4 = VodBrowserActivity.this.binding;
                if (activityVodBrowserBinding4 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    activityVodBrowserBinding4 = null;
                }
                activityVodBrowserBinding4.rvContent.scrollToPosition(0);
            } catch (Exception e) {
                ActivityVodBrowserBinding activityVodBrowserBinding5 = VodBrowserActivity.this.binding;
                if (activityVodBrowserBinding5 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                } else {
                    activityVodBrowserBinding = activityVodBrowserBinding5;
                }
                activityVodBrowserBinding.progressLoading.setVisibility(8);
                e.printStackTrace();
            }
            return Unit.INSTANCE;
        }
    }

    public final void loadFavorites() {
        ActivityVodBrowserBinding activityVodBrowserBinding = this.binding;
        if (activityVodBrowserBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityVodBrowserBinding = null;
        }
        cancelCurrentContentJob();
        activityVodBrowserBinding.progressLoading.setVisibility(0);
        this.currentContentJob = BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), kotlin.coroutines.EmptyCoroutineContext.INSTANCE, kotlinx.coroutines.CoroutineStart.DEFAULT, new C01121(null));
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.vod.VodBrowserActivity$loadFavorites$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: VodBrowserActivity.kt */
        @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.vod.VodBrowserActivity$loadFavorites$1", f = "VodBrowserActivity.kt", i = {0}, l = {ItemTouchHelper.Callback.DEFAULT_SWIPE_ANIMATION_DURATION}, m = "invokeSuspend", n = {"favoriteIds"}, s = {"L$0"})
    final class C01121 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        Object L$0;
        int label;

        C01121(Continuation<? super C01121> continuation) {
            super(2, (Continuation) continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation) VodBrowserActivity.this.new C01121((Continuation) continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((C01121) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            Set<Integer> favoriteIds;
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            ActivityVodBrowserBinding activityVodBrowserBinding = null;
            try {
                if (i == 0) {
                    ResultKt.throwOnFailure(obj);
                    FavoritesManager favoritesManager = VodBrowserActivity.this.favoritesManager;
                    if (favoritesManager == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("favoritesManager");
                        favoritesManager = null;
                    }
                    Set<Integer> favoriteIds2 = favoritesManager.getFavoriteIds();
                    this.L$0 = favoriteIds2;
                    this.label = 1;
                    Object objWithContext = BuildersKt.withContext(Dispatchers.getIO(), new VodBrowserActivity$loadFavorites$1$allVods$1(VodBrowserActivity.this, null), this);
                    if (objWithContext == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    favoriteIds = favoriteIds2;
                    obj = objWithContext;
                } else {
                    if (i != 1) {
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    favoriteIds = (Set) this.L$0;
                    ResultKt.throwOnFailure(obj);
                }
                List list = (List) obj;
                FavoritesManager favoritesManager2 = VodBrowserActivity.this.favoritesManager;
                if (favoritesManager2 != null) {
                    favoriteIds = favoritesManager2.getFavoriteIds();
                }
                ArrayList arrayList = new ArrayList();
                for (Object obj2 : list) {
                    if (CollectionsKt.contains(favoriteIds, ((VodStream) obj2).getStreamId())) {
                        arrayList.add(obj2);
                    }
                }
                ArrayList arrayList2 = arrayList;
                VodBrowserActivity.this.allItems = arrayList2;
                ActivityVodBrowserBinding activityVodBrowserBinding2 = VodBrowserActivity.this.binding;
                if (activityVodBrowserBinding2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    activityVodBrowserBinding2 = null;
                }
                Editable text = activityVodBrowserBinding2.etSearch.getText();
                if (text != null) {
                    text.clear();
                }
                VodGridAdapter vodGridAdapter = VodBrowserActivity.this.vodAdapter;
                if (vodGridAdapter == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("vodAdapter");
                    vodGridAdapter = null;
                }
                vodGridAdapter.submitList(arrayList2);
                VodBrowserActivity vodBrowserActivity = VodBrowserActivity.this;
                int size = arrayList2.size();
                vodBrowserActivity.updateCount(size);
                CategoryCountHelper.updateSingleCount(vodBrowserActivity.categoryAdapter, "__favorites__", size);
                ActivityVodBrowserBinding activityVodBrowserBinding3 = VodBrowserActivity.this.binding;
                if (activityVodBrowserBinding3 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    activityVodBrowserBinding3 = null;
                }
                activityVodBrowserBinding3.progressLoading.setVisibility(8);
                ActivityVodBrowserBinding activityVodBrowserBinding4 = VodBrowserActivity.this.binding;
                if (activityVodBrowserBinding4 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    activityVodBrowserBinding4 = null;
                }
                activityVodBrowserBinding4.rvContent.scrollToPosition(0);
            } catch (Exception e) {
                ActivityVodBrowserBinding activityVodBrowserBinding5 = VodBrowserActivity.this.binding;
                if (activityVodBrowserBinding5 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                } else {
                    activityVodBrowserBinding = activityVodBrowserBinding5;
                }
                activityVodBrowserBinding.progressLoading.setVisibility(8);
                e.printStackTrace();
            }
            return Unit.INSTANCE;
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        CloudSyncManager.syncAll(this);
        LiveCategoryAdapter liveCategoryAdapter = this.categoryAdapter;
        if (liveCategoryAdapter != null) {
            CategoryCountHelper.updateQuickCounts(this, liveCategoryAdapter, false);
        }
        Category category = this.selectedCategory;
        if (Intrinsics.areEqual(category != null ? category.getCategoryId() : null, this.FAVORITES_CATEGORY_ID)) {
            loadFavorites();
            return;
        }
        Category category2 = this.selectedCategory;
        if (Intrinsics.areEqual(category2 != null ? category2.getCategoryId() : null, this.HISTORY_CATEGORY_ID)) {
            loadHistory();
        }
    }

    public final void loadHistory() {
        ActivityVodBrowserBinding activityVodBrowserBinding = this.binding;
        if (activityVodBrowserBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityVodBrowserBinding = null;
        }
        cancelCurrentContentJob();
        activityVodBrowserBinding.progressLoading.setVisibility(0);
        this.currentContentJob = BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), kotlin.coroutines.EmptyCoroutineContext.INSTANCE, kotlinx.coroutines.CoroutineStart.DEFAULT, new C01131(null));
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.vod.VodBrowserActivity$loadHistory$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: VodBrowserActivity.kt */
        @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.vod.VodBrowserActivity$loadHistory$1", f = "VodBrowserActivity.kt", i = {0}, l = {282}, m = "invokeSuspend", n = {"watchedIds"}, s = {"L$0"})
    final class C01131 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        Object L$0;
        int label;

        C01131(Continuation<? super C01131> continuation) {
            super(2, (Continuation) continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation) VodBrowserActivity.this.new C01131((Continuation) continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((C01131) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            Set<Integer> watchedMovieIds;
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            ActivityVodBrowserBinding activityVodBrowserBinding = null;
            try {
                if (i == 0) {
                    ResultKt.throwOnFailure(obj);
                    FavoritesManager favoritesManager = VodBrowserActivity.this.favoritesManager;
                    if (favoritesManager == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("favoritesManager");
                        favoritesManager = null;
                    }
                    Set<Integer> watchedMovieIds2 = favoritesManager.getWatchedMovieIds();
                    this.L$0 = watchedMovieIds2;
                    this.label = 1;
                    Object objWithContext = BuildersKt.withContext(Dispatchers.getIO(), new VodBrowserActivity$loadHistory$1$allVods$1(VodBrowserActivity.this, null), this);
                    if (objWithContext == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    watchedMovieIds = watchedMovieIds2;
                    obj = objWithContext;
                } else {
                    if (i != 1) {
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    watchedMovieIds = (Set) this.L$0;
                    ResultKt.throwOnFailure(obj);
                }
                List list = (List) obj;
                FavoritesManager favoritesManager2 = VodBrowserActivity.this.favoritesManager;
                if (favoritesManager2 != null) {
                    watchedMovieIds = favoritesManager2.getWatchedMovieIds();
                }
                ArrayList arrayList = new ArrayList();
                for (Object obj2 : list) {
                    if (CollectionsKt.contains(watchedMovieIds, ((VodStream) obj2).getStreamId())) {
                        arrayList.add(obj2);
                    }
                }
                ArrayList arrayList2 = arrayList;
                VodBrowserActivity.this.allItems = arrayList2;
                ActivityVodBrowserBinding activityVodBrowserBinding2 = VodBrowserActivity.this.binding;
                if (activityVodBrowserBinding2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    activityVodBrowserBinding2 = null;
                }
                Editable text = activityVodBrowserBinding2.etSearch.getText();
                if (text != null) {
                    text.clear();
                }
                VodGridAdapter vodGridAdapter = VodBrowserActivity.this.vodAdapter;
                if (vodGridAdapter == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("vodAdapter");
                    vodGridAdapter = null;
                }
                vodGridAdapter.submitList(arrayList2);
                VodBrowserActivity vodBrowserActivity = VodBrowserActivity.this;
                int size = arrayList2.size();
                vodBrowserActivity.updateCount(size);
                CategoryCountHelper.updateSingleCount(vodBrowserActivity.categoryAdapter, "__history__", size);
                ActivityVodBrowserBinding activityVodBrowserBinding3 = VodBrowserActivity.this.binding;
                if (activityVodBrowserBinding3 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    activityVodBrowserBinding3 = null;
                }
                activityVodBrowserBinding3.progressLoading.setVisibility(8);
                ActivityVodBrowserBinding activityVodBrowserBinding4 = VodBrowserActivity.this.binding;
                if (activityVodBrowserBinding4 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    activityVodBrowserBinding4 = null;
                }
                activityVodBrowserBinding4.rvContent.scrollToPosition(0);
            } catch (Exception e) {
                ActivityVodBrowserBinding activityVodBrowserBinding5 = VodBrowserActivity.this.binding;
                if (activityVodBrowserBinding5 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                } else {
                    activityVodBrowserBinding = activityVodBrowserBinding5;
                }
                activityVodBrowserBinding.progressLoading.setVisibility(8);
                e.printStackTrace();
            }
            return Unit.INSTANCE;
        }
    }

    public final void showPinCheck(Function0<Unit> onSuccess) {
        VodBrowserActivity vodBrowserActivity = this;
        ParentalManager parentalManager = this.parentalManager;
        if (parentalManager == null) {
            Intrinsics.throwUninitializedPropertyAccessException("parentalManager");
            parentalManager = null;
        }
        new ParentalControlDialog(vodBrowserActivity, parentalManager).showVerifyDialog(onSuccess, new Function0<Unit>() { // from class: com.studio.gpcpro.iptv.ui.vod.VodBrowserActivity.showPinCheck.1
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
}

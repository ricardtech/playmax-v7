package com.studio.gpcpro.iptv.ui.home;

import android.animation.ValueAnimator;
import android.app.UiModeManager;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.LifecycleOwnerKt;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.viewpager2.widget.ViewPager2;
import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestBuilder;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.studio.gpcpro.R;
import com.studio.gpcpro.databinding.ActivityHomeBinding;
import com.studio.gpcpro.iptv.api.StudioLib;
import com.studio.gpcpro.iptv.data.GerenciaAppRepository;
import com.studio.gpcpro.iptv.data.IptvRepository;
import com.studio.gpcpro.iptv.data.LicenseStatus;
import com.studio.gpcpro.iptv.data.ProfileManager;
import com.studio.gpcpro.iptv.data.SessionManager;
import com.studio.gpcpro.iptv.model.LiveStream;
import com.studio.gpcpro.iptv.model.SeriesItem;
import com.studio.gpcpro.iptv.model.VodStream;
import com.studio.gpcpro.iptv.ui.BaseActivity;
import com.studio.gpcpro.iptv.ui.expired.ExpiredActivity;
import com.studio.gpcpro.iptv.ui.gamelink.GameLinkActivity;
import com.studio.gpcpro.iptv.ui.home.adapter.BannerAdapter;
import com.studio.gpcpro.iptv.ui.home.adapter.ChannelAdapter;
import com.studio.gpcpro.iptv.ui.home.adapter.ContentAdapter;
import com.studio.gpcpro.iptv.ui.home.adapter.SeriesAdapter;
import com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity;
import com.studio.gpcpro.iptv.ui.live.LivePlayerActivity;
import com.studio.gpcpro.iptv.ui.profile.ProfileSelectorActivity;
import com.studio.gpcpro.iptv.ui.search.SearchActivity;
import com.studio.gpcpro.iptv.ui.settings.SettingsActivity;
import com.studio.gpcpro.iptv.ui.vod.EpisodeActivity;
import com.studio.gpcpro.iptv.ui.vod.SeriesBrowserActivity;
import com.studio.gpcpro.iptv.ui.vod.VodBrowserActivity;
import com.studio.gpcpro.iptv.ui.vod.VodDetailsActivity;
import com.studio.gpcpro.iptv.util.SafeContentFilter;
import com.studio.gpcpro.iptv.utils.CloudSyncManager;
import com.studio.gpcpro.iptv.utils.HeartbeatManager;
import com.studio.gpcpro.iptv.utils.ScreenKeepAliveManager;
import com.studio.gpcpro.iptv.utils.UpdateChecker;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Metadata;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.random.Random;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Dispatchers;

/* JADX INFO: compiled from: HomeActivity.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class HomeActivity extends BaseActivity {
    public Runnable bannerRunnable;
    public ActivityHomeBinding binding;
    public GerenciaAppRepository gerenciaRepo;
    public boolean hasLoadedHomeData;
    public boolean isAccessValidationRunning;
    public IptvRepository repository;
    public SessionManager sessionManager;
    public boolean sidebarExpanded;
    public List<LiveStream> allChannels = CollectionsKt.emptyList();
    public List<VodStream> allMovies = CollectionsKt.emptyList();
    public List<SeriesItem> allSeries = CollectionsKt.emptyList();
    private final Handler bannerHandler = new Handler(Looper.getMainLooper());
    private final int collapsedWidthDp = 56;
    private final int expandedWidthDp = 160;

    /* JADX INFO: renamed from: navLabelIds$delegate, reason: from kotlin metadata */
    private final Lazy navLabelIds = LazyKt.lazy(new Function0<List<? extends Integer>>() { // from class: com.studio.gpcpro.iptv.ui.home.HomeActivity$navLabelIds$2
        @Override // kotlin.jvm.functions.Function0
        public final List<? extends Integer> invoke() {
            return java.util.Arrays.asList(Integer.valueOf(R.id.tvNavHome), Integer.valueOf(R.id.tvNavChannels), Integer.valueOf(R.id.tvNavMovies), Integer.valueOf(R.id.tvNavSeries), Integer.valueOf(R.id.tvNavSearch), Integer.valueOf(R.id.tvNavSettings));
        }
    });

    public static final class ExitClickListener implements DialogInterface.OnClickListener {
        private final HomeActivity activity;

        public ExitClickListener(HomeActivity homeActivity) {
            this.activity = homeActivity;
        }

        @Override // android.content.DialogInterface.OnClickListener
        public void onClick(DialogInterface dialogInterface, int i) {
            if (dialogInterface != null) {
                dialogInterface.dismiss();
            }
            this.activity.finishAffinity();
        }
    }

    /* JADX INFO: compiled from: HomeActivity.kt */
    public final class UpdateCheckRunnable implements Runnable {
        UpdateCheckRunnable() {
        }

        @Override // java.lang.Runnable
        public void run() {
            UpdateChecker.checkUpdate(HomeActivity.this);
        }
    }

    @Override // androidx.activity.ComponentActivity, android.app.Activity
    public void onBackPressed() {
        if (this.sidebarExpanded) {
            collapseSidebar();
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.Theme_WebPlayer_Dialog);
        builder.setTitle("Sair do aplicativo?");
        builder.setMessage("Deseja realmente sair do Play Max?");
        builder.setPositiveButton("SAIR", new ExitClickListener(this));
        builder.setNegativeButton("CANCELAR", (DialogInterface.OnClickListener) null);
        builder.show();
    }

    public void openGameLink(View view) {
        startActivity(new Intent(this, (Class<?>) GameLinkActivity.class));
    }

    public static final /* synthetic */ GerenciaAppRepository access$getGerenciaRepo$p(HomeActivity homeActivity) {
        return homeActivity.gerenciaRepo;
    }

    private final List<Integer> getNavLabelIds() {
        return (List) this.navLabelIds.getValue();
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        HeartbeatManager.start(this);
        ActivityHomeBinding activityHomeBindingInflate = ActivityHomeBinding.inflate(getLayoutInflater());
        Intrinsics.checkNotNullExpressionValue(activityHomeBindingInflate, "inflate(...)");
        this.binding = activityHomeBindingInflate;
        SessionManager sessionManager = null;
        if (activityHomeBindingInflate == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityHomeBindingInflate = null;
        }
        setContentView(activityHomeBindingInflate.getRoot());
        HomeActivity homeActivity = this;
        this.sessionManager = new SessionManager(homeActivity);
        SessionManager sessionManager2 = this.sessionManager;
        if (sessionManager2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
            sessionManager2 = null;
        }
        this.repository = new IptvRepository(sessionManager2);
        this.gerenciaRepo = new GerenciaAppRepository(homeActivity);
        StudioLib.INSTANCE.checkIntegrity();
        ActivityHomeBinding activityHomeBinding = this.binding;
        if (activityHomeBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityHomeBinding = null;
        }
        TextView textView = activityHomeBinding.tvUserName;
        SessionManager sessionManager3 = this.sessionManager;
        if (sessionManager3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
        } else {
            sessionManager = sessionManager3;
        }
        String username = sessionManager.getUsername();
        if (StringsKt.isBlank(username)) {
            username = "Owner";
        }
        textView.setText(username);
        setupRecyclerViews();
        setupNavigation();
        setupSidebar();
        UiModeManager uiModeManager = (UiModeManager) getSystemService(UiModeManager.class);
        if (uiModeManager == null || uiModeManager.getCurrentModeType() != 4) {
            return;
        }
        ScreenKeepAliveManager.INSTANCE.requestBatteryOptimizationExemption(this);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStart() {
        super.onStart();
        CloudSyncManager.syncAll(this);
        UpdateChecker.checkUpdate(this);
        validateAccessAndGuard();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final String getStartupDeviceIdShort() {
        SessionManager sessionManager = this.sessionManager;
        GerenciaAppRepository gerenciaAppRepository = null;
        if (sessionManager == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
            sessionManager = null;
        }
        String deviceId = sessionManager.getDeviceId();
        if (!StringsKt.isBlank(deviceId)) {
            return deviceId;
        }
        GerenciaAppRepository gerenciaAppRepository2 = this.gerenciaRepo;
        if (gerenciaAppRepository2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("gerenciaRepo");
        } else {
            gerenciaAppRepository = gerenciaAppRepository2;
        }
        return gerenciaAppRepository.getMacHeaderDeviceId();
    }

    public final void validateAccessAndGuard() {
        if (this.isAccessValidationRunning) {
            return;
        }
        this.isAccessValidationRunning = true;
        BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), kotlin.coroutines.EmptyCoroutineContext.INSTANCE, kotlinx.coroutines.CoroutineStart.DEFAULT, new C00781(null));
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.home.HomeActivity$validateAccessAndGuard$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: HomeActivity.kt */
        @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.home.HomeActivity$validateAccessAndGuard$1", f = "HomeActivity.kt", i = {}, l = {121}, m = "invokeSuspend", n = {}, s = {})
    final class C00781 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        int label;

        C00781(Continuation<? super C00781> continuation) {
            super(2, (Continuation) continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation) HomeActivity.this.new C00781((Continuation) continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((C00781) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        /* JADX WARN: Unreachable blocks removed: 1, instructions: 1 */
        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            boolean z;
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            try {
                if (i == 0) {
                    ResultKt.throwOnFailure(obj);
                    String startupDeviceIdShort = HomeActivity.this.getStartupDeviceIdShort();
                    this.label = 1;
                    obj = BuildersKt.withContext(Dispatchers.getIO(), new HomeActivity$validateAccessAndGuard$1$isValidLicense$license$1(HomeActivity.this, startupDeviceIdShort, null), this);
                    if (obj == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                } else {
                    if (i != 1) {
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    ResultKt.throwOnFailure(obj);
                }
                LicenseStatus licenseStatus = (LicenseStatus) obj;
                z = licenseStatus.isActive() || !licenseStatus.isExpired();
            } catch (Exception unused) {
                z = true;
            }
            HomeActivity.this.isAccessValidationRunning = false;
            if (!z) {
                SessionManager sessionManager = HomeActivity.this.sessionManager;
                if (sessionManager == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
                    sessionManager = null;
                }
                sessionManager.clearSession();
                new ProfileManager(HomeActivity.this).setActiveProfileId(null);
                Intent intent = new Intent(HomeActivity.this, (Class<?>) ExpiredActivity.class);
                intent.addFlags(268468224);
                HomeActivity.this.startActivity(intent);
                HomeActivity.this.finish();
                return Unit.INSTANCE;
            }
            if (!HomeActivity.this.hasLoadedHomeData) {
                HomeActivity.this.hasLoadedHomeData = true;
                HomeActivity.this.loadContent();
                HomeActivity.this.loadBanners();
            }
            return Unit.INSTANCE;
        }
    }

    public final void setupRecyclerViews() {
        ActivityHomeBinding activityHomeBinding = this.binding;
        ActivityHomeBinding activityHomeBinding2 = null;
        if (activityHomeBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityHomeBinding = null;
        }
        activityHomeBinding.rvTopChannels.setLayoutManager(createBoundedLayoutManager(false));
        ActivityHomeBinding activityHomeBinding3 = this.binding;
        if (activityHomeBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityHomeBinding3 = null;
        }
        activityHomeBinding3.rvRecentMovies.setLayoutManager(createBoundedLayoutManager(false));
        ActivityHomeBinding activityHomeBinding4 = this.binding;
        if (activityHomeBinding4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            activityHomeBinding2 = activityHomeBinding4;
        }
        activityHomeBinding2.rvRecentSeries.setLayoutManager(createBoundedLayoutManager(true));
    }

    static /* synthetic */ LinearLayoutManager createBoundedLayoutManager$default(HomeActivity homeActivity, boolean z, int i, Object obj) {
        if ((i & 1) != 0) {
            z = false;
        }
        return homeActivity.createBoundedLayoutManager(z);
    }

    private final LinearLayoutManager createBoundedLayoutManager(final boolean blockDown) {
        return new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false) { // from class: com.studio.gpcpro.iptv.ui.home.HomeActivity.createBoundedLayoutManager.1

            @Override // androidx.recyclerview.widget.RecyclerView.LayoutManager
            public View onInterceptFocusSearch(View focused, int direction) {
                Intrinsics.checkNotNullParameter(focused, "focused");
                int position = getPosition(focused);
                int itemCount = getItemCount() - 1;
                if (direction == 66 && position == itemCount) {
                    return focused;
                }
                if (direction != 17 || position != 0) {
                    return (blockDown && direction == 130) ? focused : super.onInterceptFocusSearch(focused, direction);
                }
                ActivityHomeBinding activityHomeBinding = HomeActivity.this.binding;
                if (activityHomeBinding == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    activityHomeBinding = null;
                }
                return activityHomeBinding.navHome;
            }
        };
    }

    public final void setupNavigation() {
        ActivityHomeBinding activityHomeBinding = this.binding;
        ActivityHomeBinding activityHomeBinding2 = null;
        if (activityHomeBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityHomeBinding = null;
        }
        activityHomeBinding.navChannels.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.home.HomeActivity$$ExternalSyntheticLambda7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                HomeActivity.setupNavigation$lambda$1(HomeActivity.this, view);
            }
        });
        ActivityHomeBinding activityHomeBinding3 = this.binding;
        if (activityHomeBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityHomeBinding3 = null;
        }
        activityHomeBinding3.navMovies.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.home.HomeActivity$$ExternalSyntheticLambda8
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                HomeActivity.setupNavigation$lambda$2(HomeActivity.this, view);
            }
        });
        ActivityHomeBinding activityHomeBinding4 = this.binding;
        if (activityHomeBinding4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityHomeBinding4 = null;
        }
        activityHomeBinding4.navSeries.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.home.HomeActivity$$ExternalSyntheticLambda9
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                HomeActivity.setupNavigation$lambda$3(HomeActivity.this, view);
            }
        });
        ActivityHomeBinding activityHomeBinding5 = this.binding;
        if (activityHomeBinding5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityHomeBinding5 = null;
        }
        activityHomeBinding5.navSearch.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.home.HomeActivity$$ExternalSyntheticLambda10
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                HomeActivity.setupNavigation$lambda$4(HomeActivity.this, view);
            }
        });
        ActivityHomeBinding activityHomeBinding6 = this.binding;
        if (activityHomeBinding6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityHomeBinding6 = null;
        }
        activityHomeBinding6.navSettings.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.home.HomeActivity$$ExternalSyntheticLambda11
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                HomeActivity.setupNavigation$lambda$5(HomeActivity.this, view);
            }
        });
        ActivityHomeBinding activityHomeBinding7 = this.binding;
        if (activityHomeBinding7 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            activityHomeBinding2 = activityHomeBinding7;
        }
        activityHomeBinding2.navUserProfile.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.home.HomeActivity$$ExternalSyntheticLambda12
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                HomeActivity.setupNavigation$lambda$7(HomeActivity.this, view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupNavigation$lambda$1(HomeActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.startActivity(new Intent(this$0, (Class<?>) LiveChannelsActivity.class));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupNavigation$lambda$2(HomeActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.startActivity(new Intent(this$0, (Class<?>) VodBrowserActivity.class));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupNavigation$lambda$3(HomeActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.startActivity(new Intent(this$0, (Class<?>) SeriesBrowserActivity.class));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupNavigation$lambda$4(HomeActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.startActivity(new Intent(this$0, (Class<?>) SearchActivity.class));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupNavigation$lambda$5(HomeActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.startActivity(new Intent(this$0, (Class<?>) SettingsActivity.class));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupNavigation$lambda$7(HomeActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intent intent = new Intent(this$0, (Class<?>) ProfileSelectorActivity.class);
        intent.putExtra(ProfileSelectorActivity.EXTRA_FROM_HOME, true);
        this$0.startActivity(intent);
    }

    public final void setupSidebar() {
        ActivityHomeBinding activityHomeBinding = this.binding;
        ActivityHomeBinding activityHomeBinding2 = null;
        if (activityHomeBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityHomeBinding = null;
        }
        activityHomeBinding.sidebarHeader.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.home.HomeActivity$$ExternalSyntheticLambda5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                HomeActivity.setupSidebar$lambda$8(HomeActivity.this, view);
            }
        });
        ActivityHomeBinding activityHomeBinding3 = this.binding;
        if (activityHomeBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            activityHomeBinding2 = activityHomeBinding3;
        }
        activityHomeBinding2.sidebar.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.studio.gpcpro.iptv.ui.home.HomeActivity$$ExternalSyntheticLambda6
            @Override // android.view.View.OnFocusChangeListener
            public final void onFocusChange(View view, boolean z) {
                HomeActivity.setupSidebar$lambda$9(HomeActivity.this, view, z);
            }
        });
        loadSidebarLogo();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupSidebar$lambda$8(HomeActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.toggleSidebar();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupSidebar$lambda$9(HomeActivity this$0, View view, boolean z) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if (!z || this$0.sidebarExpanded) {
            return;
        }
        this$0.expandSidebar();
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.home.HomeActivity$loadSidebarLogo$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: HomeActivity.kt */
        @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.home.HomeActivity$loadSidebarLogo$1", f = "HomeActivity.kt", i = {}, l = {227}, m = "invokeSuspend", n = {}, s = {})
    final class C00741 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        int label;

        C00741(Continuation<? super C00741> continuation) {
            super(2, (Continuation) continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation) HomeActivity.this.new C00741((Continuation) continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((C00741) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        /* JADX WARN: Unreachable blocks removed: 6, instructions: 19 */
        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            ActivityHomeBinding activityHomeBinding = null;
            if (i == 0) {
                ResultKt.throwOnFailure(obj);
                return Unit.INSTANCE;
            }
            if (i != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            try {
                ResultKt.throwOnFailure(obj);
                byte[] bArr = (byte[]) obj;
                if (bArr != null) {
                    RequestBuilder requestBuilderError = Glide.with((FragmentActivity) HomeActivity.this).load(bArr).error(R.drawable.ic_app_logo);
                    ActivityHomeBinding activityHomeBinding2 = HomeActivity.this.binding;
                    if (activityHomeBinding2 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                    } else {
                        activityHomeBinding = activityHomeBinding2;
                    }
                    requestBuilderError.into(activityHomeBinding.ivSidebarLogo);
                }
            } catch (Exception e) {
                Log.e("BGLoad", "Home loadSidebarLogo: " + e.getMessage());
            }
            return Unit.INSTANCE;
        }
    }

    public final void loadSidebarLogo() {
        BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), kotlin.coroutines.EmptyCoroutineContext.INSTANCE, kotlinx.coroutines.CoroutineStart.DEFAULT, new C00741(null));
    }

    public final void toggleSidebar() {
        if (this.sidebarExpanded) {
            collapseSidebar();
        } else {
            expandSidebar();
        }
    }

    public final void expandSidebar() {
        if (this.sidebarExpanded) {
            return;
        }
        this.sidebarExpanded = true;
        float f = getResources().getDisplayMetrics().density;
        ValueAnimator valueAnimatorOfInt = ValueAnimator.ofInt((int) (this.collapsedWidthDp * f), (int) (this.expandedWidthDp * f));
        valueAnimatorOfInt.setDuration(250L);
        valueAnimatorOfInt.setInterpolator(new DecelerateInterpolator());
        valueAnimatorOfInt.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.studio.gpcpro.iptv.ui.home.HomeActivity$$ExternalSyntheticLambda4
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                HomeActivity.expandSidebar$lambda$12$lambda$11(HomeActivity.this, valueAnimator);
            }
        });
        valueAnimatorOfInt.start();
        Iterator it = getNavLabelIds().iterator();
        while (it.hasNext()) {
            View viewFindViewById = findViewById(((Number) it.next()).intValue());
            if (viewFindViewById != null) {
                Intrinsics.checkNotNull(viewFindViewById);
                viewFindViewById.setVisibility(0);
                viewFindViewById.setAlpha(0.0f);
                viewFindViewById.animate().alpha(1.0f).setDuration(200L).setStartDelay(100L).start();
            }
        }
        ActivityHomeBinding activityHomeBinding = this.binding;
        if (activityHomeBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityHomeBinding = null;
        }
        LinearLayout linearLayout = activityHomeBinding.userInfoTexts;
        linearLayout.setVisibility(0);
        linearLayout.setAlpha(0.0f);
        linearLayout.animate().alpha(1.0f).setDuration(200L).setStartDelay(100L).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void expandSidebar$lambda$12$lambda$11(HomeActivity this$0, ValueAnimator animator) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(animator, "animator");
        Object animatedValue = animator.getAnimatedValue();
        Intrinsics.checkNotNull(animatedValue, "null cannot be cast to non-null type kotlin.Int");
        int iIntValue = ((Integer) animatedValue).intValue();
        ActivityHomeBinding activityHomeBinding = this$0.binding;
        ActivityHomeBinding activityHomeBinding2 = null;
        if (activityHomeBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityHomeBinding = null;
        }
        LinearLayout linearLayout = activityHomeBinding.sidebar;
        ActivityHomeBinding activityHomeBinding3 = this$0.binding;
        if (activityHomeBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            activityHomeBinding2 = activityHomeBinding3;
        }
        ViewGroup.LayoutParams layoutParams = activityHomeBinding2.sidebar.getLayoutParams();
        layoutParams.width = iIntValue;
        linearLayout.setLayoutParams(layoutParams);
    }

    public final void collapseSidebar() {
        if (this.sidebarExpanded) {
            this.sidebarExpanded = false;
            float f = getResources().getDisplayMetrics().density;
            int i = (int) (this.expandedWidthDp * f);
            int i2 = (int) (this.collapsedWidthDp * f);
            Iterator it = getNavLabelIds().iterator();
            while (it.hasNext()) {
                View viewFindViewById = findViewById(((Number) it.next()).intValue());
                if (viewFindViewById != null) {
                    viewFindViewById.setVisibility(8);
                }
            }
            ActivityHomeBinding activityHomeBinding = this.binding;
            if (activityHomeBinding == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                activityHomeBinding = null;
            }
            activityHomeBinding.userInfoTexts.setVisibility(8);
            ValueAnimator valueAnimatorOfInt = ValueAnimator.ofInt(i, i2);
            valueAnimatorOfInt.setDuration(200L);
            valueAnimatorOfInt.setInterpolator(new DecelerateInterpolator());
            valueAnimatorOfInt.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.studio.gpcpro.iptv.ui.home.HomeActivity$$ExternalSyntheticLambda1
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                    HomeActivity.collapseSidebar$lambda$19$lambda$18(HomeActivity.this, valueAnimator);
                }
            });
            valueAnimatorOfInt.start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void collapseSidebar$lambda$19$lambda$18(HomeActivity this$0, ValueAnimator animator) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(animator, "animator");
        Object animatedValue = animator.getAnimatedValue();
        Intrinsics.checkNotNull(animatedValue, "null cannot be cast to non-null type kotlin.Int");
        int iIntValue = ((Integer) animatedValue).intValue();
        ActivityHomeBinding activityHomeBinding = this$0.binding;
        ActivityHomeBinding activityHomeBinding2 = null;
        if (activityHomeBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityHomeBinding = null;
        }
        LinearLayout linearLayout = activityHomeBinding.sidebar;
        ActivityHomeBinding activityHomeBinding3 = this$0.binding;
        if (activityHomeBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            activityHomeBinding2 = activityHomeBinding3;
        }
        ViewGroup.LayoutParams layoutParams = activityHomeBinding2.sidebar.getLayoutParams();
        layoutParams.width = iIntValue;
        linearLayout.setLayoutParams(layoutParams);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void loadContent() {
        ActivityHomeBinding activityHomeBinding = this.binding;
        if (activityHomeBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityHomeBinding = null;
        }
        boolean cameFromSync = getIntent().hasExtra("channels_count") || IptvRepository.cachedVodStreams != null || IptvRepository.cachedSeries != null;
        activityHomeBinding.loadingOverlay.setVisibility(cameFromSync ? 8 : 0);
        BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), kotlin.coroutines.EmptyCoroutineContext.INSTANCE, kotlinx.coroutines.CoroutineStart.DEFAULT, new C00731(null));
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.home.HomeActivity$loadContent$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: HomeActivity.kt */
        @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.home.HomeActivity$loadContent$1", f = "HomeActivity.kt", i = {}, l = {314, 319, 324}, m = "invokeSuspend", n = {}, s = {})
    final class C00731 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        Object L$0;
        int label;

        C00731(Continuation<? super C00731> continuation) {
            super(2, (Continuation) continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation) HomeActivity.this.new C00731((Continuation) continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((C00731) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        /* JADX WARN: Code duplicated, block: B:27:0x00a8 A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:28:0x00a9  */
        /* JADX WARN: Code duplicated, block: B:31:0x00c1 A[Catch: Exception -> 0x00df, TryCatch #0 {Exception -> 0x00df, blocks: (B:8:0x001a, B:29:0x00ab, B:31:0x00c1, B:32:0x00c5, B:13:0x002b, B:25:0x0081, B:16:0x0033, B:22:0x0059, B:19:0x003a), top: B:41:0x000e }] */
        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            HomeActivity homeActivity = HomeActivity.this;
            HomeActivity homeActivity2 = HomeActivity.this;
            HomeActivity homeActivity3;
            Object objWithContext;
            HomeActivity homeActivity4 = HomeActivity.this;
            ActivityHomeBinding activityHomeBinding;
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            ActivityHomeBinding activityHomeBinding2 = null;
            try {
                if (i == 0) {
                    ResultKt.throwOnFailure(obj);
                    homeActivity = HomeActivity.this;
                    this.L$0 = homeActivity;
                    this.label = 1;
                    obj = BuildersKt.withContext(Dispatchers.getIO(), new C00371(HomeActivity.this, null), this);
                    if (obj == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                } else if (i == 1) {
                    homeActivity = (HomeActivity) this.L$0;
                    ResultKt.throwOnFailure(obj);
                } else if (i == 2) {
                    homeActivity2 = (HomeActivity) this.L$0;
                    ResultKt.throwOnFailure(obj);
                } else if (i == 3) {
                    homeActivity4 = (HomeActivity) this.L$0;
                    ResultKt.throwOnFailure(obj);
                } else {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                if (i <= 1) {
                    homeActivity.allChannels = SafeContentFilter.filterChannels((List) obj);
                    homeActivity2 = HomeActivity.this;
                    this.L$0 = homeActivity2;
                    this.label = 2;
                    obj = BuildersKt.withContext(Dispatchers.getIO(), new AnonymousClass2(HomeActivity.this, null), this);
                    if (obj == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                }
                if (i <= 2) {
                    homeActivity2.allMovies = SafeContentFilter.filterMovies((List) obj);
                    homeActivity3 = HomeActivity.this;
                    this.L$0 = homeActivity3;
                    this.label = 3;
                    objWithContext = BuildersKt.withContext(Dispatchers.getIO(), new AnonymousClass3(HomeActivity.this, null), this);
                    if (objWithContext == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    homeActivity4 = homeActivity3;
                    obj = objWithContext;
                }
                homeActivity4.allSeries = SafeContentFilter.filterSeries((List) obj);
                HomeActivity.this.updateUI();
                activityHomeBinding = HomeActivity.this.binding;
                if (activityHomeBinding == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    activityHomeBinding = null;
                }
                activityHomeBinding.loadingOverlay.setVisibility(8);
                HomeActivity.this.bannerHandler.postDelayed(HomeActivity.this.new UpdateCheckRunnable(), 1000L);
                return Unit.INSTANCE;
            } catch (Exception e) {
                if (e instanceof java.util.concurrent.CancellationException) {
                    return Unit.INSTANCE;
                }
                android.util.Log.e("HomeActivity", "loadContent failed", e);
                com.studio.gpcpro.telemetry.AptabaseClient.reportException("Erro na Home", "Falha ao carregar conteúdo da Home", e, "erro");
                ActivityHomeBinding activityHomeBinding3 = HomeActivity.this.binding;
                if (activityHomeBinding3 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                } else {
                    activityHomeBinding2 = activityHomeBinding3;
                }
                activityHomeBinding2.loadingOverlay.setVisibility(8);
                Toast.makeText(HomeActivity.this, "Erro: " + e.getMessage(), 1).show();
            }
            return Unit.INSTANCE;
        }

        /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.home.HomeActivity$loadContent$1$1, reason: invalid class name and collision with other inner class name */
        /* JADX INFO: compiled from: HomeActivity.kt */
                @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.home.HomeActivity$loadContent$1$1", f = "HomeActivity.kt", i = {}, l = {315}, m = "invokeSuspend", n = {}, s = {})
        final class C00371 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super List<? extends LiveStream>>, Object> {
            int label;
            final /* synthetic */ HomeActivity this$0;

            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            C00371(HomeActivity homeActivity, Continuation<? super C00371> continuation) {
                super(2, (Continuation) continuation);
                this.this$0 = homeActivity;
            }

            @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
            public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
                return (Continuation) new C00371(HomeActivity.this, (Continuation) continuation);
            }

            @Override // kotlin.jvm.functions.Function2
            public /* bridge */ /* synthetic */ Object invoke(CoroutineScope coroutineScope, Continuation<? super List<? extends LiveStream>> continuation) {
                return invoke2(coroutineScope, (Continuation<? super List<LiveStream>>) continuation);
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final Object invoke2(CoroutineScope coroutineScope, Continuation<? super List<LiveStream>> continuation) {
                return ((C00371) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
            public final Object invokeSuspend(Object obj) {
                Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                int i = this.label;
                try {
                    if (i == 0) {
                        ResultKt.throwOnFailure(obj);
                        IptvRepository iptvRepository = HomeActivity.this.repository;
                        if (iptvRepository == null) {
                            Intrinsics.throwUninitializedPropertyAccessException("repository");
                            iptvRepository = null;
                        }
                        this.label = 1;
                        obj = iptvRepository.getLiveStreams(this);
                        if (obj == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                    } else {
                        if (i != 1) {
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                        }
                        ResultKt.throwOnFailure(obj);
                    }
                    return (List) obj;
                } catch (Exception unused) {
                    return CollectionsKt.emptyList();
                }
            }
        }

        /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.home.HomeActivity$loadContent$1$2, reason: invalid class name */
        /* JADX INFO: compiled from: HomeActivity.kt */
                @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.home.HomeActivity$loadContent$1$2", f = "HomeActivity.kt", i = {}, l = {320}, m = "invokeSuspend", n = {}, s = {})
        final class AnonymousClass2 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super List<? extends VodStream>>, Object> {
            int label;
            final /* synthetic */ HomeActivity this$0;

            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            AnonymousClass2(HomeActivity homeActivity, Continuation<? super AnonymousClass2> continuation) {
                super(2, (Continuation) continuation);
                this.this$0 = homeActivity;
            }

            @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
            public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
                return (Continuation) new AnonymousClass2(HomeActivity.this, (Continuation) continuation);
            }

            @Override // kotlin.jvm.functions.Function2
            public /* bridge */ /* synthetic */ Object invoke(CoroutineScope coroutineScope, Continuation<? super List<? extends VodStream>> continuation) {
                return invoke2(coroutineScope, (Continuation<? super List<VodStream>>) continuation);
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final Object invoke2(CoroutineScope coroutineScope, Continuation<? super List<VodStream>> continuation) {
                return ((AnonymousClass2) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
            public final Object invokeSuspend(Object obj) {
                Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                int i = this.label;
                try {
                    if (i == 0) {
                        ResultKt.throwOnFailure(obj);
                        IptvRepository iptvRepository = HomeActivity.this.repository;
                        if (iptvRepository == null) {
                            Intrinsics.throwUninitializedPropertyAccessException("repository");
                            iptvRepository = null;
                        }
                        this.label = 1;
                        obj = iptvRepository.getVodStreams(this);
                        if (obj == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                    } else {
                        if (i != 1) {
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                        }
                        ResultKt.throwOnFailure(obj);
                    }
                    return (List) obj;
                } catch (Exception unused) {
                    return CollectionsKt.emptyList();
                }
            }
        }

        /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.home.HomeActivity$loadContent$1$3, reason: invalid class name */
        /* JADX INFO: compiled from: HomeActivity.kt */
                @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.home.HomeActivity$loadContent$1$3", f = "HomeActivity.kt", i = {}, l = {325}, m = "invokeSuspend", n = {}, s = {})
        final class AnonymousClass3 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super List<? extends SeriesItem>>, Object> {
            int label;
            final /* synthetic */ HomeActivity this$0;

            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            AnonymousClass3(HomeActivity homeActivity, Continuation<? super AnonymousClass3> continuation) {
                super(2, (Continuation) continuation);
                this.this$0 = homeActivity;
            }

            @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
            public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
                return (Continuation) new AnonymousClass3(HomeActivity.this, (Continuation) continuation);
            }

            @Override // kotlin.jvm.functions.Function2
            public /* bridge */ /* synthetic */ Object invoke(CoroutineScope coroutineScope, Continuation<? super List<? extends SeriesItem>> continuation) {
                return invoke2(coroutineScope, (Continuation<? super List<SeriesItem>>) continuation);
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final Object invoke2(CoroutineScope coroutineScope, Continuation<? super List<SeriesItem>> continuation) {
                return ((AnonymousClass3) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
            public final Object invokeSuspend(Object obj) {
                Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                int i = this.label;
                try {
                    if (i == 0) {
                        ResultKt.throwOnFailure(obj);
                        IptvRepository iptvRepository = HomeActivity.this.repository;
                        if (iptvRepository == null) {
                            Intrinsics.throwUninitializedPropertyAccessException("repository");
                            iptvRepository = null;
                        }
                        this.label = 1;
                        obj = iptvRepository.getSeries(this);
                        if (obj == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                    } else {
                        if (i != 1) {
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                        }
                        ResultKt.throwOnFailure(obj);
                    }
                    return (List) obj;
                } catch (Exception unused) {
                    return CollectionsKt.emptyList();
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void updateUI() {
        List<VodStream> list = this.allMovies;
        ArrayList arrayList = new ArrayList();
        for (Object obj : list) {
            String streamIcon = ((VodStream) obj).getStreamIcon();
            if (!(streamIcon == null || StringsKt.isBlank(streamIcon))) {
                arrayList.add(obj);
            }
        }
        VodStream vodStream = (VodStream) CollectionsKt.randomOrNull(arrayList, Random.Default);
        if (vodStream != null) {
            setupFeaturedContent(vodStream);
        }
        List listTake = CollectionsKt.take(this.allChannels, 20);
        ActivityHomeBinding activityHomeBinding = this.binding;
        ActivityHomeBinding activityHomeBinding2 = null;
        if (activityHomeBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityHomeBinding = null;
        }
        activityHomeBinding.rvTopChannels.setAdapter(new ChannelAdapter(listTake, new Function1<LiveStream, Unit>() { // from class: com.studio.gpcpro.iptv.ui.home.HomeActivity.updateUI.1
            

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(LiveStream liveStream) {
                invoke2(liveStream);
                return Unit.INSTANCE;
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2(LiveStream channel) {
                Intrinsics.checkNotNullParameter(channel, "channel");
                HomeActivity.this.openChannel(channel);
            }
        }));
        List listTake2 = CollectionsKt.take(CollectionsKt.sortedWith(this.allMovies, new HomeActivity$updateUI$$inlined$sortedByDescending$1()), 20);
        ActivityHomeBinding activityHomeBinding3 = this.binding;
        if (activityHomeBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityHomeBinding3 = null;
        }
        activityHomeBinding3.rvRecentMovies.setAdapter(new ContentAdapter(listTake2, new Function1<VodStream, Unit>() { // from class: com.studio.gpcpro.iptv.ui.home.HomeActivity.updateUI.2
            

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(VodStream vodStream2) {
                invoke2(vodStream2);
                return Unit.INSTANCE;
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2(VodStream movie) {
                Intrinsics.checkNotNullParameter(movie, "movie");
                HomeActivity.this.openMovieDetails(movie);
            }
        }));
        List listTake3 = CollectionsKt.take(CollectionsKt.sortedWith(this.allSeries, new Comparator() { // from class: com.studio.gpcpro.iptv.ui.home.HomeActivity$updateUI$$inlined$sortedByDescending$2
            /* JADX WARN: Multi-variable type inference failed */
            @Override // java.util.Comparator
            public final int compare(Object t, Object t2) {
                String lastModified = ((SeriesItem) t2).getLastModified();
                if (lastModified == null) {
                    lastModified = "0";
                }
                String str = lastModified;
                String lastModified2 = ((SeriesItem) t).getLastModified();
                return ComparisonsKt.compareValues(str, lastModified2 != null ? lastModified2 : "0");
            }
        }), 20);
        ActivityHomeBinding activityHomeBinding4 = this.binding;
        if (activityHomeBinding4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            activityHomeBinding2 = activityHomeBinding4;
        }
        activityHomeBinding2.rvRecentSeries.setAdapter(new SeriesAdapter(listTake3, new Function1<SeriesItem, Unit>() { // from class: com.studio.gpcpro.iptv.ui.home.HomeActivity.updateUI.3
            

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(SeriesItem seriesItem) {
                invoke2(seriesItem);
                return Unit.INSTANCE;
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2(SeriesItem series) {
                Intrinsics.checkNotNullParameter(series, "series");
                HomeActivity.this.openSeriesDetails(series);
            }
        }));
    }

    public final void setupFeaturedContent(final VodStream movie) {
        List<String> groupValues;
        String str;
        if (SafeContentFilter.isSafeMovie(movie)) {
            ActivityHomeBinding activityHomeBinding = this.binding;
            ActivityHomeBinding activityHomeBinding2 = null;
            if (activityHomeBinding == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                activityHomeBinding = null;
            }
            TextView textView = activityHomeBinding.tvFeaturedTitle;
            String name = movie.getName();
            textView.setText(name != null ? name : "");
            ActivityHomeBinding activityHomeBinding3 = this.binding;
            if (activityHomeBinding3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                activityHomeBinding3 = null;
            }
            TextView textView2 = activityHomeBinding3.tvFeaturedRating;
            String rating = movie.getRating();
            if (rating == null) {
                rating = "N/A";
            }
            textView2.setText(rating);
            Regex regex = new Regex("\\((\\d{4})\\)");
            String name2 = movie.getName();
            if (name2 == null) {
                name2 = "";
            }
            MatchResult matchResultFind$default = regex.find(name2, 0);
            ActivityHomeBinding activityHomeBinding4 = this.binding;
            if (activityHomeBinding4 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                activityHomeBinding4 = null;
            }
            activityHomeBinding4.tvFeaturedYear.setText((matchResultFind$default == null || (groupValues = matchResultFind$default.getGroupValues()) == null || (str = groupValues.get(1)) == null) ? "" : str);
            ActivityHomeBinding activityHomeBinding5 = this.binding;
            if (activityHomeBinding5 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                activityHomeBinding5 = null;
            }
            activityHomeBinding5.tvFeaturedBadge.setText(getString(R.string.label_movie));
            String streamIcon = movie.getStreamIcon();
            String str2 = streamIcon;
            if (str2 != null && !StringsKt.isBlank(str2)) {
                RequestBuilder<Drawable> requestBuilderTransition = Glide.with((FragmentActivity) this).load(streamIcon).transition(DrawableTransitionOptions.withCrossFade());
                ActivityHomeBinding activityHomeBinding6 = this.binding;
                if (activityHomeBinding6 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    activityHomeBinding6 = null;
                }
                requestBuilderTransition.into(activityHomeBinding6.ivFeaturedBackdrop);
            }
            ActivityHomeBinding activityHomeBinding7 = this.binding;
            if (activityHomeBinding7 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                activityHomeBinding7 = null;
            }
            activityHomeBinding7.btnPlay.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.home.HomeActivity$$ExternalSyntheticLambda2
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    HomeActivity.setupFeaturedContent$lambda$23(HomeActivity.this, movie, view);
                }
            });
            ActivityHomeBinding activityHomeBinding8 = this.binding;
            if (activityHomeBinding8 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
            } else {
                activityHomeBinding2 = activityHomeBinding8;
            }
            activityHomeBinding2.btnInfo.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.home.HomeActivity$$ExternalSyntheticLambda3
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    HomeActivity.setupFeaturedContent$lambda$24(HomeActivity.this, movie, view);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupFeaturedContent$lambda$23(HomeActivity this$0, VodStream movie, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(movie, "$movie");
        this$0.openMovieDetails(movie);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupFeaturedContent$lambda$24(HomeActivity this$0, VodStream movie, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(movie, "$movie");
        this$0.openMovieDetails(movie);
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
    public final void loadBanners() {
        SessionManager sessionManager = this.sessionManager;
        if (sessionManager == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
            sessionManager = null;
        }
        String deviceId = sessionManager.getDeviceId();
        if (!(!StringsKt.isBlank(deviceId))) {
            deviceId = null;
        }
        if (deviceId == null) {
            GerenciaAppRepository gerenciaAppRepository = this.gerenciaRepo;
            if (gerenciaAppRepository == null) {
                Intrinsics.throwUninitializedPropertyAccessException("gerenciaRepo");
                gerenciaAppRepository = null;
            }
            deviceId = gerenciaAppRepository.getMacHeaderDeviceId();
        }
        Log.d("BannerDebug", "Carregando banners com deviceIdShort=" + deviceId);
        BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), kotlin.coroutines.EmptyCoroutineContext.INSTANCE, kotlinx.coroutines.CoroutineStart.DEFAULT, new C00721(deviceId, null));
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.home.HomeActivity$loadBanners$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: HomeActivity.kt */
        @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.home.HomeActivity$loadBanners$1", f = "HomeActivity.kt", i = {}, l = {437}, m = "invokeSuspend", n = {}, s = {})
    final class C00721 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        final /* synthetic */ String $deviceIdShort;
        int label;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        C00721(String str, Continuation<? super C00721> continuation) {
            super(2, (Continuation) continuation);
            this.$deviceIdShort = str;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation) HomeActivity.this.new C00721(this.$deviceIdShort, (Continuation) continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((C00721) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            if (i == 0) {
                ResultKt.throwOnFailure(obj);
                this.label = 1;
                obj = BuildersKt.withContext(Dispatchers.getIO(), new HomeActivity$loadBanners$1$urls$1(HomeActivity.this, this.$deviceIdShort, null), this);
                if (obj == coroutine_suspended) {
                    return coroutine_suspended;
                }
            } else {
                if (i != 1) {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                ResultKt.throwOnFailure(obj);
            }
            List list = (List) obj;
            Log.d("BannerDebug", "URLs encontradas: " + list.size() + " -> " + list);
            if (!list.isEmpty()) {
                HomeActivity.this.setupBannerSlider(list, this.$deviceIdShort);
            }
            return Unit.INSTANCE;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void setupBannerSlider(final List<String> urls, String deviceIdShort) {
        ActivityHomeBinding activityHomeBinding = this.binding;
        ActivityHomeBinding activityHomeBinding2 = null;
        if (activityHomeBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityHomeBinding = null;
        }
        activityHomeBinding.bannerContainer.setVisibility(0);
        ActivityHomeBinding activityHomeBinding3 = this.binding;
        if (activityHomeBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityHomeBinding3 = null;
        }
        activityHomeBinding3.vpBanners.setAdapter(new BannerAdapter(urls, deviceIdShort));
        ActivityHomeBinding activityHomeBinding4 = this.binding;
        if (activityHomeBinding4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityHomeBinding4 = null;
        }
        activityHomeBinding4.vpBanners.setClipToPadding(false);
        ActivityHomeBinding activityHomeBinding5 = this.binding;
        if (activityHomeBinding5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityHomeBinding5 = null;
        }
        activityHomeBinding5.vpBanners.setClipChildren(false);
        setupDots(urls.size());
        updateDots(0);
        ActivityHomeBinding activityHomeBinding6 = this.binding;
        if (activityHomeBinding6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            activityHomeBinding2 = activityHomeBinding6;
        }
        activityHomeBinding2.vpBanners.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() { // from class: com.studio.gpcpro.iptv.ui.home.HomeActivity.setupBannerSlider.1
            @Override // androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback
            public void onPageSelected(int position) {
                HomeActivity.this.updateDots(position);
            }
        });
        Runnable runnable = new Runnable() { // from class: com.studio.gpcpro.iptv.ui.home.HomeActivity.setupBannerSlider.2
            @Override // java.lang.Runnable
            public void run() {
                ActivityHomeBinding activityHomeBinding7 = HomeActivity.this.binding;
                ActivityHomeBinding activityHomeBinding8 = null;
                if (activityHomeBinding7 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    activityHomeBinding7 = null;
                }
                int currentItem = activityHomeBinding7.vpBanners.getCurrentItem() + 1;
                if (currentItem >= urls.size()) {
                    currentItem = 0;
                }
                ActivityHomeBinding activityHomeBinding9 = HomeActivity.this.binding;
                if (activityHomeBinding9 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                } else {
                    activityHomeBinding8 = activityHomeBinding9;
                }
                activityHomeBinding8.vpBanners.setCurrentItem(currentItem, true);
                HomeActivity.this.bannerHandler.postDelayed(this, 4000L);
            }
        };
        this.bannerRunnable = runnable;
        Handler handler = this.bannerHandler;
        Intrinsics.checkNotNull(runnable);
        handler.postDelayed(runnable, 4000L);
    }

    public final void setupDots(int count) {
        ActivityHomeBinding activityHomeBinding = this.binding;
        if (activityHomeBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityHomeBinding = null;
        }
        activityHomeBinding.dotsContainer.removeAllViews();
        float f = getResources().getDisplayMetrics().density;
        int i = (int) (8 * f);
        int i2 = (int) (4 * f);
        for (int i3 = 0; i3 < count; i3++) {
            ImageView imageView = new ImageView(this);
            imageView.setImageResource(R.drawable.dot_inactive);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(i, i);
            layoutParams.setMargins(i2, 0, i2, 0);
            imageView.setLayoutParams(layoutParams);
            ActivityHomeBinding activityHomeBinding2 = this.binding;
            if (activityHomeBinding2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                activityHomeBinding2 = null;
            }
            activityHomeBinding2.dotsContainer.addView(imageView);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void updateDots(int selected) {
        ActivityHomeBinding activityHomeBinding = this.binding;
        if (activityHomeBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityHomeBinding = null;
        }
        int childCount = activityHomeBinding.dotsContainer.getChildCount();
        int i = 0;
        while (i < childCount) {
            ActivityHomeBinding activityHomeBinding2 = this.binding;
            if (activityHomeBinding2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                activityHomeBinding2 = null;
            }
            View childAt = activityHomeBinding2.dotsContainer.getChildAt(i);
            Intrinsics.checkNotNull(childAt, "null cannot be cast to non-null type android.widget.ImageView");
            ((ImageView) childAt).setImageResource(i == selected ? R.drawable.dot_active : R.drawable.dot_inactive);
            i++;
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        Runnable runnable = this.bannerRunnable;
        if (runnable != null) {
            this.bannerHandler.removeCallbacks(runnable);
        }
        super.onDestroy();
    }
}

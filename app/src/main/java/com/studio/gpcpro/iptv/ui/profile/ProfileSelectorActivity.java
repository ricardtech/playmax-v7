package com.studio.gpcpro.iptv.ui.profile;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Outline;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.NotificationCompat;
import androidx.core.internal.view.SupportMenu;
import androidx.core.view.ViewCompat;
import androidx.lifecycle.LifecycleOwnerKt;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.studio.gpcpro.R;
import com.studio.gpcpro.iptv.data.GerenciaAppRepository;
import com.studio.gpcpro.iptv.data.IptvRepository;
import com.studio.gpcpro.iptv.data.ProfileManager;
import com.studio.gpcpro.iptv.data.SessionManager;
import com.studio.gpcpro.iptv.model.UserProfile;
import com.studio.gpcpro.iptv.model.XtreamAuthResponse;
import com.studio.gpcpro.iptv.model.XtreamUserInfo;
import com.studio.gpcpro.iptv.ui.BaseActivity;
import com.studio.gpcpro.iptv.ui.home.HomeActivity;
import com.studio.gpcpro.iptv.ui.login.LoginActivity;
import com.studio.gpcpro.iptv.ui.splash.SplashActivity;
import com.studio.gpcpro.iptv.util.GuimProfileSync;
import com.studio.gpcpro.iptv.utils.DnsFallbackManager;
import com.studio.gpcpro.telemetry.AptabaseClient;
import java.util.Date;
import java.util.Iterator;
import java.util.Locale;
import kotlin.Metadata;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref;
import kotlin.text.StringsKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Dispatchers;
import org.json.JSONObject;

/* JADX INFO: compiled from: ProfileSelectorActivity.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class ProfileSelectorActivity extends BaseActivity {
    public static final String EXTRA_FROM_HOME = "from_home";
    private static final String TAG = "ProfileSelector";
    private View activeOverlay;
    private ProgressBar activeProgressBar;
    private GerenciaAppRepository gerenciaRepo;
    private final Gson gson = new Gson();
    private boolean isFromHome;
    private boolean isSelectingProfile;
    private ProfileManager profileManager;
    private LinearLayout profilesContainer;
    private SessionManager sessionManager;

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Type inference failed for: r5v1, types: [java.lang.CharSequence, java.lang.Object] */
    public static final void loadProfiles$lambda$1(ProfileSelectorActivity this$0) {
        int childCount;
        UserProfile activeProfile;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        LinearLayout linearLayout = this$0.profilesContainer;
        if (linearLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("profilesContainer");
            linearLayout = null;
        }
        if (linearLayout != null && (childCount = linearLayout.getChildCount()) > 0) {
            ProfileManager profileManager = this$0.profileManager;
            int i = 0;
            if (profileManager != null && (activeProfile = profileManager.getActiveProfile()) != null) {
                String name = activeProfile.getName();
                if (name == null) {
                    name = activeProfile.getUsername();
                }
                if (name != null) {
                    for (int i2 = 0; i2 < childCount; i2++) {
                        View childAt = linearLayout.getChildAt(i2);
                        if (childAt != null && TextUtils.equals(name, childAt.getTag() != null ? childAt.getTag().toString() : null)) {
                            i = i2;
                            break;
                        }
                    }
                }
            }
            View childAt2 = linearLayout.getChildAt(i);
            if (childAt2 != null) {
                childAt2.requestFocus();
            }
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_selector);
        ProfileSelectorActivity profileSelectorActivity = this;
        this.profileManager = new ProfileManager(profileSelectorActivity);
        this.sessionManager = new SessionManager(profileSelectorActivity);
        this.gerenciaRepo = new GerenciaAppRepository(profileSelectorActivity);
        this.isFromHome = getIntent().getBooleanExtra(EXTRA_FROM_HOME, false);
        View viewFindViewById = findViewById(R.id.profiles_container);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById, "findViewById(...)");
        this.profilesContainer = (LinearLayout) viewFindViewById;
        boolean zHasSystemFeature = getPackageManager().hasSystemFeature("android.software.leanback");
        ImageView imageView = (ImageView) findViewById(R.id.btn_back);
        if (!zHasSystemFeature && this.isFromHome) {
            imageView.setVisibility(0);
            imageView.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.profile.ProfileSelectorActivity$$ExternalSyntheticLambda1
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    ProfileSelectorActivity.onCreate$lambda$0(ProfileSelectorActivity.this, view);
                }
            });
        }
        TextView textView = (TextView) findViewById(R.id.tvProfileMac);
        GerenciaAppRepository gerenciaAppRepository = this.gerenciaRepo;
        if (gerenciaAppRepository == null) {
            Intrinsics.throwUninitializedPropertyAccessException("gerenciaRepo");
            gerenciaAppRepository = null;
        }
        String upperCase = gerenciaAppRepository.getCurrentMac().toUpperCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(upperCase, "toUpperCase(...)");
        textView.setText(upperCase);
        loadProfiles();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreate$lambda$0(ProfileSelectorActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.finish();
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        loadProfiles();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void loadProfiles() {
        LinearLayout linearLayout = this.profilesContainer;
        LinearLayout linearLayout2 = null;
        if (linearLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("profilesContainer");
            linearLayout = null;
        }
        linearLayout.removeAllViews();
        ProfileManager profileManager = this.profileManager;
        if (profileManager == null) {
            Intrinsics.throwUninitializedPropertyAccessException("profileManager");
            profileManager = null;
        }
        Iterator<UserProfile> it = profileManager.getProfiles().iterator();
        while (it.hasNext()) {
            addProfileView(it.next());
        }
        addNewProfileButton();
        LinearLayout linearLayout3 = this.profilesContainer;
        if (linearLayout3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("profilesContainer");
        } else {
            linearLayout2 = linearLayout3;
        }
        linearLayout2.post(new Runnable() { // from class: com.studio.gpcpro.iptv.ui.profile.ProfileSelectorActivity$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                ProfileSelectorActivity.loadProfiles$lambda$1(ProfileSelectorActivity.this);
            }
        });
    }

    /* JADX WARN: Type inference failed for: r10v1, types: [T, android.widget.LinearLayout] */
    private final void addProfileView(final UserProfile profile) {
        String name = profile.getName();
        if (name == null && (name = profile.getUsername()) == null) {
            name = "Perfil";
        }
        String str = name;
        boolean zIsProfileExpired = isProfileExpired(profile);
        final Ref.ObjectRef objectRef = new Ref.ObjectRef();
        LinearLayout CreateProfileItemView = createProfileItemView(ProfileManager.INSTANCE.getAvatarResource(profile.getAvatarIndex()), str, false, zIsProfileExpired, new Function0<Unit>() { // from class: com.studio.gpcpro.iptv.ui.profile.ProfileSelectorActivity$addProfileView$itemView$1
            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            

            @Override // kotlin.jvm.functions.Function0
            public /* bridge */ /* synthetic */ Unit invoke() {
                invoke2();
                return Unit.INSTANCE;
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2() {
                if (ProfileSelectorActivity.this.isSelectingProfile) {
                    return;
                }
                View view = (View) objectRef.element;
                if (view != null) {
                    ProfileSelectorActivity.this.showProfileLoading(view);
                }
                ProfileSelectorActivity.this.selectProfile(profile);
            }
        }, new Function0<Boolean>() { // from class: com.studio.gpcpro.iptv.ui.profile.ProfileSelectorActivity$addProfileView$itemView$2
            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // kotlin.jvm.functions.Function0
            public final Boolean invoke() {
                return Boolean.valueOf(ProfileSelectorActivity.this.showProfileOptions(profile));
            }
        }, new Function0<Unit>() { // from class: com.studio.gpcpro.iptv.ui.profile.ProfileSelectorActivity$addProfileView$itemView$3
            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            

            @Override // kotlin.jvm.functions.Function0
            public /* bridge */ /* synthetic */ Unit invoke() {
                invoke2();
                return Unit.INSTANCE;
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2() {
                ProfileSelectorActivity.this.showProfileOptions(profile);
            }
        });
        CreateProfileItemView.setTag(str);
        objectRef.element = CreateProfileItemView;
        LinearLayout linearLayout = this.profilesContainer;
        if (linearLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("profilesContainer");
            linearLayout = null;
        }
        linearLayout.addView((View) CreateProfileItemView);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final boolean isProfileExpired(UserProfile profile) {
        if (profile.getAuthResponseJson().length() == 0) {
            return false;
        }
        try {
            JSONObject jSONObjectOptJSONObject = new JSONObject(profile.getAuthResponseJson()).optJSONObject("user_info");
            if (jSONObjectOptJSONObject == null) {
                return false;
            }
            if (!Intrinsics.areEqual(jSONObjectOptJSONObject.optString(NotificationCompat.CATEGORY_STATUS, ""), "Active")) {
                return true;
            }
            String strOptString = jSONObjectOptJSONObject.optString("exp_date", "");
            Intrinsics.checkNotNull(strOptString);
            Long longOrNull = StringsKt.toLongOrNull(strOptString);
            if (longOrNull != null) {
                return new Date(longOrNull.longValue() * ((long) 1000)).before(new Date());
            }
            return false;
        } catch (Exception unused) {
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void showProfileLoading(View profileView) {
        this.isSelectingProfile = true;
        Object tag = profileView.getTag(R.id.tag_profile_progress);
        ProgressBar progressBar = tag instanceof ProgressBar ? (ProgressBar) tag : null;
        Object tag2 = profileView.getTag(R.id.tag_profile_overlay);
        View view = tag2 instanceof View ? (View) tag2 : null;
        if (progressBar != null) {
            progressBar.setVisibility(0);
        }
        if (view != null) {
            view.setVisibility(0);
        }
        this.activeProgressBar = progressBar;
        this.activeOverlay = view;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void hideProfileLoading() {
        ProgressBar progressBar = this.activeProgressBar;
        if (progressBar != null) {
            progressBar.setVisibility(8);
        }
        View view = this.activeOverlay;
        if (view != null) {
            view.setVisibility(8);
        }
        this.activeProgressBar = null;
        this.activeOverlay = null;
        this.isSelectingProfile = false;
    }

    private final void addNewProfileButton() {
        LinearLayout linearLayoutCreateProfileItemView$default = createProfileItemView$default(this, R.drawable.novoperfil, "Novo usuário", true, false, new Function0<Unit>() { // from class: com.studio.gpcpro.iptv.ui.profile.ProfileSelectorActivity$addNewProfileButton$itemView$1
            

            @Override // kotlin.jvm.functions.Function0
            public /* bridge */ /* synthetic */ Unit invoke() {
                invoke2();
                return Unit.INSTANCE;
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2() {
                ProfileSelectorActivity.this.openAddProfile();
            }
        }, new Function0<Boolean>() { // from class: com.studio.gpcpro.iptv.ui.profile.ProfileSelectorActivity$addNewProfileButton$itemView$2
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // kotlin.jvm.functions.Function0
            public final Boolean invoke() {
                return false;
            }
        }, null, 8, null);
        LinearLayout linearLayout = this.profilesContainer;
        if (linearLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("profilesContainer");
            linearLayout = null;
        }
        linearLayout.addView(linearLayoutCreateProfileItemView$default);
    }

    /* JADX WARN: Multi-variable type inference failed */
    static /* synthetic */ LinearLayout createProfileItemView$default(ProfileSelectorActivity profileSelectorActivity, int i, String str, boolean z, boolean z2, Function0 function0, Function0 function1, Function0 function2, int i2, Object obj) {
        return profileSelectorActivity.createProfileItemView(i, str, (i2 & 4) != 0 ? false : z, (i2 & 8) != 0 ? false : z2, function0, function1, (i2 & 64) != 0 ? null : function2);
    }

    private final LinearLayout createProfileItemView(int avatarRes, String name, boolean isNewProfile, boolean isExpired, final Function0<Unit> onClick, final Function0<Boolean> onLongClick, final Function0<Unit> onEditClick) {
        float f = getResources().getDisplayMetrics().density;
        ProfileSelectorActivity profileSelectorActivity = this;
        LinearLayout linearLayout = new LinearLayout(profileSelectorActivity);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(1);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams((int) (120 * f), -2);
        int i = (int) (12 * f);
        layoutParams.setMargins(i, 0, i, 0);
        linearLayout.setLayoutParams(layoutParams);
        linearLayout.setFocusable(true);
        linearLayout.setFocusableInTouchMode(true);
        linearLayout.setClickable(true);
        linearLayout.setBackground(linearLayout.getResources().getDrawable(R.drawable.bg_profile_focus, null));
        final int i2 = (int) (8 * f);
        linearLayout.setPadding(i2, i2, i2, i2);
        linearLayout.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.profile.ProfileSelectorActivity$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ProfileSelectorActivity.createProfileItemView$lambda$6$lambda$3(onClick, view);
            }
        });
        linearLayout.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.studio.gpcpro.iptv.ui.profile.ProfileSelectorActivity$$ExternalSyntheticLambda3
            @Override // android.view.View.OnLongClickListener
            public final boolean onLongClick(View view) {
                return ProfileSelectorActivity.createProfileItemView$lambda$6$lambda$4(onLongClick, view);
            }
        });
        linearLayout.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.studio.gpcpro.iptv.ui.profile.ProfileSelectorActivity$$ExternalSyntheticLambda4
            @Override // android.view.View.OnFocusChangeListener
            public final void onFocusChange(View view, boolean z) {
                ProfileSelectorActivity.createProfileItemView$lambda$6$lambda$5(view, z);
            }
        });
        int i3 = (int) (90 * f);
        FrameLayout frameLayout = new FrameLayout(profileSelectorActivity);
        frameLayout.setLayoutParams(new LinearLayout.LayoutParams(i3, i3));
        frameLayout.setClipChildren(false);
        frameLayout.setClipToPadding(false);
        ViewOutlineProvider viewOutlineProvider = new ViewOutlineProvider() { // from class: com.studio.gpcpro.iptv.ui.profile.ProfileSelectorActivity$createProfileItemView$roundedOutline$1
            @Override // android.view.ViewOutlineProvider
            public void getOutline(View view, Outline outline) {
                Intrinsics.checkNotNullParameter(view, "view");
                Intrinsics.checkNotNullParameter(outline, "outline");
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), i2);
            }
        };
        ImageView imageView = new ImageView(profileSelectorActivity);
        imageView.setLayoutParams(new FrameLayout.LayoutParams(i3, i3));
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        imageView.setClipToOutline(true);
        ViewOutlineProvider viewOutlineProvider2 = viewOutlineProvider;
        imageView.setOutlineProvider(viewOutlineProvider2);
        imageView.setImageResource(avatarRes);
        frameLayout.addView(imageView);
        View view = new View(profileSelectorActivity);
        view.setLayoutParams(new FrameLayout.LayoutParams(i3, i3));
        view.setBackgroundColor(-1442840576);
        view.setVisibility(8);
        view.setClipToOutline(true);
        view.setOutlineProvider(viewOutlineProvider2);
        frameLayout.addView(view);
        int i4 = (int) (36 * f);
        ProgressBar progressBar = new ProgressBar(profileSelectorActivity, null, android.R.attr.progressBarStyleSmall);
        progressBar.setLayoutParams(new FrameLayout.LayoutParams(i4, i4, 17));
        progressBar.setVisibility(8);
        progressBar.setIndeterminateTintList(ColorStateList.valueOf(-1));
        frameLayout.addView(progressBar);
        linearLayout.setTag(R.id.tag_profile_progress, progressBar);
        linearLayout.setTag(R.id.tag_profile_overlay, view);
        if (!isNewProfile && isExpired) {
            TextView textView = new TextView(profileSelectorActivity);
            textView.setText("EXPIRADO");
            textView.setTextColor(-1);
            textView.setTextSize(8.0f);
            textView.setTypeface(textView.getTypeface(), 1);
            int i5 = (int) (6 * f);
            int i6 = (int) (3 * f);
            textView.setPadding(i5, i6, i5, i6);
            textView.setBackgroundColor(-855703552);
            textView.setLayoutParams(new FrameLayout.LayoutParams(-2, -2, 8388659));
            frameLayout.addView(textView);
        }
        if (!isNewProfile && onEditClick != null) {
            int i7 = (int) (22 * f);
            ImageView imageView2 = new ImageView(profileSelectorActivity);
            FrameLayout.LayoutParams layoutParams2 = new FrameLayout.LayoutParams(i7, i7, 8388693);
            int i8 = (int) ((-3) * f);
            layoutParams2.setMargins(0, 0, i8, i8);
            imageView2.setLayoutParams(layoutParams2);
            imageView2.setImageResource(R.drawable.ic_edit_pencil);
            imageView2.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            int i9 = (int) (4 * f);
            imageView2.setPadding(i9, i9, i9, i9);
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setShape(1);
            gradientDrawable.setColor(-13421773);
            gradientDrawable.setStroke((int) (1 * f), -10066330);
            imageView2.setBackground(gradientDrawable);
            imageView2.setClickable(true);
            imageView2.setFocusable(false);
            imageView2.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.profile.ProfileSelectorActivity$$ExternalSyntheticLambda5
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    onEditClick.invoke();
                }
            });
            frameLayout.addView(imageView2);
        }
        linearLayout.addView(frameLayout);
        TextView textView2 = new TextView(profileSelectorActivity);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams3.topMargin = i2;
        textView2.setLayoutParams(layoutParams3);
        textView2.setText(name);
        textView2.setTextColor(-3355444);
        textView2.setTextSize(13.0f);
        textView2.setGravity(17);
        textView2.setMaxLines(1);
        textView2.setEllipsize(TextUtils.TruncateAt.END);
        linearLayout.addView(textView2);
        return linearLayout;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void createProfileItemView$lambda$6$lambda$3(Function0 onClick, View view) {
        Intrinsics.checkNotNullParameter(onClick, "$onClick");
        onClick.invoke();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean createProfileItemView$lambda$6$lambda$4(Function0 onLongClick, View view) {
        Intrinsics.checkNotNullParameter(onLongClick, "$onLongClick");
        return ((Boolean) onLongClick.invoke()).booleanValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void createProfileItemView$lambda$6$lambda$5(View view, boolean z) {
        float f = z ? 1.1f : 1.0f;
        view.animate().scaleX(f).scaleY(f).setDuration(200L).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void selectProfile(UserProfile profile) {
        Log.d(TAG, "Perfil selecionado: " + profile.getName() + " (" + profile.getUsername() + ")");
        ProfileManager profileManager = this.profileManager;
        if (profileManager == null) {
            Intrinsics.throwUninitializedPropertyAccessException("profileManager");
            profileManager = null;
        }
        profileManager.setActiveProfileId(profile.getId());
        BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), kotlin.coroutines.EmptyCoroutineContext.INSTANCE, kotlinx.coroutines.CoroutineStart.DEFAULT, new AnonymousClass1(profile, this, null));
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.profile.ProfileSelectorActivity$selectProfile$1, reason: invalid class name */
    /* JADX INFO: compiled from: ProfileSelectorActivity.kt */
        @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.profile.ProfileSelectorActivity$selectProfile$1", f = "ProfileSelectorActivity.kt", i = {}, l = {357}, m = "invokeSuspend", n = {}, s = {})
    final class AnonymousClass1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        final /* synthetic */ UserProfile $profile;
        int label;
        final /* synthetic */ ProfileSelectorActivity this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        AnonymousClass1(UserProfile userProfile, ProfileSelectorActivity profileSelectorActivity, Continuation<? super AnonymousClass1> continuation) {
            super(2, (Continuation) continuation);
            this.this$0 = profileSelectorActivity;
            this.$profile = userProfile;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation) new AnonymousClass1(this.$profile, ProfileSelectorActivity.this, (Continuation) continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((AnonymousClass1) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            SessionManager sessionManager;
            Object objWithContext;
            SessionManager sessionManager2;
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            try {
                if (i == 0) {
                    ResultKt.throwOnFailure(obj);
                    Log.d(ProfileSelectorActivity.TAG, "🔄 Reautenticando perfil " + this.$profile.getName());
                    this.label = 1;
                    objWithContext = BuildersKt.withContext(Dispatchers.getIO(), new ProfileSelectorActivity$selectProfile$1$authResponse$1(this.$profile, null), this);
                    if (objWithContext == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                } else {
                    if (i != 1) {
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    ResultKt.throwOnFailure(obj);
                    objWithContext = obj;
                }
                XtreamAuthResponse xtreamAuthResponse = (XtreamAuthResponse) objWithContext;
                XtreamUserInfo userInfo = xtreamAuthResponse.getUserInfo();
                if (userInfo != null && "Active".equalsIgnoreCase(userInfo.getStatus())) {
                    UserProfile userProfile = this.$profile;
                    String json = ProfileSelectorActivity.this.gson.toJson(xtreamAuthResponse);
                    Intrinsics.checkNotNullExpressionValue(json, "toJson(...)");
                    UserProfile userProfileCopy = userProfile.copy(userProfile.getId(), userProfile.getName(), userProfile.getAvatarIndex(), userProfile.getUsername(), userProfile.getPassword(), userProfile.getResellerCode(), userProfile.getServerUrl(), json, userProfile.getCreatedAt());
                    ProfileManager profileManager = ProfileSelectorActivity.this.profileManager;
                    if (profileManager == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("profileManager");
                        profileManager = null;
                    }
                    profileManager.saveProfile(userProfileCopy);
                    profileManager.setActiveProfileId(userProfileCopy.getId());
                    SessionManager sessionManager3 = ProfileSelectorActivity.this.sessionManager;
                    if (sessionManager3 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
                        sessionManager2 = null;
                    } else {
                        sessionManager2 = sessionManager3;
                    }
                    String resolvedServerUrl = GuimProfileSync.getResolvedServerUrl(ProfileSelectorActivity.this, this.$profile);
                    ProfileSelectorActivity profileSelectorActivity = ProfileSelectorActivity.this;
                    DnsFallbackManager.setPrimaryDns(profileSelectorActivity, resolvedServerUrl);
                    DnsFallbackManager.setActiveDns(profileSelectorActivity, resolvedServerUrl);
                    DnsFallbackManager.setBackupDns(profileSelectorActivity, GuimProfileSync.getBackupUrlForProfile(profileSelectorActivity, this.$profile));
                    profileSelectorActivity.getSharedPreferences("webplayer_profiles", 0).edit().remove("last_access_invalid_message").apply();
                    String username = this.$profile.getUsername();
                    String password = this.$profile.getPassword();
                    String resellerCode = this.$profile.getResellerCode();
                    if (resellerCode == null) {
                        resellerCode = "";
                    }
                    SessionManager.saveSession$default(sessionManager2, resolvedServerUrl, username, password, resellerCode, xtreamAuthResponse, null, 32, null);
                    Log.d(ProfileSelectorActivity.TAG, "✅ Perfil autenticado com sucesso");
                    IptvRepository.cachedVodStreams = null;
                    IptvRepository.cachedSeries = null;
                    AptabaseClient.trackProfileSelect(this.$profile.getName(), this.$profile.getUsername(), this.$profile.getServerUrl(), new ProfileManager(ProfileSelectorActivity.this).getProfileCount());
                    Intent intent = new Intent(ProfileSelectorActivity.this, (Class<?>) SplashActivity.class);
                    intent.putExtra("sync_mode", true);
                    intent.setFlags(268468224);
                    ProfileSelectorActivity.this.startActivity(intent);
                    ProfileSelectorActivity.this.finish();
                } else {
                    Log.w(ProfileSelectorActivity.TAG, "❌ Perfil " + this.$profile.getName() + " expirado/inativo");
                    String statusDetail = userInfo != null ? String.valueOf(userInfo.getStatus()) : "user_info=null";
                    AptabaseClient.reportError("Perfil '" + this.$profile.getName() + "' (" + this.$profile.getServerUrl() + ") retornou status: " + statusDetail, "Falha na Troca de Perfil", "", "alerta");
                    UserProfile userProfile2 = this.$profile;
                    UserProfile userProfileCopy2 = userProfile2.copy(userProfile2.getId(), userProfile2.getName(), userProfile2.getAvatarIndex(), userProfile2.getUsername(), userProfile2.getPassword(), userProfile2.getResellerCode(), userProfile2.getServerUrl(), "{\"user_info\":{\"status\":\"Expired\",\"auth\":0,\"exp_date\":\"0\"}}", userProfile2.getCreatedAt());
                    ProfileManager profileManager2 = ProfileSelectorActivity.this.profileManager;
                    if (profileManager2 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("profileManager");
                        profileManager2 = null;
                    }
                    profileManager2.saveProfile(userProfileCopy2);
                    ProfileSelectorActivity.this.hideProfileLoading();
                    ProfileSelectorActivity.this.loadProfiles();
                    Toast.makeText(ProfileSelectorActivity.this, "Servidor inválido ou expirado. Sua lista pode estar vencida ou o servidor em manutenção.", 1).show();
                }
            } catch (Exception e) {
                Log.e(ProfileSelectorActivity.TAG, "Erro na reauth: " + e.getMessage(), e);
                AptabaseClient.reportException("Falha na Troca de Perfil", "Erro ao autenticar perfil '" + this.$profile.getName() + "' (" + this.$profile.getServerUrl() + ")", e, "erro");
                if (this.$profile.getAuthResponseJson().length() > 0 && !ProfileSelectorActivity.this.isProfileExpired(this.$profile)) {
                    Log.w(ProfileSelectorActivity.TAG, "⚠️ Usando sessão salva como fallback");
                    try {
                        XtreamAuthResponse xtreamAuthResponse2 = (XtreamAuthResponse) ProfileSelectorActivity.this.gson.fromJson(this.$profile.getAuthResponseJson(), XtreamAuthResponse.class);
                        SessionManager sessionManager4 = ProfileSelectorActivity.this.sessionManager;
                        if (sessionManager4 == null) {
                            Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
                            sessionManager = null;
                        } else {
                            sessionManager = sessionManager4;
                        }
                        String serverUrl = this.$profile.getServerUrl();
                        String username2 = this.$profile.getUsername();
                        String password2 = this.$profile.getPassword();
                        String resellerCode2 = this.$profile.getResellerCode();
                        if (resellerCode2 == null) {
                            resellerCode2 = "";
                        }
                        Intrinsics.checkNotNull(xtreamAuthResponse2);
                        SessionManager.saveSession$default(sessionManager, serverUrl, username2, password2, resellerCode2, xtreamAuthResponse2, null, 32, null);
                        Intent intent2 = new Intent(ProfileSelectorActivity.this, (Class<?>) HomeActivity.class);
                        intent2.setFlags(268468224);
                        ProfileSelectorActivity.this.startActivity(intent2);
                        ProfileSelectorActivity.this.finish();
                        return Unit.INSTANCE;
                    } catch (Exception unused) {
                        ProfileSelectorActivity.this.hideProfileLoading();
                        Toast.makeText(ProfileSelectorActivity.this, "Servidor inválido, vencido ou em manutenção. Tente novamente mais tarde.", 0).show();
                        return Unit.INSTANCE;
                    }
                }
                ProfileSelectorActivity.this.hideProfileLoading();
                Toast.makeText(ProfileSelectorActivity.this, "Servidor inválido, vencido ou em manutenção. Tente novamente mais tarde.", 0).show();
            }
            return Unit.INSTANCE;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void openAddProfile() {
        Intent intent = new Intent(this, (Class<?>) LoginActivity.class);
        intent.putExtra(LoginActivity.EXTRA_ADD_PROFILE, true);
        ProfileManager profileManager = this.profileManager;
        if (profileManager == null) {
            Intrinsics.throwUninitializedPropertyAccessException("profileManager");
            profileManager = null;
        }
        intent.putExtra(LoginActivity.EXTRA_AVATAR_INDEX, profileManager.getNextAvailableAvatarIndex());
        startActivity(intent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final boolean showProfileOptions(final UserProfile profile) {
        View viewInflate = getLayoutInflater().inflate(R.layout.dialog_edit_profile, (ViewGroup) null);
        ProfileSelectorActivity profileSelectorActivity = this;
        final AlertDialog alertDialogCreate = new AlertDialog.Builder(profileSelectorActivity, android.R.style.Theme_DeviceDefault_Dialog_Alert).setView(viewInflate).create();
        Window window = alertDialogCreate.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(0));
        }
        float f = getResources().getDisplayMetrics().density;
        final int i = (int) (8 * f);
        ImageView imageView = (ImageView) viewInflate.findViewById(R.id.iv_current_avatar);
        imageView.setImageResource(ProfileManager.INSTANCE.getAvatarResource(profile.getAvatarIndex()));
        imageView.setClipToOutline(true);
        imageView.setOutlineProvider(new ViewOutlineProvider() { // from class: com.studio.gpcpro.iptv.ui.profile.ProfileSelectorActivity.showProfileOptions.1
            @Override // android.view.ViewOutlineProvider
            public void getOutline(View view, Outline outline) {
                Intrinsics.checkNotNullParameter(view, "view");
                Intrinsics.checkNotNullParameter(outline, "outline");
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), i);
            }
        });
        TextView textView = (TextView) viewInflate.findViewById(R.id.tv_profile_name);
        String name = profile.getName();
        if (name == null) {
            name = "Perfil";
        }
        textView.setText(name);
        RecyclerView recyclerView = (RecyclerView) viewInflate.findViewById(R.id.rv_avatars);
        int i2 = (int) (70 * f);
        double d = getResources().getDisplayMetrics().widthPixels;
        recyclerView.setLayoutManager(new GridLayoutManager(profileSelectorActivity, Math.max(4, (((int) (0.6d * d)) - (((int) f) * 48)) / ((i * 2) + i2))));
        recyclerView.setAdapter(new AnonymousClass2(i, i2, i, f, ProfileManager.INSTANCE.getAVATAR_DRAWABLES(), profile, imageView));
        ((TextView) viewInflate.findViewById(R.id.btn_delete_profile)).setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.profile.ProfileSelectorActivity$$ExternalSyntheticLambda7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ProfileSelectorActivity.showProfileOptions$lambda$20(ProfileSelectorActivity.this, profile, alertDialogCreate, view);
            }
        });
        ((TextView) viewInflate.findViewById(R.id.btn_cancel)).setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.profile.ProfileSelectorActivity$$ExternalSyntheticLambda8
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                alertDialogCreate.dismiss();
            }
        });
        alertDialogCreate.show();
        int i3 = (int) (((double) getResources().getDisplayMetrics().heightPixels) * 0.8d);
        Window window2 = alertDialogCreate.getWindow();
        if (window2 != null) {
            window2.setLayout((int) (d * 0.65d), i3);
        }
        return true;
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.profile.ProfileSelectorActivity$showProfileOptions$2, reason: invalid class name */
    /* JADX INFO: compiled from: ProfileSelectorActivity.kt */
        public final class AnonymousClass2 extends RecyclerView.Adapter<AvatarViewHolder> {
        final /* synthetic */ int $avatarSize;
        final /* synthetic */ int[] $avatars;
        final /* synthetic */ int $cornerRadius;
        final /* synthetic */ float $density;
        final /* synthetic */ ImageView $ivCurrentAvatar;
        final /* synthetic */ UserProfile $profile;
        final /* synthetic */ int $spacing;

        AnonymousClass2(int i, int i2, int i3, float f, int[] iArr, UserProfile userProfile, ImageView imageView) {
            this.$spacing = i;
            this.$avatarSize = i2;
            this.$cornerRadius = i3;
            this.$density = f;
            this.$avatars = iArr;
            this.$profile = userProfile;
            this.$ivCurrentAvatar = imageView;
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public AvatarViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            Intrinsics.checkNotNullParameter(parent, "parent");
            FrameLayout frameLayout = new FrameLayout(ProfileSelectorActivity.this);
            int i = this.$spacing;
            frameLayout.setLayoutParams(new ViewGroup.LayoutParams(-1, -2));
            frameLayout.setPadding(i, i, i, i);
            ImageView imageView = new ImageView(ProfileSelectorActivity.this);
            int i2 = this.$avatarSize;
            final int i3 = this.$cornerRadius;
            imageView.setLayoutParams(new FrameLayout.LayoutParams(i2, i2));
            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            imageView.setClipToOutline(true);
            imageView.setOutlineProvider(new ViewOutlineProvider() { // from class: com.studio.gpcpro.iptv.ui.profile.ProfileSelectorActivity$showProfileOptions$2$onCreateViewHolder$img$1$1
                @Override // android.view.ViewOutlineProvider
                public void getOutline(View view, Outline outline) {
                    Intrinsics.checkNotNullParameter(view, "view");
                    Intrinsics.checkNotNullParameter(outline, "outline");
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), i3);
                }
            });
            imageView.setFocusable(true);
            imageView.setFocusableInTouchMode(true);
            View view = new View(ProfileSelectorActivity.this);
            int i4 = this.$avatarSize;
            int i5 = this.$cornerRadius;
            float f = this.$density;
            view.setLayoutParams(new FrameLayout.LayoutParams(i4, i4));
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setShape(0);
            gradientDrawable.setCornerRadius(i5);
            gradientDrawable.setStroke((int) (2 * f), ViewCompat.MEASURED_SIZE_MASK);
            view.setBackground(gradientDrawable);
            view.setVisibility(8);
            frameLayout.addView(imageView);
            frameLayout.addView(view);
            return new AvatarViewHolder(frameLayout, imageView, view);
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public void onBindViewHolder(final AvatarViewHolder holder, final int position) {
            Intrinsics.checkNotNullParameter(holder, "holder");
            holder.getImageView().setImageResource(this.$avatars[position]);
            boolean z = position == this.$profile.getAvatarIndex();
            holder.getBorder().setVisibility(z ? 0 : 8);
            if (z) {
                Drawable background = holder.getBorder().getBackground();
                GradientDrawable gradientDrawable = background instanceof GradientDrawable ? (GradientDrawable) background : null;
                if (gradientDrawable != null) {
                    gradientDrawable.setStroke((int) (2 * this.$density), -1);
                }
            }
            ImageView imageView = holder.getImageView();
            final float f = this.$density;
            final UserProfile userProfile = this.$profile;
            imageView.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.studio.gpcpro.iptv.ui.profile.ProfileSelectorActivity$showProfileOptions$2$$ExternalSyntheticLambda0
                @Override // android.view.View.OnFocusChangeListener
                public final void onFocusChange(View view, boolean z2) {
                    ProfileSelectorActivity.AnonymousClass2.onBindViewHolder$lambda$4(holder, f, position, userProfile, view, z2);
                }
            });
            ImageView imageView2 = holder.getImageView();
            final UserProfile userProfile2 = this.$profile;
            final ProfileSelectorActivity profileSelectorActivity = ProfileSelectorActivity.this;
            final ImageView imageView3 = this.$ivCurrentAvatar;
            final int[] iArr = this.$avatars;
            imageView2.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.profile.ProfileSelectorActivity$showProfileOptions$2$$ExternalSyntheticLambda1
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    ProfileSelectorActivity.AnonymousClass2.onBindViewHolder$lambda$5(userProfile2, position, profileSelectorActivity, imageView3, iArr, AnonymousClass2.this, view);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void onBindViewHolder$lambda$4(AvatarViewHolder holder, float f, int i, UserProfile profile, View view, boolean z) {
            GradientDrawable gradientDrawable;
            Intrinsics.checkNotNullParameter(holder, "$holder");
            Intrinsics.checkNotNullParameter(profile, "$profile");
            float f2 = z ? 1.15f : 1.0f;
            holder.itemView.animate().scaleX(f2).scaleY(f2).setDuration(150L).start();
            if (z) {
                Drawable background = holder.getBorder().getBackground();
                gradientDrawable = background instanceof GradientDrawable ? (GradientDrawable) background : null;
                if (gradientDrawable != null) {
                    gradientDrawable.setStroke((int) (2 * f), SupportMenu.CATEGORY_MASK);
                }
                holder.getBorder().setVisibility(0);
                return;
            }
            if (i == profile.getAvatarIndex()) {
                Drawable background2 = holder.getBorder().getBackground();
                gradientDrawable = background2 instanceof GradientDrawable ? (GradientDrawable) background2 : null;
                if (gradientDrawable != null) {
                    gradientDrawable.setStroke((int) (2 * f), -1);
                    return;
                }
                return;
            }
            holder.getBorder().setVisibility(8);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void onBindViewHolder$lambda$5(UserProfile profile, int i, ProfileSelectorActivity this$0, ImageView imageView, int[] avatars, AnonymousClass2 this$1, View view) {
            Intrinsics.checkNotNullParameter(profile, "$profile");
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            Intrinsics.checkNotNullParameter(avatars, "$avatars");
            Intrinsics.checkNotNullParameter(this$1, "this$1");
            profile.setAvatarIndex(i);
            ProfileManager profileManager = this$0.profileManager;
            if (profileManager == null) {
                Intrinsics.throwUninitializedPropertyAccessException("profileManager");
                profileManager = null;
            }
            profileManager.saveProfile(profile);
            imageView.setImageResource(avatars[i]);
            this$1.notifyDataSetChanged();
            this$0.loadProfiles();
            Toast.makeText(this$0, "Avatar atualizado!", 0).show();
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public int getItemCount() {
            return this.$avatars.length;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void showProfileOptions$lambda$20(final ProfileSelectorActivity this$0, final UserProfile profile, final AlertDialog alertDialog, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(profile, "$profile");
        new AlertDialog.Builder(this$0, android.R.style.Theme_DeviceDefault_Dialog_Alert).setTitle("Excluir Perfil").setMessage("Tem certeza que deseja excluir o perfil \"" + profile.getName() + "\"?").setPositiveButton("Excluir", new DialogInterface.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.profile.ProfileSelectorActivity$$ExternalSyntheticLambda6
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                ProfileSelectorActivity.showProfileOptions$lambda$20$lambda$19(this$0, profile, alertDialog, dialogInterface, i);
            }
        }).setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void showProfileOptions$lambda$20$lambda$19(ProfileSelectorActivity this$0, UserProfile profile, AlertDialog alertDialog, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(profile, "$profile");
        ProfileManager profileManager = this$0.profileManager;
        ProfileManager profileManager2 = null;
        if (profileManager == null) {
            Intrinsics.throwUninitializedPropertyAccessException("profileManager");
            profileManager = null;
        }
        profileManager.deleteProfile(profile.getId());
        alertDialog.dismiss();
        ProfileManager profileManager3 = this$0.profileManager;
        if (profileManager3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("profileManager");
        } else {
            profileManager2 = profileManager3;
        }
        if (profileManager2.getProfileCount() == 0) {
            this$0.startActivity(new Intent(this$0, (Class<?>) LoginActivity.class));
            this$0.finish();
        } else {
            this$0.loadProfiles();
        }
        Toast.makeText(this$0, "Perfil excluído", 0).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: compiled from: ProfileSelectorActivity.kt */
        static final class AvatarViewHolder extends RecyclerView.ViewHolder {
        private final View border;
        private final ImageView imageView;

        public final ImageView getImageView() {
            return this.imageView;
        }

        public final View getBorder() {
            return this.border;
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public AvatarViewHolder(View itemView, ImageView imageView, View border) {
            super(itemView);
            Intrinsics.checkNotNullParameter(itemView, "itemView");
            Intrinsics.checkNotNullParameter(imageView, "imageView");
            Intrinsics.checkNotNullParameter(border, "border");
            this.imageView = imageView;
            this.border = border;
        }
    }

    @Override // androidx.activity.ComponentActivity, android.app.Activity
    public void onBackPressed() {
        if (this.isFromHome) {
            finish();
            return;
        }
        ProfileManager profileManager = this.profileManager;
        if (profileManager == null) {
            Intrinsics.throwUninitializedPropertyAccessException("profileManager");
            profileManager = null;
        }
        if (profileManager.getActiveProfile() != null) {
            finish();
        }
    }
}

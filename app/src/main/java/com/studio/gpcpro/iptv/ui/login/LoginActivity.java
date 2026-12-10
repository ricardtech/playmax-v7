package com.studio.gpcpro.iptv.ui.login;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.LifecycleOwnerKt;
import androidx.media3.extractor.ts.PsExtractor;
import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestBuilder;
import com.studio.gpcpro.R;
import com.studio.gpcpro.databinding.ActivityLoginBinding;
import com.studio.gpcpro.iptv.api.ApiClient;
import com.studio.gpcpro.iptv.api.StudioLib;
import com.studio.gpcpro.iptv.data.CachedDnsServer;
import com.studio.gpcpro.iptv.data.DnsServer;
import com.studio.gpcpro.iptv.data.GerenciaAppRepository;
import com.studio.gpcpro.iptv.data.LicenseStatus;
import com.studio.gpcpro.iptv.data.ProfileManager;
import com.studio.gpcpro.iptv.data.SessionManager;
import com.studio.gpcpro.iptv.ui.BaseActivity;
import com.studio.gpcpro.iptv.ui.splash.SplashActivity;
import com.studio.gpcpro.iptv.utils.HeartbeatManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import kotlin.Metadata;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.Boxing;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CoroutineDispatcher;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Dispatchers;

/* JADX INFO: compiled from: LoginActivity.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class LoginActivity extends BaseActivity {
    public static final String EXTRA_ADD_PROFILE = "add_profile";
    public static final String EXTRA_AVATAR_INDEX = "avatar_index";
    public int avatarIndex;
    public ActivityLoginBinding binding;
    public GerenciaAppRepository gerenciaRepo;
    public boolean isAddingProfile;
    public String loginDeviceIdShort;
    public String loginMac;
    public ProfileManager profileManager;
    public SessionManager sessionManager;
    public List<DnsServer> cachedDnsServers = CollectionsKt.emptyList();
    public String lastDnsCacheSignature = "";

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.login.LoginActivity$getDnsServersWithCache$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: LoginActivity.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.login.LoginActivity", f = "LoginActivity.kt", i = {0, 0}, l = {PsExtractor.AUDIO_STREAM}, m = "getDnsServersWithCache", n = {"this", "signature"}, s = {"L$0", "L$1"})
    final class C00881 extends ContinuationImpl {
        Object L$0;
        Object L$1;
        int label;
        /* synthetic */ Object result;

        C00881(Continuation<? super C00881> continuation) {
            super((Continuation) continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Integer.MIN_VALUE;
            return LoginActivity.this.getDnsServersWithCache(false, null, null, null, null, this);
        }
    }

    public final void loadSupportQr() {
        ImageView imageView = (ImageView) findViewById(R.id.ivSupportQr);
        if (imageView != null) {
            String gerencia_base_url = ApiClient.INSTANCE.getGERENCIA_BASE_URL();
            StringBuilder sb = new StringBuilder();
            sb.append(gerencia_base_url);
            sb.append("api/support_qr.php?device_id=");
            String str = this.loginDeviceIdShort;
            if (str == null) {
                str = "";
            }
            sb.append(str);
            Glide.with((FragmentActivity) this).load(sb.toString()).into(imageView);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreate$lambda$2(LoginActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.verifyMacAccess();
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityLoginBinding activityLoginBindingInflate = ActivityLoginBinding.inflate(getLayoutInflater());
        Intrinsics.checkNotNullExpressionValue(activityLoginBindingInflate, "inflate(...)");
        this.binding = activityLoginBindingInflate;
        ActivityLoginBinding activityLoginBinding = null;
        if (activityLoginBindingInflate == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLoginBindingInflate = null;
        }
        setContentView(activityLoginBindingInflate.getRoot());
        LoginActivity loginActivity = this;
        this.sessionManager = new SessionManager(loginActivity);
        this.gerenciaRepo = new GerenciaAppRepository(loginActivity);
        this.profileManager = new ProfileManager(loginActivity);
        GerenciaAppRepository gerenciaAppRepository = this.gerenciaRepo;
        if (gerenciaAppRepository == null) {
            Intrinsics.throwUninitializedPropertyAccessException("gerenciaRepo");
            gerenciaAppRepository = null;
        }
        String upperCase = gerenciaAppRepository.getCurrentMac().toUpperCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(upperCase, "toUpperCase(...)");
        this.loginMac = upperCase;
        GerenciaAppRepository gerenciaAppRepository2 = this.gerenciaRepo;
        if (gerenciaAppRepository2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("gerenciaRepo");
            gerenciaAppRepository2 = null;
        }
        this.loginDeviceIdShort = gerenciaAppRepository2.getMacHeaderDeviceId();
        StudioLib.INSTANCE.checkIntegrity();
        this.isAddingProfile = getIntent().getBooleanExtra(EXTRA_ADD_PROFILE, false);
        this.avatarIndex = getIntent().getIntExtra(EXTRA_AVATAR_INDEX, 0);
        loadLogo();
        loadBackground();
        loadSupportQr();
        ActivityLoginBinding activityLoginBinding2 = this.binding;
        if (activityLoginBinding2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLoginBinding2 = null;
        }
        TextView textView = activityLoginBinding2.tvDeviceMac;
        String str = this.loginMac;
        if (str == null) {
            Intrinsics.throwUninitializedPropertyAccessException("loginMac");
            str = null;
        }
        textView.setText(str);
        HeartbeatManager.start(this);
        ActivityLoginBinding activityLoginBinding3 = this.binding;
        if (activityLoginBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLoginBinding3 = null;
        }
        activityLoginBinding3.btnMacCheck.requestFocus();
        ActivityLoginBinding activityLoginBinding4 = this.binding;
        if (activityLoginBinding4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLoginBinding4 = null;
        }
        activityLoginBinding4.btnLogin.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.login.LoginActivity$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                LoginActivity.onCreate$lambda$0(LoginActivity.this, view);
            }
        });
        ActivityLoginBinding activityLoginBinding5 = this.binding;
        if (activityLoginBinding5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLoginBinding5 = null;
        }
        activityLoginBinding5.btnCopyMac.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.login.LoginActivity$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                LoginActivity.onCreate$lambda$1(LoginActivity.this, view);
            }
        });
        ActivityLoginBinding activityLoginBinding6 = this.binding;
        if (activityLoginBinding6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            activityLoginBinding = activityLoginBinding6;
        }
        activityLoginBinding.btnMacCheck.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.login.LoginActivity$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                LoginActivity.onCreate$lambda$2(LoginActivity.this, view);
            }
        });
        if (getIntent().getBooleanExtra("auto_login", false)) {
            String stringExtra = getIntent().getStringExtra("auto_login_username");
            String stringExtra2 = getIntent().getStringExtra("auto_login_password");
            String stringExtra3 = getIntent().getStringExtra("auto_login_reseller");
            if (stringExtra == null) {
                stringExtra = "";
            }
            if (stringExtra2 == null) {
                stringExtra2 = "";
            }
            if (stringExtra3 == null) {
                stringExtra3 = "11";
            }
            if (stringExtra.length() > 0 && stringExtra2.length() > 0) {
                ActivityLoginBinding activityLoginBinding7 = this.binding;
                if (activityLoginBinding7 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    activityLoginBinding7 = null;
                }
                activityLoginBinding7.etResellerCode.setText(stringExtra3);
                ActivityLoginBinding activityLoginBinding8 = this.binding;
                if (activityLoginBinding8 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    activityLoginBinding8 = null;
                }
                activityLoginBinding8.etUsername.setText(stringExtra);
                ActivityLoginBinding activityLoginBinding9 = this.binding;
                if (activityLoginBinding9 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    activityLoginBinding9 = null;
                }
                activityLoginBinding9.etPassword.setText(stringExtra2);
                Toast.makeText(this, "Teste gerado. Conectando nas DNS do painel...", 1).show();
                attemptLogin();
            }
        }
        verifyMacAccess();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreate$lambda$0(LoginActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.attemptLogin();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreate$lambda$1(LoginActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.copyMacToClipboard();
    }

    public final void copyMacToClipboard() {
        ActivityLoginBinding activityLoginBinding = this.binding;
        if (activityLoginBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLoginBinding = null;
        }
        String string = StringsKt.trim((CharSequence) activityLoginBinding.tvDeviceMac.getText().toString()).toString();
        if (StringsKt.isBlank(string)) {
            return;
        }
        ClipboardManager clipboardManager = (ClipboardManager) getSystemService(ClipboardManager.class);
        if (clipboardManager != null) {
            clipboardManager.setPrimaryClip(ClipData.newPlainText("MAC", string));
        }
        Toast.makeText(this, getString(R.string.login_mac_copied), 0).show();
    }

    public final void verifyMacAccess() {
        String str = this.loginDeviceIdShort;
        if (str == null) {
            Intrinsics.throwUninitializedPropertyAccessException("loginDeviceIdShort");
            str = null;
        }
        setLoading(true);
        ActivityLoginBinding activityLoginBinding = this.binding;
        if (activityLoginBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLoginBinding = null;
        }
        activityLoginBinding.tvLoginStatus.setText(getString(R.string.login_connecting));
        ActivityLoginBinding activityLoginBinding2 = this.binding;
        if (activityLoginBinding2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLoginBinding2 = null;
        }
        activityLoginBinding2.tvLoginStatus.setTextColor(getColor(R.color.text_secondary));
        ActivityLoginBinding activityLoginBinding3 = this.binding;
        if (activityLoginBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLoginBinding3 = null;
        }
        activityLoginBinding3.tvLoginStatus.setVisibility(0);
        BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), kotlin.coroutines.EmptyCoroutineContext.INSTANCE, kotlinx.coroutines.CoroutineStart.DEFAULT, new C00911(str, null));
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.login.LoginActivity$verifyMacAccess$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: LoginActivity.kt */
        @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.login.LoginActivity$verifyMacAccess$1", f = "LoginActivity.kt", i = {}, l = {94}, m = "invokeSuspend", n = {}, s = {})
    final class C00911 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        final /* synthetic */ String $deviceIdShort;
        int label;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        C00911(String str, Continuation<? super C00911> continuation) {
            super(2, (Continuation) continuation);
            this.$deviceIdShort = str;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation) LoginActivity.this.new C00911(this.$deviceIdShort, (Continuation) continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((C00911) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            String string;
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            ActivityLoginBinding activityLoginBinding = null;
            try {
                if (i == 0) {
                    ResultKt.throwOnFailure(obj);
                    this.label = 1;
                    obj = BuildersKt.withContext(Dispatchers.getIO(), new LoginActivity$verifyMacAccess$1$license$1(LoginActivity.this, this.$deviceIdShort, null), this);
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
                if (licenseStatus.isActive()) {
                    ActivityLoginBinding activityLoginBinding2 = LoginActivity.this.binding;
                    if (activityLoginBinding2 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        activityLoginBinding2 = null;
                    }
                    activityLoginBinding2.tvLoginStatus.setText(LoginActivity.this.getString(R.string.login_mac_released));
                    ActivityLoginBinding activityLoginBinding3 = LoginActivity.this.binding;
                    if (activityLoginBinding3 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                    } else {
                        activityLoginBinding = activityLoginBinding3;
                    }
                    activityLoginBinding.tvLoginStatus.setTextColor(LoginActivity.this.getColor(R.color.text_secondary));
                    LoginActivity.this.startActivity(new Intent(LoginActivity.this, (Class<?>) SplashActivity.class));
                    LoginActivity.this.finish();
                } else {
                    if (!licenseStatus.getMacRegistered()) {
                        string = LoginActivity.this.getString(R.string.login_mac_not_released);
                    } else if (!licenseStatus.isPaid()) {
                        string = LoginActivity.this.getString(R.string.login_error_license_inactive);
                    } else if (licenseStatus.isExpired()) {
                        String expireDate = licenseStatus.getExpireDate();
                        String str = expireDate;
                        if (str == null || StringsKt.isBlank(str)) {
                            string = LoginActivity.this.getString(R.string.login_error_license_expired);
                        } else {
                            string = LoginActivity.this.getString(R.string.login_error_license_expired_with_date, new Object[]{expireDate});
                        }
                    } else {
                        string = LoginActivity.this.getString(R.string.login_mac_not_released);
                    }
                    Intrinsics.checkNotNull(string);
                    LoginActivity.this.showError(string);
                }
            } catch (Exception e) {
                android.util.Log.e("LoginActivity", "verifyMacAccess failed", e);
                LoginActivity loginActivity = LoginActivity.this;
                String string2 = loginActivity.getString(R.string.login_error_mac_validation);
                Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
                loginActivity.showError(string2);
            } finally {
                LoginActivity.this.setLoading(false);
            }
            return Unit.INSTANCE;
        }
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.login.LoginActivity$loadLogo$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: LoginActivity.kt */
        @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.login.LoginActivity$loadLogo$1", f = "LoginActivity.kt", i = {}, l = {127}, m = "invokeSuspend", n = {}, s = {})
    final class C00901 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        int label;

        C00901(Continuation<? super C00901> continuation) {
            super(2, (Continuation) continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation) LoginActivity.this.new C00901((Continuation) continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((C00901) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            ActivityLoginBinding activityLoginBinding = null;
            try {
                if (i == 0) {
                    ResultKt.throwOnFailure(obj);
                    String str = LoginActivity.this.loginDeviceIdShort;
                    if (str == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("loginDeviceIdShort");
                        str = null;
                    }
                    this.label = 1;
                    obj = BuildersKt.withContext(Dispatchers.getIO(), new LoginActivity$loadLogo$1$bytes$1(LoginActivity.this, str, null), this);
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
                RequestBuilder<Drawable> requestBuilderLoad = Glide.with((FragmentActivity) LoginActivity.this).load(bArr);
                ActivityLoginBinding activityLoginBinding2 = LoginActivity.this.binding;
                if (activityLoginBinding2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                } else {
                    activityLoginBinding = activityLoginBinding2;
                }
                requestBuilderLoad.into(activityLoginBinding.ivLogo);
                return Unit.INSTANCE;
            } catch (Exception e) {
                Log.e("BGLoad", "Login loadLogo: " + e.getMessage());
            }
            return Unit.INSTANCE;
        }
    }

    public final void loadLogo() {
        BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), kotlin.coroutines.EmptyCoroutineContext.INSTANCE, kotlinx.coroutines.CoroutineStart.DEFAULT, new C00901(null));
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.login.LoginActivity$loadBackground$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: LoginActivity.kt */
        @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.login.LoginActivity$loadBackground$1", f = "LoginActivity.kt", i = {}, l = {143}, m = "invokeSuspend", n = {}, s = {})
    final class C00891 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        int label;

        C00891(Continuation<? super C00891> continuation) {
            super(2, (Continuation) continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation) LoginActivity.this.new C00891((Continuation) continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((C00891) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            ActivityLoginBinding activityLoginBinding = null;
            try {
                if (i == 0) {
                    ResultKt.throwOnFailure(obj);
                    String str = LoginActivity.this.loginDeviceIdShort;
                    if (str == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("loginDeviceIdShort");
                        str = null;
                    }
                    this.label = 1;
                    obj = BuildersKt.withContext(Dispatchers.getIO(), new LoginActivity$loadBackground$1$bytes$1(LoginActivity.this, str, null), this);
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
                RequestBuilder requestBuilderCenterCrop = Glide.with((FragmentActivity) LoginActivity.this).load(bArr).centerCrop();
                ActivityLoginBinding activityLoginBinding2 = LoginActivity.this.binding;
                if (activityLoginBinding2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                } else {
                    activityLoginBinding = activityLoginBinding2;
                }
                requestBuilderCenterCrop.into(activityLoginBinding.ivBackground);
                return Unit.INSTANCE;
            } catch (Exception e) {
                Log.e("BGLoad", "Login loadBackground: " + e.getMessage());
            }
            return Unit.INSTANCE;
        }
    }

    public final void loadBackground() {
        BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), kotlin.coroutines.EmptyCoroutineContext.INSTANCE, kotlinx.coroutines.CoroutineStart.DEFAULT, new C00891(null));
    }

    private final String buildDnsCacheSignature(String deviceIdShort, String resellerCode, String username, String password) {
        String lowerCase = android.text.TextUtils.join("|", java.util.Arrays.asList(deviceIdShort, resellerCode, username, password)).toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        return lowerCase;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:7:0x0018  */
    public final Object getDnsServersWithCache(boolean z, String str, String str2, String str3, String str4, Continuation<? super List<DnsServer>> continuation) {
        C00881 c00881;
        LoginActivity loginActivity;
        String str5;
        SessionManager sessionManager;
        if (continuation instanceof C00881) {
            c00881 = (C00881) continuation;
            if ((c00881.label & Integer.MIN_VALUE) != 0) {
                c00881.label -= Integer.MIN_VALUE;
            } else {
                c00881 = new C00881((Continuation) continuation);
            }
        } else {
            c00881 = new C00881((Continuation) continuation);
        }
        C00881 c00882 = c00881;
        Object objWithContext = c00882.result;
        Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i = c00882.label;
        if (i == 0) {
            ResultKt.throwOnFailure(objWithContext);
            String strBuildDnsCacheSignature = buildDnsCacheSignature(str, str2, str3, str4);
            if (!z && Intrinsics.areEqual(strBuildDnsCacheSignature, this.lastDnsCacheSignature) && (!this.cachedDnsServers.isEmpty())) {
                Log.d("LoginFlow", "Usando DNS em cache de memoria: " + this.cachedDnsServers.size());
                return this.cachedDnsServers;
            }
            if (!z) {
                SessionManager sessionManager2 = this.sessionManager;
                if (sessionManager2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
                    sessionManager2 = null;
                }
                List<CachedDnsServer> dnsCache = sessionManager2.getDnsCache(strBuildDnsCacheSignature);
                if (!dnsCache.isEmpty()) {
                    List<CachedDnsServer> list = dnsCache;
                    ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
                    for (CachedDnsServer cachedDnsServer : list) {
                        arrayList.add(new DnsServer(cachedDnsServer.getId(), cachedDnsServer.getDns(), cachedDnsServer.getName()));
                    }
                    ArrayList arrayList2 = arrayList;
                    this.cachedDnsServers = arrayList2;
                    this.lastDnsCacheSignature = strBuildDnsCacheSignature;
                    Log.d("LoginFlow", "Usando DNS em cache persistido: " + arrayList2.size());
                    return arrayList2;
                }
            }
            CoroutineDispatcher io = Dispatchers.getIO();
            LoginActivity$getDnsServersWithCache$fetched$1 loginActivity$getDnsServersWithCache$fetched$1 = new LoginActivity$getDnsServersWithCache$fetched$1(this, str, str2, str3, str4, null);
            c00882.L$0 = this;
            c00882.L$1 = strBuildDnsCacheSignature;
            c00882.label = 1;
            objWithContext = BuildersKt.withContext(io, loginActivity$getDnsServersWithCache$fetched$1, c00882);
            if (objWithContext == coroutine_suspended) {
                return coroutine_suspended;
            }
            loginActivity = this;
            str5 = strBuildDnsCacheSignature;
        } else {
            if (i != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            str5 = (String) c00882.L$1;
            loginActivity = (LoginActivity) c00882.L$0;
            ResultKt.throwOnFailure(objWithContext);
        }
        List<DnsServer> list2 = (List) objWithContext;
        if (!list2.isEmpty()) {
            List<DnsServer> list3 = list2;
            ArrayList arrayList3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(list3, 10));
            for (DnsServer dnsServer : list3) {
                arrayList3.add(new CachedDnsServer(dnsServer.getId(), dnsServer.getDns(), dnsServer.getName()));
            }
            ArrayList arrayList4 = arrayList3;
            SessionManager sessionManager3 = loginActivity.sessionManager;
            if (sessionManager3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
                sessionManager = null;
            } else {
                sessionManager = sessionManager3;
            }
            sessionManager.saveDnsCache(str5, arrayList4);
        }
        Log.d("LoginFlow", "DNS retornados pela API: " + list2.size());
        loginActivity.cachedDnsServers = list2;
        loginActivity.lastDnsCacheSignature = str5;
        return list2;
    }

    public final void attemptLogin() {
        String str;
        ActivityLoginBinding activityLoginBinding = this.binding;
        ActivityLoginBinding activityLoginBinding2 = null;
        if (activityLoginBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLoginBinding = null;
        }
        String string = StringsKt.trim((CharSequence) activityLoginBinding.etResellerCode.getText().toString()).toString();
        ActivityLoginBinding activityLoginBinding3 = this.binding;
        if (activityLoginBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLoginBinding3 = null;
        }
        String string2 = StringsKt.trim((CharSequence) activityLoginBinding3.etUsername.getText().toString()).toString();
        ActivityLoginBinding activityLoginBinding4 = this.binding;
        if (activityLoginBinding4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLoginBinding4 = null;
        }
        String string3 = StringsKt.trim((CharSequence) activityLoginBinding4.etPassword.getText().toString()).toString();
        Log.d("LoginFlow", "Clique em entrar: revendaLen=" + string.length() + ", userLen=" + string2.length() + ", passLen=" + string3.length());
        if (string.length() == 0 || string2.length() == 0 || string3.length() == 0) {
            Toast.makeText(this, R.string.login_error_empty, 0).show();
            Log.w("LoginFlow", "Campos obrigatorios vazios");
            return;
        }
        String str2 = this.loginDeviceIdShort;
        if (str2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("loginDeviceIdShort");
            str = null;
        } else {
            str = str2;
        }
        ActivityLoginBinding activityLoginBinding5 = this.binding;
        if (activityLoginBinding5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLoginBinding5 = null;
        }
        String upperCase = StringsKt.trim((CharSequence) activityLoginBinding5.tvDeviceMac.getText().toString()).toString().toUpperCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(upperCase, "toUpperCase(...)");
        String str3 = this.loginMac;
        if (str3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("loginMac");
            str3 = null;
        }
        Log.d("LoginFlow", "MAC exibido=" + upperCase + " MAC usado=" + str3 + " deviceIdShort=" + str);
        setLoading(true);
        ActivityLoginBinding activityLoginBinding6 = this.binding;
        if (activityLoginBinding6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLoginBinding6 = null;
        }
        activityLoginBinding6.tvLoginStatus.setText(getString(R.string.login_connecting));
        ActivityLoginBinding activityLoginBinding7 = this.binding;
        if (activityLoginBinding7 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLoginBinding7 = null;
        }
        activityLoginBinding7.tvLoginStatus.setTextColor(getColor(R.color.text_secondary));
        ActivityLoginBinding activityLoginBinding8 = this.binding;
        if (activityLoginBinding8 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            activityLoginBinding2 = activityLoginBinding8;
        }
        activityLoginBinding2.tvLoginStatus.setVisibility(0);
        BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), kotlin.coroutines.EmptyCoroutineContext.INSTANCE, kotlinx.coroutines.CoroutineStart.DEFAULT, new AnonymousClass1(str, string, string2, string3, null));
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.login.LoginActivity$attemptLogin$1, reason: invalid class name */
    /* JADX INFO: compiled from: LoginActivity.kt */
        @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.login.LoginActivity$attemptLogin$1", f = "LoginActivity.kt", i = {2, 2, 2, 2, 3, 3}, l = {PsExtractor.VIDEO_STREAM_MASK, 266, 294, 324}, m = "invokeSuspend", n = {"authenticatedAuthResponse", "authenticatedDnsServer", "dnsServer", "serverUrl", "authResponse", "dnsServer"}, s = {"L$0", "L$1", "L$3", "L$4", "L$0", "L$1"})
    final class AnonymousClass1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        final /* synthetic */ String $deviceIdShort;
        final /* synthetic */ String $password;
        final /* synthetic */ String $resellerCode;
        final /* synthetic */ String $username;
        Object L$0;
        Object L$1;
        Object L$2;
        Object L$3;
        Object L$4;
        int label;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        AnonymousClass1(String str, String str2, String str3, String str4, Continuation<? super AnonymousClass1> continuation) {
            super(2, (Continuation) continuation);
            this.$deviceIdShort = str;
            this.$resellerCode = str2;
            this.$username = str3;
            this.$password = str4;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation) LoginActivity.this.new AnonymousClass1(this.$deviceIdShort, this.$resellerCode, this.$username, this.$password, (Continuation) continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((AnonymousClass1) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        /* JADX WARN: Code duplicated, block: B:136:0x0192 A[SYNTHETIC] */
        /* JADX WARN: Code duplicated, block: B:138:? A[LOOP:0: B:65:0x0179->B:138:?, LOOP_END, SYNTHETIC] */
        /* JADX WARN: Code duplicated, block: B:67:0x017f A[Catch: Exception -> 0x005a, TryCatch #1 {Exception -> 0x005a, blocks: (B:9:0x0027, B:101:0x02cb, B:104:0x02d5, B:106:0x02dd, B:108:0x0300, B:109:0x0304, B:111:0x0311, B:112:0x0315, B:115:0x0361, B:116:0x0365, B:118:0x0370, B:120:0x0375, B:122:0x039c, B:123:0x03a8, B:95:0x0272, B:97:0x027a, B:98:0x027e, B:124:0x03c9, B:65:0x0179, B:67:0x017f, B:69:0x0192, B:71:0x019a, B:72:0x019e, B:89:0x0244, B:18:0x0053, B:56:0x011c, B:58:0x0124, B:60:0x013a, B:61:0x0141, B:63:0x0147, B:64:0x0172, B:35:0x00a3, B:37:0x00a9, B:39:0x00af, B:41:0x00b8, B:44:0x00bf, B:46:0x00e1, B:45:0x00d3, B:48:0x00e4, B:50:0x00ea, B:53:0x0100, B:52:0x00fb, B:126:0x03df, B:27:0x0069, B:29:0x0071, B:30:0x0075, B:14:0x0049, B:76:0x01f9, B:78:0x0201, B:82:0x0211, B:85:0x0219, B:87:0x021f, B:73:0x01d2, B:22:0x005d, B:34:0x00a1, B:31:0x0084), top: B:133:0x0015, inners: #0, #2 }] */
        /* JADX WARN: Code duplicated, block: B:71:0x019a A[Catch: Exception -> 0x005a, TryCatch #1 {Exception -> 0x005a, blocks: (B:9:0x0027, B:101:0x02cb, B:104:0x02d5, B:106:0x02dd, B:108:0x0300, B:109:0x0304, B:111:0x0311, B:112:0x0315, B:115:0x0361, B:116:0x0365, B:118:0x0370, B:120:0x0375, B:122:0x039c, B:123:0x03a8, B:95:0x0272, B:97:0x027a, B:98:0x027e, B:124:0x03c9, B:65:0x0179, B:67:0x017f, B:69:0x0192, B:71:0x019a, B:72:0x019e, B:89:0x0244, B:18:0x0053, B:56:0x011c, B:58:0x0124, B:60:0x013a, B:61:0x0141, B:63:0x0147, B:64:0x0172, B:35:0x00a3, B:37:0x00a9, B:39:0x00af, B:41:0x00b8, B:44:0x00bf, B:46:0x00e1, B:45:0x00d3, B:48:0x00e4, B:50:0x00ea, B:53:0x0100, B:52:0x00fb, B:126:0x03df, B:27:0x0069, B:29:0x0071, B:30:0x0075, B:14:0x0049, B:76:0x01f9, B:78:0x0201, B:82:0x0211, B:85:0x0219, B:87:0x021f, B:73:0x01d2, B:22:0x005d, B:34:0x00a1, B:31:0x0084), top: B:133:0x0015, inners: #0, #2 }] */
        /* JADX WARN: Code duplicated, block: B:75:0x01f8 A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:78:0x0201 A[Catch: Exception -> 0x0050, TryCatch #0 {Exception -> 0x0050, blocks: (B:14:0x0049, B:76:0x01f9, B:78:0x0201, B:82:0x0211, B:85:0x0219, B:87:0x021f, B:73:0x01d2), top: B:131:0x0049, outer: #1 }] */
        /* JADX WARN: Code duplicated, block: B:82:0x0211 A[Catch: Exception -> 0x0050, TryCatch #0 {Exception -> 0x0050, blocks: (B:14:0x0049, B:76:0x01f9, B:78:0x0201, B:82:0x0211, B:85:0x0219, B:87:0x021f, B:73:0x01d2), top: B:131:0x0049, outer: #1 }] */
        /* JADX WARN: Code duplicated, block: B:83:0x0216  */
        /* JADX WARN: Code duplicated, block: B:85:0x0219 A[Catch: Exception -> 0x0050, TryCatch #0 {Exception -> 0x0050, blocks: (B:14:0x0049, B:76:0x01f9, B:78:0x0201, B:82:0x0211, B:85:0x0219, B:87:0x021f, B:73:0x01d2), top: B:131:0x0049, outer: #1 }] */
        /* JADX WARN: Code duplicated, block: B:86:0x021e  */
        /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:74:0x01f6 -> B:76:0x01f9). Please report as a decompilation issue!!! */
        /*  JADX ERROR: JadxOverflowException in pass: RegionMakerVisitor
            jadx.core.utils.exceptions.JadxOverflowException: Regions stack size limit reached
            	at jadx.core.utils.ErrorsCounter.addError(ErrorsCounter.java:59)
            	at jadx.core.utils.ErrorsCounter.error(ErrorsCounter.java:31)
            	at jadx.core.dex.attributes.nodes.NotificationAttrNode.addError(NotificationAttrNode.java:19)
            */
        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final java.lang.Object invokeSuspend(java.lang.Object r31) {
            /*
                Method dump skipped, instruction units count: 1067
                To view this dump add '--comments-level debug' option
            */
            throw new UnsupportedOperationException("Method not decompiled: com.studio.gpcpro.iptv.ui.login.LoginActivity.AnonymousClass1.invokeSuspend(java.lang.Object):java.lang.Object");
        }

        /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.login.LoginActivity$attemptLogin$1$2, reason: invalid class name */
        /* JADX INFO: compiled from: LoginActivity.kt */
                @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.login.LoginActivity$attemptLogin$1$2", f = "LoginActivity.kt", i = {}, l = {326}, m = "invokeSuspend", n = {}, s = {})
        final class AnonymousClass2 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Object>, Object> {
            final /* synthetic */ String $deviceIdShort;
            final /* synthetic */ DnsServer $dnsServer;
            final /* synthetic */ String $password;
            final /* synthetic */ String $resellerCode;
            final /* synthetic */ String $username;
            int label;
            final /* synthetic */ LoginActivity this$0;

            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            AnonymousClass2(LoginActivity loginActivity, String str, String str2, String str3, String str4, DnsServer dnsServer, Continuation<? super AnonymousClass2> continuation) {
                super(2, (Continuation) continuation);
                this.this$0 = loginActivity;
                this.$deviceIdShort = str;
                this.$resellerCode = str2;
                this.$username = str3;
                this.$password = str4;
                this.$dnsServer = dnsServer;
            }

            @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
            public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
                return (Continuation) new AnonymousClass2(LoginActivity.this, this.$deviceIdShort, this.$resellerCode, this.$username, this.$password, this.$dnsServer, (Continuation) continuation);
            }

            @Override // kotlin.jvm.functions.Function2
            public /* bridge */ /* synthetic */ Object invoke(CoroutineScope coroutineScope, Continuation<? super Object> continuation) {
                return invoke2(coroutineScope, (Continuation<Object>) continuation);
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final Object invoke2(CoroutineScope coroutineScope, Continuation<Object> continuation) {
                return ((AnonymousClass2) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
            public final Object invokeSuspend(Object obj) {
                Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                int i = this.label;
                try {
                    if (i == 0) {
                        ResultKt.throwOnFailure(obj);
                        GerenciaAppRepository gerenciaAppRepository = LoginActivity.this.gerenciaRepo;
                        if (gerenciaAppRepository == null) {
                            Intrinsics.throwUninitializedPropertyAccessException("gerenciaRepo");
                            gerenciaAppRepository = null;
                        }
                        this.label = 1;
                        if (gerenciaAppRepository.registerDevice(this.$deviceIdShort, this.$resellerCode, this.$username, this.$password, this.$dnsServer.getId(), this) == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                    } else {
                        if (i != 1) {
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                        }
                        ResultKt.throwOnFailure(obj);
                    }
                    return Unit.INSTANCE;
                } catch (Exception e) {
                    return Boxing.boxInt(Log.w("LoginFlow", "Falha ao registrar dispositivo: " + e.getMessage()));
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void showError(String message) {
        setLoading(false);
        ActivityLoginBinding activityLoginBinding = this.binding;
        ActivityLoginBinding activityLoginBinding2 = null;
        if (activityLoginBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLoginBinding = null;
        }
        activityLoginBinding.tvLoginStatus.setText(message);
        ActivityLoginBinding activityLoginBinding3 = this.binding;
        if (activityLoginBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLoginBinding3 = null;
        }
        activityLoginBinding3.tvLoginStatus.setTextColor(getColor(R.color.accent_red));
        ActivityLoginBinding activityLoginBinding4 = this.binding;
        if (activityLoginBinding4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            activityLoginBinding2 = activityLoginBinding4;
        }
        activityLoginBinding2.tvLoginStatus.setVisibility(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void setLoading(boolean loading) {
        ActivityLoginBinding activityLoginBinding = this.binding;
        ActivityLoginBinding activityLoginBinding2 = null;
        if (activityLoginBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLoginBinding = null;
        }
        activityLoginBinding.progressLogin.setVisibility(loading ? 0 : 8);
        ActivityLoginBinding activityLoginBinding3 = this.binding;
        if (activityLoginBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLoginBinding3 = null;
        }
        activityLoginBinding3.btnLogin.setEnabled(!loading);
        ActivityLoginBinding activityLoginBinding4 = this.binding;
        if (activityLoginBinding4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLoginBinding4 = null;
        }
        activityLoginBinding4.btnLogin.setAlpha(loading ? 0.5f : 1.0f);
        ActivityLoginBinding activityLoginBinding5 = this.binding;
        if (activityLoginBinding5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLoginBinding5 = null;
        }
        activityLoginBinding5.btnCopyMac.setEnabled(!loading);
        ActivityLoginBinding activityLoginBinding6 = this.binding;
        if (activityLoginBinding6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLoginBinding6 = null;
        }
        activityLoginBinding6.btnMacCheck.setEnabled(!loading);
        ActivityLoginBinding activityLoginBinding7 = this.binding;
        if (activityLoginBinding7 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLoginBinding7 = null;
        }
        activityLoginBinding7.btnCopyMac.setAlpha(loading ? 0.5f : 1.0f);
        ActivityLoginBinding activityLoginBinding8 = this.binding;
        if (activityLoginBinding8 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLoginBinding8 = null;
        }
        activityLoginBinding8.btnMacCheck.setAlpha(loading ? 0.5f : 1.0f);
        ActivityLoginBinding activityLoginBinding9 = this.binding;
        if (activityLoginBinding9 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLoginBinding9 = null;
        }
        activityLoginBinding9.etResellerCode.setEnabled(!loading);
        ActivityLoginBinding activityLoginBinding10 = this.binding;
        if (activityLoginBinding10 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLoginBinding10 = null;
        }
        activityLoginBinding10.etUsername.setEnabled(!loading);
        ActivityLoginBinding activityLoginBinding11 = this.binding;
        if (activityLoginBinding11 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            activityLoginBinding2 = activityLoginBinding11;
        }
        activityLoginBinding2.etPassword.setEnabled(!loading);
    }
}

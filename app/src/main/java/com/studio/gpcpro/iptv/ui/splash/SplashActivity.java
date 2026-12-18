package com.studio.gpcpro.iptv.ui.splash;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.animation.AlphaAnimation;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.lifecycle.LifecycleOwnerKt;
import androidx.media3.common.C;
import androidx.media3.exoplayer.ExoPlayer;
import com.bumptech.glide.load.Key;
import com.google.gson.Gson;
import com.studio.gpcpro.R;
import com.studio.gpcpro.iptv.api.StudioLib;
import com.studio.gpcpro.iptv.data.GerenciaAppRepository;
import com.studio.gpcpro.iptv.data.GuimPlaylistUrl;
import com.studio.gpcpro.iptv.data.IptvRepository;
import com.studio.gpcpro.iptv.data.LicenseStatus;
import com.studio.gpcpro.iptv.data.ProfileManager;
import com.studio.gpcpro.iptv.data.RemoteLanguageCache;
import com.studio.gpcpro.iptv.data.SessionManager;
import com.studio.gpcpro.iptv.model.UserProfile;
import com.studio.gpcpro.iptv.model.XtreamAuthResponse;
import com.studio.gpcpro.iptv.model.XtreamUserInfo;
import com.studio.gpcpro.iptv.ui.BaseActivity;
import com.studio.gpcpro.iptv.ui.home.HomeActivity;
import com.studio.gpcpro.iptv.ui.login.LoginActivity;
import com.studio.gpcpro.iptv.ui.profile.ProfileSelectorActivity;
import com.studio.gpcpro.iptv.util.GuimProfileSync;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URLDecoder;
import java.util.Iterator;
import java.util.List;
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
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CoroutineDispatcher;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Dispatchers;

/* JADX INFO: compiled from: SplashActivity.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class SplashActivity extends BaseActivity {
    public GerenciaAppRepository gerenciaRepo;
    public ImageView ivLogoView;
    public ProgressBar progressBarView;
    public SessionManager sessionManager;
    public TextView syncStatusView;

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.splash.SplashActivity$ensureSessionFromGuim$1, reason: invalid class name */
    /* JADX INFO: compiled from: SplashActivity.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.splash.SplashActivity", f = "SplashActivity.kt", i = {0, 0, 1, 1, 1, 1}, l = {72, 0}, m = "ensureSessionFromGuim", n = {"this", "deviceIdShort", "this", "deviceIdShort", "playlist", "parsed"}, s = {"L$0", "L$1", "L$0", "L$1", "L$2", "L$3"})
    final class AnonymousClass1 extends ContinuationImpl {
        Object L$0;
        Object L$1;
        Object L$2;
        Object L$3;
        int label;
        /* synthetic */ Object result;

        AnonymousClass1(Continuation<? super AnonymousClass1> continuation) {
            super((Continuation) continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Integer.MIN_VALUE;
            return SplashActivity.this.ensureSessionFromGuim(null, this);
        }
    }

    public final void clearSessionAndProfilesForRemovedAccess(String str) {
        clearSessionForInvalidLicense(str);
        new ProfileManager(this).deleteAllProfiles();
        getSharedPreferences("webplayer_profiles", 0).edit().remove("last_access_invalid_message").apply();
        Log.w("GUIM_STARTUP", "Perfis locais limpos porque o acesso foi removido no painel");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final String getDeviceIdShort() {
        GerenciaAppRepository gerenciaAppRepository = this.gerenciaRepo;
        if (gerenciaAppRepository == null) {
            Intrinsics.throwUninitializedPropertyAccessException("gerenciaRepo");
            gerenciaAppRepository = null;
        }
        return gerenciaAppRepository.getCurrentMac();
    }

    public final void loadLogo() {
    }

    public static final /* synthetic */ void access$startSync(SplashActivity splashActivity) {
        splashActivity.startSync();
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        this.ivLogoView = (ImageView) findViewById(R.id.ivLogo);
        this.progressBarView = (ProgressBar) findViewById(R.id.progressBar);
        this.syncStatusView = (TextView) findViewById(R.id.tvSyncStatus);
        SplashActivity splashActivity = this;
        this.sessionManager = new SessionManager(splashActivity);
        this.gerenciaRepo = new GerenciaAppRepository(splashActivity);
        RemoteLanguageCache.prefetch(this);
        StudioLib.INSTANCE.checkIntegrity();
        loadLogo();
        AlphaAnimation alphaAnimation = new AlphaAnimation(0.0f, 1.0f);
        alphaAnimation.setDuration(1000L);
        ImageView imageView = this.ivLogoView;
        if (imageView != null) {
            imageView.startAnimation(alphaAnimation);
        }
        BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), kotlin.coroutines.EmptyCoroutineContext.INSTANCE, kotlinx.coroutines.CoroutineStart.DEFAULT, new C00961(null));
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.splash.SplashActivity$onCreate$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: SplashActivity.kt */
        @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.splash.SplashActivity$onCreate$1", f = "SplashActivity.kt", i = {}, l = {0}, m = "invokeSuspend", n = {}, s = {})
    final class C00961 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        int label;

        C00961(Continuation<? super C00961> continuation) {
            super(2, (Continuation) continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation) SplashActivity.this.new C00961((Continuation) continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((C00961) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            if (i == 0) {
                ResultKt.throwOnFailure(obj);
                Log.i("SPLASH_BOOT", "Iniciando verificacao de sessao/licenca");
                if (SplashActivity.this.getIntent().getBooleanExtra("sync_mode", false)) {
                    Log.i("SPLASH_BOOT", "sync_mode=true -> routeAfterStartupChecks");
                    SplashActivity.this.routeAfterStartupChecks(true);
                    return Unit.INSTANCE;
                }
                this.label = 1;
                obj = SplashActivity.this.ensureSessionFromGuim(null, this);
                if (obj == coroutine_suspended) {
                    return coroutine_suspended;
                }
            } else {
                if (i != 1) {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                ResultKt.throwOnFailure(obj);
            }
            boolean ok = ((Boolean) obj).booleanValue();
            Log.i("SPLASH_BOOT", "ensureSessionFromGuim concluido -> ok=" + ok);
            SplashActivity.this.routeAfterStartupChecks(ok);
            return Unit.INSTANCE;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:31:0x009d  */
    /* JADX WARN: Code duplicated, block: B:34:0x00ce A[Catch: Exception -> 0x0063, TryCatch #2 {Exception -> 0x0063, blocks: (B:20:0x005f, B:29:0x0085, B:32:0x009f, B:34:0x00ce, B:36:0x00d4, B:39:0x00dc, B:45:0x0102, B:40:0x00ec, B:42:0x00f2, B:43:0x00f8, B:47:0x0107, B:49:0x0112, B:51:0x011c, B:53:0x0126, B:55:0x0130), top: B:102:0x005f }] */
    /* JADX WARN: Code duplicated, block: B:36:0x00d4 A[Catch: Exception -> 0x0063, TryCatch #2 {Exception -> 0x0063, blocks: (B:20:0x005f, B:29:0x0085, B:32:0x009f, B:34:0x00ce, B:36:0x00d4, B:39:0x00dc, B:45:0x0102, B:40:0x00ec, B:42:0x00f2, B:43:0x00f8, B:47:0x0107, B:49:0x0112, B:51:0x011c, B:53:0x0126, B:55:0x0130), top: B:102:0x005f }] */
    /* JADX WARN: Code duplicated, block: B:38:0x00da  */
    /* JADX WARN: Code duplicated, block: B:40:0x00ec A[Catch: Exception -> 0x0063, TryCatch #2 {Exception -> 0x0063, blocks: (B:20:0x005f, B:29:0x0085, B:32:0x009f, B:34:0x00ce, B:36:0x00d4, B:39:0x00dc, B:45:0x0102, B:40:0x00ec, B:42:0x00f2, B:43:0x00f8, B:47:0x0107, B:49:0x0112, B:51:0x011c, B:53:0x0126, B:55:0x0130), top: B:102:0x005f }] */
    /* JADX WARN: Code duplicated, block: B:42:0x00f2 A[Catch: Exception -> 0x0063, TryCatch #2 {Exception -> 0x0063, blocks: (B:20:0x005f, B:29:0x0085, B:32:0x009f, B:34:0x00ce, B:36:0x00d4, B:39:0x00dc, B:45:0x0102, B:40:0x00ec, B:42:0x00f2, B:43:0x00f8, B:47:0x0107, B:49:0x0112, B:51:0x011c, B:53:0x0126, B:55:0x0130), top: B:102:0x005f }] */
    /* JADX WARN: Code duplicated, block: B:43:0x00f8 A[Catch: Exception -> 0x0063, TryCatch #2 {Exception -> 0x0063, blocks: (B:20:0x005f, B:29:0x0085, B:32:0x009f, B:34:0x00ce, B:36:0x00d4, B:39:0x00dc, B:45:0x0102, B:40:0x00ec, B:42:0x00f2, B:43:0x00f8, B:47:0x0107, B:49:0x0112, B:51:0x011c, B:53:0x0126, B:55:0x0130), top: B:102:0x005f }] */
    /* JADX WARN: Code duplicated, block: B:47:0x0107 A[Catch: Exception -> 0x0063, TryCatch #2 {Exception -> 0x0063, blocks: (B:20:0x005f, B:29:0x0085, B:32:0x009f, B:34:0x00ce, B:36:0x00d4, B:39:0x00dc, B:45:0x0102, B:40:0x00ec, B:42:0x00f2, B:43:0x00f8, B:47:0x0107, B:49:0x0112, B:51:0x011c, B:53:0x0126, B:55:0x0130), top: B:102:0x005f }] */
    /* JADX WARN: Code duplicated, block: B:49:0x0112 A[Catch: Exception -> 0x0063, TryCatch #2 {Exception -> 0x0063, blocks: (B:20:0x005f, B:29:0x0085, B:32:0x009f, B:34:0x00ce, B:36:0x00d4, B:39:0x00dc, B:45:0x0102, B:40:0x00ec, B:42:0x00f2, B:43:0x00f8, B:47:0x0107, B:49:0x0112, B:51:0x011c, B:53:0x0126, B:55:0x0130), top: B:102:0x005f }] */
    /* JADX WARN: Code duplicated, block: B:51:0x011c A[Catch: Exception -> 0x0063, TryCatch #2 {Exception -> 0x0063, blocks: (B:20:0x005f, B:29:0x0085, B:32:0x009f, B:34:0x00ce, B:36:0x00d4, B:39:0x00dc, B:45:0x0102, B:40:0x00ec, B:42:0x00f2, B:43:0x00f8, B:47:0x0107, B:49:0x0112, B:51:0x011c, B:53:0x0126, B:55:0x0130), top: B:102:0x005f }] */
    /* JADX WARN: Code duplicated, block: B:53:0x0126 A[Catch: Exception -> 0x0063, TryCatch #2 {Exception -> 0x0063, blocks: (B:20:0x005f, B:29:0x0085, B:32:0x009f, B:34:0x00ce, B:36:0x00d4, B:39:0x00dc, B:45:0x0102, B:40:0x00ec, B:42:0x00f2, B:43:0x00f8, B:47:0x0107, B:49:0x0112, B:51:0x011c, B:53:0x0126, B:55:0x0130), top: B:102:0x005f }] */
    /* JADX WARN: Code duplicated, block: B:55:0x0130 A[Catch: Exception -> 0x0063, TRY_LEAVE, TryCatch #2 {Exception -> 0x0063, blocks: (B:20:0x005f, B:29:0x0085, B:32:0x009f, B:34:0x00ce, B:36:0x00d4, B:39:0x00dc, B:45:0x0102, B:40:0x00ec, B:42:0x00f2, B:43:0x00f8, B:47:0x0107, B:49:0x0112, B:51:0x011c, B:53:0x0126, B:55:0x0130), top: B:102:0x005f }] */
    /* JADX WARN: Code duplicated, block: B:57:0x014f A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:58:0x0150  */
    /* JADX WARN: Code duplicated, block: B:7:0x001e  */
    /* JADX WARN: Multi-variable type inference failed */
    public final Object ensureSessionFromGuim(String str, Continuation<? super Boolean> continuation) {
        AnonymousClass1 anonymousClass1;
        SplashActivity splashActivity;
        LicenseStatus licenseStatus;
        String returnedMacAddress;
        GuimPlaylistUrl guimPlaylistUrlSelectStartupPlaylist = null;
        ParsedPlaylistCredentials playlistCredentials;
        Object objWithContext;
        SplashActivity splashActivity2 = null;
        String str2 = null;
        ParsedPlaylistCredentials parsedPlaylistCredentials = null;
        String expireDate;
        SessionManager sessionManager;
        UserProfile userProfile;
        String str3 = str;
        if (continuation instanceof AnonymousClass1) {
            anonymousClass1 = (AnonymousClass1) continuation;
            if ((anonymousClass1.label & Integer.MIN_VALUE) != 0) {
                anonymousClass1.label -= Integer.MIN_VALUE;
            } else {
                anonymousClass1 = new AnonymousClass1((Continuation) continuation);
            }
        } else {
            anonymousClass1 = new AnonymousClass1((Continuation) continuation);
        }
        Object objWithContext2 = anonymousClass1.result;
        Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i = anonymousClass1.label;
        Object obj = null;
        if (i == 0) {
            ResultKt.throwOnFailure(objWithContext2);
            try {
                CoroutineDispatcher io = Dispatchers.getIO();
                SplashActivity$ensureSessionFromGuim$license$1 splashActivity$ensureSessionFromGuim$license$1 = new SplashActivity$ensureSessionFromGuim$license$1(this, str3, null);
                anonymousClass1.L$0 = this;
                anonymousClass1.L$1 = str3;
                anonymousClass1.label = 1;
                objWithContext2 = BuildersKt.withContext(io, splashActivity$ensureSessionFromGuim$license$1, anonymousClass1);
                if (objWithContext2 == coroutine_suspended) {
                    return coroutine_suspended;
                }
                splashActivity = this;
                licenseStatus = (LicenseStatus) objWithContext2;
                boolean zIsGooglePaid = licenseStatus.isGooglePaid();
                boolean macRegistered = licenseStatus.getMacRegistered();
                int size = licenseStatus.getUrls().size();
                returnedMacAddress = licenseStatus.getReturnedMacAddress();
                if (returnedMacAddress == null) {
                    returnedMacAddress = "";
                }
                Log.i("SPLASH_BOOT", "paid=" + zIsGooglePaid + " mac_registered=" + macRegistered + " urls=" + size + " returned_mac=" + returnedMacAddress);
                if (!licenseStatus.isActive()) {
                    if (licenseStatus.isExpired()) {
                        expireDate = licenseStatus.getExpireDate();
                        if (expireDate == null) {
                            expireDate = "data inválida";
                        }
                        splashActivity.clearSessionAndProfilesForRemovedAccess("Licença expirada em " + expireDate);
                    } else {
                        if (!licenseStatus.getMacRegistered()) {
                            Log.w("GUIM_STARTUP", "Acesso manual registrado; mantendo sessao local");
                            return Boxing.boxBoolean(true);
                        }
                        splashActivity.clearSessionAndProfilesForRemovedAccess("Acesso removido no painel");
                    }
                    return Boxing.boxBoolean(false);
                }
                GuimProfileSync.sync(splashActivity, licenseStatus);
                guimPlaylistUrlSelectStartupPlaylist = GuimProfileSync.selectStartupPlaylist(splashActivity, licenseStatus);
                if (guimPlaylistUrlSelectStartupPlaylist == null) {
                    splashActivity.clearSessionAndProfilesForRemovedAccess("Acesso sem playlist no painel");
                    return Boxing.boxBoolean(false);
                }
                playlistCredentials = splashActivity.parsePlaylistCredentials(guimPlaylistUrlSelectStartupPlaylist.getUrl());
                if (playlistCredentials == null) {
                    splashActivity.clearSessionAndProfilesForRemovedAccess("Playlist inválida na licença");
                    return Boxing.boxBoolean(false);
                }
                CoroutineDispatcher io2 = Dispatchers.getIO();
                obj = null;
                SplashActivity$ensureSessionFromGuim$auth$1 splashActivity$ensureSessionFromGuim$auth$1 = new SplashActivity$ensureSessionFromGuim$auth$1(playlistCredentials, null);
                anonymousClass1.L$0 = splashActivity;
                anonymousClass1.L$1 = str3;
                anonymousClass1.L$2 = guimPlaylistUrlSelectStartupPlaylist;
                anonymousClass1.L$3 = playlistCredentials;
                anonymousClass1.label = 2;
                objWithContext = BuildersKt.withContext(io2, splashActivity$ensureSessionFromGuim$auth$1, anonymousClass1);
                if (objWithContext == coroutine_suspended) {
                    return coroutine_suspended;
                }
                splashActivity2 = splashActivity;
                str2 = str3;
                parsedPlaylistCredentials = playlistCredentials;
                objWithContext2 = objWithContext;
            } catch (Exception e) {
                e = e;
            }
        } else {
            if (i == 1) {
                str3 = (String) anonymousClass1.L$1;
                splashActivity = (SplashActivity) anonymousClass1.L$0;
                try {
                    ResultKt.throwOnFailure(objWithContext2);
                    licenseStatus = (LicenseStatus) objWithContext2;
                    boolean zIsGooglePaid2 = licenseStatus.isGooglePaid();
                    boolean macRegistered2 = licenseStatus.getMacRegistered();
                    int size2 = licenseStatus.getUrls().size();
                    returnedMacAddress = licenseStatus.getReturnedMacAddress();
                    if (returnedMacAddress == null) {
                        returnedMacAddress = "";
                    }
                    Log.d("GUIM_STARTUP", "paid=" + zIsGooglePaid2 + " mac_registered=" + macRegistered2 + " urls=" + size2 + " returned_mac=" + returnedMacAddress);
                    if (!licenseStatus.isActive()) {
                        if (licenseStatus.isExpired()) {
                            expireDate = licenseStatus.getExpireDate();
                            if (expireDate == null) {
                                expireDate = "data inválida";
                            }
                            splashActivity.clearSessionAndProfilesForRemovedAccess("Licença expirada em " + expireDate);
                        } else {
                            if (!licenseStatus.getMacRegistered()) {
                                Log.w("GUIM_STARTUP", "Acesso manual registrado; mantendo sessao local");
                                return Boxing.boxBoolean(true);
                            }
                            splashActivity.clearSessionAndProfilesForRemovedAccess("Acesso removido no painel");
                        }
                        return Boxing.boxBoolean(false);
                    }
                    GuimProfileSync.sync(splashActivity, licenseStatus);
                    guimPlaylistUrlSelectStartupPlaylist = GuimProfileSync.selectStartupPlaylist(splashActivity, licenseStatus);
                    if (guimPlaylistUrlSelectStartupPlaylist == null) {
                        splashActivity.clearSessionAndProfilesForRemovedAccess("Acesso sem playlist no painel");
                        return Boxing.boxBoolean(false);
                    }
                    playlistCredentials = splashActivity.parsePlaylistCredentials(guimPlaylistUrlSelectStartupPlaylist.getUrl());
                    if (playlistCredentials == null) {
                        splashActivity.clearSessionAndProfilesForRemovedAccess("Playlist inválida na licença");
                        return Boxing.boxBoolean(false);
                    }
                    CoroutineDispatcher io3 = Dispatchers.getIO();
                    obj = null;
                    SplashActivity$ensureSessionFromGuim$auth$1 splashActivity$ensureSessionFromGuim$auth$2 = new SplashActivity$ensureSessionFromGuim$auth$1(playlistCredentials, null);
                    anonymousClass1.L$0 = splashActivity;
                    anonymousClass1.L$1 = str3;
                    anonymousClass1.L$2 = guimPlaylistUrlSelectStartupPlaylist;
                    anonymousClass1.L$3 = playlistCredentials;
                    anonymousClass1.label = 2;
                    objWithContext = BuildersKt.withContext(io3, splashActivity$ensureSessionFromGuim$auth$2, anonymousClass1);
                    if (objWithContext == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    splashActivity2 = splashActivity;
                    str2 = str3;
                    parsedPlaylistCredentials = playlistCredentials;
                    objWithContext2 = objWithContext;
                } catch (Exception e2) {
                    Exception e = e2;
                }
            } else {
                if (i != 2) {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                parsedPlaylistCredentials = (ParsedPlaylistCredentials) anonymousClass1.L$3;
                guimPlaylistUrlSelectStartupPlaylist = (GuimPlaylistUrl) anonymousClass1.L$2;
                str2 = (String) anonymousClass1.L$1;
                splashActivity2 = (SplashActivity) anonymousClass1.L$0;
                try {
                    ResultKt.throwOnFailure(objWithContext2);
                } catch (Exception e3) {
                    Log.w("GUIM_STARTUP", "Falha no check inicial: " + e3.getMessage());
                    com.studio.gpcpro.telemetry.AptabaseClient.reportException("Falha de Inicialização", "Falha no check inicial (auth)", e3, "erro");
                    Log.w("GUIM_STARTUP", "Falha de conexao com o painel; mantendo cache local");
                    return Boxing.boxBoolean(false);
                }
            }
        }
        if (!(objWithContext2 instanceof XtreamAuthResponse)) {
            Log.w("GUIM_STARTUP", "Autenticacao Xtream retornou falha/inesperado: " + objWithContext2);
            com.studio.gpcpro.telemetry.AptabaseClient.reportError("Falha na autenticação Xtream na inicialização: " + objWithContext2, "Falha de Inicialização", null, "alerta");
            return Boxing.boxBoolean(false);
        }
        XtreamAuthResponse xtreamAuthResponse = (XtreamAuthResponse) objWithContext2;
        XtreamUserInfo userInfo = xtreamAuthResponse.getUserInfo();
        String status = userInfo != null ? userInfo.getStatus() : null;
        if (!"Active".equalsIgnoreCase(status)) {
            Log.w("GUIM_STARTUP", "Credenciais da URL inválidas para Xtream: status=" + status);
            splashActivity2.clearSessionAndProfilesForRemovedAccess("Xtream status inválido: " + status);
            return Boxing.boxBoolean(false);
        }
        SessionManager sessionManager2 = splashActivity2.sessionManager;
        if (sessionManager2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
            sessionManager = null;
        } else {
            sessionManager = sessionManager2;
        }
        SessionManager.saveSession$default(sessionManager, parsedPlaylistCredentials.getServerUrl(), parsedPlaylistCredentials.getUsername(), parsedPlaylistCredentials.getPassword(), "", xtreamAuthResponse, null, 32, null);
        SessionManager sessionManager3 = splashActivity2.sessionManager;
        SessionManager sessionManager4 = sessionManager3;
        if (sessionManager3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
            sessionManager4 = null;
        }
        String safeDeviceId = str2;
        if (safeDeviceId == null || safeDeviceId.trim().isEmpty()) {
            GerenciaAppRepository repo = splashActivity2.gerenciaRepo;
            safeDeviceId = repo != null ? repo.getCurrentMac() : "";
        }
        sessionManager4.setDeviceId(safeDeviceId != null ? safeDeviceId : "");
        ProfileManager profileManager = new ProfileManager(splashActivity2);
        for (Object obj2 : profileManager.getProfiles()) {
            UserProfile userProfile2 = (UserProfile) obj2;
            if (Intrinsics.areEqual(userProfile2.getUsername(), parsedPlaylistCredentials.getUsername()) && Intrinsics.areEqual(userProfile2.getServerUrl(), parsedPlaylistCredentials.getServerUrl())) {
                obj = obj2;
                break;
            }
        }
        UserProfile userProfile3 = (UserProfile) obj;
        if (userProfile3 != null) {
            String password = parsedPlaylistCredentials.getPassword();
            String json = new Gson().toJson(xtreamAuthResponse);
            String name = guimPlaylistUrlSelectStartupPlaylist.getName();
            if (StringsKt.isBlank(name)) {
                name = parsedPlaylistCredentials.getUsername();
            }
            Intrinsics.checkNotNull(json);
            userProfile = userProfile3.copy(userProfile3.getId(), name, userProfile3.getAvatarIndex(), userProfile3.getUsername(), password, userProfile3.getResellerCode(), userProfile3.getServerUrl(), json, userProfile3.getCreatedAt());
        } else {
            String name2 = guimPlaylistUrlSelectStartupPlaylist.getName();
            if (StringsKt.isBlank(name2)) {
                name2 = parsedPlaylistCredentials.getUsername();
            }
            String serverUrl = parsedPlaylistCredentials.getServerUrl();
            String json2 = new Gson().toJson(xtreamAuthResponse);
            Intrinsics.checkNotNullExpressionValue(json2, "toJson(...)");
            userProfile = new UserProfile(null, name2, 0, parsedPlaylistCredentials.getUsername(), parsedPlaylistCredentials.getPassword(), "", serverUrl, json2, 0L, 261, null);
        }
        profileManager.saveProfile(userProfile);
        profileManager.setActiveProfileId(userProfile.getId());
        splashActivity2.getSharedPreferences("webplayer_profiles", 0).edit().remove("last_access_invalid_message").apply();
        Log.d("GUIM_STARTUP", "Sessão configurada automaticamente via guim.php");
        return Boxing.boxBoolean(true);
    }

    public final void clearSessionForInvalidLicense(String reason) {
        Log.w("GUIM_STARTUP", "Sessão invalidada: " + reason);
        getSharedPreferences("webplayer_profiles", 0).edit().putString("last_access_invalid_message", "Servidor inválido ou expirado. Sua lista pode estar vencida ou o servidor em manutenção.").apply();
        SessionManager sessionManager = this.sessionManager;
        if (sessionManager == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
            sessionManager = null;
        }
        sessionManager.clearSession();
        new ProfileManager(this).setActiveProfileId(null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Unreachable blocks removed: 1, instructions: 6 */
    public final void routeAfterStartupChecks(boolean hasValidAccess) {
        boolean booleanExtra = getIntent().getBooleanExtra("sync_mode", false);
        if (!hasValidAccess) {
            new Handler(Looper.getMainLooper()).postDelayed(new ProfileManager(this).hasProfiles() ? new Runnable() { // from class: com.studio.gpcpro.iptv.ui.splash.SplashActivity$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    SplashActivity.routeAfterStartupChecks$lambda$6(SplashActivity.this);
                }
            } : new Runnable() { // from class: com.studio.gpcpro.iptv.ui.splash.SplashActivity$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    SplashActivity.routeAfterStartupChecks$lambda$5(SplashActivity.this);
                }
            }, 1200L);
            return;
        }
        if (booleanExtra) {
            startSync();
            return;
        }
        SessionManager sessionManager = this.sessionManager;
        if (sessionManager == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
            sessionManager = null;
        }
        if (sessionManager.isLoggedIn()) {
            new ProfileManager(this).getProfileCount();
            startSync();
        } else {
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.studio.gpcpro.iptv.ui.splash.SplashActivity$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    SplashActivity.routeAfterStartupChecks$lambda$7(SplashActivity.this);
                }
            }, ExoPlayer.DEFAULT_DETACH_SURFACE_TIMEOUT_MS);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void routeAfterStartupChecks$lambda$5(SplashActivity this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.startActivity(new Intent(this$0, (Class<?>) LoginActivity.class));
        this$0.finish();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void routeAfterStartupChecks$lambda$6(SplashActivity this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.startActivity(new Intent(this$0, (Class<?>) ProfileSelectorActivity.class));
        this$0.finish();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void routeAfterStartupChecks$lambda$7(SplashActivity this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.startActivity(new Intent(this$0, (Class<?>) LoginActivity.class));
        this$0.finish();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: compiled from: SplashActivity.kt */
        static final /* data */ class ParsedPlaylistCredentials {
        private final String password;
        private final String serverUrl;
        private final String username;

        public static /* synthetic */ ParsedPlaylistCredentials copy$default(ParsedPlaylistCredentials parsedPlaylistCredentials, String str, String str2, String str3, int i, Object obj) {
            if ((i & 1) != 0) {
                str = parsedPlaylistCredentials.serverUrl;
            }
            if ((i & 2) != 0) {
                str2 = parsedPlaylistCredentials.username;
            }
            if ((i & 4) != 0) {
                str3 = parsedPlaylistCredentials.password;
            }
            return parsedPlaylistCredentials.copy(str, str2, str3);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final String getServerUrl() {
            return this.serverUrl;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final String getUsername() {
            return this.username;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final String getPassword() {
            return this.password;
        }

        public final ParsedPlaylistCredentials copy(String serverUrl, String username, String password) {
            Intrinsics.checkNotNullParameter(serverUrl, "serverUrl");
            Intrinsics.checkNotNullParameter(username, "username");
            Intrinsics.checkNotNullParameter(password, "password");
            return new ParsedPlaylistCredentials(serverUrl, username, password);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof ParsedPlaylistCredentials)) {
                return false;
            }
            ParsedPlaylistCredentials parsedPlaylistCredentials = (ParsedPlaylistCredentials) other;
            return Intrinsics.areEqual(this.serverUrl, parsedPlaylistCredentials.serverUrl) && Intrinsics.areEqual(this.username, parsedPlaylistCredentials.username) && Intrinsics.areEqual(this.password, parsedPlaylistCredentials.password);
        }

        public int hashCode() {
            return (((this.serverUrl.hashCode() * 31) + this.username.hashCode()) * 31) + this.password.hashCode();
        }

        public String toString() {
            return "ParsedPlaylistCredentials(serverUrl=" + this.serverUrl + ", username=" + this.username + ", password=" + this.password + ")";
        }

        public ParsedPlaylistCredentials(String serverUrl, String username, String password) {
            Intrinsics.checkNotNullParameter(serverUrl, "serverUrl");
            Intrinsics.checkNotNullParameter(username, "username");
            Intrinsics.checkNotNullParameter(password, "password");
            this.serverUrl = serverUrl;
            this.username = username;
            this.password = password;
        }



    }

    private final ParsedPlaylistCredentials parsePlaylistCredentials(String playlistUrl) {
        String strExtractServerBaseUrl;
        try {
            String string = StringsKt.trim((CharSequence) playlistUrl).toString();
            String strExtractFirstQueryParam = extractFirstQueryParam(string, "username");
            String strExtractFirstQueryParam2 = extractFirstQueryParam(string, "password");
            if (StringsKt.isBlank(strExtractFirstQueryParam) || StringsKt.isBlank(strExtractFirstQueryParam2) || (strExtractServerBaseUrl = extractServerBaseUrl(string)) == null) {
                return null;
            }
            return new ParsedPlaylistCredentials(strExtractServerBaseUrl, strExtractFirstQueryParam, strExtractFirstQueryParam2);
        } catch (Exception unused) {
            return null;
        }
    }

    private final String extractFirstQueryParam(String url, String key) throws UnsupportedEncodingException {
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("(?:[?&])" + key + "=([^&]*)").matcher(url);
        while (matcher.find()) {
            String strDecode = URLDecoder.decode(matcher.group(1), Key.STRING_CHARSET_NAME);
            Intrinsics.checkNotNullExpressionValue(strDecode, "decode(...)");
            String string = StringsKt.trim((CharSequence) strDecode).toString();
            if (!StringsKt.isBlank(string)) {
                return string;
            }
        }
        return "";
    }

    private final String extractServerBaseUrl(String url) {
        try {
            java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("^(https?://[^/]+)", java.util.regex.Pattern.CASE_INSENSITIVE).matcher(url);
            String string = matcher.find() && matcher.group(1) != null ? StringsKt.trim((CharSequence) matcher.group(1)).toString() : null;
            String str2 = "";
            if (string == null) {
                string = "";
            }
            if (StringsKt.isBlank(string)) {
                return null;
            }
            URI uri = new URI(string);
            if (uri.getPort() > 0) {
                str2 = ":" + uri.getPort();
            }
            return uri.getScheme() + "://" + uri.getHost() + str2;
        } catch (Exception unused) {
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void startSync() {
        ProgressBar progressBar = this.progressBarView;
        if (progressBar != null) {
            progressBar.setVisibility(0);
        }
        TextView textView = this.syncStatusView;
        if (textView != null) {
            textView.setVisibility(0);
        }
        SessionManager sessionManager = this.sessionManager;
        if (sessionManager == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
            sessionManager = null;
        }
        BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), kotlin.coroutines.EmptyCoroutineContext.INSTANCE, kotlinx.coroutines.CoroutineStart.DEFAULT, new C00971(getDeviceIdShort(), new IptvRepository(sessionManager), null));
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.splash.SplashActivity$startSync$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: SplashActivity.kt */
        @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.splash.SplashActivity$startSync$1", f = "SplashActivity.kt", i = {2, 3, 3}, l = {272, 280, 284, 288}, m = "invokeSuspend", n = {"channels", "channels", "movies"}, s = {"L$0", "L$0", "L$1"})
    final class C00971 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        final /* synthetic */ String $deviceIdShort;
        final /* synthetic */ IptvRepository $repo;
        Object L$0;
        Object L$1;
        int label;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        C00971(String str, IptvRepository iptvRepository, Continuation<? super C00971> continuation) {
            super(2, (Continuation) continuation);
            this.$deviceIdShort = str;
            this.$repo = iptvRepository;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation) SplashActivity.this.new C00971(this.$deviceIdShort, this.$repo, (Continuation) continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((C00971) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        /* JADX WARN: Code duplicated, block: B:39:0x00b9  */
        /* JADX WARN: Code duplicated, block: B:40:0x00ba A[Catch: Exception -> 0x0170, TRY_LEAVE, TryCatch #0 {Exception -> 0x0170, blocks: (B:69:0x013f, B:68:0x013b, B:57:0x010a, B:60:0x0116, B:56:0x0106, B:47:0x00dc, B:50:0x00e6, B:46:0x00d8, B:37:0x00b1, B:40:0x00ba, B:16:0x0036, B:44:0x00d5, B:41:0x00c7, B:14:0x0031, B:54:0x0103, B:51:0x00f3), top: B:79:0x000e, inners: #4, #5 }] */
        /* JADX WARN: Code duplicated, block: B:43:0x00d4 A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:49:0x00e5  */
        /* JADX WARN: Code duplicated, block: B:50:0x00e6 A[Catch: Exception -> 0x0170, TRY_LEAVE, TryCatch #0 {Exception -> 0x0170, blocks: (B:69:0x013f, B:68:0x013b, B:57:0x010a, B:60:0x0116, B:56:0x0106, B:47:0x00dc, B:50:0x00e6, B:46:0x00d8, B:37:0x00b1, B:40:0x00ba, B:16:0x0036, B:44:0x00d5, B:41:0x00c7, B:14:0x0031, B:54:0x0103, B:51:0x00f3), top: B:79:0x000e, inners: #4, #5 }] */
        /* JADX WARN: Code duplicated, block: B:53:0x0102 A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:59:0x0115  */
        /* JADX WARN: Code duplicated, block: B:60:0x0116 A[Catch: Exception -> 0x0170, TRY_LEAVE, TryCatch #0 {Exception -> 0x0170, blocks: (B:69:0x013f, B:68:0x013b, B:57:0x010a, B:60:0x0116, B:56:0x0106, B:47:0x00dc, B:50:0x00e6, B:46:0x00d8, B:37:0x00b1, B:40:0x00ba, B:16:0x0036, B:44:0x00d5, B:41:0x00c7, B:14:0x0031, B:54:0x0103, B:51:0x00f3), top: B:79:0x000e, inners: #4, #5 }] */
        /* JADX WARN: Code duplicated, block: B:63:0x0134 A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:64:0x0135  */
        /* JADX WARN: Multi-variable type inference failed */
        /* JADX WARN: Type inference failed for: r1v13 */
        /* JADX WARN: Type inference failed for: r1v14 */
        /* JADX WARN: Type inference failed for: r1v6, types: [java.util.List] */
        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            List listEmptyList;
            List listEmptyList2;
            Object obj2;
            TextView textView;
            TextView textView2;
            Object obj3;
            List list;
            TextView textView3;
            Object obj4;
            Object series;
            List listEmptyList3;
            java.util.List r1;
            Object obj5 = "checkLicense mac=";
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            try {
                try {
                    try {
                        try {
                            if (i == 0) {
                                ResultKt.throwOnFailure(obj);
                                GerenciaAppRepository gerenciaAppRepository = SplashActivity.this.gerenciaRepo;
                                if (gerenciaAppRepository == null) {
                                    Intrinsics.throwUninitializedPropertyAccessException("gerenciaRepo");
                                    gerenciaAppRepository = null;
                                }
                                Log.d("BannerDebug", "checkLicense mac=" + gerenciaAppRepository.getCurrentMac() + " deviceId=" + this.$deviceIdShort);
                                GerenciaAppRepository gerenciaAppRepository2 = SplashActivity.this.gerenciaRepo;
                                if (gerenciaAppRepository2 == null) {
                                    Intrinsics.throwUninitializedPropertyAccessException("gerenciaRepo");
                                    gerenciaAppRepository2 = null;
                                }
                                this.label = 1;
                                Object objCheckLicense$default = GerenciaAppRepository.checkLicense$default(gerenciaAppRepository2, this.$deviceIdShort, null, this, 2, null);
                                obj2 = objCheckLicense$default;
                                if (objCheckLicense$default == coroutine_suspended) {
                                    return coroutine_suspended;
                                }
                                if (obj2 instanceof LicenseStatus) {
                                    GuimProfileSync.sync(SplashActivity.this, (LicenseStatus) obj2);
                                }
                                textView = SplashActivity.this.syncStatusView;
                                if (textView != null) {
                                    textView.setText(SplashActivity.this.getString(R.string.splash_sync_channels));
                                }
                                this.label = 2;
                                obj = this.$repo.getLiveStreams(this);
                                if (obj == coroutine_suspended) {
                                    return coroutine_suspended;
                                }
                                listEmptyList2 = (List) obj;
                                obj5 = listEmptyList2;
                                textView2 = SplashActivity.this.syncStatusView;
                                if (textView2 != null) {
                                    textView2.setText(SplashActivity.this.getString(R.string.splash_sync_movies));
                                }
                                this.L$0 = obj5;
                                this.label = 3;
                                obj = this.$repo.getVodStreams(this);
                                if (obj == coroutine_suspended) {
                                    return coroutine_suspended;
                                }
                                listEmptyList = (List) obj;
                                obj3 = obj5;
                                list = listEmptyList;
                                textView3 = SplashActivity.this.syncStatusView;
                                if (textView3 != null) {
                                    textView3.setText(SplashActivity.this.getString(R.string.splash_sync_series));
                                }
                                this.L$0 = obj3;
                                this.L$1 = list;
                                this.label = 4;
                                series = this.$repo.getSeries(this);
                                if (series == coroutine_suspended) {
                                    return coroutine_suspended;
                                }
                                obj4 = obj3;
                                obj = series;
                                listEmptyList3 = (List) obj;
                                r1 = (List) obj4;
                                Intent intent = new Intent(SplashActivity.this, (Class<?>) HomeActivity.class);
                                intent.putExtra("channels_count", r1.size());
                                intent.putExtra("movies_count", list.size());
                                intent.putExtra("series_count", listEmptyList3.size());
                                SplashActivity.this.startActivity(intent);
                                SplashActivity.this.finish();
                                return Unit.INSTANCE;
                            }
                            if (i == 1) {
                                ResultKt.throwOnFailure(obj);
                                textView = SplashActivity.this.syncStatusView;
                                if (textView != null) {
                                    textView.setText(SplashActivity.this.getString(R.string.splash_sync_channels));
                                }
                                this.label = 2;
                                obj = this.$repo.getLiveStreams(this);
                                if (obj == coroutine_suspended) {
                                    return coroutine_suspended;
                                }
                                listEmptyList2 = (List) obj;
                                obj5 = listEmptyList2;
                                textView2 = SplashActivity.this.syncStatusView;
                                if (textView2 != null) {
                                    textView2.setText(SplashActivity.this.getString(R.string.splash_sync_movies));
                                }
                                this.L$0 = obj5;
                                this.label = 3;
                                obj = this.$repo.getVodStreams(this);
                                if (obj == coroutine_suspended) {
                                    return coroutine_suspended;
                                }
                                listEmptyList = (List) obj;
                                obj3 = obj5;
                                list = listEmptyList;
                                textView3 = SplashActivity.this.syncStatusView;
                                if (textView3 != null) {
                                    textView3.setText(SplashActivity.this.getString(R.string.splash_sync_series));
                                }
                                this.L$0 = obj3;
                                this.L$1 = list;
                                this.label = 4;
                                series = this.$repo.getSeries(this);
                                if (series == coroutine_suspended) {
                                    return coroutine_suspended;
                                }
                                obj4 = obj3;
                                obj = series;
                                listEmptyList3 = (List) obj;
                                r1 = (List) obj4;
                                Intent intent2 = new Intent(SplashActivity.this, (Class<?>) HomeActivity.class);
                                intent2.putExtra("channels_count", r1.size());
                                intent2.putExtra("movies_count", list.size());
                                intent2.putExtra("series_count", listEmptyList3.size());
                                SplashActivity.this.startActivity(intent2);
                                SplashActivity.this.finish();
                                return Unit.INSTANCE;
                            }
                            if (i == 2) {
                                ResultKt.throwOnFailure(obj);
                                listEmptyList2 = (List) obj;
                                obj5 = listEmptyList2;
                                textView2 = SplashActivity.this.syncStatusView;
                                if (textView2 != null) {
                                    textView2.setText(SplashActivity.this.getString(R.string.splash_sync_movies));
                                }
                                this.L$0 = obj5;
                                this.label = 3;
                                obj = this.$repo.getVodStreams(this);
                                if (obj == coroutine_suspended) {
                                    return coroutine_suspended;
                                }
                                listEmptyList = (List) obj;
                                obj3 = obj5;
                                list = listEmptyList;
                                textView3 = SplashActivity.this.syncStatusView;
                                if (textView3 != null) {
                                    textView3.setText(SplashActivity.this.getString(R.string.splash_sync_series));
                                }
                                this.L$0 = obj3;
                                this.L$1 = list;
                                this.label = 4;
                                series = this.$repo.getSeries(this);
                                if (series == coroutine_suspended) {
                                    return coroutine_suspended;
                                }
                                obj4 = obj3;
                                obj = series;
                                listEmptyList3 = (List) obj;
                                r1 = (List) obj4;
                                Intent intent3 = new Intent(SplashActivity.this, (Class<?>) HomeActivity.class);
                                intent3.putExtra("channels_count", r1.size());
                                intent3.putExtra("movies_count", list.size());
                                intent3.putExtra("series_count", listEmptyList3.size());
                                SplashActivity.this.startActivity(intent3);
                                SplashActivity.this.finish();
                                return Unit.INSTANCE;
                            }
                            if (i != 3) {
                                if (i != 4) {
                                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                                }
                                list = (List) this.L$1;
                                obj4 = (List) this.L$0;
                                try {
                                    ResultKt.throwOnFailure(obj);
                                    obj4 = obj4;
                                    listEmptyList3 = (List) obj;
                                    r1 = (List) obj4;
                                } catch (Exception unused) {
                                    listEmptyList3 = CollectionsKt.emptyList();
                                    r1 = (List) obj4;
                                }
                                Intent intent4 = new Intent(SplashActivity.this, (Class<?>) HomeActivity.class);
                                intent4.putExtra("channels_count", r1.size());
                                intent4.putExtra("movies_count", list.size());
                                intent4.putExtra("series_count", listEmptyList3.size());
                                SplashActivity.this.startActivity(intent4);
                                SplashActivity.this.finish();
                                return Unit.INSTANCE;
                            }
                            obj5 = (List) this.L$0;
                            ResultKt.throwOnFailure(obj);
                            listEmptyList = (List) obj;
                            obj3 = obj5;
                            list = listEmptyList;
                            textView3 = SplashActivity.this.syncStatusView;
                            if (textView3 != null) {
                                textView3.setText(SplashActivity.this.getString(R.string.splash_sync_series));
                            }
                            try {
                                this.L$0 = obj3;
                                this.L$1 = list;
                                this.label = 4;
                                series = this.$repo.getSeries(this);
                                if (series == coroutine_suspended) {
                                    return coroutine_suspended;
                                }
                                obj4 = obj3;
                                obj = series;
                                listEmptyList3 = (List) obj;
                                r1 = (List) obj4;
                                Intent intent5 = new Intent(SplashActivity.this, (Class<?>) HomeActivity.class);
                                intent5.putExtra("channels_count", r1.size());
                                intent5.putExtra("movies_count", list.size());
                                intent5.putExtra("series_count", listEmptyList3.size());
                                SplashActivity.this.startActivity(intent5);
                                SplashActivity.this.finish();
                                return Unit.INSTANCE;
                            } catch (Exception unused2) {
                                obj4 = obj3;
                                listEmptyList3 = CollectionsKt.emptyList();
                                r1 = (List) obj4;
                            }
                            return Unit.INSTANCE;
                        } catch (Exception unused3) {
                            TextView textView4 = SplashActivity.this.syncStatusView;
                            if (textView4 != null) {
                                textView4.setText("Erro ao sincronizar. Tentando novamente...");
                            }
                            Handler handler = new Handler(Looper.getMainLooper());
                            final SplashActivity splashActivity = SplashActivity.this;
                            handler.postDelayed(new Runnable() { // from class: com.studio.gpcpro.iptv.ui.splash.SplashActivity$startSync$1$$ExternalSyntheticLambda0
                                @Override // java.lang.Runnable
                                public final void run() {
                                    SplashActivity.access$startSync(splashActivity);
                                }
                            }, C.DEFAULT_MAX_SEEK_TO_PREVIOUS_POSITION_MS);
                        }
                    } catch (Exception e) {
                        String str = "checkLicense falhou: " + e.getMessage();
                        Log.w("BannerDebug", str);
                        obj2 = str;
                    }
                } catch (Exception unused4) {
                    listEmptyList2 = CollectionsKt.emptyList();
                }
            } catch (Exception unused5) {
                listEmptyList = CollectionsKt.emptyList();
            }
            return Unit.INSTANCE;
        }
    }
}

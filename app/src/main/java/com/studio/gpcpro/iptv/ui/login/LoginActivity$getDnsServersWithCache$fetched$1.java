package com.studio.gpcpro.iptv.ui.login;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.studio.gpcpro.iptv.data.DnsServer;
import com.studio.gpcpro.iptv.data.GerenciaAppRepository;
import java.util.List;
import kotlin.Metadata;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.coroutines.CoroutineScope;
import org.json.JSONException;

/* JADX INFO: compiled from: LoginActivity.kt */
/* JADX INFO: loaded from: classes3.dex */
@DebugMetadata(c = "com.studio.gpcpro.iptv.ui.login.LoginActivity$getDnsServersWithCache$fetched$1", f = "LoginActivity.kt", i = {}, l = {193}, m = "invokeSuspend", n = {}, s = {})
final class LoginActivity$getDnsServersWithCache$fetched$1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super List<? extends DnsServer>>, Object> {
    final /* synthetic */ String $deviceIdShort;
    final /* synthetic */ String $password;
    final /* synthetic */ String $resellerCode;
    final /* synthetic */ String $username;
    int label;
    final /* synthetic */ LoginActivity this$0;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    LoginActivity$getDnsServersWithCache$fetched$1(LoginActivity loginActivity, String str, String str2, String str3, String str4, Continuation<? super LoginActivity$getDnsServersWithCache$fetched$1> continuation) {
        super(2, (Continuation) continuation);
        this.this$0 = loginActivity;
        this.$deviceIdShort = str;
        this.$resellerCode = str2;
        this.$username = str3;
        this.$password = str4;
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
        return (Continuation) new LoginActivity$getDnsServersWithCache$fetched$1(this.this$0, this.$deviceIdShort, this.$resellerCode, this.$username, this.$password, (Continuation) continuation);
    }

    @Override // kotlin.jvm.functions.Function2
    public /* bridge */ /* synthetic */ Object invoke(CoroutineScope coroutineScope, Continuation<? super List<? extends DnsServer>> continuation) {
        return invoke2(coroutineScope, (Continuation<? super List<DnsServer>>) continuation);
    }

    /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
    public final Object invoke2(CoroutineScope coroutineScope, Continuation<? super List<DnsServer>> continuation) {
        return ((LoginActivity$getDnsServersWithCache$fetched$1) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Object invokeSuspend(Object obj) {
        Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i = this.label;
        if (i == 0) {
            ResultKt.throwOnFailure(obj);
            GerenciaAppRepository gerenciaAppRepository = this.this$0.gerenciaRepo;
            if (gerenciaAppRepository == null) {
                Intrinsics.throwUninitializedPropertyAccessException("gerenciaRepo");
                gerenciaAppRepository = null;
            }
            this.label = 1;
            obj = gerenciaAppRepository.getDnsList(this.$deviceIdShort, this.$resellerCode, this.$username, this.$password, this);
            if (obj == coroutine_suspended) {
                return coroutine_suspended;
            }
        } else {
            if (i != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
        }
        return obj;
    }
}

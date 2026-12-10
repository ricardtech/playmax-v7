package com.studio.gpcpro.iptv.ui.login;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.studio.gpcpro.iptv.data.GerenciaAppRepository;
import com.studio.gpcpro.iptv.data.LicenseStatus;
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
@DebugMetadata(c = "com.studio.gpcpro.iptv.ui.login.LoginActivity$verifyMacAccess$1$license$1", f = "LoginActivity.kt", i = {}, l = {95}, m = "invokeSuspend", n = {}, s = {})
final class LoginActivity$verifyMacAccess$1$license$1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super LicenseStatus>, Object> {
    final /* synthetic */ String $deviceIdShort;
    int label;
    final /* synthetic */ LoginActivity this$0;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    LoginActivity$verifyMacAccess$1$license$1(LoginActivity loginActivity, String str, Continuation<? super LoginActivity$verifyMacAccess$1$license$1> continuation) {
        super(2, (Continuation) continuation);
        this.this$0 = loginActivity;
        this.$deviceIdShort = str;
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
        return (Continuation) new LoginActivity$verifyMacAccess$1$license$1(this.this$0, this.$deviceIdShort, (Continuation) continuation);
    }

    @Override // kotlin.jvm.functions.Function2
    public final Object invoke(CoroutineScope coroutineScope, Continuation<? super LicenseStatus> continuation) {
        return ((LoginActivity$verifyMacAccess$1$license$1) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Object invokeSuspend(Object obj) {
        Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i = this.label;
        if (i == 0) {
            ResultKt.throwOnFailure(obj);
            GerenciaAppRepository gerenciaAppRepository = this.this$0.gerenciaRepo;
            String str = null;
            if (gerenciaAppRepository == null) {
                Intrinsics.throwUninitializedPropertyAccessException("gerenciaRepo");
                gerenciaAppRepository = null;
            }
            String str2 = this.$deviceIdShort;
            String str3 = this.this$0.loginMac;
            if (str3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("loginMac");
            } else {
                str = str3;
            }
            this.label = 1;
            obj = gerenciaAppRepository.checkLicense(str2, str, this);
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

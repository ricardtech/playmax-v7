package com.studio.gpcpro.iptv.ui.login;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.studio.gpcpro.iptv.api.ApiClient;
import com.studio.gpcpro.iptv.model.XtreamAuthResponse;
import kotlin.Metadata;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlinx.coroutines.CoroutineScope;

/* JADX INFO: compiled from: LoginActivity.kt */
/* JADX INFO: loaded from: classes3.dex */
@DebugMetadata(c = "com.studio.gpcpro.iptv.ui.login.LoginActivity$attemptLogin$1$authResponse$1", f = "LoginActivity.kt", i = {}, l = {296}, m = "invokeSuspend", n = {}, s = {})
final class LoginActivity$attemptLogin$1$authResponse$1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super XtreamAuthResponse>, Object> {
    final /* synthetic */ String $password;
    final /* synthetic */ String $serverUrl;
    final /* synthetic */ String $username;
    int label;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    LoginActivity$attemptLogin$1$authResponse$1(String str, String str2, String str3, Continuation<? super LoginActivity$attemptLogin$1$authResponse$1> continuation) {
        super(2, (Continuation) continuation);
        this.$serverUrl = str;
        this.$username = str2;
        this.$password = str3;
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
        return (Continuation) new LoginActivity$attemptLogin$1$authResponse$1(this.$serverUrl, this.$username, this.$password, (Continuation) continuation);
    }

    @Override // kotlin.jvm.functions.Function2
    public final Object invoke(CoroutineScope coroutineScope, Continuation<? super XtreamAuthResponse> continuation) {
        return ((LoginActivity$attemptLogin$1$authResponse$1) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Object invokeSuspend(Object obj) {
        Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i = this.label;
        if (i == 0) {
            ResultKt.throwOnFailure(obj);
            this.label = 1;
            obj = ApiClient.INSTANCE.createXtreamService(this.$serverUrl).authenticate(this.$username, this.$password, this);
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

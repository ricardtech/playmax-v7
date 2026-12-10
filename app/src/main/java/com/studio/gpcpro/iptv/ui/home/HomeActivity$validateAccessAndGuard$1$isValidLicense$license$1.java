package com.studio.gpcpro.iptv.ui.home;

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

/* JADX INFO: compiled from: HomeActivity.kt */
/* JADX INFO: loaded from: classes3.dex */
@DebugMetadata(c = "com.studio.gpcpro.iptv.ui.home.HomeActivity$validateAccessAndGuard$1$isValidLicense$license$1", f = "HomeActivity.kt", i = {}, l = {122}, m = "invokeSuspend", n = {}, s = {})
final class HomeActivity$validateAccessAndGuard$1$isValidLicense$license$1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super LicenseStatus>, Object> {
    final /* synthetic */ String $deviceIdShort;
    int label;
    final /* synthetic */ HomeActivity this$0;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    HomeActivity$validateAccessAndGuard$1$isValidLicense$license$1(HomeActivity homeActivity, String str, Continuation<? super HomeActivity$validateAccessAndGuard$1$isValidLicense$license$1> continuation) {
        super(2, (Continuation) continuation);
        this.this$0 = homeActivity;
        this.$deviceIdShort = str;
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
        return (Continuation) new HomeActivity$validateAccessAndGuard$1$isValidLicense$license$1(this.this$0, this.$deviceIdShort, (Continuation) continuation);
    }

    @Override // kotlin.jvm.functions.Function2
    public final Object invoke(CoroutineScope coroutineScope, Continuation<? super LicenseStatus> continuation) {
        return ((HomeActivity$validateAccessAndGuard$1$isValidLicense$license$1) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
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
            obj = GerenciaAppRepository.checkLicense$default(gerenciaAppRepository, this.$deviceIdShort, null, this, 2, null);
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

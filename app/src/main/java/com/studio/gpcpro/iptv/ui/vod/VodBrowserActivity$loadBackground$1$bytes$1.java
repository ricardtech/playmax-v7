package com.studio.gpcpro.iptv.ui.vod;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.studio.gpcpro.iptv.data.GerenciaAppRepository;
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

/* JADX INFO: compiled from: VodBrowserActivity.kt */
/* JADX INFO: loaded from: classes3.dex */
@DebugMetadata(c = "com.studio.gpcpro.iptv.ui.vod.VodBrowserActivity$loadBackground$1$bytes$1", f = "VodBrowserActivity.kt", i = {}, l = {154}, m = "invokeSuspend", n = {}, s = {})
final class VodBrowserActivity$loadBackground$1$bytes$1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super byte[]>, Object> {
    final /* synthetic */ String $deviceIdShort;
    int label;
    final /* synthetic */ VodBrowserActivity this$0;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    VodBrowserActivity$loadBackground$1$bytes$1(VodBrowserActivity vodBrowserActivity, String str, Continuation<? super VodBrowserActivity$loadBackground$1$bytes$1> continuation) {
        super(2, (Continuation) continuation);
        this.this$0 = vodBrowserActivity;
        this.$deviceIdShort = str;
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
        return (Continuation) new VodBrowserActivity$loadBackground$1$bytes$1(this.this$0, this.$deviceIdShort, (Continuation) continuation);
    }

    @Override // kotlin.jvm.functions.Function2
    public final Object invoke(CoroutineScope coroutineScope, Continuation<? super byte[]> continuation) {
        return ((VodBrowserActivity$loadBackground$1$bytes$1) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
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
            obj = gerenciaAppRepository.getBackgroundBytes(this.$deviceIdShort, this);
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

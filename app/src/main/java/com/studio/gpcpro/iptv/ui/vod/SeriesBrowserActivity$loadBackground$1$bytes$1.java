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

/* JADX INFO: compiled from: SeriesBrowserActivity.kt */
/* JADX INFO: loaded from: classes3.dex */
@DebugMetadata(c = "com.studio.gpcpro.iptv.ui.vod.SeriesBrowserActivity$loadBackground$1$bytes$1", f = "SeriesBrowserActivity.kt", i = {}, l = {155}, m = "invokeSuspend", n = {}, s = {})
final class SeriesBrowserActivity$loadBackground$1$bytes$1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super byte[]>, Object> {
    final /* synthetic */ String $deviceIdShort;
    int label;
    final /* synthetic */ SeriesBrowserActivity this$0;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    SeriesBrowserActivity$loadBackground$1$bytes$1(SeriesBrowserActivity seriesBrowserActivity, String str, Continuation<? super SeriesBrowserActivity$loadBackground$1$bytes$1> continuation) {
        super(2, (Continuation) continuation);
        this.this$0 = seriesBrowserActivity;
        this.$deviceIdShort = str;
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
        return (Continuation) new SeriesBrowserActivity$loadBackground$1$bytes$1(this.this$0, this.$deviceIdShort, (Continuation) continuation);
    }

    @Override // kotlin.jvm.functions.Function2
    public final Object invoke(CoroutineScope coroutineScope, Continuation<? super byte[]> continuation) {
        return ((SeriesBrowserActivity$loadBackground$1$bytes$1) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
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

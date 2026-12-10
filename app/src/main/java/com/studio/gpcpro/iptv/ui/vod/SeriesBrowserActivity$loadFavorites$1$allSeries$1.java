package com.studio.gpcpro.iptv.ui.vod;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.ItemTouchHelper;
import com.studio.gpcpro.iptv.data.IptvRepository;
import com.studio.gpcpro.iptv.model.SeriesItem;
import com.studio.gpcpro.iptv.utils.CloudSyncManager;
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

/* JADX INFO: compiled from: SeriesBrowserActivity.kt */
/* JADX INFO: loaded from: classes3.dex */
@DebugMetadata(c = "com.studio.gpcpro.iptv.ui.vod.SeriesBrowserActivity$loadFavorites$1$allSeries$1", f = "SeriesBrowserActivity.kt", i = {}, l = {ItemTouchHelper.Callback.DEFAULT_SWIPE_ANIMATION_DURATION}, m = "invokeSuspend", n = {}, s = {})
final class SeriesBrowserActivity$loadFavorites$1$allSeries$1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super List<? extends SeriesItem>>, Object> {
    int label;
    final /* synthetic */ SeriesBrowserActivity this$0;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    SeriesBrowserActivity$loadFavorites$1$allSeries$1(SeriesBrowserActivity seriesBrowserActivity, Continuation<? super SeriesBrowserActivity$loadFavorites$1$allSeries$1> continuation) {
        super(2, (Continuation) continuation);
        this.this$0 = seriesBrowserActivity;
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
        return (Continuation) new SeriesBrowserActivity$loadFavorites$1$allSeries$1(this.this$0, (Continuation) continuation);
    }

    @Override // kotlin.jvm.functions.Function2
    public /* bridge */ /* synthetic */ Object invoke(CoroutineScope coroutineScope, Continuation<? super List<? extends SeriesItem>> continuation) {
        return invoke2(coroutineScope, (Continuation<? super List<SeriesItem>>) continuation);
    }

    /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
    public final Object invoke2(CoroutineScope coroutineScope, Continuation<? super List<SeriesItem>> continuation) {
        return ((SeriesBrowserActivity$loadFavorites$1$allSeries$1) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Object invokeSuspend(Object obj) {
        Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i = this.label;
        if (i == 0) {
            ResultKt.throwOnFailure(obj);
            SeriesBrowserActivity seriesBrowserActivity = this.this$0;
            CloudSyncManager.syncFavoritesBlocking(seriesBrowserActivity);
            IptvRepository iptvRepository = seriesBrowserActivity.repository;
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
        return obj;
    }
}

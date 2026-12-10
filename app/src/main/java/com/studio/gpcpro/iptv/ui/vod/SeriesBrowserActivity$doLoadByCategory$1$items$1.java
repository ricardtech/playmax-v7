package com.studio.gpcpro.iptv.ui.vod;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.studio.gpcpro.iptv.data.IptvRepository;
import com.studio.gpcpro.iptv.model.Category;
import com.studio.gpcpro.iptv.model.SeriesItem;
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
@DebugMetadata(c = "com.studio.gpcpro.iptv.ui.vod.SeriesBrowserActivity$doLoadByCategory$1$items$1", f = "SeriesBrowserActivity.kt", i = {}, l = {224, 226}, m = "invokeSuspend", n = {}, s = {})
final class SeriesBrowserActivity$doLoadByCategory$1$items$1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super List<? extends SeriesItem>>, Object> {
    final /* synthetic */ Category $category;
    int label;
    final /* synthetic */ SeriesBrowserActivity this$0;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    SeriesBrowserActivity$doLoadByCategory$1$items$1(Category category, SeriesBrowserActivity seriesBrowserActivity, Continuation<? super SeriesBrowserActivity$doLoadByCategory$1$items$1> continuation) {
        super(2, (Continuation) continuation);
        this.$category = category;
        this.this$0 = seriesBrowserActivity;
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
        return (Continuation) new SeriesBrowserActivity$doLoadByCategory$1$items$1(this.$category, this.this$0, (Continuation) continuation);
    }

    @Override // kotlin.jvm.functions.Function2
    public /* bridge */ /* synthetic */ Object invoke(CoroutineScope coroutineScope, Continuation<? super List<? extends SeriesItem>> continuation) {
        return invoke2(coroutineScope, (Continuation<? super List<SeriesItem>>) continuation);
    }

    /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
    public final Object invoke2(CoroutineScope coroutineScope, Continuation<? super List<SeriesItem>> continuation) {
        return ((SeriesBrowserActivity$doLoadByCategory$1$items$1) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Object invokeSuspend(Object obj) {
        Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i = this.label;
        if (i != 0) {
            if (i == 1) {
                ResultKt.throwOnFailure(obj);
                return (List) obj;
            }
            if (i != 2) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
            return (List) obj;
        }
        ResultKt.throwOnFailure(obj);
        IptvRepository iptvRepository = null;
        if (this.$category.getCategoryId() == null) {
            IptvRepository iptvRepository2 = this.this$0.repository;
            if (iptvRepository2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("repository");
            } else {
                iptvRepository = iptvRepository2;
            }
            this.label = 1;
            obj = iptvRepository.getSeries(this);
            if (obj == coroutine_suspended) {
                return coroutine_suspended;
            }
            return (List) obj;
        }
        IptvRepository iptvRepository3 = this.this$0.repository;
        if (iptvRepository3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("repository");
        } else {
            iptvRepository = iptvRepository3;
        }
        this.label = 2;
        obj = iptvRepository.getSeriesByCategory(this.$category.getCategoryId(), this);
        if (obj == coroutine_suspended) {
            return coroutine_suspended;
        }
        return (List) obj;
    }
}

package com.studio.gpcpro.iptv.ui.live;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.studio.gpcpro.databinding.ActivityLiveChannelsBinding;
import com.studio.gpcpro.iptv.data.IptvRepository;
import com.studio.gpcpro.iptv.epg.EpgXmltvFallback;
import com.studio.gpcpro.iptv.model.EpgProgram;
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

/* JADX INFO: compiled from: LiveChannelsActivity.kt */
/* JADX INFO: loaded from: classes3.dex */
@DebugMetadata(c = "com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity$loadEpg$1$programs$1", f = "LiveChannelsActivity.kt", i = {}, l = {398}, m = "invokeSuspend", n = {}, s = {})
final class LiveChannelsActivity$loadEpg$1$programs$1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super List<? extends EpgProgram>>, Object> {
    final /* synthetic */ int $streamId;
    int label;
    final /* synthetic */ LiveChannelsActivity this$0;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    LiveChannelsActivity$loadEpg$1$programs$1(LiveChannelsActivity liveChannelsActivity, int i, Continuation<? super LiveChannelsActivity$loadEpg$1$programs$1> continuation) {
        super(2, (Continuation) continuation);
        this.this$0 = liveChannelsActivity;
        this.$streamId = i;
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
        return (Continuation) new LiveChannelsActivity$loadEpg$1$programs$1(this.this$0, this.$streamId, (Continuation) continuation);
    }

    @Override // kotlin.jvm.functions.Function2
    public /* bridge */ /* synthetic */ Object invoke(CoroutineScope coroutineScope, Continuation<? super List<? extends EpgProgram>> continuation) {
        return invoke2(coroutineScope, (Continuation<? super List<EpgProgram>>) continuation);
    }

    /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
    public final Object invoke2(CoroutineScope coroutineScope, Continuation<? super List<EpgProgram>> continuation) {
        return ((LiveChannelsActivity$loadEpg$1$programs$1) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Object invokeSuspend(Object obj) {
        CharSequence text;
        Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i = this.label;
        if (i == 0) {
            ResultKt.throwOnFailure(obj);
            if (!com.studio.gpcpro.iptv.utils.ChannelGroupPrefs.isEpgEnabled(this.this$0)) {
                return kotlin.collections.CollectionsKt.emptyList();
            }
            IptvRepository iptvRepository = this.this$0.repository;
            if (iptvRepository == null) {
                Intrinsics.throwUninitializedPropertyAccessException("repository");
                iptvRepository = null;
            }
            this.label = 1;
            obj = IptvRepository.getShortEpg$default(iptvRepository, this.$streamId, 0, this, 2, null);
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

package com.studio.gpcpro.iptv.ui.home;

import android.util.Log;
import androidx.constraintlayout.widget.ConstraintLayout;
import com.studio.gpcpro.iptv.data.GerenciaAppRepository;
import java.util.List;
import kotlin.Metadata;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.coroutines.CoroutineScope;

/* JADX INFO: compiled from: HomeActivity.kt */
/* JADX INFO: loaded from: classes3.dex */
@DebugMetadata(c = "com.studio.gpcpro.iptv.ui.home.HomeActivity$loadBanners$1$urls$1", f = "HomeActivity.kt", i = {}, l = {439}, m = "invokeSuspend", n = {}, s = {})
final class HomeActivity$loadBanners$1$urls$1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super List<? extends String>>, Object> {
    final /* synthetic */ String $deviceIdShort;
    int label;
    final /* synthetic */ HomeActivity this$0;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    HomeActivity$loadBanners$1$urls$1(HomeActivity homeActivity, String str, Continuation<? super HomeActivity$loadBanners$1$urls$1> continuation) {
        super(2, (Continuation) continuation);
        this.this$0 = homeActivity;
        this.$deviceIdShort = str;
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
        return (Continuation) new HomeActivity$loadBanners$1$urls$1(this.this$0, this.$deviceIdShort, (Continuation) continuation);
    }

    @Override // kotlin.jvm.functions.Function2
    public /* bridge */ /* synthetic */ Object invoke(CoroutineScope coroutineScope, Continuation<? super List<? extends String>> continuation) {
        return invoke2(coroutineScope, (Continuation<? super List<String>>) continuation);
    }

    /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
    public final Object invoke2(CoroutineScope coroutineScope, Continuation<? super List<String>> continuation) {
        return ((HomeActivity$loadBanners$1$urls$1) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Object invokeSuspend(Object obj) {
        Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i = this.label;
        try {
            if (i == 0) {
                ResultKt.throwOnFailure(obj);
                GerenciaAppRepository gerenciaAppRepository = this.this$0.gerenciaRepo;
                if (gerenciaAppRepository == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("gerenciaRepo");
                    gerenciaAppRepository = null;
                }
                this.label = 1;
                obj = gerenciaAppRepository.getBannerUrls(this.$deviceIdShort, this);
                if (obj == coroutine_suspended) {
                    return coroutine_suspended;
                }
            } else {
                if (i != 1) {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                ResultKt.throwOnFailure(obj);
            }
            return (List) obj;
        } catch (Exception e) {
            Log.e("BannerDebug", "Erro ao carregar banners: " + e.getMessage(), e);
            return CollectionsKt.emptyList();
        }
    }
}

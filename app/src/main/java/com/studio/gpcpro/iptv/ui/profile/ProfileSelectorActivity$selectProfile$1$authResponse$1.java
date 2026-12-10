package com.studio.gpcpro.iptv.ui.profile;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.studio.gpcpro.WebPlayerApplication;
import com.studio.gpcpro.iptv.model.UserProfile;
import com.studio.gpcpro.iptv.model.XtreamAuthResponse;
import com.studio.gpcpro.iptv.util.GuimProfileSync;
import kotlin.Metadata;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlinx.coroutines.CoroutineScope;

/* JADX INFO: compiled from: ProfileSelectorActivity.kt */
/* JADX INFO: loaded from: classes3.dex */
@DebugMetadata(c = "com.studio.gpcpro.iptv.ui.profile.ProfileSelectorActivity$selectProfile$1$authResponse$1", f = "ProfileSelectorActivity.kt", i = {}, l = {359}, m = "invokeSuspend", n = {}, s = {})
final class ProfileSelectorActivity$selectProfile$1$authResponse$1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super XtreamAuthResponse>, Object> {
    final /* synthetic */ UserProfile $profile;
    int label;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    ProfileSelectorActivity$selectProfile$1$authResponse$1(UserProfile userProfile, Continuation<? super ProfileSelectorActivity$selectProfile$1$authResponse$1> continuation) {
        super(2, (Continuation) continuation);
        this.$profile = userProfile;
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
        return (Continuation) new ProfileSelectorActivity$selectProfile$1$authResponse$1(this.$profile, (Continuation) continuation);
    }

    @Override // kotlin.jvm.functions.Function2
    public final Object invoke(CoroutineScope coroutineScope, Continuation<? super XtreamAuthResponse> continuation) {
        return ((ProfileSelectorActivity$selectProfile$1$authResponse$1) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Object invokeSuspend(Object obj) {
        IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i = this.label;
        if (i == 0) {
            ResultKt.throwOnFailure(obj);
            try {
                return GuimProfileSync.authenticateProfileWithFallback(WebPlayerApplication.appContext, this.$profile);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        if (i != 1) {
            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }
        ResultKt.throwOnFailure(obj);
        return obj;
    }
}

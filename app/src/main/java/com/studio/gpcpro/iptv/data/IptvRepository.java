package com.studio.gpcpro.iptv.data;

import android.util.Base64;
import androidx.constraintlayout.widget.ConstraintLayout;
import com.studio.gpcpro.iptv.api.ApiClient;
import com.studio.gpcpro.iptv.api.XtreamService;
import com.studio.gpcpro.iptv.model.Category;
import com.studio.gpcpro.iptv.model.EpgListings;
import com.studio.gpcpro.iptv.model.EpgProgram;
import com.studio.gpcpro.iptv.model.LiveStream;
import com.studio.gpcpro.iptv.model.SeriesInfo;
import com.studio.gpcpro.iptv.model.SeriesItem;
import com.studio.gpcpro.iptv.model.VodInfo;
import com.studio.gpcpro.iptv.model.VodStream;
import com.studio.gpcpro.iptv.model.XtreamAuthResponse;
import com.studio.gpcpro.iptv.ui.home.HomeActivity$updateUI$$inlined$sortedByDescending$1;
import com.studio.gpcpro.iptv.utils.DnsFallbackManager;
import com.studio.gpcpro.iptv.utils.StreamFormatHelper;
import java.util.ArrayList;
import java.util.List;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Metadata;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: IptvRepository.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class IptvRepository {
    public static List<SeriesItem> cachedSeries;
    public static List<VodStream> cachedVodStreams;
    private final SessionManager session;

    /* JADX INFO: renamed from: xtreamService$delegate, reason: from kotlin metadata */
    private final Lazy xtreamService;

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.data.IptvRepository$getSeries$1, reason: invalid class name */
    /* JADX INFO: compiled from: IptvRepository.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    @DebugMetadata(c = "com.studio.gpcpro.iptv.data.IptvRepository", f = "IptvRepository.kt", i = {}, l = {70}, m = "getSeries", n = {}, s = {})
    final class AnonymousClass1 extends ContinuationImpl {
        int label;
        /* synthetic */ Object result;

        AnonymousClass1(Continuation<? super AnonymousClass1> continuation) {
            super((Continuation) continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Integer.MIN_VALUE;
            return IptvRepository.this.getSeries(this);
        }
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.data.IptvRepository$getShortEpg$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: IptvRepository.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    @DebugMetadata(c = "com.studio.gpcpro.iptv.data.IptvRepository", f = "IptvRepository.kt", i = {0}, l = {106}, m = "getShortEpg", n = {"this"}, s = {"L$0"})
    final class C00701 extends ContinuationImpl {
        Object L$0;
        int label;
        /* synthetic */ Object result;

        C00701(Continuation<? super C00701> continuation) {
            super((Continuation) continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Integer.MIN_VALUE;
            return IptvRepository.this.getShortEpg(0, 0, this);
        }
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.data.IptvRepository$getVodStreams$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: IptvRepository.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    @DebugMetadata(c = "com.studio.gpcpro.iptv.data.IptvRepository", f = "IptvRepository.kt", i = {}, l = {50}, m = "getVodStreams", n = {}, s = {})
    final class C00711 extends ContinuationImpl {
        int label;
        /* synthetic */ Object result;

        C00711(Continuation<? super C00711> continuation) {
            super((Continuation) continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Integer.MIN_VALUE;
            return IptvRepository.this.getVodStreams(this);
        }
    }

    public IptvRepository(SessionManager session) {
        Intrinsics.checkNotNullParameter(session, "session");
        this.session = session;
        this.xtreamService = LazyKt.lazy(new Function0<XtreamService>() { // from class: com.studio.gpcpro.iptv.data.IptvRepository$xtreamService$2
            

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // kotlin.jvm.functions.Function0
            public final XtreamService invoke() {
                return ApiClient.INSTANCE.createXtreamService(IptvRepository.this.session.getServerUrl());
            }
        });
    }

    private final XtreamService getXtreamService() {
        return (XtreamService) this.xtreamService.getValue();
    }

    private final String getUser() {
        return this.session.getUsername();
    }

    private final String getPass() {
        return this.session.getPassword();
    }

    public final Object authenticate(String str, String str2, String str3, Continuation<? super XtreamAuthResponse> continuation) {
        return ApiClient.INSTANCE.createXtreamService(str).authenticate(str2, str3, continuation);
    }

    public final Object getLiveCategories(Continuation<? super List<Category>> continuation) {
        return XtreamService.DefaultImpls.getLiveCategories$default(getXtreamService(), getUser(), getPass(), null, continuation, 4, null);
    }

    public final Object getLiveStreams(Continuation<? super List<LiveStream>> continuation) {
        return XtreamService.DefaultImpls.getLiveStreams$default(getXtreamService(), getUser(), getPass(), null, continuation, 4, null);
    }

    public final Object getLiveStreamsByCategory(String str, Continuation<? super List<LiveStream>> continuation) {
        return XtreamService.DefaultImpls.getLiveStreamsByCategory$default(getXtreamService(), getUser(), getPass(), null, str, continuation, 4, null);
    }

    public final Object getVodCategories(Continuation<? super List<Category>> continuation) {
        return XtreamService.DefaultImpls.getVodCategories$default(getXtreamService(), getUser(), getPass(), null, continuation, 4, null);
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0014  */
    public final Object getVodStreams(Continuation<? super List<VodStream>> continuation) {
        C00711 c00711;
        if (continuation instanceof C00711) {
            c00711 = (C00711) continuation;
            if ((c00711.label & Integer.MIN_VALUE) != 0) {
                c00711.label -= Integer.MIN_VALUE;
            } else {
                c00711 = new C00711((Continuation) continuation);
            }
        } else {
            c00711 = new C00711((Continuation) continuation);
        }
        C00711 c00712 = c00711;
        Object vodStreams$default = c00712.result;
        Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i = c00712.label;
        if (i == 0) {
            ResultKt.throwOnFailure(vodStreams$default);
            List<VodStream> list = cachedVodStreams;
            if (list != null) {
                return new ArrayList(list);
            }
            XtreamService xtreamService = getXtreamService();
            String user = getUser();
            String pass = getPass();
            c00712.label = 1;
            vodStreams$default = XtreamService.DefaultImpls.getVodStreams$default(xtreamService, user, pass, null, c00712, 4, null);
            if (vodStreams$default == coroutine_suspended) {
                return coroutine_suspended;
            }
        } else {
            if (i != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(vodStreams$default);
        }
        List<VodStream> listSortedWith = CollectionsKt.sortedWith((List) vodStreams$default, new HomeActivity$updateUI$$inlined$sortedByDescending$1());
        cachedVodStreams = listSortedWith;
        return new ArrayList(listSortedWith);
    }

    public final Object getVodStreamsByCategory(String str, Continuation<? super List<VodStream>> continuation) {
        List<VodStream> list = cachedVodStreams;
        if (list == null) {
            return CollectionsKt.sortedWith((List) XtreamService.DefaultImpls.getVodStreamsByCategory$default(getXtreamService(), getUser(), getPass(), null, str, continuation, 4, null), new HomeActivity$updateUI$$inlined$sortedByDescending$1());
        }
        ArrayList arrayList = new ArrayList();
        for (Object obj : list) {
            if (Intrinsics.areEqual(((VodStream) obj).getCategoryId(), str)) {
                arrayList.add(obj);
            }
        }
        return CollectionsKt.sortedWith(arrayList, new HomeActivity$updateUI$$inlined$sortedByDescending$1());
    }

    public final Object getSeriesCategories(Continuation<? super List<Category>> continuation) {
        return XtreamService.DefaultImpls.getSeriesCategories$default(getXtreamService(), getUser(), getPass(), null, continuation, 4, null);
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0014  */
    public final Object getSeries(Continuation<? super List<SeriesItem>> continuation) {
        AnonymousClass1 anonymousClass1;
        if (continuation instanceof AnonymousClass1) {
            anonymousClass1 = (AnonymousClass1) continuation;
            if ((anonymousClass1.label & Integer.MIN_VALUE) != 0) {
                anonymousClass1.label -= Integer.MIN_VALUE;
            } else {
                anonymousClass1 = new AnonymousClass1((Continuation) continuation);
            }
        } else {
            anonymousClass1 = new AnonymousClass1((Continuation) continuation);
        }
        AnonymousClass1 anonymousClass2 = anonymousClass1;
        Object series$default = anonymousClass2.result;
        Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i = anonymousClass2.label;
        if (i == 0) {
            ResultKt.throwOnFailure(series$default);
            List<SeriesItem> list = cachedSeries;
            if (list != null) {
                return new ArrayList(list);
            }
            XtreamService xtreamService = getXtreamService();
            String user = getUser();
            String pass = getPass();
            anonymousClass2.label = 1;
            series$default = XtreamService.DefaultImpls.getSeries$default(xtreamService, user, pass, null, anonymousClass2, 4, null);
            if (series$default == coroutine_suspended) {
                return coroutine_suspended;
            }
        } else {
            if (i != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(series$default);
        }
        List<SeriesItem> list2 = (List) series$default;
        cachedSeries = list2;
        return new ArrayList(list2);
    }

    public final Object getSeriesByCategory(String str, Continuation<? super List<SeriesItem>> continuation) {
        List<SeriesItem> list = cachedSeries;
        if (list == null) {
            return XtreamService.DefaultImpls.getSeriesByCategory$default(getXtreamService(), getUser(), getPass(), null, str, continuation, 4, null);
        }
        ArrayList arrayList = new ArrayList();
        for (Object obj : list) {
            if (Intrinsics.areEqual(((SeriesItem) obj).getCategoryId(), str)) {
                arrayList.add(obj);
            }
        }
        return arrayList;
    }

    public final Object getVodInfo(int i, Continuation<? super VodInfo> continuation) {
        return XtreamService.DefaultImpls.getVodInfo$default(getXtreamService(), getUser(), getPass(), null, i, continuation, 4, null);
    }

    public final Object getSeriesInfo(int i, Continuation<? super SeriesInfo> continuation) {
        return XtreamService.DefaultImpls.getSeriesInfo$default(getXtreamService(), getUser(), getPass(), null, i, continuation, 4, null);
    }

    public final String buildVodStreamUrl(int streamId, String containerExtension) {
        Intrinsics.checkNotNullParameter(containerExtension, "containerExtension");
        return DnsFallbackManager.resolveUrl(StringsKt.trimEnd(this.session.getServerUrl(), '/') + "/movie/" + getUser() + "/" + getPass() + "/" + streamId + "." + containerExtension);
    }

    public final String buildSeriesStreamUrl(String episodeId, String containerExtension) {
        Intrinsics.checkNotNullParameter(episodeId, "episodeId");
        Intrinsics.checkNotNullParameter(containerExtension, "containerExtension");
        return DnsFallbackManager.resolveUrl(StringsKt.trimEnd(this.session.getServerUrl(), '/') + "/series/" + getUser() + "/" + getPass() + "/" + episodeId + "." + containerExtension);
    }

    public static /* synthetic */ Object getShortEpg$default(IptvRepository iptvRepository, int i, int i2, Continuation continuation, int i3, Object obj) {
        if ((i3 & 2) != 0) {
            i2 = 10;
        }
        return iptvRepository.getShortEpg(i, i2, continuation);
    }

    /* JADX WARN: Code duplicated, block: B:15:0x002f  */
    public final Object getShortEpg(int i, int i2, Continuation<? super List<EpgProgram>> continuation) {
        C00701 c00701;
        IptvRepository iptvRepository;
        String serverUrl;
        SessionManager sessionManager = this.session;
        if (sessionManager != null && (serverUrl = sessionManager.getServerUrl()) != null && serverUrl.contains("power")) {
            return CollectionsKt.emptyList();
        }
        if (continuation instanceof C00701) {
            c00701 = (C00701) continuation;
            if ((c00701.label & Integer.MIN_VALUE) != 0) {
                c00701.label -= Integer.MIN_VALUE;
            } else {
                c00701 = new C00701((Continuation) continuation);
            }
        } else {
            c00701 = new C00701((Continuation) continuation);
        }
        C00701 c00702 = c00701;
        Object shortEpg$default = c00702.result;
        Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i3 = c00702.label;
        try {
            if (i3 == 0) {
                ResultKt.throwOnFailure(shortEpg$default);
                XtreamService xtreamService = getXtreamService();
                String user = getUser();
                String pass = getPass();
                c00702.L$0 = this;
                c00702.label = 1;
                shortEpg$default = XtreamService.DefaultImpls.getShortEpg$default(xtreamService, user, pass, null, i, i2, c00702, 4, null);
                if (shortEpg$default == coroutine_suspended) {
                    return coroutine_suspended;
                }
                iptvRepository = this;
            } else {
                if (i3 != 1) {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                iptvRepository = (IptvRepository) c00702.L$0;
                ResultKt.throwOnFailure(shortEpg$default);
            }
            List<EpgProgram> epgListings = ((EpgListings) shortEpg$default).getEpgListings();
            if (epgListings == null) {
                epgListings = CollectionsKt.emptyList();
            }
            List<EpgProgram> list = epgListings;
            ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
            for (EpgProgram epgProgram : list) {
                String title = epgProgram.getTitle();
                String strDecodeBase64 = title != null ? iptvRepository.decodeBase64(title) : null;
                String description = epgProgram.getDescription();
                arrayList.add(epgProgram.copy((4027 & 1) != 0 ? epgProgram.id : null, (4027 & 2) != 0 ? epgProgram.epgId : null, (4027 & 4) != 0 ? epgProgram.title : strDecodeBase64, (4027 & 8) != 0 ? epgProgram.lang : null, (4027 & 16) != 0 ? epgProgram.start : null, (4027 & 32) != 0 ? epgProgram.end : null, (4027 & 64) != 0 ? epgProgram.description : description != null ? iptvRepository.decodeBase64(description) : null, (4027 & 128) != 0 ? epgProgram.channelId : null, (4027 & 256) != 0 ? epgProgram.startTimestamp : null, (4027 & 512) != 0 ? epgProgram.stopTimestamp : null, (4027 & 1024) != 0 ? epgProgram.nowPlaying : null, (4027 & 2048) != 0 ? epgProgram.hasArchive : null));
            }
            return arrayList;
        } catch (Exception unused) {
            return CollectionsKt.emptyList();
        }
    }

    private final String decodeBase64(String str) {
        try {
            byte[] bArrDecode = Base64.decode(str, 0);
            Intrinsics.checkNotNullExpressionValue(bArrDecode, "decode(...)");
            return new String(bArrDecode, Charsets.UTF_8);
        } catch (Exception unused) {
            return str;
        }
    }

    public final String buildStreamUrl(int streamId) {
        String strTrimEnd = StringsKt.trimEnd(this.session.getServerUrl(), '/');
        String user = getUser();
        return DnsFallbackManager.resolveUrl(strTrimEnd + "/live/" + user + "/" + getPass() + "/" + streamId + StreamFormatHelper.getLiveStreamExtension(user));
    }
}

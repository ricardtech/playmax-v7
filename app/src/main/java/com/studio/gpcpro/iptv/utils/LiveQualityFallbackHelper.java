package com.studio.gpcpro.iptv.utils;

import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import com.studio.gpcpro.iptv.ui.live.LivePlayerActivity;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/* JADX INFO: loaded from: classes3.dex */
public final class LiveQualityFallbackHelper {
    private static final long BUFFER_TIMEOUT_MS = 9000;
    private static Runnable pendingRunnable;
    private static final Set<Integer> FAILED_STREAM_IDS = Collections.synchronizedSet(new HashSet());
    private static final Handler BUFFER_HANDLER = new Handler(Looper.getMainLooper());

    public static void cancelBufferingWatchdog() {
        Runnable runnable = pendingRunnable;
        if (runnable != null) {
            BUFFER_HANDLER.removeCallbacks(runnable);
            pendingRunnable = null;
        }
    }

    public static void resetSession() {
        cancelBufferingWatchdog();
        FAILED_STREAM_IDS.clear();
    }

    public static void scheduleBufferingWatchdog(final LivePlayerActivity livePlayerActivity) {
        List<LiveChannelCatalog.ChannelEntry> listFindSiblingChannels;
        cancelBufferingWatchdog();
        if (livePlayerActivity == null || livePlayerActivity.isFinishing() || !ChannelGroupPrefs.isAutoFallbackEnabled(livePlayerActivity) || (listFindSiblingChannels = LiveChannelCatalog.findSiblingChannels(livePlayerActivity.getStreamId(), livePlayerActivity.getChannelName(), "")) == null || listFindSiblingChannels.size() <= 1) {
            return;
        }
        Runnable runnable = new Runnable() { // from class: com.studio.gpcpro.iptv.utils.LiveQualityFallbackHelper.1
            @Override // java.lang.Runnable
            public void run() {
                LiveQualityFallbackHelper.tryFallback(livePlayerActivity, "buffering");
            }
        };
        pendingRunnable = runnable;
        BUFFER_HANDLER.postDelayed(runnable, BUFFER_TIMEOUT_MS);
    }

    public static boolean tryFallback(LivePlayerActivity livePlayerActivity, String str) {
        String strBuildSiblingUrl;
        cancelBufferingWatchdog();
        if (livePlayerActivity == null || livePlayerActivity.isFinishing() || livePlayerActivity.isDestroyed() || !ChannelGroupPrefs.isAutoFallbackEnabled(livePlayerActivity)) {
            return false;
        }
        int streamId = livePlayerActivity.getStreamId();
        String streamUrl = livePlayerActivity.getStreamUrl();
        String channelName = livePlayerActivity.getChannelName();
        if (streamId <= 0 || streamUrl == null || streamUrl.isEmpty()) {
            return false;
        }
        FAILED_STREAM_IDS.add(Integer.valueOf(streamId));
        List<LiveChannelCatalog.ChannelEntry> listFindSiblingChannels = LiveChannelCatalog.findSiblingChannels(streamId, channelName, "");
        if (listFindSiblingChannels == null || listFindSiblingChannels.size() <= 1) {
            return false;
        }
        int iCalculateQualityRank = LiveChannelCatalog.calculateQualityRank(channelName);
        LiveChannelCatalog.ChannelEntry channelEntry = null;
        LiveChannelCatalog.ChannelEntry channelEntry2 = null;
        for (LiveChannelCatalog.ChannelEntry channelEntry3 : listFindSiblingChannels) {
            int i = channelEntry3.streamId;
            if (i != streamId) {
                if (!FAILED_STREAM_IDS.contains(Integer.valueOf(i))) {
                    if (channelEntry2 == null) {
                        channelEntry2 = channelEntry3;
                    }
                    if (channelEntry3.qualityRank < iCalculateQualityRank && channelEntry == null) {
                        channelEntry = channelEntry3;
                    }
                }
            }
        }
        if (channelEntry == null) {
            channelEntry = channelEntry2;
        }
        if (channelEntry == null || (strBuildSiblingUrl = LiveChannelCatalog.buildSiblingUrl(streamUrl, streamId, channelEntry.streamId)) == null || strBuildSiblingUrl.isEmpty()) {
            return false;
        }
        Toast.makeText(livePlayerActivity, "⚡ Instabilidade: mudando para " + channelEntry.qualityLabel, 1).show();
        livePlayerActivity.switchLiveStream(strBuildSiblingUrl, channelEntry.streamId, channelEntry.name);
        return true;
    }
}

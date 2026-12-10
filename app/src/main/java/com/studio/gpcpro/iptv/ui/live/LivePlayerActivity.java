package com.studio.gpcpro.iptv.ui.live;

import android.app.UiModeManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.NotificationCompat;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.LifecycleOwnerKt;
import androidx.media3.common.AudioAttributes;
import androidx.media3.common.DeviceInfo;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MediaMetadata;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.PlaybackParameters;
import androidx.media3.common.Player;
import androidx.media3.common.Timeline;
import androidx.media3.common.TrackSelectionParameters;
import androidx.media3.common.Tracks;
import androidx.media3.common.VideoSize;
import androidx.media3.common.text.CueGroup;
import androidx.media3.exoplayer.ExoPlayer;
import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestBuilder;
import com.studio.gpcpro.R;
import com.studio.gpcpro.WebPlayerApplication$$ExternalSyntheticApiModelOutline0;
import com.studio.gpcpro.databinding.ActivityLivePlayerBinding;
import com.studio.gpcpro.iptv.data.IptvRepository;
import com.studio.gpcpro.iptv.data.SessionManager;
import com.studio.gpcpro.iptv.model.EpgProgram;
import com.studio.gpcpro.iptv.ui.BaseActivity;
import com.studio.gpcpro.iptv.utils.CustomDnsResolver;
import com.studio.gpcpro.iptv.utils.LivePlayerConfigHelper;
import com.studio.gpcpro.iptv.utils.LiveQualityDialog;
import com.studio.gpcpro.iptv.utils.LiveQualityFallbackHelper;
import com.studio.gpcpro.iptv.utils.PlayerHeartbeatHelper;
import com.studio.gpcpro.iptv.utils.PlayerStatsHelper;
import com.studio.gpcpro.iptv.utils.ScreenKeepAliveManager;
import com.studio.gpcpro.telemetry.AptabaseClient;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import kotlin.Metadata;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Dispatchers;

/* JADX INFO: compiled from: LivePlayerActivity.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class LivePlayerActivity extends BaseActivity {
    public ActivityLivePlayerBinding binding;
    private final Runnable clockUpdateRunnable;
    private final SimpleDateFormat epgDisplayFormat;
    private final SimpleDateFormat epgParseFormat;
    public ExoPlayer exoPlayer;
    private final Runnable hideOverlayRunnable;
    public boolean overlayVisible;
    public IptvRepository repository;
    public int streamId;
    public String streamUrl = "";
    public String channelName = "";
    public String channelIcon = "";
    public String channelNum = "";
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final SimpleDateFormat clockFormat = new SimpleDateFormat("HH:mm", new Locale("pt", "BR"));

    private static /* synthetic */ void getClockFormat$annotations() {
    }

    private static /* synthetic */ void getEpgDisplayFormat$annotations() {
    }

    private static /* synthetic */ void getEpgParseFormat$annotations() {
    }

    public final String getChannelName() {
        return this.channelName;
    }

    public final int getStreamId() {
        return this.streamId;
    }

    public final String getStreamUrl() {
        return this.streamUrl;
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStop() {
        super.onStop();
        com.studio.gpcpro.iptv.utils.PlayerHeartbeatHelper.stopPlaying(this);
        ExoPlayer exoPlayer = this.exoPlayer;
        if (exoPlayer != null) {
            exoPlayer.pause();
            exoPlayer.stop();
        }
    }

    @Override // android.app.Activity
    protected void onUserLeaveHint() {
        super.onUserLeaveHint();
        if (Build.VERSION.SDK_INT >= 26) {
            enterPictureInPictureMode(WebPlayerApplication$$ExternalSyntheticApiModelOutline0.m456m().build());
        }
    }

    public final void switchLiveStream(String str, int i, String str2) {
        if (str == null || str.isEmpty()) {
            return;
        }
        this.streamUrl = str;
        this.streamId = i;
        if (str2 != null && !str2.isEmpty()) {
            this.channelName = str2;
        }
        String str3 = this.channelName;
        PlayerHeartbeatHelper.setLivePlaying(this, str3);
        AptabaseClient.trackChannelPlay(str3, String.valueOf(this.streamId), "Live");
        ActivityLivePlayerBinding activityLivePlayerBinding = this.binding;
        if (activityLivePlayerBinding != null) {
            activityLivePlayerBinding.tvChannelName.setText(str3);
            activityLivePlayerBinding.progressLoading.setVisibility(0);
        }
        TextView textView = (TextView) findViewById(R.id.tvResolutionBadge);
        if (textView != null) {
            PlayerStatsHelper.inferResolutionFromName(textView, str3);
        }
        MediaItem mediaItemFromUri = MediaItem.fromUri(Uri.parse(CustomDnsResolver.resolveStreamUrl(this, str)));
        ExoPlayer exoPlayer = this.exoPlayer;
        if (exoPlayer != null) {
            exoPlayer.setMediaItem(mediaItemFromUri);
            exoPlayer.prepare();
            exoPlayer.setPlayWhenReady(true);
            exoPlayer.play();
        }
    }

    /* JADX WARN: Type inference failed for: r0v6, types: [com.studio.gpcpro.iptv.ui.live.LivePlayerActivity$clockUpdateRunnable$1] */
    public LivePlayerActivity() {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", new Locale("pt", "BR"));
        simpleDateFormat.setTimeZone(TimeZone.getDefault());
        this.epgParseFormat = simpleDateFormat;
        this.epgDisplayFormat = new SimpleDateFormat("HH:mm", new Locale("pt", "BR"));
        this.hideOverlayRunnable = new Runnable() { // from class: com.studio.gpcpro.iptv.ui.live.LivePlayerActivity$$ExternalSyntheticLambda5
            @Override // java.lang.Runnable
            public final void run() {
                LivePlayerActivity.hideOverlayRunnable$lambda$1(LivePlayerActivity.this);
            }
        };
        this.clockUpdateRunnable = new Runnable() { // from class: com.studio.gpcpro.iptv.ui.live.LivePlayerActivity$clockUpdateRunnable$1
            @Override // java.lang.Runnable
            public void run() {
                ActivityLivePlayerBinding activityLivePlayerBinding = LivePlayerActivity.this.binding;
                if (activityLivePlayerBinding == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    activityLivePlayerBinding = null;
                }
                activityLivePlayerBinding.tvClock.setText(LivePlayerActivity.this.clockFormat.format(new Date()));
                LivePlayerActivity.this.handler.postDelayed(this, 30000L);
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void hideOverlayRunnable$lambda$1(LivePlayerActivity this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.hideOverlay();
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window window = getWindow();
        window.setFlags(1024, 1024);
        window.getDecorView().setSystemUiVisibility(5894);
        ScreenKeepAliveManager.INSTANCE.activate(this);
        ActivityLivePlayerBinding activityLivePlayerBindingInflate = ActivityLivePlayerBinding.inflate(getLayoutInflater());
        Intrinsics.checkNotNullExpressionValue(activityLivePlayerBindingInflate, "inflate(...)");
        this.binding = activityLivePlayerBindingInflate;
        if (activityLivePlayerBindingInflate == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLivePlayerBindingInflate = null;
        }
        setContentView(activityLivePlayerBindingInflate.getRoot());
        String stringExtra = getIntent().getStringExtra(LiveChannelsActivity.EXTRA_STREAM_URL);
        if (stringExtra == null) {
            stringExtra = "";
        }
        this.streamUrl = stringExtra;
        this.streamId = getIntent().getIntExtra("stream_id", 0);
        String stringExtra2 = getIntent().getStringExtra("stream_name");
        if (stringExtra2 == null) {
            stringExtra2 = "";
        }
        this.channelName = stringExtra2;
        String stringExtra3 = getIntent().getStringExtra("stream_icon");
        if (stringExtra3 == null) {
            stringExtra3 = "";
        }
        this.channelIcon = stringExtra3;
        String stringExtra4 = getIntent().getStringExtra(LiveChannelsActivity.EXTRA_STREAM_NUM);
        this.channelNum = stringExtra4 != null ? stringExtra4 : "";
        this.repository = new IptvRepository(new SessionManager(this));
        setupUI();
        setupListeners();
        startPlayback();
        loadEpgInfo();
    }

    public final void setupUI() {
        String str;
        ActivityLivePlayerBinding activityLivePlayerBinding = this.binding;
        ActivityLivePlayerBinding activityLivePlayerBinding2 = null;
        if (activityLivePlayerBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLivePlayerBinding = null;
        }
        activityLivePlayerBinding.tvChannelName.setText(this.channelName);
        TextView textView = (TextView) findViewById(R.id.tvResolutionBadge);
        if (textView != null) {
            PlayerStatsHelper.inferResolutionFromName(textView, this.channelName);
            textView.setClickable(true);
            textView.setFocusable(true);
            textView.setOnClickListener(new LiveQualityDialog.BadgeClickListener(this));
        }
        TextView textView2 = (TextView) findViewById(R.id.tvBitrateBadge);
        if (textView2 != null) {
            PlayerStatsHelper.startBitrateMonitor(textView2);
        }
        AptabaseClient.trackChannelPlay(this.channelName, String.valueOf(this.streamId), "Live");
        ActivityLivePlayerBinding activityLivePlayerBinding3 = this.binding;
        if (activityLivePlayerBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLivePlayerBinding3 = null;
        }
        TextView textView3 = activityLivePlayerBinding3.tvChannelNumber;
        if (!StringsKt.isBlank(this.channelNum)) {
            str = "Canal " + this.channelNum;
        } else {
            str = "";
        }
        textView3.setText(str);
        ActivityLivePlayerBinding activityLivePlayerBinding4 = this.binding;
        if (activityLivePlayerBinding4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLivePlayerBinding4 = null;
        }
        activityLivePlayerBinding4.tvClock.setText(this.clockFormat.format(new Date()));
        ActivityLivePlayerBinding activityLivePlayerBinding5 = this.binding;
        if (activityLivePlayerBinding5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLivePlayerBinding5 = null;
        }
        activityLivePlayerBinding5.playerView.setUseController(false);
        ActivityLivePlayerBinding activityLivePlayerBinding6 = this.binding;
        if (activityLivePlayerBinding6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLivePlayerBinding6 = null;
        }
        activityLivePlayerBinding6.playerView.setResizeMode(4);
        Object systemService = getSystemService("uimode");
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.app.UiModeManager");
        if (((UiModeManager) systemService).getCurrentModeType() == 4) {
            ActivityLivePlayerBinding activityLivePlayerBinding7 = this.binding;
            if (activityLivePlayerBinding7 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                activityLivePlayerBinding7 = null;
            }
            activityLivePlayerBinding7.btnPip.setVisibility(8);
        }
        RequestBuilder requestBuilderError = Glide.with((FragmentActivity) this).load(this.channelIcon).placeholder(R.drawable.ic_channels).error(R.drawable.ic_channels);
        ActivityLivePlayerBinding activityLivePlayerBinding8 = this.binding;
        if (activityLivePlayerBinding8 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            activityLivePlayerBinding2 = activityLivePlayerBinding8;
        }
        requestBuilderError.into(activityLivePlayerBinding2.imgChannelLogo);
        this.handler.post(this.clockUpdateRunnable);
    }

    public final void setupListeners() {
        ActivityLivePlayerBinding activityLivePlayerBinding = this.binding;
        ActivityLivePlayerBinding activityLivePlayerBinding2 = null;
        if (activityLivePlayerBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLivePlayerBinding = null;
        }
        activityLivePlayerBinding.playerView.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.live.LivePlayerActivity$$ExternalSyntheticLambda6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                LivePlayerActivity.setupListeners$lambda$2(LivePlayerActivity.this, view);
            }
        });
        ActivityLivePlayerBinding activityLivePlayerBinding3 = this.binding;
        if (activityLivePlayerBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLivePlayerBinding3 = null;
        }
        activityLivePlayerBinding3.btnClose.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.live.LivePlayerActivity$$ExternalSyntheticLambda7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                LivePlayerActivity.setupListeners$lambda$3(LivePlayerActivity.this, view);
            }
        });
        ActivityLivePlayerBinding activityLivePlayerBinding4 = this.binding;
        if (activityLivePlayerBinding4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLivePlayerBinding4 = null;
        }
        activityLivePlayerBinding4.btnChannelList.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.live.LivePlayerActivity$$ExternalSyntheticLambda8
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                LivePlayerActivity.setupListeners$lambda$4(LivePlayerActivity.this, view);
            }
        });
        ActivityLivePlayerBinding activityLivePlayerBinding5 = this.binding;
        if (activityLivePlayerBinding5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLivePlayerBinding5 = null;
        }
        activityLivePlayerBinding5.btnAspectRatio.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.live.LivePlayerActivity$$ExternalSyntheticLambda9
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                LivePlayerActivity.setupListeners$lambda$5(LivePlayerActivity.this, view);
            }
        });
        ActivityLivePlayerBinding activityLivePlayerBinding6 = this.binding;
        if (activityLivePlayerBinding6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLivePlayerBinding6 = null;
        }
        activityLivePlayerBinding6.btnPip.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.live.LivePlayerActivity$$ExternalSyntheticLambda10
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                LivePlayerActivity.setupListeners$lambda$6(LivePlayerActivity.this, view);
            }
        });
        View.OnFocusChangeListener onFocusChangeListener = new View.OnFocusChangeListener() { // from class: com.studio.gpcpro.iptv.ui.live.LivePlayerActivity$$ExternalSyntheticLambda4
            @Override // android.view.View.OnFocusChangeListener
            public final void onFocusChange(View view, boolean z) {
                LivePlayerActivity.setupListeners$lambda$7(LivePlayerActivity.this, view, z);
            }
        };
        ActivityLivePlayerBinding activityLivePlayerBinding7 = this.binding;
        if (activityLivePlayerBinding7 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLivePlayerBinding7 = null;
        }
        activityLivePlayerBinding7.btnAspectRatio.setOnFocusChangeListener(onFocusChangeListener);
        ActivityLivePlayerBinding activityLivePlayerBinding8 = this.binding;
        if (activityLivePlayerBinding8 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLivePlayerBinding8 = null;
        }
        activityLivePlayerBinding8.btnPip.setOnFocusChangeListener(onFocusChangeListener);
        ActivityLivePlayerBinding activityLivePlayerBinding9 = this.binding;
        if (activityLivePlayerBinding9 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLivePlayerBinding9 = null;
        }
        activityLivePlayerBinding9.btnChannelList.setOnFocusChangeListener(onFocusChangeListener);
        ActivityLivePlayerBinding activityLivePlayerBinding10 = this.binding;
        if (activityLivePlayerBinding10 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            activityLivePlayerBinding2 = activityLivePlayerBinding10;
        }
        activityLivePlayerBinding2.btnClose.setOnFocusChangeListener(onFocusChangeListener);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupListeners$lambda$2(LivePlayerActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.toggleOverlay();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupListeners$lambda$3(LivePlayerActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.finish();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupListeners$lambda$4(LivePlayerActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.finish();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupListeners$lambda$5(LivePlayerActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        ActivityLivePlayerBinding activityLivePlayerBinding = this$0.binding;
        ActivityLivePlayerBinding activityLivePlayerBinding2 = null;
        if (activityLivePlayerBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLivePlayerBinding = null;
        }
        int resizeMode = activityLivePlayerBinding.playerView.getResizeMode();
        ActivityLivePlayerBinding activityLivePlayerBinding3 = this$0.binding;
        if (activityLivePlayerBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            activityLivePlayerBinding2 = activityLivePlayerBinding3;
        }
        activityLivePlayerBinding2.playerView.setResizeMode(resizeMode == 0 ? 4 : 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupListeners$lambda$6(LivePlayerActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if (Build.VERSION.SDK_INT >= 26) {
            this$0.enterPictureInPictureMode(WebPlayerApplication$$ExternalSyntheticApiModelOutline0.m456m().build());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupListeners$lambda$7(LivePlayerActivity this$0, View view, boolean z) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if (z) {
            this$0.handler.removeCallbacks(this$0.hideOverlayRunnable);
            this$0.handler.postDelayed(this$0.hideOverlayRunnable, 5000L);
        }
    }

    /* JADX WARN: Code duplicated, block: B:10:0x0010  */
    /* JADX WARN: Code duplicated, block: B:12:0x0017  */
    /* JADX WARN: Code duplicated, block: B:8:0x000c  */
    @Override // androidx.appcompat.app.AppCompatActivity, android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        ActivityLivePlayerBinding activityLivePlayerBinding;
        if (keyCode != 4) {
            if (keyCode != 66) {
                switch (keyCode) {
                    case 19:
                    case 20:
                    case 21:
                    case 22:
                    case 23:
                        if (!this.overlayVisible) {
                            showOverlay();
                            activityLivePlayerBinding = this.binding;
                            if (activityLivePlayerBinding == null) {
                                Intrinsics.throwUninitializedPropertyAccessException("binding");
                                activityLivePlayerBinding = null;
                            }
                            activityLivePlayerBinding.btnChannelList.requestFocus();
                            return true;
                        }
                        break;
                }
            } else if (!this.overlayVisible) {
                showOverlay();
                activityLivePlayerBinding = this.binding;
                if (activityLivePlayerBinding == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    activityLivePlayerBinding = null;
                }
                activityLivePlayerBinding.btnChannelList.requestFocus();
                return true;
            }
        } else if (this.overlayVisible) {
            hideOverlay();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    public final void startPlayback() {
        if (StringsKt.isBlank(this.streamUrl)) {
            return;
        }
        PlayerHeartbeatHelper.setLivePlaying(this, this.channelName);
        ActivityLivePlayerBinding activityLivePlayerBinding = null;
        try {
            ActivityLivePlayerBinding activityLivePlayerBinding2 = this.binding;
            if (activityLivePlayerBinding2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                activityLivePlayerBinding2 = null;
            }
            activityLivePlayerBinding2.progressLoading.setVisibility(0);
            MediaItem mediaItemFromUri = MediaItem.fromUri(Uri.parse(CustomDnsResolver.resolveStreamUrl(this, this.streamUrl)));
            ExoPlayer exoPlayerBuildLivePlayer = LivePlayerConfigHelper.buildLivePlayer(this);
            exoPlayerBuildLivePlayer.setMediaItem(mediaItemFromUri);
            exoPlayerBuildLivePlayer.addListener(new Player.Listener() { // from class: com.studio.gpcpro.iptv.ui.live.LivePlayerActivity$startPlayback$1$1
                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onAudioAttributesChanged(AudioAttributes audioAttributes) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onAudioSessionIdChanged(int i) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onAvailableCommandsChanged(Player.Commands commands) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onCues(CueGroup cueGroup) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onCues(List list) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onDeviceInfoChanged(DeviceInfo deviceInfo) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onDeviceVolumeChanged(int i, boolean z) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onEvents(Player player, Player.Events events) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onIsLoadingChanged(boolean z) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onIsPlayingChanged(boolean z) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onLoadingChanged(boolean z) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onMaxSeekToPreviousPositionChanged(long j) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onMediaItemTransition(MediaItem mediaItem, int i) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onMediaMetadataChanged(MediaMetadata mediaMetadata) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onMetadata(androidx.media3.common.Metadata metadata) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onPlayWhenReadyChanged(boolean z, int i) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onPlaybackParametersChanged(PlaybackParameters playbackParameters) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onPlaybackSuppressionReasonChanged(int i) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onPlayerErrorChanged(PlaybackException playbackException) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onPlayerStateChanged(boolean z, int i) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onPlaylistMetadataChanged(MediaMetadata mediaMetadata) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onPositionDiscontinuity(int i) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onPositionDiscontinuity(Player.PositionInfo positionInfo, Player.PositionInfo positionInfo2, int i) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onRenderedFirstFrame() {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onRepeatModeChanged(int i) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onSeekBackIncrementChanged(long j) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onSeekForwardIncrementChanged(long j) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onShuffleModeEnabledChanged(boolean z) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onSkipSilenceEnabledChanged(boolean z) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onSurfaceSizeChanged(int i, int i2) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onTimelineChanged(Timeline timeline, int i) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onTrackSelectionParametersChanged(TrackSelectionParameters trackSelectionParameters) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onTracksChanged(Tracks tracks) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onVideoSizeChanged(VideoSize videoSize) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onVolumeChanged(float f) {
                }

                @Override // androidx.media3.common.Player.Listener
                public void onPlaybackStateChanged(int playbackState) {
                    ActivityLivePlayerBinding activityLivePlayerBinding3 = null;
                    if (playbackState != 1) {
                        if (playbackState == 2) {
                            LivePlayerActivity livePlayerActivity = LivePlayerActivity.this;
                            LiveQualityFallbackHelper.scheduleBufferingWatchdog(livePlayerActivity);
                            ActivityLivePlayerBinding activityLivePlayerBinding4 = livePlayerActivity.binding;
                            if (activityLivePlayerBinding4 == null) {
                                Intrinsics.throwUninitializedPropertyAccessException("binding");
                            } else {
                                activityLivePlayerBinding3 = activityLivePlayerBinding4;
                            }
                            activityLivePlayerBinding3.progressLoading.setVisibility(0);
                            return;
                        }
                        if (playbackState == 3) {
                            ActivityLivePlayerBinding activityLivePlayerBinding5 = LivePlayerActivity.this.binding;
                            if (activityLivePlayerBinding5 == null) {
                                Intrinsics.throwUninitializedPropertyAccessException("binding");
                            } else {
                                activityLivePlayerBinding3 = activityLivePlayerBinding5;
                            }
                            activityLivePlayerBinding3.progressLoading.setVisibility(8);
                            LiveQualityFallbackHelper.cancelBufferingWatchdog();
                            return;
                        }
                        if (playbackState != 4) {
                            return;
                        }
                    }
                    ActivityLivePlayerBinding activityLivePlayerBinding6 = LivePlayerActivity.this.binding;
                    if (activityLivePlayerBinding6 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                    } else {
                        activityLivePlayerBinding3 = activityLivePlayerBinding6;
                    }
                    activityLivePlayerBinding3.progressLoading.setVisibility(8);
                    LiveQualityFallbackHelper.cancelBufferingWatchdog();
                }

                @Override // androidx.media3.common.Player.Listener
                public void onPlayerError(PlaybackException error) {
                    Intrinsics.checkNotNullParameter(error, "error");
                    if (LivePlayerConfigHelper.handleLiveError(LivePlayerActivity.this.exoPlayer, error) || LiveQualityFallbackHelper.tryFallback(LivePlayerActivity.this, "error")) {
                        return;
                    }
                    ActivityLivePlayerBinding activityLivePlayerBinding3 = LivePlayerActivity.this.binding;
                    if (activityLivePlayerBinding3 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        activityLivePlayerBinding3 = null;
                    }
                    activityLivePlayerBinding3.progressLoading.setVisibility(8);
                    Log.e("LivePlayer", "ExoPlayer error: " + error.getMessage(), error);
                }
            });
            exoPlayerBuildLivePlayer.setPlayWhenReady(true);
            exoPlayerBuildLivePlayer.prepare();
            this.exoPlayer = exoPlayerBuildLivePlayer;
            ActivityLivePlayerBinding activityLivePlayerBinding3 = this.binding;
            if (activityLivePlayerBinding3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                activityLivePlayerBinding3 = null;
            }
            activityLivePlayerBinding3.playerView.setPlayer(this.exoPlayer);
        } catch (Exception e) {
            ActivityLivePlayerBinding activityLivePlayerBinding4 = this.binding;
            if (activityLivePlayerBinding4 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
            } else {
                activityLivePlayerBinding = activityLivePlayerBinding4;
            }
            activityLivePlayerBinding.progressLoading.setVisibility(8);
            e.printStackTrace();
        }
    }

    public final void loadEpgInfo() {
        if (this.streamId <= 0) {
            return;
        }
        BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), kotlin.coroutines.EmptyCoroutineContext.INSTANCE, kotlinx.coroutines.CoroutineStart.DEFAULT, new AnonymousClass1(null));
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.live.LivePlayerActivity$loadEpgInfo$1, reason: invalid class name */
    /* JADX INFO: compiled from: LivePlayerActivity.kt */
        @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.live.LivePlayerActivity$loadEpgInfo$1", f = "LivePlayerActivity.kt", i = {}, l = {222}, m = "invokeSuspend", n = {}, s = {})
    final class AnonymousClass1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        int label;

        AnonymousClass1(Continuation<? super AnonymousClass1> continuation) {
            super(2, (Continuation) continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation) LivePlayerActivity.this.new AnonymousClass1((Continuation) continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((AnonymousClass1) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            Object next;
            Date date;
            Date date2;
            Date date3;
            Date date4;
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            ActivityLivePlayerBinding activityLivePlayerBinding = null;
            try {
                if (i == 0) {
                    ResultKt.throwOnFailure(obj);
                    this.label = 1;
                    obj = BuildersKt.withContext(Dispatchers.getIO(), new LivePlayerActivity$loadEpgInfo$1$programs$1(LivePlayerActivity.this, null), this);
                    if (obj == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                } else {
                    if (i != 1) {
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    ResultKt.throwOnFailure(obj);
                }
                Date date5 = new Date();
                LivePlayerActivity livePlayerActivity = LivePlayerActivity.this;
                Iterator it = ((List) obj).iterator();
                while (true) {
                    if (!it.hasNext()) {
                        next = null;
                        break;
                    }
                    next = it.next();
                    EpgProgram epgProgram = (EpgProgram) next;
                    try {
                        date3 = livePlayerActivity.epgParseFormat.parse(epgProgram.getStart());
                    } catch (Exception unused) {
                        date3 = null;
                    }
                    try {
                        date4 = livePlayerActivity.epgParseFormat.parse(epgProgram.getEnd());
                    } catch (Exception unused2) {
                        date4 = null;
                    }
                    if (date3 != null && date4 != null && date5.after(date3) && date5.before(date4)) {
                        break;
                    }
                }
                EpgProgram epgProgram2 = (EpgProgram) next;
                if (epgProgram2 != null) {
                    ActivityLivePlayerBinding activityLivePlayerBinding2 = LivePlayerActivity.this.binding;
                    if (activityLivePlayerBinding2 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        activityLivePlayerBinding2 = null;
                    }
                    activityLivePlayerBinding2.tvProgramTitle.setText(epgProgram2.getTitle());
                    ActivityLivePlayerBinding activityLivePlayerBinding3 = LivePlayerActivity.this.binding;
                    if (activityLivePlayerBinding3 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        activityLivePlayerBinding3 = null;
                    }
                    TextView textView = activityLivePlayerBinding3.tvProgramDescription;
                    String description = epgProgram2.getDescription();
                    textView.setText(description != null ? description : "");
                    try {
                        date = LivePlayerActivity.this.epgParseFormat.parse(epgProgram2.getStart());
                    } catch (Exception unused3) {
                        date = null;
                    }
                    try {
                        date2 = LivePlayerActivity.this.epgParseFormat.parse(epgProgram2.getEnd());
                    } catch (Exception unused4) {
                        date2 = null;
                    }
                    if (date != null && date2 != null) {
                        ActivityLivePlayerBinding activityLivePlayerBinding4 = LivePlayerActivity.this.binding;
                        if (activityLivePlayerBinding4 == null) {
                            Intrinsics.throwUninitializedPropertyAccessException("binding");
                            activityLivePlayerBinding4 = null;
                        }
                        activityLivePlayerBinding4.tvProgramTimeStart.setText(LivePlayerActivity.this.epgDisplayFormat.format(date));
                        ActivityLivePlayerBinding activityLivePlayerBinding5 = LivePlayerActivity.this.binding;
                        if (activityLivePlayerBinding5 == null) {
                            Intrinsics.throwUninitializedPropertyAccessException("binding");
                            activityLivePlayerBinding5 = null;
                        }
                        activityLivePlayerBinding5.tvProgramTimeEnd.setText(LivePlayerActivity.this.epgDisplayFormat.format(date2));
                        long time = date2.getTime() - date.getTime();
                        long time2 = date5.getTime() - date.getTime();
                        if (time > 0) {
                            ActivityLivePlayerBinding activityLivePlayerBinding6 = LivePlayerActivity.this.binding;
                            if (activityLivePlayerBinding6 == null) {
                                Intrinsics.throwUninitializedPropertyAccessException("binding");
                                activityLivePlayerBinding6 = null;
                            }
                            activityLivePlayerBinding6.progressProgram.setProgress((int) ((time2 * ((long) 100)) / time));
                        }
                    }
                } else {
                    ActivityLivePlayerBinding activityLivePlayerBinding7 = LivePlayerActivity.this.binding;
                    if (activityLivePlayerBinding7 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        activityLivePlayerBinding7 = null;
                    }
                    activityLivePlayerBinding7.tvProgramTitle.setText("Sem informação de programa");
                    ActivityLivePlayerBinding activityLivePlayerBinding8 = LivePlayerActivity.this.binding;
                    if (activityLivePlayerBinding8 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        activityLivePlayerBinding8 = null;
                    }
                    activityLivePlayerBinding8.tvProgramDescription.setText("");
                    ActivityLivePlayerBinding activityLivePlayerBinding9 = LivePlayerActivity.this.binding;
                    if (activityLivePlayerBinding9 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        activityLivePlayerBinding9 = null;
                    }
                    activityLivePlayerBinding9.tvProgramTimeStart.setText("");
                    ActivityLivePlayerBinding activityLivePlayerBinding10 = LivePlayerActivity.this.binding;
                    if (activityLivePlayerBinding10 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        activityLivePlayerBinding10 = null;
                    }
                    activityLivePlayerBinding10.tvProgramTimeEnd.setText("");
                    ActivityLivePlayerBinding activityLivePlayerBinding11 = LivePlayerActivity.this.binding;
                    if (activityLivePlayerBinding11 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        activityLivePlayerBinding11 = null;
                    }
                    activityLivePlayerBinding11.progressProgram.setProgress(0);
                }
            } catch (Exception unused5) {
                ActivityLivePlayerBinding activityLivePlayerBinding12 = LivePlayerActivity.this.binding;
                if (activityLivePlayerBinding12 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                } else {
                    activityLivePlayerBinding = activityLivePlayerBinding12;
                }
                activityLivePlayerBinding.tvProgramTitle.setText(LivePlayerActivity.this.channelName);
            }
            return Unit.INSTANCE;
        }
    }

    public final void toggleOverlay() {
        if (this.overlayVisible) {
            hideOverlay();
        } else {
            showOverlay();
        }
    }

    public final void showOverlay() {
        ActivityLivePlayerBinding activityLivePlayerBinding = this.binding;
        ActivityLivePlayerBinding activityLivePlayerBinding2 = null;
        if (activityLivePlayerBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLivePlayerBinding = null;
        }
        activityLivePlayerBinding.overlayContainer.setVisibility(0);
        this.overlayVisible = true;
        this.handler.removeCallbacks(this.hideOverlayRunnable);
        this.handler.postDelayed(this.hideOverlayRunnable, 5000L);
        ActivityLivePlayerBinding activityLivePlayerBinding3 = this.binding;
        if (activityLivePlayerBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            activityLivePlayerBinding2 = activityLivePlayerBinding3;
        }
        activityLivePlayerBinding2.btnChannelList.requestFocus();
    }

    public final void hideOverlay() {
        ActivityLivePlayerBinding activityLivePlayerBinding = this.binding;
        if (activityLivePlayerBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            activityLivePlayerBinding = null;
        }
        activityLivePlayerBinding.overlayContainer.setVisibility(8);
        this.overlayVisible = false;
        this.handler.removeCallbacks(this.hideOverlayRunnable);
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onPause() {
        ExoPlayer exoPlayer;
        super.onPause();
        if ((Build.VERSION.SDK_INT < 24 || !isInPictureInPictureMode()) && (exoPlayer = this.exoPlayer) != null) {
            com.studio.gpcpro.iptv.utils.PlayerHeartbeatHelper.stopPlaying(this);
            exoPlayer.pause();
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        ExoPlayer exoPlayer = this.exoPlayer;
        if (exoPlayer != null) {
            exoPlayer.play();
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        PlayerHeartbeatHelper.stopPlaying(this);
        PlayerStatsHelper.stopBitrateMonitor();
        LiveQualityFallbackHelper.resetSession();
        super.onDestroy();
        ScreenKeepAliveManager.INSTANCE.deactivate(this);
        this.handler.removeCallbacksAndMessages(null);
        ExoPlayer exoPlayer = this.exoPlayer;
        if (exoPlayer != null) {
            exoPlayer.release();
        }
        this.exoPlayer = null;
    }
}

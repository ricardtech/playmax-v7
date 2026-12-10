package com.studio.gpcpro.iptv.ui.vod;

import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.NotificationCompat;
import androidx.media3.common.AudioAttributes;
import androidx.media3.common.C;
import androidx.media3.common.DeviceInfo;
import androidx.media3.common.Format;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MediaMetadata;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.PlaybackParameters;
import androidx.media3.common.Player;
import androidx.media3.common.Timeline;
import androidx.media3.common.TrackSelectionOverride;
import androidx.media3.common.TrackSelectionParameters;
import androidx.media3.common.Tracks;
import androidx.media3.common.VideoSize;
import androidx.media3.common.text.CueGroup;
import androidx.media3.datasource.DefaultHttpDataSource;
import androidx.media3.datasource.HttpDataSource;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector;
import androidx.media3.ui.PlayerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.common.collect.ImmutableList;
import com.ricardtech.pip.PipActionsHelper;
import com.ricardtech.pip.PipClickListener;
import com.studio.gpcpro.R;
import com.studio.gpcpro.iptv.ui.BaseActivity;
import com.studio.gpcpro.iptv.ui.vod.adapter.VodAudioAdapter;
import com.studio.gpcpro.iptv.ui.vod.adapter.VodEpisodeAdapter;
import com.studio.gpcpro.iptv.ui.vod.adapter.VodMenuAdapter;
import com.studio.gpcpro.iptv.ui.vod.adapter.VodSeasonAdapter;
import com.studio.gpcpro.iptv.ui.vod.adapter.VodSpeedAdapter;
import com.studio.gpcpro.iptv.ui.vod.adapter.VodSubtitleAdapter;
import com.studio.gpcpro.iptv.ui.vod.model.AudioTrack;
import com.studio.gpcpro.iptv.ui.vod.model.SubtitleTrack;
import com.studio.gpcpro.iptv.ui.vod.model.VodEpisode;
import com.studio.gpcpro.iptv.utils.CustomDnsResolver;
import com.studio.gpcpro.iptv.utils.DnsFallbackManager;
import com.studio.gpcpro.iptv.utils.LivePlayerConfigHelper;
import com.studio.gpcpro.iptv.utils.PlayerHeartbeatHelper;
import com.studio.gpcpro.iptv.utils.PlayerStatsHelper;
import com.studio.gpcpro.iptv.utils.ScreenKeepAliveManager;
import com.studio.gpcpro.iptv.utils.VodAspectHelper;
import com.studio.gpcpro.iptv.utils.WatchProgressHelper;
import com.studio.gpcpro.telemetry.AptabaseClient;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import kotlin.Deprecated;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Lambda;
import kotlin.jvm.internal.StringCompanionObject;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import org.json.JSONArray;

/* JADX INFO: compiled from: VodPlayerActivity.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class VodPlayerActivity extends BaseActivity {
    private static final long CONTROLS_TIMEOUT = 5000;
    public static final String EXTRA_CURRENT_EPISODE_INDEX = "current_episode_index";
    public static final String EXTRA_EPISODES = "episodes_json";
    public static final String EXTRA_SEASONS = "seasons_json";
    public static final String EXTRA_VOD_BACKDROP = "vod_backdrop";
    public static final String EXTRA_VOD_DURATION = "vod_duration";
    public static final String EXTRA_VOD_POSTER = "vod_poster";
    public static final String EXTRA_VOD_TITLE = "vod_title";
    public static final String EXTRA_VOD_URL = "vod_url";
    private static final int MENU_AUDIO = 1;
    private static final int MENU_EPISODE = 0;
    private static final int MENU_SPEED = 3;
    private static final int MENU_SUBTITLES = 2;
    private static final String PREFS_NAME = "vod_progress";
    private static final long PROGRESS_SAVE_INTERVAL = 1000;
    private static final long SEEK_INCREMENT = 10000;
    private VodAudioAdapter audioAdapter;
    private ImageView btnBack;
    private ImageView btnPlay;
    private Button btnRetry;
    private ImageView btnShowMenu;
    private static final int MAX_AUTO_SKIP_EPISODE_ERRORS = 3;
    private int consecutiveEpisodeErrors;
    private int currentAudioTrackIndex;
    private int currentEpisodeIndex;
    private int currentMenuTab;
    private int currentSubtitleTrackIndex;
    private VodEpisodeAdapter episodeAdapter;
    private int episodeNumber;
    private LinearLayout errorContainer;
    private TextView errorMessage;
    public ExoPlayer exoPlayer;
    private RelativeLayout functionLayout;
    private boolean hasRestoredProgress;
    private boolean isFunctionLayoutVisible;
    private boolean isLongPressing;
    private boolean isUserSeeking;
    private FrameLayout loadingContainer;
    private TextView loadingText;
    private int longPressSeekDirection;
    private long longPressStartPosition;
    private VodMenuAdapter menuAdapter;
    private String movieId;
    private LinearLayout nextEpisodeContainer;
    private PlayerView playerView;
    private SharedPreferences progressPrefs;
    private RecyclerView rvContent;
    private RecyclerView rvMenuTabs;
    private RecyclerView rvSeasons;
    private VodSeasonAdapter seasonAdapter;
    private int seasonNumber;
    private SeekBar seekBar;
    private SeekBar seekbarFunction;
    private RelativeLayout seekbarLayout;
    public String seriesId;
    private String seriesName;
    private VodSpeedAdapter speedAdapter;
    private VodSubtitleAdapter subtitleAdapter;
    private LinearLayout topBar;
    private DefaultTrackSelector trackSelector;
    private TextView tvCurrentTime;
    private TextView tvDuration;
    private TextView tvSeekPreview;
    private TextView tvTitle;
    private String vodPosterUrl;
    private String vodTitle;
    private String vodUrl;
    private List<VodEpisode> episodes = new ArrayList();
    private List<Integer> seasons = new ArrayList();
    private int currentSeasonNumber = 1;
    private List<AudioTrack> audioTracks = new ArrayList();
    private List<SubtitleTrack> subtitleTracks = new ArrayList();
    private final List<Float> availableSpeeds = java.util.Arrays.asList(Float.valueOf(0.5f), Float.valueOf(0.75f), Float.valueOf(1.0f), Float.valueOf(1.25f), Float.valueOf(1.5f), Float.valueOf(2.0f), Float.valueOf(3.0f));
    private float currentSpeed = 1.0f;
    private boolean isControlsVisible = true;
    private boolean isMovie = true;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable hideControlsRunnable = new Runnable() { // from class: com.studio.gpcpro.iptv.ui.vod.VodPlayerActivity$$ExternalSyntheticLambda1
        @Override // java.lang.Runnable
        public final void run() {
            VodPlayerActivity.hideControlsRunnable$lambda$0(VodPlayerActivity.this);
        }
    };
    private final Runnable updateProgressRunnable = new Runnable() { // from class: com.studio.gpcpro.iptv.ui.vod.VodPlayerActivity$updateProgressRunnable$1
        @Override // java.lang.Runnable
        public void run() {
            VodPlayerActivity.this.updateProgress();
            VodPlayerActivity.this.handler.postDelayed(this, 1000L);
        }
    };
    private final Runnable saveProgressRunnable = new Runnable() { // from class: com.studio.gpcpro.iptv.ui.vod.VodPlayerActivity$saveProgressRunnable$1
        @Override // java.lang.Runnable
        public void run() {
            VodPlayerActivity.this.saveCurrentProgress();
            VodPlayerActivity.this.handler.postDelayed(this, 1000L);
        }
    };
    private int longPressSeekMultiplier = 1;
    private final long LONG_PRESS_INITIAL_DELAY = 400;
    private final long LONG_PRESS_REPEAT_DELAY = 100;
    private final long LONG_PRESS_SEEK_INCREMENT = 5000;
    private final Runnable longPressSeekRunnable = new Runnable() { // from class: com.studio.gpcpro.iptv.ui.vod.VodPlayerActivity$longPressSeekRunnable$1
        @Override // java.lang.Runnable
        public void run() {
            if (VodPlayerActivity.this.isLongPressing) {
                long j = VodPlayerActivity.this.longPressStartPosition + (VodPlayerActivity.this.LONG_PRESS_SEEK_INCREMENT * ((long) VodPlayerActivity.this.longPressSeekDirection) * ((long) VodPlayerActivity.this.longPressSeekMultiplier));
                ExoPlayer exoPlayer = VodPlayerActivity.this.exoPlayer;
                long jCoerceIn = RangesKt.coerceIn(j, 0L, exoPlayer != null ? exoPlayer.getDuration() : 0L);
                TextView textView = VodPlayerActivity.this.tvSeekPreview;
                TextView textView2 = null;
                if (textView == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("tvSeekPreview");
                    textView = null;
                }
                textView.setText(VodPlayerActivity.this.formatTime(jCoerceIn));
                TextView textView3 = VodPlayerActivity.this.tvSeekPreview;
                if (textView3 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("tvSeekPreview");
                } else {
                    textView2 = textView3;
                }
                textView2.setVisibility(0);
                VodPlayerActivity.this.longPressSeekMultiplier++;
                VodPlayerActivity.this.handler.postDelayed(this, VodPlayerActivity.this.LONG_PRESS_REPEAT_DELAY);
            }
        }
    };

    @Override // androidx.activity.ComponentActivity, android.app.Activity
    public void onPictureInPictureModeChanged(boolean z, Configuration configuration) {
        super.onPictureInPictureModeChanged(z, configuration);
        PipActionsHelper.onPipModeChanged(this, z);
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        ScreenKeepAliveManager.INSTANCE.activate(this);
        ExoPlayer exoPlayer = this.exoPlayer;
        if (exoPlayer != null) {
            if (exoPlayer.getPlayerError() != null) {
                hideError();
                exoPlayer.prepare();
            }
            if (exoPlayer.getPlaybackState() == 1) {
                exoPlayer.prepare();
            }
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStop() {
        super.onStop();
        com.studio.gpcpro.iptv.utils.PlayerHeartbeatHelper.stopPlaying(this);
        saveCurrentProgress();
        ExoPlayer exoPlayer = this.exoPlayer;
        if (exoPlayer != null) {
            exoPlayer.pause();
        }
    }

    @Override // android.app.Activity
    protected void onUserLeaveHint() {
        super.onUserLeaveHint();
        PipActionsHelper.enterPip(this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void hideControlsRunnable$lambda$0(VodPlayerActivity this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.hideControls();
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(1024, 1024);
        ScreenKeepAliveManager.INSTANCE.activate(this);
        setContentView(R.layout.activity_vod_player);
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, 0);
        Intrinsics.checkNotNullExpressionValue(sharedPreferences, "getSharedPreferences(...)");
        this.progressPrefs = sharedPreferences;
        this.vodUrl = getIntent().getStringExtra(EXTRA_VOD_URL);
        this.vodTitle = getIntent().getStringExtra(EXTRA_VOD_TITLE);
        this.movieId = getIntent().getStringExtra("movie_id");
        this.seriesId = getIntent().getStringExtra(EpisodeActivity.EXTRA_SERIES_ID);
        this.seriesName = getIntent().getStringExtra(EpisodeActivity.EXTRA_SERIES_NAME);
        this.vodPosterUrl = getIntent().getStringExtra(EXTRA_VOD_POSTER);
        this.seasonNumber = getIntent().getIntExtra("season_number", 0);
        this.episodeNumber = getIntent().getIntExtra("episode_number", 0);
        this.currentEpisodeIndex = getIntent().getIntExtra(EXTRA_CURRENT_EPISODE_INDEX, 0);
        String stringExtra = getIntent().getStringExtra(EXTRA_EPISODES);
        if (stringExtra != null) {
            this.episodes.addAll(VodEpisode.INSTANCE.fromJsonString(stringExtra));
        }
        String stringExtra2 = getIntent().getStringExtra(EXTRA_SEASONS);
        if (stringExtra2 != null) {
            try {
                JSONArray jSONArray = new JSONArray(stringExtra2);
                int length = jSONArray.length();
                for (int i = 0; i < length; i++) {
                    this.seasons.add(Integer.valueOf(jSONArray.getInt(i)));
                }
            } catch (Exception unused) {
            }
        }
        if ((!this.episodes.isEmpty()) && this.currentEpisodeIndex < this.episodes.size()) {
            VodEpisode vodEpisode = this.episodes.get(this.currentEpisodeIndex);
            this.vodUrl = vodEpisode.getUrl();
            this.vodTitle = vodEpisode.getFullDisplayName();
            this.seasonNumber = vodEpisode.getSeasonNumber();
            this.episodeNumber = vodEpisode.getEpisodeNumber();
            this.currentSeasonNumber = vodEpisode.getSeasonNumber();
        }
        String str = this.seriesId;
        this.isMovie = (str == null || str.length() == 0) && this.episodes.isEmpty();
        String str2 = this.vodUrl;
        if (str2 == null || str2.length() == 0) {
            Toast.makeText(this, "URL do vídeo não encontrada", 0).show();
            finish();
            return;
        }
        initViews();
        setupRecyclerViews();
        setupPlayer();
        setupListeners();
        playVideo();
    }

    private final void initViews() {
        View viewFindViewById = findViewById(R.id.player_view);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById, "findViewById(...)");
        this.playerView = (PlayerView) viewFindViewById;
        View viewFindViewById2 = findViewById(R.id.seekbar_layout);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById2, "findViewById(...)");
        this.seekbarLayout = (RelativeLayout) viewFindViewById2;
        View viewFindViewById3 = findViewById(R.id.function_layout);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById3, "findViewById(...)");
        this.functionLayout = (RelativeLayout) viewFindViewById3;
        View viewFindViewById4 = findViewById(R.id.top_bar);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById4, "findViewById(...)");
        this.topBar = (LinearLayout) viewFindViewById4;
        View viewFindViewById5 = findViewById(R.id.tv_title);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById5, "findViewById(...)");
        this.tvTitle = (TextView) viewFindViewById5;
        View viewFindViewById6 = findViewById(R.id.tv_current_time);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById6, "findViewById(...)");
        this.tvCurrentTime = (TextView) viewFindViewById6;
        View viewFindViewById7 = findViewById(R.id.tv_duration);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById7, "findViewById(...)");
        this.tvDuration = (TextView) viewFindViewById7;
        View viewFindViewById8 = findViewById(R.id.seek_bar);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById8, "findViewById(...)");
        SeekBar seekBar = (SeekBar) viewFindViewById8;
        this.seekBar = seekBar;
        TextView textView = null;
        if (seekBar == null) {
            Intrinsics.throwUninitializedPropertyAccessException("seekBar");
            seekBar = null;
        }
        seekBar.setKeyProgressIncrement(0);
        View viewFindViewById9 = findViewById(R.id.btn_play);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById9, "findViewById(...)");
        this.btnPlay = (ImageView) viewFindViewById9;
        View viewFindViewById10 = findViewById(R.id.btn_back);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById10, "findViewById(...)");
        this.btnBack = (ImageView) viewFindViewById10;
        View viewFindViewById11 = findViewById(R.id.btn_show_menu);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById11, "findViewById(...)");
        this.btnShowMenu = (ImageView) viewFindViewById11;
        View viewFindViewById12 = findViewById(R.id.tv_seek_preview);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById12, "findViewById(...)");
        this.tvSeekPreview = (TextView) viewFindViewById12;
        View viewFindViewById13 = findViewById(R.id.loading_container);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById13, "findViewById(...)");
        this.loadingContainer = (FrameLayout) viewFindViewById13;
        View viewFindViewById14 = findViewById(R.id.loading_text);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById14, "findViewById(...)");
        this.loadingText = (TextView) viewFindViewById14;
        View viewFindViewById15 = findViewById(R.id.error_container);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById15, "findViewById(...)");
        this.errorContainer = (LinearLayout) viewFindViewById15;
        View viewFindViewById16 = findViewById(R.id.error_message);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById16, "findViewById(...)");
        this.errorMessage = (TextView) viewFindViewById16;
        View viewFindViewById17 = findViewById(R.id.btn_retry);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById17, "findViewById(...)");
        this.btnRetry = (Button) viewFindViewById17;
        View viewFindViewById18 = findViewById(R.id.next_episode_container);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById18, "findViewById(...)");
        LinearLayout linearLayout = (LinearLayout) viewFindViewById18;
        this.nextEpisodeContainer = linearLayout;
        if (linearLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("nextEpisodeContainer");
            linearLayout = null;
        }
        linearLayout.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.vod.VodPlayerActivity$$ExternalSyntheticLambda12
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                VodPlayerActivity.initViews$lambda$3(VodPlayerActivity.this, view);
            }
        });
        View viewFindViewById19 = findViewById(R.id.rv_seasons);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById19, "findViewById(...)");
        this.rvSeasons = (RecyclerView) viewFindViewById19;
        View viewFindViewById20 = findViewById(R.id.rv_content);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById20, "findViewById(...)");
        this.rvContent = (RecyclerView) viewFindViewById20;
        View viewFindViewById21 = findViewById(R.id.rv_menu_tabs);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById21, "findViewById(...)");
        this.rvMenuTabs = (RecyclerView) viewFindViewById21;
        View viewFindViewById22 = findViewById(R.id.seekbar_function);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById22, "findViewById(...)");
        this.seekbarFunction = (SeekBar) viewFindViewById22;
        TextView textView2 = this.tvTitle;
        if (textView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("tvTitle");
        } else {
            textView = textView2;
        }
        String str = this.vodTitle;
        if (str == null) {
            str = "Reproduzindo...";
        }
        textView.setText(str);
        TextView textView3 = (TextView) findViewById(R.id.tvResolutionBadge);
        if (textView3 != null) {
            PlayerStatsHelper.inferResolutionFromName(textView3, this.vodTitle);
        }
        TextView textView4 = (TextView) findViewById(R.id.tvBitrateBadge);
        if (textView4 != null) {
            PlayerStatsHelper.startBitrateMonitor(textView4);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initViews$lambda$3(VodPlayerActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        LinearLayout linearLayout = this$0.nextEpisodeContainer;
        if (linearLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("nextEpisodeContainer");
            linearLayout = null;
        }
        linearLayout.setVisibility(8);
        this$0.playNextEpisode();
    }

    private final void setupRecyclerViews() {
        VodEpisodeAdapter vodEpisodeAdapter;
        ArrayList arrayList = new ArrayList();
        if (!this.episodes.isEmpty()) {
            arrayList.add("Episódios");
        }
        arrayList.addAll(java.util.Arrays.asList("Áudio", "Legendas", "Velocidade"));
        this.menuAdapter = new VodMenuAdapter(arrayList, new Function1<Integer, Unit>() { // from class: com.studio.gpcpro.iptv.ui.vod.VodPlayerActivity.setupRecyclerViews.1
            

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(Integer num) {
                invoke(num.intValue());
                return Unit.INSTANCE;
            }

            public final void invoke(int i) {
                VodPlayerActivity.this.onMenuTabSelected(i);
            }
        }, new C01202());
        RecyclerView recyclerView = this.rvMenuTabs;
        RecyclerView recyclerView2 = null;
        if (recyclerView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rvMenuTabs");
            recyclerView = null;
        }
        VodPlayerActivity vodPlayerActivity = this;
        recyclerView.setLayoutManager(new LinearLayoutManager(vodPlayerActivity, 0, false));
        RecyclerView recyclerView3 = this.rvMenuTabs;
        if (recyclerView3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rvMenuTabs");
            recyclerView3 = null;
        }
        recyclerView3.setAdapter(this.menuAdapter);
        RecyclerView recyclerView4 = this.rvContent;
        if (recyclerView4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rvContent");
            recyclerView4 = null;
        }
        recyclerView4.setLayoutManager(new LinearLayoutManager(vodPlayerActivity, 0, false));
        if (!this.seasons.isEmpty()) {
            this.seasonAdapter = new VodSeasonAdapter(this.seasons, new Function2<Integer, Integer, Unit>() { // from class: com.studio.gpcpro.iptv.ui.vod.VodPlayerActivity.setupRecyclerViews.3
                

                @Override // kotlin.jvm.functions.Function2
                public /* bridge */ /* synthetic */ Unit invoke(Integer num, Integer num2) {
                    invoke(num.intValue(), num2.intValue());
                    return Unit.INSTANCE;
                }

                public final void invoke(int i, int i2) {
                    VodPlayerActivity.this.onSeasonSelected(i);
                }
            });
            RecyclerView recyclerView5 = this.rvSeasons;
            if (recyclerView5 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("rvSeasons");
                recyclerView5 = null;
            }
            recyclerView5.setLayoutManager(new LinearLayoutManager(vodPlayerActivity, 0, false));
            RecyclerView recyclerView6 = this.rvSeasons;
            if (recyclerView6 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("rvSeasons");
                recyclerView6 = null;
            }
            recyclerView6.setAdapter(this.seasonAdapter);
            RecyclerView recyclerView7 = this.rvSeasons;
            if (recyclerView7 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("rvSeasons");
                recyclerView7 = null;
            }
            recyclerView7.setVisibility(0);
            VodSeasonAdapter vodSeasonAdapter = this.seasonAdapter;
            if (vodSeasonAdapter != null) {
                vodSeasonAdapter.setSelectedSeason(this.currentSeasonNumber);
            }
        }
        if (!this.episodes.isEmpty()) {
            List<VodEpisode> list = this.episodes;
            ArrayList arrayList2 = new ArrayList();
            for (Object obj : list) {
                if (((VodEpisode) obj).getSeasonNumber() == this.currentSeasonNumber) {
                    arrayList2.add(obj);
                }
            }
            this.episodeAdapter = new VodEpisodeAdapter(arrayList2, new Function2<VodEpisode, Integer, Unit>() { // from class: com.studio.gpcpro.iptv.ui.vod.VodPlayerActivity.setupRecyclerViews.5
                

                @Override // kotlin.jvm.functions.Function2
                public /* bridge */ /* synthetic */ Unit invoke(VodEpisode vodEpisode, Integer num) {
                    invoke(vodEpisode, num.intValue());
                    return Unit.INSTANCE;
                }

                public final void invoke(VodEpisode episode, int i) {
                    Intrinsics.checkNotNullParameter(episode, "episode");
                    VodPlayerActivity.this.playEpisode(episode, i);
                }
            });
            List<VodEpisode> list2 = this.episodes;
            ArrayList arrayList3 = new ArrayList();
            for (Object obj2 : list2) {
                if (((VodEpisode) obj2).getSeasonNumber() == this.currentSeasonNumber) {
                    arrayList3.add(obj2);
                }
            }
            Iterator it = arrayList3.iterator();
            int i = 0;
            while (true) {
                if (!it.hasNext()) {
                    i = -1;
                    break;
                } else if (((VodEpisode) it.next()).getEpisodeNumber() == this.episodeNumber) {
                    break;
                } else {
                    i++;
                }
            }
            if (i >= 0 && (vodEpisodeAdapter = this.episodeAdapter) != null) {
                vodEpisodeAdapter.setCurrentPlayingPosition(i);
            }
        }
        VodSpeedAdapter vodSpeedAdapter = new VodSpeedAdapter(this.availableSpeeds, new Function2<Float, Integer, Unit>() { // from class: com.studio.gpcpro.iptv.ui.vod.VodPlayerActivity.setupRecyclerViews.6
            

            @Override // kotlin.jvm.functions.Function2
            public /* bridge */ /* synthetic */ Unit invoke(Float f, Integer num) {
                invoke(f.floatValue(), num.intValue());
                return Unit.INSTANCE;
            }

            public final void invoke(float f, int i2) {
                VodPlayerActivity.this.setPlaybackSpeed(f);
            }
        });
        this.speedAdapter = vodSpeedAdapter;
        vodSpeedAdapter.setSelectedSpeed(this.currentSpeed);
        this.audioAdapter = new VodAudioAdapter(CollectionsKt.emptyList(), new Function2<AudioTrack, Integer, Unit>() { // from class: com.studio.gpcpro.iptv.ui.vod.VodPlayerActivity.setupRecyclerViews.7
            

            @Override // kotlin.jvm.functions.Function2
            public /* bridge */ /* synthetic */ Unit invoke(AudioTrack audioTrack, Integer num) {
                invoke(audioTrack, num.intValue());
                return Unit.INSTANCE;
            }

            public final void invoke(AudioTrack track, int i2) {
                Intrinsics.checkNotNullParameter(track, "track");
                VodPlayerActivity.this.selectAudioTrack(track);
            }
        });
        this.subtitleAdapter = new VodSubtitleAdapter(CollectionsKt.emptyList(), new Function2<SubtitleTrack, Integer, Unit>() { // from class: com.studio.gpcpro.iptv.ui.vod.VodPlayerActivity.setupRecyclerViews.8
            

            @Override // kotlin.jvm.functions.Function2
            public /* bridge */ /* synthetic */ Unit invoke(SubtitleTrack subtitleTrack, Integer num) {
                invoke(subtitleTrack, num.intValue());
                return Unit.INSTANCE;
            }

            public final void invoke(SubtitleTrack track, int i2) {
                Intrinsics.checkNotNullParameter(track, "track");
                VodPlayerActivity.this.selectSubtitleTrack(track);
            }
        });
        this.currentMenuTab = this.episodes.isEmpty() ? 1 : 0;
        if (!this.episodes.isEmpty()) {
            RecyclerView recyclerView8 = this.rvContent;
            if (recyclerView8 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("rvContent");
                recyclerView8 = null;
            }
            recyclerView8.setAdapter(this.episodeAdapter);
            RecyclerView recyclerView9 = this.rvSeasons;
            if (recyclerView9 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("rvSeasons");
            } else {
                recyclerView2 = recyclerView9;
            }
            recyclerView2.setVisibility(this.seasons.isEmpty() ^ true ? 0 : 8);
            return;
        }
        RecyclerView recyclerView10 = this.rvContent;
        if (recyclerView10 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rvContent");
            recyclerView10 = null;
        }
        recyclerView10.setAdapter(this.speedAdapter);
        RecyclerView recyclerView11 = this.rvSeasons;
        if (recyclerView11 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rvSeasons");
        } else {
            recyclerView2 = recyclerView11;
        }
        recyclerView2.setVisibility(8);
        this.currentMenuTab = 3;
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.vod.VodPlayerActivity$setupRecyclerViews$2, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: VodPlayerActivity.kt */
        final class C01202 implements Function1<Integer, Unit> {
        C01202() {
        }

        @Override // kotlin.jvm.functions.Function1
        public /* bridge */ /* synthetic */ Unit invoke(Integer num) {
            invoke(num.intValue());
            return Unit.INSTANCE;
        }

        public final void invoke(int i) {
            VodPlayerActivity.this.onMenuTabSelected(i);
            RecyclerView recyclerView = VodPlayerActivity.this.rvContent;
            if (recyclerView == null) {
                Intrinsics.throwUninitializedPropertyAccessException("rvContent");
                recyclerView = null;
            }
            final VodPlayerActivity vodPlayerActivity = VodPlayerActivity.this;
            recyclerView.post(new Runnable() { // from class: com.studio.gpcpro.iptv.ui.vod.VodPlayerActivity$setupRecyclerViews$2$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    VodPlayerActivity.C01202.invoke$lambda$0(vodPlayerActivity);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void invoke$lambda$0(VodPlayerActivity this$0) {
            View view;
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            RecyclerView recyclerView = this$0.rvContent;
            if (recyclerView == null) {
                Intrinsics.throwUninitializedPropertyAccessException("rvContent");
                recyclerView = null;
            }
            RecyclerView.ViewHolder viewHolderFindViewHolderForAdapterPosition = recyclerView.findViewHolderForAdapterPosition(0);
            if (viewHolderFindViewHolderForAdapterPosition == null || (view = viewHolderFindViewHolderForAdapterPosition.itemView) == null) {
                return;
            }
            view.requestFocus();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void onMenuTabSelected(int position) {
        if (this.episodes.isEmpty()) {
            position++;
        }
        this.currentMenuTab = position;
        RecyclerView recyclerView = null;
        if (position == 0) {
            RecyclerView recyclerView2 = this.rvContent;
            if (recyclerView2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("rvContent");
                recyclerView2 = null;
            }
            recyclerView2.setAdapter(this.episodeAdapter);
            RecyclerView recyclerView3 = this.rvSeasons;
            if (recyclerView3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("rvSeasons");
            } else {
                recyclerView = recyclerView3;
            }
            recyclerView.setVisibility(this.seasons.isEmpty() ^ true ? 0 : 8);
            return;
        }
        if (position == 1) {
            RecyclerView recyclerView4 = this.rvContent;
            if (recyclerView4 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("rvContent");
                recyclerView4 = null;
            }
            recyclerView4.setAdapter(this.audioAdapter);
            RecyclerView recyclerView5 = this.rvSeasons;
            if (recyclerView5 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("rvSeasons");
            } else {
                recyclerView = recyclerView5;
            }
            recyclerView.setVisibility(8);
            return;
        }
        if (position == 2) {
            RecyclerView recyclerView6 = this.rvContent;
            if (recyclerView6 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("rvContent");
                recyclerView6 = null;
            }
            recyclerView6.setAdapter(this.subtitleAdapter);
            RecyclerView recyclerView7 = this.rvSeasons;
            if (recyclerView7 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("rvSeasons");
            } else {
                recyclerView = recyclerView7;
            }
            recyclerView.setVisibility(8);
            return;
        }
        if (position != 3) {
            return;
        }
        RecyclerView recyclerView8 = this.rvContent;
        if (recyclerView8 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rvContent");
            recyclerView8 = null;
        }
        recyclerView8.setAdapter(this.speedAdapter);
        RecyclerView recyclerView9 = this.rvSeasons;
        if (recyclerView9 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rvSeasons");
        } else {
            recyclerView = recyclerView9;
        }
        recyclerView.setVisibility(8);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void onSeasonSelected(int season) {
        VodEpisodeAdapter vodEpisodeAdapter;
        this.currentSeasonNumber = season;
        List<VodEpisode> list = this.episodes;
        ArrayList arrayList = new ArrayList();
        for (Object obj : list) {
            if (((VodEpisode) obj).getSeasonNumber() == season) {
                arrayList.add(obj);
            }
        }
        ArrayList arrayList2 = arrayList;
        VodEpisodeAdapter vodEpisodeAdapter2 = this.episodeAdapter;
        if (vodEpisodeAdapter2 != null) {
            vodEpisodeAdapter2.updateEpisodes(arrayList2);
        }
        VodEpisode vodEpisode = (VodEpisode) CollectionsKt.getOrNull(this.episodes, this.currentEpisodeIndex);
        int i = -1;
        if (vodEpisode == null || vodEpisode.getSeasonNumber() != season) {
            VodEpisodeAdapter vodEpisodeAdapter3 = this.episodeAdapter;
            if (vodEpisodeAdapter3 != null) {
                vodEpisodeAdapter3.setCurrentPlayingPosition(-1);
                return;
            }
            return;
        }
        Iterator it = arrayList2.iterator();
        int i2 = 0;
        while (it.hasNext()) {
            if (((VodEpisode) it.next()).getEpisodeNumber() == vodEpisode.getEpisodeNumber()) {
                i = i2;
                break;
            }
            i2++;
        }
        if (i < 0 || (vodEpisodeAdapter = this.episodeAdapter) == null) {
            return;
        }
        vodEpisodeAdapter.setCurrentPlayingPosition(i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void playEpisode(VodEpisode episode, int positionInFiltered) {
        LinearLayout linearLayout = this.nextEpisodeContainer;
        TextView textView = null;
        if (linearLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("nextEpisodeContainer");
            linearLayout = null;
        }
        linearLayout.setVisibility(8);
        Iterator<VodEpisode> it = this.episodes.iterator();
        int i = 0;
        while (true) {
            if (!it.hasNext()) {
                i = -1;
                break;
            }
            VodEpisode next = it.next();
            if (next == episode) {
                break;
            }
            if (next.getSeasonNumber() == episode.getSeasonNumber()
                    && next.getEpisodeNumber() == episode.getEpisodeNumber()
                    && (episode.getUrl().isEmpty() || next.getUrl().equals(episode.getUrl()))) {
                break;
            }
            i++;
        }
        if (i < 0) {
            return;
        }
        saveCurrentProgress();
        this.hasRestoredProgress = false;
        this.currentEpisodeIndex = i;
        this.vodUrl = episode.getUrl();
        this.vodTitle = episode.getFullDisplayName();
        this.seasonNumber = episode.getSeasonNumber();
        this.episodeNumber = episode.getEpisodeNumber();
        TextView textView2 = this.tvTitle;
        if (textView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("tvTitle");
        } else {
            textView = textView2;
        }
        textView.setText(this.vodTitle);
        TextView textView3 = (TextView) findViewById(R.id.tvResolutionBadge);
        if (textView3 != null) {
            PlayerStatsHelper.inferResolutionFromName(textView3, this.vodTitle);
        }
        VodEpisodeAdapter vodEpisodeAdapter = this.episodeAdapter;
        if (vodEpisodeAdapter != null) {
            vodEpisodeAdapter.setCurrentPlayingPosition(positionInFiltered);
        }
        playVideo();
        hideFunctionLayout();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void setPlaybackSpeed(float speed) {
        this.currentSpeed = speed;
        ExoPlayer exoPlayer = this.exoPlayer;
        if (exoPlayer != null) {
            exoPlayer.setPlaybackParameters(new PlaybackParameters(speed));
        }
        Toast.makeText(this, "Velocidade: " + speed + "x", 0).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void selectAudioTrack(AudioTrack track) {
        DefaultTrackSelector defaultTrackSelector;
        ExoPlayer exoPlayer = this.exoPlayer;
        if (exoPlayer == null || (defaultTrackSelector = this.trackSelector) == null) {
            return;
        }
        try {
            Tracks currentTracks = exoPlayer.getCurrentTracks();
            Intrinsics.checkNotNullExpressionValue(currentTracks, "getCurrentTracks(...)");
            ImmutableList<Tracks.Group> groups = currentTracks.getGroups();
            Intrinsics.checkNotNullExpressionValue(groups, "getGroups(...)");
            ArrayList arrayList = new ArrayList();
            for (Tracks.Group group : groups) {
                if (group.getType() == 1) {
                    arrayList.add(group);
                }
            }
            ArrayList arrayList2 = arrayList;
            int size = arrayList2.size();
            int groupIndex = track.getGroupIndex();
            if (groupIndex < 0 || groupIndex >= size) {
                return;
            }
            Tracks.Group group2 = (Tracks.Group) arrayList2.get(track.getGroupIndex());
            int i = group2.length;
            int trackIndex = track.getTrackIndex();
            if (trackIndex < 0 || trackIndex >= i) {
                return;
            }
            defaultTrackSelector.setParameters(defaultTrackSelector.buildUponParameters().setOverrideForType(new TrackSelectionOverride(group2.getMediaTrackGroup(), track.getTrackIndex())).build());
            this.currentAudioTrackIndex = track.getIndex();
            Toast.makeText(this, "Áudio: " + track.getDisplayName(), 0).show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void selectSubtitleTrack(SubtitleTrack track) {
        DefaultTrackSelector defaultTrackSelector;
        ExoPlayer exoPlayer = this.exoPlayer;
        if (exoPlayer == null || (defaultTrackSelector = this.trackSelector) == null) {
            return;
        }
        try {
            if (track.isOff()) {
                defaultTrackSelector.setParameters(defaultTrackSelector.buildUponParameters().setTrackTypeDisabled(3, true).build());
                this.currentSubtitleTrackIndex = -1;
                Toast.makeText(this, "Legendas desligadas", 0).show();
                return;
            }
            Tracks currentTracks = exoPlayer.getCurrentTracks();
            Intrinsics.checkNotNullExpressionValue(currentTracks, "getCurrentTracks(...)");
            ImmutableList<Tracks.Group> groups = currentTracks.getGroups();
            Intrinsics.checkNotNullExpressionValue(groups, "getGroups(...)");
            ArrayList arrayList = new ArrayList();
            for (Tracks.Group group : groups) {
                if (group.getType() == 3) {
                    arrayList.add(group);
                }
            }
            ArrayList arrayList2 = arrayList;
            int size = arrayList2.size();
            int groupIndex = track.getGroupIndex();
            if (groupIndex < 0 || groupIndex >= size) {
                return;
            }
            Tracks.Group group2 = (Tracks.Group) arrayList2.get(track.getGroupIndex());
            int i = group2.length;
            int trackIndex = track.getTrackIndex();
            if (trackIndex < 0 || trackIndex >= i) {
                return;
            }
            defaultTrackSelector.setParameters(defaultTrackSelector.buildUponParameters().setTrackTypeDisabled(3, false).build());
            defaultTrackSelector.setParameters(defaultTrackSelector.buildUponParameters().setOverrideForType(new TrackSelectionOverride(group2.getMediaTrackGroup(), track.getTrackIndex())).build());
            this.currentSubtitleTrackIndex = track.getIndex();
            Toast.makeText(this, "Legenda: " + track.getDisplayName(), 0).show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private final void setupPlayer() {
        VodPlayerActivity vodPlayerActivity = this;
        DefaultTrackSelector defaultTrackSelector = new DefaultTrackSelector(vodPlayerActivity);
        defaultTrackSelector.setParameters(defaultTrackSelector.buildUponParameters().setPreferredTextLanguage("pt"));
        this.trackSelector = defaultTrackSelector;
        DefaultHttpDataSource.Factory userAgent = new DefaultHttpDataSource.Factory().setConnectTimeoutMs(30000).setReadTimeoutMs(30000).setAllowCrossProtocolRedirects(true).setUserAgent(LivePlayerConfigHelper.getUserAgent(vodPlayerActivity));
        Intrinsics.checkNotNullExpressionValue(userAgent, "setUserAgent(...)");
        DefaultMediaSourceFactory dataSourceFactory = new DefaultMediaSourceFactory(vodPlayerActivity).setDataSourceFactory(userAgent);
        Intrinsics.checkNotNullExpressionValue(dataSourceFactory, "setDataSourceFactory(...)");
        ExoPlayer.Builder builder = new ExoPlayer.Builder(vodPlayerActivity);
        DefaultTrackSelector defaultTrackSelector2 = this.trackSelector;
        Intrinsics.checkNotNull(defaultTrackSelector2);
        this.exoPlayer = builder.setTrackSelector(defaultTrackSelector2).setMediaSourceFactory(dataSourceFactory).build();
        PlayerView playerView = this.playerView;
        PlayerView playerView2 = null;
        if (playerView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("playerView");
            playerView = null;
        }
        playerView.setPlayer(this.exoPlayer);
        PlayerView playerView3 = this.playerView;
        if (playerView3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("playerView");
        } else {
            playerView2 = playerView3;
        }
        playerView2.setUseController(false);
        VodAspectHelper.attach(this, playerView2);
        ExoPlayer exoPlayer = this.exoPlayer;
        if (exoPlayer != null) {
            exoPlayer.addListener(new Player.Listener() { // from class: com.studio.gpcpro.iptv.ui.vod.VodPlayerActivity.setupPlayer.2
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
                public /* synthetic */ void onVideoSizeChanged(VideoSize videoSize) {
                }

                @Override // androidx.media3.common.Player.Listener
                public /* synthetic */ void onVolumeChanged(float f) {
                }

                @Override // androidx.media3.common.Player.Listener
                public void onPlaybackStateChanged(int playbackState) {
                    if (playbackState == 1) {
                        VodPlayerActivity.this.updatePlayButton();
                        return;
                    }
                    if (playbackState == 2) {
                        if (!VodPlayerActivity.this.hasRestoredProgress) {
                            VodPlayerActivity vodPlayerActivity2 = VodPlayerActivity.this;
                            vodPlayerActivity2.showLoading(vodPlayerActivity2.getString(com.studio.gpcpro.R.string.splash_loading));
                        }
                        VodPlayerActivity.this.updatePlayButton();
                        return;
                    }
                    if (playbackState != 3) {
                        if (playbackState != 4) {
                            return;
                        }
                        VodPlayerActivity.this.showControls();
                        VodPlayerActivity.this.updatePlayButton();
                        VodPlayerActivity.this.playNextEpisode();
                        return;
                    }
                    VodPlayerActivity.this.consecutiveEpisodeErrors = 0;
                    VodPlayerActivity.this.hideLoading();
                    VodPlayerActivity.this.hideError();
                    VodPlayerActivity.this.updatePlayButton();
                    VodPlayerActivity.this.handler.removeCallbacks(VodPlayerActivity.this.updateProgressRunnable);
                    VodPlayerActivity.this.handler.removeCallbacks(VodPlayerActivity.this.saveProgressRunnable);
                    VodPlayerActivity.this.handler.post(VodPlayerActivity.this.updateProgressRunnable);
                    VodPlayerActivity.this.handler.postDelayed(VodPlayerActivity.this.saveProgressRunnable, 1000L);
                    if (!VodPlayerActivity.this.hasRestoredProgress) {
                        VodPlayerActivity.this.hasRestoredProgress = true;
                        VodPlayerActivity.this.restoreSavedProgress();
                    }
                    VodPlayerActivity.this.updateAvailableTracks();
                }

                @Override // androidx.media3.common.Player.Listener
                public void onIsPlayingChanged(boolean isPlaying) {
                    VodPlayerActivity vodPlayerActivity2 = VodPlayerActivity.this;
                    vodPlayerActivity2.updatePlayButton();
                    PipActionsHelper.updatePipActions(vodPlayerActivity2);
                    if (isPlaying) {
                        VodPlayerActivity.this.resetControlsTimeout();
                    }
                }

                @Override // androidx.media3.common.Player.Listener
                public void onPlayerError(PlaybackException error) {
                    String str;
                    Intrinsics.checkNotNullParameter(error, "error");
                    ExoPlayer exoPlayer2 = VodPlayerActivity.this.exoPlayer;
                    if ((exoPlayer2 == null || exoPlayer2.getPlayWhenReady()) && !DnsFallbackManager.tryFailoverPlayer(VodPlayerActivity.this.exoPlayer, error)) {
                        if (!VodPlayerActivity.this.isMovie
                                && VodPlayerActivity.this.consecutiveEpisodeErrors < MAX_AUTO_SKIP_EPISODE_ERRORS
                                && VodPlayerActivity.this.hasNextNonDuplicateEpisode()) {
                            VodPlayerActivity.this.consecutiveEpisodeErrors++;
                            Toast.makeText(VodPlayerActivity.this, "Episódio indisponível — pulando para o próximo...", 0).show();
                            VodPlayerActivity.this.playNextEpisode();
                            return;
                        }
                        VodPlayerActivity.this.hideLoading();
                        Throwable cause = error.getCause();
                        Throwable cause2 = cause != null ? cause.getCause() : null;
                        HttpDataSource.InvalidResponseCodeException invalidResponseCodeException = cause2 instanceof HttpDataSource.InvalidResponseCodeException ? (HttpDataSource.InvalidResponseCodeException) cause2 : null;
                        if (invalidResponseCodeException != null && invalidResponseCodeException.responseCode == 404) {
                            str = "Conteúdo indisponível no servidor. O arquivo pode ter sido removido.";
                        } else if (invalidResponseCodeException != null && invalidResponseCodeException.responseCode == 403) {
                            str = "Acesso negado ao conteúdo. Você pode não ter permissão.";
                        } else {
                            IntRange intRange = new IntRange(500, 599);
                            Integer numValueOf = invalidResponseCodeException != null ? Integer.valueOf(invalidResponseCodeException.responseCode) : null;
                            if (numValueOf != null && intRange.contains(numValueOf.intValue())) {
                                str = "Erro no servidor. Tente novamente mais tarde.";
                            } else {
                                Throwable cause3 = error.getCause();
                                if ((cause3 != null ? cause3.getCause() : null) instanceof SocketTimeoutException) {
                                    str = "Servidor não responde. Verifique sua conexão ou tente novamente mais tarde.";
                                } else {
                                    Throwable cause4 = error.getCause();
                                    if ((cause4 != null ? cause4.getCause() : null) instanceof UnknownHostException) {
                                        str = "Servidor não encontrado. Verifique sua conexão com a internet.";
                                    } else {
                                        Throwable cause5 = error.getCause();
                                        if ((cause5 != null ? cause5.getCause() : null) instanceof ConnectException) {
                                            str = "Não foi possível conectar ao servidor. Tente novamente.";
                                        } else if (error.errorCode == 2001) {
                                            str = "Falha na conexão de rede. Verifique sua internet.";
                                        } else if (error.errorCode == 2002) {
                                            str = "Tempo de conexão esgotado. O servidor está lento ou offline.";
                                        } else {
                                            str = "Erro ao reproduzir: " + error.getLocalizedMessage();
                                        }
                                    }
                                }
                            }
                        }
                        VodPlayerActivity.this.showError(str);
                    }
                }

                @Override // androidx.media3.common.Player.Listener
                public void onTracksChanged(Tracks tracks) {
                    Intrinsics.checkNotNullParameter(tracks, "tracks");
                    VodPlayerActivity.this.updateAvailableTracks();
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void updateAvailableTracks() {
        Iterator<Tracks.Group> it;
        ExoPlayer exoPlayer = this.exoPlayer;
        if (exoPlayer == null) {
            return;
        }
        Tracks currentTracks = exoPlayer.getCurrentTracks();
        Intrinsics.checkNotNullExpressionValue(currentTracks, "getCurrentTracks(...)");
        this.audioTracks.clear();
        ImmutableList<Tracks.Group> groups = currentTracks.getGroups();
        Intrinsics.checkNotNullExpressionValue(groups, "getGroups(...)");
        Iterator<Tracks.Group> it2 = groups.iterator();
        int i = 0;
        int i2 = 0;
        int i3 = 0;
        while (true) {
            String str = "getTrackFormat(...)";
            if (!it2.hasNext()) {
                break;
            }
            Tracks.Group next = it2.next();
            if (next.getType() == 1) {
                int i4 = i2;
                int i5 = 0;
                for (int i6 = next.length; i5 < i6; i6 = i6) {
                    Format trackFormat = next.getTrackFormat(i5);
                    Intrinsics.checkNotNullExpressionValue(trackFormat, str);
                    boolean zIsTrackSelected = next.isTrackSelected(i5);
                    if (zIsTrackSelected) {
                        i = i4;
                    }
                    List<AudioTrack> list = this.audioTracks;
                    int i7 = i4 + 1;
                    String str2 = trackFormat.language;
                    if (str2 == null) {
                        str2 = C.LANGUAGE_UNDETERMINED;
                    }
                    Intrinsics.checkNotNull(str2);
                    list.add(new AudioTrack(i4, i3, i5, str2, trackFormat.label, zIsTrackSelected));
                    i5++;
                    str = str;
                    i4 = i7;
                    next = next;
                    it2 = it2;
                    i = i;
                }
                it = it2;
                i3++;
                i2 = i4;
            } else {
                it = it2;
            }
            it2 = it;
        }
        VodAudioAdapter vodAudioAdapter = this.audioAdapter;
        if (vodAudioAdapter != null) {
            vodAudioAdapter.updateTracks(this.audioTracks, i);
        }
        this.subtitleTracks.clear();
        this.subtitleTracks.add(SubtitleTrack.INSTANCE.createOffOption());
        ImmutableList<Tracks.Group> groups2 = currentTracks.getGroups();
        Intrinsics.checkNotNullExpressionValue(groups2, "getGroups(...)");
        int i8 = 0;
        int i9 = 0;
        int i10 = 0;
        for (Tracks.Group group : groups2) {
            if (group.getType() == 3) {
                int i11 = group.length;
                int i12 = i9;
                int i13 = 0;
                while (i13 < i11) {
                    Format trackFormat2 = group.getTrackFormat(i13);
                    Intrinsics.checkNotNullExpressionValue(trackFormat2, "getTrackFormat(...)");
                    boolean zIsTrackSelected2 = group.isTrackSelected(i13);
                    if (zIsTrackSelected2) {
                        i8 = i12 + 1;
                    }
                    List<SubtitleTrack> list2 = this.subtitleTracks;
                    int i14 = i12 + 1;
                    String str3 = trackFormat2.language;
                    String str4 = str3 == null ? C.LANGUAGE_UNDETERMINED : str3;
                    Intrinsics.checkNotNull(str4);
                    list2.add(new SubtitleTrack(i12, i10, i13, str4, trackFormat2.label, false, zIsTrackSelected2, false, 160, null));
                    i13++;
                    i12 = i14;
                }
                i10++;
                i9 = i12;
            }
        }
        VodSubtitleAdapter vodSubtitleAdapter = this.subtitleAdapter;
        if (vodSubtitleAdapter != null) {
            vodSubtitleAdapter.updateTracks(this.subtitleTracks, i8);
        }
        if (this.isFunctionLayoutVisible) {
            RecyclerView recyclerView = this.rvContent;
            if (recyclerView == null) {
                Intrinsics.throwUninitializedPropertyAccessException("rvContent");
                recyclerView = null;
            }
            recyclerView.post(new Runnable() { // from class: com.studio.gpcpro.iptv.ui.vod.VodPlayerActivity$$ExternalSyntheticLambda10
                @Override // java.lang.Runnable
                public final void run() {
                    VodPlayerActivity.updateAvailableTracks$lambda$15(VodPlayerActivity.this);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void updateAvailableTracks$lambda$15(VodPlayerActivity this$0) {
        View view;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        int i = this$0.currentMenuTab;
        int selectedPosition = 0;
        if (i == 1) {
            VodAudioAdapter vodAudioAdapter = this$0.audioAdapter;
            if (vodAudioAdapter != null) {
                selectedPosition = vodAudioAdapter.getSelectedPosition();
            }
        } else {
            if (i != 2) {
                return;
            }
            VodSubtitleAdapter vodSubtitleAdapter = this$0.subtitleAdapter;
            if (vodSubtitleAdapter != null) {
                selectedPosition = vodSubtitleAdapter.getSelectedPosition();
            }
        }
        RecyclerView recyclerView = this$0.rvContent;
        if (recyclerView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rvContent");
            recyclerView = null;
        }
        RecyclerView.ViewHolder viewHolderFindViewHolderForAdapterPosition = recyclerView.findViewHolderForAdapterPosition(selectedPosition);
        if (viewHolderFindViewHolderForAdapterPosition == null || (view = viewHolderFindViewHolderForAdapterPosition.itemView) == null) {
            return;
        }
        view.requestFocus();
    }

    /* JADX INFO: Access modifiers changed from: private */
    private final boolean isDuplicateEpisode(VodEpisode current, VodEpisode candidate) {
        if (current == null || candidate == null) {
            return false;
        }
        if (current == candidate) {
            return true;
        }
        String currentUrl = current.getUrl() != null ? current.getUrl().trim() : "";
        String candidateUrl = candidate.getUrl() != null ? candidate.getUrl().trim() : "";
        if (!currentUrl.isEmpty() && currentUrl.equals(candidateUrl)) {
            return true;
        }
        if (current.getSeasonNumber() == candidate.getSeasonNumber()
                && current.getEpisodeNumber() > 0
                && current.getEpisodeNumber() == candidate.getEpisodeNumber()) {
            return true;
        }
        String currentTitle = current.getFullDisplayName() != null ? current.getFullDisplayName().trim() : "";
        String candidateTitle = candidate.getFullDisplayName() != null ? candidate.getFullDisplayName().trim() : "";
        return !currentTitle.isEmpty() && currentTitle.equalsIgnoreCase(candidateTitle);
    }

    private final int findNextNonDuplicateEpisodeIndex() {
        if (this.episodes.isEmpty()) {
            return -1;
        }
        VodEpisode current = (VodEpisode) CollectionsKt.getOrNull(this.episodes, this.currentEpisodeIndex);
        for (int i = this.currentEpisodeIndex + 1; i < this.episodes.size(); i++) {
            VodEpisode candidate = this.episodes.get(i);
            if (candidate.getSeasonNumber() != this.seasonNumber) {
                break;
            }
            if (current != null && isDuplicateEpisode(current, candidate)) {
                continue;
            }
            if (candidate.getUrl() == null || candidate.getUrl().trim().isEmpty()) {
                continue;
            }
            return i;
        }
        return -1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final boolean hasNextNonDuplicateEpisode() {
        return findNextNonDuplicateEpisodeIndex() >= 0;
    }

    public final void playNextEpisode() {
        int nextIndex = findNextNonDuplicateEpisodeIndex();
        if (nextIndex < 0) {
            return;
        }
        VodEpisode vodEpisode = this.episodes.get(nextIndex);
        int i2 = 0;
        for (VodEpisode ep : this.episodes) {
            if (ep.getSeasonNumber() == this.currentSeasonNumber) {
                if (ep == vodEpisode || (ep.getEpisodeNumber() == vodEpisode.getEpisodeNumber()
                        && ep.getUrl().equals(vodEpisode.getUrl()))) {
                    playEpisode(vodEpisode, i2);
                    return;
                }
                i2++;
            }
        }
        playEpisode(vodEpisode, -1);
    }

    private final void setupListeners() {
        ImageView imageView = this.btnBack;
        PlayerView playerView = null;
        if (imageView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnBack");
            imageView = null;
        }
        imageView.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.vod.VodPlayerActivity$$ExternalSyntheticLambda5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                VodPlayerActivity.setupListeners$lambda$18(VodPlayerActivity.this, view);
            }
        });
        ImageView imageView2 = this.btnPlay;
        if (imageView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnPlay");
            imageView2 = null;
        }
        imageView2.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.vod.VodPlayerActivity$$ExternalSyntheticLambda6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                VodPlayerActivity.setupListeners$lambda$19(VodPlayerActivity.this, view);
            }
        });
        ImageView imageView3 = this.btnShowMenu;
        if (imageView3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnShowMenu");
            imageView3 = null;
        }
        imageView3.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.vod.VodPlayerActivity$$ExternalSyntheticLambda7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                VodPlayerActivity.setupListeners$lambda$20(VodPlayerActivity.this, view);
            }
        });
        Button button = this.btnRetry;
        if (button == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnRetry");
            button = null;
        }
        button.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.vod.VodPlayerActivity$$ExternalSyntheticLambda8
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                VodPlayerActivity.setupListeners$lambda$21(VodPlayerActivity.this, view);
            }
        });
        SeekBar seekBar = this.seekBar;
        if (seekBar == null) {
            Intrinsics.throwUninitializedPropertyAccessException("seekBar");
            seekBar = null;
        }
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: com.studio.gpcpro.iptv.ui.vod.VodPlayerActivity.setupListeners.5
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar2, int progress, boolean fromUser) {
                if (fromUser) {
                    ExoPlayer exoPlayer = VodPlayerActivity.this.exoPlayer;
                    long duration = ((exoPlayer != null ? exoPlayer.getDuration() : 0L) * ((long) progress)) / ((long) 1000);
                    TextView textView = VodPlayerActivity.this.tvCurrentTime;
                    TextView textView2 = null;
                    if (textView == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("tvCurrentTime");
                        textView = null;
                    }
                    textView.setText(VodPlayerActivity.this.formatTime(duration));
                    TextView textView3 = VodPlayerActivity.this.tvSeekPreview;
                    if (textView3 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("tvSeekPreview");
                        textView3 = null;
                    }
                    textView3.setText(VodPlayerActivity.this.formatTime(duration));
                    TextView textView4 = VodPlayerActivity.this.tvSeekPreview;
                    if (textView4 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("tvSeekPreview");
                    } else {
                        textView2 = textView4;
                    }
                    textView2.setVisibility(0);
                }
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar2) {
                VodPlayerActivity.this.isUserSeeking = true;
                VodPlayerActivity.this.handler.removeCallbacks(VodPlayerActivity.this.hideControlsRunnable);
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar2) {
                VodPlayerActivity.this.isUserSeeking = false;
                ExoPlayer exoPlayer = VodPlayerActivity.this.exoPlayer;
                long duration = ((exoPlayer != null ? exoPlayer.getDuration() : 0L) * ((long) (seekBar2 != null ? seekBar2.getProgress() : 0))) / ((long) 1000);
                ExoPlayer exoPlayer2 = VodPlayerActivity.this.exoPlayer;
                if (exoPlayer2 != null) {
                    exoPlayer2.seekTo(duration);
                }
                TextView textView = VodPlayerActivity.this.tvSeekPreview;
                if (textView == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("tvSeekPreview");
                    textView = null;
                }
                textView.setVisibility(8);
                VodPlayerActivity.this.resetControlsTimeout();
            }
        });
        SeekBar seekBar2 = this.seekbarFunction;
        if (seekBar2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("seekbarFunction");
            seekBar2 = null;
        }
        seekBar2.setEnabled(false);
        PlayerView playerView2 = this.playerView;
        if (playerView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("playerView");
        } else {
            playerView = playerView2;
        }
        VodGestureTouchListener vodGestureTouchListener = new VodGestureTouchListener(this);
        playerView.setOnTouchListener(vodGestureTouchListener);
        RelativeLayout relativeLayout = this.seekbarLayout;
        if (relativeLayout != null) {
            relativeLayout.setOnTouchListener(vodGestureTouchListener);
        }
        View viewFindViewById = findViewById(R.id.btnPip);
        if (viewFindViewById != null) {
            viewFindViewById.setOnClickListener(new PipClickListener(this));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupListeners$lambda$18(VodPlayerActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onBackPressed();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupListeners$lambda$19(VodPlayerActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.togglePlayPause();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupListeners$lambda$20(VodPlayerActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.showFunctionLayout();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupListeners$lambda$21(VodPlayerActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.hideError();
        this$0.hasRestoredProgress = false;
        this$0.playVideo();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupListeners$lambda$22(VodPlayerActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.toggleControls();
    }

    private final void playVideo() {
        ExoPlayer exoPlayer;
        if (this.vodUrl == null) {
            return;
        }
        String str = this.vodTitle;
        String str2 = this.seriesName;
        PlayerHeartbeatHelper.setVodPlaying(this, str, str2);
        AptabaseClient.trackVodPlay(str, null, str2);
        showLoading("Conectando...");
        try {
            MediaItem mediaItemFromUri = MediaItem.fromUri(CustomDnsResolver.resolveStreamUrl(this, this.vodUrl));
            Intrinsics.checkNotNullExpressionValue(mediaItemFromUri, "fromUri(...)");
            ExoPlayer exoPlayer2 = this.exoPlayer;
            if (exoPlayer2 != null) {
                exoPlayer2.setMediaItem(mediaItemFromUri);
            }
            ExoPlayer exoPlayer3 = this.exoPlayer;
            if (exoPlayer3 != null) {
                exoPlayer3.prepare();
            }
            ExoPlayer exoPlayer4 = this.exoPlayer;
            if (exoPlayer4 != null) {
                exoPlayer4.setPlayWhenReady(true);
            }
            if (this.currentSpeed != 1.0f && (exoPlayer = this.exoPlayer) != null) {
                exoPlayer.setPlaybackParameters(new PlaybackParameters(this.currentSpeed));
            }
        } catch (Exception e) {
            showError("Erro ao iniciar: " + e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void togglePlayPause() {
        ExoPlayer exoPlayer = this.exoPlayer;
        if (exoPlayer != null) {
            if (exoPlayer.isPlaying()) {
                exoPlayer.pause();
            } else {
                hideError();
                if (exoPlayer.getPlayerError() != null) {
                    exoPlayer.prepare();
                }
                int playbackState = exoPlayer.getPlaybackState();
                if (playbackState == 1) {
                    exoPlayer.prepare();
                }
                if (playbackState == 4) {
                    exoPlayer.seekTo(0L);
                    exoPlayer.prepare();
                }
                exoPlayer.play();
            }
            updatePlayButton();
        }
        resetControlsTimeout();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void updatePlayButton() {
        ExoPlayer exoPlayer = this.exoPlayer;
        boolean z = false;
        if (exoPlayer != null && exoPlayer.isPlaying()) {
            z = true;
        }
        ImageView imageView = this.btnPlay;
        if (imageView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnPlay");
            imageView = null;
        }
        imageView.setSelected(!z);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void seekRelative(long deltaMs) {
        ExoPlayer exoPlayer = this.exoPlayer;
        if (exoPlayer != null) {
            long currentPosition = exoPlayer.getCurrentPosition();
            long duration = exoPlayer.getDuration();
            if (duration > 0) {
                exoPlayer.seekTo(RangesKt.coerceIn(currentPosition + deltaMs, 0L, duration));
            }
        }
        resetControlsTimeout();
    }

    private final void startLongPressSeek(int direction) {
        if (this.isLongPressing) {
            return;
        }
        this.isLongPressing = true;
        this.longPressSeekDirection = direction;
        this.longPressSeekMultiplier = 1;
        ExoPlayer exoPlayer = this.exoPlayer;
        this.longPressStartPosition = exoPlayer != null ? exoPlayer.getCurrentPosition() : 0L;
        ExoPlayer exoPlayer2 = this.exoPlayer;
        if (exoPlayer2 != null) {
            exoPlayer2.pause();
        }
        showControls();
        this.handler.removeCallbacks(this.hideControlsRunnable);
        this.handler.postDelayed(this.longPressSeekRunnable, this.LONG_PRESS_INITIAL_DELAY);
    }

    private final void stopLongPressSeek() {
        if (this.isLongPressing) {
            this.isLongPressing = false;
            this.handler.removeCallbacks(this.longPressSeekRunnable);
            long j = this.longPressStartPosition + (this.LONG_PRESS_SEEK_INCREMENT * ((long) this.longPressSeekDirection) * ((long) this.longPressSeekMultiplier));
            ExoPlayer exoPlayer = this.exoPlayer;
            long jCoerceIn = RangesKt.coerceIn(j, 0L, exoPlayer != null ? exoPlayer.getDuration() : 0L);
            ExoPlayer exoPlayer2 = this.exoPlayer;
            if (exoPlayer2 != null) {
                exoPlayer2.seekTo(jCoerceIn);
            }
            ExoPlayer exoPlayer3 = this.exoPlayer;
            if (exoPlayer3 != null) {
                exoPlayer3.play();
            }
            TextView textView = this.tvSeekPreview;
            if (textView == null) {
                Intrinsics.throwUninitializedPropertyAccessException("tvSeekPreview");
                textView = null;
            }
            textView.setVisibility(8);
            resetControlsTimeout();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void updateProgress() {
        ExoPlayer exoPlayer;
        if (this.isUserSeeking || (exoPlayer = this.exoPlayer) == null) {
            return;
        }
        long currentPosition = exoPlayer.getCurrentPosition();
        long duration = exoPlayer.getDuration();
        long bufferedPosition = exoPlayer.getBufferedPosition();
        if (duration > 0) {
            long j = 1000;
            int i = (int) ((currentPosition * j) / duration);
            int i2 = (int) ((bufferedPosition * j) / duration);
            SeekBar seekBar = this.seekBar;
            LinearLayout linearLayout = null;
            if (seekBar == null) {
                Intrinsics.throwUninitializedPropertyAccessException("seekBar");
                seekBar = null;
            }
            seekBar.setProgress(i);
            SeekBar seekBar2 = this.seekBar;
            if (seekBar2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("seekBar");
                seekBar2 = null;
            }
            seekBar2.setSecondaryProgress(i2);
            SeekBar seekBar3 = this.seekbarFunction;
            if (seekBar3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("seekbarFunction");
                seekBar3 = null;
            }
            seekBar3.setProgress(i);
            SeekBar seekBar4 = this.seekbarFunction;
            if (seekBar4 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("seekbarFunction");
                seekBar4 = null;
            }
            seekBar4.setSecondaryProgress(i2);
            TextView textView = this.tvCurrentTime;
            if (textView == null) {
                Intrinsics.throwUninitializedPropertyAccessException("tvCurrentTime");
                textView = null;
            }
            textView.setText(formatTime(currentPosition));
            TextView textView2 = this.tvDuration;
            if (textView2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("tvDuration");
                textView2 = null;
            }
            textView2.setText(formatTime(duration));
            long j2 = duration - currentPosition;
            boolean z = (this.episodes.isEmpty() ^ true) && this.currentEpisodeIndex + 1 < this.episodes.size();
            if (!z || 1 > j2 || j2 >= 60001 || this.isFunctionLayoutVisible) {
                if (j2 > 60000 || !z) {
                    LinearLayout linearLayout2 = this.nextEpisodeContainer;
                    if (linearLayout2 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("nextEpisodeContainer");
                    } else {
                        linearLayout = linearLayout2;
                    }
                    linearLayout.setVisibility(8);
                    return;
                }
                return;
            }
            LinearLayout linearLayout3 = this.nextEpisodeContainer;
            if (linearLayout3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("nextEpisodeContainer");
                linearLayout3 = null;
            }
            if (linearLayout3.getVisibility() != 0) {
                LinearLayout linearLayout4 = this.nextEpisodeContainer;
                if (linearLayout4 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("nextEpisodeContainer");
                    linearLayout4 = null;
                }
                linearLayout4.setVisibility(0);
                LinearLayout linearLayout5 = this.nextEpisodeContainer;
                if (linearLayout5 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("nextEpisodeContainer");
                } else {
                    linearLayout = linearLayout5;
                }
                linearLayout.animate().alpha(1.0f).setDuration(300L).start();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final String formatTime(long ms) {
        long j = ms / ((long) 1000);
        long j2 = 3600;
        long j3 = j / j2;
        long j4 = 60;
        long j5 = (j % j2) / j4;
        long j6 = j % j4;
        if (j3 > 0) {
            StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
            String str = String.format("%d:%02d:%02d", Arrays.copyOf(new Object[]{Long.valueOf(j3), Long.valueOf(j5), Long.valueOf(j6)}, 3));
            Intrinsics.checkNotNullExpressionValue(str, "format(...)");
            return str;
        }
        StringCompanionObject stringCompanionObject2 = StringCompanionObject.INSTANCE;
        String str2 = String.format("%02d:%02d", Arrays.copyOf(new Object[]{Long.valueOf(j5), Long.valueOf(j6)}, 2));
        Intrinsics.checkNotNullExpressionValue(str2, "format(...)");
        return str2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void toggleControls() {
        if (this.isFunctionLayoutVisible) {
            hideFunctionLayout();
        } else if (this.isControlsVisible) {
            hideControls();
        } else {
            showControls();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void showControls() {
        this.isControlsVisible = true;
        RelativeLayout relativeLayout = this.seekbarLayout;
        if (relativeLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("seekbarLayout");
            relativeLayout = null;
        }
        relativeLayout.animate().alpha(1.0f).setDuration(200L).withStartAction(new Runnable() { // from class: com.studio.gpcpro.iptv.ui.vod.VodPlayerActivity$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                VodPlayerActivity.showControls$lambda$26(VodPlayerActivity.this);
            }
        }).withEndAction(new Runnable() { // from class: com.studio.gpcpro.iptv.ui.vod.VodPlayerActivity$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                VodPlayerActivity.showControls$lambda$27(VodPlayerActivity.this);
            }
        }).start();
        resetControlsTimeout();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void showControls$lambda$26(VodPlayerActivity this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        RelativeLayout relativeLayout = this$0.seekbarLayout;
        if (relativeLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("seekbarLayout");
            relativeLayout = null;
        }
        relativeLayout.setVisibility(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void showControls$lambda$27(VodPlayerActivity this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        ImageView imageView = this$0.btnPlay;
        if (imageView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnPlay");
            imageView = null;
        }
        imageView.requestFocus();
    }

    private final void hideControls() {
        ExoPlayer exoPlayer = this.exoPlayer;
        if (exoPlayer == null || !exoPlayer.isPlaying() || this.isFunctionLayoutVisible) {
            return;
        }
        this.isControlsVisible = false;
        RelativeLayout relativeLayout = this.seekbarLayout;
        if (relativeLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("seekbarLayout");
            relativeLayout = null;
        }
        relativeLayout.animate().alpha(0.0f).setDuration(200L).withEndAction(new Runnable() { // from class: com.studio.gpcpro.iptv.ui.vod.VodPlayerActivity$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                VodPlayerActivity.hideControls$lambda$28(VodPlayerActivity.this);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void hideControls$lambda$28(VodPlayerActivity this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        RelativeLayout relativeLayout = this$0.seekbarLayout;
        if (relativeLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("seekbarLayout");
            relativeLayout = null;
        }
        relativeLayout.setVisibility(8);
    }

    private final void showFunctionLayout() {
        this.handler.removeCallbacks(this.hideControlsRunnable);
        this.isFunctionLayoutVisible = true;
        RelativeLayout relativeLayout = this.seekbarLayout;
        RecyclerView recyclerView = null;
        if (relativeLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("seekbarLayout");
            relativeLayout = null;
        }
        relativeLayout.setVisibility(8);
        RelativeLayout relativeLayout2 = this.functionLayout;
        if (relativeLayout2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("functionLayout");
            relativeLayout2 = null;
        }
        relativeLayout2.setVisibility(0);
        RelativeLayout relativeLayout3 = this.functionLayout;
        if (relativeLayout3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("functionLayout");
            relativeLayout3 = null;
        }
        relativeLayout3.setAlpha(0.0f);
        RelativeLayout relativeLayout4 = this.functionLayout;
        if (relativeLayout4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("functionLayout");
            relativeLayout4 = null;
        }
        relativeLayout4.animate().alpha(1.0f).setDuration(200L).start();
        RecyclerView recyclerView2 = this.rvMenuTabs;
        if (recyclerView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rvMenuTabs");
        } else {
            recyclerView = recyclerView2;
        }
        recyclerView.post(new Runnable() { // from class: com.studio.gpcpro.iptv.ui.vod.VodPlayerActivity$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                VodPlayerActivity.showFunctionLayout$lambda$29(VodPlayerActivity.this);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void showFunctionLayout$lambda$29(VodPlayerActivity this$0) {
        View view;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        RecyclerView recyclerView = this$0.rvMenuTabs;
        if (recyclerView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rvMenuTabs");
            recyclerView = null;
        }
        RecyclerView.ViewHolder viewHolderFindViewHolderForAdapterPosition = recyclerView.findViewHolderForAdapterPosition(0);
        if (viewHolderFindViewHolderForAdapterPosition == null || (view = viewHolderFindViewHolderForAdapterPosition.itemView) == null) {
            return;
        }
        view.requestFocus();
    }

    private final void hideFunctionLayout() {
        this.isFunctionLayoutVisible = false;
        RelativeLayout relativeLayout = this.functionLayout;
        if (relativeLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("functionLayout");
            relativeLayout = null;
        }
        relativeLayout.animate().alpha(0.0f).setDuration(200L).withEndAction(new Runnable() { // from class: com.studio.gpcpro.iptv.ui.vod.VodPlayerActivity$$ExternalSyntheticLambda13
            @Override // java.lang.Runnable
            public final void run() {
                VodPlayerActivity.hideFunctionLayout$lambda$30(VodPlayerActivity.this);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void hideFunctionLayout$lambda$30(VodPlayerActivity this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        RelativeLayout relativeLayout = this$0.functionLayout;
        ImageView imageView = null;
        if (relativeLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("functionLayout");
            relativeLayout = null;
        }
        relativeLayout.setVisibility(8);
        RelativeLayout relativeLayout2 = this$0.seekbarLayout;
        if (relativeLayout2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("seekbarLayout");
            relativeLayout2 = null;
        }
        relativeLayout2.setVisibility(0);
        RelativeLayout relativeLayout3 = this$0.seekbarLayout;
        if (relativeLayout3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("seekbarLayout");
            relativeLayout3 = null;
        }
        relativeLayout3.setAlpha(1.0f);
        this$0.isControlsVisible = true;
        ImageView imageView2 = this$0.btnPlay;
        if (imageView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnPlay");
        } else {
            imageView = imageView2;
        }
        imageView.requestFocus();
        this$0.resetControlsTimeout();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void resetControlsTimeout() {
        this.handler.removeCallbacks(this.hideControlsRunnable);
        this.handler.postDelayed(this.hideControlsRunnable, 5000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void showLoading(String message) {
        TextView textView = this.loadingText;
        FrameLayout frameLayout = null;
        if (textView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("loadingText");
            textView = null;
        }
        textView.setText(message);
        FrameLayout frameLayout2 = this.loadingContainer;
        if (frameLayout2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("loadingContainer");
        } else {
            frameLayout = frameLayout2;
        }
        frameLayout.setVisibility(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void hideLoading() {
        FrameLayout frameLayout = this.loadingContainer;
        if (frameLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("loadingContainer");
            frameLayout = null;
        }
        frameLayout.setVisibility(8);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void showError(String message) {
        TextView textView = this.errorMessage;
        LinearLayout linearLayout = null;
        if (textView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("errorMessage");
            textView = null;
        }
        textView.setText(message);
        LinearLayout linearLayout2 = this.errorContainer;
        if (linearLayout2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("errorContainer");
        } else {
            linearLayout = linearLayout2;
        }
        linearLayout.setVisibility(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void hideError() {
        LinearLayout linearLayout = this.errorContainer;
        if (linearLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("errorContainer");
            linearLayout = null;
        }
        linearLayout.setVisibility(8);
    }

    /* JADX WARN: Code restructure failed: missing block: B:138:0x015f, code lost:
    
        if (kotlin.jvm.internal.Intrinsics.areEqual(r0, r4) != false) goto L139;
     */
    /* JADX WARN: Code restructure failed: missing block: B:187:0x01e2, code lost:
    
        if (kotlin.jvm.internal.Intrinsics.areEqual(r0, r4) != false) goto L188;
     */
    @Override // androidx.appcompat.app.AppCompatActivity, android.app.Activity, android.view.KeyEvent.Callback
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == 4) {
            if (this.isFunctionLayoutVisible) {
                hideFunctionLayout();
                return true;
            }
            return super.onKeyDown(keyCode, event);
        }
        if (keyCode == 82) {
            if (!this.isFunctionLayoutVisible) {
                showFunctionLayout();
            } else {
                hideFunctionLayout();
            }
            return true;
        }
        if (!this.isFunctionLayoutVisible) {
            if (keyCode == 22 || keyCode == 90) {
                seekRelative(SEEK_INCREMENT);
                showControls();
                return true;
            }
            if (keyCode == 21 || keyCode == 89) {
                seekRelative(-SEEK_INCREMENT);
                showControls();
                return true;
            }
            if (keyCode == 23 || keyCode == 66 || keyCode == 85) {
                togglePlayPause();
                showControls();
                return true;
            }
            if (keyCode == 19 || keyCode == 20) {
                showControls();
                return true;
            }
        }
        if (keyCode == 126) {
            if (this.exoPlayer != null) {
                this.exoPlayer.play();
            }
            return true;
        }
        if (keyCode == 127) {
            if (this.exoPlayer != null) {
                this.exoPlayer.pause();
            }
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onKeyDown$lambda$31(VodPlayerActivity this$0) {
        View view;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        RecyclerView recyclerView = this$0.rvContent;
        if (recyclerView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rvContent");
            recyclerView = null;
        }
        RecyclerView.ViewHolder viewHolderFindViewHolderForAdapterPosition = recyclerView.findViewHolderForAdapterPosition(0);
        if (viewHolderFindViewHolderForAdapterPosition == null || (view = viewHolderFindViewHolderForAdapterPosition.itemView) == null) {
            return;
        }
        view.requestFocus();
    }

    @Override // android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        if ((keyCode == 21 || keyCode == 22) && this.isLongPressing) {
            stopLongPressSeek();
            return true;
        }
        return super.onKeyUp(keyCode, event);
    }

    @Override // androidx.activity.ComponentActivity, android.app.Activity
    @Deprecated(message = "Deprecated in Java")
    public void onBackPressed() {
        if (this.isFunctionLayoutVisible) {
            hideFunctionLayout();
        } else {
            saveCurrentProgress();
            super.onBackPressed();
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onPause() {
        ExoPlayer exoPlayer;
        super.onPause();
        saveCurrentProgress();
        if ((Build.VERSION.SDK_INT < 24 || !isInPictureInPictureMode()) && (exoPlayer = this.exoPlayer) != null) {
            com.studio.gpcpro.iptv.utils.PlayerHeartbeatHelper.stopPlaying(this);
            exoPlayer.pause();
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        PlayerHeartbeatHelper.stopPlaying(this);
        PlayerStatsHelper.stopBitrateMonitor();
        super.onDestroy();
        ScreenKeepAliveManager.INSTANCE.deactivate(this);
        saveCurrentProgress();
        this.handler.removeCallbacks(this.hideControlsRunnable);
        this.handler.removeCallbacks(this.updateProgressRunnable);
        this.handler.removeCallbacks(this.saveProgressRunnable);
        this.handler.removeCallbacks(this.longPressSeekRunnable);
        ExoPlayer exoPlayer = this.exoPlayer;
        if (exoPlayer != null) {
            exoPlayer.release();
        }
        this.exoPlayer = null;
        PipActionsHelper.unregisterReceiver(this);
    }

    private final String getProgressKey() {
        if (this.isMovie) {
            String str = this.movieId;
            return str == null ? this.vodUrl : str;
        }
        String str2 = this.seriesId;
        if (str2 == null) {
            return null;
        }
        return str2 + "_s" + this.seasonNumber + "_e" + this.episodeNumber;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void saveCurrentProgress() {
        String progressKey;
        ExoPlayer exoPlayer = this.exoPlayer;
        if (exoPlayer == null) {
            return;
        }
        long currentPosition = exoPlayer.getCurrentPosition();
        if (currentPosition >= 1000 && (progressKey = getProgressKey()) != null) {
            WatchProgressHelper.save(this, progressKey, currentPosition, exoPlayer.getDuration(), this.seriesId, this.seasonNumber, this.episodeNumber, this.isMovie);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void restoreSavedProgress() {
        String progressKey;
        ExoPlayer exoPlayer = this.exoPlayer;
        if (exoPlayer == null || (progressKey = getProgressKey()) == null) {
            return;
        }
        SharedPreferences sharedPreferences = this.progressPrefs;
        if (sharedPreferences == null) {
            Intrinsics.throwUninitializedPropertyAccessException("progressPrefs");
            sharedPreferences = null;
        }
        long j = sharedPreferences.getLong(progressKey, 0L);
        if (j > 1000) {
            exoPlayer.seekTo(j);
            Toast.makeText(this, "Continuando de " + formatTime(j), 0).show();
        }
    }
}

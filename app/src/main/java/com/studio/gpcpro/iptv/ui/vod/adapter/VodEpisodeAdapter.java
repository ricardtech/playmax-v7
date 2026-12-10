package com.studio.gpcpro.iptv.ui.vod.adapter;

import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;
import com.studio.gpcpro.R;
import com.studio.gpcpro.iptv.ui.vod.model.VodEpisode;
import java.util.List;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: VodEpisodeAdapter.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class VodEpisodeAdapter extends RecyclerView.Adapter<VodEpisodeAdapter.EpisodeViewHolder> {
    private int currentPlayingPosition;
    private List<VodEpisode> episodes;
    private final Function2<VodEpisode, Integer, Unit> onEpisodeClick;
    private int selectedPosition;

    /* JADX WARN: Multi-variable type inference failed */
    public VodEpisodeAdapter(List<VodEpisode> episodes, Function2<? super VodEpisode, ? super Integer, Unit> onEpisodeClick) {
        Intrinsics.checkNotNullParameter(episodes, "episodes");
        Intrinsics.checkNotNullParameter(onEpisodeClick, "onEpisodeClick");
        this.episodes = episodes;
        this.onEpisodeClick = (kotlin.jvm.functions.Function2) onEpisodeClick;
        this.currentPlayingPosition = -1;
    }

    /* JADX INFO: compiled from: VodEpisodeAdapter.kt */
        public final class EpisodeViewHolder extends RecyclerView.ViewHolder {
        private final ImageView playingIndicator;
        final /* synthetic */ VodEpisodeAdapter this$0;
        private final TextView tvEpisodeName;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public EpisodeViewHolder(VodEpisodeAdapter vodEpisodeAdapter, View itemView) {
            super(itemView);
            this.this$0 = vodEpisodeAdapter;
            Intrinsics.checkNotNullParameter(itemView, "itemView");
            View viewFindViewById = itemView.findViewById(R.id.tv_episode_name);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById, "findViewById(...)");
            this.tvEpisodeName = (TextView) viewFindViewById;
            View viewFindViewById2 = itemView.findViewById(R.id.playing_indicator);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById2, "findViewById(...)");
            this.playingIndicator = (ImageView) viewFindViewById2;
        }

        public final void bind(final VodEpisode episode, final int position) {
            Intrinsics.checkNotNullParameter(episode, "episode");
            this.tvEpisodeName.setText(episode.getDisplayName());
            this.playingIndicator.setVisibility(position == VodEpisodeAdapter.this.currentPlayingPosition ? 0 : 8);
            this.itemView.setSelected(position == VodEpisodeAdapter.this.selectedPosition);
            View view = this.itemView;
            final VodEpisodeAdapter vodEpisodeAdapter = VodEpisodeAdapter.this;
            view.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.vod.adapter.VodEpisodeAdapter$EpisodeViewHolder$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    VodEpisodeAdapter.EpisodeViewHolder.bind$lambda$0(vodEpisodeAdapter, position, episode, view2);
                }
            });
            this.itemView.setOnKeyListener(new View.OnKeyListener() { // from class: com.studio.gpcpro.iptv.ui.vod.adapter.VodEpisodeAdapter$EpisodeViewHolder$$ExternalSyntheticLambda1
                @Override // android.view.View.OnKeyListener
                public final boolean onKey(View view2, int i, KeyEvent keyEvent) {
                    return VodEpisodeAdapter.EpisodeViewHolder.bind$lambda$1(EpisodeViewHolder.this, view2, i, keyEvent);
                }
            });
            View view2 = this.itemView;
            final VodEpisodeAdapter vodEpisodeAdapter2 = VodEpisodeAdapter.this;
            view2.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.studio.gpcpro.iptv.ui.vod.adapter.VodEpisodeAdapter$EpisodeViewHolder$$ExternalSyntheticLambda2
                @Override // android.view.View.OnFocusChangeListener
                public final void onFocusChange(View view3, boolean z) {
                    VodEpisodeAdapter.EpisodeViewHolder.bind$lambda$2(vodEpisodeAdapter2, position, view3, z);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void bind$lambda$0(VodEpisodeAdapter this$0, int i, VodEpisode episode, View view) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            Intrinsics.checkNotNullParameter(episode, "$episode");
            int i2 = this$0.selectedPosition;
            this$0.selectedPosition = i;
            this$0.notifyItemChanged(i2);
            this$0.notifyItemChanged(this$0.selectedPosition);
            this$0.onEpisodeClick.invoke(episode, Integer.valueOf(i));
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final boolean bind$lambda$1(EpisodeViewHolder this$0, View view, int i, KeyEvent keyEvent) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            if (keyEvent.getAction() != 0 || (i != 23 && i != 66)) {
                return false;
            }
            this$0.itemView.performClick();
            return true;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void bind$lambda$2(VodEpisodeAdapter this$0, int i, View view, boolean z) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            if (z) {
                int i2 = this$0.selectedPosition;
                this$0.selectedPosition = i;
                this$0.notifyItemChanged(i2);
                this$0.notifyItemChanged(this$0.selectedPosition);
            }
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public EpisodeViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        Intrinsics.checkNotNullParameter(parent, "parent");
        View viewInflate = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_vod_episode, parent, false);
        Intrinsics.checkNotNull(viewInflate);
        return new EpisodeViewHolder(this, viewInflate);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(EpisodeViewHolder holder, int position) {
        Intrinsics.checkNotNullParameter(holder, "holder");
        holder.bind(this.episodes.get(position), position);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.episodes.size();
    }

    public final void setCurrentPlayingPosition(int position) {
        int i = this.currentPlayingPosition;
        this.currentPlayingPosition = position;
        this.selectedPosition = position;
        if (i >= 0) {
            notifyItemChanged(i);
        }
        if (position >= 0) {
            notifyItemChanged(position);
        }
    }

    public final void updateEpisodes(List<VodEpisode> newEpisodes) {
        Intrinsics.checkNotNullParameter(newEpisodes, "newEpisodes");
        this.episodes = newEpisodes;
        notifyDataSetChanged();
    }

    public final int getSelectedPosition() {
        return this.selectedPosition;
    }
}

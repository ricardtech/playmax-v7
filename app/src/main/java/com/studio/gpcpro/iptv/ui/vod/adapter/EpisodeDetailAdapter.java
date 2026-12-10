package com.studio.gpcpro.iptv.ui.vod.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.exifinterface.media.ExifInterface;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.studio.gpcpro.R;
import com.studio.gpcpro.iptv.model.SeriesEpisodeExtraInfo;
import com.studio.gpcpro.iptv.model.SeriesEpisodeInfo;
import java.util.List;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: EpisodeDetailAdapter.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class EpisodeDetailAdapter extends RecyclerView.Adapter<EpisodeDetailAdapter.EpisodeViewHolder> {
    private final Context context;
    private List<SeriesEpisodeInfo> episodes;
    private final Function2<SeriesEpisodeInfo, Integer, Unit> onEpisodeClick;

    /* JADX WARN: Multi-variable type inference failed */
    public EpisodeDetailAdapter(Context context, Function2<? super SeriesEpisodeInfo, ? super Integer, Unit> onEpisodeClick) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(onEpisodeClick, "onEpisodeClick");
        this.context = context;
        this.onEpisodeClick = (kotlin.jvm.functions.Function2) onEpisodeClick;
        this.episodes = CollectionsKt.emptyList();
    }

    public final void setEpisodes(List<SeriesEpisodeInfo> list) {
        Intrinsics.checkNotNullParameter(list, "list");
        this.episodes = list;
        notifyDataSetChanged();
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public EpisodeViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        Intrinsics.checkNotNullParameter(parent, "parent");
        View viewInflate = LayoutInflater.from(this.context).inflate(R.layout.item_episodio, parent, false);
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

    /* JADX INFO: compiled from: EpisodeDetailAdapter.kt */
        public final class EpisodeViewHolder extends RecyclerView.ViewHolder {
        private final View focusSelector;
        private final ImageView ivThumbnail;
        final /* synthetic */ EpisodeDetailAdapter this$0;
        private final TextView tvEpisodeNumber;
        private final TextView tvEpisodeTitle;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public EpisodeViewHolder(EpisodeDetailAdapter episodeDetailAdapter, View itemView) {
            super(itemView);
            this.this$0 = episodeDetailAdapter;
            Intrinsics.checkNotNullParameter(itemView, "itemView");
            View viewFindViewById = itemView.findViewById(R.id.iv_episode_thumbnail);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById, "findViewById(...)");
            this.ivThumbnail = (ImageView) viewFindViewById;
            View viewFindViewById2 = itemView.findViewById(R.id.tv_episode_number);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById2, "findViewById(...)");
            this.tvEpisodeNumber = (TextView) viewFindViewById2;
            View viewFindViewById3 = itemView.findViewById(R.id.tv_episode_title);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById3, "findViewById(...)");
            this.tvEpisodeTitle = (TextView) viewFindViewById3;
            this.focusSelector = itemView.findViewById(R.id.episode_focus_selector);
            itemView.setFocusable(true);
            itemView.setFocusableInTouchMode(false);
        }

        public final void bind(SeriesEpisodeInfo episode, int position) {
            String movieImage;
            Intrinsics.checkNotNullParameter(episode, "episode");
            Integer episodeNum = episode.getEpisodeNum();
            int iIntValue = episodeNum != null ? episodeNum.intValue() : position + 1;
            Integer season = episode.getSeason();
            int iIntValue2 = season != null ? season.intValue() : 1;
            this.tvEpisodeNumber.setText(ExifInterface.LATITUDE_SOUTH + iIntValue2 + ".E" + iIntValue);
            String title = episode.getTitle();
            String coverBig = null;
            if (title == null) {
                SeriesEpisodeExtraInfo info = episode.getInfo();
                title = info != null ? info.getName() : null;
                if (title == null) {
                    title = "Episódio " + iIntValue;
                }
            }
            this.tvEpisodeTitle.setText(title);
            SeriesEpisodeExtraInfo info2 = episode.getInfo();
            if (info2 == null || (movieImage = info2.getMovieImage()) == null) {
                SeriesEpisodeExtraInfo info3 = episode.getInfo();
                if (info3 != null) {
                    coverBig = info3.getCoverBig();
                }
            } else {
                coverBig = movieImage;
            }
            String str = coverBig;
            if (str != null && str.length() != 0) {
                Glide.with(EpisodeDetailAdapter.this.context).load(coverBig).placeholder(R.drawable.loading).error(R.drawable.loading).centerCrop().into(this.ivThumbnail);
            } else {
                this.ivThumbnail.setImageResource(R.drawable.loading);
            }
            View view = this.itemView;
            final EpisodeDetailAdapter episodeDetailAdapter = EpisodeDetailAdapter.this;
            view.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.vod.adapter.EpisodeDetailAdapter$EpisodeViewHolder$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    EpisodeDetailAdapter.EpisodeViewHolder.bind$lambda$0(EpisodeViewHolder.this, episodeDetailAdapter, view2);
                }
            });
            this.itemView.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.studio.gpcpro.iptv.ui.vod.adapter.EpisodeDetailAdapter$EpisodeViewHolder$$ExternalSyntheticLambda1
                @Override // android.view.View.OnFocusChangeListener
                public final void onFocusChange(View view2, boolean z) {
                    EpisodeDetailAdapter.EpisodeViewHolder.bind$lambda$1(EpisodeViewHolder.this, view2, z);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void bind$lambda$0(EpisodeViewHolder this$0, EpisodeDetailAdapter this$1, View view) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            Intrinsics.checkNotNullParameter(this$1, "this$1");
            int adapterPosition = this$0.getAdapterPosition();
            if (adapterPosition != -1) {
                this$1.onEpisodeClick.invoke(this$1.episodes.get(adapterPosition), Integer.valueOf(adapterPosition));
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void bind$lambda$1(EpisodeViewHolder this$0, View view, boolean z) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            View view2 = this$0.focusSelector;
            if (view2 != null) {
                view2.setSelected(z);
            }
            View view3 = this$0.focusSelector;
            if (view3 != null) {
                view3.setPressed(z);
            }
            View view4 = this$0.focusSelector;
            if (view4 != null) {
                view4.refreshDrawableState();
            }
            view.setScaleX(z ? 1.05f : 1.0f);
            view.setScaleY(z ? 1.05f : 1.0f);
        }
    }
}

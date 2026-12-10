package com.studio.gpcpro.iptv.ui.vod.adapter;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.studio.gpcpro.R;
import com.studio.gpcpro.iptv.api.TmdbClient;
import com.studio.gpcpro.iptv.model.tmdb.TmdbPersonCastItem;
import java.util.List;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ActorMovieAdapter.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class ActorMovieAdapter extends RecyclerView.Adapter<ActorMovieAdapter.ViewHolder> {
    private List<TmdbPersonCastItem> items = CollectionsKt.emptyList();
    private final Function1<TmdbPersonCastItem, Unit> onItemClick;

    public ActorMovieAdapter() {
        this.onItemClick = null;
    }

    public ActorMovieAdapter(Function1<? super TmdbPersonCastItem, Unit> onItemClick) {
        this.onItemClick = (Function1<TmdbPersonCastItem, Unit>) onItemClick;
    }

    public final void setItems(List<TmdbPersonCastItem> list) {
        Intrinsics.checkNotNullParameter(list, "list");
        this.items = list;
        notifyDataSetChanged();
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        Intrinsics.checkNotNullParameter(parent, "parent");
        View viewInflate = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_actor_movie, parent, false);
        Intrinsics.checkNotNull(viewInflate);
        return new ViewHolder(this, viewInflate);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(ViewHolder holder, int position) {
        Intrinsics.checkNotNullParameter(holder, "holder");
        holder.bind(this.items.get(position));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.items.size();
    }

    /* JADX INFO: compiled from: ActorMovieAdapter.kt */
        public final class ViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivPoster;
        private final LinearLayout llRating;
        final /* synthetic */ ActorMovieAdapter this$0;
        private final TextView tvMediaType;
        private final TextView tvRating;
        private final TextView tvTitle;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ViewHolder(ActorMovieAdapter actorMovieAdapter, View itemView) {
            super(itemView);
            this.this$0 = actorMovieAdapter;
            Intrinsics.checkNotNullParameter(itemView, "itemView");
            View viewFindViewById = itemView.findViewById(R.id.iv_poster);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById, "findViewById(...)");
            this.ivPoster = (ImageView) viewFindViewById;
            View viewFindViewById2 = itemView.findViewById(R.id.tv_media_type);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById2, "findViewById(...)");
            this.tvMediaType = (TextView) viewFindViewById2;
            View viewFindViewById3 = itemView.findViewById(R.id.tv_rating);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById3, "findViewById(...)");
            this.tvRating = (TextView) viewFindViewById3;
            View viewFindViewById4 = itemView.findViewById(R.id.ll_rating);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById4, "findViewById(...)");
            this.llRating = (LinearLayout) viewFindViewById4;
            View viewFindViewById5 = itemView.findViewById(R.id.tv_title);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById5, "findViewById(...)");
            this.tvTitle = (TextView) viewFindViewById5;
        }

        public final void bind(final TmdbPersonCastItem item) {
            Intrinsics.checkNotNullParameter(item, "item");
            this.tvTitle.setText(item.getDisplayTitle());
            this.tvMediaType.setText(item.getMediaTypeLabel());
            int color = Color.parseColor(item.isMovie() ? "#E5A00D" : "#0077B5");
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setColor(color);
            gradientDrawable.setCornerRadius(8.0f);
            this.tvMediaType.setBackground(gradientDrawable);
            String ratingFormatted = item.getRatingFormatted();
            if (ratingFormatted.length() > 0) {
                this.tvRating.setText(ratingFormatted);
                this.llRating.setVisibility(0);
            } else {
                this.llRating.setVisibility(8);
            }
            String posterUrl = TmdbClient.INSTANCE.getPosterUrl(item.getPosterPath());
            if (posterUrl != null) {
                Glide.with(this.itemView.getContext()).load(posterUrl).centerCrop().into(this.ivPoster);
            } else {
                this.ivPoster.setImageResource(0);
                this.ivPoster.setBackgroundColor(Color.parseColor("#1A1A1A"));
            }
            this.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public final void onClick(View view) {
                    if (ViewHolder.this.this$0.onItemClick != null) {
                        ViewHolder.this.this$0.onItemClick.invoke(item);
                    }
                }
            });
            this.itemView.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.studio.gpcpro.iptv.ui.vod.adapter.ActorMovieAdapter$ViewHolder$$ExternalSyntheticLambda0
                @Override // android.view.View.OnFocusChangeListener
                public final void onFocusChange(View view, boolean z) {
                    ActorMovieAdapter.ViewHolder.bind$lambda$1(view, z);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void bind$lambda$1(View view, boolean z) {
            view.setScaleX(z ? 1.05f : 1.0f);
            view.setScaleY(z ? 1.05f : 1.0f);
        }
    }
}

package com.studio.gpcpro.iptv.ui.vod.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;
import com.studio.gpcpro.R;
import java.util.List;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SeasonDetailAdapter.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class SeasonDetailAdapter extends RecyclerView.Adapter<SeasonDetailAdapter.SeasonViewHolder> {
    private final Context context;
    private final Function1<Integer, Unit> onSeasonClick;
    private List<String> seasonNames;
    private int selectedPosition;

    /* JADX WARN: Multi-variable type inference failed */
    public SeasonDetailAdapter(Context context, Function1<? super Integer, Unit> onSeasonClick) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(onSeasonClick, "onSeasonClick");
        this.context = context;
        this.onSeasonClick = (Function1) onSeasonClick;
        this.seasonNames = CollectionsKt.emptyList();
    }

    public final void setSeasons(List<String> names) {
        Intrinsics.checkNotNullParameter(names, "names");
        this.seasonNames = names;
        notifyDataSetChanged();
    }

    public final void setSelectedSeason(int position) {
        int i = this.selectedPosition;
        this.selectedPosition = position;
        notifyItemChanged(i);
        notifyItemChanged(position);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public SeasonViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        Intrinsics.checkNotNullParameter(parent, "parent");
        View viewInflate = LayoutInflater.from(this.context).inflate(R.layout.item_season, parent, false);
        Intrinsics.checkNotNull(viewInflate);
        return new SeasonViewHolder(this, viewInflate);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(SeasonViewHolder holder, int position) {
        Intrinsics.checkNotNullParameter(holder, "holder");
        holder.bind(this.seasonNames.get(position), position == this.selectedPosition);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.seasonNames.size();
    }

    /* JADX INFO: compiled from: SeasonDetailAdapter.kt */
        public final class SeasonViewHolder extends RecyclerView.ViewHolder {
        final /* synthetic */ SeasonDetailAdapter this$0;
        private final TextView tvSeasonName;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public SeasonViewHolder(SeasonDetailAdapter seasonDetailAdapter, View itemView) {
            super(itemView);
            this.this$0 = seasonDetailAdapter;
            Intrinsics.checkNotNullParameter(itemView, "itemView");
            View viewFindViewById = itemView.findViewById(R.id.tv_season_name);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById, "findViewById(...)");
            this.tvSeasonName = (TextView) viewFindViewById;
            itemView.setFocusable(true);
            itemView.setFocusableInTouchMode(false);
        }

        public final void bind(String name, boolean isSelected) {
            Intrinsics.checkNotNullParameter(name, "name");
            this.tvSeasonName.setText(name);
            this.tvSeasonName.setTextColor(isSelected ? Color.parseColor("#E5A00D") : -1);
            this.itemView.setSelected(isSelected);
            View view = this.itemView;
            final SeasonDetailAdapter seasonDetailAdapter = SeasonDetailAdapter.this;
            view.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.vod.adapter.SeasonDetailAdapter$SeasonViewHolder$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    SeasonDetailAdapter.SeasonViewHolder.bind$lambda$0(SeasonViewHolder.this, seasonDetailAdapter, view2);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void bind$lambda$0(SeasonViewHolder this$0, SeasonDetailAdapter this$1, View view) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            Intrinsics.checkNotNullParameter(this$1, "this$1");
            int adapterPosition = this$0.getAdapterPosition();
            if (adapterPosition != -1) {
                this$1.setSelectedSeason(adapterPosition);
                this$1.onSeasonClick.invoke(Integer.valueOf(adapterPosition));
            }
        }
    }
}

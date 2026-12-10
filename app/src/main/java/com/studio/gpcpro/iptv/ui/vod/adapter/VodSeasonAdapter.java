package com.studio.gpcpro.iptv.ui.vod.adapter;

import android.view.KeyEvent;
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
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: VodSeasonAdapter.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class VodSeasonAdapter extends RecyclerView.Adapter<VodSeasonAdapter.SeasonViewHolder> {
    private final Function2<Integer, Integer, Unit> onSeasonClick;
    private final List<Integer> seasons;
    private int selectedPosition;

    /* JADX WARN: Multi-variable type inference failed */
    public VodSeasonAdapter(List<Integer> seasons, Function2<? super Integer, ? super Integer, Unit> onSeasonClick) {
        Intrinsics.checkNotNullParameter(seasons, "seasons");
        Intrinsics.checkNotNullParameter(onSeasonClick, "onSeasonClick");
        this.seasons = seasons;
        this.onSeasonClick = (kotlin.jvm.functions.Function2) onSeasonClick;
    }

    /* JADX INFO: compiled from: VodSeasonAdapter.kt */
        public final class SeasonViewHolder extends RecyclerView.ViewHolder {
        final /* synthetic */ VodSeasonAdapter this$0;
        private final TextView tvSeason;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public SeasonViewHolder(VodSeasonAdapter vodSeasonAdapter, View itemView) {
            super(itemView);
            this.this$0 = vodSeasonAdapter;
            Intrinsics.checkNotNullParameter(itemView, "itemView");
            View viewFindViewById = itemView.findViewById(R.id.tv_menu_item);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById, "findViewById(...)");
            this.tvSeason = (TextView) viewFindViewById;
        }

        public final void bind(final int season, final int position) {
            this.tvSeason.setText("Temporada " + season);
            this.tvSeason.setSelected(position == VodSeasonAdapter.this.selectedPosition);
            TextView textView = this.tvSeason;
            final VodSeasonAdapter vodSeasonAdapter = VodSeasonAdapter.this;
            textView.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.vod.adapter.VodSeasonAdapter$SeasonViewHolder$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    VodSeasonAdapter.SeasonViewHolder.bind$lambda$0(vodSeasonAdapter, position, season, view);
                }
            });
            this.tvSeason.setOnKeyListener(new View.OnKeyListener() { // from class: com.studio.gpcpro.iptv.ui.vod.adapter.VodSeasonAdapter$SeasonViewHolder$$ExternalSyntheticLambda1
                @Override // android.view.View.OnKeyListener
                public final boolean onKey(View view, int i, KeyEvent keyEvent) {
                    return VodSeasonAdapter.SeasonViewHolder.bind$lambda$1(SeasonViewHolder.this, view, i, keyEvent);
                }
            });
            TextView textView2 = this.tvSeason;
            final VodSeasonAdapter vodSeasonAdapter2 = VodSeasonAdapter.this;
            textView2.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.studio.gpcpro.iptv.ui.vod.adapter.VodSeasonAdapter$SeasonViewHolder$$ExternalSyntheticLambda2
                @Override // android.view.View.OnFocusChangeListener
                public final void onFocusChange(View view, boolean z) {
                    VodSeasonAdapter.SeasonViewHolder.bind$lambda$2(SeasonViewHolder.this, position, vodSeasonAdapter2, view, z);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void bind$lambda$0(VodSeasonAdapter this$0, int i, int i2, View view) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            int i3 = this$0.selectedPosition;
            this$0.selectedPosition = i;
            this$0.notifyItemChanged(i3);
            this$0.notifyItemChanged(this$0.selectedPosition);
            this$0.onSeasonClick.invoke(Integer.valueOf(i2), Integer.valueOf(i));
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final boolean bind$lambda$1(SeasonViewHolder this$0, View view, int i, KeyEvent keyEvent) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            if (keyEvent.getAction() != 0 || (i != 23 && i != 66)) {
                return false;
            }
            this$0.tvSeason.performClick();
            return true;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void bind$lambda$2(SeasonViewHolder this$0, int i, VodSeasonAdapter this$1, View view, boolean z) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            Intrinsics.checkNotNullParameter(this$1, "this$1");
            if (!z) {
                if (i != this$1.selectedPosition) {
                    this$0.tvSeason.setSelected(false);
                    return;
                }
                return;
            }
            this$0.tvSeason.setSelected(true);
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public SeasonViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        Intrinsics.checkNotNullParameter(parent, "parent");
        View viewInflate = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_vod_menu_tab, parent, false);
        Intrinsics.checkNotNull(viewInflate);
        return new SeasonViewHolder(this, viewInflate);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(SeasonViewHolder holder, int position) {
        Intrinsics.checkNotNullParameter(holder, "holder");
        holder.bind(this.seasons.get(position).intValue(), position);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.seasons.size();
    }

    public final void setSelectedSeason(int season) {
        int iIndexOf = this.seasons.indexOf(Integer.valueOf(season));
        if (iIndexOf >= 0) {
            int i = this.selectedPosition;
            this.selectedPosition = iIndexOf;
            notifyItemChanged(i);
            notifyItemChanged(this.selectedPosition);
        }
    }

    public final int getSelectedPosition() {
        return this.selectedPosition;
    }
}

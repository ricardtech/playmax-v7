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
import com.studio.gpcpro.iptv.ui.vod.model.SubtitleTrack;
import java.util.List;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* JADX INFO: compiled from: VodSubtitleAdapter.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class VodSubtitleAdapter extends RecyclerView.Adapter<VodSubtitleAdapter.SubtitleViewHolder> {
    private final Function2<SubtitleTrack, Integer, Unit> onSubtitleClick;
    private int selectedPosition;
    private List<SubtitleTrack> subtitleTracks;

    /* JADX WARN: Multi-variable type inference failed */
    public VodSubtitleAdapter(List<SubtitleTrack> subtitleTracks, Function2<? super SubtitleTrack, ? super Integer, Unit> onSubtitleClick) {
        Intrinsics.checkNotNullParameter(subtitleTracks, "subtitleTracks");
        Intrinsics.checkNotNullParameter(onSubtitleClick, "onSubtitleClick");
        this.subtitleTracks = subtitleTracks;
        this.onSubtitleClick = (kotlin.jvm.functions.Function2) onSubtitleClick;
    }

    /* JADX INFO: compiled from: VodSubtitleAdapter.kt */
        public final class SubtitleViewHolder extends RecyclerView.ViewHolder {
        private final ImageView selectedIndicator;
        final /* synthetic */ VodSubtitleAdapter this$0;
        private final TextView tvSubtitleName;

        /* JADX INFO: Access modifiers changed from: private */
        public static final void bind$lambda$2(View view, boolean z) {
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public SubtitleViewHolder(VodSubtitleAdapter vodSubtitleAdapter, View itemView) {
            super(itemView);
            this.this$0 = vodSubtitleAdapter;
            Intrinsics.checkNotNullParameter(itemView, "itemView");
            View viewFindViewById = itemView.findViewById(R.id.tv_subtitle_name);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById, "findViewById(...)");
            this.tvSubtitleName = (TextView) viewFindViewById;
            View viewFindViewById2 = itemView.findViewById(R.id.selected_indicator);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById2, "findViewById(...)");
            this.selectedIndicator = (ImageView) viewFindViewById2;
        }

        public final void bind(final SubtitleTrack subtitle, final int position) {
            Intrinsics.checkNotNullParameter(subtitle, "subtitle");
            this.tvSubtitleName.setText(subtitle.getDisplayName());
            boolean z = position == VodSubtitleAdapter.this.selectedPosition;
            this.selectedIndicator.setVisibility(z ? 0 : 8);
            this.itemView.setSelected(z);
            View view = this.itemView;
            final VodSubtitleAdapter vodSubtitleAdapter = VodSubtitleAdapter.this;
            view.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.vod.adapter.VodSubtitleAdapter$SubtitleViewHolder$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    VodSubtitleAdapter.SubtitleViewHolder.bind$lambda$0(vodSubtitleAdapter, position, subtitle, view2);
                }
            });
            this.itemView.setOnKeyListener(new View.OnKeyListener() { // from class: com.studio.gpcpro.iptv.ui.vod.adapter.VodSubtitleAdapter$SubtitleViewHolder$$ExternalSyntheticLambda1
                @Override // android.view.View.OnKeyListener
                public final boolean onKey(View view2, int i, KeyEvent keyEvent) {
                    return VodSubtitleAdapter.SubtitleViewHolder.bind$lambda$1(SubtitleViewHolder.this, view2, i, keyEvent);
                }
            });
            this.itemView.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.studio.gpcpro.iptv.ui.vod.adapter.VodSubtitleAdapter$SubtitleViewHolder$$ExternalSyntheticLambda2
                @Override // android.view.View.OnFocusChangeListener
                public final void onFocusChange(View view2, boolean z2) {
                    VodSubtitleAdapter.SubtitleViewHolder.bind$lambda$2(view2, z2);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void bind$lambda$0(VodSubtitleAdapter this$0, int i, SubtitleTrack subtitle, View view) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            Intrinsics.checkNotNullParameter(subtitle, "$subtitle");
            int i2 = this$0.selectedPosition;
            this$0.selectedPosition = i;
            this$0.notifyItemChanged(i2);
            this$0.notifyItemChanged(this$0.selectedPosition);
            this$0.onSubtitleClick.invoke(subtitle, Integer.valueOf(i));
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final boolean bind$lambda$1(SubtitleViewHolder this$0, View view, int i, KeyEvent keyEvent) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            if (keyEvent.getAction() != 0 || (i != 23 && i != 66)) {
                return false;
            }
            this$0.itemView.performClick();
            return true;
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public SubtitleViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        Intrinsics.checkNotNullParameter(parent, "parent");
        View viewInflate = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_vod_subtitle, parent, false);
        Intrinsics.checkNotNull(viewInflate);
        return new SubtitleViewHolder(this, viewInflate);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(SubtitleViewHolder holder, int position) {
        Intrinsics.checkNotNullParameter(holder, "holder");
        holder.bind(this.subtitleTracks.get(position), position);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.subtitleTracks.size();
    }

    public static /* synthetic */ void updateTracks$default(VodSubtitleAdapter vodSubtitleAdapter, List list, int i, int i2, Object obj) {
        if ((i2 & 2) != 0) {
            i = 0;
        }
        vodSubtitleAdapter.updateTracks(list, i);
    }

    public final void updateTracks(List<SubtitleTrack> newTracks, int selectedPos) {
        Intrinsics.checkNotNullParameter(newTracks, "newTracks");
        this.subtitleTracks = newTracks;
        this.selectedPosition = RangesKt.coerceIn(selectedPos, 0, RangesKt.coerceAtLeast(newTracks.size() - 1, 0));
        notifyDataSetChanged();
    }

    public final int getSelectedPosition() {
        return this.selectedPosition;
    }
}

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
import java.util.List;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: VodSpeedAdapter.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class VodSpeedAdapter extends RecyclerView.Adapter<VodSpeedAdapter.SpeedViewHolder> {
    private final Function2<Float, Integer, Unit> onSpeedClick;
    private int selectedPosition;
    private final List<Float> speeds;

    /* JADX WARN: Multi-variable type inference failed */
    public VodSpeedAdapter(List<Float> speeds, Function2<? super Float, ? super Integer, Unit> onSpeedClick) {
        Intrinsics.checkNotNullParameter(speeds, "speeds");
        Intrinsics.checkNotNullParameter(onSpeedClick, "onSpeedClick");
        this.speeds = speeds;
        this.onSpeedClick = (kotlin.jvm.functions.Function2) onSpeedClick;
        this.selectedPosition = 2;
    }

    /* JADX INFO: compiled from: VodSpeedAdapter.kt */
        public final class SpeedViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivSelected;
        final /* synthetic */ VodSpeedAdapter this$0;
        private final TextView tvSpeed;

        /* JADX INFO: Access modifiers changed from: private */
        public static final void bind$lambda$2(View view, boolean z) {
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public SpeedViewHolder(VodSpeedAdapter vodSpeedAdapter, View itemView) {
            super(itemView);
            this.this$0 = vodSpeedAdapter;
            Intrinsics.checkNotNullParameter(itemView, "itemView");
            View viewFindViewById = itemView.findViewById(R.id.tv_speed);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById, "findViewById(...)");
            this.tvSpeed = (TextView) viewFindViewById;
            View viewFindViewById2 = itemView.findViewById(R.id.iv_selected);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById2, "findViewById(...)");
            this.ivSelected = (ImageView) viewFindViewById2;
        }

        public final void bind(final float speed, final int position) {
            this.tvSpeed.setText(formatSpeed(speed));
            boolean z = position == VodSpeedAdapter.this.selectedPosition;
            this.ivSelected.setVisibility(z ? 0 : 8);
            this.itemView.setSelected(z);
            View view = this.itemView;
            final VodSpeedAdapter vodSpeedAdapter = VodSpeedAdapter.this;
            view.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.vod.adapter.VodSpeedAdapter$SpeedViewHolder$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    VodSpeedAdapter.SpeedViewHolder.bind$lambda$0(vodSpeedAdapter, position, speed, view2);
                }
            });
            this.itemView.setOnKeyListener(new View.OnKeyListener() { // from class: com.studio.gpcpro.iptv.ui.vod.adapter.VodSpeedAdapter$SpeedViewHolder$$ExternalSyntheticLambda1
                @Override // android.view.View.OnKeyListener
                public final boolean onKey(View view2, int i, KeyEvent keyEvent) {
                    return VodSpeedAdapter.SpeedViewHolder.bind$lambda$1(SpeedViewHolder.this, view2, i, keyEvent);
                }
            });
            this.itemView.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.studio.gpcpro.iptv.ui.vod.adapter.VodSpeedAdapter$SpeedViewHolder$$ExternalSyntheticLambda2
                @Override // android.view.View.OnFocusChangeListener
                public final void onFocusChange(View view2, boolean z2) {
                    VodSpeedAdapter.SpeedViewHolder.bind$lambda$2(view2, z2);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void bind$lambda$0(VodSpeedAdapter this$0, int i, float f, View view) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            int i2 = this$0.selectedPosition;
            this$0.selectedPosition = i;
            this$0.notifyItemChanged(i2);
            this$0.notifyItemChanged(this$0.selectedPosition);
            this$0.onSpeedClick.invoke(Float.valueOf(f), Integer.valueOf(i));
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final boolean bind$lambda$1(SpeedViewHolder this$0, View view, int i, KeyEvent keyEvent) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            if (keyEvent.getAction() != 0 || (i != 23 && i != 66)) {
                return false;
            }
            this$0.itemView.performClick();
            return true;
        }

        private final String formatSpeed(float speed) {
            if (speed == 0.5f) {
                return "0.5X";
            }
            if (speed == 0.75f) {
                return "0.75X";
            }
            if (speed == 1.0f) {
                return "1.0X";
            }
            if (speed == 1.25f) {
                return "1.25X";
            }
            if (speed == 1.5f) {
                return "1.5X";
            }
            if (speed == 2.0f) {
                return "2X";
            }
            if (speed == 3.0f) {
                return "3X";
            }
            return speed + "X";
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public SpeedViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        Intrinsics.checkNotNullParameter(parent, "parent");
        View viewInflate = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_vod_speed, parent, false);
        Intrinsics.checkNotNull(viewInflate);
        return new SpeedViewHolder(this, viewInflate);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(SpeedViewHolder holder, int position) {
        Intrinsics.checkNotNullParameter(holder, "holder");
        holder.bind(this.speeds.get(position).floatValue(), position);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.speeds.size();
    }

    public final void setSelectedSpeed(float speed) {
        int iIndexOf = this.speeds.indexOf(Float.valueOf(speed));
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

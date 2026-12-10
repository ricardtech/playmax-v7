package com.studio.gpcpro.iptv.ui.vod.adapter;

import android.os.Handler;
import android.os.Looper;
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
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: VodMenuAdapter.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class VodMenuAdapter extends RecyclerView.Adapter<VodMenuAdapter.MenuViewHolder> {
    private final Handler handler;
    private final List<String> items;
    private final Function1<Integer, Unit> onItemClicked;
    private final Function1<Integer, Unit> onItemFocused;
    private RecyclerView recyclerView;
    private int selectedPosition;

    /* JADX WARN: Multi-variable type inference failed */
    public VodMenuAdapter(List<String> items, Function1<? super Integer, Unit> onItemFocused, Function1<? super Integer, Unit> onItemClicked) {
        Intrinsics.checkNotNullParameter(items, "items");
        Intrinsics.checkNotNullParameter(onItemFocused, "onItemFocused");
        Intrinsics.checkNotNullParameter(onItemClicked, "onItemClicked");
        this.items = items;
        this.onItemFocused = (Function1) onItemFocused;
        this.onItemClicked = (Function1) onItemClicked;
        this.handler = new Handler(Looper.getMainLooper());
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onAttachedToRecyclerView(RecyclerView rv) {
        Intrinsics.checkNotNullParameter(rv, "rv");
        super.onAttachedToRecyclerView(rv);
        this.recyclerView = rv;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onDetachedFromRecyclerView(RecyclerView rv) {
        Intrinsics.checkNotNullParameter(rv, "rv");
        super.onDetachedFromRecyclerView(rv);
        this.recyclerView = null;
        this.handler.removeCallbacksAndMessages(null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void safeNotifyItemChanged(final int position) {
        RecyclerView recyclerView = this.recyclerView;
        if (recyclerView != null && (recyclerView.isComputingLayout() || recyclerView.isAnimating())) {
            this.handler.post(new Runnable() { // from class: com.studio.gpcpro.iptv.ui.vod.adapter.VodMenuAdapter$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    VodMenuAdapter.safeNotifyItemChanged$lambda$0(VodMenuAdapter.this, position);
                }
            });
        } else {
            notifyItemChanged(position);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void safeNotifyItemChanged$lambda$0(VodMenuAdapter this$0, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.notifyItemChanged(i);
    }

    /* JADX INFO: compiled from: VodMenuAdapter.kt */
        public final class MenuViewHolder extends RecyclerView.ViewHolder {
        final /* synthetic */ VodMenuAdapter this$0;
        private final TextView tvMenu;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public MenuViewHolder(VodMenuAdapter vodMenuAdapter, View itemView) {
            super(itemView);
            this.this$0 = vodMenuAdapter;
            Intrinsics.checkNotNullParameter(itemView, "itemView");
            View viewFindViewById = itemView.findViewById(R.id.tv_menu_item);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById, "findViewById(...)");
            this.tvMenu = (TextView) viewFindViewById;
        }

        public final void bind(String item, final int position) {
            Intrinsics.checkNotNullParameter(item, "item");
            this.tvMenu.setText(item);
            this.tvMenu.setSelected(position == VodMenuAdapter.this.selectedPosition);
            TextView textView = this.tvMenu;
            final VodMenuAdapter vodMenuAdapter = VodMenuAdapter.this;
            textView.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.vod.adapter.VodMenuAdapter$MenuViewHolder$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    VodMenuAdapter.MenuViewHolder.bind$lambda$0(vodMenuAdapter, position, view);
                }
            });
            this.tvMenu.setOnKeyListener(new View.OnKeyListener() { // from class: com.studio.gpcpro.iptv.ui.vod.adapter.VodMenuAdapter$MenuViewHolder$$ExternalSyntheticLambda1
                @Override // android.view.View.OnKeyListener
                public final boolean onKey(View view, int i, KeyEvent keyEvent) {
                    return VodMenuAdapter.MenuViewHolder.bind$lambda$1(MenuViewHolder.this, view, i, keyEvent);
                }
            });
            TextView textView2 = this.tvMenu;
            final VodMenuAdapter vodMenuAdapter2 = VodMenuAdapter.this;
            textView2.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.studio.gpcpro.iptv.ui.vod.adapter.VodMenuAdapter$MenuViewHolder$$ExternalSyntheticLambda2
                @Override // android.view.View.OnFocusChangeListener
                public final void onFocusChange(View view, boolean z) {
                    VodMenuAdapter.MenuViewHolder.bind$lambda$2(vodMenuAdapter2, position, view, z);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void bind$lambda$0(VodMenuAdapter this$0, int i, View view) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            int i2 = this$0.selectedPosition;
            this$0.selectedPosition = i;
            this$0.safeNotifyItemChanged(i2);
            this$0.safeNotifyItemChanged(this$0.selectedPosition);
            this$0.onItemClicked.invoke(Integer.valueOf(i));
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final boolean bind$lambda$1(MenuViewHolder this$0, View view, int i, KeyEvent keyEvent) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            if (keyEvent.getAction() != 0 || (i != 23 && i != 66)) {
                return false;
            }
            this$0.tvMenu.performClick();
            return true;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void bind$lambda$2(VodMenuAdapter this$0, int i, View view, boolean z) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            if (z) {
                int i2 = this$0.selectedPosition;
                this$0.selectedPosition = i;
                this$0.safeNotifyItemChanged(i2);
                this$0.safeNotifyItemChanged(this$0.selectedPosition);
                this$0.onItemFocused.invoke(Integer.valueOf(i));
            }
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public MenuViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        Intrinsics.checkNotNullParameter(parent, "parent");
        View viewInflate = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_vod_menu_tab, parent, false);
        Intrinsics.checkNotNull(viewInflate);
        return new MenuViewHolder(this, viewInflate);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(MenuViewHolder holder, int position) {
        Intrinsics.checkNotNullParameter(holder, "holder");
        holder.bind(this.items.get(position), position);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.items.size();
    }

    public final void setSelectedPosition(int position) {
        int i = this.selectedPosition;
        this.selectedPosition = position;
        safeNotifyItemChanged(i);
        safeNotifyItemChanged(this.selectedPosition);
    }

    public final int getSelectedPosition() {
        return this.selectedPosition;
    }
}

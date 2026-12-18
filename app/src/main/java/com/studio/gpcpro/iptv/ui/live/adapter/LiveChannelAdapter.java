package com.studio.gpcpro.iptv.ui.live.adapter;

import android.graphics.drawable.Drawable;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.studio.gpcpro.R;
import com.studio.gpcpro.databinding.ItemLiveChannelBinding;
import com.studio.gpcpro.iptv.model.LiveStream;
import java.util.Iterator;
import java.util.List;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: LiveChannelAdapter.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class LiveChannelAdapter extends RecyclerView.Adapter<LiveChannelAdapter.ViewHolder> {
    private List<LiveStream> channels;
    private final Function1<LiveStream, Boolean> isFavoriteChannel;
    private final Function1<LiveStream, Unit> onChannelClick;
    private final Function1<LiveStream, Unit> onChannelFocus;
    private final Function1<LiveStream, Unit> onChannelLongPress;
    private int selectedPosition;

    /* JADX WARN: Multi-variable type inference failed */
    public LiveChannelAdapter(Function1<? super LiveStream, Unit> onChannelClick, Function1<? super LiveStream, Unit> onChannelFocus, Function1<? super LiveStream, Unit> onChannelLongPress, Function1<? super LiveStream, Boolean> isFavoriteChannel) {
        Intrinsics.checkNotNullParameter(onChannelClick, "onChannelClick");
        Intrinsics.checkNotNullParameter(onChannelFocus, "onChannelFocus");
        Intrinsics.checkNotNullParameter(onChannelLongPress, "onChannelLongPress");
        Intrinsics.checkNotNullParameter(isFavoriteChannel, "isFavoriteChannel");
        this.onChannelClick = (Function1) onChannelClick;
        this.onChannelFocus = (Function1) onChannelFocus;
        this.onChannelLongPress = (Function1) onChannelLongPress;
        this.isFavoriteChannel = (Function1) isFavoriteChannel;
        this.channels = CollectionsKt.emptyList();
        this.selectedPosition = -1;
    }

    public final void submitList(List<LiveStream> list) {
        Intrinsics.checkNotNullParameter(list, "list");
        this.channels = list;
        this.selectedPosition = -1;
        notifyDataSetChanged();
    }

    public final List<LiveStream> getChannels() {
        return this.channels;
    }

    public final void selectPosition(int pos) {
        if (pos < 0 || pos >= this.channels.size()) {
            return;
        }
        int prev = this.selectedPosition;
        if (prev == pos) {
            return;
        }
        this.selectedPosition = pos;
        if (prev >= 0) {
            notifyItemChanged(prev);
        }
        notifyItemChanged(pos);
    }

    public final void refreshFavoritesState() {
        notifyDataSetChanged();
    }

    public final void refreshChannelFavoriteState(LiveStream channel) {
        Intrinsics.checkNotNullParameter(channel, "channel");
        Iterator<LiveStream> it = this.channels.iterator();
        int i = 0;
        while (true) {
            if (!it.hasNext()) {
                i = -1;
                break;
            } else if (Intrinsics.areEqual(it.next().getStreamId(), channel.getStreamId())) {
                break;
            } else {
                i++;
            }
        }
        if (i >= 0) {
            notifyItemChanged(i);
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        Intrinsics.checkNotNullParameter(parent, "parent");
        ItemLiveChannelBinding itemLiveChannelBindingInflate = ItemLiveChannelBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        Intrinsics.checkNotNullExpressionValue(itemLiveChannelBindingInflate, "inflate(...)");
        return new ViewHolder(this, itemLiveChannelBindingInflate);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(ViewHolder holder, int position) {
        Intrinsics.checkNotNullParameter(holder, "holder");
        holder.bind(this.channels.get(position), position);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.channels.size();
    }

    /* JADX INFO: compiled from: LiveChannelAdapter.kt */
        public final class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemLiveChannelBinding binding;
        private boolean longPressTriggered;
        final /* synthetic */ LiveChannelAdapter this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ViewHolder(LiveChannelAdapter liveChannelAdapter, ItemLiveChannelBinding binding) {
            super(binding.getRoot());
            Intrinsics.checkNotNullParameter(binding, "binding");
            this.this$0 = liveChannelAdapter;
            this.binding = binding;
        }

        public final void bind(final LiveStream channel, int position) {
            String strValueOf;
            Intrinsics.checkNotNullParameter(channel, "channel");
            this.longPressTriggered = false;
            TextView textView = this.binding.tvChannelNumber;
            Integer num = channel.getNum();
            if (num == null || (strValueOf = num.toString()) == null) {
                strValueOf = String.valueOf(position + 1);
            }
            textView.setText(strValueOf);
            this.binding.tvChannelName.setText(channel.getName());
            if (((Boolean) LiveChannelAdapter.this.isFavoriteChannel.invoke(channel)).booleanValue()) {
                int i = (int) ((15 * this.binding.getRoot().getContext().getResources().getDisplayMetrics().density) + 0.5f);
                Drawable drawable = this.binding.getRoot().getContext().getDrawable(R.drawable.ic_star_on);
                Drawable drawableMutate = drawable != null ? drawable.mutate() : null;
                if (drawableMutate != null) {
                    drawableMutate.setBounds(0, 0, i, i);
                }
                this.binding.tvChannelName.setCompoundDrawablesRelative(null, null, drawableMutate, null);
                this.binding.tvChannelName.setCompoundDrawablePadding(8);
            } else {
                this.binding.tvChannelName.setCompoundDrawablesRelative(null, null, null, null);
                this.binding.tvChannelName.setCompoundDrawablePadding(0);
            }
            Glide.with(this.binding.getRoot().getContext()).load(channel.getStreamIcon()).placeholder(R.drawable.ic_channels).error(R.drawable.ic_channels).into(this.binding.imgChannelIcon);
            this.binding.getRoot().setSelected(position == LiveChannelAdapter.this.selectedPosition);
            LinearLayout root = this.binding.getRoot();
            final LiveChannelAdapter liveChannelAdapter = LiveChannelAdapter.this;
            root.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.live.adapter.LiveChannelAdapter$ViewHolder$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    LiveChannelAdapter.ViewHolder.bind$lambda$0(ViewHolder.this, liveChannelAdapter, channel, view);
                }
            });
            LinearLayout root2 = this.binding.getRoot();
            final LiveChannelAdapter liveChannelAdapter2 = LiveChannelAdapter.this;
            root2.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.studio.gpcpro.iptv.ui.live.adapter.LiveChannelAdapter$ViewHolder$$ExternalSyntheticLambda1
                @Override // android.view.View.OnLongClickListener
                public final boolean onLongClick(View view) {
                    return LiveChannelAdapter.ViewHolder.bind$lambda$1(ViewHolder.this, liveChannelAdapter2, channel, view);
                }
            });
            this.binding.getRoot().setOnKeyListener(new View.OnKeyListener() { // from class: com.studio.gpcpro.iptv.ui.live.adapter.LiveChannelAdapter$ViewHolder$$ExternalSyntheticLambda2
                @Override // android.view.View.OnKeyListener
                public final boolean onKey(View view, int i2, KeyEvent keyEvent) {
                    return LiveChannelAdapter.ViewHolder.bind$lambda$2(ViewHolder.this, view, i2, keyEvent);
                }
            });
            LinearLayout root3 = this.binding.getRoot();
            final LiveChannelAdapter liveChannelAdapter3 = LiveChannelAdapter.this;
            root3.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.studio.gpcpro.iptv.ui.live.adapter.LiveChannelAdapter$ViewHolder$$ExternalSyntheticLambda3
                @Override // android.view.View.OnFocusChangeListener
                public final void onFocusChange(View view, boolean z) {
                    LiveChannelAdapter.ViewHolder.bind$lambda$3(liveChannelAdapter3, channel, view, z);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void bind$lambda$0(ViewHolder this$0, LiveChannelAdapter this$1, LiveStream channel, View view) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            Intrinsics.checkNotNullParameter(this$1, "this$1");
            Intrinsics.checkNotNullParameter(channel, "$channel");
            int bindingAdapterPosition = this$0.getBindingAdapterPosition();
            if (bindingAdapterPosition == -1) {
                return;
            }
            int i = this$1.selectedPosition;
            this$1.selectedPosition = bindingAdapterPosition;
            if (i >= 0) {
                this$1.notifyItemChanged(i);
            }
            this$1.notifyItemChanged(this$1.selectedPosition);
            this$1.onChannelClick.invoke(channel);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final boolean bind$lambda$1(ViewHolder this$0, LiveChannelAdapter this$1, LiveStream channel, View view) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            Intrinsics.checkNotNullParameter(this$1, "this$1");
            Intrinsics.checkNotNullParameter(channel, "$channel");
            int bindingAdapterPosition = this$0.getBindingAdapterPosition();
            if (bindingAdapterPosition == -1) {
                return false;
            }
            int i = this$1.selectedPosition;
            this$1.selectedPosition = bindingAdapterPosition;
            if (i >= 0) {
                this$1.notifyItemChanged(i);
            }
            this$1.notifyItemChanged(this$1.selectedPosition);
            this$1.onChannelLongPress.invoke(channel);
            return true;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final boolean bind$lambda$2(ViewHolder this$0, View view, int i, KeyEvent keyEvent) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            if ((i == 23 || i == 66) && keyEvent.getAction() == 0 && ((keyEvent.isLongPress() || keyEvent.getRepeatCount() >= 1) && !this$0.longPressTriggered)) {
                this$0.longPressTriggered = true;
                this$0.binding.getRoot().performLongClick();
                return true;
            }
            if ((i != 23 && i != 66) || keyEvent.getAction() != 1 || !this$0.longPressTriggered) {
                return false;
            }
            this$0.longPressTriggered = false;
            return true;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void bind$lambda$3(LiveChannelAdapter this$0, LiveStream channel, View view, boolean z) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            Intrinsics.checkNotNullParameter(channel, "$channel");
            if (z) {
                this$0.onChannelFocus.invoke(channel);
            }
        }
    }
}

package com.studio.gpcpro.iptv.ui.home.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.studio.gpcpro.R;
import com.studio.gpcpro.databinding.ItemChannelBinding;
import com.studio.gpcpro.iptv.model.LiveStream;
import java.util.List;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: ChannelAdapter.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class ChannelAdapter extends RecyclerView.Adapter<ChannelAdapter.ViewHolder> {
    private final List<LiveStream> items;
    private final Function1<LiveStream, Unit> onClick;

    public /* synthetic */ ChannelAdapter(List list, Function1 anonymousClass1, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(list, (i & 2) != 0 ? new Function1<LiveStream, Unit>() { // from class: com.studio.gpcpro.iptv.ui.home.adapter.ChannelAdapter.1
            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2(LiveStream it) {
                Intrinsics.checkNotNullParameter(it, "it");
            }

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(LiveStream liveStream) {
                invoke2(liveStream);
                return Unit.INSTANCE;
            }
        } : anonymousClass1);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public ChannelAdapter(List<LiveStream> items, Function1<? super LiveStream, Unit> onClick) {
        Intrinsics.checkNotNullParameter(items, "items");
        Intrinsics.checkNotNullParameter(onClick, "onClick");
        this.items = items;
        this.onClick = (Function1) onClick;
    }

    /* JADX INFO: compiled from: ChannelAdapter.kt */
        public final class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemChannelBinding binding;
        final /* synthetic */ ChannelAdapter this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ViewHolder(ChannelAdapter channelAdapter, ItemChannelBinding binding) {
            super(binding.getRoot());
            this.this$0 = channelAdapter;
            Intrinsics.checkNotNullParameter(binding, "binding");
            this.binding = binding;
        }

        public final ItemChannelBinding getBinding() {
            return this.binding;
        }

        public final void bind(final LiveStream item) {
            Intrinsics.checkNotNullParameter(item, "item");
            TextView textView = this.binding.tvChannelName;
            String name = item.getName();
            if (name == null) {
                name = "";
            }
            textView.setText(name);
            String streamIcon = item.getStreamIcon();
            String str = streamIcon;
            if (str != null && !StringsKt.isBlank(str)) {
                Glide.with(this.binding.getRoot()).load(streamIcon).transition(DrawableTransitionOptions.withCrossFade()).placeholder(R.drawable.ic_channels).error(R.drawable.ic_channels).into(this.binding.ivChannelIcon);
            } else {
                this.binding.ivChannelIcon.setImageResource(R.drawable.ic_channels);
            }
            LinearLayout root = this.binding.getRoot();
            final ChannelAdapter channelAdapter = ChannelAdapter.this;
            root.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.home.adapter.ChannelAdapter$ViewHolder$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    ChannelAdapter.ViewHolder.bind$lambda$0(channelAdapter, item, view);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void bind$lambda$0(ChannelAdapter this$0, LiveStream item, View view) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            Intrinsics.checkNotNullParameter(item, "$item");
            this$0.onClick.invoke(item);
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        Intrinsics.checkNotNullParameter(parent, "parent");
        ItemChannelBinding itemChannelBindingInflate = ItemChannelBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        Intrinsics.checkNotNullExpressionValue(itemChannelBindingInflate, "inflate(...)");
        return new ViewHolder(this, itemChannelBindingInflate);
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
}

package com.studio.gpcpro.iptv.ui.home.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.studio.gpcpro.databinding.ItemContentBinding;
import com.studio.gpcpro.iptv.model.VodStream;
import com.studio.gpcpro.iptv.utils.WatchProgressHelper;
import java.util.List;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: ContentAdapter.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class ContentAdapter extends RecyclerView.Adapter<ContentAdapter.ViewHolder> {
    private final List<VodStream> items;
    private final Function1<VodStream, Unit> onClick;

    public /* synthetic */ ContentAdapter(List list, Function1 anonymousClass1, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(list, (i & 2) != 0 ? new Function1<VodStream, Unit>() { // from class: com.studio.gpcpro.iptv.ui.home.adapter.ContentAdapter.1
            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2(VodStream it) {
                Intrinsics.checkNotNullParameter(it, "it");
            }

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(VodStream vodStream) {
                invoke2(vodStream);
                return Unit.INSTANCE;
            }
        } : anonymousClass1);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public ContentAdapter(List<VodStream> items, Function1<? super VodStream, Unit> onClick) {
        Intrinsics.checkNotNullParameter(items, "items");
        Intrinsics.checkNotNullParameter(onClick, "onClick");
        this.items = items;
        this.onClick = (Function1) onClick;
    }

    /* JADX INFO: compiled from: ContentAdapter.kt */
        public final class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemContentBinding binding;
        final /* synthetic */ ContentAdapter this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ViewHolder(ContentAdapter contentAdapter, ItemContentBinding binding) {
            super(binding.getRoot());
            this.this$0 = contentAdapter;
            Intrinsics.checkNotNullParameter(binding, "binding");
            this.binding = binding;
        }

        public final ItemContentBinding getBinding() {
            return this.binding;
        }

        public final void bind(final VodStream item) {
            Intrinsics.checkNotNullParameter(item, "item");
            TextView textView = this.binding.tvContentTitle;
            String name = item.getName();
            if (name == null) {
                name = "";
            }
            textView.setText(name);
            String streamIcon = item.getStreamIcon();
            String str = streamIcon;
            if (str != null && !StringsKt.isBlank(str)) {
                Glide.with(this.binding.getRoot()).load(streamIcon).transition(DrawableTransitionOptions.withCrossFade()).into(this.binding.ivPoster);
            }
            FrameLayout root = this.binding.getRoot();
            WatchProgressHelper.setMovieProgressBar(root, item.getStreamId());
            final ContentAdapter contentAdapter = ContentAdapter.this;
            root.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.home.adapter.ContentAdapter$ViewHolder$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    ContentAdapter.ViewHolder.bind$lambda$0(contentAdapter, item, view);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void bind$lambda$0(ContentAdapter this$0, VodStream item, View view) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            Intrinsics.checkNotNullParameter(item, "$item");
            this$0.onClick.invoke(item);
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        Intrinsics.checkNotNullParameter(parent, "parent");
        ItemContentBinding itemContentBindingInflate = ItemContentBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        Intrinsics.checkNotNullExpressionValue(itemContentBindingInflate, "inflate(...)");
        return new ViewHolder(this, itemContentBindingInflate);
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

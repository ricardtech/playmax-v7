package com.studio.gpcpro.iptv.ui.vod.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.media3.extractor.ts.PsExtractor;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.studio.gpcpro.R;
import com.studio.gpcpro.databinding.ItemVodPosterBinding;
import com.studio.gpcpro.iptv.model.SeriesItem;
import com.studio.gpcpro.iptv.utils.WatchProgressHelper;
import java.util.List;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SeriesGridAdapter.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class SeriesGridAdapter extends RecyclerView.Adapter<SeriesGridAdapter.ViewHolder> {
    private List<SeriesItem> items;
    private final Function1<SeriesItem, Unit> onItemClick;

    /* JADX WARN: Multi-variable type inference failed */
    public SeriesGridAdapter(Function1<? super SeriesItem, Unit> onItemClick) {
        Intrinsics.checkNotNullParameter(onItemClick, "onItemClick");
        this.onItemClick = (Function1) onItemClick;
        this.items = CollectionsKt.emptyList();
    }

    public final void submitList(List<SeriesItem> list) {
        Intrinsics.checkNotNullParameter(list, "list");
        this.items = list;
        notifyDataSetChanged();
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        Intrinsics.checkNotNullParameter(parent, "parent");
        ItemVodPosterBinding itemVodPosterBindingInflate = ItemVodPosterBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        Intrinsics.checkNotNullExpressionValue(itemVodPosterBindingInflate, "inflate(...)");
        return new ViewHolder(this, itemVodPosterBindingInflate);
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

    /* JADX INFO: compiled from: SeriesGridAdapter.kt */
        public final class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemVodPosterBinding binding;
        final /* synthetic */ SeriesGridAdapter this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ViewHolder(SeriesGridAdapter seriesGridAdapter, ItemVodPosterBinding binding) {
            super(binding.getRoot());
            this.this$0 = seriesGridAdapter;
            Intrinsics.checkNotNullParameter(binding, "binding");
            this.binding = binding;
        }

        public final void bind(final SeriesItem item) {
            Intrinsics.checkNotNullParameter(item, "item");
            TextView textView = this.binding.tvName;
            String name = item.getName();
            if (name == null) {
                name = "";
            }
            textView.setText(name);
            Glide.with(this.binding.imgPoster).load(item.getCover()).placeholder(R.drawable.loading).error(R.drawable.loading).diskCacheStrategy(DiskCacheStrategy.ALL).override(PsExtractor.VIDEO_STREAM_MASK, 340).thumbnail(0.25f).transition(DrawableTransitionOptions.withCrossFade(200)).into(this.binding.imgPoster);
            LinearLayout root = this.binding.getRoot();
            WatchProgressHelper.setSeriesProgressBar(root, item.getSeriesId());
            final SeriesGridAdapter seriesGridAdapter = SeriesGridAdapter.this;
            root.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.vod.adapter.SeriesGridAdapter$ViewHolder$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    SeriesGridAdapter.ViewHolder.bind$lambda$0(seriesGridAdapter, item, view);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void bind$lambda$0(SeriesGridAdapter this$0, SeriesItem item, View view) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            Intrinsics.checkNotNullParameter(item, "$item");
            this$0.onItemClick.invoke(item);
        }
    }
}

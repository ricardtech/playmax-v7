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
import com.studio.gpcpro.iptv.model.VodStream;
import com.studio.gpcpro.iptv.utils.WatchProgressHelper;
import java.util.List;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: VodGridAdapter.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class VodGridAdapter extends RecyclerView.Adapter<VodGridAdapter.ViewHolder> {
    private List<VodStream> items;
    private final Function1<VodStream, Unit> onItemClick;

    /* JADX WARN: Multi-variable type inference failed */
    public VodGridAdapter(Function1<? super VodStream, Unit> onItemClick) {
        Intrinsics.checkNotNullParameter(onItemClick, "onItemClick");
        this.onItemClick = (Function1) onItemClick;
        this.items = CollectionsKt.emptyList();
    }

    public final void submitList(List<VodStream> list) {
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

    /* JADX INFO: compiled from: VodGridAdapter.kt */
        public final class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemVodPosterBinding binding;
        final /* synthetic */ VodGridAdapter this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ViewHolder(VodGridAdapter vodGridAdapter, ItemVodPosterBinding binding) {
            super(binding.getRoot());
            this.this$0 = vodGridAdapter;
            Intrinsics.checkNotNullParameter(binding, "binding");
            this.binding = binding;
        }

        public final void bind(final VodStream item) {
            Intrinsics.checkNotNullParameter(item, "item");
            TextView textView = this.binding.tvName;
            String name = item.getName();
            if (name == null) {
                name = "";
            }
            textView.setText(name);
            Glide.with(this.binding.imgPoster).load(item.getStreamIcon()).placeholder(R.drawable.loading).error(R.drawable.loading).diskCacheStrategy(DiskCacheStrategy.ALL).override(PsExtractor.VIDEO_STREAM_MASK, 340).thumbnail(0.25f).transition(DrawableTransitionOptions.withCrossFade(200)).into(this.binding.imgPoster);
            LinearLayout root = this.binding.getRoot();
            WatchProgressHelper.setMovieProgressBar(root, item.getStreamId());
            final VodGridAdapter vodGridAdapter = VodGridAdapter.this;
            root.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.vod.adapter.VodGridAdapter$ViewHolder$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    VodGridAdapter.ViewHolder.bind$lambda$0(vodGridAdapter, item, view);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void bind$lambda$0(VodGridAdapter this$0, VodStream item, View view) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            Intrinsics.checkNotNullParameter(item, "$item");
            this$0.onItemClick.invoke(item);
        }
    }
}

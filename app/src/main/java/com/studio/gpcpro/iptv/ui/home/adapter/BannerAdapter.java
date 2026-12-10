package com.studio.gpcpro.iptv.ui.home.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.load.model.LazyHeaders;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.google.common.net.HttpHeaders;
import com.studio.gpcpro.databinding.ItemBannerBinding;
import com.studio.gpcpro.iptv.utils.LivePlayerConfigHelper;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: BannerAdapter.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class BannerAdapter extends RecyclerView.Adapter<BannerAdapter.BannerViewHolder> {
    private final List<String> bannerUrls;
    private final String deviceIdShort;

    public BannerAdapter(List<String> bannerUrls, String deviceIdShort) {
        Intrinsics.checkNotNullParameter(bannerUrls, "bannerUrls");
        Intrinsics.checkNotNullParameter(deviceIdShort, "deviceIdShort");
        this.bannerUrls = bannerUrls;
        this.deviceIdShort = deviceIdShort;
    }

    /* JADX INFO: compiled from: BannerAdapter.kt */
        public final class BannerViewHolder extends RecyclerView.ViewHolder {
        private final ItemBannerBinding binding;
        final /* synthetic */ BannerAdapter this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public BannerViewHolder(BannerAdapter bannerAdapter, ItemBannerBinding binding) {
            super(binding.getRoot());
            this.this$0 = bannerAdapter;
            Intrinsics.checkNotNullParameter(binding, "binding");
            this.binding = binding;
        }

        public final ItemBannerBinding getBinding() {
            return this.binding;
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public BannerViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        Intrinsics.checkNotNullParameter(parent, "parent");
        ItemBannerBinding itemBannerBindingInflate = ItemBannerBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        Intrinsics.checkNotNullExpressionValue(itemBannerBindingInflate, "inflate(...)");
        return new BannerViewHolder(this, itemBannerBindingInflate);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(BannerViewHolder holder, int position) {
        Intrinsics.checkNotNullParameter(holder, "holder");
        Glide.with(holder.getBinding().getRoot().getContext()).load((Object) new GlideUrl(this.bannerUrls.get(position), new LazyHeaders.Builder().addHeader(HttpHeaders.USER_AGENT, LivePlayerConfigHelper.getUserAgent()).addHeader("device-id", this.deviceIdShort).build())).transition(DrawableTransitionOptions.withCrossFade()).into(holder.getBinding().ivBanner);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.bannerUrls.size();
    }
}

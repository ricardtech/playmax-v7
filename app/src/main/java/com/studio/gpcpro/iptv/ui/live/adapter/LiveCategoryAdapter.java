package com.studio.gpcpro.iptv.ui.live.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;
import com.studio.gpcpro.databinding.ItemLiveCategoryBinding;
import com.studio.gpcpro.iptv.model.Category;
import com.studio.gpcpro.iptv.utils.CategoryCountHelper;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: LiveCategoryAdapter.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class LiveCategoryAdapter extends RecyclerView.Adapter<LiveCategoryAdapter.ViewHolder> {
    private List<Category> categories;
    private Map<String, Integer> categoryCounts;
    private final Function1<Category, Unit> onCategoryClick;
    private int selectedPosition;

    public final List<Category> getCategories() {
        return this.categories;
    }

    public final Map<String, Integer> getCategoryCounts() {
        return this.categoryCounts;
    }

    public final void setCategoryCounts(Map<String, Integer> map) {
        if (map == null) {
            map = new HashMap<>();
        }
        this.categoryCounts = map;
        notifyDataSetChanged();
    }

    /* JADX WARN: Multi-variable type inference failed */
    public LiveCategoryAdapter(Function1<? super Category, Unit> onCategoryClick) {
        Intrinsics.checkNotNullParameter(onCategoryClick, "onCategoryClick");
        this.onCategoryClick = (Function1<Category, Unit>) onCategoryClick;
        this.categories = CollectionsKt.emptyList();
        this.selectedPosition = -1;
        this.categoryCounts = new HashMap();
    }

    public final void submitList(List<Category> list) {
        Intrinsics.checkNotNullParameter(list, "list");
        this.categories = list;
        notifyDataSetChanged();
    }

    public final void selectPosition(int position) {
        int i = this.selectedPosition;
        this.selectedPosition = position;
        if (i >= 0) {
            notifyItemChanged(i);
        }
        if (position < 0 || position >= this.categories.size()) {
            return;
        }
        notifyItemChanged(position);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        Intrinsics.checkNotNullParameter(parent, "parent");
        ItemLiveCategoryBinding itemLiveCategoryBindingInflate = ItemLiveCategoryBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        Intrinsics.checkNotNullExpressionValue(itemLiveCategoryBindingInflate, "inflate(...)");
        return new ViewHolder(this, itemLiveCategoryBindingInflate);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(ViewHolder holder, int position) {
        Intrinsics.checkNotNullParameter(holder, "holder");
        Category category = this.categories.get(position);
        holder.bind(category, position == this.selectedPosition);
        CategoryCountHelper.bindCategoryCount(holder.itemView, this.categoryCounts, category);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.categories.size();
    }

    /* JADX INFO: compiled from: LiveCategoryAdapter.kt */
        public final class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemLiveCategoryBinding binding;
        final /* synthetic */ LiveCategoryAdapter this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ViewHolder(LiveCategoryAdapter liveCategoryAdapter, ItemLiveCategoryBinding binding) {
            super(binding.getRoot());
            Intrinsics.checkNotNullParameter(binding, "binding");
            this.this$0 = liveCategoryAdapter;
            this.binding = binding;
        }

        public final void bind(final Category category, boolean isSelected) {
            Intrinsics.checkNotNullParameter(category, "category");
            this.binding.tvCategoryName.setText(category.getCategoryName());
            this.binding.getRoot().setSelected(isSelected);
            LinearLayout root = this.binding.getRoot();
            final LiveCategoryAdapter liveCategoryAdapter = LiveCategoryAdapter.this;
            root.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.live.adapter.LiveCategoryAdapter$ViewHolder$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    LiveCategoryAdapter.ViewHolder.bind$lambda$0(liveCategoryAdapter, ViewHolder.this, category, view);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void bind$lambda$0(LiveCategoryAdapter this$0, ViewHolder this$1, Category category, View view) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            Intrinsics.checkNotNullParameter(this$1, "this$1");
            Intrinsics.checkNotNullParameter(category, "$category");
            int i = this$0.selectedPosition;
            this$0.selectedPosition = this$1.getAdapterPosition();
            if (i >= 0) {
                this$0.notifyItemChanged(i);
            }
            this$0.notifyItemChanged(this$0.selectedPosition);
            this$0.onCategoryClick.invoke(category);
        }
    }
}

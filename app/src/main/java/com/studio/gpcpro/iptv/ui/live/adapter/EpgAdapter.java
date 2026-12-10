package com.studio.gpcpro.iptv.ui.live.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;
import com.studio.gpcpro.databinding.ItemEpgProgramBinding;
import com.studio.gpcpro.iptv.model.EpgProgram;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: EpgAdapter.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class EpgAdapter extends RecyclerView.Adapter<EpgAdapter.ViewHolder> {
    private List<EpgProgram> programs = CollectionsKt.emptyList();

    public final void submitList(List<EpgProgram> list) {
        Intrinsics.checkNotNullParameter(list, "list");
        this.programs = list;
        notifyDataSetChanged();
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        Intrinsics.checkNotNullParameter(parent, "parent");
        ItemEpgProgramBinding itemEpgProgramBindingInflate = ItemEpgProgramBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        Intrinsics.checkNotNullExpressionValue(itemEpgProgramBindingInflate, "inflate(...)");
        return new ViewHolder(this, itemEpgProgramBindingInflate);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(ViewHolder holder, int position) {
        Intrinsics.checkNotNullParameter(holder, "holder");
        holder.bind(this.programs.get(position));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.programs.size();
    }

    /* JADX INFO: compiled from: EpgAdapter.kt */
        public final class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemEpgProgramBinding binding;
        private final SimpleDateFormat parseFormat;
        final /* synthetic */ EpgAdapter this$0;
        private final SimpleDateFormat timeFormat;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ViewHolder(EpgAdapter epgAdapter, ItemEpgProgramBinding binding) {
            super(binding.getRoot());
            this.this$0 = epgAdapter;
            Intrinsics.checkNotNullParameter(binding, "binding");
            this.binding = binding;
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm", new Locale("pt", "BR"));
            simpleDateFormat.setTimeZone(TimeZone.getDefault());
            this.timeFormat = simpleDateFormat;
            SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", new Locale("pt", "BR"));
            simpleDateFormat2.setTimeZone(TimeZone.getTimeZone("UTC"));
            this.parseFormat = simpleDateFormat2;
        }

        public final void bind(EpgProgram program) {
            Date date;
            Intrinsics.checkNotNullParameter(program, "program");
            this.binding.tvEpgTitle.setText(program.getTitle());
            Date date2 = null;
            try {
                date = this.parseFormat.parse(program.getStart());
            } catch (Exception unused) {
                date = null;
            }
            try {
                date2 = this.parseFormat.parse(program.getEnd());
            } catch (Exception unused2) {
            }
            if (date != null && date2 != null) {
                this.binding.tvEpgTime.setText(this.timeFormat.format(date) + " - " + this.timeFormat.format(date2));
            } else {
                this.binding.tvEpgTime.setText("");
            }
            Date date3 = new Date();
            boolean z = date != null && date2 != null && date3.after(date) && date3.before(date2);
            this.binding.tvBadgeLive.setVisibility(z ? 0 : 8);
            if (z) {
                this.binding.tvEpgTitle.setTextColor(-1728499);
            } else {
                this.binding.tvEpgTitle.setTextColor(-1);
            }
        }
    }
}

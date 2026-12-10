package com.studio.gpcpro.iptv.ui.vod.adapter;

import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.media3.common.MimeTypes;
import androidx.recyclerview.widget.RecyclerView;
import com.studio.gpcpro.R;
import com.studio.gpcpro.iptv.ui.vod.model.AudioTrack;
import java.util.List;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* JADX INFO: compiled from: VodAudioAdapter.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class VodAudioAdapter extends RecyclerView.Adapter<VodAudioAdapter.AudioViewHolder> {
    private List<AudioTrack> audioTracks;
    private final Function2<AudioTrack, Integer, Unit> onAudioClick;
    private int selectedPosition;

    /* JADX WARN: Multi-variable type inference failed */
    public VodAudioAdapter(List<AudioTrack> audioTracks, Function2<? super AudioTrack, ? super Integer, Unit> onAudioClick) {
        Intrinsics.checkNotNullParameter(audioTracks, "audioTracks");
        Intrinsics.checkNotNullParameter(onAudioClick, "onAudioClick");
        this.audioTracks = audioTracks;
        this.onAudioClick = (kotlin.jvm.functions.Function2) onAudioClick;
    }

    /* JADX INFO: compiled from: VodAudioAdapter.kt */
        public final class AudioViewHolder extends RecyclerView.ViewHolder {
        private final ImageView selectedIndicator;
        final /* synthetic */ VodAudioAdapter this$0;
        private final TextView tvAudioName;

        /* JADX INFO: Access modifiers changed from: private */
        public static final void bind$lambda$2(View view, boolean z) {
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public AudioViewHolder(VodAudioAdapter vodAudioAdapter, View itemView) {
            super(itemView);
            this.this$0 = vodAudioAdapter;
            Intrinsics.checkNotNullParameter(itemView, "itemView");
            View viewFindViewById = itemView.findViewById(R.id.tv_audio_name);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById, "findViewById(...)");
            this.tvAudioName = (TextView) viewFindViewById;
            View viewFindViewById2 = itemView.findViewById(R.id.selected_indicator);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById2, "findViewById(...)");
            this.selectedIndicator = (ImageView) viewFindViewById2;
        }

        public final void bind(final AudioTrack audio, final int position) {
            Intrinsics.checkNotNullParameter(audio, "audio");
            this.tvAudioName.setText(audio.getDisplayName());
            boolean z = position == VodAudioAdapter.this.selectedPosition;
            this.selectedIndicator.setVisibility(z ? 0 : 8);
            this.itemView.setSelected(z);
            View view = this.itemView;
            final VodAudioAdapter vodAudioAdapter = VodAudioAdapter.this;
            view.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.vod.adapter.VodAudioAdapter$AudioViewHolder$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    VodAudioAdapter.AudioViewHolder.bind$lambda$0(vodAudioAdapter, position, audio, view2);
                }
            });
            this.itemView.setOnKeyListener(new View.OnKeyListener() { // from class: com.studio.gpcpro.iptv.ui.vod.adapter.VodAudioAdapter$AudioViewHolder$$ExternalSyntheticLambda1
                @Override // android.view.View.OnKeyListener
                public final boolean onKey(View view2, int i, KeyEvent keyEvent) {
                    return VodAudioAdapter.AudioViewHolder.bind$lambda$1(AudioViewHolder.this, view2, i, keyEvent);
                }
            });
            this.itemView.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.studio.gpcpro.iptv.ui.vod.adapter.VodAudioAdapter$AudioViewHolder$$ExternalSyntheticLambda2
                @Override // android.view.View.OnFocusChangeListener
                public final void onFocusChange(View view2, boolean z2) {
                    VodAudioAdapter.AudioViewHolder.bind$lambda$2(view2, z2);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void bind$lambda$0(VodAudioAdapter this$0, int i, AudioTrack audio, View view) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            Intrinsics.checkNotNullParameter(audio, "$audio");
            int i2 = this$0.selectedPosition;
            this$0.selectedPosition = i;
            this$0.notifyItemChanged(i2);
            this$0.notifyItemChanged(this$0.selectedPosition);
            this$0.onAudioClick.invoke(audio, Integer.valueOf(i));
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final boolean bind$lambda$1(AudioViewHolder this$0, View view, int i, KeyEvent keyEvent) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            if (keyEvent.getAction() != 0 || (i != 23 && i != 66)) {
                return false;
            }
            this$0.itemView.performClick();
            return true;
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public AudioViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        Intrinsics.checkNotNullParameter(parent, "parent");
        View viewInflate = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_vod_audio, parent, false);
        Intrinsics.checkNotNull(viewInflate);
        return new AudioViewHolder(this, viewInflate);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(AudioViewHolder holder, int position) {
        Intrinsics.checkNotNullParameter(holder, "holder");
        holder.bind(this.audioTracks.get(position), position);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.audioTracks.size();
    }

    public static /* synthetic */ void updateTracks$default(VodAudioAdapter vodAudioAdapter, List list, int i, int i2, Object obj) {
        if ((i2 & 2) != 0) {
            i = 0;
        }
        vodAudioAdapter.updateTracks(list, i);
    }

    public final void updateTracks(List<AudioTrack> newTracks, int selectedPos) {
        Intrinsics.checkNotNullParameter(newTracks, "newTracks");
        this.audioTracks = newTracks;
        this.selectedPosition = RangesKt.coerceIn(selectedPos, 0, RangesKt.coerceAtLeast(newTracks.size() - 1, 0));
        notifyDataSetChanged();
    }

    public final int getSelectedPosition() {
        return this.selectedPosition;
    }
}

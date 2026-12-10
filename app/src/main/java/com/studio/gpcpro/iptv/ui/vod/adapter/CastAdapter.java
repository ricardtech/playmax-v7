package com.studio.gpcpro.iptv.ui.vod.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;
import com.studio.gpcpro.R;
import com.studio.gpcpro.iptv.api.TmdbClient;
import com.studio.gpcpro.iptv.model.tmdb.TmdbCastMember;
import java.util.List;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: CastAdapter.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class CastAdapter extends RecyclerView.Adapter<CastAdapter.ViewHolder> {
    private List<TmdbCastMember> castList;
    private final Function1<TmdbCastMember, Unit> onActorClicked;

    /* JADX WARN: Multi-variable type inference failed */
    public CastAdapter(Function1<? super TmdbCastMember, Unit> onActorClicked) {
        Intrinsics.checkNotNullParameter(onActorClicked, "onActorClicked");
        this.onActorClicked = (Function1) onActorClicked;
        this.castList = CollectionsKt.emptyList();
    }

    public final void setCastList(List<TmdbCastMember> list) {
        Intrinsics.checkNotNullParameter(list, "list");
        this.castList = list;
        notifyDataSetChanged();
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        Intrinsics.checkNotNullParameter(parent, "parent");
        View viewInflate = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cast_member, parent, false);
        Intrinsics.checkNotNull(viewInflate);
        return new ViewHolder(this, viewInflate);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(ViewHolder holder, int position) {
        Intrinsics.checkNotNullParameter(holder, "holder");
        holder.bind(this.castList.get(position));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.castList.size();
    }

    /* JADX INFO: compiled from: CastAdapter.kt */
        public final class ViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivPhoto;
        final /* synthetic */ CastAdapter this$0;
        private final TextView tvCharacter;
        private final TextView tvName;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ViewHolder(CastAdapter castAdapter, View itemView) {
            super(itemView);
            this.this$0 = castAdapter;
            Intrinsics.checkNotNullParameter(itemView, "itemView");
            View viewFindViewById = itemView.findViewById(R.id.iv_actor_photo);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById, "findViewById(...)");
            this.ivPhoto = (ImageView) viewFindViewById;
            View viewFindViewById2 = itemView.findViewById(R.id.tv_actor_name);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById2, "findViewById(...)");
            this.tvName = (TextView) viewFindViewById2;
            View viewFindViewById3 = itemView.findViewById(R.id.tv_actor_character);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById3, "findViewById(...)");
            this.tvCharacter = (TextView) viewFindViewById3;
        }

        public final void bind(final TmdbCastMember actor) {
            Intrinsics.checkNotNullParameter(actor, "actor");
            TextView textView = this.tvName;
            String name = actor.getName();
            textView.setText(name != null ? name : "");
            TextView textView2 = this.tvCharacter;
            String character = actor.getCharacter();
            textView2.setText(character != null ? character : "");
            String profileUrl = TmdbClient.INSTANCE.getProfileUrl(actor.getProfilePath());
            if (profileUrl != null) {
                Glide.with(this.itemView.getContext()).load(profileUrl).transform(new CircleCrop()).placeholder(R.drawable.cast_photo_background).into(this.ivPhoto);
            } else {
                this.ivPhoto.setImageResource(0);
                this.ivPhoto.setBackgroundResource(R.drawable.cast_photo_background);
            }
            View view = this.itemView;
            final CastAdapter castAdapter = CastAdapter.this;
            view.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.vod.adapter.CastAdapter$ViewHolder$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    CastAdapter.ViewHolder.bind$lambda$0(castAdapter, actor, view2);
                }
            });
            this.itemView.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.studio.gpcpro.iptv.ui.vod.adapter.CastAdapter$ViewHolder$$ExternalSyntheticLambda1
                @Override // android.view.View.OnFocusChangeListener
                public final void onFocusChange(View view2, boolean z) {
                    CastAdapter.ViewHolder.bind$lambda$1(view2, z);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void bind$lambda$0(CastAdapter this$0, TmdbCastMember actor, View view) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            Intrinsics.checkNotNullParameter(actor, "$actor");
            this$0.onActorClicked.invoke(actor);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void bind$lambda$1(View view, boolean z) {
            view.setScaleX(z ? 1.1f : 1.0f);
            view.setScaleY(z ? 1.1f : 1.0f);
        }
    }
}

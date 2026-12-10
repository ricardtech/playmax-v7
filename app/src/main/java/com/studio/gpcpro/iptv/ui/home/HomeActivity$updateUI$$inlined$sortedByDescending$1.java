package com.studio.gpcpro.iptv.ui.home;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.exifinterface.media.ExifInterface;
import androidx.media3.exoplayer.upstream.CmcdData;
import com.studio.gpcpro.iptv.model.VodStream;
import java.util.Comparator;
import kotlin.Metadata;
import kotlin.comparisons.ComparisonsKt;

/* JADX INFO: compiled from: Comparisons.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class HomeActivity$updateUI$$inlined$sortedByDescending$1<T> implements Comparator {
    /* JADX WARN: Multi-variable type inference failed */
    @Override // java.util.Comparator
    public final int compare(Object t, Object t2) {
        String added = ((VodStream) t2).getAdded();
        if (added == null) {
            added = "0";
        }
        String str = added;
        String added2 = ((VodStream) t).getAdded();
        int iCompareValues = ComparisonsKt.compareValues(str, added2 != null ? added2 : "0");
        if (iCompareValues != 0) {
            return iCompareValues;
        }
        return ComparisonsKt.compareValues(((VodStream) t2).getStreamId(), ((VodStream) t).getStreamId());
    }
}

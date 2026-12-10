package com.studio.gpcpro.iptv.ui.vod.model;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.studio.gpcpro.iptv.model.UserProfile$$ExternalSyntheticBackport0;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: VodPlayerModels.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class SubtitleTrack {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final int groupIndex;
    private final int index;
    private final boolean isDefault;
    private final boolean isForced;
    private final boolean isOff;
    private final String label;
    private final String language;
    private final int trackIndex;

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final int getIndex() {
        return this.index;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final int getGroupIndex() {
        return this.groupIndex;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final int getTrackIndex() {
        return this.trackIndex;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final String getLanguage() {
        return this.language;
    }

    /* JADX INFO: renamed from: component5, reason: from getter */
    public final String getLabel() {
        return this.label;
    }

    /* JADX INFO: renamed from: component6, reason: from getter */
    public final boolean getIsForced() {
        return this.isForced;
    }

    /* JADX INFO: renamed from: component7, reason: from getter */
    public final boolean getIsDefault() {
        return this.isDefault;
    }

    /* JADX INFO: renamed from: component8, reason: from getter */
    public final boolean getIsOff() {
        return this.isOff;
    }

    public final SubtitleTrack copy(int index, int groupIndex, int trackIndex, String language, String label, boolean isForced, boolean isDefault, boolean isOff) {
        Intrinsics.checkNotNullParameter(language, "language");
        return new SubtitleTrack(index, groupIndex, trackIndex, language, label, isForced, isDefault, isOff);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SubtitleTrack)) {
            return false;
        }
        SubtitleTrack subtitleTrack = (SubtitleTrack) other;
        return this.index == subtitleTrack.index && this.groupIndex == subtitleTrack.groupIndex && this.trackIndex == subtitleTrack.trackIndex && Intrinsics.areEqual(this.language, subtitleTrack.language) && Intrinsics.areEqual(this.label, subtitleTrack.label) && this.isForced == subtitleTrack.isForced && this.isDefault == subtitleTrack.isDefault && this.isOff == subtitleTrack.isOff;
    }

    public int hashCode() {
        int iHashCode = ((((((this.index * 31) + this.groupIndex) * 31) + this.trackIndex) * 31) + this.language.hashCode()) * 31;
        String str = this.label;
        return ((((((iHashCode + (str == null ? 0 : str.hashCode())) * 31) + UserProfile$$ExternalSyntheticBackport0.m(this.isForced)) * 31) + UserProfile$$ExternalSyntheticBackport0.m(this.isDefault)) * 31) + UserProfile$$ExternalSyntheticBackport0.m(this.isOff);
    }

    public String toString() {
        return "SubtitleTrack(index=" + this.index + ", groupIndex=" + this.groupIndex + ", trackIndex=" + this.trackIndex + ", language=" + this.language + ", label=" + this.label + ", isForced=" + this.isForced + ", isDefault=" + this.isDefault + ", isOff=" + this.isOff + ")";
    }

    public SubtitleTrack(int i, int i2, int i3, String language, String str, boolean z, boolean z2, boolean z3) {
        Intrinsics.checkNotNullParameter(language, "language");
        this.index = i;
        this.groupIndex = i2;
        this.trackIndex = i3;
        this.language = language;
        this.label = str;
        this.isForced = z;
        this.isDefault = z2;
        this.isOff = z3;
    }

    public /* synthetic */ SubtitleTrack(int i, int i2, int i3, String str, String str2, boolean z, boolean z2, boolean z3, int i4, DefaultConstructorMarker defaultConstructorMarker) {
        this(i, i2, i3, str, (i4 & 16) != 0 ? null : str2, (i4 & 32) != 0 ? false : z, (i4 & 64) != 0 ? false : z2, (i4 & 128) != 0 ? false : z3);
    }






    public final boolean isForced() {
        return this.isForced;
    }

    public final boolean isDefault() {
        return this.isDefault;
    }

    public final boolean isOff() {
        return this.isOff;
    }

    public final String getDisplayName() {
        if (this.isOff) {
            return "Fechar";
        }
        String str = this.label;
        return str != null ? str : INSTANCE.getLanguageDisplayName(this.language);
    }

    /* JADX INFO: compiled from: VodPlayerModels.kt */
        public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        /* JADX WARN: Code restructure failed: missing block: B:57:0x00c9, code lost:
        
            if (r0.equals("") == false) goto L60;
         */
        /* JADX WARN: Code restructure failed: missing block: B:59:0x00cc, code lost:
        
            return "Legenda";
         */
        /* JADX WARN: Code restructure failed: missing block: B:6:0x0024, code lost:
        
            if (r0.equals(androidx.media3.common.C.LANGUAGE_UNDETERMINED) == false) goto L60;
         */
        /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct add '--show-bad-code' argument
        */
        public final String getLanguageDisplayName(String languageCode) {
            Intrinsics.checkNotNullParameter(languageCode, "languageCode");
            String fullLower = languageCode.toLowerCase(java.util.Locale.ROOT);
            String lower = fullLower.length() >= 2 ? fullLower.substring(0, 2) : fullLower;
            switch (lower) {
                case "pt": return "Português";
                case "en": return "English";
                case "es": return "Español";
                case "fr": return "Français";
                case "de": return "Deutsch";
                case "it": return "Italiano";
                case "ja": return "日本語";
                case "ko": return "한국어";
                case "zh": return "中文";
                case "ru": return "Русский";
                case "ar": return "العربية";
                case "":
                case "un": return "Legenda";
                default: return languageCode.toUpperCase(java.util.Locale.ROOT);
            }
        }

        public final SubtitleTrack createOffOption() {
            return new SubtitleTrack(-1, -1, -1, "", "Desligado", false, false, true, 96, null);
        }
    }
}

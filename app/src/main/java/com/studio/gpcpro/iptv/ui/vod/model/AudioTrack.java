package com.studio.gpcpro.iptv.ui.vod.model;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.studio.gpcpro.iptv.model.UserProfile$$ExternalSyntheticBackport0;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: VodPlayerModels.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class AudioTrack {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final int groupIndex;
    private final int index;
    private final boolean isDefault;
    private final String label;
    private final String language;
    private final int trackIndex;

    public static /* synthetic */ AudioTrack copy$default(AudioTrack audioTrack, int i, int i2, int i3, String str, String str2, boolean z, int i4, Object obj) {
        if ((i4 & 1) != 0) {
            i = audioTrack.index;
        }
        if ((i4 & 2) != 0) {
            i2 = audioTrack.groupIndex;
        }
        int i5 = i2;
        if ((i4 & 4) != 0) {
            i3 = audioTrack.trackIndex;
        }
        int i6 = i3;
        if ((i4 & 8) != 0) {
            str = audioTrack.language;
        }
        String str3 = str;
        if ((i4 & 16) != 0) {
            str2 = audioTrack.label;
        }
        String str4 = str2;
        if ((i4 & 32) != 0) {
            z = audioTrack.isDefault;
        }
        return audioTrack.copy(i, i5, i6, str3, str4, z);
    }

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
    public final boolean getIsDefault() {
        return this.isDefault;
    }

    public final AudioTrack copy(int index, int groupIndex, int trackIndex, String language, String label, boolean isDefault) {
        Intrinsics.checkNotNullParameter(language, "language");
        return new AudioTrack(index, groupIndex, trackIndex, language, label, isDefault);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof AudioTrack)) {
            return false;
        }
        AudioTrack audioTrack = (AudioTrack) other;
        return this.index == audioTrack.index && this.groupIndex == audioTrack.groupIndex && this.trackIndex == audioTrack.trackIndex && Intrinsics.areEqual(this.language, audioTrack.language) && Intrinsics.areEqual(this.label, audioTrack.label) && this.isDefault == audioTrack.isDefault;
    }

    public int hashCode() {
        int iHashCode = ((((((this.index * 31) + this.groupIndex) * 31) + this.trackIndex) * 31) + this.language.hashCode()) * 31;
        String str = this.label;
        return ((iHashCode + (str == null ? 0 : str.hashCode())) * 31) + UserProfile$$ExternalSyntheticBackport0.m(this.isDefault);
    }

    public String toString() {
        return "AudioTrack(index=" + this.index + ", groupIndex=" + this.groupIndex + ", trackIndex=" + this.trackIndex + ", language=" + this.language + ", label=" + this.label + ", isDefault=" + this.isDefault + ")";
    }

    public AudioTrack(int i, int i2, int i3, String language, String str, boolean z) {
        Intrinsics.checkNotNullParameter(language, "language");
        this.index = i;
        this.groupIndex = i2;
        this.trackIndex = i3;
        this.language = language;
        this.label = str;
        this.isDefault = z;
    }

    public /* synthetic */ AudioTrack(int i, int i2, int i3, String str, String str2, boolean z, int i4, DefaultConstructorMarker defaultConstructorMarker) {
        this(i, i2, i3, str, (i4 & 16) != 0 ? null : str2, (i4 & 32) != 0 ? false : z);
    }






    public final boolean isDefault() {
        return this.isDefault;
    }

    public final String getDisplayName() {
        String str = this.label;
        return str == null ? INSTANCE.getLanguageDisplayName(this.language) : str;
    }

    /* JADX INFO: compiled from: VodPlayerModels.kt */
        public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        /* JADX WARN: Code restructure failed: missing block: B:57:0x00cc, code lost:
        
            if (r0.equals("") == false) goto L63;
         */
        /* JADX WARN: Code restructure failed: missing block: B:6:0x0024, code lost:
        
            if (r0.equals(androidx.media3.common.C.LANGUAGE_UNDETERMINED) == false) goto L63;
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
                case "un": return "Áudio";
                default: return languageCode.toUpperCase(java.util.Locale.ROOT);
            }
        }
    }
}

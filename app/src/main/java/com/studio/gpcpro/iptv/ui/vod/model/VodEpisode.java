package com.studio.gpcpro.iptv.ui.vod.model;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.studio.gpcpro.iptv.model.UserProfile$$ExternalSyntheticBackport0;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: compiled from: VodPlayerModels.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class VodEpisode {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final String backdropImage;
    private final long duration;
    private final int episodeNumber;
    private final String id;
    private final String poster;
    private final int seasonNumber;
    private final String title;
    private final String url;

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final String getId() {
        return this.id;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final int getSeasonNumber() {
        return this.seasonNumber;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final int getEpisodeNumber() {
        return this.episodeNumber;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final String getTitle() {
        return this.title;
    }

    /* JADX INFO: renamed from: component5, reason: from getter */
    public final String getUrl() {
        return this.url;
    }

    /* JADX INFO: renamed from: component6, reason: from getter */
    public final long getDuration() {
        return this.duration;
    }

    /* JADX INFO: renamed from: component7, reason: from getter */
    public final String getPoster() {
        return this.poster;
    }

    /* JADX INFO: renamed from: component8, reason: from getter */
    public final String getBackdropImage() {
        return this.backdropImage;
    }

    public final VodEpisode copy(String id, int seasonNumber, int episodeNumber, String title, String url, long duration, String poster, String backdropImage) {
        Intrinsics.checkNotNullParameter(id, "id");
        Intrinsics.checkNotNullParameter(title, "title");
        Intrinsics.checkNotNullParameter(url, "url");
        Intrinsics.checkNotNullParameter(poster, "poster");
        Intrinsics.checkNotNullParameter(backdropImage, "backdropImage");
        return new VodEpisode(id, seasonNumber, episodeNumber, title, url, duration, poster, backdropImage);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof VodEpisode)) {
            return false;
        }
        VodEpisode vodEpisode = (VodEpisode) other;
        return Intrinsics.areEqual(this.id, vodEpisode.id) && this.seasonNumber == vodEpisode.seasonNumber && this.episodeNumber == vodEpisode.episodeNumber && Intrinsics.areEqual(this.title, vodEpisode.title) && Intrinsics.areEqual(this.url, vodEpisode.url) && this.duration == vodEpisode.duration && Intrinsics.areEqual(this.poster, vodEpisode.poster) && Intrinsics.areEqual(this.backdropImage, vodEpisode.backdropImage);
    }

    public int hashCode() {
        return (((((((((((((this.id.hashCode() * 31) + this.seasonNumber) * 31) + this.episodeNumber) * 31) + this.title.hashCode()) * 31) + this.url.hashCode()) * 31) + UserProfile$$ExternalSyntheticBackport0.m(this.duration)) * 31) + this.poster.hashCode()) * 31) + this.backdropImage.hashCode();
    }

    public String toString() {
        return "VodEpisode(id=" + this.id + ", seasonNumber=" + this.seasonNumber + ", episodeNumber=" + this.episodeNumber + ", title=" + this.title + ", url=" + this.url + ", duration=" + this.duration + ", poster=" + this.poster + ", backdropImage=" + this.backdropImage + ")";
    }

    public VodEpisode(String id, int i, int i2, String title, String url, long j, String poster, String backdropImage) {
        Intrinsics.checkNotNullParameter(id, "id");
        Intrinsics.checkNotNullParameter(title, "title");
        Intrinsics.checkNotNullParameter(url, "url");
        Intrinsics.checkNotNullParameter(poster, "poster");
        Intrinsics.checkNotNullParameter(backdropImage, "backdropImage");
        this.id = id;
        this.seasonNumber = i;
        this.episodeNumber = i2;
        this.title = title;
        this.url = url;
        this.duration = j;
        this.poster = poster;
        this.backdropImage = backdropImage;
    }

    public /* synthetic */ VodEpisode(String str, int i, int i2, String str2, String str3, long j, String str4, String str5, int i3, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, i, i2, str2, str3, (i3 & 32) != 0 ? 0L : j, (i3 & 64) != 0 ? "" : str4, (i3 & 128) != 0 ? "" : str5);
    }









    public final String getDisplayName() {
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        String str = String.format("S%02dE%03d", Arrays.copyOf(new Object[]{Integer.valueOf(this.seasonNumber), Integer.valueOf(this.episodeNumber)}, 2));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        return str;
    }

    public final String getFullDisplayName() {
        if (this.title.length() <= 0) {
            return getDisplayName();
        }
        return getDisplayName() + " - " + this.title;
    }

    /* JADX INFO: compiled from: VodPlayerModels.kt */
        public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final VodEpisode fromJson(JSONObject json) {
            Intrinsics.checkNotNullParameter(json, "json");
            String strOptString = json.optString("id", "");
            Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
            int iOptInt = json.optInt("season_number", 1);
            int iOptInt2 = json.optInt("episode_number", 1);
            String strOptString2 = json.optString("title", "");
            Intrinsics.checkNotNullExpressionValue(strOptString2, "optString(...)");
            String strOptString3 = json.optString("url", "");
            Intrinsics.checkNotNullExpressionValue(strOptString3, "optString(...)");
            long jOptLong = json.optLong("duration", 0L);
            String strOptString4 = json.optString("poster", "");
            Intrinsics.checkNotNullExpressionValue(strOptString4, "optString(...)");
            String strOptString5 = json.optString("backdrop", "");
            Intrinsics.checkNotNullExpressionValue(strOptString5, "optString(...)");
            return new VodEpisode(strOptString, iOptInt, iOptInt2, strOptString2, strOptString3, jOptLong, strOptString4, strOptString5);
        }

        public final List<VodEpisode> fromJsonArray(JSONArray jsonArray) throws JSONException {
            Intrinsics.checkNotNullParameter(jsonArray, "jsonArray");
            ArrayList arrayList = new ArrayList();
            int length = jsonArray.length();
            for (int i = 0; i < length; i++) {
                JSONObject jSONObject = jsonArray.getJSONObject(i);
                Intrinsics.checkNotNullExpressionValue(jSONObject, "getJSONObject(...)");
                arrayList.add(fromJson(jSONObject));
            }
            return arrayList;
        }

        public final List<VodEpisode> fromJsonString(String jsonString) {
            Intrinsics.checkNotNullParameter(jsonString, "jsonString");
            try {
                return fromJsonArray(new JSONArray(jsonString));
            } catch (Exception unused) {
                return CollectionsKt.emptyList();
            }
        }
    }

    public final JSONObject toJson() throws JSONException {
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("id", this.id);
        jSONObject.put("season_number", this.seasonNumber);
        jSONObject.put("episode_number", this.episodeNumber);
        jSONObject.put("title", this.title);
        jSONObject.put("url", this.url);
        jSONObject.put("duration", this.duration);
        jSONObject.put("poster", this.poster);
        jSONObject.put("backdrop", this.backdropImage);
        return jSONObject;
    }
}

package com.studio.gpcpro.iptv.data;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.studio.gpcpro.R;
import com.studio.gpcpro.iptv.model.UserProfile;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ProfileManager.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class ProfileManager {
    private static final String KEY_ACTIVE_PROFILE_ID = "active_profile_id";
    private static final String KEY_PROFILES = "profiles_list";
    private static final String PREFS_NAME = "webplayer_profiles";
    private final Gson gson;
    private final SharedPreferences prefs;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final int[] AVATAR_DRAWABLES = {R.drawable.perfil0, R.drawable.perfil1, R.drawable.perfil2, R.drawable.perfil3, R.drawable.perfil4, R.drawable.perfil5, R.drawable.perfil8};

    public ProfileManager(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS_NAME, 0);
        Intrinsics.checkNotNullExpressionValue(sharedPreferences, "getSharedPreferences(...)");
        this.prefs = sharedPreferences;
        this.gson = new Gson();
    }

    /* JADX INFO: compiled from: ProfileManager.kt */
        public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final int[] getAVATAR_DRAWABLES() {
            return ProfileManager.AVATAR_DRAWABLES;
        }

        public final int getAvatarResource(int avatarIndex) {
            if (avatarIndex >= 0 && avatarIndex < getAVATAR_DRAWABLES().length) {
                return getAVATAR_DRAWABLES()[avatarIndex];
            }
            return getAVATAR_DRAWABLES()[0];
        }
    }

    public final List<UserProfile> getProfiles() {
        String string = this.prefs.getString(KEY_PROFILES, null);
        if (string == null) {
            return CollectionsKt.emptyList();
        }
        try {
            Object objFromJson = this.gson.fromJson(string, new TypeToken<List<? extends UserProfile>>() { // from class: com.studio.gpcpro.iptv.data.ProfileManager$getProfiles$type$1
            }.getType());
            Intrinsics.checkNotNullExpressionValue(objFromJson, "fromJson(...)");
            ArrayList arrayList = new ArrayList();
            for (UserProfile userProfile : (List<UserProfile>) objFromJson) {
                if (userProfile.getId() != null && userProfile.getUsername() != null) {
                    int i = -1;
                    for (int i2 = 0; i2 < arrayList.size(); i2++) {
                        UserProfile userProfile2 = (UserProfile) arrayList.get(i2);
                        if (Intrinsics.areEqual(userProfile2.getUsername(), userProfile.getUsername()) && Intrinsics.areEqual(userProfile2.getServerUrl(), userProfile.getServerUrl())) {
                            i = i2;
                            break;
                        }
                    }
                    if (i >= 0) {
                        arrayList.set(i, userProfile);
                    } else {
                        arrayList.add(userProfile);
                    }
                }
            }
            return arrayList;
        } catch (Exception unused) {
            return CollectionsKt.emptyList();
        }
    }

    public final void saveProfile(UserProfile profile) {
        Intrinsics.checkNotNullParameter(profile, "profile");
        List mutableList = CollectionsKt.toMutableList((Collection) getProfiles());
        int i = -1;
        for (int i2 = 0; i2 < mutableList.size(); i2++) {
            UserProfile userProfile = (UserProfile) mutableList.get(i2);
            if (Intrinsics.areEqual(userProfile.getId(), profile.getId()) || (Intrinsics.areEqual(userProfile.getUsername(), profile.getUsername()) && Intrinsics.areEqual(userProfile.getServerUrl(), profile.getServerUrl()))) {
                i = i2;
                break;
            }
        }
        if (i >= 0) {
            mutableList.set(i, profile);
        } else {
            mutableList.add(profile);
        }
        this.prefs.edit().putString(KEY_PROFILES, this.gson.toJson(mutableList)).apply();
    }

    public final void deleteProfile(final String profileId) {
        Intrinsics.checkNotNullParameter(profileId, "profileId");
        List mutableList = CollectionsKt.toMutableList((Collection) getProfiles());
        CollectionsKt.removeAll(mutableList, (Function1) new Function1<UserProfile, Boolean>() { // from class: com.studio.gpcpro.iptv.data.ProfileManager.deleteProfile.1
            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            

            @Override // kotlin.jvm.functions.Function1
            public final Boolean invoke(UserProfile it) {
                Intrinsics.checkNotNullParameter(it, "it");
                return Boolean.valueOf(Intrinsics.areEqual(it.getId(), profileId));
            }
        });
        this.prefs.edit().putString(KEY_PROFILES, this.gson.toJson(mutableList)).apply();
        if (Intrinsics.areEqual(getActiveProfileId(), profileId)) {
            setActiveProfileId(null);
        }
    }

    public final String getActiveProfileId() {
        return this.prefs.getString(KEY_ACTIVE_PROFILE_ID, null);
    }

    public final void setActiveProfileId(String profileId) {
        this.prefs.edit().putString(KEY_ACTIVE_PROFILE_ID, profileId).apply();
    }

    public final UserProfile getActiveProfile() {
        String activeProfileId = getActiveProfileId();
        Object obj = null;
        if (activeProfileId == null) {
            return null;
        }
        for (Object obj2 : getProfiles()) {
            if (Intrinsics.areEqual(((UserProfile) obj2).getId(), activeProfileId)) {
                obj = obj2;
                break;
            }
        }
        return (UserProfile) obj;
    }

    public final boolean hasProfiles() {
        return !getProfiles().isEmpty();
    }

    public final int getProfileCount() {
        return getProfiles().size();
    }

    public final int getNextAvailableAvatarIndex() {
        List<UserProfile> profiles = getProfiles();
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(profiles, 10));
        Iterator it = profiles.iterator();
        while (it.hasNext()) {
            arrayList.add(Integer.valueOf(((UserProfile) it.next()).getAvatarIndex()));
        }
        Set set = CollectionsKt.toSet(arrayList);
        int length = AVATAR_DRAWABLES.length;
        for (int i = 0; i < length; i++) {
            if (!set.contains(Integer.valueOf(i))) {
                return i;
            }
        }
        return 0;
    }

    public final void deleteAllProfiles() {
        this.prefs.edit().remove(KEY_PROFILES).remove(KEY_ACTIVE_PROFILE_ID).apply();
    }
}

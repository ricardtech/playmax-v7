package com.studio.gpcpro.iptv.data;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.constraintlayout.widget.ConstraintLayout;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: ParentalManager.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class ParentalManager {
    private static final String DEFAULT_PIN = "0000";
    private static final String KEY_PIN = "parental_pin";
    private static final String KEY_PIN_ENABLED = "pin_enabled";
    private final SharedPreferences prefs;
    private static final List<String> ADULT_KEYWORDS = java.util.Arrays.asList("adult", "adulto", "adultos", "xxx", "18+", "+18", "erotic", "erótico", "porn", "porno", "sex");

    public ParentalManager(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        SharedPreferences sharedPreferences = context.getSharedPreferences("parental_prefs", 0);
        Intrinsics.checkNotNullExpressionValue(sharedPreferences, "getSharedPreferences(...)");
        this.prefs = sharedPreferences;
    }

    public final String getPin() {
        String string = this.prefs.getString(KEY_PIN, DEFAULT_PIN);
        return string == null ? DEFAULT_PIN : string;
    }

    public final void setPin(String value) {
        Intrinsics.checkNotNullParameter(value, "value");
        this.prefs.edit().putString(KEY_PIN, value).apply();
    }

    public final boolean isPinEnabled() {
        return this.prefs.getBoolean(KEY_PIN_ENABLED, false);
    }

    public final void setPinEnabled(boolean z) {
        this.prefs.edit().putBoolean(KEY_PIN_ENABLED, z).apply();
    }

    public final boolean verifyPin(String input) {
        Intrinsics.checkNotNullParameter(input, "input");
        return Intrinsics.areEqual(input, getPin());
    }

    public final boolean isAdultCategory(String categoryName) {
        String str = categoryName;
        if (str == null || StringsKt.isBlank(str)) {
            return false;
        }
        String lowerCase = categoryName.toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        List<String> list = ADULT_KEYWORDS;
        if ((list instanceof Collection) && list.isEmpty()) {
            return false;
        }
        Iterator<String> it = list.iterator();
        while (it.hasNext()) {
            if (lowerCase.contains(it.next())) {
                return true;
            }
        }
        return false;
    }

    public final void resetPin() {
        setPin(DEFAULT_PIN);
    }
}

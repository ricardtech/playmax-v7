package com.studio.gpcpro.iptv.api;

import android.os.Build;
import android.util.Log;
import androidx.constraintlayout.widget.ConstraintLayout;
import java.util.Locale;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: StudioLib.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class StudioLib {
    public static final StudioLib INSTANCE = new StudioLib();
    private static boolean nativeLoaded;

    public final String getBaseUrl() {
        return "https://painel.ricardtv.top/";
    }

    public final native int verifyIntegrity();

    private StudioLib() {
    }

    static {
        boolean z;
        try {
            System.loadLibrary("studiolib");
            z = true;
        } catch (Throwable th) {
            Log.w("StudioLib", "Nao foi possivel carregar studiolib: " + th.getMessage());
            z = false;
        }
        nativeLoaded = z;
    }

    public final boolean checkIntegrity() {
        if (isProbablyEmulator()) {
            Log.i("StudioLib", "Emulador detectado; ignorando check de integridade nativo");
            return true;
        }
        if (!nativeLoaded) {
            Log.w("StudioLib", "studiolib indisponivel; pulando check de integridade");
            return true;
        }
        try {
            int iVerifyIntegrity = verifyIntegrity();
            if (iVerifyIntegrity == 0) {
                Log.d("StudioLib", "✓ APK integrity OK");
                return true;
            }
            if (iVerifyIntegrity == 1) {
                Log.w("StudioLib", "⚠ Package name mismatch");
            } else {
                if (iVerifyIntegrity == 2) {
                    Log.w("StudioLib", "⚠ Signature mismatch (esperado durante encriptação)");
                    return true;
                }
                if (iVerifyIntegrity == 3) {
                    Log.w("StudioLib", "⚠ App name mismatch");
                } else {
                    Log.e("StudioLib", "✗ Unknown integrity check result: " + iVerifyIntegrity);
                }
            }
            return false;
        } catch (Throwable th) {
            Log.e("StudioLib", "✗ Erro ao verificar integridade", th);
            return true;
        }
    }

    private final boolean isProbablyEmulator() {
        String FINGERPRINT = Build.FINGERPRINT;
        Intrinsics.checkNotNullExpressionValue(FINGERPRINT, "FINGERPRINT");
        String lowerCase = FINGERPRINT.toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        String MODEL = Build.MODEL;
        Intrinsics.checkNotNullExpressionValue(MODEL, "MODEL");
        String lowerCase2 = MODEL.toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase2, "toLowerCase(...)");
        String PRODUCT = Build.PRODUCT;
        Intrinsics.checkNotNullExpressionValue(PRODUCT, "PRODUCT");
        String lowerCase3 = PRODUCT.toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase3, "toLowerCase(...)");
        String MANUFACTURER = Build.MANUFACTURER;
        Intrinsics.checkNotNullExpressionValue(MANUFACTURER, "MANUFACTURER");
        String lowerCase4 = MANUFACTURER.toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase4, "toLowerCase(...)");
        String BRAND = Build.BRAND;
        Intrinsics.checkNotNullExpressionValue(BRAND, "BRAND");
        String lowerCase5 = BRAND.toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase5, "toLowerCase(...)");
        String DEVICE = Build.DEVICE;
        Intrinsics.checkNotNullExpressionValue(DEVICE, "DEVICE");
        String lowerCase6 = DEVICE.toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase6, "toLowerCase(...)");
        String str = lowerCase;
        if (!String.valueOf(str).contains(String.valueOf("generic")) && !String.valueOf(str).contains(String.valueOf("emulator"))) {
            String str2 = lowerCase2;
            if (!String.valueOf(str2).contains(String.valueOf("emulator")) && !String.valueOf(str2).contains(String.valueOf("android sdk")) && !String.valueOf(str2).contains(String.valueOf("ldplayer")) && !String.valueOf(lowerCase4).contains(String.valueOf("genymotion"))) {
                String str3 = lowerCase3;
                if (!String.valueOf(str3).contains(String.valueOf("sdk")) && !String.valueOf(str3).contains(String.valueOf("emulator")) && !String.valueOf(str3).contains(String.valueOf("simulator")) && !String.valueOf(lowerCase5).startsWith(String.valueOf("generic")) && !String.valueOf(lowerCase6).startsWith(String.valueOf("generic"))) {
                    return false;
                }
            }
        }
        return true;
    }
}

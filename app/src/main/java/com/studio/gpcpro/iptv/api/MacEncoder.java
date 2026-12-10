package com.studio.gpcpro.iptv.api;

import android.util.Base64;
import androidx.constraintlayout.widget.ConstraintLayout;
import java.util.Map;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.random.Random;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;
import org.json.JSONObject;

/* JADX INFO: compiled from: MacEncoder.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class MacEncoder {
    private static final String CHARSET = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    public static final MacEncoder INSTANCE = new MacEncoder();

    private MacEncoder() {
    }

    public final String encode(Map<String, ? extends Object> data) {
        Intrinsics.checkNotNullParameter(data, "data");
        String string = new JSONObject(data).toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        byte[] bytes = string.getBytes(Charsets.UTF_8);
        Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
        String strEncodeToString = Base64.encodeToString(bytes, 2);
        int iNextInt = Random.Default.nextInt(0, Math.min(41, strEncodeToString.length() + 1));
        int iNextInt2 = Random.Default.nextInt(5, 21);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < iNextInt2; i++) {
            sb.append(CHARSET.charAt(Random.Default.nextInt(62)));
        }
        String string2 = sb.toString();
        Intrinsics.checkNotNullExpressionValue(string2, "toString(...)");
        Intrinsics.checkNotNull(strEncodeToString);
        String strSubstring = strEncodeToString.substring(0, iNextInt);
        Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
        String strSubstring2 = strEncodeToString.substring(iNextInt);
        Intrinsics.checkNotNullExpressionValue(strSubstring2, "substring(...)");
        return (strSubstring + string2 + strSubstring2) + CHARSET.charAt(iNextInt) + CHARSET.charAt(iNextInt2);
    }

    public final JSONObject decodeResponse(String encodedData) {
        Intrinsics.checkNotNullParameter(encodedData, "encodedData");
        try {
            String strTrim = encodedData.trim();
            if (strTrim.startsWith("{")) {
                return new JSONObject(strTrim);
            }
        } catch (Exception unused) {
        }
        if (encodedData.length() < 2) {
            return null;
        }
        char cCharAt = encodedData.charAt(encodedData.length() - 2);
        char cCharAt2 = encodedData.charAt(encodedData.length() - 1);
        int iIndexOf$default = CHARSET.indexOf(cCharAt);
        int iIndexOf$default2 = CHARSET.indexOf(cCharAt2);
        String strSubstring = encodedData.substring(0, encodedData.length() - 2);
        Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
        if (iIndexOf$default != -1 && iIndexOf$default2 != -1) {
            String strSubstring2 = strSubstring.substring(0, iIndexOf$default);
            Intrinsics.checkNotNullExpressionValue(strSubstring2, "substring(...)");
            String strSubstring3 = strSubstring.substring(iIndexOf$default + iIndexOf$default2);
            Intrinsics.checkNotNullExpressionValue(strSubstring3, "substring(...)");
            strSubstring = strSubstring2 + strSubstring3;
        }
        try {
            byte[] bArrDecode = Base64.decode(strSubstring, 0);
            Intrinsics.checkNotNullExpressionValue(bArrDecode, "decode(...)");
            return new JSONObject(new String(bArrDecode, Charsets.UTF_8));
        } catch (Exception unused2) {
            return null;
        }
    }
}

package com.studio.gpcpro.iptv.utils;

import android.app.UiModeManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import com.studio.gpcpro.BuildConfig;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes3.dex */
public final class DeviceMetadataHelper {
    public static void enrichAuthJson(Context context, JSONObject jSONObject) {
        PackageManager packageManager;
        if (jSONObject == null) {
            return;
        }
        try {
            StringBuilder sb = new StringBuilder();
            String str = Build.MANUFACTURER;
            if (str != null) {
                sb.append(str);
                sb.append(" ");
            }
            String str2 = Build.MODEL;
            if (str2 != null) {
                sb.append(str2);
            }
            String strTrim = sb.toString().trim();
            if (!strTrim.isEmpty()) {
                jSONObject.put("device_model", strTrim);
            }
            Object obj = "phone";
            if (context != null) {
                jSONObject.put("package_name", context.getPackageName());
                boolean zHasSystemFeature = false;
                UiModeManager uiModeManager = (UiModeManager) context.getSystemService("uimode");
                if (uiModeManager != null && uiModeManager.getCurrentModeType() == 4) {
                    zHasSystemFeature = true;
                }
                if (!zHasSystemFeature && (packageManager = context.getPackageManager()) != null) {
                    zHasSystemFeature = packageManager.hasSystemFeature("android.software.leanback");
                }
                if (zHasSystemFeature) {
                    obj = "tv";
                }
            }
            jSONObject.put("device_type", obj);
            jSONObject.put("app_version", BuildConfig.VERSION_NAME);
            jSONObject.put("version_code", BuildConfig.VERSION_CODE);
        } catch (Exception unused) {
        }
    }
}

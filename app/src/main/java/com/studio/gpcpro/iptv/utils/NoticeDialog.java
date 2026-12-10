package com.studio.gpcpro.iptv.utils;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AlertDialog;
import com.studio.gpcpro.R;

/* JADX INFO: loaded from: classes3.dex */
public class NoticeDialog {

    static class ExitListener implements DialogInterface.OnClickListener {
        final Activity activity;

        ExitListener(Activity activity) {
            this.activity = activity;
        }

        @Override // android.content.DialogInterface.OnClickListener
        public void onClick(DialogInterface dialogInterface, int i) {
            try {
                Activity activity = this.activity;
                if (activity != null) {
                    activity.finishAffinity();
                }
            } catch (Exception unused) {
            }
            System.exit(0);
        }
    }

    static class MaintenanceRunnable implements Runnable {
        final Context val$context;
        final String val$message;
        final String val$title;

        MaintenanceRunnable(Context context, String str, String str2) {
            this.val$context = context;
            this.val$title = str;
            this.val$message = str2;
        }

        @Override // java.lang.Runnable
        public void run() {
            try {
                Activity activityFindActivity = UpdateDialog.findActivity(this.val$context);
                if (activityFindActivity == null || activityFindActivity.isFinishing()) {
                    return;
                }
                AlertDialog.Builder builder = new AlertDialog.Builder(activityFindActivity, R.style.Theme_WebPlayer_Dialog);
                String str = this.val$title;
                if (str == null || str.isEmpty()) {
                    str = "Modo Manutenção";
                }
                builder.setTitle(str);
                String str2 = this.val$message;
                if (str2 == null || str2.isEmpty()) {
                    str2 = "Estamos realizando melhorias em nossos servidores. Retornaremos em breve!";
                }
                builder.setMessage(str2);
                builder.setCancelable(false);
                builder.setPositiveButton("SAIR DO APLICATIVO", new ExitListener(activityFindActivity));
                builder.show();
            } catch (Exception unused) {
            }
        }
    }

    static class NoticeRunnable implements Runnable {
        final Context val$context;
        final String val$message;
        final String val$title;

        NoticeRunnable(Context context, String str, String str2) {
            this.val$context = context;
            this.val$title = str;
            this.val$message = str2;
        }

        @Override // java.lang.Runnable
        public void run() {
            try {
                Activity activityFindActivity = UpdateDialog.findActivity(this.val$context);
                if (activityFindActivity == null || activityFindActivity.isFinishing()) {
                    return;
                }
                AlertDialog.Builder builder = new AlertDialog.Builder(activityFindActivity, R.style.Theme_WebPlayer_Dialog);
                String str = this.val$title;
                if (str == null || str.isEmpty()) {
                    str = "Aviso Importante";
                }
                builder.setTitle(str);
                builder.setMessage(this.val$message);
                builder.setCancelable(true);
                builder.setPositiveButton("ENTENDIDO", (DialogInterface.OnClickListener) null);
                builder.show();
            } catch (Exception unused) {
            }
        }
    }

    public static void showMaintenance(Context context, String str, String str2) {
        if (context == null) {
            return;
        }
        new Handler(Looper.getMainLooper()).post(new MaintenanceRunnable(context, str, str2));
    }

    public static void showNotice(Context context, String str, String str2) {
        if (context == null) {
            return;
        }
        new Handler(Looper.getMainLooper()).post(new NoticeRunnable(context, str, str2));
    }
}

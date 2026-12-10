package com.studio.gpcpro.iptv.ui.passwords;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.TextView;
import android.widget.Toast;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.exifinterface.media.ExifInterface;
import androidx.media3.extractor.metadata.icy.IcyHeaders;
import com.studio.gpcpro.R;
import com.studio.gpcpro.iptv.data.ParentalManager;
import java.util.List;
import java.util.Map;
import kotlin.Metadata;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: ParentalControlDialog.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class ParentalControlDialog {
    private boolean confirmingPin;
    private final Context context;
    private StringBuilder currentPin;
    private Dialog dialog;
    private List<? extends View> dots;
    private String firstPin;
    private boolean isSettingNewPin;
    private Function0<Unit> onCancel;
    private Function0<Unit> onSuccess;
    private final ParentalManager parentalManager;

    public ParentalControlDialog(Context context, ParentalManager parentalManager) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(parentalManager, "parentalManager");
        this.context = context;
        this.parentalManager = parentalManager;
        this.currentPin = new StringBuilder();
        this.firstPin = "";
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ void showVerifyDialog$default(ParentalControlDialog parentalControlDialog, Function0 function0, Function0 function1, int i, Object obj) {
        if ((i & 2) != 0) {
            function1 = new Function0<Unit>() { // from class: com.studio.gpcpro.iptv.ui.passwords.ParentalControlDialog.showVerifyDialog.1
                /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
                public final void invoke2() {
                }

                @Override // kotlin.jvm.functions.Function0
                public /* bridge */ /* synthetic */ Unit invoke() {
                    invoke2();
                    return Unit.INSTANCE;
                }
            };
        }
        parentalControlDialog.showVerifyDialog(function0, function1);
    }

    public final void showVerifyDialog(Function0<Unit> onSuccess, Function0<Unit> onCancel) {
        Intrinsics.checkNotNullParameter(onSuccess, "onSuccess");
        Intrinsics.checkNotNullParameter(onCancel, "onCancel");
        this.isSettingNewPin = false;
        this.confirmingPin = false;
        this.onSuccess = onSuccess;
        this.onCancel = onCancel;
        String string = this.context.getString(R.string.dialog_password_title);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        String string2 = this.context.getString(R.string.dialog_password_subtitle);
        Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
        showDialog(string, string2);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ void showChangePasswordDialog$default(ParentalControlDialog parentalControlDialog, Function0 function0, Function0 function1, int i, Object obj) {
        if ((i & 2) != 0) {
            function1 = new Function0<Unit>() { // from class: com.studio.gpcpro.iptv.ui.passwords.ParentalControlDialog.showChangePasswordDialog.1
                /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
                public final void invoke2() {
                }

                @Override // kotlin.jvm.functions.Function0
                public /* bridge */ /* synthetic */ Unit invoke() {
                    invoke2();
                    return Unit.INSTANCE;
                }
            };
        }
        parentalControlDialog.showChangePasswordDialog(function0, function1);
    }

    public final void showChangePasswordDialog(Function0<Unit> onSuccess, Function0<Unit> onCancel) {
        Intrinsics.checkNotNullParameter(onSuccess, "onSuccess");
        Intrinsics.checkNotNullParameter(onCancel, "onCancel");
        this.isSettingNewPin = true;
        this.confirmingPin = false;
        this.firstPin = "";
        this.onSuccess = onSuccess;
        this.onCancel = onCancel;
        showDialog("Digite a nova senha", "4 dígitos");
    }

    private final void showDialog(String title, String subtitle) {
        StringsKt.clear(this.currentPin);
        Dialog dialog = new Dialog(this.context);
        dialog.requestWindowFeature(1);
        View viewInflate = LayoutInflater.from(dialog.getContext()).inflate(R.layout.dialog_password, (ViewGroup) null);
        dialog.setContentView(viewInflate);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(0));
        }
        Window window2 = dialog.getWindow();
        if (window2 != null) {
            window2.setLayout(-2, -2);
        }
        Window window3 = dialog.getWindow();
        if (window3 != null) {
            window3.addFlags(128);
        }
        Intrinsics.checkNotNull(viewInflate);
        initViews(viewInflate, title, subtitle);
        dialog.setCancelable(true);
        dialog.setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.studio.gpcpro.iptv.ui.passwords.ParentalControlDialog$$ExternalSyntheticLambda3
            @Override // android.content.DialogInterface.OnCancelListener
            public final void onCancel(DialogInterface dialogInterface) {
                ParentalControlDialog.showDialog$lambda$1$lambda$0(ParentalControlDialog.this, dialogInterface);
            }
        });
        dialog.show();
        this.dialog = dialog;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void showDialog$lambda$1$lambda$0(ParentalControlDialog this$0, DialogInterface dialogInterface) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Function0<Unit> function0 = this$0.onCancel;
        if (function0 != null) {
            function0.invoke();
        }
    }

    private final void initViews(View view, String title, String subtitle) {
        TextView textView = (TextView) view.findViewById(R.id.tvDialogTitle);
        if (textView != null) {
            textView.setText(title);
        }
        TextView textView2 = (TextView) view.findViewById(R.id.tvSubtitle);
        if (textView2 != null) {
            textView2.setText(subtitle);
        }
        this.dots = java.util.Arrays.asList(view.findViewById(R.id.dot1), view.findViewById(R.id.dot2), view.findViewById(R.id.dot3), view.findViewById(R.id.dot4));
        updateDots();
        for (Map.Entry entry : MapsKt.mapOf(TuplesKt.to(Integer.valueOf(R.id.btn_0), "0"), TuplesKt.to(Integer.valueOf(R.id.btn_1), IcyHeaders.REQUEST_HEADER_ENABLE_METADATA_VALUE), TuplesKt.to(Integer.valueOf(R.id.btn_2), ExifInterface.GPS_MEASUREMENT_2D), TuplesKt.to(Integer.valueOf(R.id.btn_3), ExifInterface.GPS_MEASUREMENT_3D), TuplesKt.to(Integer.valueOf(R.id.btn_4), "4"), TuplesKt.to(Integer.valueOf(R.id.btn_5), "5"), TuplesKt.to(Integer.valueOf(R.id.btn_6), "6"), TuplesKt.to(Integer.valueOf(R.id.btn_7), "7"), TuplesKt.to(Integer.valueOf(R.id.btn_8), "8"), TuplesKt.to(Integer.valueOf(R.id.btn_9), "9")).entrySet()) {
            int iIntValue = ((Number) entry.getKey()).intValue();
            final String str = (String) entry.getValue();
            TextView textView3 = (TextView) view.findViewById(iIntValue);
            if (textView3 != null) {
                Intrinsics.checkNotNull(textView3);
                textView3.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.passwords.ParentalControlDialog$$ExternalSyntheticLambda0
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view2) {
                        ParentalControlDialog.initViews$lambda$4$lambda$3$lambda$2(ParentalControlDialog.this, str, view2);
                    }
                });
                textView3.setFocusable(true);
                textView3.setFocusableInTouchMode(true);
            }
        }
        TextView textView4 = (TextView) view.findViewById(R.id.btn_clear);
        if (textView4 != null) {
            textView4.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.passwords.ParentalControlDialog$$ExternalSyntheticLambda1
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    ParentalControlDialog.initViews$lambda$6$lambda$5(ParentalControlDialog.this, view2);
                }
            });
            textView4.setFocusable(true);
            textView4.setFocusableInTouchMode(true);
        }
        TextView textView5 = (TextView) view.findViewById(R.id.btn_confirm);
        if (textView5 != null) {
            textView5.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.passwords.ParentalControlDialog$$ExternalSyntheticLambda2
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    ParentalControlDialog.initViews$lambda$8$lambda$7(ParentalControlDialog.this, view2);
                }
            });
            textView5.setFocusable(true);
            textView5.setFocusableInTouchMode(true);
        }
        TextView textView6 = (TextView) view.findViewById(R.id.btn_1);
        if (textView6 != null) {
            textView6.requestFocus();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initViews$lambda$4$lambda$3$lambda$2(ParentalControlDialog this$0, String digit, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(digit, "$digit");
        this$0.addDigit(digit);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initViews$lambda$6$lambda$5(ParentalControlDialog this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.removeDigit();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initViews$lambda$8$lambda$7(ParentalControlDialog this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.confirmPin();
    }

    private final void addDigit(String digit) {
        if (this.currentPin.length() < 4) {
            this.currentPin.append(digit);
            updateDots();
            if (this.currentPin.length() == 4) {
                confirmPin();
            }
        }
    }

    private final void removeDigit() {
        if (this.currentPin.length() > 0) {
            StringBuilder sb = this.currentPin;
            sb.deleteCharAt(sb.length() - 1);
            updateDots();
        }
    }

    private final void updateDots() {
        List<? extends View> list = this.dots;
        if (list == null) {
            Intrinsics.throwUninitializedPropertyAccessException("dots");
            list = null;
        }
        int i = 0;
        for (Object obj : list) {
            int i2 = i + 1;
            if (i < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            View view = (View) obj;
            if (i < this.currentPin.length()) {
                view.setBackgroundResource(R.drawable.password_parental_filled);
            } else {
                view.setBackgroundResource(R.drawable.password_parental);
            }
            i = i2;
        }
    }

    private final void confirmPin() {
        if (this.currentPin.length() != 4) {
            Toast.makeText(this.context, "Digite 4 dígitos", 0).show();
            return;
        }
        String string = this.currentPin.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        if (this.isSettingNewPin) {
            handleNewPinFlow(string);
        } else {
            verifyPin(string);
        }
    }

    private final void handleNewPinFlow(String enteredPin) {
        if (!this.confirmingPin) {
            this.firstPin = enteredPin;
            this.confirmingPin = true;
            StringsKt.clear(this.currentPin);
            updateDots();
            Toast.makeText(this.context, "Confirme a nova senha", 0).show();
            return;
        }
        if (Intrinsics.areEqual(enteredPin, this.firstPin)) {
            this.parentalManager.setPin(enteredPin);
            Toast.makeText(this.context, "✅ Senha alterada com sucesso!", 0).show();
            Dialog dialog = this.dialog;
            if (dialog != null) {
                dialog.dismiss();
            }
            Function0<Unit> function0 = this.onSuccess;
            if (function0 != null) {
                function0.invoke();
                return;
            }
            return;
        }
        Toast.makeText(this.context, "❌ As senhas não coincidem", 0).show();
        this.confirmingPin = false;
        this.firstPin = "";
        StringsKt.clear(this.currentPin);
        updateDots();
    }

    private final void verifyPin(String enteredPin) {
        if (this.parentalManager.verifyPin(enteredPin)) {
            Dialog dialog = this.dialog;
            if (dialog != null) {
                dialog.dismiss();
            }
            Function0<Unit> function0 = this.onSuccess;
            if (function0 != null) {
                function0.invoke();
                return;
            }
            return;
        }
        Toast.makeText(this.context, "❌ Senha incorreta", 0).show();
        StringsKt.clear(this.currentPin);
        updateDots();
    }

    public final void dismiss() {
        Dialog dialog = this.dialog;
        if (dialog != null) {
            dialog.dismiss();
        }
    }

    public final boolean isShowing() {
        Dialog dialog = this.dialog;
        return dialog != null && dialog.isShowing();
    }
}

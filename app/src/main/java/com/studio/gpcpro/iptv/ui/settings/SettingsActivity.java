package com.studio.gpcpro.iptv.ui.settings;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.support.v4.media.session.PlaybackStateCompat;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.LifecycleOwnerKt;
import androidx.media3.exoplayer.ExoPlayer;
import com.bumptech.glide.Glide;
import com.google.gson.Gson;
import com.studio.gpcpro.R;
import com.studio.gpcpro.iptv.data.GerenciaAppRepository;
import com.studio.gpcpro.iptv.data.ParentalManager;
import com.studio.gpcpro.iptv.data.ProfileManager;
import com.studio.gpcpro.iptv.data.SessionManager;
import com.studio.gpcpro.iptv.model.UserProfile;
import com.studio.gpcpro.iptv.model.XtreamAuthResponse;
import com.studio.gpcpro.iptv.model.XtreamUserInfo;
import com.studio.gpcpro.iptv.ui.BaseActivity;
import com.studio.gpcpro.iptv.ui.login.LoginActivity;
import com.studio.gpcpro.iptv.utils.SettingsHelper;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import kotlin.Metadata;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;
import kotlin.text.StringsKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Dispatchers;

/* JADX INFO: compiled from: SettingsActivity.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class SettingsActivity extends BaseActivity {
    public GerenciaAppRepository gerenciaRepo;
    public ParentalManager parentalManager;
    public LinearLayout sectionAccount;
    public LinearLayout sectionCache;
    public LinearLayout sectionLanguage;
    public LinearLayout sectionPin;
    public LinearLayout sectionPlayer;
    public SessionManager sessionManager;
    public LinearLayout tabAccount;
    public LinearLayout tabCache;
    public LinearLayout tabLanguage;
    public LinearLayout tabLogout;
    public LinearLayout tabPin;
    public LinearLayout tabPlayer;
    private final List<LinearLayout> allTabs = new ArrayList();
    private final List<LinearLayout> allSections = new ArrayList();
    private final String PREF_NAME = "settings_prefs";
    private final String KEY_PLAYER = "player_type";
    private final String KEY_LANGUAGE = "language";
    public final int[] sectionFirstFocusIds = {0, R.id.optPlayerInternal, 0, R.id.btnClearCache, R.id.optLangPt};

    public final void setupLanguage() {
        SettingsHelper.setupSpeedSection(this, this.sessionManager);
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        SettingsActivity settingsActivity = this;
        this.sessionManager = new SessionManager(settingsActivity);
        this.parentalManager = new ParentalManager(settingsActivity);
        this.gerenciaRepo = new GerenciaAppRepository(settingsActivity);
        bindViews();
        loadBackground();
        setupTabs();
        setupAccount();
        setupPlayer();
        setupPin();
        setupCache();
        setupLanguage();
        setupLogout();
        selectTab(0);
    }

    public final void bindViews() {
        View viewFindViewById = findViewById(R.id.tabAccount);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById, "findViewById(...)");
        this.tabAccount = (LinearLayout) viewFindViewById;
        View viewFindViewById2 = findViewById(R.id.tabPlayer);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById2, "findViewById(...)");
        this.tabPlayer = (LinearLayout) viewFindViewById2;
        View viewFindViewById3 = findViewById(R.id.tabPin);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById3, "findViewById(...)");
        this.tabPin = (LinearLayout) viewFindViewById3;
        View viewFindViewById4 = findViewById(R.id.tabCache);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById4, "findViewById(...)");
        this.tabCache = (LinearLayout) viewFindViewById4;
        View viewFindViewById5 = findViewById(R.id.tabLanguage);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById5, "findViewById(...)");
        this.tabLanguage = (LinearLayout) viewFindViewById5;
        View viewFindViewById6 = findViewById(R.id.tabLogout);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById6, "findViewById(...)");
        this.tabLogout = (LinearLayout) viewFindViewById6;
        View viewFindViewById7 = findViewById(R.id.sectionAccount);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById7, "findViewById(...)");
        this.sectionAccount = (LinearLayout) viewFindViewById7;
        View viewFindViewById8 = findViewById(R.id.sectionPlayer);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById8, "findViewById(...)");
        this.sectionPlayer = (LinearLayout) viewFindViewById8;
        View viewFindViewById9 = findViewById(R.id.sectionPin);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById9, "findViewById(...)");
        this.sectionPin = (LinearLayout) viewFindViewById9;
        View viewFindViewById10 = findViewById(R.id.sectionCache);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById10, "findViewById(...)");
        this.sectionCache = (LinearLayout) viewFindViewById10;
        View viewFindViewById11 = findViewById(R.id.sectionLanguage);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById11, "findViewById(...)");
        this.sectionLanguage = (LinearLayout) viewFindViewById11;
        List<LinearLayout> list = this.allTabs;
        LinearLayout linearLayout = this.tabAccount;
        LinearLayout linearLayout2 = null;
        if (linearLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("tabAccount");
            linearLayout = null;
        }
        LinearLayout linearLayout3 = this.tabPlayer;
        if (linearLayout3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("tabPlayer");
            linearLayout3 = null;
        }
        LinearLayout linearLayout4 = this.tabPin;
        if (linearLayout4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("tabPin");
            linearLayout4 = null;
        }
        LinearLayout linearLayout5 = this.tabCache;
        if (linearLayout5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("tabCache");
            linearLayout5 = null;
        }
        LinearLayout linearLayout6 = this.tabLanguage;
        if (linearLayout6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("tabLanguage");
            linearLayout6 = null;
        }
        list.addAll(java.util.Arrays.asList(linearLayout, linearLayout3, linearLayout4, linearLayout5, linearLayout6));
        List<LinearLayout> list2 = this.allSections;
        LinearLayout linearLayout7 = this.sectionAccount;
        if (linearLayout7 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sectionAccount");
            linearLayout7 = null;
        }
        LinearLayout linearLayout8 = this.sectionPlayer;
        if (linearLayout8 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sectionPlayer");
            linearLayout8 = null;
        }
        LinearLayout linearLayout9 = this.sectionPin;
        if (linearLayout9 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sectionPin");
            linearLayout9 = null;
        }
        LinearLayout linearLayout10 = this.sectionCache;
        if (linearLayout10 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sectionCache");
            linearLayout10 = null;
        }
        LinearLayout linearLayout11 = this.sectionLanguage;
        if (linearLayout11 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sectionLanguage");
        } else {
            linearLayout2 = linearLayout11;
        }
        list2.addAll(java.util.Arrays.asList(linearLayout7, linearLayout8, linearLayout9, linearLayout10, linearLayout2));
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.settings.SettingsActivity$$ExternalSyntheticLambda10
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                SettingsActivity.bindViews$lambda$0(SettingsActivity.this, view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindViews$lambda$0(SettingsActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.finish();
    }

    public final void setupTabs() {
        int i = 0;
        for (Object obj : this.allTabs) {
            int i2 = i + 1;
            if (i < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            final int tabIdx = i;
            LinearLayout linearLayout = (LinearLayout) obj;
            linearLayout.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.settings.SettingsActivity$$ExternalSyntheticLambda5
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    SettingsActivity.setupTabs$lambda$3$lambda$1(SettingsActivity.this, tabIdx, view);
                }
            });
            linearLayout.setOnKeyListener(new View.OnKeyListener() { // from class: com.studio.gpcpro.iptv.ui.settings.SettingsActivity$$ExternalSyntheticLambda6
                @Override // android.view.View.OnKeyListener
                public final boolean onKey(View view, int i3, KeyEvent keyEvent) {
                    return SettingsActivity.setupTabs$lambda$3$lambda$2(SettingsActivity.this, tabIdx, view, i3, keyEvent);
                }
            });
            i = i2;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupTabs$lambda$3$lambda$1(SettingsActivity this$0, int i, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.selectTab(i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean setupTabs$lambda$3$lambda$2(SettingsActivity this$0, int i, View view, int i2, KeyEvent keyEvent) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if (keyEvent.getAction() != 0 || i2 != 22) {
            return false;
        }
        this$0.selectTab(i);
        return true;
    }

    public final void selectTab(int index) {
        Iterator it = this.allTabs.iterator();
        while (it.hasNext()) {
            ((LinearLayout) it.next()).setSelected(false);
        }
        Iterator it2 = this.allSections.iterator();
        while (it2.hasNext()) {
            ((LinearLayout) it2.next()).setVisibility(8);
        }
        this.allTabs.get(index).setSelected(true);
        this.allSections.get(index).setVisibility(0);
        final int i = this.sectionFirstFocusIds[index];
        if (index == 2) {
            this.allTabs.get(index).clearFocus();
            final EditText editText = (EditText) findViewById(R.id.etCurrentPin);
            if (editText != null) {
                editText.post(new Runnable() { // from class: com.studio.gpcpro.iptv.ui.settings.SettingsActivity$$ExternalSyntheticLambda2
                    @Override // java.lang.Runnable
                    public final void run() {
                        SettingsActivity.selectTab$lambda$7$lambda$6(editText);
                    }
                });
                return;
            }
            return;
        }
        if (i != 0) {
            this.allTabs.get(index).clearFocus();
            View viewFindViewById = findViewById(i);
            if (viewFindViewById != null) {
                viewFindViewById.post(new Runnable() { // from class: com.studio.gpcpro.iptv.ui.settings.SettingsActivity$$ExternalSyntheticLambda3
                    @Override // java.lang.Runnable
                    public final void run() {
                        SettingsActivity.selectTab$lambda$8(SettingsActivity.this, i);
                    }
                });
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void selectTab$lambda$7$lambda$6(EditText this_apply) {
        Intrinsics.checkNotNullParameter(this_apply, "$this_apply");
        this_apply.requestFocus();
        try {
            Object systemService = this_apply.getContext().getSystemService("input_method");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.view.inputmethod.InputMethodManager");
            ((InputMethodManager) systemService).showSoftInput(this_apply, 1);
        } catch (Exception unused) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void selectTab$lambda$8(SettingsActivity this$0, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        View viewFindViewById = this$0.findViewById(i);
        if (viewFindViewById != null) {
            viewFindViewById.requestFocus();
        }
    }

    /* JADX WARN: Code duplicated, block: B:71:0x0186 A[Catch: Exception -> 0x0193, TryCatch #3 {Exception -> 0x0193, blocks: (B:59:0x0157, B:61:0x0165, B:63:0x016b, B:67:0x017a, B:65:0x0174, B:71:0x0186, B:73:0x018a, B:74:0x018e), top: B:89:0x0157 }] */
    /* JADX WARN: Code duplicated, block: B:73:0x018a A[Catch: Exception -> 0x0193, TryCatch #3 {Exception -> 0x0193, blocks: (B:59:0x0157, B:61:0x0165, B:63:0x016b, B:67:0x017a, B:65:0x0174, B:71:0x0186, B:73:0x018a, B:74:0x018e), top: B:89:0x0157 }] */
    public final void setupAccount() {
        String str;
        SessionManager sessionManager;
        XtreamUserInfo userInfo;
        XtreamAuthResponse xtreamAuthResponse;
        TextView textView = (TextView) findViewById(R.id.tvAccountUser);
        SessionManager sessionManager2 = this.sessionManager;
        if (sessionManager2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
            sessionManager2 = null;
        }
        String username = sessionManager2.getUsername();
        textView.setText(StringsKt.isBlank(username) ? "—" : username);
        SessionManager sessionManager3 = this.sessionManager;
        if (sessionManager3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
            sessionManager3 = null;
        }
        XtreamAuthResponse authResponse = sessionManager3.getAuthResponse();
        try {
            UserProfile activeProfile = new ProfileManager(this).getActiveProfile();
            if (activeProfile != null) {
                String authResponseJson = activeProfile.getAuthResponseJson();
                if (!StringsKt.isBlank(authResponseJson) && (xtreamAuthResponse = (XtreamAuthResponse) new Gson().fromJson(authResponseJson, XtreamAuthResponse.class)) != null) {
                    authResponse = xtreamAuthResponse;
                }
            }
        } catch (Exception e) {
        }
        if (authResponse != null && (userInfo = authResponse.getUserInfo()) != null) {
            String status = userInfo.getStatus();
            TextView textView2 = (TextView) findViewById(R.id.tvAccountStatus);
            if (Intrinsics.areEqual(status, "Active")) {
                textView2.setText(getString(R.string.settings_account_active));
                textView2.setTextColor(getColor(R.color.accent_green));
            } else {
                textView2.setText(status != null ? status : "—");
                textView2.setTextColor(getColor(R.color.accent_red));
            }
            String expDate = userInfo.getExpDate();
            TextView textView3 = (TextView) findViewById(R.id.tvAccountExpiry);
            if (expDate != null) {
                try {
                    textView3.setText(new SimpleDateFormat("dd/MM/yyyy", new Locale("pt", "BR")).format(new Date(Long.parseLong(expDate) * ((long) 1000))));
                } catch (Exception e2) {
                    textView3.setText(expDate);
                }
            } else {
                textView3.setText("—");
            }
            String maxConnections = userInfo.getMaxConnections();
            String activeCons = userInfo.getActiveCons();
            TextView textView4 = (TextView) findViewById(R.id.tvAccountConnections);
            if (activeCons == null || StringsKt.isBlank(activeCons)) {
            }
            if (maxConnections == null || StringsKt.isBlank(maxConnections)) {
                maxConnections = "0";
            }
            try {
                int profileCount = new ProfileManager(this).getProfileCount();
                if (profileCount > Integer.parseInt(maxConnections)) {
                    maxConnections = String.valueOf(profileCount);
                }
            } catch (Exception e3) {
            }
            textView4.setText(maxConnections);
        }
        TextView textView5 = (TextView) findViewById(R.id.tvAccountMac);
        GerenciaAppRepository gerenciaAppRepository = this.gerenciaRepo;
        if (gerenciaAppRepository == null) {
            Intrinsics.throwUninitializedPropertyAccessException("gerenciaRepo");
            gerenciaAppRepository = null;
        }
        String upperCase = gerenciaAppRepository.getCurrentMac().toUpperCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(upperCase, "toUpperCase(...)");
        String serverUrl = "";
        try {
            UserProfile activeProfile2 = new ProfileManager(this).getActiveProfile();
            if (activeProfile2 == null) {
                sessionManager = this.sessionManager;
                if (sessionManager == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("toUpperCase(...)");
                    sessionManager = null;
                }
                serverUrl = sessionManager.getServerUrl();
            } else {
                String name = activeProfile2.getName();
                if (name == null || StringsKt.isBlank(name)) {
                    name = activeProfile2.getServerUrl();
                }
                if (name == null || StringsKt.isBlank(name)) {
                    sessionManager = this.sessionManager;
                    if (sessionManager == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("toUpperCase(...)");
                        sessionManager = null;
                    }
                    serverUrl = sessionManager.getServerUrl();
                } else {
                    serverUrl = name;
                }
            }
        } catch (Exception e4) {
        }
        if (StringsKt.isBlank(serverUrl)) {
            str = upperCase;
        } else {
            str = upperCase + "\nConectado: " + serverUrl;
        }
        textView5.setText(str);
    }

    public final void setupPlayer() {
        final SharedPreferences sharedPreferences = getSharedPreferences(this.PREF_NAME, 0);
        String string = sharedPreferences.getString(this.KEY_PLAYER, "internal");
        String str = string != null ? string : "internal";
        LinearLayout linearLayout = (LinearLayout) findViewById(R.id.optPlayerInternal);
        LinearLayout linearLayout2 = (LinearLayout) findViewById(R.id.optPlayerExternal);
        final View viewFindViewById = findViewById(R.id.dotInternal);
        final View viewFindViewById2 = findViewById(R.id.dotExternal);
        setupPlayer$updatePlayerUI(viewFindViewById, viewFindViewById2, str);
        linearLayout.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.settings.SettingsActivity$$ExternalSyntheticLambda11
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                SettingsActivity.setupPlayer$lambda$10(sharedPreferences, SettingsActivity.this, viewFindViewById, viewFindViewById2, view);
            }
        });
        linearLayout2.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.settings.SettingsActivity$$ExternalSyntheticLambda12
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                SettingsActivity.setupPlayer$lambda$11(sharedPreferences, SettingsActivity.this, viewFindViewById, viewFindViewById2, view);
            }
        });
        SettingsHelper.setupStreamAndEpg(this);
    }

    private static final void setupPlayer$updatePlayerUI(View view, View view2, String str) {
        view.setBackgroundResource(Intrinsics.areEqual(str, "internal") ? R.drawable.bg_button_gold : R.drawable.bg_icon_circle);
        view2.setBackgroundResource(Intrinsics.areEqual(str, "external") ? R.drawable.bg_button_gold : R.drawable.bg_icon_circle);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupPlayer$lambda$10(SharedPreferences sharedPreferences, SettingsActivity this$0, View view, View view2, View view3) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        sharedPreferences.edit().putString(this$0.KEY_PLAYER, "internal").apply();
        setupPlayer$updatePlayerUI(view, view2, "internal");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupPlayer$lambda$11(SharedPreferences sharedPreferences, SettingsActivity this$0, View view, View view2, View view3) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        sharedPreferences.edit().putString(this$0.KEY_PLAYER, "external").apply();
        setupPlayer$updatePlayerUI(view, view2, "external");
    }

    public final void setupPin() {
        updatePinUI();
        final EditText editText = (EditText) findViewById(R.id.etCurrentPin);
        final EditText editText2 = (EditText) findViewById(R.id.etNewPin);
        final EditText editText3 = (EditText) findViewById(R.id.etConfirmPin);
        final TextView textView = (TextView) findViewById(R.id.tvPinError);
        TextView textView2 = (TextView) findViewById(R.id.btnPinSave);
        ((TextView) findViewById(R.id.btnPinCancel)).setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.settings.SettingsActivity$$ExternalSyntheticLambda8
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                SettingsActivity.setupPin$lambda$12(editText, editText2, editText3, textView, view);
            }
        });
        textView2.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.settings.SettingsActivity$$ExternalSyntheticLambda9
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                SettingsActivity.setupPin$lambda$13(editText, editText2, editText3, SettingsActivity.this, textView, view);
            }
        });
        TextWatcher textWatcher = new TextWatcher() { // from class: com.studio.gpcpro.iptv.ui.settings.SettingsActivity$setupPin$textWatcher$1
            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable s) {
            }

            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                textView.setVisibility(8);
            }
        };
        editText.addTextChangedListener(textWatcher);
        editText2.addTextChangedListener(textWatcher);
        editText3.addTextChangedListener(textWatcher);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupPin$lambda$12(EditText editText, EditText editText2, EditText editText3, TextView textView, View view) {
        editText.setText("");
        editText2.setText("");
        editText3.setText("");
        textView.setVisibility(8);
        editText.requestFocus();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupPin$lambda$13(EditText editText, EditText editText2, EditText editText3, SettingsActivity this$0, TextView textView, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        String string = editText.getText().toString();
        String string2 = editText2.getText().toString();
        String string3 = editText3.getText().toString();
        Intrinsics.checkNotNull(textView);
        Intrinsics.checkNotNull(editText);
        Intrinsics.checkNotNull(editText2);
        Intrinsics.checkNotNull(editText3);
        this$0.validateAndSavePin(string, string2, string3, textView, editText, editText2, editText3);
    }

    public final void validateAndSavePin(String currentPin, String newPin, String confirmPin, final TextView tvError, EditText etCurrentPin, EditText etNewPin, EditText etConfirmPin) {
        ParentalManager parentalManager = this.parentalManager;
        ParentalManager parentalManager2 = null;
        if (parentalManager == null) {
            Intrinsics.throwUninitializedPropertyAccessException("parentalManager");
            parentalManager = null;
        }
        if (!parentalManager.verifyPin(currentPin)) {
            tvError.setText("Senha atual incorreta");
            tvError.setVisibility(0);
            etCurrentPin.setText("");
            etCurrentPin.requestFocus();
            return;
        }
        if (newPin.length() != 4) {
            tvError.setText("Nova senha deve ter 4 dígitos");
            tvError.setVisibility(0);
            etNewPin.requestFocus();
            return;
        }
        if (!Intrinsics.areEqual(newPin, confirmPin)) {
            tvError.setText("As senhas não conferem");
            tvError.setVisibility(0);
            etConfirmPin.setText("");
            etConfirmPin.requestFocus();
            return;
        }
        if (Intrinsics.areEqual(currentPin, newPin)) {
            tvError.setText("Nova senha deve ser diferente da atual");
            tvError.setVisibility(0);
            etNewPin.setText("");
            etNewPin.requestFocus();
            return;
        }
        ParentalManager parentalManager3 = this.parentalManager;
        if (parentalManager3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("parentalManager");
        } else {
            parentalManager2 = parentalManager3;
        }
        parentalManager2.setPin(newPin);
        etCurrentPin.setText("");
        etNewPin.setText("");
        etConfirmPin.setText("");
        tvError.setText("Senha alterada com sucesso!");
        tvError.setTextColor(getColor(R.color.accent_green));
        tvError.setVisibility(0);
        Toast.makeText(this, "Senha alterada com sucesso!", 0).show();
        etCurrentPin.requestFocus();
        etCurrentPin.postDelayed(new Runnable() { // from class: com.studio.gpcpro.iptv.ui.settings.SettingsActivity$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                SettingsActivity.validateAndSavePin$lambda$14(tvError, SettingsActivity.this);
            }
        }, ExoPlayer.DEFAULT_DETACH_SURFACE_TIMEOUT_MS);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void validateAndSavePin$lambda$14(TextView tvError, SettingsActivity this$0) {
        Intrinsics.checkNotNullParameter(tvError, "$tvError");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        tvError.setTextColor(this$0.getColor(R.color.accent_red));
    }

    public final void updatePinUI() {
        ParentalManager parentalManager = this.parentalManager;
        if (parentalManager == null) {
            Intrinsics.throwUninitializedPropertyAccessException("parentalManager");
            parentalManager = null;
        }
        boolean zIsPinEnabled = parentalManager.isPinEnabled();
        TextView textView = (TextView) findViewById(R.id.tvPinStatus);
        ImageView imageView = (ImageView) findViewById(R.id.imgPinLock);
        if (zIsPinEnabled) {
            textView.setText(getString(R.string.settings_pin_status_locked));
            textView.setTextColor(getColor(R.color.accent_gold));
            imageView.setImageResource(R.drawable.ic_lock);
        } else {
            textView.setText(getString(R.string.settings_pin_status_open));
            textView.setTextColor(getColor(R.color.text_secondary));
            imageView.setImageResource(R.drawable.ic_lock_open);
        }
    }

    public final void setupCache() {
        ((TextView) findViewById(R.id.tvCacheSize)).setText(getCacheSize());
        findViewById(R.id.btnClearCache).setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.settings.SettingsActivity$$ExternalSyntheticLambda7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                SettingsActivity.setupCache$lambda$15(SettingsActivity.this, view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupCache$lambda$15(SettingsActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.clearAppCache();
        ((TextView) this$0.findViewById(R.id.tvCacheSize)).setText(this$0.getCacheSize());
        Toast.makeText(this$0, R.string.cache_cleared, 0).show();
    }

    private final String getCacheSize() {
        File cacheDir = getCacheDir();
        Intrinsics.checkNotNull(cacheDir);
        long dirSize = getDirSize(cacheDir);
        File externalCacheDir = getExternalCacheDir();
        return formatSize(dirSize + (externalCacheDir != null ? getDirSize(externalCacheDir) : 0L));
    }

    private final long getDirSize(File dir) {
        File[] fileArrListFiles;
        long length;
        long j = 0;
        if (dir.isDirectory() && (fileArrListFiles = dir.listFiles()) != null) {
            for (File file : fileArrListFiles) {
                if (file.isDirectory()) {
                    Intrinsics.checkNotNull(file);
                    length = getDirSize(file);
                } else {
                    length = file.length();
                }
                j += length;
            }
        }
        return j;
    }

    private final String formatSize(long size) {
        if (size >= PlaybackStateCompat.ACTION_SET_CAPTIONING_ENABLED) {
            StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
            String str = String.format(new Locale("pt", "BR"), "%.1f MB", Arrays.copyOf(new Object[]{Double.valueOf(size / 1048576.0d)}, 1));
            Intrinsics.checkNotNullExpressionValue(str, "format(...)");
            return str;
        }
        if (size >= 1024) {
            StringCompanionObject stringCompanionObject2 = StringCompanionObject.INSTANCE;
            String str2 = String.format(new Locale("pt", "BR"), "%.1f KB", Arrays.copyOf(new Object[]{Double.valueOf(size / 1024.0d)}, 1));
            Intrinsics.checkNotNullExpressionValue(str2, "format(...)");
            return str2;
        }
        return size + " B";
    }

    public final void clearAppCache() {
        try {
            File cacheDir = getCacheDir();
            Intrinsics.checkNotNullExpressionValue(cacheDir, "getCacheDir(...)");
            FilesKt.deleteRecursively(cacheDir);
            File externalCacheDir = getExternalCacheDir();
            if (externalCacheDir != null) {
                FilesKt.deleteRecursively(externalCacheDir);
            }
        } catch (Exception unused) {
        }
    }

    private static final void setupLanguage$updateLangUI(View view, View view2, View view3, String str) {
        view.setBackgroundResource(Intrinsics.areEqual(str, "pt") ? R.drawable.bg_button_gold : R.drawable.bg_icon_circle);
        view2.setBackgroundResource(Intrinsics.areEqual(str, "en") ? R.drawable.bg_button_gold : R.drawable.bg_icon_circle);
        view3.setBackgroundResource(Intrinsics.areEqual(str, "es") ? R.drawable.bg_button_gold : R.drawable.bg_icon_circle);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupLanguage$lambda$18(SharedPreferences sharedPreferences, SettingsActivity this$0, View view, View view2, View view3, View view4) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        sharedPreferences.edit().putString(this$0.KEY_LANGUAGE, "pt").apply();
        setupLanguage$updateLangUI(view, view2, view3, "pt");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupLanguage$lambda$19(SharedPreferences sharedPreferences, SettingsActivity this$0, View view, View view2, View view3, View view4) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        sharedPreferences.edit().putString(this$0.KEY_LANGUAGE, "en").apply();
        setupLanguage$updateLangUI(view, view2, view3, "en");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupLanguage$lambda$20(SharedPreferences sharedPreferences, SettingsActivity this$0, View view, View view2, View view3, View view4) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        sharedPreferences.edit().putString(this$0.KEY_LANGUAGE, "es").apply();
        setupLanguage$updateLangUI(view, view2, view3, "es");
    }

    /* JADX INFO: renamed from: com.studio.gpcpro.iptv.ui.settings.SettingsActivity$loadBackground$1, reason: invalid class name */
    /* JADX INFO: compiled from: SettingsActivity.kt */
        @DebugMetadata(c = "com.studio.gpcpro.iptv.ui.settings.SettingsActivity$loadBackground$1", f = "SettingsActivity.kt", i = {}, l = {446}, m = "invokeSuspend", n = {}, s = {})
    final class AnonymousClass1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        int label;

        AnonymousClass1(Continuation<? super AnonymousClass1> continuation) {
            super(2, (Continuation) continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation) SettingsActivity.this.new AnonymousClass1((Continuation) continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((AnonymousClass1) (Continuation) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            try {
                if (i == 0) {
                    ResultKt.throwOnFailure(obj);
                    GerenciaAppRepository gerenciaAppRepository = SettingsActivity.this.gerenciaRepo;
                    if (gerenciaAppRepository == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("gerenciaRepo");
                        gerenciaAppRepository = null;
                    }
                    String macHeaderDeviceId = gerenciaAppRepository.getMacHeaderDeviceId();
                    this.label = 1;
                    obj = BuildersKt.withContext(Dispatchers.getIO(), new SettingsActivity$loadBackground$1$bytes$1(SettingsActivity.this, macHeaderDeviceId, null), this);
                    if (obj == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                } else {
                    if (i != 1) {
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    ResultKt.throwOnFailure(obj);
                }
                byte[] bArr = (byte[]) obj;
                if (bArr == null) {
                    return Unit.INSTANCE;
                }
                Glide.with((FragmentActivity) SettingsActivity.this).load(bArr).centerCrop().into((ImageView) SettingsActivity.this.findViewById(R.id.ivBackground));
                return Unit.INSTANCE;
            } catch (Exception e) {
                Log.e("BGLoad", "Settings loadBackground: " + e.getMessage());
            }
            return Unit.INSTANCE;
        }
    }

    public final void loadBackground() {
        BuildersKt.launch(LifecycleOwnerKt.getLifecycleScope(this), kotlin.coroutines.EmptyCoroutineContext.INSTANCE, kotlinx.coroutines.CoroutineStart.DEFAULT, new AnonymousClass1(null));
    }

    public final void setupLogout() {
        LinearLayout linearLayout = this.tabLogout;
        if (linearLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("tabLogout");
            linearLayout = null;
        }
        linearLayout.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.ui.settings.SettingsActivity$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                SettingsActivity.setupLogout$lambda$22(SettingsActivity.this, view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupLogout$lambda$22(SettingsActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        SessionManager sessionManager = this$0.sessionManager;
        if (sessionManager == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
            sessionManager = null;
        }
        sessionManager.clearSession();
        this$0.clearAppCache();
        this$0.getSharedPreferences(this$0.PREF_NAME, 0).edit().clear().apply();
        Intent intent = new Intent(this$0, (Class<?>) LoginActivity.class);
        intent.setFlags(268468224);
        this$0.startActivity(intent);
        this$0.finishAffinity();
        System.exit(0);
    }
}

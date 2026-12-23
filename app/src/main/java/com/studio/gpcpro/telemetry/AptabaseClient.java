package com.studio.gpcpro.telemetry;

import android.app.UiModeManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.StrictMode;
import android.util.Log;
import com.google.common.net.HttpHeaders;
import com.studio.gpcpro.BuildConfig;
import com.studio.gpcpro.iptv.data.ProfileManager;
import com.studio.gpcpro.iptv.model.UserProfile;
import com.studio.gpcpro.iptv.utils.CustomDnsResolver;
import java.net.NetworkInterface;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes3.dex */
public class AptabaseClient {
    private static final String TAG = "AptabaseClient";
    private static volatile OkHttpClient httpClient;
    private static volatile AptabaseClient instance;
    private int appBuildNumber;
    private final String appKey;
    private String appVersion;
    private final Context context;
    private final ExecutorService executor;
    private String fallbackSessionId;
    private final String host;
    private static final long PLAY_DEBOUNCE_MS = 60_000L;
    private static String lastTrackedPlayKey = "";
    private static long lastTrackedPlayTimeMs = 0L;
    private static long bufferStartTime = 0;
    private static String lastPlayingChannel = "";
    private static String lastContentType = "Canal";
    private static String lastContentTitle = "";
    private static String lastSeriesName = "";
    private String currentUsername = "";
    private String currentDeviceId = "";
    private String currentMac = "";

    public static String capitalize(String str) {
        if (str == null) {
            return "";
        }
        String strTrim = str.trim();
        if (strTrim.length() == 0) {
            return "";
        }
        char cCharAt = strTrim.charAt(0);
        if (Character.isUpperCase(cCharAt)) {
            return strTrim;
        }
        StringBuilder sb = new StringBuilder();
        sb.append(Character.toUpperCase(cCharAt));
        if (strTrim.length() > 1) {
            sb.append(strTrim.substring(1));
        }
        return sb.toString();
    }

    private static String matchCodePrefix(String upperModel, String[][] table) {
        for (String[] entry : table) {
            if (upperModel.contains(entry[0])) {
                return entry[1];
            }
        }
        return null;
    }

    public static String getDeviceName() {
        String rawManuf = Build.MANUFACTURER != null ? Build.MANUFACTURER : "";
        String brand = capitalize(rawManuf);
        String rawModel = Build.MODEL != null ? Build.MODEL.trim() : "";
        String upper = rawModel.toUpperCase(Locale.ROOT);
        String combinedUpper = (brand + " " + rawModel).toUpperCase(Locale.ROOT);

        // 1. Tablets específicos e SmartTVs / TV Boxes / Dongles
        if (upper.contains("A9+") || upper.contains("A9 PLUS")) {
            return "Rikkai A9+";
        }
        if (combinedUpper.contains("QILIVE") || combinedUpper.contains("NAGATA")) {
            return "Qilive Smart TV (nagata)";
        }
        if (combinedUpper.contains("EXPRESSLUCK")) {
            return "Expressluck Smart TV";
        }
        String[][] tvAndBoxTable = {
            {"AFTMM", "Amazon Fire TV Stick 4K"}, {"AFTKA", "Amazon Fire TV Stick 4K Max"},
            {"AFTSS", "Amazon Fire TV Stick Lite"}, {"AFTB", "Amazon Fire TV"},
            {"AFT", "Amazon Fire TV Stick"},
            {"MIBOX", "Xiaomi Mi Box S"}, {"MDZ-", "Xiaomi Mi Box S"},
            {"MISTICK", "Xiaomi Mi TV Stick"}, {"MITV-", "Xiaomi Mi TV"},
            {"SABRINA", "Google Chromecast com Google TV"}, {"BOREAL", "Google TV Streamer"},
            {"CHROMECAST", "Google Chromecast"},
            {"MECOOL", "Mecool Android TV Box"}, {"KM2", "Mecool KM2"}, {"KM7", "Mecool KM7"}, {"KT1", "Mecool KT1"},
            {"IZY PLAY", "Intelbras IZY Play"}, {"STV-", "Aquário Smart TV Box"}, {"SMARTY", "Elsys Smarty TV Box"},
            {"HTV", "HTV Box"}, {"BTV", "BTV Box"}, {"TANIX", "Tanix TV Box"}, {"BEELINK", "Beelink TV Box"},
            {"H96", "H96 TV Box"}, {"X96", "X96 TV Box"}, {"T95", "T95 TV Box"},
            {"A95X", "A95X TV Box"}, {"HK1", "HK1 TV Box"}, {"TX3", "TX3 TV Box"},
            {"TX6", "TX6 TV Box"}, {"TX9", "TX9 TV Box"}, {"MXQ", "MXQ TV Box"}
        };
        String tvMatch = matchCodePrefix(upper, tvAndBoxTable);
        if (tvMatch != null) {
            return tvMatch;
        }
        if (brand.equalsIgnoreCase("Amazon") && !upper.contains("TAB") && !upper.contains("FIRE HD")) {
            return "Amazon Fire TV Stick";
        }

        // Smart TVs por fabricante (TCL, LG, Samsung, Philco, Philips, Hisense, AOC, Semp, Multilaser, Toshiba, Aiwa, JVC)
        if (brand.equalsIgnoreCase("TCL") || upper.startsWith("TCL") || upper.equals("C06") || upper.startsWith("C06") || upper.contains("GOOGLE TV") || upper.contains("ANDROID TV")) {
            if (brand.equalsIgnoreCase("TCL") || upper.startsWith("TCL") || upper.equals("C06") || upper.startsWith("C06")) {
                return upper.startsWith("TCL") ? rawModel : "TCL Smart TV " + rawModel;
            }
        }
        if (brand.equalsIgnoreCase("Philco") || upper.startsWith("PTV")) {
            return upper.startsWith("PHILCO") ? rawModel : "Philco Smart TV " + rawModel;
        }
        if (brand.equalsIgnoreCase("Britania") || brand.equalsIgnoreCase("Britânia")) {
            return "Britânia Smart TV " + rawModel;
        }
        if (brand.equalsIgnoreCase("Philips") || upper.contains("PUS") || upper.contains("PUG")) {
            return upper.startsWith("PHILIPS") ? rawModel : "Philips Smart TV " + rawModel;
        }
        if (brand.equalsIgnoreCase("Hisense")) {
            return upper.startsWith("HISENSE") ? rawModel : "Hisense Smart TV " + rawModel;
        }
        if (brand.equalsIgnoreCase("AOC")) {
            return upper.startsWith("AOC") ? rawModel : "AOC Smart TV " + rawModel;
        }
        if (brand.equalsIgnoreCase("Semp") || brand.equalsIgnoreCase("SEMP TCL")) {
            return upper.startsWith("SEMP") ? rawModel : "Semp TCL Smart TV " + rawModel;
        }
        if (brand.equalsIgnoreCase("Toshiba") || brand.equalsIgnoreCase("Aiwa") || brand.equalsIgnoreCase("JVC")) {
            return brand + " Smart TV " + rawModel;
        }

        // 2. Samsung (Celulares Galaxy A/S/M/Z/Note + Tablets Tab + SmartTV)
        if (brand.equalsIgnoreCase("Samsung") || upper.startsWith("SM-")) {
            String[][] samsungTable = {
                {"S938", "Samsung Galaxy S25 Ultra"}, {"S936", "Samsung Galaxy S25+"}, {"S931", "Samsung Galaxy S25"},
                {"S928", "Samsung Galaxy S24 Ultra"}, {"S926", "Samsung Galaxy S24+"}, {"S921", "Samsung Galaxy S24"},
                {"S721", "Samsung Galaxy S24 FE"}, {"S711", "Samsung Galaxy S23 FE"},
                {"S918", "Samsung Galaxy S23 Ultra"}, {"S916", "Samsung Galaxy S23+"}, {"S911", "Samsung Galaxy S23"},
                {"S908", "Samsung Galaxy S22 Ultra"}, {"S906", "Samsung Galaxy S22+"}, {"S901", "Samsung Galaxy S22"},
                {"G998", "Samsung Galaxy S21 Ultra"}, {"G996", "Samsung Galaxy S21+"}, {"G991", "Samsung Galaxy S21"}, {"G990", "Samsung Galaxy S21 FE"},
                {"G780", "Samsung Galaxy S20 FE"}, {"G781", "Samsung Galaxy S20 FE 5G"},
                {"A566", "Samsung Galaxy A56 5G"}, {"A556", "Samsung Galaxy A55 5G"}, {"A546", "Samsung Galaxy A54 5G"},
                {"A536", "Samsung Galaxy A53 5G"}, {"A528", "Samsung Galaxy A52s 5G"}, {"A525", "Samsung Galaxy A52"}, {"A515", "Samsung Galaxy A51"},
                {"A366", "Samsung Galaxy A36 5G"}, {"A356", "Samsung Galaxy A35 5G"}, {"A346", "Samsung Galaxy A34 5G"},
                {"A336", "Samsung Galaxy A33 5G"}, {"A325", "Samsung Galaxy A32"},
                {"A266", "Samsung Galaxy A26 5G"}, {"A256", "Samsung Galaxy A25 5G"}, {"A245", "Samsung Galaxy A24"},
                {"A236", "Samsung Galaxy A23 5G"}, {"A235", "Samsung Galaxy A23"}, {"A225", "Samsung Galaxy A22"},
                {"A166", "Samsung Galaxy A16 5G"}, {"A165", "Samsung Galaxy A16"},
                {"A156", "Samsung Galaxy A15 5G"}, {"A155", "Samsung Galaxy A15"},
                {"A146", "Samsung Galaxy A14 5G"}, {"A145", "Samsung Galaxy A14"},
                {"A137", "Samsung Galaxy A13"}, {"A135", "Samsung Galaxy A13"}, {"A125", "Samsung Galaxy A12"},
                {"A065", "Samsung Galaxy A06"}, {"A057", "Samsung Galaxy A05s"}, {"A055", "Samsung Galaxy A05"},
                {"A047", "Samsung Galaxy A04s"}, {"A045", "Samsung Galaxy A04"}, {"A042", "Samsung Galaxy A04e"},
                {"A035", "Samsung Galaxy A03"}, {"A032", "Samsung Galaxy A03 Core"},
                {"A736", "Samsung Galaxy A73 5G"}, {"A725", "Samsung Galaxy A72"}, {"A715", "Samsung Galaxy A71"},
                {"M556", "Samsung Galaxy M55 5G"}, {"M546", "Samsung Galaxy M54 5G"}, {"M536", "Samsung Galaxy M53 5G"},
                {"M356", "Samsung Galaxy M35 5G"}, {"M346", "Samsung Galaxy M34 5G"}, {"M236", "Samsung Galaxy M23 5G"},
                {"M156", "Samsung Galaxy M15 5G"}, {"M146", "Samsung Galaxy M14 5G"}, {"M135", "Samsung Galaxy M13"},
                {"F956", "Samsung Galaxy Z Fold6"}, {"F946", "Samsung Galaxy Z Fold5"}, {"F741", "Samsung Galaxy Z Flip6"}, {"F731", "Samsung Galaxy Z Flip5"},
                {"X210", "Samsung Galaxy Tab A9+"}, {"X216", "Samsung Galaxy Tab A9+ 5G"},
                {"X110", "Samsung Galaxy Tab A9"}, {"X200", "Samsung Galaxy Tab A8"}, {"T500", "Samsung Galaxy Tab A7"},
                {"X710", "Samsung Galaxy Tab S9"}, {"X810", "Samsung Galaxy Tab S9+"}, {"X910", "Samsung Galaxy Tab S9 Ultra"},
                {"X510", "Samsung Galaxy Tab S9 FE"}, {"P610", "Samsung Galaxy Tab S6 Lite"}, {"P613", "Samsung Galaxy Tab S6 Lite"}
            };
            String sam = matchCodePrefix(upper, samsungTable);
            if (sam != null) {
                return sam;
            }
            if (upper.contains("GALAXY")) {
                return upper.startsWith("SAMSUNG") ? rawModel : "Samsung " + rawModel;
            }
            return "Samsung " + rawModel;
        }

        // 3. Motorola (nomes comerciais + códigos XT)
        if (brand.equalsIgnoreCase("Motorola") || upper.contains("XT") || upper.contains("MOTO")) {
            String[][] motoTable = {
                {"XT2431", "Motorola Moto G85 5G"}, {"XT2347", "Motorola Moto G84 5G"}, {"XT2225", "Motorola Moto G82 5G"},
                {"XT2337", "Motorola Moto G73 5G"}, {"XT2417", "Motorola Moto G55 5G"}, {"XT2343", "Motorola Moto G54 5G"},
                {"XT2335", "Motorola Moto G53 5G"}, {"XT2221", "Motorola Moto G52"}, {"XT2419", "Motorola Moto G35 5G"},
                {"XT2363", "Motorola Moto G34 5G"}, {"XT2235", "Motorola Moto G32"}, {"XT2087", "Motorola Moto G30"},
                {"XT2423", "Motorola Moto G24"}, {"XT2333", "Motorola Moto G23"}, {"XT2231", "Motorola Moto G22"},
                {"XT2421", "Motorola Moto G14"}, {"XT2331", "Motorola Moto G13"}, {"XT2128", "Motorola Moto G20"},
                {"XT2125", "Motorola Moto G100"}, {"XT2403", "Motorola Edge 50 Ultra"}, {"XT2427", "Motorola Edge 50 Pro"},
                {"XT2407", "Motorola Edge 50 Fusion"}, {"XT2303", "Motorola Edge 40"}, {"XT2301", "Motorola Edge 40 Pro"},
                {"XT2203", "Motorola Edge 30"}, {"XT2451", "Motorola Razr 50 Ultra"}
            };
            String moto = matchCodePrefix(upper, motoTable);
            if (moto != null) {
                return moto;
            }
            String normalized = upper.replace("MOTO", "").replace("MOTOROLA", "")
                    .replace("(", "").replace(")", "").replace("-", "").replace(" ", "").replace("5G", "").trim();
            if (normalized.matches("G[0-9]{1,3}")) {
                return "Motorola Moto G" + normalized.substring(1) + (upper.contains("5G") ? " 5G" : "");
            }
            if (normalized.matches("E[0-9]{1,3}")) {
                return "Motorola Moto E" + normalized.substring(1) + (upper.contains("5G") ? " 5G" : "");
            }
            if (normalized.matches("ONE[0-9]{1,3}")) {
                return "Motorola Moto One " + normalized.substring(4) + (upper.contains("5G") ? " 5G" : "");
            }
            if (upper.contains("EDGE") || upper.contains("RAZR") || upper.contains("THINKPHONE")) {
                return upper.startsWith("MOTOROLA") ? rawModel : "Motorola " + rawModel;
            }
            return upper.startsWith("MOTOROLA") ? rawModel : "Motorola " + rawModel;
        }

        // 4. Xiaomi / Redmi / POCO (celulares + tablets)
        if (brand.equalsIgnoreCase("Xiaomi") || brand.equalsIgnoreCase("Redmi") || brand.equalsIgnoreCase("Poco")) {
            String[][] xiaomiTable = {
                {"24090RA", "Xiaomi Redmi Note 14 Pro"}, {"24117RN", "Xiaomi Redmi Note 14"},
                {"2312DRA", "Xiaomi Redmi Note 13 Pro"}, {"23129RA", "Xiaomi Redmi Note 13"}, {"23124RA", "Xiaomi Redmi Note 13 4G"},
                {"22101316", "Xiaomi Redmi Note 12 Pro"}, {"23021RAA", "Xiaomi Redmi Note 12"}, {"23028RA", "Xiaomi Redmi Note 12"},
                {"2201117", "Xiaomi Redmi Note 11"}, {"21091116", "Xiaomi Redmi Note 11 Pro"},
                {"2311DRK", "POCO X6 Pro"}, {"23122PC", "POCO X6"}, {"22111317", "POCO X5"}, {"22101320", "POCO X5 Pro"},
                {"23049PC", "POCO F5"}, {"24069PC", "POCO F6"}, {"M2101K6", "Xiaomi Redmi Note 10 Pro"},
                {"23076RN", "Xiaomi Redmi 12"}, {"2409BRN", "Xiaomi Redmi 14C"}, {"23106RN", "Xiaomi Redmi 13C"},
                {"23053RN", "Xiaomi Redmi 12C"}, {"23026RN", "Xiaomi Redmi A2"}, {"23129RN", "Xiaomi Redmi A3"},
                {"23073RP", "Xiaomi Pad 6"}, {"21051182", "Xiaomi Pad 5"}, {"22081283", "Redmi Pad"}
            };
            String xm = matchCodePrefix(upper, xiaomiTable);
            if (xm != null) {
                return xm;
            }
            if (upper.startsWith("REDMI") || upper.startsWith("POCO") || upper.startsWith("XIAOMI")) {
                return rawModel;
            }
            return brand + " " + rawModel;
        }

        // 5. LG (Celulares + Smart TVs)
        if (brand.equalsIgnoreCase("LG") || brand.equalsIgnoreCase("LGE")) {
            String[][] lgTable = {
                {"LM-K410", "LG K41S"}, {"LM-K510", "LG K51S"}, {"LM-K420", "LG K42"}, {"LM-K520", "LG K52"},
                {"LM-Q630", "LG K61"}, {"LM-K620", "LG K62"}, {"LM-K200", "LG K22"}, {"LM-G900", "LG Velvet"},
                {"OLED", "LG OLED Smart TV"}, {"QNED", "LG QNED Smart TV"}, {"NANO", "LG NanoCell Smart TV"}
            };
            String lg = matchCodePrefix(upper, lgTable);
            if (lg != null) {
                return lg;
            }
            return upper.startsWith("LG") ? rawModel : "LG " + rawModel;
        }

        // 6. Realme / OPPO / Asus / Google / Infinix / Tecno / Honor / Huawei / Nokia / OnePlus
        if (brand.equalsIgnoreCase("Realme") || upper.startsWith("RMX")) {
            return upper.startsWith("REALME") ? rawModel : "Realme " + rawModel;
        }
        if (brand.equalsIgnoreCase("OPPO") || upper.startsWith("CPH")) {
            return upper.startsWith("OPPO") ? rawModel : "OPPO " + rawModel;
        }
        if (brand.equalsIgnoreCase("Google") || upper.contains("PIXEL")) {
            return upper.startsWith("PIXEL") ? "Google " + rawModel : (upper.startsWith("GOOGLE") ? rawModel : "Google " + rawModel);
        }
        if (brand.equalsIgnoreCase("Asus") || upper.contains("ASUS") || upper.contains("ZENFONE") || upper.contains("ROG")) {
            return upper.startsWith("ASUS") ? rawModel : "Asus " + rawModel;
        }
        if (brand.equalsIgnoreCase("Infinix") || brand.equalsIgnoreCase("Tecno") || brand.equalsIgnoreCase("Honor")
                || brand.equalsIgnoreCase("Huawei") || brand.equalsIgnoreCase("Nokia") || brand.equalsIgnoreCase("OnePlus")
                || brand.equalsIgnoreCase("Vivo") || brand.equalsIgnoreCase("Sony") || brand.equalsIgnoreCase("Lenovo")) {
            return upper.startsWith(brand.toUpperCase(Locale.ROOT)) ? rawModel : brand + " " + rawModel;
        }

        // 7. Tablets genéricos
        if (upper.contains("TAB") || upper.contains("PAD") || upper.contains("TABLET") || upper.contains("IPAD")) {
            if (upper.contains("IPAD") || brand.equalsIgnoreCase("Apple")) {
                return rawModel;
            }
            return (brand.isEmpty() ? "Tablet " + rawModel : (upper.startsWith(brand.toUpperCase(Locale.ROOT)) ? rawModel : brand + " Tablet " + rawModel)).trim();
        }

        // 8. Fallback comercial limpo
        if (brand.isEmpty() && rawModel.isEmpty()) {
            return "Dispositivo Android";
        }
        if (rawModel.toUpperCase(Locale.ROOT).startsWith(brand.toUpperCase(Locale.ROOT))) {
            return rawModel;
        }
        return (brand + " " + rawModel).trim();
    }

    private static synchronized OkHttpClient getHttpClient() {
        if (httpClient == null) {
            TimeUnit timeUnit = TimeUnit.SECONDS;
            httpClient = new OkHttpClient.Builder()
                    .connectTimeout(12L, timeUnit)
                    .readTimeout(12L, timeUnit)
                    .writeTimeout(12L, timeUnit)
                    .cache(null)
                    .build();
        }
        return httpClient;
    }

    public static String getOSName(Context context) {
        try {
            String str = Build.MANUFACTURER;
            if (str != null && str.toUpperCase().contains("AMAZON")) {
                return "Fire OS";
            }
            String str2 = Build.MODEL;
            if (str2 != null) {
                String upperCase = str2.toUpperCase();
                if (upperCase.startsWith("AFT")) {
                    return "Fire OS";
                }
                if (upperCase.contains("TV") || upperCase.contains("BOX") || upperCase.contains("MIBOX") || upperCase.contains("MISTICK")) {
                    return "Android TV";
                }
            }
            if (context == null) {
                return "Android";
            }
            UiModeManager uiModeManager = (UiModeManager) context.getSystemService("uimode");
            if ((uiModeManager == null || uiModeManager.getCurrentModeType() != 4) && !context.getPackageManager().hasSystemFeature("android.software.leanback")) {
                return (context.getResources().getConfiguration().screenLayout & 15) >= 3 ? "Android (Tablet)" : "Android";
            }
            return "Android TV";
        } catch (Exception unused) {
            return "Android";
        }
    }

    private static boolean isNumeric(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        for (int i = 0; i < str.length(); i++) {
            if (!Character.isDigit(str.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean postJson(String str, String str2) {
        String str3 = this.host + str;
        String uaPrefix = BuildConfig.IS_TV ? "PlayMax-SmartTV/" : "PlayMax-Mobile/";
        String customUa = uaPrefix + this.appVersion + " (" + Build.MODEL + "; Android " + Build.VERSION.RELEASE + ")";
        int code = executePostJson(str3, str2, customUa);
        if (code >= 200 && code < 300) {
            return true;
        }
        if (code == 403) {
            // Fallback sem User-Agent customizado caso WAF/Cloudflare barre fora do Brasil/VPN
            int retryCode = executePostJson(str3, str2, null);
            return retryCode >= 200 && retryCode < 300;
        }
        return false;
    }

    private int executePostJson(String url, String payload, String userAgent) {
        try {
            Request.Builder rb = new Request.Builder()
                    .url(url)
                    .header(HttpHeaders.CONTENT_TYPE, "application/json")
                    .header("App-Key", this.appKey);
            if (userAgent != null && !userAgent.isEmpty()) {
                rb.header(HttpHeaders.USER_AGENT, userAgent);
            }
            Response responseExecute = getHttpClient().newCall(
                    rb.post(RequestBody.create(MediaType.parse("application/json; charset=utf-8"), payload)).build()
            ).execute();
            if (responseExecute != null) {
                try {
                    int iCode = responseExecute.code();
                    if (iCode < 200 || iCode >= 300) {
                        String errBody = responseExecute.body() != null ? responseExecute.body().string() : "";
                        if (errBody.length() > 200) {
                            errBody = errBody.substring(0, 200);
                        }
                        Log.w(TAG, "postJson HTTP " + iCode + " url=" + url + " body=" + errBody);
                    }
                    return iCode;
                } finally {
                    responseExecute.close();
                }
            }
        } catch (Throwable th) {
            Log.e(TAG, "postJson OkHttp error: ", th);
        }
        return -1;
    }

    /* JADX WARN: Code duplicated, block: B:16:0x0028  */
    /* JADX WARN: Code duplicated, block: B:7:0x000f  */
    /* JADX WARN: Code duplicated, block: B:9:0x0013  */
    /* JADX WARN: Code restructure failed: missing block: B:10:0x001b, code lost:
    
        if (r0.isEmpty() == false) goto L19;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public synchronized String getSessionId() {
        if (this.fallbackSessionId == null || this.fallbackSessionId.isEmpty()) {
            SharedPreferences prefs = this.context.getSharedPreferences("aptabase_prefs", 0);
            String saved = prefs.getString("stable_session_id", "");
            if (saved == null || saved.trim().isEmpty()) {
                saved = UUID.randomUUID().toString();
                prefs.edit().putString("stable_session_id", saved).apply();
            }
            this.fallbackSessionId = saved;
        }
        return this.fallbackSessionId;
    }

    private static synchronized boolean shouldSkipDuplicatePlay(String type, String key) {
        String normalized = type + "|" + (key == null ? "" : key.trim().toLowerCase(Locale.ROOT));
        long now = System.currentTimeMillis();
        if (normalized.equals(lastTrackedPlayKey) && (now - lastTrackedPlayTimeMs) < PLAY_DEBOUNCE_MS) {
            return true;
        }
        lastTrackedPlayKey = normalized;
        lastTrackedPlayTimeMs = now;
        return false;
    }

    /**
     * Identidade estável da instalação/dispositivo para o painel de telemetria.
     * Mantém o código/MAC já enviado e adiciona o contrato novo `install_id`.
     */
    private void putInstallId(JSONObject props) {
        String installId = !this.currentDeviceId.isEmpty() ? this.currentDeviceId : this.currentMac;
        if (installId == null || installId.trim().isEmpty()) {
            return;
        }
        try {
            props.put("install_id", installId.trim());
        } catch (JSONException ignored) {
            // Telemetria nunca deve quebrar o fluxo do app.
        }
    }

    private AptabaseClient(Context context, String str, String str2) {
        this.appVersion = BuildConfig.VERSION_NAME;
        this.appBuildNumber = BuildConfig.VERSION_CODE;
        this.context = context.getApplicationContext();
        this.appKey = str;
        this.host = str2.endsWith("/") ? str2.substring(0, str2.length() - 1) : str2;
        this.executor = Executors.newSingleThreadExecutor();
        this.fallbackSessionId = null;
        try {
            PackageInfo packageInfo = this.context.getPackageManager().getPackageInfo(this.context.getPackageName(), 0);
            String str3 = packageInfo.versionName;
            this.appVersion = str3 == null ? BuildConfig.VERSION_NAME : str3;
            this.appBuildNumber = packageInfo.versionCode;
        } catch (Exception e) {
        }
        refreshUserFromPreferences();
        setupCrashHandler();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:13:0x0025 A[Catch: Exception -> 0x007c, TryCatch #0 {Exception -> 0x007c, blocks: (B:3:0x0002, B:6:0x0007, B:8:0x0012, B:10:0x0018, B:12:0x0022, B:18:0x0044, B:20:0x0059, B:22:0x0063, B:24:0x006b, B:26:0x0075, B:13:0x0025, B:15:0x0034, B:17:0x003e), top: B:30:0x0002 }] */
    public void refreshUserFromPreferences() {
        String string;
        String username;
        try {
            Context context = this.context;
            if (context == null) {
                return;
            }
            UserProfile activeProfile = new ProfileManager(context).getActiveProfile();
            if (activeProfile == null || (username = activeProfile.getUsername()) == null) {
                string = context.getSharedPreferences("iptv_session", 0).getString("username", "");
                if (string != null && !string.trim().isEmpty()) {
                    this.currentUsername = string.trim();
                }
            } else {
                String strTrim = username.trim();
                if (strTrim.isEmpty()) {
                    string = context.getSharedPreferences("iptv_session", 0).getString("username", "");
                    if (string != null) {
                        this.currentUsername = string.trim();
                    }
                } else {
                    this.currentUsername = strTrim;
                }
            }
            SharedPreferences sharedPreferences = context.getSharedPreferences("iptv_session", 0);
            String string2 = sharedPreferences.getString("device_id", "");
            String string3 = sharedPreferences.getString("mac_address", "");
            if (string2 != null && !string2.trim().isEmpty()) {
                this.currentDeviceId = string2.trim();
            }
            if (string3 != null && !string3.trim().isEmpty()) {
                this.currentMac = string3.trim();
            }
        } catch (Exception e) {
        }
    }

    public static synchronized AptabaseClient init(Context context, String str, String str2) {
        if (instance == null) {
            instance = new AptabaseClient(context, str, str2);
        }
        return instance;
    }

    public static AptabaseClient getInstance() {
        return instance;
    }

    public static String formatMac(String str) {
        if (str == null || str.trim().isEmpty()) {
            return "";
        }
        String upperCase = str.replaceAll("[^a-zA-Z0-9]", "").toUpperCase(Locale.ROOT);
        if (upperCase.length() == 12) {
            StringBuilder sb = new StringBuilder();
            int i = 0;
            while (i < 12) {
                if (i > 0) {
                    sb.append(":");
                }
                int i2 = i + 2;
                sb.append(upperCase.substring(i, i2));
                i = i2;
            }
            return sb.toString();
        }
        return str.toUpperCase(Locale.ROOT);
    }

    public static void setUser(String str, String str2) {
        if (instance != null) {
            if (str != null && !str.trim().isEmpty()) {
                AptabaseClient aptabaseClient = instance;
                String strTrim = str.trim();
                aptabaseClient.currentUsername = strTrim;
                Context context = aptabaseClient.context;
                if (context != null) {
                    context.getSharedPreferences("iptv_session", 0).edit().putString("username", strTrim).apply();
                }
            }
            if (str2 != null && !str2.trim().isEmpty()) {
                instance.currentMac = formatMac(str2.trim());
            }
        }
    }

    public static String getCurrentUsername() {
        if (instance != null) {
            instance.refreshUserFromPreferences();
            return instance.currentUsername;
        }
        return "";
    }

    public static String getCurrentMac() {
        if (instance != null) {
            instance.refreshUserFromPreferences();
            return instance.currentMac;
        }
        return "";
    }

    private static volatile long lastCdnBlockTrackMs = 0L;

    public static void trackCdnProxyBlock(String requestUrl, String responseBody) {
        long now = System.currentTimeMillis();
        if (now - lastCdnBlockTrackMs < 60000L) {
            return;
        }
        lastCdnBlockTrackMs = now;
        String lower = responseBody != null ? responseBody.toLowerCase(Locale.ROOT) : "";
        String motivo;
        if (lower.contains("teste") || lower.contains("trial")) {
            motivo = "Teste Expirado / Bloqueado no Omni Gestor";
        } else if (lower.contains("expirad") || lower.contains("expired") || lower.contains("vencid")) {
            motivo = "Assinatura Expirada no Omni Gestor";
        } else if (lower.contains("não encontrado") || lower.contains("nao encontrado") || lower.contains("not found")) {
            motivo = "Usuário Não Encontrado no Omni Gestor";
        } else if (lower.contains("bloquea") || lower.contains("inativ") || lower.contains("disabled")) {
            motivo = "Cliente Bloqueado/Inativo no Omni Gestor";
        } else {
            motivo = "Bloqueado pelo CDN Proxy (403)";
        }
        java.util.HashMap<String, Object> props = new java.util.HashMap<>();
        props.put("Motivo", motivo);
        props.put("Status HTTP", 403);
        if (requestUrl != null) {
            try {
                android.net.Uri uri = android.net.Uri.parse(requestUrl);
                if (uri.getHost() != null) {
                    props.put("Servidor DNS", uri.getHost());
                }
                String user = uri.getQueryParameter("username");
                if (user != null && !user.trim().isEmpty()) {
                    props.put("Usuário", user.trim());
                }
            } catch (Throwable ignored) {
            }
        }
        track("Acesso Bloqueado pelo CDN Proxy", props);
    }

    public static void track(String str) {
        track(str, (Map<String, Object>) null);
    }

    public static void track(String str, Map<String, Object> map) {
        if (instance != null) {
            instance.sendEvent(str, map);
        }
    }

    public static void track(String str, JSONObject jSONObject) {
        if (jSONObject == null) {
            track(str, (Map<String, Object>) null);
            return;
        }
        HashMap map = new HashMap();
        Iterator<String> itKeys = jSONObject.keys();
        while (itKeys.hasNext()) {
            String next = itKeys.next();
            map.put(next, jSONObject.opt(next));
        }
        track(str, map);
    }

    public static void trackLivePlay(String str, String str2) {
        lastContentType = "Canal";
        if (str == null) {
            str = "Canal Ao Vivo";
        }
        lastPlayingChannel = str;
        lastContentTitle = lastPlayingChannel;
        lastSeriesName = "";
        HashMap map = new HashMap();
        map.put("Canal", lastPlayingChannel);
        map.put("Tipo", "Canal Ao Vivo");
        if (str2 != null) {
            map.put("Stream URL", str2);
        }
        track("Reproduzir Canal", map);
    }

    public static void trackChannelPlay(String str, String str2, String str3) {
        lastContentType = "Canal";
        if (str == null) {
            str = "Canal Ao Vivo";
        }
        lastPlayingChannel = str;
        lastContentTitle = lastPlayingChannel;
        lastSeriesName = "";
        HashMap map = new HashMap();
        map.put("Canal", lastPlayingChannel);
        if (str2 == null || str2.isEmpty()) {
            str2 = "Canais Ao Vivo";
        }
        if (shouldSkipDuplicatePlay("channel", lastPlayingChannel + "|" + str2)) {
            return;
        }
        map.put("Categoria", str2);
        map.put("Tipo", "Canal Ao Vivo");
        if (str3 != null) {
            map.put("Stream URL", str3);
        }
        track("Reproduzir Canal", map);
    }

    public static void onChannelBuffering(String str, boolean z) {
        if (z) {
            bufferStartTime = System.currentTimeMillis();
            if (str != null && !str.isEmpty()) {
                lastPlayingChannel = str;
                lastContentTitle = str;
                return;
            }
            return;
        }
        if (bufferStartTime > 0) {
            long jCurrentTimeMillis = (System.currentTimeMillis() - bufferStartTime) / 1000;
            if (jCurrentTimeMillis >= 6) {
                HashMap map = new HashMap();
                map.put("Canal", !lastPlayingChannel.isEmpty() ? lastPlayingChannel : "Canal Ao Vivo");
                map.put("Duração do Travamento (s)", Long.valueOf(jCurrentTimeMillis));
                track("Instabilidade no Canal", map);
                reportError("Instabilidade de rota / travamento de " + jCurrentTimeMillis + "s no canal: " + (lastPlayingChannel.isEmpty() ? "Canal Ao Vivo" : lastPlayingChannel), "Instabilidade no Canal", null, "alerta");
            }
        }
        bufferStartTime = 0L;
    }

    public static void trackVodPlay(String str, String str2, String str3) {
        String strTrim = (str == null || str.trim().isEmpty()) ? "Desconhecido" : str.trim();
        String strTrim2 = str2 != null ? str2.trim() : "";
        String strTrim3 = str3 != null ? str3.trim() : "";
        boolean z = false;
        boolean z2 = strTrim3.equalsIgnoreCase("filme") || strTrim3.equalsIgnoreCase("movie") || strTrim2.equalsIgnoreCase("filmes") || strTrim2.equalsIgnoreCase("filme");
        boolean z3 = strTrim3.equalsIgnoreCase("série") || strTrim3.equalsIgnoreCase("serie") || strTrim3.equalsIgnoreCase("séries") || strTrim3.equalsIgnoreCase("series") || strTrim2.equalsIgnoreCase("séries") || strTrim2.equalsIgnoreCase("series");
        if (z2) {
            strTrim3 = "";
        } else if (z3) {
            strTrim3 = strTrim;
            z = true;
        } else if (strTrim3.isEmpty() || strTrim3.equalsIgnoreCase("null")) {
            strTrim3 = "";
        } else {
            z = true;
        }
        if (shouldSkipDuplicatePlay(z ? "series" : "movie", strTrim + "|" + strTrim3)) {
            return;
        }
        HashMap map = new HashMap();
        if (z) {
            lastContentType = "Série";
            lastSeriesName = !strTrim3.isEmpty() ? strTrim3 : "Série";
            lastContentTitle = strTrim;
            if (!strTrim3.isEmpty() && !strTrim3.equalsIgnoreCase(strTrim)) {
                map.put("Série", strTrim3);
                map.put("Episódio", strTrim);
            } else {
                map.put("Série", strTrim);
            }
            map.put("Categoria", "Séries");
            map.put("Tipo", "Série");
            track("Reproduzir Série", map);
            return;
        }
        lastContentType = "Filme";
        lastSeriesName = "";
        lastContentTitle = strTrim;
        map.put("Título", strTrim);
        map.put("Categoria", "Filmes");
        map.put("Tipo", "Filme");
        track("Reproduzir Filme", map);
    }

    public static void trackMoviePlay(String str, String str2) {
        trackVodPlay(str, str2, null);
    }

    public static void trackSeriesPlay(String str, String str2, String str3) {
        trackVodPlay(str2, str3, str);
    }

    public static void trackPlayerError(String str, String str2) {
        String strTrim;
        String str3;
        if (str == null || str.trim().isEmpty()) {
            strTrim = !lastContentTitle.isEmpty() ? lastContentTitle : "Conteúdo Desconhecido";
        } else {
            strTrim = str.trim();
        }
        String strTrim2 = (str2 == null || str2.trim().isEmpty()) ? "Falha na reprodução do stream" : str2.trim();
        HashMap map = new HashMap();
        map.put("Conteúdo", strTrim);
        map.put("Tipo", lastContentType);
        map.put("Erro", strTrim2);
        track("Erro de Reprodução", map);
        String str4 = "Erro em " + lastContentType;
        if ("Série".equals(lastContentType)) {
            str3 = "Falha no episódio '" + strTrim + "' da série '" + (lastSeriesName.isEmpty() ? "Série" : lastSeriesName) + "': " + strTrim2;
        } else if ("Filme".equals(lastContentType)) {
            str3 = "Falha na reprodução do filme '" + strTrim + "': " + strTrim2;
        } else {
            str3 = "Falha na reprodução do canal '" + strTrim + "': " + strTrim2;
        }
        reportError(str3, str4, null, "erro");
    }

    public static void trackSpeedTest(boolean z, String str, String str2, double d, boolean z2, String str3) {
        HashMap map = new HashMap();
        map.put("Internet Status", z ? "OK" : "Falha");
        map.put("Ping", str2);
        map.put("Tipo Conexão", str);
        double d2 = d * 10.0d;
        double dRound = Math.round(d2);
        Double.isNaN(dRound);
        map.put("Velocidade (Mbps)", Double.valueOf(dRound / 10.0d));
        map.put("Servidor IPTV", z2 ? "OK" : "Falha");
        map.put("Diagnóstico", str3);
        track("Teste de Conexão", map);
        if (!z || !z2) {
            StringBuilder sbAppend = new StringBuilder().append("Falha no diagnóstico de rede: ");
            if (str3 == null) {
                str3 = "Instabilidade detectada";
            }
            StringBuilder sbAppend2 = sbAppend.append(str3).append(" (Velocidade: ");
            double dRound2 = Math.round(d2);
            Double.isNaN(dRound2);
            reportError(sbAppend2.append(dRound2 / 10.0d).append(" Mbps)").toString(), "Diagnóstico de Rede", null, "erro");
        }
    }

    public static void trackLoginError(String str, String str2, String str3) {
        HashMap map = new HashMap();
        map.put("Usuário Tentado", str != null ? str : "");
        map.put("MAC", formatMac(str2));
        map.put("Motivo", str3 != null ? str3 : "Credenciais inválidas");
        track("Falha no Login", map);
        StringBuilder sbAppend = new StringBuilder().append("Falha de autenticação para o usuário '");
        if (str == null) {
            str = "Desconhecido";
        }
        StringBuilder sbAppend2 = sbAppend.append(str).append("': ");
        if (str3 == null) {
            str3 = "Credenciais inválidas";
        }
        reportError(sbAppend2.append(str3).toString(), "Falha de Autenticação", null, "alerta");
    }

    public static void reportError(String str, String str2, String str3, String str4) {
        if (instance != null) {
            String resolvedStack = str3;
            if (resolvedStack == null || resolvedStack.trim().isEmpty()) {
                resolvedStack = captureCallerStackTrace();
            }
            instance.sendError(str, str2, resolvedStack, str4);
        }
    }

    private static String captureCallerStackTrace() {
        try {
            StackTraceElement[] elements = Thread.currentThread().getStackTrace();
            StringBuilder sb = new StringBuilder();
            String origin = null;
            for (StackTraceElement el : elements) {
                String cls = el.getClassName();
                if (cls == null || cls.startsWith("dalvik.system.") || cls.startsWith("java.lang.Thread") || cls.equals(AptabaseClient.class.getName())) {
                    continue;
                }
                if (origin == null) {
                    origin = el.getClassName() + "." + el.getMethodName() + "(" + el.getFileName() + ":" + el.getLineNumber() + ")";
                }
                sb.append("\tat ").append(el.toString()).append('\n');
            }
            if (origin != null) {
                return "Origem: " + origin + "\n" + sb.toString();
            }
            return sb.toString();
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static void reportException(String errorType, String contextMessage, Throwable throwable, String severity) {
        String msg = contextMessage != null ? contextMessage : "";
        if (throwable != null && throwable.getMessage() != null && !throwable.getMessage().isEmpty()) {
            msg = msg.isEmpty() ? throwable.getMessage() : msg + ": " + throwable.getMessage();
        }
        String stack = throwable != null ? Log.getStackTraceString(throwable) : "";
        reportError(msg, errorType, stack, severity != null ? severity : "erro");
    }

    private void sendEvent(final String str, final Map<String, Object> map) {
        this.executor.execute(new Runnable() { // from class: com.studio.gpcpro.telemetry.AptabaseClient.1
            @Override // java.lang.Runnable
            public void run() {
                boolean z;
                boolean z2;
                try {
                    AptabaseClient.this.refreshUserFromPreferences();
                    if (AptabaseClient.this.currentUsername.isEmpty()) {
                        return;
                    }
                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
                    simpleDateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
                    Object obj = simpleDateFormat.format(new Date());
                    try {
                        UiModeManager uiModeManager = (UiModeManager) AptabaseClient.this.context.getSystemService("uimode");
                        z2 = true;
                        if ((uiModeManager != null && uiModeManager.getCurrentModeType() == 4) || AptabaseClient.this.context.getPackageManager().hasSystemFeature("android.software.leanback")) {
                            z = false;
                        } else if ((AptabaseClient.this.context.getResources().getConfiguration().screenLayout & 15) >= 3) {
                            z = true;
                            z2 = false;
                        } else {
                            String upperCase = Build.MODEL != null ? Build.MODEL.toUpperCase() : "";
                            if (upperCase.startsWith("SM-T") || upperCase.startsWith("SM-X") || upperCase.startsWith("TB-") || upperCase.contains("PAD") || upperCase.contains("TAB")) {
                                z = true;
                                z2 = false;
                            } else {
                                z = false;
                                z2 = false;
                            }
                        }
                    } catch (Exception e) {
                        z = false;
                        z2 = false;
                    }
                    Object sessionId = AptabaseClient.this.getSessionId();
                    JSONObject jSONObject = new JSONObject();
                    jSONObject.put("timestamp", obj);
                    jSONObject.put("sessionId", sessionId);
                    jSONObject.put("eventName", str);
                    JSONObject jSONObject2 = new JSONObject();
                    jSONObject2.put("isDebug", false);
                    jSONObject2.put("osName", AptabaseClient.getOSName(AptabaseClient.this.context));
                    jSONObject2.put("osVersion", (Build.VERSION.RELEASE == null || Build.VERSION.RELEASE.isEmpty()) ? String.valueOf(Build.VERSION.SDK_INT) : Build.VERSION.RELEASE);
                    jSONObject2.put("locale", Locale.getDefault().toLanguageTag());
                    jSONObject2.put("appVersion", AptabaseClient.this.appVersion);
                    jSONObject2.put("appBuildNumber", String.valueOf(AptabaseClient.this.appBuildNumber));
                    jSONObject2.put("sdkVersion", "aptabase-kotlin@0.1.4");
                    jSONObject2.put("deviceModel", AptabaseClient.getDeviceName());
                    jSONObject2.put("packageName", AptabaseClient.this.context.getPackageName());
                    jSONObject.put("systemProps", jSONObject2);
                    JSONObject jSONObject3 = new JSONObject();
                    if (!AptabaseClient.this.currentUsername.isEmpty()) {
                        jSONObject3.put("Usuário", AptabaseClient.this.currentUsername);
                    }
                    if (!AptabaseClient.this.currentDeviceId.isEmpty()) {
                        jSONObject3.put("Código do Dispositivo", AptabaseClient.this.currentDeviceId);
                    } else if (!AptabaseClient.this.currentMac.isEmpty()) {
                        jSONObject3.put("Código do Dispositivo", AptabaseClient.this.currentMac);
                    }
                    AptabaseClient.this.putInstallId(jSONObject3);
                    jSONObject3.put("Tipo de Aparelho", z2 ? "Smart TV / TV Box" : z ? "Tablet" : "Celular");
                    jSONObject3.put("Dispositivo", (Build.MANUFACTURER + " " + Build.MODEL).trim());
                    jSONObject3.put("Modelo", Build.MODEL);
                    jSONObject3.put("Versão do Android", "Android " + (Build.VERSION.RELEASE != null ? Build.VERSION.RELEASE : String.valueOf(Build.VERSION.SDK_INT)) + " (API " + Build.VERSION.SDK_INT + ")");
                    String activeDnsServer = AptabaseClient.this.getActiveDnsServer();
                    if (!activeDnsServer.isEmpty()) {
                        jSONObject3.put("Servidor DNS", activeDnsServer);
                    }
                    jSONObject3.put("Pacote", AptabaseClient.this.context.getPackageName());
                    String networkType = AptabaseClient.this.getNetworkType();
                    if (!networkType.isEmpty()) {
                        jSONObject3.put("Conexão", networkType);
                    }
                    if (map != null) {
                        for (Map.Entry entry : map.entrySet()) {
                            if (entry.getKey() != null && entry.getValue() != null) {
                                jSONObject3.put((String) entry.getKey(), entry.getValue());
                            }
                        }
                    }
                    jSONObject.put("props", jSONObject3);
                    if (AptabaseClient.this.postJson("/api/v0/event", jSONObject.toString())) {
                        AptabaseClient.this.flushOfflineQueue();
                    } else {
                        AptabaseClient.this.saveOfflineItem("/api/v0/event", jSONObject.toString());
                    }
                } catch (Exception e2) {
                    Log.w(AptabaseClient.TAG, "Failed to send event: " + e2.getMessage());
                }
            }
        });
    }

    public static void trackProfileSelect(String str, String str2, String str3, int i) {
        setUser(str2, null);
        HashMap map = new HashMap();
        if (str == null) {
            str = "Perfil";
        }
        map.put("Perfil", str);
        if (str2 == null) {
            str2 = "";
        }
        map.put("Usuário", str2);
        if (str3 == null) {
            str3 = "";
        }
        map.put("Servidor", str3);
        map.put("Total de Perfis", Integer.valueOf(i));
        track("Troca de Perfil", map);
    }

    private void sendError(final String str, final String str2, final String str3, final String str4) {
        this.executor.execute(new Runnable() { // from class: com.studio.gpcpro.telemetry.AptabaseClient.2
            @Override // java.lang.Runnable
            public void run() {
                boolean z;
                String str5;
                Object obj = "Android";
                try {
                    AptabaseClient.this.refreshUserFromPreferences();
                    if (AptabaseClient.this.currentUsername.isEmpty() && ("Aplicativo Iniciado".equals(str) || "Abertura do Aplicativo".equals(str))) {
                        return;
                    }
                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
                    simpleDateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
                    Object obj2 = simpleDateFormat.format(new Date());
                    boolean z2 = false;
                    try {
                        UiModeManager uiModeManager = (UiModeManager) AptabaseClient.this.context.getSystemService("uimode");
                        z = true;
                        if ((uiModeManager != null && uiModeManager.getCurrentModeType() == 4) || AptabaseClient.this.context.getPackageManager().hasSystemFeature("android.software.leanback")) {
                            z2 = true;
                            z = false;
                        } else if ((AptabaseClient.this.context.getResources().getConfiguration().screenLayout & 15) < 3) {
                            String upperCase = Build.MODEL != null ? Build.MODEL.toUpperCase() : "";
                            if (!upperCase.startsWith("SM-T") && !upperCase.startsWith("SM-X") && !upperCase.startsWith("TB-") && !upperCase.contains("PAD") && !upperCase.contains("TAB")) {
                                z = false;
                            }
                        }
                    } catch (Exception e) {
                        z = false;
                    }
                    Object sessionId = AptabaseClient.this.getSessionId();
                    JSONObject jSONObject = new JSONObject();
                    jSONObject.put("timestamp", obj2);
                    jSONObject.put("sessionId", sessionId);
                    jSONObject.put("platform", "Android");
                    if (z2) {
                        obj = "Android TV";
                    } else if (z) {
                        obj = "Android (Tablet)";
                    }
                    jSONObject.put("osName", obj);
                    jSONObject.put("osVersion", (Build.VERSION.RELEASE == null || Build.VERSION.RELEASE.isEmpty()) ? String.valueOf(Build.VERSION.SDK_INT) : Build.VERSION.RELEASE);
                    jSONObject.put("locale", Locale.getDefault().toLanguageTag());
                    jSONObject.put("appVersion", AptabaseClient.this.appVersion);
                    jSONObject.put("appBuildNumber", String.valueOf(AptabaseClient.this.appBuildNumber));
                    jSONObject.put("sdkVersion", "aptabase-kotlin@0.1.4");
                    jSONObject.put("errorMessage", str != null ? str : "Erro desconhecido");
                    jSONObject.put("errorType", str2 != null ? str2 : "Erro");
                    jSONObject.put("severity", str4 != null ? str4 : "erro");
                    jSONObject.put("kind", "tratado");
                    jSONObject.put("stackTrace", str3 != null ? str3 : "");
                    JSONObject jSONObject2 = new JSONObject();
                    if (!AptabaseClient.this.currentUsername.isEmpty()) {
                        jSONObject2.put("Usuário", AptabaseClient.this.currentUsername);
                    }
                    if (!AptabaseClient.this.currentDeviceId.isEmpty()) {
                        jSONObject2.put("Código do Dispositivo", AptabaseClient.this.currentDeviceId);
                    } else if (!AptabaseClient.this.currentMac.isEmpty()) {
                        jSONObject2.put("Código do Dispositivo", AptabaseClient.this.currentMac);
                    }
                    AptabaseClient.this.putInstallId(jSONObject2);
                    if (z2) {
                        str5 = "Smart TV / TV Box";
                    } else {
                        str5 = z ? "Tablet" : "Celular";
                    }
                    jSONObject2.put("Tipo de Aparelho", str5);
                    jSONObject2.put("Nome Comercial", AptabaseClient.getDeviceName());
                    jSONObject2.put("Dispositivo", (Build.MANUFACTURER + " " + Build.MODEL).trim());
                    jSONObject2.put("Modelo", Build.MODEL);
                    jSONObject2.put("Android", (Build.VERSION.RELEASE != null ? Build.VERSION.RELEASE : "?") + " (SDK " + Build.VERSION.SDK_INT + ")");
                    jSONObject2.put("Versão App", AptabaseClient.this.appVersion + " (" + AptabaseClient.this.appBuildNumber + ")");
                    if (str3 != null && str3.startsWith("Origem: ")) {
                        int nl = str3.indexOf('\n');
                        jSONObject2.put("Origem", nl > 8 ? str3.substring(8, nl) : str3.substring(8));
                    }
                    jSONObject2.put("Conexão", AptabaseClient.this.getNetworkType());
                    String activeDnsServer = AptabaseClient.this.getActiveDnsServer();
                    if (!activeDnsServer.isEmpty()) {
                        jSONObject2.put("Servidor DNS", activeDnsServer);
                    }
                    jSONObject.put("metadata", jSONObject2);
                    if (AptabaseClient.this.postJson("/api/v0/error", jSONObject.toString())) {
                        AptabaseClient.this.flushOfflineQueue();
                    } else {
                        AptabaseClient.this.saveOfflineItem("/api/v0/error", jSONObject.toString());
                    }
                } catch (Exception e2) {
                    Log.w(AptabaseClient.TAG, "Failed to send error event: " + e2.getMessage());
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void saveOfflineItem(String str, String str2) {
        try {
            SharedPreferences sharedPreferences = this.context.getSharedPreferences("aptabase_offline", 0);
            JSONArray jSONArray = new JSONArray(sharedPreferences.getString("queue", HttpUrl.PATH_SEGMENT_ENCODE_SET_URI));
            if (jSONArray.length() > 50) {
                jSONArray.remove(0);
            }
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("endpoint", str);
            jSONObject.put("body", str2);
            jSONArray.put(jSONObject);
            sharedPreferences.edit().putString("queue", jSONArray.toString()).apply();
            Log.d(TAG, "Queued offline event for endpoint: " + str);
        } catch (Exception e) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void flushOfflineQueue() {
        try {
            SharedPreferences sharedPreferences = this.context.getSharedPreferences("aptabase_offline", 0);
            JSONArray jSONArray = new JSONArray(sharedPreferences.getString("queue", HttpUrl.PATH_SEGMENT_ENCODE_SET_URI));
            if (jSONArray.length() == 0) {
                return;
            }
            JSONArray jSONArray2 = new JSONArray();
            for (int i = 0; i < jSONArray.length(); i++) {
                JSONObject jSONObject = jSONArray.getJSONObject(i);
                String strOptString = jSONObject.optString("endpoint", "/api/v0/event");
                String strOptString2 = jSONObject.optString("body", "");
                if (strOptString2.isEmpty() || !postJson(strOptString, strOptString2)) {
                }
            }
            sharedPreferences.edit().putString("queue", jSONArray2.toString()).apply();
        } catch (Exception e) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String getActiveDnsServer() {
        try {
            String string = this.context.getSharedPreferences("iptv_session", 0).getString("server_url", "");
            if (string != null && !string.trim().isEmpty()) {
                return string.trim().replace("http://", "").replace("https://", "").replaceAll("/.*", "");
            }
        } catch (Exception e) {
        }
        return "";
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String getNetworkType() {
        NetworkInfo activeNetworkInfo;
        try {
            ConnectivityManager connectivityManager = (ConnectivityManager) this.context.getSystemService("connectivity");
            if (connectivityManager != null && (activeNetworkInfo = connectivityManager.getActiveNetworkInfo()) != null && activeNetworkInfo.isConnected()) {
                if (activeNetworkInfo.getType() == 1) {
                    return "Wi-Fi";
                }
                if (activeNetworkInfo.getType() == 9) {
                    return "Ethernet (Cabo)";
                }
                if (activeNetworkInfo.getType() == 0) {
                    return "Rede Móvel (4G/5G)";
                }
                return "Desconhecido";
            }
            return "Desconhecido";
        } catch (Exception e) {
            return "Desconhecido";
        }
    }

    private void setupCrashHandler() {
        final Thread.UncaughtExceptionHandler defaultUncaughtExceptionHandler = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() { // from class: com.studio.gpcpro.telemetry.AptabaseClient.3
            /* JADX WARN: Code restructure failed: missing block: B:11:0x006c, code lost:
            
                if (r2 != null) goto L37;
             */
            /* JADX WARN: Code restructure failed: missing block: B:36:0x00b5, code lost:
            
                if (r2 != null) goto L37;
             */
            /* JADX WARN: Code restructure failed: missing block: B:37:0x00b7, code lost:
            
                if (r9 == null) goto L41;
             */
            /* JADX WARN: Code restructure failed: missing block: B:39:0x00c7, code lost:
            
                if (r9.getClass().getName().contains("HttpException") == false) goto L41;
             */
            /* JADX WARN: Code restructure failed: missing block: B:40:0x00c9, code lost:
            
                return;
             */
            /* JADX WARN: Code restructure failed: missing block: B:41:0x00ca, code lost:
            
                r0 = r9.getMessage();
             */
            /* JADX WARN: Code restructure failed: missing block: B:42:0x00ce, code lost:
            
                if (r0 == null) goto L52;
             */
            /* JADX WARN: Code restructure failed: missing block: B:44:0x00d6, code lost:
            
                if (r0.contains("HttpException") == false) goto L46;
             */
            /* JADX WARN: Code restructure failed: missing block: B:45:0x00d8, code lost:
            
                return;
             */
            /* JADX WARN: Code restructure failed: missing block: B:47:0x00df, code lost:
            
                if (r0.contains("404") == false) goto L49;
             */
            /* JADX WARN: Code restructure failed: missing block: B:48:0x00e1, code lost:
            
                return;
             */
            /* JADX WARN: Code restructure failed: missing block: B:50:0x00e8, code lost:
            
                if (r0.contains("409") == false) goto L52;
             */
            /* JADX WARN: Code restructure failed: missing block: B:51:0x00ea, code lost:
            
                return;
             */
            /* JADX WARN: Code restructure failed: missing block: B:52:0x00eb, code lost:
            
                r2.uncaughtException(r8, r9);
             */
            /* JADX WARN: Code restructure failed: missing block: B:53:0x00f1, code lost:
            
                java.lang.System.exit(1);
             */
            /* JADX WARN: Code restructure failed: missing block: B:54:0x00f5, code lost:
            
                return;
             */
            /* JADX WARN: Code restructure failed: missing block: B:57:?, code lost:
            
                return;
             */
            @Override // java.lang.Thread.UncaughtExceptionHandler
            /*
                Code decompiled incorrectly, please refer to instructions dump.
                To view partially-correct add '--show-bad-code' argument
            */
            public void uncaughtException(Thread thread, Throwable th) {
                try {
                    java.io.StringWriter sw = new java.io.StringWriter();
                    th.printStackTrace(new java.io.PrintWriter(sw));
                    String msg = (th.getMessage() == null || th.getMessage().isEmpty()) ? th.getClass().getSimpleName() : th.getMessage();
                    AptabaseClient.this.sendErrorSync("Crash no aplicativo: " + msg, "Crash Fatal (" + th.getClass().getSimpleName() + ")", sw.toString(), "fatal");
                } catch (Exception ignored) {
                }
                if (th != null && th.getClass().getName().contains("HttpException")) {
                    return;
                }
                String message = th != null ? th.getMessage() : null;
                if (message != null && (message.contains("HttpException") || message.contains("404") || message.contains("409"))) {
                    return;
                }
                if (defaultUncaughtExceptionHandler != null) {
                    defaultUncaughtExceptionHandler.uncaughtException(thread, th);
                } else {
                    System.exit(1);
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendErrorSync(String str, String str2, String str3, String str4) {
        boolean z;
        String str5;
        String str6;
        String str7 = "Android";
        try {
            StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder().permitAll().build());
        } catch (Exception e) {
        }
        try {
            refreshUserFromPreferences();
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
            simpleDateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
            String str8 = simpleDateFormat.format(new Date());
            boolean z2 = false;
            try {
                UiModeManager uiModeManager = (UiModeManager) this.context.getSystemService("uimode");
                z = true;
                if ((uiModeManager != null && uiModeManager.getCurrentModeType() == 4) || this.context.getPackageManager().hasSystemFeature("android.software.leanback")) {
                    z2 = true;
                    z = false;
                } else if ((this.context.getResources().getConfiguration().screenLayout & 15) < 3) {
                    String upperCase = Build.MODEL != null ? Build.MODEL.toUpperCase() : "";
                    if (!upperCase.startsWith("SM-T") && !upperCase.startsWith("SM-X") && !upperCase.startsWith("TB-") && !upperCase.contains("PAD") && !upperCase.contains("TAB")) {
                        z = false;
                    }
                }
            } catch (Exception e2) {
                z = false;
            }
            if (this.currentUsername.isEmpty()) {
                str5 = !this.currentMac.isEmpty() ? this.currentMac : getSessionId();
            } else {
                str5 = this.currentUsername;
            }
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("timestamp", str8);
            jSONObject.put("sessionId", str5);
            jSONObject.put("platform", "Android");
            if (z2) {
                str7 = "Android TV";
            } else if (z) {
                str7 = "Android (Tablet)";
            }
            jSONObject.put("osName", str7);
            jSONObject.put("osVersion", (Build.VERSION.RELEASE == null || Build.VERSION.RELEASE.isEmpty()) ? String.valueOf(Build.VERSION.SDK_INT) : Build.VERSION.RELEASE);
            jSONObject.put("locale", Locale.getDefault().toLanguageTag());
            jSONObject.put("appVersion", this.appVersion);
            jSONObject.put("appBuildNumber", String.valueOf(this.appBuildNumber));
            jSONObject.put("sdkVersion", "aptabase-kotlin@0.1.4");
            if (str == null) {
                str = "Crash fatal";
            }
            jSONObject.put("errorMessage", str);
            if (str2 == null) {
                str2 = "Crash Fatal";
            }
            jSONObject.put("errorType", str2);
            if (str4 == null) {
                str4 = "fatal";
            }
            jSONObject.put("severity", str4);
            jSONObject.put("kind", "nao_tratado");
            if (str3 == null) {
                str3 = "";
            }
            jSONObject.put("stackTrace", str3);
            JSONObject jSONObject2 = new JSONObject();
            if (!this.currentUsername.isEmpty()) {
                jSONObject2.put("Usuário", this.currentUsername);
            }
            if (!this.currentDeviceId.isEmpty()) {
                jSONObject2.put("Código do Dispositivo", this.currentDeviceId);
            } else if (!this.currentMac.isEmpty()) {
                jSONObject2.put("Código do Dispositivo", this.currentMac);
            }
            putInstallId(jSONObject2);
            if (z2) {
                str6 = "Smart TV / TV Box";
            } else {
                str6 = z ? "Tablet" : "Celular";
            }
            jSONObject2.put("Tipo de Aparelho", str6);
            jSONObject2.put("Dispositivo", getDeviceName());
            jSONObject2.put("Fabricante", capitalize(Build.MANUFACTURER));
            jSONObject2.put("Modelo", Build.MODEL);
            jSONObject2.put("Conexão", getNetworkType());
            String activeDnsServer = getActiveDnsServer();
            if (!activeDnsServer.isEmpty()) {
                jSONObject2.put("Servidor DNS", activeDnsServer);
            }
            jSONObject2.put("Pacote", this.context.getPackageName());
            jSONObject.put("metadata", jSONObject2);
            jSONObject.put("packageName", this.context.getPackageName());
            postJson("/api/v0/error", jSONObject.toString());
        } catch (Exception e3) {
        }
    }

    private String getMacAddress() {
        try {
            for (NetworkInterface networkInterface : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (networkInterface.getName().equalsIgnoreCase("wlan0") || networkInterface.getName().equalsIgnoreCase("eth0")) {
                    byte[] hardwareAddress = networkInterface.getHardwareAddress();
                    if (hardwareAddress == null) {
                        return "";
                    }
                    StringBuilder sb = new StringBuilder();
                    for (byte b : hardwareAddress) {
                        sb.append(String.format("%02X:", Byte.valueOf(b)));
                    }
                    if (sb.length() > 0) {
                        sb.deleteCharAt(sb.length() - 1);
                    }
                    return sb.toString();
                }
            }
        } catch (Exception e) {
        }
        return "";
    }
}

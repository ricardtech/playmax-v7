package com.studio.gpcpro.iptv.epg;

import com.bumptech.glide.load.Key;
import com.studio.gpcpro.iptv.model.EpgProgram;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes3.dex */
public final class EpgXmltvFallback {
    private static String attr(String str, String str2) {
        try {
            Matcher matcher = Pattern.compile(str2 + "\\s*=\\s*[\\\"']([^\\\"']+)[\\\"']", 2).matcher(str);
            return matcher.find() ? matcher.group(1) : "";
        } catch (Throwable unused) {
            return "";
        }
    }

    private static String buildXmlUrl(String str, String str2, String str3) {
        return trimSlash(str) + "/xmltv.php?username=" + enc(str2) + "&password=" + enc(str3);
    }

    private static String enc(String str) {
        try {
            return URLEncoder.encode(str, Key.STRING_CHARSET_NAME);
        } catch (Exception unused) {
            return str;
        }
    }

    /*  JADX ERROR: JadxRuntimeException in pass: BlockSplitter
        jadx.core.utils.exceptions.JadxRuntimeException: Unexpected missing predecessor for block: B:4:0x0006
        	at jadx.core.dex.visitors.blocks.BlockSplitter.addTempConnectionsForExcHandlers(BlockSplitter.java:280)
        	at jadx.core.dex.visitors.blocks.BlockSplitter.visit(BlockSplitter.java:79)
        */
    public static java.util.List fetch(android.content.Context context, int i, String str, int i2) {
        ArrayList arrayList = new ArrayList();
        try {
            com.studio.gpcpro.iptv.data.SessionManager sessionManager = new com.studio.gpcpro.iptv.data.SessionManager(context);
            String serverUrl = sessionManager.getServerUrl();
            String username = sessionManager.getUsername();
            String password = sessionManager.getPassword();
            if (isBlank(serverUrl) || isBlank(username) || isBlank(password)) {
                return arrayList;
            }
            String body = readUrl(buildXmlUrl(serverUrl, username, password));
            if (isBlank(body)) {
                return arrayList;
            }
            String channelId = findChannelId(body, str);
            if (isBlank(channelId)) {
                return arrayList;
            }
            return parsePrograms(body, channelId, i2);
        } catch (Throwable unused) {
            return arrayList;
        }
    }

    private static String findChannelId(String str, String str2) {
        try {
            String strNorm = norm(str2);
            if (isBlank(strNorm)) {
                return "";
            }
            Matcher matcher = Pattern.compile("<channel\\s+([^>]*)>(.*?)</channel>", 34).matcher(str);
            while (matcher.find()) {
                String strGroup = matcher.group(1);
                String strGroup2 = matcher.group(2);
                String strAttr = attr(strGroup, "id");
                String strNorm2 = norm(tagText(strGroup2, "display-name"));
                if (!isBlank(strAttr) && (strNorm2.equals(strNorm) || strNorm2.contains(strNorm) || strNorm.contains(strNorm2))) {
                    return strAttr;
                }
            }
            return "";
        } catch (Throwable unused) {
            return "";
        }
    }

    private static String formatSec(long j) {
        try {
            return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date(j * 1000));
        } catch (Throwable unused) {
            return "";
        }
    }

    private static boolean isBlank(String str) {
        return str == null || str.trim().length() == 0;
    }

    private static String norm(String str) {
        return isBlank(str) ? "" : Normalizer.normalize(str.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{Mn}+", "").replaceAll("\\b(hd|fhd|uhd|4k|sd|hevc|h265|uhd4k)\\b", " ").replaceAll("[^a-z0-9]+", " ").replaceAll("\\s+", " ").trim();
    }

    private static List parsePrograms(String str, String str2, int i) {
        ArrayList arrayList = new ArrayList();
        try {
            long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
            Matcher matcher = Pattern.compile("<programme\\s+([^>]*)>(.*?)</programme>", 34).matcher(str);
            while (arrayList.size() < i && matcher.find()) {
                String strGroup = matcher.group(1);
                String strGroup2 = matcher.group(2);
                if (str2.equals(attr(strGroup, "channel"))) {
                    String strAttr = attr(strGroup, "start");
                    String strAttr2 = attr(strGroup, "stop");
                    long xmlSec = parseXmlSec(strAttr);
                    long xmlSec2 = parseXmlSec(strAttr2);
                    if (xmlSec > 0 && (xmlSec > jCurrentTimeMillis || xmlSec2 == 0 || xmlSec2 >= jCurrentTimeMillis)) {
                        String strTagText = tagText(strGroup2, "title");
                        String strTagText2 = tagText(strGroup2, "desc");
                        arrayList.add(new EpgProgram(str2 + "_" + xmlSec, null, strTagText, null, formatSec(xmlSec), xmlSec2 > 0 ? formatSec(xmlSec2) : "", strTagText2, str2, Long.valueOf(xmlSec), Long.valueOf(xmlSec2), null, null));
                    }
                }
            }
        } catch (Throwable unused) {
        }
        return arrayList;
    }

    private static long parseXmlSec(String str) {
        if (isBlank(str)) {
            return 0L;
        }
        String strTrim = str.trim();
        try {
            Date date = new SimpleDateFormat("yyyyMMddHHmmss Z", Locale.US).parse(strTrim);
            if (date != null) {
                return date.getTime() / 1000;
            }
        } catch (Throwable unused) {
        }
        try {
            if (strTrim.length() > 14) {
                strTrim = strTrim.substring(0, 14);
            }
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMMddHHmmss", Locale.US);
            simpleDateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date date2 = simpleDateFormat.parse(strTrim);
            if (date2 != null) {
                return date2.getTime() / 1000;
            }
            return 0L;
        } catch (Throwable unused2) {
            return 0L;
        }
    }

    private static String readAll(InputStream inputStream) throws IOException {
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, Key.STRING_CHARSET_NAME));
        StringBuilder sb = new StringBuilder();
        while (true) {
            String line = bufferedReader.readLine();
            if (line == null) {
                bufferedReader.close();
                return sb.toString();
            }
            sb.append(line);
            sb.append("\n");
        }
    }

    private static String readUrl(String str) {
        try {
            HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(str).openConnection();
            httpURLConnection.setConnectTimeout(10000);
            httpURLConnection.setReadTimeout(15000);
            httpURLConnection.setRequestMethod("GET");
            InputStream inputStream = httpURLConnection.getInputStream();
            String all = readAll(inputStream);
            inputStream.close();
            httpURLConnection.disconnect();
            return all;
        } catch (Throwable unused) {
            return "";
        }
    }

    private static String stripXmlText(String str) {
        return str != null ? str.replaceAll("<[^>]+>", " ").replace("&amp;", "&").replace("&quot;", "\"").replace("&#039;", "'").replace("&lt;", "<").replace("&gt;", ">").trim() : "";
    }

    private static String tagText(String str, String str2) {
        try {
            Matcher matcher = Pattern.compile("<" + str2 + "[^>]*>(.*?)</" + str2 + ">", 34).matcher(str);
            return matcher.find() ? stripXmlText(matcher.group(1)) : "";
        } catch (Throwable unused) {
            return "";
        }
    }

    private static String trimSlash(String str) {
        int length;
        if (isBlank(str)) {
            return "";
        }
        String strTrim = str.trim();
        while (strTrim.endsWith("/") && (length = strTrim.length()) > 1) {
            strTrim = strTrim.substring(0, length - 1);
        }
        return strTrim;
    }
}

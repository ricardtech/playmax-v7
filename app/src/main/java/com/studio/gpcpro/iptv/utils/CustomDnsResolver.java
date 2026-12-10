package com.studio.gpcpro.iptv.utils;

import android.content.Context;
import android.util.Log;
import androidx.media3.exoplayer.DefaultLoadControl;
import androidx.media3.extractor.ts.PsExtractor;
import com.bumptech.glide.load.Key;
import com.google.common.net.HttpHeaders;
import com.studio.gpcpro.WebPlayerApplication;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.HttpURLConnection;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import okhttp3.OkHttpClient;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes3.dex */
public class CustomDnsResolver {
    private static final String[] DNS_SERVERS = {"1.1.1.1", "8.8.8.8", "208.67.222.222", null};
    private static final Map IP_CACHE = new ConcurrentHashMap();
    private static final Map IPV6_CACHE = new ConcurrentHashMap();
    private static volatile long lastIpv6CheckMs = 0L;
    private static volatile boolean cachedHasGlobalIpv6 = false;
    public static volatile String lastResolvedHost = null;

    public static OkHttpClient.Builder applyDnsToOkHttp(OkHttpClient.Builder builder) {
        return builder == null ? builder : builder.dns(new CustomOkHttpDns(WebPlayerApplication.appContext));
    }

    private static byte[] buildDnsQueryPacket(String str) throws Exception {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        DataOutputStream dataOutputStream = new DataOutputStream(byteArrayOutputStream);
        dataOutputStream.writeShort(6699);
        dataOutputStream.writeShort(256);
        int i = 1;
        dataOutputStream.writeShort(1);
        dataOutputStream.writeShort(0);
        dataOutputStream.writeShort(0);
        dataOutputStream.writeShort(0);
        String[] strArrSplit = str.split("\\.");
        int length = strArrSplit.length;
        int i2 = 0;
        while (i2 < length) {
            byte[] bytes = strArrSplit[i2].getBytes(Key.STRING_CHARSET_NAME);
            dataOutputStream.writeByte(bytes.length);
            dataOutputStream.write(bytes);
            i2++;
            i = 1;
        }
        dataOutputStream.writeByte(0);
        dataOutputStream.writeShort(i);
        dataOutputStream.writeShort(i);
        return byteArrayOutputStream.toByteArray();
    }

    private static String fetchDoH(String str, boolean z) {
        return fetchDoH(str, z, 1);
    }

    private static String fetchDoH(String str, boolean z, int expectedType) {
        String strOptString;
        try {
            HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(str).openConnection();
            httpURLConnection.setConnectTimeout(DefaultLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_MS);
            httpURLConnection.setReadTimeout(DefaultLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_MS);
            httpURLConnection.setRequestMethod("GET");
            if (z) {
                httpURLConnection.setRequestProperty(HttpHeaders.ACCEPT, "application/dns-json");
            }
            if (httpURLConnection.getResponseCode() == 200) {
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream()));
                StringBuilder sb = new StringBuilder();
                while (true) {
                    String line = bufferedReader.readLine();
                    if (line == null) {
                        break;
                    }
                    sb.append(line);
                }
                bufferedReader.close();
                JSONObject jSONObject = new JSONObject(sb.toString());
                if (jSONObject.has("Answer")) {
                    JSONArray jSONArray = jSONObject.getJSONArray("Answer");
                    int length = jSONArray.length();
                    for (int i = 0; i < length; i++) {
                        JSONObject jSONObject2 = jSONArray.getJSONObject(i);
                        if (jSONObject2.optInt("type") == expectedType && (strOptString = jSONObject2.optString("data")) != null && !strOptString.isEmpty()) {
                            httpURLConnection.disconnect();
                            return strOptString;
                        }
                    }
                }
            }
            httpURLConnection.disconnect();
            return null;
        } catch (Throwable unused) {
            return null;
        }
    }

    private static String fetchDoHWire(String str, String str2) {
        try {
            byte[] bArrBuildDnsQueryPacket = buildDnsQueryPacket(str2);
            HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(str).openConnection();
            httpURLConnection.setConnectTimeout(DefaultLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_MS);
            httpURLConnection.setReadTimeout(DefaultLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_MS);
            httpURLConnection.setRequestMethod("POST");
            httpURLConnection.setDoOutput(true);
            httpURLConnection.setRequestProperty(HttpHeaders.CONTENT_TYPE, "application/dns-message");
            httpURLConnection.setRequestProperty(HttpHeaders.ACCEPT, "application/dns-message");
            OutputStream outputStream = httpURLConnection.getOutputStream();
            outputStream.write(bArrBuildDnsQueryPacket);
            outputStream.close();
            if (httpURLConnection.getResponseCode() == 200) {
                InputStream inputStream = httpURLConnection.getInputStream();
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                byte[] bArr = new byte[1024];
                while (true) {
                    int i = inputStream.read(bArr);
                    if (i == -1) {
                        break;
                    }
                    byteArrayOutputStream.write(bArr, 0, i);
                }
                inputStream.close();
                byte[] byteArray = byteArrayOutputStream.toByteArray();
                String dnsResponse = parseDnsResponse(byteArray, byteArray.length);
                if (dnsResponse != null && !dnsResponse.isEmpty() && !dnsResponse.equals("0.0.0.0")) {
                    httpURLConnection.disconnect();
                    return dnsResponse;
                }
            }
            httpURLConnection.disconnect();
            return null;
        } catch (Throwable unused) {
            return null;
        }
    }

    public static int getSelectedDnsIndex(Context context) {
        if (context == null && (context = WebPlayerApplication.appContext) == null) {
            return 0;
        }
        try {
            int i = context.getSharedPreferences("iptv_dns_prefs", 0).getInt("selected_dns_index", 0);
            if (i < 0) {
                i = context.getSharedPreferences("iptv_session", 0).getInt("selected_dns_index", 0);
            }
            if (i < 0 || i >= 4) {
                return 0;
            }
            return i;
        } catch (Throwable unused) {
        }
        return 0;
    }

    public static String getSelectedDnsServer(Context context) {
        if (context == null && (context = WebPlayerApplication.appContext) == null) {
            return null;
        }
        try {
            int i = context.getSharedPreferences("iptv_dns_prefs", 0).getInt("selected_dns_index", 0);
            if (i < 0) {
                i = context.getSharedPreferences("iptv_session", 0).getInt("selected_dns_index", 0);
            }
            return (i < 0 || i >= 4) ? "1.1.1.1" : DNS_SERVERS[i];
        } catch (Throwable unused) {
            return "1.1.1.1";
        }
    }

    private static String parseDnsResponse(byte[] bArr, int i) {
        int i2;
        if (i < 12 || (i2 = ((bArr[6] & 255) << 8) | (bArr[7] & 255)) <= 0) {
            return null;
        }
        int i3 = 12;
        while (i3 < i) {
            int i4 = bArr[i3];
            if (i4 == 0) {
                break;
            }
            if ((i4 & PsExtractor.AUDIO_STREAM) == 192) {
                i3 += 2;
                break;
            }
            i3 += (i4 & 255) + 1;
        }
        if (i3 < i && bArr[i3] == 0) {
            i3++;
        }
        int i5 = i3 + 4;
        for (int i6 = 0; i6 < i2 && i5 < i; i6++) {
            if ((bArr[i5] & 192) == 192) {
                i5 += 2;
            } else {
                while (i5 < i) {
                    int i7 = bArr[i5];
                    if (i7 == 0) {
                        break;
                    }
                    i5 += (i7 & 255) + 1;
                }
                if (i5 < i && bArr[i5] == 0) {
                    i5++;
                }
            }
            if (i5 + 10 > i) {
                break;
            }
            int i8 = ((bArr[i5] & 255) << 8) | (bArr[i5 + 1] & 255);
            int i9 = i5 + 8;
            int i10 = (bArr[i9 + 1] & 255) | ((bArr[i9] & 255) << 8);
            int i11 = i9 + 2;
            if (i8 == 1 && i10 == 4 && i11 + 4 <= i) {
                return (bArr[i11] & 255) + "." + (bArr[i11 + 1] & 255) + "." + (bArr[i11 + 2] & 255) + "." + (bArr[i11 + 3] & 255);
            }
            i5 = i11 + i10;
        }
        return null;
    }

    public static String resolveDirect(String str, String str2) {
        if (str != null && str2 != null) {
            String str3 = (String) IP_CACHE.get(str);
            if (str3 != null) {
                return str3;
            }
            try {
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                DataOutputStream dataOutputStream = new DataOutputStream(byteArrayOutputStream);
                dataOutputStream.writeShort(6699);
                dataOutputStream.writeShort(256);
                dataOutputStream.writeShort(1);
                dataOutputStream.writeShort(0);
                dataOutputStream.writeShort(0);
                dataOutputStream.writeShort(0);
                for (String str4 : str.split("\\.")) {
                    byte[] bytes = str4.getBytes(Key.STRING_CHARSET_NAME);
                    dataOutputStream.writeByte(bytes.length);
                    dataOutputStream.write(bytes);
                }
                dataOutputStream.writeByte(0);
                dataOutputStream.writeShort(1);
                dataOutputStream.writeShort(1);
                byte[] byteArray = byteArrayOutputStream.toByteArray();
                DatagramSocket datagramSocket = new DatagramSocket();
                datagramSocket.setSoTimeout(1500);
                datagramSocket.send(new DatagramPacket(byteArray, byteArray.length, InetAddress.getByName(str2), 53));
                byte[] bArr = new byte[512];
                DatagramPacket datagramPacket = new DatagramPacket(bArr, bArr.length);
                datagramSocket.receive(datagramPacket);
                datagramSocket.close();
                String dnsResponse = parseDnsResponse(bArr, datagramPacket.getLength());
                if (dnsResponse != null && !dnsResponse.isEmpty() && !dnsResponse.equals("0.0.0.0")) {
                    IP_CACHE.put(str, dnsResponse);
                    return dnsResponse;
                }
            } catch (Throwable unused) {
            }
        }
        return null;
    }

    /* JADX WARN: Code duplicated, block: B:54:0x0109  */
    /* JADX WARN: Code duplicated, block: B:56:0x010f  */
    /* JADX WARN: Code restructure failed: missing block: B:57:0x0115, code lost:
    
        if (r1.equals("0.0.0.0") == false) goto L58;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static boolean hasGlobalIpv6() {
        long now = System.currentTimeMillis();
        if (now - lastIpv6CheckMs < 15000L) {
            return cachedHasGlobalIpv6;
        }
        boolean found = false;
        try {
            for (NetworkInterface nif : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (nif == null || !nif.isUp() || nif.isLoopback()) {
                    continue;
                }
                for (InetAddress addr : Collections.list(nif.getInetAddresses())) {
                    if (addr instanceof Inet6Address
                            && !addr.isLoopbackAddress()
                            && !addr.isLinkLocalAddress()
                            && !addr.isSiteLocalAddress()
                            && !addr.isMulticastAddress()) {
                        found = true;
                        break;
                    }
                }
                if (found) {
                    break;
                }
            }
        } catch (Throwable unused) {
        }
        cachedHasGlobalIpv6 = found;
        lastIpv6CheckMs = now;
        return found;
    }

    public static String resolveDoH(Context context, String str) {
        return resolveDoHRecord(context, str, 1);
    }

    public static String resolveDoHRecord(Context context, String str, int recordType) {
        if (str == null || str.isEmpty()) {
            return null;
        }
        Map cache = recordType == 28 ? IPV6_CACHE : IP_CACHE;
        String cached = (String) cache.get(str);
        if (cached != null) {
            return cached;
        }
        int selectedDnsIndex = getSelectedDnsIndex(context);
        if (selectedDnsIndex == 3) {
            return null;
        }
        String typeParam = recordType == 28 ? "AAAA" : "A";
        String resolved = null;
        if (selectedDnsIndex == 2 && recordType == 1) {
            resolved = fetchDoHWire("https://doh.opendns.com/dns-query", str);
        } else if (selectedDnsIndex == 1) {
            resolved = fetchDoH("https://8.8.8.8/resolve?name=" + str + "&type=" + typeParam, false, recordType);
            if (isInvalidIp(resolved)) {
                resolved = fetchDoH("https://dns.google/resolve?name=" + str + "&type=" + typeParam, false, recordType);
            }
        }
        if (isInvalidIp(resolved)) {
            resolved = fetchDoH("https://1.1.1.1/dns-query?name=" + str + "&type=" + typeParam, true, recordType);
        }
        if (isInvalidIp(resolved)) {
            resolved = fetchDoH("https://cloudflare-dns.com/dns-query?name=" + str + "&type=" + typeParam, true, recordType);
        }
        if (isInvalidIp(resolved)) {
            resolved = fetchDoH("https://8.8.8.8/resolve?name=" + str + "&type=" + typeParam, false, recordType);
        }
        if (isInvalidIp(resolved)) {
            return null;
        }
        cache.put(str, resolved);
        lastResolvedHost = str;
        Log.i("CustomDns", "DoH Anti-bloqueio (" + typeParam + ") ativo: " + str + " -> " + resolved);
        return resolved;
    }

    private static boolean isInvalidIp(String ip) {
        return ip == null || ip.isEmpty() || "0.0.0.0".equals(ip) || "::".equals(ip);
    }

    public static List<InetAddress> resolveAll(Context context, String host) {
        if (host == null || host.isEmpty() || Character.isDigit(host.charAt(0)) || host.contains(":")) {
            return null;
        }
        boolean preferIpv6 = hasGlobalIpv6();
        if (getSelectedDnsIndex(context) == 3) {
            try {
                InetAddress[] systemAddrs = InetAddress.getAllByName(host);
                if (systemAddrs != null && systemAddrs.length > 0) {
                    return prioritizeIpv6(systemAddrs, preferIpv6);
                }
            } catch (Throwable unused) {
            }
            return null;
        }
        List<InetAddress> list = new ArrayList<>();
        if (preferIpv6) {
            String ipv6 = resolveDoHRecord(context, host, 28);
            if (!isInvalidIp(ipv6)) {
                try {
                    list.add(InetAddress.getByName(ipv6));
                } catch (Throwable unused) {
                }
            }
        }
        String ipv4 = resolveHost(context, host);
        if (ipv4 != null && !ipv4.isEmpty() && !ipv4.equals(host)) {
            try {
                list.add(InetAddress.getByName(ipv4));
            } catch (Throwable unused) {
            }
        }
        return list.isEmpty() ? null : list;
    }

    public static List<InetAddress> prioritizeIpv6(InetAddress[] addresses, boolean preferIpv6) {
        List<InetAddress> v6 = new ArrayList<>();
        List<InetAddress> v4 = new ArrayList<>();
        for (InetAddress addr : addresses) {
            if (addr instanceof Inet6Address) {
                v6.add(addr);
            } else {
                v4.add(addr);
            }
        }
        List<InetAddress> ordered = new ArrayList<>(addresses.length);
        if (preferIpv6) {
            ordered.addAll(v6);
            ordered.addAll(v4);
        } else {
            ordered.addAll(v4);
            ordered.addAll(v6);
        }
        return ordered;
    }

    public static String resolveDoH(String str) {
        return resolveDoH(null, str);
    }

    public static String resolveHost(Context context, String str) {
        if (str == null || str.isEmpty() || Character.isDigit(str.charAt(0)) || getSelectedDnsIndex(context) == 3) {
            return str;
        }
        String strResolveDoH = resolveDoH(context, str);
        if (strResolveDoH != null && !strResolveDoH.isEmpty()) {
            return strResolveDoH;
        }
        String selectedDnsServer = getSelectedDnsServer(context);
        if (selectedDnsServer == null) {
            return str;
        }
        String strResolveDirect = resolveDirect(str, selectedDnsServer);
        if ((strResolveDirect == null || strResolveDirect.isEmpty() || strResolveDirect.equals("0.0.0.0")) && ((strResolveDirect = resolveDirect(str, "8.8.8.8")) == null || strResolveDirect.isEmpty() || strResolveDirect.equals("0.0.0.0"))) {
            return str;
        }
        lastResolvedHost = str;
        Log.i("CustomDns", "Anti-bloqueio DNS ativo: " + str + " -> " + strResolveDirect);
        return strResolveDirect;
    }

    public static String resolveStreamUrl(Context context, String str) {
        return str;
    }
}

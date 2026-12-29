package com.skiptopic.dcy.connecttest;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URL;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.util.Date;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;

import org.spongycastle.crypto.tls.TlsClientProtocol;

import android.os.Build;

/**
 * Step-0 connectivity test against https://api.deepseek.com/models.
 *
 * Without an API key the endpoint answers HTTP 401, which already proves that
 * DNS, TCP, TLS (SNI + certificate trust) and HTTP all work end to end.
 *
 * T1  DNS: what addresses does the system resolve
 * T2  TCP: direct IPv4 connect / connect by hostname
 * T3  System HttpsURLConnection, default system trust store
 * T4a System HttpsURLConnection, pinned trust (DigiCert Global Root G2)
 * T4b System SSLSocket over IPv4, host name passed for SNI, pinned trust
 * T5  SpongyCastle pure-Java TLS with explicit SNI, pinned trust (no system JSSE)
 */
public class TestRunner {
    public static final String HOST = "api.deepseek.com";
    public static final int PORT = 443;
    private static final int CONNECT_TIMEOUT = 15000;
    private static final int READ_TIMEOUT = 20000;

    public interface Listener {
        void onLine(String line);
    }

    private final Listener listener;
    private String ipv4;
    private final String overrideIp;
    private final int port;
    private final String host;
    private final String only;
    /** false when the device clock is before 2024 (emulators boot at 1970). */
    static boolean clockSane = System.currentTimeMillis() > 1704067200000L;

    public TestRunner(Listener listener) {
        this(listener, null, 0, null, null);
    }

    /** Overrides are only for local debugging (e.g. ip=10.0.2.2, port=18443, only=t5). */
    public TestRunner(Listener listener, String overrideIp, int overridePort, String hostOverride, String only) {
        this.listener = listener;
        this.overrideIp = overrideIp;
        this.port = overridePort > 0 ? overridePort : PORT;
        this.host = (hostOverride != null && hostOverride.length() > 0) ? hostOverride : HOST;
        this.only = only;
    }

    private void line(String s) {
        listener.onLine(s);
    }

    public void runAll() {
        long tStart = System.currentTimeMillis();
        line("=== DCY ConnectTest v1 ===");
        line("device: Android " + Build.VERSION.RELEASE + " (SDK " + Build.VERSION.SDK + "), " + Build.MODEL);
        line("target: https://" + host + ":" + port + "/models  at " + new Date().toString());
        if (!clockSane) {
            line("WARN: device clock is wrong (before 2024); certificate date check is relaxed, signature+hostname still checked");
        }
        testDns();
        if (overrideIp != null && overrideIp.length() > 0) {
            ipv4 = overrideIp;
            line("DEBUG override target IP " + ipv4 + ":" + port);
        }
        if (ipv4 != null) {
            if ("t5".equals(only)) {
                testSpongyTls();
            } else {
                testTcp();
                // pure-Java TLS first: on Android 1.x a failed system SSLSocket can leave
                // pending bytes that land on the next socket (fd reuse), spoiling T5
                testSpongyTls();
                testSystemHttpsDefault();
                testSystemHttpsPinned();
                testSystemSslSocket();
            }
        } else {
            line("skip TCP/TLS tests: no IPv4 address");
        }
        line("=== DCY ConnectTest done in " + (System.currentTimeMillis() - tStart) + "ms ===");
    }

    // ---------------------------------------------------------------- T1 DNS
    private void testDns() {
        long t0 = System.currentTimeMillis();
        try {
            InetAddress[] addrs = InetAddress.getAllByName(host);
            StringBuffer sb = new StringBuffer();
            for (int i = 0; i < addrs.length; i++) {
                byte[] b = addrs[i].getAddress();
                if (i > 0) sb.append(", ");
                sb.append(addrs[i].getHostAddress()).append(b.length == 4 ? "[v4]" : "[v6]");
                if (b.length == 4 && ipv4 == null) ipv4 = addrs[i].getHostAddress();
            }
            line("T1 DNS: OK " + addrs.length + " addrs: " + sb
                    + " (" + (System.currentTimeMillis() - t0) + "ms)");
            if (ipv4 != null) line("T1 DNS: use IPv4 " + ipv4);
        } catch (Throwable t) {
            line("T1 DNS: FAIL " + describe(t));
        }
    }

    // ---------------------------------------------------------------- T2 TCP
    private void testTcp() {
        long t0 = System.currentTimeMillis();
        Socket s = null;
        try {
            s = new Socket();
            s.connect(new InetSocketAddress(ipv4, port), CONNECT_TIMEOUT);
            line("T2a TCP " + ipv4 + ":" + port + ": OK (" + (System.currentTimeMillis() - t0) + "ms)");
        } catch (Throwable t) {
            line("T2a TCP " + ipv4 + ":" + port + ": FAIL " + describe(t));
        } finally {
            closeQuietly(s);
        }

        t0 = System.currentTimeMillis();
        s = null;
        try {
            s = new Socket();
            s.connect(new InetSocketAddress(host, port), CONNECT_TIMEOUT);
            line("T2b TCP by name " + host + ":" + port + ": OK (" + (System.currentTimeMillis() - t0) + "ms)");
        } catch (Throwable t) {
            line("T2b TCP by name " + host + ":" + port + ": FAIL " + describe(t));
        } finally {
            closeQuietly(s);
        }
    }

    // ------------------------------------------- T3 system HTTPS default trust
    private void testSystemHttpsDefault() {
        long t0 = System.currentTimeMillis();
        HttpsURLConnection conn = null;
        try {
            conn = (HttpsURLConnection) new URL("https://" + host + ":" + port + "/models").openConnection();
            conn.setConnectTimeout(CONNECT_TIMEOUT);
            conn.setReadTimeout(READ_TIMEOUT);
            int code = conn.getResponseCode();
            String body = readSnippet(code >= 400 ? conn.getErrorStream() : conn.getInputStream(), 200);
            line("T3 SysHTTPS default: HTTP " + code + (code == 401 ? " OK" : "")
                    + " (" + (System.currentTimeMillis() - t0) + "ms) body=" + body);
        } catch (Throwable t) {
            line("T3 SysHTTPS default: FAIL " + describe(t));
        } finally {
            if (conn != null) {
                try { conn.disconnect(); } catch (Throwable ignore) {}
            }
        }
    }

    // -------------------------------------------- T4a system HTTPS pinned trust
    private void testSystemHttpsPinned() {
        long t0 = System.currentTimeMillis();
        HttpsURLConnection conn = null;
        PinnedTrustManager tm = new PinnedTrustManager(host);
        try {
            SSLContext sc = SSLContext.getInstance("TLS");
            sc.init(null, new TrustManager[] { tm }, new SecureRandom());
            conn = (HttpsURLConnection) new URL("https://" + host + ":" + port + "/models").openConnection();
            conn.setSSLSocketFactory(sc.getSocketFactory());
            conn.setConnectTimeout(CONNECT_TIMEOUT);
            conn.setReadTimeout(READ_TIMEOUT);
            int code = conn.getResponseCode();
            String body = readSnippet(code >= 400 ? conn.getErrorStream() : conn.getInputStream(), 200);
            line("T4a SysHTTPS pinned: HTTP " + code + (code == 401 ? " OK" : "")
                    + " (" + (System.currentTimeMillis() - t0) + "ms) chain=" + tm.chainSummary
                    + " body=" + body);
        } catch (Throwable t) {
            String msg = String.valueOf(t.getMessage());
            if (tm.lastError == null && tm.chainSummary != null
                    && msg.indexOf("authentication challenge") >= 0) {
                // TLS handshake + pinned trust + SNI already succeeded; Android 2.x
                // HttpURLConnection throws this for a 401 without WWW-Authenticate.
                line("T4a SysHTTPS pinned: TLS+SNI OK, HTTP 401 reached; Android 2.x throws \""
                        + msg + "\" (401 without WWW-Authenticate), chain=" + tm.chainSummary
                        + " (" + (System.currentTimeMillis() - t0) + "ms)");
            } else {
                line("T4a SysHTTPS pinned: FAIL " + describe(t)
                        + (tm.lastError != null ? " [trust: " + tm.lastError + "]" : ""));
            }
        } finally {
            if (conn != null) {
                try { conn.disconnect(); } catch (Throwable ignore) {}
            }
        }
    }

    // -------------------------- T4b system SSLSocket over IPv4, SNI via host name
    private void testSystemSslSocket() {
        long t0 = System.currentTimeMillis();
        Socket plain = null;
        SSLSocket ssl = null;
        PinnedTrustManager tm = new PinnedTrustManager(host);
        try {
            plain = new Socket();
            plain.connect(new InetSocketAddress(ipv4, port), CONNECT_TIMEOUT);
            plain.setSoTimeout(READ_TIMEOUT);
            SSLContext sc = SSLContext.getInstance("TLS");
            sc.init(null, new TrustManager[] { tm }, new SecureRandom());
            SSLSocketFactory sf = sc.getSocketFactory();
            ssl = (SSLSocket) sf.createSocket(plain, host, port, true);
            ssl.setSoTimeout(READ_TIMEOUT);
            ssl.startHandshake();
            long hs = System.currentTimeMillis() - t0;
            String proto = "?";
            String cipher = "?";
            try {
                SSLSession ses = ssl.getSession();
                proto = ses.getProtocol();
                cipher = ses.getCipherSuite();
            } catch (Throwable ignore) {
            }
            OutputStream out = ssl.getOutputStream();
            out.write(httpGet());
            out.flush();
            String resp = readHttp(ssl.getInputStream(), 200);
            line("T4b SysSSLSocket pinned+SNI: " + resp + " (TLS " + proto + ", " + cipher
                    + ", handshake " + hs + "ms, total " + (System.currentTimeMillis() - t0) + "ms)");
        } catch (Throwable t) {
            line("T4b SysSSLSocket pinned+SNI: FAIL " + describe(t)
                    + (tm.lastError != null ? " [trust: " + tm.lastError + "]" : ""));
        } finally {
            closeQuietly(ssl);
            closeQuietly(plain);
        }
    }

    // ------------------------------------ T5 SpongyCastle pure-Java TLS with SNI
    private void testSpongyTls() {
        long t0 = System.currentTimeMillis();
        Socket sock = null;
        TlsClientProtocol proto = null;
        PinnedTlsClient client = new PinnedTlsClient(host);
        CaptureOutputStream cap = null;
        CaptureInputStream capIn = null;
        try {
            sock = new Socket();
            sock.connect(new InetSocketAddress(ipv4, port), CONNECT_TIMEOUT);
            sock.setSoTimeout(READ_TIMEOUT);
            cap = new CaptureOutputStream(sock.getOutputStream(), 512);
            capIn = new CaptureInputStream(sock.getInputStream(), 128);
            proto = new TlsClientProtocol(capIn, cap, new SecureRandom());
            proto.connect(client);
            long hs = System.currentTimeMillis() - t0;
            OutputStream out = proto.getOutputStream();
            out.write(httpGet());
            out.flush();
            String resp = readHttp(proto.getInputStream(), 200);
            line("T5 SpongyTLS SNI+pinned: " + resp + " (TLS " + client.getServerProtocol()
                    + ", " + client.getSelectedCipherName() + ", handshake " + hs + "ms, total "
                    + (System.currentTimeMillis() - t0) + "ms)");
            if (client.certInfo.length() > 0) line("T5 cert: " + client.certInfo);
        } catch (Throwable t) {
            line("T5 SpongyTLS SNI+pinned: FAIL " + describe(t)
                    + (client.verifyError != null ? " [verify: " + client.verifyError + "]" : "")
                    + (client.certInfo.length() > 0 ? " [cert: " + client.certInfo + "]" : ""));
            line("T5 trace: " + stack(t));
            if (capIn != null) {
                line("T5 recv(" + capIn.len + "): " + hex(capIn.buf, 0, Math.min(capIn.len, 64)));
            }
            if (cap != null && cap.len > 0) {
                int half = cap.len / 2;
                line("T5 hello(" + cap.len + ") a: " + hex(cap.buf, 0, half));
                line("T5 hello b: " + hex(cap.buf, half, cap.len - half));
            }
        } finally {
            if (proto != null) {
                try { proto.close(); } catch (Throwable ignore) {}
            }
            closeQuietly(sock);
        }
    }

    // ---------------------------------------------------------------- helpers
    private byte[] httpGet() throws Exception {
        String req = "GET /models HTTP/1.1\r\n"
                + "Host: " + host + "\r\n"
                + "User-Agent: DCY-ConnectTest/1.0\r\n"
                + "Accept: application/json\r\n"
                + "Connection: close\r\n"
                + "\r\n";
        return req.getBytes("ASCII");
    }

    private static String readHttp(InputStream in, int bodyMax) throws Exception {
        String status = readLine(in);
        while (true) {
            String h = readLine(in);
            if (h == null || h.length() == 0) break;
        }
        StringBuffer body = new StringBuffer();
        try {
            int count = 0;
            while (count < bodyMax) {
                int c = in.read();
                if (c < 0) break;
                body.append((char) c);
                count++;
            }
        } catch (Throwable ignore) {
        }
        String b = body.toString().replace('\r', ' ').replace('\n', ' ').trim();
        return status + (b.length() > 0 ? " | body=" + b : "");
    }

    private static String readLine(InputStream in) throws Exception {
        StringBuffer sb = new StringBuffer();
        while (true) {
            int c = in.read();
            if (c < 0) break;
            if (c == '\n') break;
            if (c != '\r') sb.append((char) c);
            if (sb.length() > 400) break;
        }
        return sb.toString();
    }

    private static String readSnippet(InputStream in, int max) {
        if (in == null) return "(null)";
        try {
            byte[] buf = new byte[max];
            int n = 0;
            while (n < max) {
                int r = in.read(buf, n, max - n);
                if (r < 0) break;
                n += r;
                if (n >= 32) break; // enough to show the error message
            }
            String s = new String(buf, 0, n, "UTF-8").replace('\r', ' ').replace('\n', ' ').trim();
            return s.length() > max ? s.substring(0, max) : s;
        } catch (Throwable t) {
            return "(read err " + t.getClass().getSimpleName() + ")";
        }
    }

    private static void closeQuietly(Socket s) {
        if (s != null) {
            try { s.close(); } catch (Throwable ignore) {}
        }
    }

    static class CaptureOutputStream extends OutputStream {
        private final OutputStream out;
        final byte[] buf;
        int len;

        CaptureOutputStream(OutputStream out, int max) {
            this.out = out;
            this.buf = new byte[max];
        }

        public void write(int b) throws java.io.IOException {
            if (len < buf.length) buf[len++] = (byte) b;
            out.write(b);
        }

        public void write(byte[] b, int off, int n) throws java.io.IOException {
            for (int i = 0; i < n && len < buf.length; i++) buf[len++] = b[off + i];
            out.write(b, off, n);
        }

        public void flush() throws java.io.IOException {
            out.flush();
        }

        public void close() throws java.io.IOException {
            out.close();
        }
    }

    static class CaptureInputStream extends InputStream {
        private final InputStream in;
        final byte[] buf;
        int len;

        CaptureInputStream(InputStream in, int max) {
            this.in = in;
            this.buf = new byte[max];
        }

        public int read() throws java.io.IOException {
            int c = in.read();
            if (c >= 0 && len < buf.length) buf[len++] = (byte) c;
            return c;
        }

        public int read(byte[] b, int off, int n) throws java.io.IOException {
            int r = in.read(b, off, n);
            for (int i = 0; i < r && len < buf.length; i++) buf[len++] = b[off + i];
            return r;
        }

        public void close() throws java.io.IOException {
            in.close();
        }
    }

    static String hex(byte[] b, int off, int n) {
        String digits = "0123456789abcdef";
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < n; i++) {
            int v = b[off + i] & 0xff;
            sb.append(digits.charAt(v >> 4)).append(digits.charAt(v & 15));
        }
        return sb.toString();
    }

    private static String describe(Throwable t) {
        return CertVerifier.describe(t);
    }

    private static String stack(Throwable t) {
        StringBuffer sb = new StringBuffer();
        int depth = 0;
        while (t != null && depth < 3) {
            if (depth > 0) sb.append(" | cause: ");
            StackTraceElement[] st = t.getStackTrace();
            if (st != null) {
                for (int i = 0; i < st.length && i < 5; i++) {
                    if (i > 0) sb.append(" < ");
                    String cn = st[i].getClassName();
                    int dot = cn.lastIndexOf('.');
                    sb.append(dot >= 0 ? cn.substring(dot + 1) : cn).append('.').append(st[i].getMethodName());
                }
            }
            t = t.getCause();
            depth++;
        }
        return sb.toString();
    }

    static String cipherName(int cs) {
        switch (cs) {
            case 0x002F: return "TLS_RSA_WITH_AES_128_CBC_SHA";
            case 0x0035: return "TLS_RSA_WITH_AES_256_CBC_SHA";
            case 0xC013: return "TLS_ECDHE_RSA_WITH_AES_128_CBC_SHA";
            case 0xC014: return "TLS_ECDHE_RSA_WITH_AES_256_CBC_SHA";
            case 0xC02F: return "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256";
            case 0xC030: return "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384";
            default: return "0x" + Integer.toHexString(cs);
        }
    }
}

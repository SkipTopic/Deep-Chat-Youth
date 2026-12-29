package com.skiptopic.dcy.connecttest;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.security.SecureRandom;

import org.spongycastle.crypto.tls.TlsClientProtocol;

/** Desktop probe: same SpongyCastle client as the Android test app. */
public class TlsProbe {
    static class Cap extends OutputStream {
        final OutputStream out;
        final byte[] buf = new byte[512];
        int len;
        Cap(OutputStream out) { this.out = out; }
        public void write(int b) throws IOException { if (len < buf.length) buf[len++] = (byte) b; out.write(b); }
        public void write(byte[] b, int off, int n) throws IOException {
            for (int i = 0; i < n && len < buf.length; i++) buf[len++] = b[off + i];
            out.write(b, off, n);
        }
        public void flush() throws IOException { out.flush(); }
    }

    public static void main(String[] args) throws Exception {
        String host = "api.deepseek.com";
        long t0 = System.currentTimeMillis();
        Socket sock = new Socket();
        sock.connect(new InetSocketAddress(host, 443), 15000);
        sock.setSoTimeout(20000);
        PinnedTlsClient client = new PinnedTlsClient(host);
        Cap cap = new Cap(sock.getOutputStream());
        TlsClientProtocol proto = new TlsClientProtocol(sock.getInputStream(), cap, new SecureRandom());
        try {
            proto.connect(client);
            System.out.println("handshake ok in " + (System.currentTimeMillis() - t0) + "ms, "
                    + client.getServerProtocol() + " " + client.getSelectedCipherName());
            System.out.println("cert: " + client.certInfo + " verifyError=" + client.verifyError);
            OutputStream out = proto.getOutputStream();
            out.write(("GET /models HTTP/1.1\r\nHost: " + host + "\r\nConnection: close\r\n\r\n").getBytes("ASCII"));
            out.flush();
            InputStream in = proto.getInputStream();
            byte[] buf = new byte[300];
            int n = in.read(buf);
            System.out.println("resp: " + new String(buf, 0, Math.max(n, 0), "UTF-8").replace("\r", " ").replace("\n", " "));
        } catch (Throwable t) {
            System.out.println("FAIL: " + t);
            t.printStackTrace(System.out);
        }
        System.out.println("hello len=" + cap.len);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cap.len; i++) sb.append(String.format("%02x", cap.buf[i] & 0xff));
        System.out.println("hello: " + sb);
        try { proto.close(); } catch (Throwable ignore) {}
        sock.close();
    }
}

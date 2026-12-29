package com.skiptopic.dcy;

import java.io.ByteArrayInputStream;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

/**
 * Certificate chain check for api.deepseek.com: validity dates (when the
 * device clock looks sane), signatures leaf -> intermediate -> pinned root
 * (DigiCert Global Root G2) and host name. Only old Java APIs are used.
 */
class CertVerifier {
    private static X509Certificate root;

    private CertVerifier() {}

    /** false when the device clock is before 2024 (fresh emulators boot at 1970). */
    static boolean clockSane() {
        return System.currentTimeMillis() > 1704067200000L;
    }

    static synchronized X509Certificate getRoot() throws Exception {
        if (root == null) {
            CertificateFactory cf = CertificateFactory.getInstance("X.509");
            root = (X509Certificate) cf.generateCertificate(
                    new ByteArrayInputStream(RootCert.PEM.getBytes("ASCII")));
        }
        return root;
    }

    /** Returns null when the chain is trusted, otherwise a short reason. */
    static String verifyChain(X509Certificate[] chain, String host, boolean checkDates) {
        try {
            if (chain == null || chain.length == 0) return "empty chain";
            if (checkDates) {
                for (int i = 0; i < chain.length; i++) {
                    chain[i].checkValidity();
                }
            }
            for (int i = 0; i < chain.length - 1; i++) {
                chain[i].verify(chain[i + 1].getPublicKey());
            }
            X509Certificate last = chain[chain.length - 1];
            X509Certificate r = getRoot();
            if (!bytesEqual(last.getEncoded(), r.getEncoded())) {
                last.verify(r.getPublicKey());
            }
            return checkHostname(chain[0], host);
        } catch (Throwable t) {
            return describe(t);
        }
    }

    static String summary(X509Certificate[] chain) {
        if (chain == null || chain.length == 0) return "no certs";
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < chain.length; i++) {
            if (i > 0) sb.append(" -> ");
            try {
                sb.append(shortName(chain[i].getSubjectDN().getName()));
            } catch (Throwable t) {
                sb.append("?");
            }
        }
        return sb.toString();
    }

    private static String shortName(String dn) {
        if (dn == null) return "?";
        int idx = dn.indexOf("CN=");
        if (idx >= 0) {
            String s = dn.substring(idx + 3);
            int comma = s.indexOf(',');
            if (comma > 0) s = s.substring(0, comma);
            return s;
        }
        return dn.length() > 40 ? dn.substring(0, 40) : dn;
    }

    private static String checkHostname(X509Certificate leaf, String host) {
        try {
            Collection san = leaf.getSubjectAlternativeNames();
            if (san != null) {
                Iterator it = san.iterator();
                while (it.hasNext()) {
                    Object o = it.next();
                    if (!(o instanceof List)) continue;
                    List entry = (List) o;
                    if (entry.size() < 2) continue;
                    Object t = entry.get(0);
                    Object v = entry.get(1);
                    if (t instanceof Integer && ((Integer) t).intValue() == 2 && v instanceof String) {
                        if (matchHost((String) v, host)) return null;
                    }
                }
            }
        } catch (Throwable ignore) {
        }
        String dn = null;
        try {
            dn = leaf.getSubjectDN().getName();
        } catch (Throwable ignore) {
        }
        if (dn != null) {
            int idx = dn.indexOf("CN=");
            if (idx >= 0) {
                String cn = dn.substring(idx + 3);
                int comma = cn.indexOf(',');
                if (comma > 0) cn = cn.substring(0, comma);
                if (matchHost(cn, host)) return null;
            }
        }
        return "hostname mismatch: want " + host + ", cert=" + dn;
    }

    private static boolean matchHost(String pattern, String host) {
        if (pattern == null || host == null) return false;
        pattern = pattern.toLowerCase();
        host = host.toLowerCase();
        if (pattern.equals(host)) return true;
        if (pattern.startsWith("*.")) {
            String suffix = pattern.substring(1);
            return host.endsWith(suffix)
                    && host.indexOf('.') == host.length() - suffix.length() - 1;
        }
        return false;
    }

    static boolean bytesEqual(byte[] a, byte[] b) {
        if (a == null || b == null || a.length != b.length) return false;
        for (int i = 0; i < a.length; i++) {
            if (a[i] != b[i]) return false;
        }
        return true;
    }

    static String describe(Throwable t) {
        StringBuffer sb = new StringBuffer();
        int depth = 0;
        while (t != null && depth < 5) {
            if (depth > 0) sb.append(" <- ");
            sb.append(t.getClass().getName());
            String m = t.getMessage();
            if (m != null) sb.append(": ").append(m.replace('\n', ' ').replace('\r', ' '));
            t = t.getCause();
            depth++;
        }
        return sb.toString();
    }
}

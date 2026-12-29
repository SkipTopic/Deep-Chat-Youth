package com.skiptopic.dcy.connecttest;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Hashtable;
import java.util.Vector;

import org.spongycastle.crypto.tls.AlertDescription;
import org.spongycastle.crypto.tls.CertificateRequest;
import org.spongycastle.crypto.tls.CipherSuite;
import org.spongycastle.crypto.tls.DefaultTlsClient;
import org.spongycastle.crypto.tls.ExtensionType;
import org.spongycastle.crypto.tls.NameType;
import org.spongycastle.crypto.tls.ServerName;
import org.spongycastle.crypto.tls.ServerNameList;
import org.spongycastle.crypto.tls.TlsAuthentication;
import org.spongycastle.crypto.tls.TlsClientContext;
import org.spongycastle.crypto.tls.TlsCredentials;
import org.spongycastle.crypto.tls.TlsFatalAlert;

/**
 * Pure-Java TLS client (SpongyCastle lightweight TLS stack, no system JSSE):
 *  - sends the TLS SNI (server_name) extension explicitly
 *  - offers RSA key exchange + AES-CBC-SHA suites (accepted by api.deepseek.com)
 *  - verifies the server chain against the pinned DigiCert Global Root G2
 *
 * Works on Android 1.1 (API 2) where the system TLS stack has no SNI and does
 * not know the root certificate.
 */
class PinnedTlsClient extends DefaultTlsClient {
    private final String host;
    private TlsClientContext context;
    String certInfo = "";
    String verifyError;

    PinnedTlsClient(String host) {
        this.host = host;
    }

    public void init(TlsClientContext context) {
        super.init(context);
        this.context = context;
    }

    public int[] getCipherSuites() {
        return new int[] {
            CipherSuite.TLS_RSA_WITH_AES_128_CBC_SHA,
            CipherSuite.TLS_RSA_WITH_AES_256_CBC_SHA
        };
    }

    public Hashtable getClientExtensions() throws IOException {
        Hashtable ext = super.getClientExtensions();
        if (ext == null) ext = new Hashtable();
        Vector names = new Vector();
        names.addElement(new ServerName(NameType.host_name, host));
        // SpongyCastle 1.58 stores client extensions as already-encoded byte[] values
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        new ServerNameList(names).encode(bos);
        ext.put(Integer.valueOf(ExtensionType.server_name), bos.toByteArray());
        return ext;
    }

    public TlsAuthentication getAuthentication() throws IOException {
        return new TlsAuthentication() {
            public void notifyServerCertificate(org.spongycastle.crypto.tls.Certificate serverCertificate)
                    throws IOException {
                try {
                    org.spongycastle.asn1.x509.Certificate[] list = serverCertificate.getCertificateList();
                    if (list == null || list.length == 0) {
                        throw new TlsFatalAlert(AlertDescription.bad_certificate);
                    }
                    CertificateFactory cf = CertificateFactory.getInstance("X.509");
                    X509Certificate[] chain = new X509Certificate[list.length];
                    for (int i = 0; i < list.length; i++) {
                        chain[i] = (X509Certificate) cf.generateCertificate(
                                new ByteArrayInputStream(list[i].getEncoded()));
                    }
                    certInfo = CertVerifier.summary(chain);
                    verifyError = CertVerifier.verifyChain(chain, host, TestRunner.clockSane);
                    if (verifyError != null) {
                        throw new TlsFatalAlert(AlertDescription.bad_certificate);
                    }
                } catch (TlsFatalAlert e) {
                    throw e;
                } catch (Throwable t) {
                    verifyError = CertVerifier.describe(t);
                    throw new TlsFatalAlert(AlertDescription.bad_certificate, t);
                }
            }

            public TlsCredentials getClientCredentials(CertificateRequest certificateRequest)
                    throws IOException {
                return null;
            }
        };
    }

    String getServerProtocol() {
        try {
            return String.valueOf(context.getServerVersion());
        } catch (Throwable t) {
            return "?";
        }
    }

    String getSelectedCipherName() {
        try {
            return TestRunner.cipherName(context.getSecurityParameters().getCipherSuite());
        } catch (Throwable t) {
            return "?";
        }
    }
}

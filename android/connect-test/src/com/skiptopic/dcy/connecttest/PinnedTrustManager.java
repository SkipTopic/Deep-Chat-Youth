package com.skiptopic.dcy.connecttest;

import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;

import javax.net.ssl.X509TrustManager;

/**
 * Trust manager that accepts only the chain leading to the pinned DigiCert
 * Global Root G2 certificate and only for api.deepseek.com.
 */
class PinnedTrustManager implements X509TrustManager {
    String lastError;
    String chainSummary;
    private final String host;

    PinnedTrustManager(String host) {
        this.host = host;
    }

    public void checkClientTrusted(X509Certificate[] chain, String authType)
            throws CertificateException {
        throw new CertificateException("client certificates are not supported");
    }

    public void checkServerTrusted(X509Certificate[] chain, String authType)
            throws CertificateException {
        chainSummary = CertVerifier.summary(chain);
        lastError = CertVerifier.verifyChain(chain, host, TestRunner.clockSane);
        if (lastError != null) {
            throw new CertificateException("pinned trust failed: " + lastError);
        }
    }

    public X509Certificate[] getAcceptedIssuers() {
        return new X509Certificate[0];
    }
}

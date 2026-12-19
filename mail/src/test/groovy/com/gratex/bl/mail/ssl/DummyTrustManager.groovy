package com.gratex.bl.mail.ssl

import groovy.transform.CompileStatic

import javax.net.ssl.X509TrustManager
import java.security.cert.CertificateException
import java.security.cert.X509Certificate

@CompileStatic
class DummyTrustManager implements X509TrustManager {

    @Override
    void checkClientTrusted(X509Certificate[] arg0, String arg1)
            throws CertificateException {
    }

    @Override
    void checkServerTrusted(X509Certificate[] arg0, String arg1)
            throws CertificateException {
    }

    @Override
    X509Certificate[] getAcceptedIssuers() {
        return null
    }

}

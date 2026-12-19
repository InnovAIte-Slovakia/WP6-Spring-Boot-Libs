package com.gratex.bl.mail.ssl

import groovy.transform.CompileStatic

import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLSession

@CompileStatic
class DummyHostnameVerifier implements HostnameVerifier {

    @Override
    boolean verify(String hostname, SSLSession session) {
        return true
    }

}

package com.gratex.bl.mail.ssl

import groovy.transform.CompileStatic

import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager

@CompileStatic
class DummySSLSocketFactory extends SSLSocketFactory {

    static DummySSLSocketFactory getDefault() {
        return new DummySSLSocketFactory()
    }

    private final SSLSocketFactory factory

    DummySSLSocketFactory() {
        try {
            SSLContext sslContext = SSLContext.getInstance("SSL")
            sslContext.init(null,[
                new DummyTrustManager()
            ] as TrustManager[], new java.security.SecureRandom())

            factory = sslContext.getSocketFactory()
        } catch (Exception e) {
            throw new RuntimeException(e)
        }
    }

    @Override
    Socket createSocket(Socket s, String host, int port, boolean autoClose) throws IOException {
        return factory.createSocket(s, host, port, autoClose)
    }

    @Override
    String[] getDefaultCipherSuites() {
        return factory.getDefaultCipherSuites()
    }

    @Override
    String[] getSupportedCipherSuites() {
        return factory.getSupportedCipherSuites()
    }

    @Override
    Socket createSocket() throws IOException {
        return factory.createSocket()
    }

    @Override
    Socket createSocket(InetAddress arg0, int arg1, InetAddress arg2, int arg3) throws IOException {
        return factory.createSocket(arg0, arg1, arg2, arg3)
    }

    @Override
    Socket createSocket(InetAddress arg0, int arg1) throws IOException {
        return factory.createSocket(arg0, arg1)
    }

    @Override
    Socket createSocket(String arg0, int arg1, InetAddress arg2, int arg3) throws IOException, UnknownHostException {
        return factory.createSocket(arg0, arg1, arg2, arg3)
    }

    @Override
    Socket createSocket(String arg0, int arg1) throws IOException, UnknownHostException {
        return factory.createSocket(arg0, arg1)
    }

}

package com.gratex.bl.test;

import org.apache.commons.io.IOUtils;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.cookie.BasicCookieStore;
import org.apache.hc.client5.http.entity.UrlEncodedFormEntity;
import org.apache.hc.client5.http.impl.classic.AbstractHttpClientResponseHandler;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.cookie.RFC6265StrictSpec;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.io.HttpClientConnectionManager;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactory;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactoryBuilder;
import org.apache.hc.core5.http.*;
import org.apache.hc.core5.http.io.HttpClientResponseHandler;
import org.apache.hc.core5.http.message.BasicNameValuePair;

import javax.net.ssl.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class OpenIdCookieProvider {

    static void disablePKIX(HttpClientBuilder b) throws Exception{

        TrustManager[] trustAllCerts = new TrustManager[] {
                new X509TrustManager() {
                    public X509Certificate[] getAcceptedIssuers() {
                        return null;
                    }
                    @Override
                    public void checkClientTrusted(X509Certificate[] arg0, String arg1)
                            throws CertificateException {}

                    @Override
                    public void checkServerTrusted(X509Certificate[] arg0, String arg1)
                            throws CertificateException {}
                }
        };

        SSLContext sc = SSLContext.getInstance("SSL");
        sc.init(null, trustAllCerts, new java.security.SecureRandom());

        HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());

        HostnameVerifier validHosts = new HostnameVerifier() {
            @Override
            public boolean verify(String arg0, SSLSession arg1) {
                return true;
            }
        };

        HttpsURLConnection.setDefaultHostnameVerifier(validHosts);

        SSLConnectionSocketFactory sslSocketFactory = SSLConnectionSocketFactoryBuilder.create()
                .setSslContext(sc)
                .setHostnameVerifier(validHosts)
                .build();

        HttpClientConnectionManager cm = PoolingHttpClientConnectionManagerBuilder.create()
                .setSSLSocketFactory(sslSocketFactory)
                .build();

        b.setConnectionManager(cm);
    }

    static public String getCookies(String url, String login, String password, Map<String, String> params) {
        BasicCookieStore cs = new BasicCookieStore();

        HttpClientBuilder b = HttpClients.custom().disableRedirectHandling();
        try {
            disablePKIX(b);
        }catch (Exception e){
            e.printStackTrace();
        }

        b.setDefaultCookieStore(cs);

        try ( CloseableHttpClient hc = b.build() ) {

            HttpGet g = new HttpGet(url);
            String s = hc.execute(g, new HttpClientResponseHandler<String>() {
                @Override
                public String handleResponse(ClassicHttpResponse response) throws HttpException, IOException {
                    return response.getHeader("Location").getValue();
                }
            });

            g = new HttpGet(s);
            hc.execute(g, new AbstractHttpClientResponseHandler<Object>() {

                @Override
                public Object handleEntity(HttpEntity entity) throws IOException {
                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    entity.writeTo(bos);

                    String s = bos.toString(StandardCharsets.UTF_8);

                    int from = s.indexOf("action=\"") + 8;
                    String act = s.substring(from, s.indexOf("\"", from));
                    act = act.replace("&amp;", "&");

                    HttpPost p = new HttpPost(act);

                    List<NameValuePair> nvps = new ArrayList<>();
                    nvps.add(new BasicNameValuePair("username", login));
                    nvps.add(new BasicNameValuePair("password", password));
                    params.forEach((key, val) -> nvps.add(new BasicNameValuePair(key, val)));
                    
                    
                    nvps.add(new BasicNameValuePair("credentialId", ""));
                    p.setEntity(new UrlEncodedFormEntity(nvps));

                    String next = hc.execute(p, response -> {
                        if(response.getCode() != HttpStatus.SC_MOVED_TEMPORARILY) {
                            System.out.println(IOUtils.toString(response.getEntity().getContent()));
                        }
                        return response.getHeader("Location").getValue();
                    });

                    HttpGet g = new HttpGet(next);
                    String c = hc.execute(g, response ->
                            response.getHeader("Set-Cookie").getValue()
                    );

                    return null;
                }
            });
        }catch (Exception exc){
            exc.printStackTrace();
        }

        RFC6265StrictSpec spec = new RFC6265StrictSpec();
        List<Header> headers = spec.formatCookies(cs.getCookies());

        String[] myHeaders = null;

        for(Header h : headers) {
            myHeaders = h.toString().split(";");
        }

        int l = myHeaders.length;

        String cookie = myHeaders[l - 1];

        return cookie;
    }

}
